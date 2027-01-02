package sdm.running.chess;

public class MoveExecutor {

    private final PieceFactory pieceFactory = new PieceFactory();

    public void execute(Board board, Move move) {
        Piece piece = board.getPieceAt(move.from());

        board.removePiece(move.from());
        board.removePiece(move.to());

        if (move.promotion().isPresent()) {
            piece = pieceFactory.createPiece(
                    move.promotion().get(),
                    piece.getColor());
        }

        board.placePiece(piece, move.to());
    }
}