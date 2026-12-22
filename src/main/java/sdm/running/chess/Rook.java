package sdm.running.chess;

import java.util.List;

public class Rook extends Piece {

    public Rook(PieceColor color) {
        super(PieceType.ROOK, color);
    }

    @Override
    public List<String> getPossibleMoves(Board board, String position) {
        throw new UnsupportedOperationException("Movement calculation not implemented yet");
    }
}