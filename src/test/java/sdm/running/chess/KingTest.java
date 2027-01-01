package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class KingTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void shouldMoveToAllAdjacentSquaresOnEmptyBoard() {
        King king = new King(PieceColor.WHITE);
        board.placePiece(king, "d4");

        assertEquals(
                Set.of("c3", "c4", "c5",
                        "d3", "d5",
                        "e3", "e4", "e5"),
                new HashSet<>(king.getPossibleMoves(board, "d4"))
        );
    }

    @Test
    void shouldRespectBoardBoundaries() {
        King king = new King(PieceColor.BLACK);
        board.placePiece(king, "a1");

        assertEquals(
                Set.of("a2", "b1", "b2"),
                new HashSet<>(king.getPossibleMoves(board, "a1"))
        );
    }

    @Test
    void shouldHandleFriendlyPiecesBlockingCorrectly() {
        King king = new King(PieceColor.WHITE);
        board.placePiece(king, "e5");

        board.placePiece(new Pawn(PieceColor.WHITE), "f6");
        board.placePiece(new Pawn(PieceColor.WHITE), "f5");
        board.placePiece(new Pawn(PieceColor.WHITE), "f4");

        assertEquals(
                Set.of("d6", "e6",
                        "d5",
                        "d4", "e4"),
                new HashSet<>(king.getPossibleMoves(board, "e5"))
        );
    }

    @Test
    void shouldHandleOpponentPiecesBlockingCorrectly() {
        King king = new King(PieceColor.WHITE);
        board.placePiece(king, "e5");

        board.placePiece(new Pawn(PieceColor.BLACK), "f6");
        board.placePiece(new Pawn(PieceColor.BLACK), "f4");

        assertEquals(
                Set.of("d6", "e6", "f6",
                        "d5",       "f5",
                        "d4", "e4", "f4"),
                new HashSet<>(king.getPossibleMoves(board, "e5"))
        );
    }

    @Test
    void shouldHandleMultipleBlockersIndependently() {
        King king = new King(PieceColor.WHITE);
        board.placePiece(king, "e5");

        board.placePiece(new Pawn(PieceColor.BLACK), "e6");
        board.placePiece(new Pawn(PieceColor.WHITE), "e4");
        board.placePiece(new Pawn(PieceColor.BLACK), "d5");
        board.placePiece(new Pawn(PieceColor.WHITE), "f5");
        board.placePiece(new Pawn(PieceColor.BLACK), "f4");
        board.placePiece(new Pawn(PieceColor.WHITE), "d6");

        assertEquals(
                Set.of("e6", "d5", "f4",
                        "f6", "d4"),
                new HashSet<>(king.getPossibleMoves(board, "e5"))
        );
    }

    @Test
    void shouldHandleNoAvailableMoves() {
        King king = new King(PieceColor.WHITE);
        board.placePiece(king, "e5");

        board.placePiece(new Pawn(PieceColor.WHITE), "d6");
        board.placePiece(new Pawn(PieceColor.WHITE), "e6");
        board.placePiece(new Pawn(PieceColor.WHITE), "f6");
        board.placePiece(new Pawn(PieceColor.WHITE), "d5");
        board.placePiece(new Pawn(PieceColor.WHITE), "d4");
        board.placePiece(new Pawn(PieceColor.WHITE), "e4");
        board.placePiece(new Pawn(PieceColor.WHITE), "f4");
        board.placePiece(new Pawn(PieceColor.WHITE), "f5");

        assertEquals(
                Set.of(),
                new HashSet<>(king.getPossibleMoves(board, "e5"))
        );
    }

    @Test
    void shouldHandleCaptureOnAllSides() {
        King king = new King(PieceColor.WHITE);
        board.placePiece(king, "e5");

        board.placePiece(new Pawn(PieceColor.BLACK), "d6");
        board.placePiece(new Pawn(PieceColor.BLACK), "e6");
        board.placePiece(new Pawn(PieceColor.BLACK), "f6");
        board.placePiece(new Pawn(PieceColor.BLACK), "d5");
        board.placePiece(new Pawn(PieceColor.BLACK), "d4");
        board.placePiece(new Pawn(PieceColor.BLACK), "e4");
        board.placePiece(new Pawn(PieceColor.BLACK), "f4");
        board.placePiece(new Pawn(PieceColor.BLACK), "f5");

        assertEquals(
                Set.of("d6", "e6", "f6", "d5", "d4", "e4", "f4", "f5"),
                new HashSet<>(king.getPossibleMoves(board, "e5"))
        );
    }

    @Test
    void shouldAttackFriendlyOccupiedSquare() {
        King king = new King(PieceColor.WHITE);
        board.placePiece(king, "e5");
        board.placePiece(new Pawn(PieceColor.WHITE), "f6");

        assertEquals(true, king.canAttack(board, "e5", "f6"));
    }

    @Test
    void shouldNotAttackSquareTwoRowsAway() {
        King king = new King(PieceColor.WHITE);
        board.placePiece(king, "e5");

        assertEquals(false, king.canAttack(board, "e5", "e7"));
    }

    @Test
    void shouldNotAttackSquareTwoColumnsAway() {
        King king = new King(PieceColor.WHITE);
        board.placePiece(king, "e5");

        assertEquals(false, king.canAttack(board, "e5", "g5"));
    }

    @Test
    void shouldNotAttackSquareWithMultipleRowAndColumnDisplacement() {
        King king = new King(PieceColor.WHITE);
        board.placePiece(king, "e5");

        assertEquals(false, king.canAttack(board, "e5", "g7"));
    }

    @Test
    void shouldNotAttackItsOwnSquare() {
        King king = new King(PieceColor.WHITE);
        board.placePiece(king, "e5");

        assertEquals(false, king.canAttack(board, "e5", "e5"));
    }

    @Test
    void shouldNotModifyBoardWhenCalculatingPossibleMoves() {
        King king = new King(PieceColor.WHITE);
        board.placePiece(king, "e5");

        board.placePiece(new Pawn(PieceColor.BLACK), "d6");
        board.placePiece(new Pawn(PieceColor.BLACK), "f4");

        String boardBefore = board.toString();

        king.getPossibleMoves(board, "e5");

        assertEquals(boardBefore, board.toString());
    }
}