package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

class BoardCopyTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void shouldCreateANewBoardWhenCopied() {
        Board copiedBoard = board.copy();

        assertNotSame(board, copiedBoard);
    }

    @Test
    void shouldPreservePiecesWhenCopied() {
        Piece rook = new Rook(PieceColor.WHITE);
        Piece pawn = new Pawn(PieceColor.BLACK);

        board.placePiece(rook, Square.fromNotation("a1"));
        board.placePiece(pawn, Square.fromNotation("e5"));

        Board copiedBoard = board.copy();

        assertSame(rook, copiedBoard.getPieceAt(Square.fromNotation("a1")));
    }

    @Test
    void shouldPreserveAllPiecesWhenCopied() {
        Piece rook = new Rook(PieceColor.WHITE);
        Piece pawn = new Pawn(PieceColor.BLACK);

        board.placePiece(rook, Square.fromNotation("a1"));
        board.placePiece(pawn, Square.fromNotation("e5"));

        Board copiedBoard = board.copy();

        assertSame(pawn, copiedBoard.getPieceAt(Square.fromNotation("e5")));
    }

    @Test
    void shouldAllowCopiedBoardToBeModifiedIndependently() {
        Piece rook = new Rook(PieceColor.WHITE);
        Square square = Square.fromNotation("a1");

        board.placePiece(rook, square);

        Board copiedBoard = board.copy();
        copiedBoard.removePiece(square);

        assertSame(rook, board.getPieceAt(square));
    }
}