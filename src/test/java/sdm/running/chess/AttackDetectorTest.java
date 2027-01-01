package sdm.running.chess;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AttackDetectorTest {

    private final AttackDetector attackDetector = new AttackDetector();

    @Test
    void shouldNotDetectWhiteKingInCheckAtStartOfGame() {
        Game game = new Game();

        assertFalse(attackDetector.isKingInCheck(game.getBoard(), PieceColor.WHITE));
    }

    @Test
    void shouldNotDetectBlackKingInCheckAtStartOfGame() {
        Game game = new Game();

        assertFalse(attackDetector.isKingInCheck(game.getBoard(), PieceColor.BLACK));
    }

    @ParameterizedTest
    @CsvSource({
            "d3, WHITE, true",
            "e3, WHITE, true",
            "f3, WHITE, true",
            "e4, WHITE, false",
            "a6, BLACK, true",
            "c6, BLACK, true"
    })
    void shouldDetectSquaresUnderAttack(
            String square, PieceColor attackingColor, boolean expected) {

        Game game = new Game();

        boolean isAttacked = attackDetector.isSquareAttacked(
                game.getBoard(),
                Square.fromNotation(square),
                attackingColor
        );

        if (expected) {
            assertTrue(isAttacked);
        } else {
            assertFalse(isAttacked);
        }
    }

    @Test
    void shouldDetectWhenWhiteKingIsInCheck() {
        Game game = new Game();

        game.move(Square.fromNotation("f2"), Square.fromNotation("f3"));
        game.move(Square.fromNotation("e7"), Square.fromNotation("e5"));
        game.move(Square.fromNotation("g2"), Square.fromNotation("g4"));
        game.move(Square.fromNotation("d8"), Square.fromNotation("h4"));

        assertTrue(attackDetector.isKingInCheck(game.getBoard(), PieceColor.WHITE));
    }

    @Test
    void shouldNotDetectBlackKingInCheckInFoolsMatePosition() {
        Game game = new Game();

        game.move(Square.fromNotation("f2"), Square.fromNotation("f3"));
        game.move(Square.fromNotation("e7"), Square.fromNotation("e5"));
        game.move(Square.fromNotation("g2"), Square.fromNotation("g4"));
        game.move(Square.fromNotation("d8"), Square.fromNotation("h4"));

        assertFalse(attackDetector.isKingInCheck(game.getBoard(), PieceColor.BLACK));
    }

    @Test
    void shouldNotMutateBoardWhenEvaluatingCheckOrAttackedSquares() {
        Game game = new Game();
        Board board = game.getBoard();
        String originalBoard = board.toString();

        attackDetector.isKingInCheck(board, PieceColor.WHITE);
        attackDetector.isKingInCheck(board, PieceColor.BLACK);
        attackDetector.isSquareAttacked(
                board, Square.fromNotation("e3"), PieceColor.WHITE);
        attackDetector.isSquareAttacked(
                board, Square.fromNotation("c6"), PieceColor.BLACK);

        assertEquals(originalBoard, board.toString());
    }

    @Test
    void shouldThrowExceptionWhenKingIsNotFound() {
        Board board = new Board();

        assertThrows(
                IllegalStateException.class,
                () -> attackDetector.isKingInCheck(board, PieceColor.WHITE)
        );
    }
}