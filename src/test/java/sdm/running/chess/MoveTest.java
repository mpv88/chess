package sdm.running.chess;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoveTest {

    @Test
    void shouldStoreSourceSquare() {
        Move move = new Move(
                Square.fromNotation("e2"),
                Square.fromNotation("e4"),
                Optional.empty()
        );

        assertEquals(Square.fromNotation("e2"), move.from());
    }

    @Test
    void shouldStoreDestinationSquare() {
        Move move = new Move(
                Square.fromNotation("e2"),
                Square.fromNotation("e4"),
                Optional.empty()
        );

        assertEquals(Square.fromNotation("e4"), move.to());
    }

    @Test
    void shouldHaveNoPromotionChoice() {
        Move move = new Move(
                Square.fromNotation("e2"),
                Square.fromNotation("e4"),
                Optional.empty()
        );

        assertEquals(Optional.empty(), move.promotion());
    }

    @Test
    void shouldStorePromotionChoice() {
        Move move = new Move(
                Square.fromNotation("e7"),
                Square.fromNotation("e8"),
                Optional.of(PieceType.QUEEN)
        );

        assertEquals(Optional.of(PieceType.QUEEN), move.promotion());
    }

    @Test
    void shouldRejectNullPromotionOptional() {
        assertThrows(IllegalArgumentException.class, () ->
                new Move(
                        Square.fromNotation("e2"),
                        Square.fromNotation("e4"),
                        null
                ));
    }

    @Test
    void shouldBeEqualIfIdentical() {
        Move move1 = new Move(
                Square.fromNotation("e2"),
                Square.fromNotation("e4"),
                Optional.empty()
        );
        Move move2 = new Move(
                Square.fromNotation("e2"),
                Square.fromNotation("e4"),
                Optional.empty()
        );

        assertEquals(move1, move2);
    }
}