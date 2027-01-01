package sdm.running.chess;

import java.util.ArrayList;
import java.util.List;

public class Knight extends Piece {

    private static final int[][] DIRECTIONS = {
            {-2, -1}, {-2, 1},
            {-1, -2}, {-1, 2},
            {1, -2},  {1, 2},
            {2, -1},  {2, 1}
    };

    public Knight(PieceColor color) {
        super(PieceType.KNIGHT, color);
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

            if (!isInsideBoard(board, newRow, newCol)) {
                continue;
            }

            String square = board.getSquareName(newRow, newCol);
            Piece target = board.getPieceAt(square);

            if (!isFriendlyPiece(target)) {
                possibleMoves.add(square);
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