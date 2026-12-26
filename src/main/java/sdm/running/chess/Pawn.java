package sdm.running.chess;

import java.util.ArrayList;
import java.util.List;

public class Pawn extends Piece {

    public Pawn(PieceColor color) {
        super(PieceType.PAWN, color);
    }

    private void addForwardMoves(
            Board board, int[] coordinates, int direction,
            List<String> possibleMoves) {

        int row = coordinates[0];
        int col = coordinates[1];
        int newRow = row + direction;

        if (newRow < 0 || newRow >= board.getRowCount()) {
            return;
        }

        String square = board.getSquareName(newRow, col);
        if (board.getPieceAt(square) != null) {
            return;
        }

        possibleMoves.add(square);

        int startingRow = getColor() == PieceColor.WHITE
                ? board.getRowCount() - 2
                : 1;

        int twoStepRow = newRow + direction;

        if (row != startingRow || twoStepRow < 0 || twoStepRow >= board.getRowCount()) {
            return;
        }

        String twoStepSquare = board.getSquareName(twoStepRow, col);
        if (board.getPieceAt(twoStepSquare) == null) {
            possibleMoves.add(twoStepSquare);
        }
    }

    private void addDiagonalCaptures(
            Board board, int[] coordinates, int direction,
            List<String> possibleMoves) {

        int newRow = coordinates[0] + direction;
        int col = coordinates[1];

        if (newRow < 0 || newRow >= board.getRowCount()) {
            return;
        }

        int[] diagonalColumns = {col - 1, col + 1};

        for (int newCol : diagonalColumns) {
            if (newCol < 0 || newCol >= board.getColumnCount()) {
                continue;
            }

            String square = board.getSquareName(newRow, newCol);
            Piece target = board.getPieceAt(square);

            if (target != null && target.getColor() != getColor()) {
                possibleMoves.add(square);
            }
        }
    }

    @Override
    public List<String> getPossibleMoves(Board board, String position) {

        List<String> possibleMoves = new ArrayList<>();
        int[] coordinates = board.parseCoordinates(position);
        int direction = getColor() == PieceColor.WHITE ? -1 : 1;

        addForwardMoves(board, coordinates, direction, possibleMoves);
        addDiagonalCaptures(board, coordinates, direction, possibleMoves);
        return possibleMoves;
    }
}