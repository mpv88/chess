package sdm.running.chess;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNull;

class GameTest {

    @Test
    void shouldStartWithWhiteTurn() {
        Game game = new Game();

        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
    }

    @Test
    void shouldSwitchTurnAfterValidWhiteMove() {
        Game game = new Game();

        move(game, "e2", "e4");

        assertEquals(PieceColor.BLACK, game.getCurrentTurn());
    }

    @Test
    void shouldMovePieceToDestinationSquare() {
        Game game = new Game();
        Piece movingPiece = game.getBoard().getPieceAt(Square.fromNotation("e2"));

        move(game, "e2", "e4");

        assertSame(
                movingPiece,
                game.getBoard().getPieceAt(Square.fromNotation("e4"))
        );
    }

    @Test
    void shouldLeaveSourceSquareEmptyAfterValidMove() {
        Game game = new Game();

        move(game, "e2", "e4");

        assertNull(game.getBoard().getPieceAt(Square.fromNotation("e2")));
    }

    @Test
    void shouldAllowBlackToMoveAfterWhiteTurn() {
        Game game = new Game();

        move(game, "e2", "e4");
        move(game, "e7", "e5");

        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
    }

    @Test
    void shouldCaptureOpponentPiece() {
        Game game = new Game();
        Piece whitePawn = game.getBoard().getPieceAt(Square.fromNotation("e2"));

        playCaptureSequence(game);

        assertSame(
                whitePawn,
                game.getBoard().getPieceAt(Square.fromNotation("d5"))
        );
    }

    @Test
    void shouldSwitchTurnAfterCapture() {
        Game game = new Game();

        playCaptureSequence(game);

        assertEquals(PieceColor.BLACK, game.getCurrentTurn());
    }

    @Test
    void shouldRejectInvalidMoveWithoutChangingBoardOrTurn() {
        Game game = new Game();
        String originalBoard = game.getBoard().toString();
        PieceColor originalTurn = game.getCurrentTurn();

        assertThrows(
                IllegalArgumentException.class,
                () -> move(game, "a2", "a5")
        );

        assertEquals(originalBoard, game.getBoard().toString());
        assertEquals(originalTurn, game.getCurrentTurn());
    }

    private void playCaptureSequence(Game game) {
        move(game, "e2", "e4");
        move(game, "d7", "d5");
        move(game, "e4", "d5");
    }

    private void move(Game game, String from, String to) {
        game.move(new Move(
                Square.fromNotation(from),
                Square.fromNotation(to),
                Optional.empty()
        ));
    }
}