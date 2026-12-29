package sdm.running.chess;

import net.jqwik.api.*;
import org.junit.jupiter.api.Assertions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

class PiecePropertiesTest {

    @Property
    void allPossibleMovesAreWithinBoardBounds(
            @ForAll PieceType pieceType,
            @ForAll PieceColor color,
            @ForAll("rows") int row,
            @ForAll("columns") int col) {

        Board board = new Board();

        Piece piece = createPiece(pieceType, color);
        String position = board.getSquareName(row, col);

        Assertions.assertDoesNotThrow(
                () -> piece.getPossibleMoves(board, position)
                        .forEach(board::parseCoordinates)
        );
    }

    @Property
    void possibleMovesNeverIncludeFriendlyOccupiedSquares(
            @ForAll PieceType pieceType,
            @ForAll PieceColor color,
            @ForAll("rows") int row,
            @ForAll("columns") int col,
            @ForAll("occupiedSquares") Map<Integer, PieceColor> occupiedSquares) {

        Board board = new Board();

        Piece piece = createPiece(pieceType, color);
        String position = board.getSquareName(row, col);

        int startingIndex = row * board.getColumnCount() + col;

        // At least one reachable square is occupied by a friendly piece
        var reachableSquares = piece.getPossibleMoves(board, position);

        Map<Integer, PieceColor> generatedSquares = new HashMap<>(occupiedSquares);

        if (!reachableSquares.isEmpty()) {
            int[] coordinates = board.parseCoordinates(reachableSquares.get(0));
            int destinationIndex = coordinates[0] * board.getColumnCount()
                    + coordinates[1];

            generatedSquares.put(destinationIndex, color);
        }

        // Populate the board with the generated pieces
        for (Map.Entry<Integer, PieceColor> entry : generatedSquares.entrySet()) {
            int squareIndex = entry.getKey();

            if (squareIndex != startingIndex) {
                int occupiedRow = squareIndex / board.getColumnCount();
                int occupiedCol = squareIndex % board.getColumnCount();

                String square = board.getSquareName(occupiedRow, occupiedCol);

                board.placePiece(new Pawn(entry.getValue()), square);
            }
        }

        Assertions.assertTrue(
                piece.getPossibleMoves(board, position).stream()
                        .allMatch(destination -> {
                            Piece target = board.getPieceAt(destination);
                            return target == null || target.getColor() != color;
                        }),
                "Possible moves must not include friendly-occupied squares"
        );
    }

    @Property
    void slidingPiecesCannotMoveBeyondBlockers(
            @ForAll("slidingPieceTypes") PieceType pieceType,
            @ForAll PieceColor color,
            @ForAll PieceColor blockerColor,
            @ForAll("directionIndexes") int directionIndex,
            @ForAll("blockerDistances") int blockerDistance) {

        Board board = new Board();

        Piece piece = createPiece(pieceType, color);

        // Set a central starting position
        int row = board.getRowCount() / 2;
        int col = board.getColumnCount() / 2;

        String position = board.getSquareName(row, col);

        int[][] directions = getSlidingDirections(pieceType);

        // Select a supported direction
        int[] direction = directions[directionIndex % directions.length];

        int rowStep = direction[0];
        int colStep = direction[1];

        // Place the blocker
        int blockerRow = row + rowStep * blockerDistance;
        int blockerCol = col + colStep * blockerDistance;

        String blockerSquare = board.getSquareName(blockerRow, blockerCol);

        board.placePiece(new Pawn(blockerColor), blockerSquare);

        // Collect all squares beyond the blocker
        List<String> squaresBeyondBlocker = new ArrayList<>();

        int nextRow = blockerRow + rowStep;
        int nextCol = blockerCol + colStep;

        while (isInsideBoard(board, nextRow, nextCol)) {
            squaresBeyondBlocker.add(board.getSquareName(nextRow, nextCol));

            nextRow += rowStep;
            nextCol += colStep;
        }

        Assertions.assertTrue(
                piece.getPossibleMoves(board, position).stream()
                        .noneMatch(squaresBeyondBlocker::contains),
                "Sliding pieces must not move beyond an occupied square"
        );
    }

