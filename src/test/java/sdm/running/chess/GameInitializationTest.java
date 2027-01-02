package sdm.running.chess;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GameInitializationTest {

    private static final int STANDARD_PIECES_PER_PLAYER = 16;
    private static final int STANDARD_TOTAL_PIECES = 32;
    private static final int STANDARD_EMPTY_SQUARES = 32;

    @Test
    void shouldHaveABoardWhenCreated() {
        Game game = new Game();

        assertNotNull(game.getBoard());
    }

    @Test
    void shouldInitializeBoardWith32Pieces() {
        Game game = new Game();

        assertEquals(
                STANDARD_TOTAL_PIECES,
                game.getBoard().getOccupiedSquares().size()
        );
    }

    @Test
    void shouldInitializeBoardWith32EmptySquares() {
        Game game = new Game();
        Board board = game.getBoard();

        int totalSquares = board.getRowCount() * board.getColumnCount();
        int emptyCount = totalSquares - board.getOccupiedSquares().size();

        assertEquals(STANDARD_EMPTY_SQUARES, emptyCount);
    }

    @Test
    void shouldInitializeWhiteWith16Pieces() {
        Game game = new Game();

        assertEquals(
                STANDARD_PIECES_PER_PLAYER,
                countPieces(game.getBoard(), PieceColor.WHITE)
        );
    }

    @Test
    void shouldInitializeBlackWith16Pieces() {
        Game game = new Game();

        assertEquals(
                STANDARD_PIECES_PER_PLAYER,
                countPieces(game.getBoard(), PieceColor.BLACK)
        );
    }

    @ParameterizedTest
    @CsvSource({
            "a1, ROOK", "b1, KNIGHT", "c1, BISHOP", "d1, QUEEN",
            "e1, KING", "f1, BISHOP", "g1, KNIGHT", "h1, ROOK",
            "a8, ROOK", "b8, KNIGHT", "c8, BISHOP", "d8, QUEEN",
            "e8, KING", "f8, BISHOP", "g8, KNIGHT", "h8, ROOK"
    })
    void shouldInitializeBackRanksWithCorrectPieces(
            String square, PieceType expectedType) {

        Game game = new Game();

        assertEquals(
                expectedType,
                game.getBoard().getPieceAt(Square.fromNotation(square)).getType()
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "a1", "b1", "c1", "d1", "e1", "f1", "g1", "h1",
            "a2", "b2", "c2", "d2", "e2", "f2", "g2", "h2"
    })
    void shouldInitializeWhiteStartingRanksWithWhitePieces(String square) {
        Game game = new Game();

        assertEquals(
                PieceColor.WHITE,
                game.getBoard().getPieceAt(Square.fromNotation(square)).getColor()
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "a8", "b8", "c8", "d8", "e8", "f8", "g8", "h8",
            "a7", "b7", "c7", "d7", "e7", "f7", "g7", "h7"
    })
    void shouldInitializeBlackStartingRanksWithBlackPieces(String square) {
        Game game = new Game();

        assertEquals(
                PieceColor.BLACK,
                game.getBoard().getPieceAt(Square.fromNotation(square)).getColor()
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "a2", "b2", "c2", "d2", "e2", "f2", "g2", "h2",
            "a7", "b7", "c7", "d7", "e7", "f7", "g7", "h7"
    })
    void shouldInitializePawnRanksWithPawns(String square) {
        Game game = new Game();

        assertEquals(
                PieceType.PAWN,
                game.getBoard().getPieceAt(Square.fromNotation(square)).getType()
        );
    }

    private int countPieces(Board board, PieceColor color) {
        int count = 0;

        for (Piece piece : board.getOccupiedSquares().values()) {
            if (piece.getColor() == color) {
                count++;
            }
        }

        return count;
    }
}