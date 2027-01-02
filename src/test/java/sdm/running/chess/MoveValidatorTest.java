package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoveValidatorTest {

    private GameState gameState;
    private Board board;
    private MoveValidator moveValidator;

    @BeforeEach
    void setUp() {
        gameState = new GameState();
        board = gameState.getBoard();
        moveValidator = new MoveValidator();

        board.placePiece(new King(PieceColor.WHITE), Square.fromNotation("e1"));
        board.placePiece(new King(PieceColor.BLACK), Square.fromNotation("h8"));
    }

    @Test
    void shouldRejectMoveFromEmptySquare() {
        assertThrows(IllegalArgumentException.class,
                () -> moveValidator.validate(
                        gameState,
                        createMove("a3", "a4")));
    }

    @Test
    void shouldRejectMovingOpponentPiece() {
        board.placePiece(new Rook(PieceColor.BLACK), Square.fromNotation("a8"));

        assertThrows(IllegalArgumentException.class,
                () -> moveValidator.validate(
                        gameState,
                        createMove("a8", "a7")));
    }

    @Test
    void shouldRejectCapturingFriendlyPiece() {
        board.placePiece(new Rook(PieceColor.WHITE), Square.fromNotation("a1"));
        board.placePiece(new Bishop(PieceColor.WHITE), Square.fromNotation("a2"));

        assertThrows(IllegalArgumentException.class,
                () -> moveValidator.validate(
                        gameState,
                        createMove("a1", "a2")));
    }

    @Test
    void shouldRejectMoveOutsidePieceMovementRules() {
        board.placePiece(new Rook(PieceColor.WHITE), Square.fromNotation("a1"));

        assertThrows(IllegalArgumentException.class,
                () -> moveValidator.validate(
                        gameState,
                        createMove("a1", "b3")));
    }

    @Test
    void shouldAcceptValidMove() {
        board.placePiece(new Rook(PieceColor.WHITE), Square.fromNotation("a1"));

        assertDoesNotThrow(
                () -> moveValidator.validate(
                        gameState,
                        createMove("a1", "a4")));
    }

    @Test
    void shouldAcceptCaptureOfOpponentPiece() {
        board.placePiece(new Rook(PieceColor.WHITE), Square.fromNotation("a1"));
        board.placePiece(new Knight(PieceColor.BLACK), Square.fromNotation("a4"));

        assertDoesNotThrow(
                () -> moveValidator.validate(
                        gameState,
                        createMove("a1", "a4")));
    }

    @Test
    void shouldPreserveCurrentTurnAfterSuccessfulValidation() {
        board.placePiece(new Rook(PieceColor.WHITE), Square.fromNotation("a1"));

        PieceColor originalTurn = gameState.getCurrentTurn();

        moveValidator.validate(gameState, createMove("a1", "a4"));

        assertEquals(originalTurn, gameState.getCurrentTurn());
    }

    @Test
    void shouldPreserveMoveHistoryAfterSuccessfulValidation() {
        board.placePiece(new Rook(PieceColor.WHITE), Square.fromNotation("a1"));

        Move previousMove = createMove("e2", "e4");
        gameState.recordMove(previousMove);

        moveValidator.validate(gameState, createMove("a1", "a4"));

        assertEquals(List.of(previousMove), gameState.getMoveHistory());
    }

    @Test
    void shouldPreserveCurrentTurnAfterRejectedValidation() {
        board.placePiece(new Rook(PieceColor.WHITE), Square.fromNotation("a1"));

        PieceColor originalTurn = gameState.getCurrentTurn();

        assertThrows(IllegalArgumentException.class,
                () -> moveValidator.validate(
                        gameState,
                        createMove("a1", "b3")));

        assertEquals(originalTurn, gameState.getCurrentTurn());
    }

    @Test
    void shouldPreserveMoveHistoryAfterRejectedValidation() {
        board.placePiece(new Rook(PieceColor.WHITE), Square.fromNotation("a1"));

        Move previousMove = createMove("e2", "e4");
        gameState.recordMove(previousMove);

        assertThrows(IllegalArgumentException.class,
                () -> moveValidator.validate(
                        gameState,
                        createMove("a1", "b3")));

        assertEquals(List.of(previousMove), gameState.getMoveHistory());
    }

    @Test
    void shouldRejectMoveThatLeavesKingInCheck() {
        board.placePiece(new Rook(PieceColor.WHITE), Square.fromNotation("e2"));
        board.placePiece(new Rook(PieceColor.BLACK), Square.fromNotation("e8"));

        assertThrows(
                IllegalArgumentException.class,
                () -> moveValidator.validate(
                        gameState,
                        createMove("e2", "d2")));
    }

    private Move createMove(String from, String to) {
        return new Move(
                Square.fromNotation(from),
                Square.fromNotation(to),
                Optional.empty());
    }
}