    @Property
    void knightMovementIsIndependentOfIntermediateSquareOccupancy(
            @ForAll PieceColor color,
            @ForAll("rows") int row,
            @ForAll("columns") int col,
            @ForAll("occupiedSquares") Map<Integer, PieceColor> occupiedSquares) {

        Board emptyBoard = new Board();
        Board clutteredBoard = new Board();

        Piece knight = new Knight(color);
        String position = emptyBoard.getSquareName(row, col);

        Set<String> expectedMoves = new HashSet<>(
                knight.getPossibleMoves(emptyBoard, position)
        );

        surroundKnightWithPawns(clutteredBoard, row, col);

        int startingIndex = row * emptyBoard.getColumnCount() + col;

        populateBoardWithAdditionalPieces(
                clutteredBoard,
                startingIndex,
                expectedMoves,
                occupiedSquares
        );

        Set<String> actualMoves = new HashSet<>(
                knight.getPossibleMoves(clutteredBoard, position)
        );

        Assertions.assertEquals(
                expectedMoves,
                actualMoves,
                "Knight movement must not be affected by intermediate square occupancy"
        );
    }

    @Property
    void pawnForwardMovesRespectDirectionAndOccupancy(
            @ForAll PieceColor color,
            @ForAll("rows") int row,
            @ForAll("columns") int col,
            @ForAll("occupiedSquares") Map<Integer, PieceColor> occupiedSquares) {

        Board board = new Board();
        Piece pawn = new Pawn(color);
        String position = board.getSquareName(row, col);

        int startingIndex = row * board.getColumnCount() + col;
        populateBoardWithPawns(board, startingIndex, occupiedSquares);

        int direction = color == PieceColor.WHITE ? -1 : 1;
        int startingRow = color == PieceColor.WHITE ? board.getRowCount() - 2 : 1;

        List<String> moves = pawn.getPossibleMoves(board, position);

        boolean validForwardMoves = moves.stream()
                .filter(destination -> board.parseCoordinates(destination)[1] == col)
                .allMatch(destination -> {
                    int destinationRow = board.parseCoordinates(destination)[0];
                    int rowDifference = destinationRow - row;

                    boolean isSingleStep = rowDifference == direction;
                    boolean isDoubleStep = rowDifference == 2 * direction
                            && row == startingRow;

                    if (!isSingleStep && !isDoubleStep) {
                        return false;
                    }

                    if (board.isOccupied(destination)) {
                        return false;
                    }

                    if (isDoubleStep) {
                        String intermediateSquare = board.getSquareName(
                                row + direction, col);
                        return !board.isOccupied(intermediateSquare);
                    }

                    return true;
                });

        Assertions.assertTrue(
                validForwardMoves,
                "Pawn forward moves must respect direction, starting rank and occupancy"
        );
    }

    @Property
    void pawnDiagonalMovesCaptureOnlyOpponents(
            @ForAll PieceColor color,
            @ForAll("rows") int row,
            @ForAll("columns") int col,
            @ForAll("occupiedSquares") Map<Integer, PieceColor> occupiedSquares) {

        Board board = new Board();
        Piece pawn = new Pawn(color);
        String position = board.getSquareName(row, col);

        int startingIndex = row * board.getColumnCount() + col;
        populateBoardWithPawns(board, startingIndex, occupiedSquares);

        int direction = color == PieceColor.WHITE ? -1 : 1;

        List<String> moves = pawn.getPossibleMoves(board, position);

        boolean validDiagonalMoves = moves.stream()
                .filter(destination -> {
                    int destinationCol = board.parseCoordinates(destination)[1];
                    return destinationCol != col;
                })
                .allMatch(destination -> {
                    int[] coordinates = board.parseCoordinates(destination);

                    int rowDifference = coordinates[0] - row;
                    int colDifference = Math.abs(coordinates[1] - col);

                    Piece target = board.getPieceAt(destination);

                    boolean isDiagonalStep = rowDifference == direction
                            && colDifference == 1;

                    boolean isOpponentPiece = target != null
                            && target.getColor() != color;

                    return isDiagonalStep && isOpponentPiece;
                });

        Assertions.assertTrue(
                validDiagonalMoves,
                "Pawn diagonal moves must capture an opponent one square forward"
        );
    }

