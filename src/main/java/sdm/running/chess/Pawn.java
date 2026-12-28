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

        if (!isInsideBoard(board, newRow, col)) {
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

        if (row != startingRow || !isInsideBoard(board, twoStepRow, col)) {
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

        if (!isInsideBoard(board, newRow, col)) {
            return;
        }

        int[] diagonalColumns = {col - 1, col + 1};

        for (int newCol : diagonalColumns) {
            if (!isInsideBoard(board, newRow, newCol)) {
                continue;
            }

            String square = board.getSquareName(newRow, newCol);
            Piece target = board.getPieceAt(square);

            if (isOpponentPiece(target)) {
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

    @Override
    public boolean canAttack(Board board, String from, String targetSquare) {
        int[] fromCoords = board.parseCoordinates(from);
        int[] targetCoords = board.parseCoordinates(targetSquare);

        int direction = (getColor() == PieceColor.WHITE) ? -1 : 1;
        int rowDiff = targetCoords[0] - fromCoords[0];
        int colDiff = Math.abs(targetCoords[1] - fromCoords[1]);

        return rowDiff == direction && colDiff == 1;
    }
}