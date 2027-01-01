package sdm.running.chess;

import java.util.ArrayList;
import java.util.List;

public class King extends Piece {

    private static final int[][] DIRECTIONS = {
            {-1, 0},
            {1, 0},
            {0, -1},
            {0, 1},
            {-1, -1},
            {-1, 1},
            {1, -1},
            {1, 1}
    };

    public King(PieceColor color) {
        super(PieceType.KING, color);
    }

    @Override
    public List<Square> getPossibleMoves(Board board, Square position) {
        List<Square> possibleMoves = new ArrayList<>();

        for (int[] direction : DIRECTIONS) {
            int newRow = position.row() + direction[0];
            int newCol = position.column() + direction[1];

            if (board.isInsideBoard(newRow, newCol)) {
                Square square = new Square(newRow, newCol);
                Piece target = board.getPieceAt(square);

                if (!isFriendlyPiece(target)) {
                    possibleMoves.add(square);
                }
            }
        }

        return possibleMoves;
    }

    @Override
    public boolean canAttack(Board board, Square from, Square targetSquare) {
        int rowDifference = targetSquare.row() - from.row();
        int colDifference = targetSquare.column() - from.column();

        for (int[] direction : DIRECTIONS) {
            if (rowDifference == direction[0] && colDifference == direction[1]) {
                return true;
            }
        }

        return false;
    }
}