    @Property
    void possibleMovesRespectPieceMovementGeometry(
            @ForAll PieceType pieceType,
            @ForAll PieceColor color,
            @ForAll("rows") int row,
            @ForAll("columns") int col) {

        Board board = new Board();

        Piece piece = createPiece(pieceType, color);
        String position = board.getSquareName(row, col);

        // Diagonal pawn captures
        if (pieceType == PieceType.PAWN) {
            int direction = color == PieceColor.WHITE ? -1 : 1;
            int targetRow = row + direction;

            if (targetRow >= 0 && targetRow < board.getRowCount()) {
                PieceColor opponentColor = color == PieceColor.WHITE
                        ? PieceColor.BLACK
                        : PieceColor.WHITE;

                for (int targetCol : new int[]{col - 1, col + 1}) {
                    if (targetCol >= 0 && targetCol < board.getColumnCount()) {
                        String targetSquare = board.getSquareName(targetRow, targetCol);
                        board.placePiece(new Pawn(opponentColor), targetSquare);
                    }
                }
            }
        }

        int[] startingCoordinates = board.parseCoordinates(position);

        Assertions.assertTrue(
                piece.getPossibleMoves(board, position).stream()
                        .allMatch(destination -> {
                            int[] destinationCoordinates = board.parseCoordinates(destination);

                            return respectsMovementGeometry(
                                    board,
                                    pieceType,
                                    color,
                                    startingCoordinates,
                                    destinationCoordinates
                            );
                        }),
                pieceType + " returned a destination outside its movement geometry"
        );
    }

    private void populateBoardWithPawns(
            Board board,
            int startingIndex,
            Map<Integer, PieceColor> occupiedSquares) {

        for (Map.Entry<Integer, PieceColor> entry : occupiedSquares.entrySet()) {
            int squareIndex = entry.getKey();

            if (squareIndex == startingIndex) {
                continue;
            }

            int occupiedRow = squareIndex / board.getColumnCount();
            int occupiedCol = squareIndex % board.getColumnCount();
            String occupiedSquare = board.getSquareName(occupiedRow, occupiedCol);

            board.placePiece(new Pawn(entry.getValue()), occupiedSquare);
        }
    }

    @Provide
    Arbitrary<Integer> rows() {
        Board board = new Board();

        return Arbitraries.integers()
                .between(0, board.getRowCount() - 1);
    }

    @Provide
    Arbitrary<Integer> columns() {
        Board board = new Board();

        return Arbitraries.integers()
                .between(0, board.getColumnCount() - 1);
    }

    @Provide
    Arbitrary<Map<Integer, PieceColor>> occupiedSquares() {
        Board board = new Board();

        int squareCount = board.getRowCount() * board.getColumnCount();

        return Arbitraries.maps(
                        Arbitraries.integers().between(0, squareCount - 1),
                        Arbitraries.of(PieceColor.values()))
                .ofMinSize(1)
                .ofMaxSize(Math.min(20, squareCount));
    }

    @Provide
    Arbitrary<PieceType> slidingPieceTypes() {
        return Arbitraries.of(
                PieceType.ROOK,
                PieceType.BISHOP,
                PieceType.QUEEN
        );
    }

    @Provide
    Arbitrary<Integer> directionIndexes() {
        return Arbitraries.integers()
                .between(0, getSlidingDirections(PieceType.QUEEN).length - 1);
    }

    @Provide
    Arbitrary<Integer> blockerDistances() {
        Board board = new Board();

        int row = board.getRowCount() / 2;
        int col = board.getColumnCount() / 2;

        int maxDistance = Math.min(
                Math.min(row, board.getRowCount() - 1 - row),
                Math.min(col, board.getColumnCount() - 1 - col)
        );

        return Arbitraries.integers().between(1, maxDistance - 1);
    }

    private boolean respectsMovementGeometry(
            Board board,
            PieceType pieceType,
            PieceColor color,
            int[] start,
            int[] destination) {

        int rowDifference = destination[0] - start[0];
        int colDifference = destination[1] - start[1];

        int absRow = Math.abs(rowDifference);
        int absCol = Math.abs(colDifference);

        return switch (pieceType) {
            case ROOK -> isStraightMove(rowDifference, colDifference);
            case BISHOP -> isDiagonalMove(absRow, absCol);
            case QUEEN -> isStraightMove(rowDifference, colDifference)
                    || isDiagonalMove(absRow, absCol);
            case KNIGHT -> isKnightMove(absRow, absCol);
            case KING -> isKingMove(absRow, absCol);
            case PAWN -> isPawnMove(board, color, start[0], rowDifference, absCol);
        };
    }

