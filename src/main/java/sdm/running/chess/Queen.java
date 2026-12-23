package sdm.running.chess;

import java.util.ArrayList;
import java.util.List;

public class Queen extends Piece {

    public Queen(PieceColor color) {
        super(PieceType.QUEEN, color);
    }

    @Override
    public List<String> getPossibleMoves(Board board, String position) {

        int[][] directions = {
                {-1, 0},  // Up
                {1, 0},   // Down
                {0, -1},  // Left
                {0, 1},   // Right
                {-1, -1}, // Up-Left
                {-1, 1},  // Up-Right
                {1, -1},  // Down-Left
                {1, 1}    // Down-Right
        };

        List<String> possibleMoves = new ArrayList<>();
        int[] coordinates = board.parseCoordinates(position);
        int row = coordinates[0];
        int col = coordinates[1];

        for (int[] direction : directions) {
            int newRow = row + direction[0];
            int newCol = col + direction[1];

            while (newRow >= 0 && newRow < board.getRowCount()
                    && newCol >= 0 && newCol < board.getColumnCount()) {

                String square = board.getSquareName(newRow, newCol);
                Piece target = board.getPieceAt(square);

                if (target == null) {
                    possibleMoves.add(square);
                } else {
                    if (target.getColor() != this.getColor()) {
                        possibleMoves.add(square);
                    }
                    break;
                }

                newRow += direction[0];
                newCol += direction[1];
            }
        }

        return possibleMoves;
    }
}