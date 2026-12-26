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

            if (newRow < 0 || newRow >= board.getRowCount()
                    || newCol < 0 || newCol >= board.getColumnCount()) {
                continue;
            }

            String square = board.getSquareName(newRow, newCol);
            Piece target = board.getPieceAt(square);

            if (target == null || target.getColor() != this.getColor()) {
                possibleMoves.add(square);
            }
        }

        return possibleMoves;
    }
}
