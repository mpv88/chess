 package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MoveExecutorTest {

    private Board board;
    private MoveExecutor moveExecutor;

    @BeforeEach
    void setUp() {
        board = new Board();
        moveExecutor = new MoveExecutor();
    }

    @Test
    void shouldMovePieceToDestinationSquare() {
        Piece rook = new Rook(PieceColor.WHITE);
        board.placePiece(rook, "a1");

        moveExecutor.execute(board, new Move("a1", "a4", null));

        assertEquals(rook, board.getPieceAt("a4"));
    }

    @Test
    void shouldLeaveSourceSquareEmptyAfterMovingPiece() {
        Piece rook = new Rook(PieceColor.WHITE);
        board.placePiece(rook, "a1");

        moveExecutor.execute(board, new Move("a1", "a4", null));

        assertNull(board.getPieceAt("a1"));
    }

    @Test
    void shouldCaptureOpponentPieceAtDestinationSquare() {
        Piece rook = new Rook(PieceColor.WHITE);
        Piece opponent = new Knight(PieceColor.BLACK);
        board.placePiece(rook, "a1");
        board.placePiece(opponent, "a4");

        moveExecutor.execute(board, new Move("a1", "a4", null));

        assertEquals(rook, board.getPieceAt("a4"));
    }

    @Test
    void shouldNotModifyUnrelatedPieces() {
        Piece rook = new Rook(PieceColor.WHITE);
        Piece bishop = new Bishop(PieceColor.BLACK);
        board.placePiece(rook, "a1");
        board.placePiece(bishop, "h8");

        moveExecutor.execute(board, new Move("a1", "a4", null));

        assertEquals(bishop, board.getPieceAt("h8"));
    }
}