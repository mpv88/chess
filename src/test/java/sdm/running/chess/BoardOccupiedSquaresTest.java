package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BoardOccupiedSquaresTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void shouldReturnEmptyMapWhenBoardHasNoPieces() {
        assertTrue(board.getOccupiedSquares().isEmpty());
    }

    @Test
    void shouldReturnAllOccupiedSquaresAndTheirPieces() {
        Piece rook = new Rook(PieceColor.WHITE);
        Piece knight = new Knight(PieceColor.BLACK);

        board.placePiece(rook, Square.fromNotation("a1"));
        board.placePiece(knight, Square.fromNotation("e5"));

        assertEquals(2, board.getOccupiedSquares().size());
    }

    @Test
    void shouldAssociateEachOccupiedSquareWithItsPiece() {
        Piece rook = new Rook(PieceColor.WHITE);
        Square square = Square.fromNotation("a1");

        board.placePiece(rook, square);

        assertSame(rook, board.getOccupiedSquares().get(square));
    }

    @Test
    void shouldNotIncludeEmptySquares() {
        board.placePiece(new Rook(PieceColor.WHITE), Square.fromNotation("a1"));

        assertFalse(board.getOccupiedSquares().containsKey(Square.fromNotation("e5")));
    }

    @Test
    void shouldReturnUnmodifiableOccupiedSquaresMap() {
        assertThrows(UnsupportedOperationException.class,
                () -> board.getOccupiedSquares().put(
                        Square.fromNotation("a1"),
                        new Rook(PieceColor.WHITE)));
    }

    @Test
    void shouldReturnSnapshotOfOccupiedSquares() {
        Piece rook = new Rook(PieceColor.WHITE);
        Square square = Square.fromNotation("a1");

        board.placePiece(rook, square);

        Map<Square, Piece> occupiedSquares = board.getOccupiedSquares();

        board.removePiece(square);

        assertSame(rook, occupiedSquares.get(square));
    }
}