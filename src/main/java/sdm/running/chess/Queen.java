package sdm.running.chess;

import java.util.List;

public class Queen extends Piece {

    public Queen(PieceColor color) {
        super(PieceType.QUEEN, color);
    }

    @Override
    public List<String> getPossibleMoves(Board board, String position) {
        throw new UnsupportedOperationException("Movement calculation not implemented yet");
    }
}
