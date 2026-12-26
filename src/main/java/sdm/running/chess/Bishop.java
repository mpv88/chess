package sdm.running.chess;

public class Bishop extends SlidingPiece {

    private static final int[][] DIRECTIONS = {
            {-1, -1}, // Up-Left
            {-1, 1},  // Up-Right
            {1, -1},  // Down-Left
            {1, 1}    // Down-Right
    };

    public Bishop(PieceColor color) {
        super(PieceType.BISHOP, color, DIRECTIONS);
    }
}