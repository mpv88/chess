package sdm.running.chess;

public class MoveExecutor {

    public void execute(Board board, Move move) {
        Piece piece = board.getPieceAt(move.from());

        board.removePiece(move.from());
        board.removePiece(move.to());
        board.placePiece(piece, move.to());
    }
}