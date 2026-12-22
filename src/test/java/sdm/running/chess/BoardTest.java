package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void shouldDisplayEmptyBoardWithRankAndFileLabels() {
        String expected =
                        "8 . . . . . . . .\n" +
                        "7 . . . . . . . .\n" +
                        "6 . . . . . . . .\n" +
                        "5 . . . . . . . .\n" +
                        "4 . . . . . . . .\n" +
                        "3 . . . . . . . .\n" +
                        "2 . . . . . . . .\n" +
                        "1 . . . . . . . .\n" +
                        "  A B C D E F G H";

        assertEquals(expected, board.toString());
    }

    @Test
    void shouldHaveEightRows() {
        assertEquals(8, board.getRowCount(), "A standard chessboard must have 8 rows");
    }

    @Test
    void shouldHaveEightColumns() {
        assertEquals(8, board.getColumnCount(), "A standard chessboard must have 8 columns");
    }

    @ParameterizedTest
    @CsvSource({
            "A7, 1, 0",
            "B8, 0, 1",
            "D3, 5, 3",
            "E6, 2, 4",
            "C1, 7, 2",
            "G7, 1, 6",
    })
    void shouldConvertChessNotationIntoMatrixIndices(String notation, int expectedRow, int expectedCol) {
        int[] actualIndices = board.parseCoordinates(notation);
        assertArrayEquals(new int[] {expectedRow, expectedCol}, actualIndices, "Failed for notation: " + notation);
    }

    @ParameterizedTest
    @ValueSource(strings= {"I8", "A9"})
    void shouldThrowExceptionForInvalidNotations(String invalidNotation) {
        assertThrows(IllegalArgumentException.class, () -> {
            board.parseCoordinates(invalidNotation);
        }, "Should have thrown an exception for invalid notation: " + invalidNotation);
    }

    @Test
    void shouldStartWithEmptySquares() {
        assertFalse(board.isOccupied("E6"));
    }

    @Test
    void shouldMarkSquareAsOccupied() {
        Piece piece = new Piece(PieceType.KNIGHT, PieceColor.WHITE);
        board.placePiece(piece, "E6");

        assertTrue(board.isOccupied("E6"));
    }

    @Test
    void shouldDisplayPieceSymbolOnVisualBoardWhenE6IsOccupied() {
        Piece piece = new Piece(PieceType.KNIGHT, PieceColor.WHITE);
        board.placePiece(piece, "E6");

        String expected =
                        "8 . . . . . . . .\n" +
                        "7 . . . . . . . .\n" +
                        "6 . . . . N . . .\n" +
                        "5 . . . . . . . .\n" +
                        "4 . . . . . . . .\n" +
                        "3 . . . . . . . .\n" +
                        "2 . . . . . . . .\n" +
                        "1 . . . . . . . .\n" +
                        "  A B C D E F G H";

        assertEquals(expected, board.toString());
    }

    //have at least one test containing both white and black pieces, so we verify that the Board correctly integrates the two representations.
    @Test
    void shouldDisplayBothWhiteAndBlackPiecesOnVisualBoard() {
        Piece whitePiece = new Piece(PieceType.KNIGHT, PieceColor.WHITE);
        Piece blackPiece = new Piece(PieceType.KNIGHT, PieceColor.BLACK);
        board.placePiece(whitePiece, "E6");
        board.placePiece(blackPiece, "D5");

        String expected =
                        "8 . . . . . . . .\n" +
                        "7 . . . . . . . .\n" +
                        "6 . . . . N . . .\n" +
                        "5 . . . n . . . .\n" +
                        "4 . . . . . . . .\n" +
                        "3 . . . . . . . .\n" +
                        "2 . . . . . . . .\n" +
                        "1 . . . . . . . .\n" +
                        "  A B C D E F G H";

        assertEquals(expected, board.toString());
    }

    @Test
    void shouldMarkSquareAsEmptyWhenEmptied() {
        Piece piece = new Piece(PieceType.KNIGHT, PieceColor.WHITE);
        board.placePiece(piece, "E6");
        board.removePiece("E6");

        assertFalse(board.isOccupied("E6"), "E6 should be empty after calling empty");
    }

    @Test
    void shouldDisplayDotOnVisualBoardWhenE6IsEmptied() {
        Piece piece = new Piece(PieceType.KNIGHT, PieceColor.WHITE);
        board.placePiece(piece, "E6");
        board.removePiece("E6");

        String expected =
                        "8 . . . . . . . .\n" +
                        "7 . . . . . . . .\n" +
                        "6 . . . . . . . .\n" +
                        "5 . . . . . . . .\n" +
                        "4 . . . . . . . .\n" +
                        "3 . . . . . . . .\n" +
                        "2 . . . . . . . .\n" +
                        "1 . . . . . . . .\n" +
                        "  A B C D E F G H";

        assertEquals(expected, board.toString());
    }

    @Test
    void shouldPlacePieceAtSpecifiedEmptyCoordinate() {
        Piece piece = new Piece(PieceType.KNIGHT, PieceColor.WHITE);
        board.placePiece(piece, "E4");

        assertSame(piece, board.getPieceAt("E4"), "The piece should be placed at E4");
    }

    @Test
    void shouldRejectPlacingPieceAtOccupiedCoordinate() {
        Piece piece = new Piece(PieceType.KNIGHT, PieceColor.WHITE);
        Piece anotherPiece = new Piece(PieceType.ROOK, PieceColor.BLACK);
        board.placePiece(piece, "E4");

        assertThrows(IllegalArgumentException.class,
                () -> board.placePiece(anotherPiece, "E4"),
                "Should throw an exception when placing a piece on an occupied square");
    }

    @Test
    void shouldRemovePieceFromSpecifiedCoordinate() {
        Piece piece = new Piece(PieceType.KNIGHT, PieceColor.WHITE);
        board.placePiece(piece, "E4");
        Piece removedPiece = board.removePiece("E4");

        assertSame(piece, removedPiece, "The removed piece should be the same as the placed piece");
    }

    @Test
    void shouldReturnNullWhenRemovingPieceFromEmptyCoordinate() {
        Piece removedPiece = board.removePiece("E4");

        assertNull(removedPiece, "Removing a piece from an empty square should return null");
    }

    @Test
    void shouldReturnPieceAtSpecifiedCoordinate() {
        Piece piece = new Piece(PieceType.KNIGHT, PieceColor.WHITE);
        board.placePiece(piece, "E4");

        assertSame(piece, board.getPieceAt("E4"), "The piece at E4 should be the same instance as the placed piece");
    }

    @Test
    void shouldReturnNullWhenRetrievingPieceFromEmptyCoordinate() {
        assertNull(board.getPieceAt("E4"), "Retrieving a piece from an empty square should return null");
    }

    @Test
    void shouldThrowExceptionWhenPlacingNullPiece() {
        assertThrows(IllegalArgumentException.class, () -> {
            board.placePiece(null, "E4");
        }, "Should throw an exception when trying to place a null piece");
    }
}