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
    public List<String> getPossibleMoves(Board board, String position) {
        List<String> possibleMoves = new ArrayList<>();
        int[] coordinates = board.parseCoordinates(position);
        int row = coordinates[0];
        int col = coordinates[1];

        for (int[] direction : DIRECTIONS) {
            int newRow = row + direction[0];
            int newCol = col + direction[1];

            if (isInsideBoard(board, newRow, newCol)) {
                String square = board.getSquareName(newRow, newCol);
                Piece target = board.getPieceAt(square);

                if (!isFriendlyPiece(target)) {
                    possibleMoves.add(square);
                }
            }
        }

        return possibleMoves;
    }

    @Override
    public boolean canAttack(Board board, String from, String targetSquare) {
        int[] fromCoordinates = board.parseCoordinates(from);
        int[] targetCoordinates = board.parseCoordinates(targetSquare);

        int rowDifference = targetCoordinates[0] - fromCoordinates[0];
        int colDifference = targetCoordinates[1] - fromCoordinates[1];

        for (int[] direction : DIRECTIONS) {
            if (rowDifference == direction[0] && colDifference == direction[1]) {
                return true;
            }
        }

        return false;
    }
}