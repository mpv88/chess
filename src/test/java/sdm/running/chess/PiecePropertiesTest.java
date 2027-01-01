package sdm.running.chess;

import net.jqwik.api.*;
import org.junit.jupiter.api.Assertions;

import java.util.HashMap;
import java.util.Map;

class PiecePropertiesTest {

    private static final int MAX_ADDITIONAL_OCCUPIED_SQUARES = 20;

    @Property
    void allPossibleMovesAreWithinBoardBounds(
            @ForAll PieceType pieceType,
            @ForAll PieceColor color,
            @ForAll("rows") int row,
            @ForAll("columns") int col) {

        Board board = new Board();

        Piece piece = createPiece(pieceType, color);
        Square position = new Square(row, col);

        Assertions.assertTrue(
                piece.getPossibleMoves(board, position).stream()
                        .allMatch(destination -> board.isInsideBoard(
                                destination.row(),
                                destination.column())),
                "All possible moves must remain within board bounds"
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
        Square position = new Square(row, col);

        int startingIndex = row * board.getColumnCount() + col;

        // At least one reachable square is occupied by a friendly piece
        var reachableSquares = piece.getPossibleMoves(board, position);

        Map<Integer, PieceColor> generatedSquares = new HashMap<>(occupiedSquares);

        if (!reachableSquares.isEmpty()) {
            Square destination = reachableSquares.getFirst();

            int destinationIndex = destination.row() * board.getColumnCount()
                    + destination.column();

            generatedSquares.put(destinationIndex, color);
        }

        // Populate the board with the generated pieces
        for (Map.Entry<Integer, PieceColor> entry : generatedSquares.entrySet()) {
            int squareIndex = entry.getKey();

            if (squareIndex != startingIndex) {
                int occupiedRow = squareIndex / board.getColumnCount();
                int occupiedCol = squareIndex % board.getColumnCount();

                Square square = new Square(occupiedRow, occupiedCol);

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
    void possibleMovesRespectPieceMovementGeometry(
            @ForAll PieceType pieceType,
            @ForAll PieceColor color,
            @ForAll("rows") int row,
            @ForAll("columns") int col) {

        Board board = new Board();

        Piece piece = createPiece(pieceType, color);
        Square position = new Square(row, col);

        // Diagonal pawn captures
        if (pieceType == PieceType.PAWN) {
            int direction = color == PieceColor.WHITE ? -1 : 1;
            int targetRow = row + direction;

            if (board.isInsideBoard(targetRow, col)) {
                PieceColor opponentColor = color == PieceColor.WHITE
                        ? PieceColor.BLACK
                        : PieceColor.WHITE;

                for (int targetCol : new int[]{col - 1, col + 1}) {
                    if (board.isInsideBoard(targetRow, targetCol)) {
                        Square targetSquare = new Square(targetRow, targetCol);
                        board.placePiece(new Pawn(opponentColor), targetSquare);
                    }
                }
            }
        }

        Assertions.assertTrue(
                piece.getPossibleMoves(board, position).stream()
                        .allMatch(destination -> respectsMovementGeometry(
                                board,
                                pieceType,
                                color,
                                position,
                                destination
                        )),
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
                .ofMaxSize(Math.min(MAX_ADDITIONAL_OCCUPIED_SQUARES, squareCount));
    }

    private boolean respectsMovementGeometry(
            Board board,
            PieceType pieceType,
            PieceColor color,
            Square start,
            Square destination) {

        int rowDifference = destination.row() - start.row();
        int colDifference = destination.column() - start.column();

        int absRow = Math.abs(rowDifference);
        int absCol = Math.abs(colDifference);

        return switch (pieceType) {
            case ROOK -> isStraightMove(rowDifference, colDifference);
            case BISHOP -> isDiagonalMove(absRow, absCol);
            case QUEEN -> isStraightMove(rowDifference, colDifference)
                    || isDiagonalMove(absRow, absCol);
            case KNIGHT -> isKnightMove(absRow, absCol);
            case KING -> isKingMove(absRow, absCol);
            case PAWN -> isPawnMove(board, color, start.row(), rowDifference, absCol);
        };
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