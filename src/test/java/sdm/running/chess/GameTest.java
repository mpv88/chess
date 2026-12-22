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
        for (char file = 'A'; file <= 'H'; file++) {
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
        for (char file = 'A'; file <= 'H'; file++) {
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
        for (char file = 'A'; file <= 'H'; file++) {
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
        for (char file = 'A'; file <= 'H'; file++) {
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
    @ValueSource(strings = {"A1", "B1", "C1", "D1", "E1", "F1", "G1", "H1"})
    void shouldHavePieceAtEveryWhiteBackRankSquare(String notation) {
        Game game = new Game();

        assertNotNull(game.getBoard().getPieceAt(notation));
    }

    @ParameterizedTest
    @ValueSource(strings = {"A1", "B1", "C1", "D1", "E1", "F1", "G1", "H1"})
    void shouldInitializeWhiteBackRankWithWhitePieces(String notation) {
        Game game = new Game();
        Piece piece = game.getBoard().getPieceAt(notation);

        assertEquals(PieceColor.WHITE, piece.getColor());
    }

    @ParameterizedTest
    @CsvSource({
            "A1, ROOK",
            "B1, KNIGHT",
            "C1, BISHOP",
            "D1, QUEEN",
            "E1, KING",
            "F1, BISHOP",
            "G1, KNIGHT",
            "H1, ROOK"
    })
    void shouldInitializeWhiteBackRankWithCorrectPieces(String notation, PieceType expectedType) {
        Game game = new Game();
        Piece piece = game.getBoard().getPieceAt(notation);

        assertEquals(expectedType, piece.getType());
    }

    @ParameterizedTest
    @ValueSource(strings = {"A2", "B2", "C2", "D2", "E2", "F2", "G2", "H2"})
    void shouldHavePieceAtEveryWhitePawnRankSquare(String notation) {
        Game game = new Game();

        assertNotNull(game.getBoard().getPieceAt(notation));
    }

    @ParameterizedTest
    @ValueSource(strings = {"A2", "B2", "C2", "D2", "E2", "F2", "G2", "H2"})
    void shouldInitializeWhitePawnRankWithWhitePieces(String notation) {
        Game game = new Game();
        Piece piece = game.getBoard().getPieceAt(notation);

        assertEquals(PieceColor.WHITE, piece.getColor());
    }

    @ParameterizedTest
    @ValueSource(strings = {"A2", "B2", "C2", "D2", "E2", "F2", "G2", "H2"})
    void shouldInitializeWhitePawnRankWithPawns(String notation) {
        Game game = new Game();
        Piece piece = game.getBoard().getPieceAt(notation);

        assertEquals(PieceType.PAWN, piece.getType());
    }

    @ParameterizedTest
    @ValueSource(strings = {"A8", "B8", "C8", "D8", "E8", "F8", "G8", "H8"})
    void shouldHavePieceAtEveryBlackBackRankSquare(String notation) {
        Game game = new Game();

        assertNotNull(game.getBoard().getPieceAt(notation));
    }

    @ParameterizedTest
    @ValueSource(strings = {"A8", "B8", "C8", "D8", "E8", "F8", "G8", "H8"})
    void shouldInitializeBlackBackRankWithBlackPieces(String notation) {
        Game game = new Game();
        Piece piece = game.getBoard().getPieceAt(notation);

        assertEquals(PieceColor.BLACK, piece.getColor());
    }

    @ParameterizedTest
    @CsvSource({
            "A8, ROOK",
            "B8, KNIGHT",
            "C8, BISHOP",
            "D8, QUEEN",
            "E8, KING",
            "F8, BISHOP",
            "G8, KNIGHT",
            "H8, ROOK"
    })
    void shouldInitializeBlackBackRankWithCorrectPieces(String notation, PieceType expectedType) {
        Game game = new Game();
        Piece piece = game.getBoard().getPieceAt(notation);

        assertEquals(expectedType, piece.getType());
    }

    @ParameterizedTest
    @ValueSource(strings = {"A7", "B7", "C7", "D7", "E7", "F7", "G7", "H7"})
    void shouldHavePieceAtEveryBlackPawnRankSquare(String notation) {
        Game game = new Game();

        assertNotNull(game.getBoard().getPieceAt(notation));
    }

    @ParameterizedTest
    @ValueSource(strings = {"A7", "B7", "C7", "D7", "E7", "F7", "G7", "H7"})
    void shouldInitializeBlackPawnRankWithBlackPieces(String notation) {
        Game game = new Game();
        Piece piece = game.getBoard().getPieceAt(notation);

        assertEquals(PieceColor.BLACK, piece.getColor());
    }

    @ParameterizedTest
    @ValueSource(strings = {"A7", "B7", "C7", "D7", "E7", "F7", "G7", "H7"})
    void shouldInitializeBlackPawnRankWithPawns(String notation) {
        Game game = new Game();
        Piece piece = game.getBoard().getPieceAt(notation);

        assertEquals(PieceType.PAWN, piece.getType());
    }
}