package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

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
        board.placePiece(rook, Square.fromNotation("a1"));

        moveExecutor.execute(
                board,
                new Move(
                        Square.fromNotation("a1"),
                        Square.fromNotation("a4"),
                        Optional.empty()
                ));

        assertEquals(rook, board.getPieceAt(Square.fromNotation("a4")));
    }

    @Test
    void shouldLeaveSourceSquareEmptyAfterMovingPiece() {
        Piece rook = new Rook(PieceColor.WHITE);
        board.placePiece(rook, Square.fromNotation("a1"));

        moveExecutor.execute(
                board,
                new Move(
                        Square.fromNotation("a1"),
                        Square.fromNotation("a4"),
                        Optional.empty()
                ));

        assertNull(board.getPieceAt(Square.fromNotation("a1")));
    }

    @Test
    void shouldCaptureOpponentPieceAtDestinationSquare() {
        Piece rook = new Rook(PieceColor.WHITE);
        Piece opponent = new Knight(PieceColor.BLACK);
        board.placePiece(rook, Square.fromNotation("a1"));
        board.placePiece(opponent, Square.fromNotation("a4"));

        moveExecutor.execute(
                board,
                new Move(
                        Square.fromNotation("a1"),
                        Square.fromNotation("a4"),
                        Optional.empty()
                ));

        assertEquals(rook, board.getPieceAt(Square.fromNotation("a4")));
    }

    @Test
    void shouldNotModifyUnrelatedPieces() {
        Piece rook = new Rook(PieceColor.WHITE);
        Piece bishop = new Bishop(PieceColor.BLACK);
        board.placePiece(rook, Square.fromNotation("a1"));
        board.placePiece(bishop, Square.fromNotation("h8"));

        moveExecutor.execute(
                board,
                new Move(
                        Square.fromNotation("a1"),
                        Square.fromNotation("a4"),
                        Optional.empty()
                ));

        assertEquals(bishop, board.getPieceAt(Square.fromNotation("h8")));
    }
}