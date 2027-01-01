package sdm.running.chess;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class MoveTest {

    @Test
    void shouldStoreSourceSquare() {
        Move move = new Move("e2", "e4", null);

        assertEquals("e2", move.from());
    }

    @Test
    void shouldStoreDestinationSquare() {
        Move move = new Move("e2", "e4", null);

        assertEquals("e4", move.to());
    }

    @Test
    void shouldHaveNoPromotionChoice() {
        Move move = new Move("e2", "e4", null);

        assertNull(move.promotion());
    }

    @Test
    void shouldStorePromotionChoice() {
        Move move = new Move("e7", "e8", PieceType.QUEEN);

        assertEquals(PieceType.QUEEN, move.promotion());
    }

    @Test
    void shouldBeEqualIfIdentical() {
        Move move1 = new Move("e2", "e4", null);
        Move move2 = new Move("e2", "e4", null);

        assertEquals(move1, move2);
    }
}