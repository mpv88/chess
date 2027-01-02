package sdm.running.chess;

public class MoveExecutor {

    private final PieceFactory pieceFactory = new PieceFactory();

    public void execute(GameState gameState, Move move) {
        Board board = gameState.getBoard();
        Piece piece = board.getPieceAt(move.from());

        if (isCastlingMove(piece, move)) {
            executeCastling(board, move);
            return;
        }

        board.removePiece(move.from());
        board.removePiece(move.to());

        if (move.promotion().isPresent()) {
            piece = pieceFactory.createPiece(
                    move.promotion().get(),
                    piece.getColor());
        }

        board.placePiece(piece, move.to());
    }

    private boolean isCastlingMove(Piece piece, Move move) {
        return piece instanceof King
                && isKingOnStartingSquare(piece, move.from())
                && isCastlingDestination(piece, move.to());
    }

    private boolean isKingOnStartingSquare(Piece piece, Square square) {
        return square.row() == getStartingRow(piece.getColor())
                && square.column() == 4;
    }

    private boolean isCastlingDestination(Piece piece, Square square) {
        return square.row() == getStartingRow(piece.getColor())
                && (isKingSideDestination(square)
                || isQueenSideDestination(square));
    }

    private boolean isKingSideDestination(Square square) {
        return square.column() == 6;
    }

    private boolean isQueenSideDestination(Square square) {
        return square.column() == 2;
    }

    private int getStartingRow(PieceColor color) {
        return color == PieceColor.WHITE ? 7 : 0;
    }

    private void executeCastling(Board board, Move move) {
        boolean kingSide = isKingSideDestination(move.to());

        Square rookFrom = new Square(
                move.from().row(),
                kingSide ? 7 : 0);

        Square rookTo = new Square(
                move.from().row(),
                kingSide ? 5 : 3);

        Piece king = board.removePiece(move.from());
        Piece rook = board.removePiece(rookFrom);

        board.placePiece(king, move.to());
        board.placePiece(rook, rookTo);
    }
}