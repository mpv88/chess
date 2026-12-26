package sdm.running.chess;

import net.jqwik.api.*;
import org.junit.jupiter.api.Assertions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.HashSet;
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

        Assertions.assertTrue(
                piece.getPossibleMoves(board, position).stream()
                        .allMatch(destination -> {
                            int[] coordinates = board.parseCoordinates(destination);

                            return coordinates[0] >= 0 && coordinates[0] < board.getRowCount()
                                    && coordinates[1] >= 0 && coordinates[1] < board.getColumnCount();
                        }),
                "All possible moves must remain within board boundaries"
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

        // at least one reachable square is occupied by a friendly piece.
        var reachableSquares = piece.getPossibleMoves(board, position);

        Map<Integer, PieceColor> generatedSquares = new HashMap<>(occupiedSquares);

        if (!reachableSquares.isEmpty()) {
            int[] coordinates = board.parseCoordinates(reachableSquares.get(0));
            int destinationIndex = coordinates[0] * board.getColumnCount()
                    + coordinates[1];

            generatedSquares.put(destinationIndex, color);
        }

        // populate the board with the generated pieces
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

        // set a central starting position
        int row = board.getRowCount() / 2;
        int col = board.getColumnCount() / 2;

        String position = board.getSquareName(row, col);

        int[][] directions = getSlidingDirections(pieceType);

        // select a supported direction
        int[] direction = directions[directionIndex % directions.length];

        int rowStep = direction[0];
        int colStep = direction[1];

        // place the blocker
        int blockerRow = row + rowStep * blockerDistance;
        int blockerCol = col + colStep * blockerDistance;

        String blockerSquare = board.getSquareName(blockerRow, blockerCol);

        board.placePiece(new Pawn(blockerColor), blockerSquare);

        // collect all squares beyond the blocker
        List<String> squaresBeyondBlocker = new ArrayList<>();

        int nextRow = blockerRow + rowStep;
        int nextCol = blockerCol + colStep;

        while (nextRow >= 0 && nextRow < board.getRowCount()
                && nextCol >= 0 && nextCol < board.getColumnCount()) {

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

        // Always surround the knight with adjacent pawns so every jump is tested
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) {
                    continue;
                }

                int adjacentRow = row + dr;
                int adjacentCol = col + dc;

                if (adjacentRow >= 0 && adjacentRow < clutteredBoard.getRowCount()
                        && adjacentCol >= 0 && adjacentCol < clutteredBoard.getColumnCount()) {
                    String adjacentSquare = clutteredBoard.getSquareName(adjacentRow, adjacentCol);
                    clutteredBoard.placePiece(new Pawn(color), adjacentSquare);
                }
            }
        }

        int startingIndex = row * emptyBoard.getColumnCount() + col;

        // Place additional random pieces on non-starting, non-destination, unoccupied squares
        for (Map.Entry<Integer, PieceColor> entry : occupiedSquares.entrySet()) {
            int squareIndex = entry.getKey();

            if (squareIndex == startingIndex) {
                continue;
            }

            int occupiedRow = squareIndex / clutteredBoard.getColumnCount();
            int occupiedCol = squareIndex % clutteredBoard.getColumnCount();
            String occupiedSquare = clutteredBoard.getSquareName(occupiedRow, occupiedCol);

            if (!expectedMoves.contains(occupiedSquare) && !clutteredBoard.isOccupied(occupiedSquare)) {
                clutteredBoard.placePiece(new Pawn(entry.getValue()), occupiedSquare);
            }
        }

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
    void pawnMovementRespectsDirectionStartingPositionAndOccupancy(
            @ForAll PieceColor color,
            @ForAll("rows") int row,
            @ForAll("columns") int col,
            @ForAll("occupiedSquares") Map<Integer, PieceColor> occupiedSquares) {

        Board board = new Board();
        Piece pawn = new Pawn(color);
        String position = board.getSquareName(row, col);

        int startingIndex = row * board.getColumnCount() + col;

        // Populate board with random pieces on non-starting squares
        for (Map.Entry<Integer, PieceColor> entry : occupiedSquares.entrySet()) {
            int squareIndex = entry.getKey();

            if (squareIndex == startingIndex) {
                continue;
            }

            int occupiedRow = squareIndex / board.getColumnCount();
            int occupiedCol = squareIndex % board.getColumnCount();
            String occupiedSquare = board.getSquareName(occupiedRow, occupiedCol);

            if (!board.isOccupied(occupiedSquare)) {
                board.placePiece(new Pawn(entry.getValue()), occupiedSquare);
            }
        }

        int direction = color == PieceColor.WHITE ? -1 : 1;
        int startingRow = color == PieceColor.WHITE ? board.getRowCount() - 2 : 1;

        List<String> moves = pawn.getPossibleMoves(board, position);

        for (String destination : moves) {
            int[] dest = board.parseCoordinates(destination);
            int rowDiff = dest[0] - row;
            int colDiff = Math.abs(dest[1] - col);
            Piece target = board.getPieceAt(destination);

            if (colDiff == 0) {
                // Forward move: must go in the pawn's direction and land on an empty square
                boolean isSingleStep = rowDiff == direction;
                boolean isDoubleStep = rowDiff == 2 * direction && row == startingRow;

                Assertions.assertTrue(
                        isSingleStep || isDoubleStep,
                        "Pawn forward move must be 1 step, or 2 steps from its starting rank"
                );
                Assertions.assertNull(
                        target,
                        "Pawn cannot move forward onto an occupied square"
                );

                if (isDoubleStep) {
                    String intermediateSquare = board.getSquareName(row + direction, col);
                    Assertions.assertFalse(
                            board.isOccupied(intermediateSquare),
                            "Pawn cannot jump over a piece during its two-square advance"
                    );
                }
            } else {
                // Diagonal move: must be 1 step diagonally forward onto an opponent piece
                Assertions.assertTrue(
                        rowDiff == direction && colDiff == 1,
                        "Pawn diagonal move must be exactly 1 square forward-diagonally"
                );
                Assertions.assertTrue(
                        target != null && target.getColor() != color,
                        "Pawn can only move diagonally to capture an opponent piece"
                );
            }
        }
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

        // diagonal pawn captures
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
            case ROOK ->
                    (rowDifference == 0 || colDifference == 0)
                            && (absRow != 0 || absCol != 0);

            case BISHOP ->
                    absRow == absCol && absRow != 0;

            case QUEEN ->
                    ((rowDifference == 0 || colDifference == 0)
                            || absRow == absCol)
                            && (absRow != 0 || absCol != 0);

            case KNIGHT ->
                    (absRow == 2 && absCol == 1)
                            || (absRow == 1 && absCol == 2);

            case KING ->
                    absRow <= 1 && absCol <= 1
                            && (absRow != 0 || absCol != 0);

            case PAWN -> {
                int direction = color == PieceColor.WHITE ? -1 : 1;

                int startingRow = color == PieceColor.WHITE
                        ? board.getRowCount() - 2
                        : 1;

                yield (rowDifference == direction && absCol == 0)
                        || (rowDifference == 2 * direction
                        && absCol == 0
                        && start[0] == startingRow)
                        || (rowDifference == direction && absCol == 1);
            }
        };
    }

    private int[][] getSlidingDirections(PieceType pieceType) {

        return switch (pieceType) {
            case ROOK -> new int[][] {
                    {-1, 0}, {1, 0},
                    {0, -1}, {0, 1}
            };

            case BISHOP -> new int[][] {
                    {-1, -1}, {-1, 1},
                    {1, -1}, {1, 1}
            };

            case QUEEN -> new int[][] {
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