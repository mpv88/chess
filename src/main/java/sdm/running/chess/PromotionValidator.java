package sdm.running.chess;

public class PromotionValidator {

    public void validate(Piece piece, Move move) {
        if (!(piece instanceof Pawn)) {
            validateNotRequested(move);
            return;
        }

        boolean reachesFinalRank = piece.getColor() == PieceColor.WHITE
                ? move.to().row() == 0
                : move.to().row() == 7;

        if (!reachesFinalRank) {
            validateNotRequested(move);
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

    public void validateNotRequested(Move move) {
        if (move.promotion().isPresent()) {
            throw new IllegalArgumentException(
                    "Promotion is not applicable to this move");
        }
    }
}