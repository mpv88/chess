package sdm.running.chess;

public class MoveValidator {

    private final AttackDetector attackDetector = new AttackDetector();
    private final MoveExecutor moveExecutor = new MoveExecutor();

    public void validate(GameState gameState, Move move) {
        Board board = gameState.getBoard();
        PieceColor currentTurn = gameState.getCurrentTurn();

        Piece piece = board.getPieceAt(move.from());

        if (piece == null) {
            throw new IllegalArgumentException("No piece at " + move.from());
        }

        if (piece.getColor() != currentTurn) {
            throw new IllegalArgumentException("It is " + currentTurn + "'s turn");
        }

        if (!piece.getPossibleMoves(board, move.from()).contains(move.to())) {
            throw new IllegalArgumentException(
                    "Illegal move from " + move.from() + " to " + move.to());
        }

        validatePromotion(piece, move);

        GameState hypotheticalState = gameState.copy();
        moveExecutor.execute(hypotheticalState, move);

        if (attackDetector.isKingInCheck(
                hypotheticalState.getBoard(),
                currentTurn)) {

            throw new IllegalArgumentException(
                    "Move from " + move.from() + " to " + move.to()
                            + " leaves the king in check");
        }
    }

    private void validatePromotion(Piece piece, Move move) {
        if (!(piece instanceof Pawn)) {
            rejectPromotionIfSpecified(move);
            return;
        }

        boolean reachesFinalRank = piece.getColor() == PieceColor.WHITE
                ? move.to().row() == 0
                : move.to().row() == 7;

        if (!reachesFinalRank) {
            rejectPromotionIfSpecified(move);
            return;
        }

        if (move.promotion().isEmpty()) {
            throw new IllegalArgumentException(
                    "Pawn promotion choice is required");
        }

        PieceType promotion = move.promotion().get();

        boolean validPromotion = switch (promotion) {
            case QUEEN, ROOK, BISHOP, KNIGHT -> true;
            default -> false;
        };

        if (!validPromotion) {
            throw new IllegalArgumentException(
                    "Invalid promotion choice: " + promotion);
        }
    }

    private void rejectPromotionIfSpecified(Move move) {
        if (move.promotion().isPresent()) {
            throw new IllegalArgumentException(
                    "Promotion is not applicable to this move");
        }
    }
}