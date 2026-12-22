package sdm.running.chess;

import java.util.List;

public class King extends Piece {

    public King(PieceColor color) {
        super(PieceType.KING, color);
    }

    @Override
    public List<String> getPossibleMoves(Board board, String position) {
        throw new UnsupportedOperationException("Movement calculation not implemented yet");
    }
}
