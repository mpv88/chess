package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void shouldHaveEightRows() {
        assertEquals(8, board.getRowCount(), "A standard chessboard must have 8 rows");
    }

    @Test
    void shouldHaveEightColumns() {
        assertEquals(8, board.getColumnCount(), "A standard chessboard must have 8 columns");
    }

    @Test
    void shouldRecognizeCoordinatesInsideBoard() {
        assertTrue(board.isInsideBoard(3, 4));
    }

    @Test
    void shouldRejectNegativeRow() {
        assertFalse(board.isInsideBoard(-1, 4));
    }

    @Test
    void shouldRejectRowOutsideBoard() {
        assertFalse(board.isInsideBoard(8, 4));
    }

    @Test
    void shouldRejectNegativeColumn() {
        assertFalse(board.isInsideBoard(3, -1));
    }

    @Test
    void shouldRejectColumnOutsideBoard() {
        assertFalse(board.isInsideBoard(3, 8));
    }

    @Test
    void shouldStartWithEmptySquares() {
        assertFalse(board.isOccupied(Square.fromNotation("e6")));
    }

    @Test
    void shouldMarkSquareAsOccupied() {
        Piece piece = new Knight(PieceColor.WHITE);
        Square square = Square.fromNotation("e6");

        board.placePiece(piece, square);

        assertTrue(board.isOccupied(square));
    }

    @Test
    void shouldMarkSquareAsEmptyWhenEmptied() {
        Piece piece = new Knight(PieceColor.WHITE);
        Square square = Square.fromNotation("e6");

        board.placePiece(piece, square);
        board.removePiece(square);

        assertFalse(board.isOccupied(square), "e6 should be empty after calling empty");
    }

    @Test
    void shouldPlacePieceAtSpecifiedEmptyCoordinate() {
        Piece piece = new Knight(PieceColor.WHITE);
        Square square = Square.fromNotation("e4");

        board.placePiece(piece, square);

        assertSame(piece, board.getPieceAt(square), "The piece should be placed at e4");
    }

    @Test
    void shouldRejectPlacingPieceAtOccupiedCoordinate() {
        Piece piece = new Knight(PieceColor.WHITE);
        Piece anotherPiece = new Rook(PieceColor.BLACK);
        Square square = Square.fromNotation("e4");

        board.placePiece(piece, square);

        assertThrows(IllegalArgumentException.class,
                () -> board.placePiece(anotherPiece, square),
                "Should throw an exception when placing a piece on an occupied square");
    }

    @Test
    void shouldRemovePieceFromSpecifiedCoordinate() {
        Piece piece = new Knight(PieceColor.WHITE);
        Square square = Square.fromNotation("e4");

        board.placePiece(piece, square);
        Piece removedPiece = board.removePiece(square);

        assertSame(piece, removedPiece, "The removed piece should be the same as the placed piece");
    }

    @Test
    void shouldReturnNullWhenRemovingPieceFromEmptyCoordinate() {
        Piece removedPiece = board.removePiece(Square.fromNotation("e4"));

        assertNull(removedPiece, "Removing a piece from an empty square should return null");
    }

    @Test
    void shouldReturnPieceAtSpecifiedCoordinate() {
        Piece piece = new Knight(PieceColor.WHITE);
        Square square = Square.fromNotation("e4");

        board.placePiece(piece, square);

        assertSame(piece, board.getPieceAt(square), "The piece at e4 should be the same instance as the placed piece");
    }

    @Test
    void shouldReturnNullWhenRetrievingPieceFromEmptyCoordinate() {
        assertNull(board.getPieceAt(Square.fromNotation("e4")),
                "Retrieving a piece from an empty square should return null");
    }

    @Test
    void shouldThrowExceptionWhenPlacingNullPiece() {
        assertThrows(IllegalArgumentException.class,
                () -> board.placePiece(null, Square.fromNotation("e4")),
                "Should throw an exception when trying to place a null piece");
    }
}