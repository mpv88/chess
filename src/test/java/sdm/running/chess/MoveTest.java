package sdm.running.chess;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MoveTest {

    @Test
    void shouldStoreSourceSquare() {
        Move move = new Move(
                Square.fromNotation("e2"),
                Square.fromNotation("e4"),
                null
        );

        assertEquals(Square.fromNotation("e2"), move.from());
    }

    @Test
    void shouldStoreDestinationSquare() {
        Move move = new Move(
                Square.fromNotation("e2"),
                Square.fromNotation("e4"),
                null
        );

        assertEquals(Square.fromNotation("e4"), move.to());
    }

    @Test
    void shouldHaveNoPromotionChoice() {
        Move move = new Move(
                Square.fromNotation("e2"),
                Square.fromNotation("e4"),
                null
        );

        assertNull(move.promotion());
    }

    @Test
    void shouldStorePromotionChoice() {
        Move move = new Move(
                Square.fromNotation("e7"),
                Square.fromNotation("e8"),
                PieceType.QUEEN
        );

        assertEquals(PieceType.QUEEN, move.promotion());
    }

    @Test
    void shouldBeEqualIfIdentical() {
        Move move1 = new Move(
                Square.fromNotation("e2"),
                Square.fromNotation("e4"),
                null
        );
        Move move2 = new Move(
                Square.fromNotation("e2"),
                Square.fromNotation("e4"),
                null
        );

        assertEquals(move1, move2);
    }
}