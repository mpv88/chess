package sdm.running.chess;

public class Queen extends SlidingPiece {

    private static final int[][] DIRECTIONS = {
            {-1, 0},  // Up
            {1, 0},   // Down
            {0, -1},  // Left
            {0, 1},   // Right
            {-1, -1}, // Up-Left
            {-1, 1},  // Up-Right
            {1, -1},  // Down-Left
            {1, 1}    // Down-Right
    };

    public Queen(PieceColor color) {
        super(PieceType.QUEEN, color, DIRECTIONS);
    }
}