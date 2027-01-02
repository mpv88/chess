package sdm.running.chess;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class GameIntegrationTest {

    private final AttackDetector attackDetector = new AttackDetector();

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

            int expectedCount = wasCapture ? piecesBefore - 1 : piecesBefore;

            assertAll(
                    "After move from " + from + " to " + to,
                    () -> assertNotEquals(turnBefore, game.getCurrentTurn()),
                    () -> assertNull(game.getBoard().getPieceAt(from)),
                    () -> assertSame(movingPiece, game.getBoard().getPieceAt(to)),
                    () -> assertEquals(expectedCount, countAllPieces(game.getBoard())),
                    () -> assertEquals(
                            1,
                            countPieces(game.getBoard(), PieceType.KING, PieceColor.WHITE)),
                    () -> assertEquals(
                            1,
                            countPieces(game.getBoard(), PieceType.KING, PieceColor.BLACK)),
                    () -> assertFalse(
                            attackDetector.isKingInCheck(game.getBoard(), turnBefore))
            );
        }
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