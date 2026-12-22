package sdm.running.chess;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class GameTest {

    @Test
    void shouldHaveABoardWhenCreated() {
        Game game = new Game();

        assertNotNull(game.getBoard());
    }

    @Test
    void shouldInitializeBoardWith32Pieces() {
        Game game = new Game();
        Board board = game.getBoard();

        int pieceCount = 0;
        for (char file = 'a'; file <= 'h'; file++) {
            for (char rank = '1'; rank <= '8'; rank++) {
                if (board.isOccupied("" + file + rank)) {
                    pieceCount++;
                }
            }
        }

        assertEquals(32, pieceCount);
    }

    @Test
    void shouldInitializeBoardWith32EmptySquares() {
        Game game = new Game();
        Board board = game.getBoard();

        int emptyCount = 0;
        for (char file = 'a'; file <= 'h'; file++) {
            for (char rank = '1'; rank <= '8'; rank++) {
                if (!board.isOccupied("" + file + rank)) {
                    emptyCount++;
                }
            }
        }

        assertEquals(32, emptyCount);
    }

    @Test
    void shouldInitializeWhiteWith16Pieces() {
        Game game = new Game();
        Board board = game.getBoard();

        int whitePieceCount = 0;
        for (char file = 'a'; file <= 'h'; file++) {
            for (char rank = '1'; rank <= '8'; rank++) {
                Piece piece = board.getPieceAt("" + file + rank);
                if (piece != null && piece.getColor() == PieceColor.WHITE) {
                    whitePieceCount++;
                }
            }
        }

        assertEquals(16, whitePieceCount);
    }

    @Test
    void shouldInitializeBlackWith16Pieces() {
        Game game = new Game();
        Board board = game.getBoard();

        int blackPieceCount = 0;
        for (char file = 'a'; file <= 'h'; file++) {
            for (char rank = '1'; rank <= '8'; rank++) {
                Piece piece = board.getPieceAt("" + file + rank);
                if (piece != null && piece.getColor() == PieceColor.BLACK) {
                    blackPieceCount++;
                }
            }
        }

        assertEquals(16, blackPieceCount);
    }

    @ParameterizedTest
    @ValueSource(strings = {"a1", "b1", "c1", "d1", "e1", "f1", "g1", "h1"})
    void shouldHavePieceAtEveryWhiteBackRankSquare(String notation) {
        Game game = new Game();

        assertNotNull(game.getBoard().getPieceAt(notation));
    }

    @ParameterizedTest
    @ValueSource(strings = {"a1", "b1", "c1", "d1", "e1", "f1", "g1", "h1"})
    void shouldInitializeWhiteBackRankWithWhitePieces(String notation) {
        Game game = new Game();
        Piece piece = game.getBoard().getPieceAt(notation);

        assertEquals(PieceColor.WHITE, piece.getColor());
    }

    @ParameterizedTest
    @CsvSource({
            "a1, ROOK",
            "b1, KNIGHT",
            "c1, BISHOP",
            "d1, QUEEN",
            "e1, KING",
            "f1, BISHOP",
            "g1, KNIGHT",
            "h1, ROOK"
    })
    void shouldInitializeWhiteBackRankWithCorrectPieces(String notation, PieceType expectedType) {
        Game game = new Game();
        Piece piece = game.getBoard().getPieceAt(notation);

        assertEquals(expectedType, piece.getType());
    }

    @ParameterizedTest
    @ValueSource(strings = {"a2", "b2", "c2", "d2", "e2", "f2", "g2", "h2"})
    void shouldHavePieceAtEveryWhitePawnRankSquare(String notation) {
        Game game = new Game();

        assertNotNull(game.getBoard().getPieceAt(notation));
    }

    @ParameterizedTest
    @ValueSource(strings = {"a2", "b2", "c2", "d2", "e2", "f2", "g2", "h2"})
    void shouldInitializeWhitePawnRankWithWhitePieces(String notation) {
        Game game = new Game();
        Piece piece = game.getBoard().getPieceAt(notation);

        assertEquals(PieceColor.WHITE, piece.getColor());
    }

    @ParameterizedTest
    @ValueSource(strings = {"a2", "b2", "c2", "d2", "e2", "f2", "g2", "h2"})
    void shouldInitializeWhitePawnRankWithPawns(String notation) {
        Game game = new Game();
        Piece piece = game.getBoard().getPieceAt(notation);

        assertEquals(PieceType.PAWN, piece.getType());
    }

    @ParameterizedTest
    @ValueSource(strings = {"a8", "b8", "c8", "d8", "e8", "f8", "g8", "h8"})
    void shouldHavePieceAtEveryBlackBackRankSquare(String notation) {
        Game game = new Game();

        assertNotNull(game.getBoard().getPieceAt(notation));
    }

    @ParameterizedTest
    @ValueSource(strings = {"a8", "b8", "c8", "d8", "e8", "f8", "g8", "h8"})
    void shouldInitializeBlackBackRankWithBlackPieces(String notation) {
        Game game = new Game();
        Piece piece = game.getBoard().getPieceAt(notation);

        assertEquals(PieceColor.BLACK, piece.getColor());
    }

    @ParameterizedTest
    @CsvSource({
            "a8, ROOK",
            "b8, KNIGHT",
            "c8, BISHOP",
            "d8, QUEEN",
            "e8, KING",
            "f8, BISHOP",
            "g8, KNIGHT",
            "h8, ROOK"
    })
    void shouldInitializeBlackBackRankWithCorrectPieces(String notation, PieceType expectedType) {
        Game game = new Game();
        Piece piece = game.getBoard().getPieceAt(notation);

        assertEquals(expectedType, piece.getType());
    }

    @ParameterizedTest
    @ValueSource(strings = {"a7", "b7", "c7", "d7", "e7", "f7", "g7", "h7"})
    void shouldHavePieceAtEveryBlackPawnRankSquare(String notation) {
        Game game = new Game();

        assertNotNull(game.getBoard().getPieceAt(notation));
    }

    @ParameterizedTest
    @ValueSource(strings = {"a7", "b7", "c7", "d7", "e7", "f7", "g7", "h7"})
    void shouldInitializeBlackPawnRankWithBlackPieces(String notation) {
        Game game = new Game();
        Piece piece = game.getBoard().getPieceAt(notation);

        assertEquals(PieceColor.BLACK, piece.getColor());
    }

    @ParameterizedTest
    @ValueSource(strings = {"a7", "b7", "c7", "d7", "e7", "f7", "g7", "h7"})
    void shouldInitializeBlackPawnRankWithPawns(String notation) {
        Game game = new Game();
        Piece piece = game.getBoard().getPieceAt(notation);

        assertEquals(PieceType.PAWN, piece.getType());
    }
}