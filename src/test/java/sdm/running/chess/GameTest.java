package sdm.running.chess;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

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

    @Test
    void shouldStartWithWhiteTurn() {
        Game game = new Game();

        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
    }

    @Test
    void shouldRejectMovingOpponentPiece() {
        Game game = new Game();

        assertThrows(IllegalArgumentException.class, () -> game.move("e7", "e5"));
    }

    @Test
    void shouldRejectMovingFromEmptySquare() {
        Game game = new Game();

        assertThrows(IllegalArgumentException.class, () -> game.move("e4", "e5"));
    }

    @Test
    void shouldRejectCapturingFriendlyPiece() {
        Game game = new Game();

        assertThrows(IllegalArgumentException.class, () -> game.move("e1", "e2"));
    }

    @Test
    void shouldSwitchTurnToBlackAfterValidWhiteMove() {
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
    void shouldRejectBlackMovingWhitePiece() {
        Game game = new Game();
        game.move("e2", "e4");

        assertThrows(IllegalArgumentException.class, () -> game.move("d2", "d4"));
        assertEquals(PieceColor.BLACK, game.getCurrentTurn());
        assertNotNull(game.getBoard().getPieceAt("d2"));
        assertNull(game.getBoard().getPieceAt("d4"));
    }

    @Test
    void shouldKeepBoardAndTurnUnchangedAfterCapturingFriendlyPiece() {
        Game game = new Game();

        assertThrows(IllegalArgumentException.class, () -> game.move("e1", "e2"));
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
        assertEquals(PieceType.KING, game.getBoard().getPieceAt("e1").getType());
        assertEquals(PieceType.PAWN, game.getBoard().getPieceAt("e2").getType());
    }

    @Test
    void shouldAllowCapturingOpponentPiece() {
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
    void shouldNotBeInCheckAtStartOfGame() {
        Game game = new Game();

        assertFalse(game.isKingInCheck(PieceColor.WHITE));
        assertFalse(game.isKingInCheck(PieceColor.BLACK));
    }

    @Test
    void shouldDetectSquaresUnderAttackCorrectly() {
        Game game = new Game();

        // White pawns on c2, d2, e2, f2, g2 attack diagonally onto rank 3
        assertTrue(game.isSquareUnderAttack("d3", PieceColor.WHITE));
        assertTrue(game.isSquareUnderAttack("e3", PieceColor.WHITE));
        assertTrue(game.isSquareUnderAttack("f3", PieceColor.WHITE));

        // No White piece attacks rank 4 from the starting position
        assertFalse(game.isSquareUnderAttack("e4", PieceColor.WHITE));

        // Black knight on b8 attacks a6 and c6
        assertTrue(game.isSquareUnderAttack("a6", PieceColor.BLACK));
        assertTrue(game.isSquareUnderAttack("c6", PieceColor.BLACK));
    }

    @Test
    void shouldDetectWhenKingIsInCheck() {
        Game game = new Game();

        game.move("f2", "f3");
        game.move("e7", "e5");
        game.move("g2", "g4");
        game.move("d8", "h4");

        assertTrue(game.isKingInCheck(PieceColor.WHITE));
        assertFalse(game.isKingInCheck(PieceColor.BLACK));
    }

    @Test
    void shouldRejectMoveThatLeavesKingInCheck() {
        Game game = new Game();

        // Set up a pin: Black bishop on b4 pins White knight on c3 to King on e1
        game.move("d2", "d3");
        game.move("e7", "e5");
        game.move("b1", "c3");
        game.move("f8", "b4");

        assertFalse(game.isKingInCheck(PieceColor.WHITE));

        // Moving the pinned knight would expose the King to the bishop
        assertThrows(IllegalArgumentException.class, () -> game.move("c3", "d5"));
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
        assertNotNull(game.getBoard().getPieceAt("c3"));
        assertNull(game.getBoard().getPieceAt("d5"));
    }

    @Test
    void shouldAllowResolvingCheckByMovingKing() {
        Game game = new Game();

        game.move("e2", "e4");
        game.move("e7", "e5");
        game.move("f2", "f4");
        game.move("d8", "h4");

        assertTrue(game.isKingInCheck(PieceColor.WHITE));

        // King steps off the h4–e1 diagonal to a safe square
        game.move("e1", "e2");

        assertFalse(game.isKingInCheck(PieceColor.WHITE));
        assertEquals(PieceColor.BLACK, game.getCurrentTurn());
        assertNull(game.getBoard().getPieceAt("e1"));
        assertEquals(PieceType.KING, game.getBoard().getPieceAt("e2").getType());
    }

    @Test
    void shouldAllowResolvingCheckByBlockingAttack() {
        Game game = new Game();

        game.move("e2", "e4");
        game.move("e7", "e5");
        game.move("f2", "f4");
        game.move("d8", "h4");

        assertTrue(game.isKingInCheck(PieceColor.WHITE));

        // Pawn on g2 moves to g3 to block the queen's attack
        game.move("g2", "g3");

        assertFalse(game.isKingInCheck(PieceColor.WHITE));
        assertEquals(PieceColor.BLACK, game.getCurrentTurn());
        assertEquals(PieceType.PAWN, game.getBoard().getPieceAt("g3").getType());
    }

    @Test
    void shouldAllowResolvingCheckByCapturingAttackingPiece() {
        Game game = new Game();

        game.move("e2", "e4");
        game.move("e7", "e5");
        game.move("f1", "c4");
        game.move("d7", "d6");
        game.move("c4", "f7");

        assertTrue(game.isKingInCheck(PieceColor.BLACK));

        // Black King captures the undefended checking bishop
        game.move("e8", "f7");

        assertFalse(game.isKingInCheck(PieceColor.BLACK));
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
        assertEquals(PieceColor.BLACK, game.getBoard().getPieceAt("f7").getColor());
        assertEquals(PieceType.KING, game.getBoard().getPieceAt("f7").getType());
    }

    @Test
    void shouldRejectMoveThatDoesNotResolveCheck() {
        Game game = new Game();

        game.move("e2", "e4");
        game.move("e7", "e5");
        game.move("f2", "f4");
        game.move("d8", "h4");

        assertTrue(game.isKingInCheck(PieceColor.WHITE));

        // Unrelated pawn move leaves the King in check
        assertThrows(IllegalArgumentException.class, () -> game.move("a2", "a3"));
        assertTrue(game.isKingInCheck(PieceColor.WHITE));
        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
        assertNotNull(game.getBoard().getPieceAt("a2"));
        assertNull(game.getBoard().getPieceAt("a3"));
    }
}