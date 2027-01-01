package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RookTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void shouldTraverseAllSquaresInRankAndFileOnEmptyBoard() {
        Rook rook = new Rook(PieceColor.WHITE);
        board.placePiece(rook, "d4");

        assertEquals(
                Set.of("d1", "d2", "d3", "d5", "d6", "d7", "d8",
                        "a4", "b4", "c4", "e4", "f4", "g4", "h4"),
                new HashSet<>(rook.getPossibleMoves(board, "d4"))
        );
    }

    @Test
    void shouldRespectBoardBoundaries() {
        Rook rook = new Rook(PieceColor.BLACK);
        board.placePiece(rook, "a1");

        assertEquals(
                Set.of("a2", "a3", "a4", "a5", "a6", "a7", "a8",
                        "b1", "c1", "d1", "e1", "f1", "g1", "h1"),
                new HashSet<>(rook.getPossibleMoves(board, "a1"))
        );
    }

    @Test
    void shouldHandleFriendlyPiecesBlockingCorrectly() {
        Rook rook = new Rook(PieceColor.WHITE);
        board.placePiece(rook, "e5");

        board.placePiece(new Pawn(PieceColor.WHITE), "e7");
        board.placePiece(new Pawn(PieceColor.WHITE), "d5");

        assertEquals(Set.of("e6", "e4", "e3", "e2", "e1", "f5", "g5", "h5"),
                new HashSet<>(rook.getPossibleMoves(board, "e5"))
        );
    }

    @Test
    void shouldHandleOpponentPiecesBlockingCorrectly() {
        Rook rook = new Rook(PieceColor.WHITE);
        board.placePiece(rook, "e5");

        board.placePiece(new Pawn(PieceColor.BLACK), "e7");
        board.placePiece(new Pawn(PieceColor.BLACK), "d5");

        assertEquals(Set.of("e6", "e7", "e4", "e3", "e2", "e1", "d5", "f5", "g5", "h5"),
                new HashSet<>(rook.getPossibleMoves(board, "e5"))
        );
    }

    @Test
    void shouldHandleMultipleBlockersIndependently() {
        Rook rook = new Rook(PieceColor.WHITE);
        board.placePiece(rook, "e5");

        board.placePiece(new Pawn(PieceColor.BLACK), "e7");
        board.placePiece(new Pawn(PieceColor.WHITE), "d5");
        board.placePiece(new Pawn(PieceColor.BLACK), "f5");

        assertEquals(Set.of("e6", "e7", "e4", "e3", "e2", "e1", "f5"),
                new HashSet<>(rook.getPossibleMoves(board, "e5"))
        );
    }

    @Test
    void shouldHandleNoAvailableMoves() {
        Rook rook = new Rook(PieceColor.WHITE);
        board.placePiece(rook, "e5");

        board.placePiece(new Pawn(PieceColor.WHITE), "e6");
        board.placePiece(new Pawn(PieceColor.WHITE), "e4");
        board.placePiece(new Pawn(PieceColor.WHITE), "d5");
        board.placePiece(new Pawn(PieceColor.WHITE), "f5");

        assertEquals(Set.of(),
                new HashSet<>(rook.getPossibleMoves(board, "e5"))
        );
    }

    @Test
    void shouldHandleCaptureOnAllSides() {
        Rook rook = new Rook(PieceColor.WHITE);
        board.placePiece(rook, "e5");

        board.placePiece(new Pawn(PieceColor.BLACK), "e6");
        board.placePiece(new Pawn(PieceColor.BLACK), "e4");
        board.placePiece(new Pawn(PieceColor.BLACK), "d5");
        board.placePiece(new Pawn(PieceColor.BLACK), "f5");

        assertEquals(Set.of("e6", "e4", "d5", "f5"),
                new HashSet<>(rook.getPossibleMoves(board, "e5"))
        );
    }

    @Test
    void shouldAttackFriendlyOccupiedSquare() {
        Rook rook = new Rook(PieceColor.WHITE);
        board.placePiece(rook, "e5");
        board.placePiece(new Pawn(PieceColor.WHITE), "e7");

        assertEquals(true, rook.canAttack(board, "e5", "e7"));
    }

    @Test
    void shouldNotAttackBeyondFriendlyBlocker() {
        Rook rook = new Rook(PieceColor.WHITE);
        board.placePiece(rook, "e5");
        board.placePiece(new Pawn(PieceColor.WHITE), "e7");

        assertEquals(false, rook.canAttack(board, "e5", "e8"));
    }

    @Test
    void shouldNotModifyBoardWhenCalculatingPossibleMoves() {
        Rook rook = new Rook(PieceColor.WHITE);
        board.placePiece(rook, "e5");

        board.placePiece(new Pawn(PieceColor.BLACK), "e6");
        board.placePiece(new Pawn(PieceColor.BLACK), "e4");

        String boardBefore = board.toString();

        rook.getPossibleMoves(board, "e5");

        assertEquals(boardBefore, board.toString());
    }
}