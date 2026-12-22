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

    @ParameterizedTest
    @EnumSource(PieceColor.class)
    void shouldRenderPawnAccordingToColor(PieceColor color) {
        Piece piece = new Piece(PieceType.PAWN, color);
        String expected = color == PieceColor.WHITE ? "P" : "p";

        assertEquals(expected, piece.getSymbol());
    }

    @ParameterizedTest
    @EnumSource(PieceColor.class)
    void shouldRenderRookAccordingToColor(PieceColor color) {
        Piece piece = new Piece(PieceType.ROOK, color);
        String expected = color == PieceColor.WHITE ? "R" : "r";

        assertEquals(expected, piece.getSymbol());
    }

    @ParameterizedTest
    @EnumSource(PieceColor.class)
    void shouldRenderKnightAccordingToColor(PieceColor color) {
        Piece piece = new Piece(PieceType.KNIGHT, color);
        String expected = color == PieceColor.WHITE ? "N" : "n";

        assertEquals(expected, piece.getSymbol());
    }

    @ParameterizedTest
    @EnumSource(PieceColor.class)
    void shouldRenderBishopAccordingToColor(PieceColor color) {
        Piece piece = new Piece(PieceType.BISHOP, color);
        String expected = color == PieceColor.WHITE ? "B" : "b";

        assertEquals(expected, piece.getSymbol());
    }

    @ParameterizedTest
    @EnumSource(PieceColor.class)
    void shouldRenderQueenAccordingToColor(PieceColor color) {
        Piece piece = new Piece(PieceType.QUEEN, color);
        String expected = color == PieceColor.WHITE ? "Q" : "q";

        assertEquals(expected, piece.getSymbol());
    }

    @ParameterizedTest
    @EnumSource(PieceColor.class)
    void shouldRenderKingAccordingToColor(PieceColor color) {
        Piece piece = new Piece(PieceType.KING, color);
        String expected = color == PieceColor.WHITE ? "K" : "k";

        assertEquals(expected, piece.getSymbol());
    }

}