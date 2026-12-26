package sdm.running.chess;

public class Rook extends SlidingPiece {

    private static final int[][] DIRECTIONS = {
            {-1, 0}, // Up
            {1, 0},  // Down
            {0, -1}, // Left
            {0, 1}   // Right
    };

    public Rook(PieceColor color) {
        super(PieceType.ROOK, color, DIRECTIONS);
    }
}