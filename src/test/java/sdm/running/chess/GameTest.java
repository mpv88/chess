package sdm.running.chess;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameTest {

    private final AttackDetector attackDetector = new AttackDetector();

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
        for (int row = 0; row < board.getRowCount(); row++) {
            for (int col = 0; col < board.getColumnCount(); col++) {
                if (board.getPieceAt(board.getSquareName(row, col)) != null) {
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
        for (int row = 0; row < board.getRowCount(); row++) {
            for (int col = 0; col < board.getColumnCount(); col++) {
                if (board.getPieceAt(board.getSquareName(row, col)) == null) {
                    emptyCount++;
                }
            }
        }

        assertEquals(32, emptyCount);
    }

    @Test
    void shouldInitializeWhiteWith16Pieces() {
        Game game = new Game();

        assertEquals(16, countPieces(game.getBoard(), PieceColor.WHITE));
    }

    @Test
    void shouldInitializeBlackWith16Pieces() {
        Game game = new Game();

        assertEquals(16, countPieces(game.getBoard(), PieceColor.BLACK));
    }

    @ParameterizedTest
    @CsvSource({
            "a1, ROOK", "b1, KNIGHT", "c1, BISHOP", "d1, QUEEN",
            "e1, KING", "f1, BISHOP", "g1, KNIGHT", "h1, ROOK",
            "a8, ROOK", "b8, KNIGHT", "c8, BISHOP", "d8, QUEEN",
            "e8, KING", "f8, BISHOP", "g8, KNIGHT", "h8, ROOK"
    })
    void shouldInitializeBackRanksWithCorrectPieces(String square, PieceType expectedType) {
        Game game = new Game();

        assertEquals(expectedType, game.getBoard().getPieceAt(square).getType());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "a1", "b1", "c1", "d1", "e1", "f1", "g1", "h1",
            "a2", "b2", "c2", "d2", "e2", "f2", "g2", "h2"
    })
    void shouldInitializeWhiteStartingRanksWithWhitePieces(String square) {
        Game game = new Game();

        assertEquals(PieceColor.WHITE, game.getBoard().getPieceAt(square).getColor());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "a8", "b8", "c8", "d8", "e8", "f8", "g8", "h8",
            "a7", "b7", "c7", "d7", "e7", "f7", "g7", "h7"
    })
    void shouldInitializeBlackStartingRanksWithBlackPieces(String square) {
        Game game = new Game();

        assertEquals(PieceColor.BLACK, game.getBoard().getPieceAt(square).getColor());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "a2", "b2", "c2", "d2", "e2", "f2", "g2", "h2",
            "a7", "b7", "c7", "d7", "e7", "f7", "g7", "h7"
    })
    void shouldInitializePawnRanksWithPawns(String square) {
        Game game = new Game();

        assertEquals(PieceType.PAWN, game.getBoard().getPieceAt(square).getType());
    }

    @Test
    void shouldStartWithWhiteTurn() {
        Game game = new Game();

        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
    }

    @Test
    void shouldSwitchTurnAfterValidWhiteMove() {
        Game game = new Game();

        game.move("e2", "e4");

        assertEquals(PieceColor.BLACK, game.getCurrentTurn());
        assertNull(game.getBoard().getPieceAt("e2"));
        assertNotNull(game.getBoard().getPieceAt("e4"));
    }

    @Test
    void shouldAllowBlackToMoveAfterWhiteTurn() {
        Game game = new Game();

        game.move("e2", "e4");
        game.move("e7", "e5");

        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
        assertNull(game.getBoard().getPieceAt("e7"));
        assertNotNull(game.getBoard().getPieceAt("e5"));
    }

    @Test
    void shouldExecuteCaptureAndSwitchTurn() {
        Game game = new Game();

        game.move("e2", "e4");
        game.move("d7", "d5");
        game.move("e4", "d5");

        assertEquals(PieceColor.BLACK, game.getCurrentTurn());
        assertNull(game.getBoard().getPieceAt("e4"));
        assertEquals(PieceColor.WHITE, game.getBoard().getPieceAt("d5").getColor());
        assertEquals(PieceType.PAWN, game.getBoard().getPieceAt("d5").getType());
    }

    @Test
    void shouldRejectInvalidMoveWithoutChangingBoardOrTurn() {
        Game game = new Game();
        String originalBoard = game.getBoard().toString();
        PieceColor originalTurn = game.getCurrentTurn();

        assertThrows(IllegalArgumentException.class, () -> game.move("a2", "a5"));

        assertEquals(originalBoard, game.getBoard().toString());
        assertEquals(originalTurn, game.getCurrentTurn());
    }

    @Test
    void shouldMaintainBoardConsistencyAndKingSafetyAfterEveryLegalMove() {
        Game game = new Game();
        String[][] legalMoves = {
                {"e2", "e4"}, {"e7", "e5"},
                {"g1", "f3"}, {"b8", "c6"},
                {"f1", "b5"}, {"a7", "a6"},
                {"b5", "c6"}, {"d7", "c6"},
                {"d2", "d4"}, {"e5", "d4"},
                {"f3", "d4"}, {"d8", "d4"}
        };

        for (String[] move : legalMoves) {
            String from = move[0];
            String to = move[1];

            PieceColor turnBefore = game.getCurrentTurn();
            int piecesBefore = countAllPieces(game.getBoard());
            Piece movingPiece = game.getBoard().getPieceAt(from);
            boolean wasCapture = game.getBoard().getPieceAt(to) != null;

            game.move(from, to);

            assertNotEquals(turnBefore, game.getCurrentTurn());
            assertNull(game.getBoard().getPieceAt(from));
            assertSame(movingPiece, game.getBoard().getPieceAt(to));

            int expectedCount = wasCapture ? piecesBefore - 1 : piecesBefore;
            assertEquals(expectedCount, countAllPieces(game.getBoard()));

            assertEquals(1, countPieces(game.getBoard(), PieceType.KING, PieceColor.WHITE));
            assertEquals(1, countPieces(game.getBoard(), PieceType.KING, PieceColor.BLACK));

            assertFalse(attackDetector.isKingInCheck(game.getBoard(), turnBefore));
        }
    }

    private int countPieces(Board board, PieceColor color) {
        int count = 0;

        for (int row = 0; row < board.getRowCount(); row++) {
            for (int col = 0; col < board.getColumnCount(); col++) {
                Piece piece = board.getPieceAt(board.getSquareName(row, col));

                if (piece != null && piece.getColor() == color) {
                    count++;
                }
            }
        }

        return count;
    }

    private int countAllPieces(Board board) {
        int count = 0;

        for (int row = 0; row < board.getRowCount(); row++) {
            for (int col = 0; col < board.getColumnCount(); col++) {
                if (board.getPieceAt(board.getSquareName(row, col)) != null) {
                    count++;
                }
            }
        }

        return count;
    }

    private int countPieces(Board board, PieceType type, PieceColor color) {
        int count = 0;

        for (int row = 0; row < board.getRowCount(); row++) {
            for (int col = 0; col < board.getColumnCount(); col++) {
                Piece piece = board.getPieceAt(board.getSquareName(row, col));

                if (piece != null && piece.getType() == type && piece.getColor() == color) {
                    count++;
                }
            }
        }

        return count;
    }
}