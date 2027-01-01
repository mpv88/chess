package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoardRepresentationTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void shouldDisplayEmptyBoardWithRankAndFileLabels() {
        String expected = """
                8 . . . . . . . .
                7 . . . . . . . .
                6 . . . . . . . .
                5 . . . . . . . .
                4 . . . . . . . .
                3 . . . . . . . .
                2 . . . . . . . .
                1 . . . . . . . .
                  a b c d e f g h""";

        assertEquals(expected, board.toString());
    }

    @Test
    void shouldDisplayPieceSymbolOnVisualBoardWhenE6IsOccupied() {
        Piece piece = new Knight(PieceColor.WHITE);
        board.placePiece(piece, Square.fromNotation("e6"));

        String expected = """
                8 . . . . . . . .
                7 . . . . . . . .
                6 . . . . N . . .
                5 . . . . . . . .
                4 . . . . . . . .
                3 . . . . . . . .
                2 . . . . . . . .
                1 . . . . . . . .
                  a b c d e f g h""";

        assertEquals(expected, board.toString());
    }

    @Test
    void shouldDisplayBothWhiteAndBlackPiecesOnVisualBoard() {
        Piece whitePiece = new Knight(PieceColor.WHITE);
        Piece blackPiece = new Knight(PieceColor.BLACK);

        board.placePiece(whitePiece, Square.fromNotation("e6"));
        board.placePiece(blackPiece, Square.fromNotation("d5"));

        String expected = """
                8 . . . . . . . .
                7 . . . . . . . .
                6 . . . . N . . .
                5 . . . n . . . .
                4 . . . . . . . .
                3 . . . . . . . .
                2 . . . . . . . .
                1 . . . . . . . .
                  a b c d e f g h""";

        assertEquals(expected, board.toString());
    }

    @Test
    void shouldDisplayDotOnVisualBoardWhenE6IsEmptied() {
        Square square = Square.fromNotation("e6");
        Piece piece = new Knight(PieceColor.WHITE);

        board.placePiece(piece, square);
        board.removePiece(square);

        String expected = """
                8 . . . . . . . .
                7 . . . . . . . .
                6 . . . . . . . .
                5 . . . . . . . .
                4 . . . . . . . .
                3 . . . . . . . .
                2 . . . . . . . .
                1 . . . . . . . .
                  a b c d e f g h""";

        assertEquals(expected, board.toString());
    }
}