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
                        "  a b c d e f g h";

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

    @Test
    void shouldCreateANewBoardWhenCopied() {
        Board copiedBoard = board.copy();

        assertNotSame(board, copiedBoard);
    }

    @Test
    void shouldPreservePiecesWhenCopied() {
        Piece rook = new Rook(PieceColor.WHITE);
        Piece pawn = new Pawn(PieceColor.BLACK);

        board.placePiece(rook, "a1");
        board.placePiece(pawn, "e5");

        Board copiedBoard = board.copy();

        assertSame(rook, copiedBoard.getPieceAt("a1"));
    }

    @Test
    void shouldPreserveAllPiecesWhenCopied() {
        Piece rook = new Rook(PieceColor.WHITE);
        Piece pawn = new Pawn(PieceColor.BLACK);

        board.placePiece(rook, "a1");
        board.placePiece(pawn, "e5");

        Board copiedBoard = board.copy();

        assertSame(pawn, copiedBoard.getPieceAt("e5"));
    }

    @Test
    void shouldAllowCopiedBoardToBeModifiedIndependently() {
        Piece rook = new Rook(PieceColor.WHITE);
        board.placePiece(rook, "a1");

        Board copiedBoard = board.copy();
        copiedBoard.removePiece("a1");

        assertSame(rook, board.getPieceAt("a1"));
    }

    @ParameterizedTest
    @CsvSource({
            "a7, 1, 0",
            "b8, 0, 1",
            "d3, 5, 3",
            "e6, 2, 4",
            "c1, 7, 2",
            "g7, 1, 6",
    })
    void shouldConvertChessNotationIntoMatrixIndices(String notation, int expectedRow, int expectedCol) {
        int[] actualIndices = board.parseCoordinates(notation);
        assertArrayEquals(new int[] {expectedRow, expectedCol}, actualIndices, "Failed for notation: " + notation);
    }

    @ParameterizedTest
    @ValueSource(strings= {"i8", "a9"})
    void shouldThrowExceptionForInvalidNotations(String invalidNotation) {
        assertThrows(IllegalArgumentException.class, () -> {
            board.parseCoordinates(invalidNotation);
        }, "Should have thrown an exception for invalid notation: " + invalidNotation);
    }

    @Test
    void shouldStartWithEmptySquares() {
        assertFalse(board.isOccupied("e6"));
    }

    @Test
    void shouldMarkSquareAsOccupied() {
        Piece piece = new Knight(PieceColor.WHITE);
        board.placePiece(piece, "e6");

        assertTrue(board.isOccupied("e6"));
    }

    @Test
    void shouldDisplayPieceSymbolOnVisualBoardWhenE6IsOccupied() {
        Piece piece = new Knight(PieceColor.WHITE);
        board.placePiece(piece, "e6");

        String expected =
                "8 . . . . . . . .\n" +
                        "7 . . . . . . . .\n" +
                        "6 . . . . N . . .\n" +
                        "5 . . . . . . . .\n" +
                        "4 . . . . . . . .\n" +
                        "3 . . . . . . . .\n" +
                        "2 . . . . . . . .\n" +
                        "1 . . . . . . . .\n" +
                        "  a b c d e f g h";

        assertEquals(expected, board.toString());
    }

    // Have at least one test containing both white and black pieces, so we verify that the Board correctly integrates the two representations.
    @Test
    void shouldDisplayBothWhiteAndBlackPiecesOnVisualBoard() {
        Piece whitePiece = new Knight(PieceColor.WHITE);
        Piece blackPiece = new Knight(PieceColor.BLACK);
        board.placePiece(whitePiece, "e6");
        board.placePiece(blackPiece, "d5");

        String expected =
                "8 . . . . . . . .\n" +
                        "7 . . . . . . . .\n" +
                        "6 . . . . N . . .\n" +
                        "5 . . . n . . . .\n" +
                        "4 . . . . . . . .\n" +
                        "3 . . . . . . . .\n" +
                        "2 . . . . . . . .\n" +
                        "1 . . . . . . . .\n" +
                        "  a b c d e f g h";

        assertEquals(expected, board.toString());
    }

    @Test
    void shouldMarkSquareAsEmptyWhenEmptied() {
        Piece piece = new Knight(PieceColor.WHITE);
        board.placePiece(piece, "e6");
        board.removePiece("e6");

        assertFalse(board.isOccupied("e6"), "e6 should be empty after calling empty");
    }

    @Test
    void shouldDisplayDotOnVisualBoardWhenE6IsEmptied() {
        Piece piece = new Knight(PieceColor.WHITE);
        board.placePiece(piece, "e6");
        board.removePiece("e6");

        String expected =
                "8 . . . . . . . .\n" +
                        "7 . . . . . . . .\n" +
                        "6 . . . . . . . .\n" +
                        "5 . . . . . . . .\n" +
                        "4 . . . . . . . .\n" +
                        "3 . . . . . . . .\n" +
                        "2 . . . . . . . .\n" +
                        "1 . . . . . . . .\n" +
                        "  a b c d e f g h";

        assertEquals(expected, board.toString());
    }

    @Test
    void shouldPlacePieceAtSpecifiedEmptyCoordinate() {
        Piece piece = new Knight(PieceColor.WHITE);
        board.placePiece(piece, "e4");

        assertSame(piece, board.getPieceAt("e4"), "The piece should be placed at e4");
    }

    @Test
    void shouldRejectPlacingPieceAtOccupiedCoordinate() {
        Piece piece = new Knight(PieceColor.WHITE);
        Piece anotherPiece = new Rook(PieceColor.BLACK);
        board.placePiece(piece, "e4");

        assertThrows(IllegalArgumentException.class,
                () -> board.placePiece(anotherPiece, "e4"),
                "Should throw an exception when placing a piece on an occupied square");
    }

    @Test
    void shouldRemovePieceFromSpecifiedCoordinate() {
        Piece piece = new Knight(PieceColor.WHITE);
        board.placePiece(piece, "e4");
        Piece removedPiece = board.removePiece("e4");

        assertSame(piece, removedPiece, "The removed piece should be the same as the placed piece");
    }

    @Test
    void shouldReturnNullWhenRemovingPieceFromEmptyCoordinate() {
        Piece removedPiece = board.removePiece("e4");

        assertNull(removedPiece, "Removing a piece from an empty square should return null");
    }

    @Test
    void shouldReturnPieceAtSpecifiedCoordinate() {
        Piece piece = new Knight(PieceColor.WHITE);
        board.placePiece(piece, "e4");

        assertSame(piece, board.getPieceAt("e4"), "The piece at e4 should be the same instance as the placed piece");
    }

    @Test
    void shouldReturnNullWhenRetrievingPieceFromEmptyCoordinate() {
        assertNull(board.getPieceAt("e4"), "Retrieving a piece from an empty square should return null");
    }

    @Test
    void shouldThrowExceptionWhenPlacingNullPiece() {
        assertThrows(IllegalArgumentException.class, () -> {
            board.placePiece(null, "e4");
        }, "Should throw an exception when trying to place a null piece");
    }

    @ParameterizedTest
    @CsvSource({
            "0, 0, a8",
            "0, 1, b8",
            "5, 3, d3",
            "2, 4, e6",
            "7, 2, c1",
            "1, 6, g7",
            "7, 0, a1",
            "0, 7, h8"
    })
    void shouldConvertMatrixIndicesIntoChessNotation(int row, int col, String expectedNotation) {
        assertEquals(expectedNotation, board.getSquareName(row, col));
    }

    @ParameterizedTest
    @CsvSource({
            "-1, 0",
            "8, 0",
            "0, -1",
            "0, 8"
    })
    void shouldThrowExceptionForInvalidMatrixIndices(int row, int col) {
        assertThrows(IllegalArgumentException.class,
                () -> board.getSquareName(row, col));
    }

    @ParameterizedTest
    @ValueSource(strings = {"a1", "e4", "h8", "d5", "b7"})
    void shouldPreserveNotationWhenConvertingCoordinatesBackAndForth(String notation) {
        int[] coordinates = board.parseCoordinates(notation);

        assertEquals(notation, board.getSquareName(coordinates[0], coordinates[1]));
    }
}