    private boolean isInsideBoard(Board board, int row, int col) {
        return row >= 0 && row < board.getRowCount()
                && col >= 0 && col < board.getColumnCount();
    }

    private boolean isStraightMove(int rowDifference, int colDifference) {
        return (rowDifference == 0 || colDifference == 0)
                && (rowDifference != 0 || colDifference != 0);
    }

    private boolean isDiagonalMove(int absRow, int absCol) {
        return absRow == absCol && absRow != 0;
    }

    private boolean isKnightMove(int absRow, int absCol) {
        return (absRow == 2 && absCol == 1)
                || (absRow == 1 && absCol == 2);
    }

    private boolean isKingMove(int absRow, int absCol) {
        return absRow <= 1 && absCol <= 1
                && (absRow != 0 || absCol != 0);
    }

    private boolean isPawnMove(
            Board board,
            PieceColor color,
            int startingRow,
            int rowDifference,
            int absCol) {

        int direction = color == PieceColor.WHITE ? -1 : 1;

        int initialRow = color == PieceColor.WHITE
                ? board.getRowCount() - 2
                : 1;

        boolean singleForwardMove = rowDifference == direction && absCol == 0;

        boolean doubleForwardMove = rowDifference == 2 * direction
                && absCol == 0
                && startingRow == initialRow;

        boolean diagonalCapture = rowDifference == direction && absCol == 1;

        return singleForwardMove || doubleForwardMove || diagonalCapture;
    }

    private int[][] getSlidingDirections(PieceType pieceType) {

        return switch (pieceType) {
            case ROOK -> new int[][]{
                    {-1, 0}, {1, 0},
                    {0, -1}, {0, 1}
            };

            case BISHOP -> new int[][]{
                    {-1, -1}, {-1, 1},
                    {1, -1}, {1, 1}
            };

            case QUEEN -> new int[][]{
                    {-1, 0}, {1, 0},
                    {0, -1}, {0, 1},
                    {-1, -1}, {-1, 1},
                    {1, -1}, {1, 1}
            };

            default -> throw new IllegalArgumentException(
                    "Not a sliding piece: " + pieceType
            );
        };
    }

    private void surroundKnightWithPawns(Board board, int row, int col) {

        int[][] adjacentOffsets = {
                {-1, -1}, {-1, 0}, {-1, 1},
                {0, -1},           {0, 1},
                {1, -1},  {1, 0},  {1, 1}
        };

        for (int[] offset : adjacentOffsets) {
            int adjacentRow = row + offset[0];
            int adjacentCol = col + offset[1];

            if (isInsideBoard(board, adjacentRow, adjacentCol)) {
                String adjacentSquare = board.getSquareName(adjacentRow, adjacentCol);
                board.placePiece(new Pawn(PieceColor.WHITE), adjacentSquare);
            }
        }
    }

    private void populateBoardWithAdditionalPieces(
            Board board,
            int startingIndex,
            Set<String> expectedMoves,
            Map<Integer, PieceColor> occupiedSquares) {

        for (Map.Entry<Integer, PieceColor> entry : occupiedSquares.entrySet()) {
            int squareIndex = entry.getKey();

            if (squareIndex != startingIndex) {
                int occupiedRow = squareIndex / board.getColumnCount();
                int occupiedCol = squareIndex % board.getColumnCount();
                String occupiedSquare = board.getSquareName(occupiedRow, occupiedCol);

                if (!expectedMoves.contains(occupiedSquare) && !board.isOccupied(occupiedSquare)) {
                    board.placePiece(new Pawn(entry.getValue()), occupiedSquare);
                }
            }
        }
    }

    private Piece createPiece(PieceType type, PieceColor color) {
        return switch (type) {
            case ROOK -> new Rook(color);
            case KNIGHT -> new Knight(color);
            case BISHOP -> new Bishop(color);
            case QUEEN -> new Queen(color);
            case KING -> new King(color);
            case PAWN -> new Pawn(color);
        };
    }
}