package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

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
    void shouldDisplayPieceSymbolOnVisualBoardWhenE6IsOccupied() {
        Piece piece = new Knight(PieceColor.WHITE);
        board.placePiece(piece, Square.fromNotation("e6"));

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

    @Test
    void shouldDisplayBothWhiteAndBlackPiecesOnVisualBoard() {
        Piece whitePiece = new Knight(PieceColor.WHITE);
        Piece blackPiece = new Knight(PieceColor.BLACK);

        board.placePiece(whitePiece, Square.fromNotation("e6"));
        board.placePiece(blackPiece, Square.fromNotation("d5"));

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
        Square square = Square.fromNotation("e6");

        board.placePiece(piece, square);
        board.removePiece(square);

        assertFalse(board.isOccupied(square), "e6 should be empty after calling empty");
    }

    @Test
    void shouldDisplayDotOnVisualBoardWhenE6IsEmptied() {
        Square square = Square.fromNotation("e6");
        Piece piece = new Knight(PieceColor.WHITE);

        board.placePiece(piece, square);
        board.removePiece(square);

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