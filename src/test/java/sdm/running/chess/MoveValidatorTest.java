package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoveValidatorTest {

    private Board board;
    private MoveValidator moveValidator;

    @BeforeEach
    void setUp() {
        board = new Board();
        moveValidator = new MoveValidator();

        board.placePiece(new King(PieceColor.WHITE), "e1");
        board.placePiece(new King(PieceColor.BLACK), "h8");
    }

    @Test
    void shouldRejectMoveFromEmptySquare() {
        assertThrows(IllegalArgumentException.class,
                () -> moveValidator.validate(board, new Move("a3", "a4", null), PieceColor.WHITE));
    }

    @Test
    void shouldRejectMovingOpponentPiece() {
        board.placePiece(new Rook(PieceColor.BLACK), "a8");

        assertThrows(IllegalArgumentException.class,
                () -> moveValidator.validate(board, new Move("a8", "a7", null), PieceColor.WHITE));
    }

    @Test
    void shouldRejectCapturingFriendlyPiece() {
        board.placePiece(new Rook(PieceColor.WHITE), "a1");
        board.placePiece(new Bishop(PieceColor.WHITE), "a2");

        assertThrows(IllegalArgumentException.class,
                () -> moveValidator.validate(board, new Move("a1", "a2", null), PieceColor.WHITE));
    }

    @Test
    void shouldRejectMoveOutsidePieceMovementRules() {
        board.placePiece(new Rook(PieceColor.WHITE), "a1");

        assertThrows(IllegalArgumentException.class,
                () -> moveValidator.validate(board, new Move("a1", "b3", null), PieceColor.WHITE));
    }

    @Test
    void shouldAcceptValidMove() {
        board.placePiece(new Rook(PieceColor.WHITE), "a1");

        assertDoesNotThrow(
                () -> moveValidator.validate(board, new Move("a1", "a4", null), PieceColor.WHITE));
    }

    @Test
    void shouldAcceptCaptureOfOpponentPiece() {
        board.placePiece(new Rook(PieceColor.WHITE), "a1");
        board.placePiece(new Knight(PieceColor.BLACK), "a4");

        assertDoesNotThrow(
                () -> moveValidator.validate(board, new Move("a1", "a4", null), PieceColor.WHITE));
    }

    @Test
    void shouldRejectMoveThatLeavesKingInCheck() {
        board.placePiece(new Rook(PieceColor.WHITE), "e2");
        board.placePiece(new Rook(PieceColor.BLACK), "e8");

        assertThrows(IllegalArgumentException.class,
                () -> moveValidator.validate(board, new Move("e2", "d2", null), PieceColor.WHITE));
    }

    @Test
    void shouldRejectKingMovingOntoAttackedSquare() {
        board.placePiece(new Rook(PieceColor.BLACK), "e8");

        assertThrows(IllegalArgumentException.class,
                () -> moveValidator.validate(board, new Move("e1", "e2", null), PieceColor.WHITE));
    }

    @Test
    void shouldAllowResolvingCheckByMovingKing() {
        board.placePiece(new Rook(PieceColor.BLACK), "e7");

        assertDoesNotThrow(
                () -> moveValidator.validate(board, new Move("e1", "f1", null), PieceColor.WHITE));
    }

    @Test
    void shouldAllowResolvingCheckByBlockingAttack() {
        board.placePiece(new Rook(PieceColor.BLACK), "e8");
        board.placePiece(new Rook(PieceColor.WHITE), "a4");

        assertDoesNotThrow(
                () -> moveValidator.validate(board, new Move("a4", "e4", null), PieceColor.WHITE));
    }

    @Test
    void shouldAllowResolvingCheckByCapturingAttackingPiece() {
        board.placePiece(new Rook(PieceColor.BLACK), "e8");
        board.placePiece(new Queen(PieceColor.WHITE), "b5");

        assertDoesNotThrow(
                () -> moveValidator.validate(board, new Move("b5", "e8", null), PieceColor.WHITE));
    }

    @Test
    void shouldPreserveOriginalBoardAfterSuccessfulValidation() {
        board.placePiece(new Rook(PieceColor.WHITE), "a1");
        String originalBoard = board.toString();

        moveValidator.validate(board, new Move("a1", "a4", null), PieceColor.WHITE);

        assertEquals(originalBoard, board.toString());
    }

    @Test
    void shouldPreserveOriginalBoardAfterRejectedValidation() {
        board.placePiece(new Rook(PieceColor.WHITE), "e2");
        board.placePiece(new Rook(PieceColor.BLACK), "e8");
        String originalBoard = board.toString();

        assertThrows(IllegalArgumentException.class,
                () -> moveValidator.validate(board, new Move("e2", "d2", null), PieceColor.WHITE));

        assertEquals(originalBoard, board.toString());
    }
}