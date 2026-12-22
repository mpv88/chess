package sdm.running.chess;

import java.util.List;

public class Bishop extends Piece {

    public Bishop(PieceColor color) {
        super(PieceType.BISHOP, color);
    }

    @Override
    public List<String> getPossibleMoves(Board board, String position) {
        throw new UnsupportedOperationException("Movement calculation not implemented yet");
    }
}
