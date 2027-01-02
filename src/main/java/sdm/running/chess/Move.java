package sdm.running.chess;

import java.util.Optional;

public record Move(
        Square from,
        Square to,
        Optional<PieceType> promotion) {

    public Move {
        if (promotion == null) {
            throw new IllegalArgumentException("Promotion cannot be null");
        }
    }
}