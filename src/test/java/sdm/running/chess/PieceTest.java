package sdm.running.chess;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PieceTest {

    @ParameterizedTest
    @EnumSource(PieceType.class)
    void shouldStoreValidPieceType(PieceType type) {
        Piece piece = new Piece(type);

        assertEquals(type, piece.getType());
    }

    @ParameterizedTest
    @EnumSource(PieceColor.class)
    void shouldStoreValidPieceColor(PieceColor color) {
        Piece piece = new Piece(PieceType.PAWN, color);

        assertEquals(color, piece.getColor());
    }
}