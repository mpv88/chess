package sdm.running.chess;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SquareTest {

    @Test
    void shouldCreateSquareFromValidCoordinates() {
        Square square = new Square(3, 4);

        assertEquals(3, square.row());
    }

    @Test
    void shouldRejectNegativeRow() {
        assertThrows(IllegalArgumentException.class, () -> new Square(-1, 0));
    }

    @Test
    void shouldRejectRowOutsideBoard() {
        assertThrows(IllegalArgumentException.class, () -> new Square(8, 0));
    }

    @Test
    void shouldRejectNegativeColumn() {
        assertThrows(IllegalArgumentException.class, () -> new Square(0, -1));
    }

    @Test
    void shouldRejectColumnOutsideBoard() {
        assertThrows(IllegalArgumentException.class, () -> new Square(0, 8));
    }

    @Test
    void shouldConvertNotationToCoordinates() {
        Square square = Square.fromNotation("e4");

        assertEquals(new Square(4, 4), square);
    }

    @Test
    void shouldConvertCoordinatesToNotation() {
        Square square = new Square(4, 4);

        assertEquals("e4", square.toNotation());
    }

    @Test
    void shouldRejectNullNotation() {
        assertThrows(IllegalArgumentException.class, () -> Square.fromNotation(null));
    }

    @Test
    void shouldRejectNotationWithInvalidLength() {
        assertThrows(IllegalArgumentException.class, () -> Square.fromNotation("e"));
    }

    @Test
    void shouldRejectInvalidFile() {
        assertThrows(IllegalArgumentException.class, () -> Square.fromNotation("i4"));
    }

    @Test
    void shouldRejectInvalidRank() {
        assertThrows(IllegalArgumentException.class, () -> Square.fromNotation("e9"));
    }

    @Test
    void shouldRejectUppercaseNotation() {
        assertThrows(IllegalArgumentException.class, () -> Square.fromNotation("E4"));
    }
}