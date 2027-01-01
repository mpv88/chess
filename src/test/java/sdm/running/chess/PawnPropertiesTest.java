package sdm.running.chess;

import net.jqwik.api.*;
import org.junit.jupiter.api.Assertions;

import java.util.List;
import java.util.Map;

class PawnPropertiesTest {

    private static final int MAX_ADDITIONAL_OCCUPIED_SQUARES = 20;

    @Property
    void pawnForwardMovesRespectDirectionAndOccupancy(
            @ForAll PieceColor color,
            @ForAll("rows") int row,
            @ForAll("columns") int column,
            @ForAll("occupiedSquares") Map<Integer, PieceColor> occupiedSquares) {

        Board board = new Board();
        Piece pawn = new Pawn(color);
        Square position = new Square(row, column);

        int startingIndex = row * board.getColumnCount() + column;
        populateBoardWithPawns(board, startingIndex, occupiedSquares);

        int direction = color == PieceColor.WHITE ? -1 : 1;
        int startingRow = color == PieceColor.WHITE ? board.getRowCount() - 2 : 1;

        List<Square> moves = pawn.getPossibleMoves(board, position);

        boolean validForwardMoves = moves.stream()
                .filter(destination -> destination.column() == column)
                .allMatch(destination -> {
                    int destinationRow = destination.row();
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
                        Square intermediateSquare = new Square(row + direction, column);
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
            @ForAll("columns") int column,
            @ForAll("occupiedSquares") Map<Integer, PieceColor> occupiedSquares) {

        Board board = new Board();
        Piece pawn = new Pawn(color);
        Square position = new Square(row, column);

        int startingIndex = row * board.getColumnCount() + column;
        populateBoardWithPawns(board, startingIndex, occupiedSquares);

        int direction = color == PieceColor.WHITE ? -1 : 1;

        List<Square> moves = pawn.getPossibleMoves(board, position);

        boolean validDiagonalMoves = moves.stream()
                .filter(destination -> destination.column() != column)
                .allMatch(destination -> {
                    int rowDifference = destination.row() - row;
                    int columnDifference = Math.abs(destination.column() - column);

                    Piece target = board.getPieceAt(destination);

                    boolean isDiagonalStep = rowDifference == direction
                            && columnDifference == 1;

                    boolean isOpponentPiece = target != null
                            && target.getColor() != color;

                    return isDiagonalStep && isOpponentPiece;
                });

        Assertions.assertTrue(
                validDiagonalMoves,
                "Pawn diagonal moves must capture an opponent one square forward"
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
            int occupiedColumn = squareIndex % board.getColumnCount();
            Square occupiedSquare = new Square(occupiedRow, occupiedColumn);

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
                .ofMaxSize(Math.min(MAX_ADDITIONAL_OCCUPIED_SQUARES, squareCount));
    }
}