package sdm.running.chess;

import java.util.List;

public class Pawn extends Piece {

    public Pawn(PieceColor color) {
        super(PieceType.PAWN, color);
    }

    @Override
    public List<String> getPossibleMoves(Board board, String position) {
        throw new UnsupportedOperationException("Movement calculation not implemented yet");
    }
}
