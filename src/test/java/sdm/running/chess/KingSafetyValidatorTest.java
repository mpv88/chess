package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class KingSafetyValidatorTest {

    private GameState gameState;
    private Board board;
    private KingSafetyValidator kingSafetyValidator;

    @BeforeEach
    void setUp() {
        gameState = new GameState();
        board = gameState.getBoard();
        kingSafetyValidator = new KingSafetyValidator();

        board.placePiece(new King(PieceColor.WHITE), Square.fromNotation("e1"));
        board.placePiece(new King(PieceColor.BLACK), Square.fromNotation("h8"));
    }

    @Test
    void shouldRejectMoveThatLeavesKingInCheck() {
        board.placePiece(new Rook(PieceColor.WHITE), Square.fromNotation("e2"));
        board.placePiece(new Rook(PieceColor.BLACK), Square.fromNotation("e8"));

        assertThrows(IllegalArgumentException.class,
                () -> kingSafetyValidator.validate(
                        gameState,
                        createMove("e2", "d2"),
                        PieceColor.WHITE));
    }

    @Test
    void shouldRejectKingMovingOntoAttackedSquare() {
        board.placePiece(new Rook(PieceColor.BLACK), Square.fromNotation("e8"));

        assertThrows(IllegalArgumentException.class,
                () -> kingSafetyValidator.validate(
                        gameState,
                        createMove("e1", "e2"),
                        PieceColor.WHITE));
    }

    @Test
    void shouldAllowResolvingCheckByMovingKing() {
        board.placePiece(new Rook(PieceColor.BLACK), Square.fromNotation("e7"));

        assertDoesNotThrow(
                () -> kingSafetyValidator.validate(
                        gameState,
                        createMove("e1", "f1"),
                        PieceColor.WHITE));
    }

    @Test
    void shouldAllowResolvingCheckByBlockingAttack() {
        board.placePiece(new Rook(PieceColor.BLACK), Square.fromNotation("e8"));
        board.placePiece(new Rook(PieceColor.WHITE), Square.fromNotation("a4"));

        assertDoesNotThrow(
                () -> kingSafetyValidator.validate(
                        gameState,
                        createMove("a4", "e4"),
                        PieceColor.WHITE));
    }

    @Test
    void shouldAllowResolvingCheckByCapturingAttackingPiece() {
        board.placePiece(new Rook(PieceColor.BLACK), Square.fromNotation("e8"));
        board.placePiece(new Queen(PieceColor.WHITE), Square.fromNotation("b5"));

        assertDoesNotThrow(
                () -> kingSafetyValidator.validate(
                        gameState,
                        createMove("b5", "e8"),
                        PieceColor.WHITE));
    }

    @Test
    void shouldPreserveOriginalBoardAfterSuccessfulValidation() {
        board.placePiece(new Rook(PieceColor.WHITE), Square.fromNotation("a1"));
        String originalBoard = board.toString();

        kingSafetyValidator.validate(
                gameState,
                createMove("a1", "a4"),
                PieceColor.WHITE);

        assertEquals(originalBoard, board.toString());
    }

    @Test
    void shouldPreserveOriginalBoardAfterRejectedValidation() {
        board.placePiece(new Rook(PieceColor.WHITE), Square.fromNotation("e2"));
        board.placePiece(new Rook(PieceColor.BLACK), Square.fromNotation("e8"));
        String originalBoard = board.toString();

        assertThrows(IllegalArgumentException.class,
                () -> kingSafetyValidator.validate(
                        gameState,
                        createMove("e2", "d2"),
                        PieceColor.WHITE));

        assertEquals(originalBoard, board.toString());
    }

    private Move createMove(String from, String to) {
        return new Move(
                Square.fromNotation(from),
                Square.fromNotation(to),
                Optional.empty());
    }
}