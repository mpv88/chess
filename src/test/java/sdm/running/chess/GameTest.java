package sdm.running.chess;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameTest {

    private static final int STANDARD_PIECES_PER_PLAYER = 16;
    private static final int STANDARD_TOTAL_PIECES = 32;
    private static final int STANDARD_EMPTY_SQUARES = 32;

    private final AttackDetector attackDetector = new AttackDetector();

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

    @Test
    void shouldStartWithWhiteTurn() {
        Game game = new Game();

        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
    }

    @Test
    void shouldSwitchTurnAfterValidWhiteMove() {
        Game game = new Game();

        game.move(new Move(
                Square.fromNotation("e2"),
                Square.fromNotation("e4"),
                Optional.empty()
        ));

        assertEquals(PieceColor.BLACK, game.getCurrentTurn());
        assertNull(game.getBoard().getPieceAt(Square.fromNotation("e2")));
        assertNotNull(game.getBoard().getPieceAt(Square.fromNotation("e4")));
    }

    @Test
    void shouldAllowBlackToMoveAfterWhiteTurn() {
        Game game = new Game();

        game.move(new Move(
                Square.fromNotation("e2"),
                Square.fromNotation("e4"),
                Optional.empty()
        ));
        game.move(new Move(
                Square.fromNotation("e7"),
                Square.fromNotation("e5"),
                Optional.empty()
        ));

        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
        assertNull(game.getBoard().getPieceAt(Square.fromNotation("e7")));
        assertNotNull(game.getBoard().getPieceAt(Square.fromNotation("e5")));
    }

    @Test
    void shouldExecuteCaptureAndSwitchTurn() {
        Game game = new Game();

        game.move(new Move(
                Square.fromNotation("e2"),
                Square.fromNotation("e4"),
                Optional.empty()
        ));
        game.move(new Move(
                Square.fromNotation("d7"),
                Square.fromNotation("d5"),
                Optional.empty()
        ));
        game.move(new Move(
                Square.fromNotation("e4"),
                Square.fromNotation("d5"),
                Optional.empty()
        ));

        assertEquals(PieceColor.BLACK, game.getCurrentTurn());
        assertNull(game.getBoard().getPieceAt(Square.fromNotation("e4")));
        assertEquals(
                PieceColor.WHITE,
                game.getBoard().getPieceAt(Square.fromNotation("d5")).getColor()
        );
        assertEquals(
                PieceType.PAWN,
                game.getBoard().getPieceAt(Square.fromNotation("d5")).getType()
        );
    }

    @Test
    void shouldRejectInvalidMoveWithoutChangingBoardOrTurn() {
        Game game = new Game();
        String originalBoard = game.getBoard().toString();
        PieceColor originalTurn = game.getCurrentTurn();

        assertThrows(
                IllegalArgumentException.class,
                () -> game.move(new Move(
                        Square.fromNotation("a2"),
                        Square.fromNotation("a5"),
                        Optional.empty()
                ))
        );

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
            Square from = Square.fromNotation(move[0]);
            Square to = Square.fromNotation(move[1]);

            PieceColor turnBefore = game.getCurrentTurn();
            int piecesBefore = countAllPieces(game.getBoard());
            Piece movingPiece = game.getBoard().getPieceAt(from);
            boolean wasCapture = game.getBoard().getPieceAt(to) != null;

            game.move(new Move(from, to, Optional.empty()));

            assertNotEquals(turnBefore, game.getCurrentTurn());
            assertNull(game.getBoard().getPieceAt(from));
            assertSame(movingPiece, game.getBoard().getPieceAt(to));

            int expectedCount = wasCapture ? piecesBefore - 1 : piecesBefore;
            assertEquals(expectedCount, countAllPieces(game.getBoard()));

            assertEquals(1, countPieces(
                    game.getBoard(), PieceType.KING, PieceColor.WHITE));
            assertEquals(1, countPieces(
                    game.getBoard(), PieceType.KING, PieceColor.BLACK));

            assertFalse(attackDetector.isKingInCheck(game.getBoard(), turnBefore));
        }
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

    private int countAllPieces(Board board) {
        return board.getOccupiedSquares().size();
    }

    private int countPieces(Board board, PieceType type, PieceColor color) {
        int count = 0;

        for (Piece piece : board.getOccupiedSquares().values()) {
            if (piece.getType() == type && piece.getColor() == color) {
                count++;
            }
        }

        return count;
    }
}