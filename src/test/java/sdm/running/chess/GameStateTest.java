package sdm.running.chess;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class GameStateTest {

    private Move createMove() {
        return new Move(
                new Square(6, 4),
                new Square(4, 4),
                Optional.empty());
    }

    @Test
    void shouldHaveABoard() {
        GameState gameState = new GameState();

        assertNotNull(gameState.getBoard());
    }

    @Test
    void shouldStartWithWhiteTurn() {
        GameState gameState = new GameState();

        assertEquals(PieceColor.WHITE, gameState.getCurrentTurn());
    }

    @Test
    void shouldHaveEmptyMoveHistoryInitially() {
        GameState gameState = new GameState();

        assertTrue(gameState.getMoveHistory().isEmpty());
    }

    @Test
    void shouldRecordAMove() {
        GameState gameState = new GameState();
        Move move = createMove();

        gameState.recordMove(move);

        assertEquals(1, gameState.getMoveHistory().size());
    }

    @Test
    void shouldPreserveTheRecordedMove() {
        GameState gameState = new GameState();
        Move move = createMove();

        gameState.recordMove(move);

        assertEquals(move, gameState.getMoveHistory().getFirst());
    }

    @Test
    void shouldRecordMovesInChronologicalOrder() {
        GameState gameState = new GameState();
        Move firstMove = createMove();
        Move secondMove = new Move(
                new Square(1, 4),
                new Square(3, 4),
                Optional.empty());

        gameState.recordMove(firstMove);
        gameState.recordMove(secondMove);

        assertEquals(
                java.util.List.of(firstMove, secondMove),
                gameState.getMoveHistory());
    }

    @Test
    void shouldNotAllowExternalModificationOfMoveHistory() {
        GameState gameState = new GameState();

        assertThrows(
                UnsupportedOperationException.class,
                () -> gameState.getMoveHistory().add(createMove()));
    }

    @Test
    void shouldSwitchFromWhiteToBlack() {
        GameState gameState = new GameState();

        gameState.switchTurn();

        assertEquals(PieceColor.BLACK, gameState.getCurrentTurn());
    }

    @Test
    void shouldSwitchFromBlackToWhite() {
        GameState gameState = new GameState();
        gameState.switchTurn();

        gameState.switchTurn();

        assertEquals(PieceColor.WHITE, gameState.getCurrentTurn());
    }

    @Test
    void shouldCopyTheBoard() {
        GameState gameState = new GameState();

        GameState copiedState = gameState.copy();

        assertNotSame(gameState.getBoard(), copiedState.getBoard());
    }

    @Test
    void shouldCopyTheCurrentTurn() {
        GameState gameState = new GameState();
        gameState.switchTurn();

        GameState copiedState = gameState.copy();

        assertEquals(gameState.getCurrentTurn(), copiedState.getCurrentTurn());
    }

    @Test
    void shouldCopyTheMoveHistory() {
        GameState gameState = new GameState();
        gameState.recordMove(createMove());

        GameState copiedState = gameState.copy();

        assertEquals(gameState.getMoveHistory(), copiedState.getMoveHistory());
    }

    @Test
    void shouldKeepCopiedBoardIndependent() {
        GameState gameState = new GameState();
        Square square = new Square(4, 4);

        GameState copiedState = gameState.copy();
        gameState.getBoard().placePiece(new Rook(PieceColor.WHITE), square);

        assertNull(copiedState.getBoard().getPieceAt(square));
    }
}