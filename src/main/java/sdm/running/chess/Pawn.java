package sdm.running.chess;

import java.util.ArrayList;
import java.util.List;

public class Pawn extends Piece {

    public Pawn(PieceColor color) {
        super(PieceType.PAWN, color);
    }

    private void addForwardMoves(
            Board board, Square position, int direction,
            List<Square> possibleMoves) {

        int row = position.row();
        int column = position.column();
        int newRow = row + direction;

        if (!board.isInsideBoard(newRow, column)) {
            return;
        }

        Square square = new Square(newRow, column);

        if (board.isOccupied(square)) {
            return;
        }

        possibleMoves.add(square);

        int startingRow = getColor() == PieceColor.WHITE
                ? board.getRowCount() - 2
                : 1;

        int twoStepRow = newRow + direction;

        if (row != startingRow || !board.isInsideBoard(twoStepRow, column)) {
            return;
        }

        Square twoStepSquare = new Square(twoStepRow, column);

        if (!board.isOccupied(twoStepSquare)) {
            possibleMoves.add(twoStepSquare);
        }
    }

    private void addDiagonalCaptures(
            Board board, Square position, int direction,
            List<Square> possibleMoves) {

        int newRow = position.row() + direction;
        int column = position.column();

        if (!board.isInsideBoard(newRow, column)) {
            return;
        }

        int[] diagonalColumns = {column - 1, column + 1};

        for (int newColumn : diagonalColumns) {
            if (!board.isInsideBoard(newRow, newColumn)) {
                continue;
            }

            Square square = new Square(newRow, newColumn);
            Piece target = board.getPieceAt(square);

            if (isOpponentPiece(target)) {
                possibleMoves.add(square);
            }
        }
    }

    @Override
    public List<Square> getPossibleMoves(Board board, Square position) {
        List<Square> possibleMoves = new ArrayList<>();
        int direction = getColor() == PieceColor.WHITE ? -1 : 1;

        addForwardMoves(board, position, direction, possibleMoves);
        addDiagonalCaptures(board, position, direction, possibleMoves);

        return possibleMoves;
    }

    @Override
    public boolean canAttack(Board board, Square from, Square targetSquare) {
        int direction = getColor() == PieceColor.WHITE ? -1 : 1;

        int rowDifference = targetSquare.row() - from.row();
        int columnDifference = Math.abs(targetSquare.column() - from.column());

        return rowDifference == direction && columnDifference == 1;
    }
}