package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class QueenTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void shouldTraverseAllDiagonalAndOrthogonalSquaresOnEmptyBoard() {
        Queen queen = new Queen(PieceColor.WHITE);
        board.placePiece(queen, "d4");

        assertEquals(
                Set.of("c3", "b2", "a1", "e5", "f6", "g7", "h8",
                        "c5", "b6", "a7", "e3", "f2", "g1", "d5", "d6",
                        "d7", "d8", "d3", "d2", "d1", "a4", "b4", "c4",
                        "e4", "f4", "g4", "h4"),
                new HashSet<>(queen.getPossibleMoves(board, "d4"))
        );
    }

    @Test
    void shouldRespectBoardBoundaries() {
        Queen queen = new Queen(PieceColor.BLACK);
        board.placePiece(queen, "a1");

        assertEquals(
                Set.of("b2", "c3", "d4", "e5", "f6", "g7", "h8",
                        "a2", "a3", "a4", "a5", "a6", "a7", "a8",
                        "b1", "c1", "d1", "e1", "f1", "g1", "h1"),
                new HashSet<>(queen.getPossibleMoves(board, "a1"))
        );
    }

    @Test
    void shouldHandleFriendlyPiecesBlockingCorrectly() {
        Queen queen = new Queen(PieceColor.WHITE);
        board.placePiece(queen, "e5");

        board.placePiece(new Pawn(PieceColor.WHITE), "f6");
        board.placePiece(new Pawn(PieceColor.WHITE), "f5");
        board.placePiece(new Pawn(PieceColor.WHITE), "f4");

        assertEquals(
                Set.of("d4", "c3", "b2", "a1", "d5", "c5", "b5", "a5",
                        "e6", "e7", "e8", "e4", "e3", "e2", "e1",
                        "d6", "c7", "b8"),
                new HashSet<>(queen.getPossibleMoves(board, "e5"))
        );
    }

    @Test
    void shouldHandleOpponentPiecesBlockingCorrectly() {
        Queen queen = new Queen(PieceColor.WHITE);
        board.placePiece(queen, "e5");

        board.placePiece(new Pawn(PieceColor.BLACK), "d6");
        board.placePiece(new Pawn(PieceColor.BLACK), "f4");

        assertEquals(
                Set.of("d4", "c3", "b2", "a1", "f6", "g7", "h8", "d6", "f4",
                        "d5", "c5", "b5", "a5", "f5", "g5", "h5",
                        "e6", "e7", "e8", "e4", "e3", "e2", "e1"),
                new HashSet<>(queen.getPossibleMoves(board, "e5"))
        );
    }

    @Test
    void shouldHandleMultipleBlockersIndependently() {
        Queen queen = new Queen(PieceColor.WHITE);
        board.placePiece(queen, "e5");

        board.placePiece(new Pawn(PieceColor.BLACK), "e6");
        board.placePiece(new Pawn(PieceColor.WHITE), "e4");
        board.placePiece(new Pawn(PieceColor.BLACK), "d5");
        board.placePiece(new Pawn(PieceColor.WHITE), "f5");
        board.placePiece(new Pawn(PieceColor.BLACK), "f4");
        board.placePiece(new Pawn(PieceColor.WHITE), "d6");

        assertEquals(
                Set.of("e6", "d5", "f4",
                        "d4", "c3", "b2", "a1",
                        "f6", "g7", "h8"),
                new HashSet<>(queen.getPossibleMoves(board, "e5"))
        );
    }

    @Test
    void shouldHandleNoAvailableMoves() {
        Queen queen = new Queen(PieceColor.WHITE);
        board.placePiece(queen, "e5");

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
                new HashSet<>(queen.getPossibleMoves(board, "e5"))
        );
    }

    @Test
    void shouldHandleCaptureOnAllSides() {
        Queen queen = new Queen(PieceColor.WHITE);
        board.placePiece(queen, "e5");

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
                new HashSet<>(queen.getPossibleMoves(board, "e5"))
        );
    }

    @Test
    void shouldAttackFriendlyOccupiedSquare() {
        Queen queen = new Queen(PieceColor.WHITE);
        board.placePiece(queen, "e5");
        board.placePiece(new Pawn(PieceColor.WHITE), "e7");

        assertEquals(true, queen.canAttack(board, "e5", "e7"));
    }

    @Test
    void shouldNotAttackBeyondFriendlyBlocker() {
        Queen queen = new Queen(PieceColor.WHITE);
        board.placePiece(queen, "e5");
        board.placePiece(new Pawn(PieceColor.WHITE), "e7");

        assertEquals(false, queen.canAttack(board, "e5", "e8"));
    }

    @Test
    void shouldNotModifyBoardWhenCalculatingPossibleMoves() {
        Queen queen = new Queen(PieceColor.WHITE);
        board.placePiece(queen, "e5");

        board.placePiece(new Pawn(PieceColor.BLACK), "d6");
        board.placePiece(new Pawn(PieceColor.BLACK), "f4");

        String boardBefore = board.toString();

        queen.getPossibleMoves(board, "e5");

        assertEquals(boardBefore, board.toString());
    }
}