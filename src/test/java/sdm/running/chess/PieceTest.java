package sdm.running.chess;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PieceTest {

    @Test
    void shouldRejectNullPieceColor() {
        assertThrows(IllegalArgumentException.class, () -> new Piece(PieceType.PAWN, null));
    }

    @Test
    void shouldRejectNullPieceType() {
        assertThrows(IllegalArgumentException.class, () -> new Piece(null, PieceColor.WHITE));
    }

    @ParameterizedTest
    @EnumSource(PieceColor.class)
    void shouldStoreValidPieceColor(PieceColor color) {
        Piece piece = new Piece(PieceType.PAWN, color);
        assertEquals(color, piece.getColor());
    }

    @ParameterizedTest
    @EnumSource(PieceType.class)
    void shouldStoreValidPieceType(PieceType type) {
        Piece piece = new Piece(type, PieceColor.WHITE);
        assertEquals(type, piece.getType());
    }

}