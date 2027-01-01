package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BishopTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void shouldTraverseAllDiagonalSquaresOnEmptyBoard() {
        Bishop bishop = new Bishop(PieceColor.WHITE);
        board.placePiece(bishop, "d4");

        assertEquals(
                Set.of("c3", "b2", "a1", "e5", "f6", "g7", "h8",
                        "c5", "b6", "a7", "e3", "f2", "g1"),
                new HashSet<>(bishop.getPossibleMoves(board, "d4"))
        );
    }

    @Test
    void shouldRespectBoardBoundaries() {
        Bishop bishop = new Bishop(PieceColor.BLACK);
        board.placePiece(bishop, "a1");

        assertEquals(
                Set.of("b2", "c3", "d4", "e5", "f6", "g7", "h8"),
                new HashSet<>(bishop.getPossibleMoves(board, "a1"))
        );
    }

    @Test
    void shouldHandleFriendlyPiecesBlockingCorrectly() {
        Bishop bishop = new Bishop(PieceColor.WHITE);
        board.placePiece(bishop, "e5");

        board.placePiece(new Pawn(PieceColor.WHITE), "d6");
        board.placePiece(new Pawn(PieceColor.WHITE), "f4");

        assertEquals(Set.of("d4", "c3", "b2", "a1", "f6", "g7", "h8"),
                new HashSet<>(bishop.getPossibleMoves(board, "e5"))
        );
    }

    @Test
    void shouldHandleOpponentPiecesBlockingCorrectly() {
        Bishop bishop = new Bishop(PieceColor.WHITE);
        board.placePiece(bishop, "e5");

        board.placePiece(new Pawn(PieceColor.BLACK), "d6");
        board.placePiece(new Pawn(PieceColor.BLACK), "f4");

        assertEquals(Set.of("d4", "c3", "b2", "a1", "f6", "g7", "h8", "d6", "f4"),
                new HashSet<>(bishop.getPossibleMoves(board, "e5"))
        );
    }

    @Test
    void shouldHandleMultipleBlockersIndependently() {
        Bishop bishop = new Bishop(PieceColor.WHITE);
        board.placePiece(bishop, "e5");

        board.placePiece(new Pawn(PieceColor.BLACK), "d6");
        board.placePiece(new Pawn(PieceColor.WHITE), "f4");
        board.placePiece(new Pawn(PieceColor.BLACK), "d4");

        assertEquals(Set.of("d4", "f6", "g7", "h8", "d6"),
                new HashSet<>(bishop.getPossibleMoves(board, "e5"))
        );
    }

    @Test
    void shouldHandleNoAvailableMoves() {
        Bishop bishop = new Bishop(PieceColor.WHITE);
        board.placePiece(bishop, "e5");

        board.placePiece(new Pawn(PieceColor.WHITE), "d6");
        board.placePiece(new Pawn(PieceColor.WHITE), "d4");
        board.placePiece(new Pawn(PieceColor.WHITE), "f6");
        board.placePiece(new Pawn(PieceColor.WHITE), "f4");

        assertEquals(Set.of(),
                new HashSet<>(bishop.getPossibleMoves(board, "e5"))
        );
    }

    @Test
    void shouldHandleCaptureOnAllSides() {
        Bishop bishop = new Bishop(PieceColor.WHITE);
        board.placePiece(bishop, "e5");

        board.placePiece(new Pawn(PieceColor.BLACK), "d6");
        board.placePiece(new Pawn(PieceColor.BLACK), "d4");
        board.placePiece(new Pawn(PieceColor.BLACK), "f6");
        board.placePiece(new Pawn(PieceColor.BLACK), "f4");

        assertEquals(Set.of("d6", "d4", "f6", "f4"),
                new HashSet<>(bishop.getPossibleMoves(board, "e5"))
        );
    }

    @Test
    void shouldAttackFriendlyOccupiedSquare() {
        Bishop bishop = new Bishop(PieceColor.WHITE);
        board.placePiece(bishop, "e5");
        board.placePiece(new Pawn(PieceColor.WHITE), "d6");

        assertEquals(true, bishop.canAttack(board, "e5", "d6"));
    }

    @Test
    void shouldNotAttackBeyondFriendlyBlocker() {
        Bishop bishop = new Bishop(PieceColor.WHITE);
        board.placePiece(bishop, "e5");
        board.placePiece(new Pawn(PieceColor.WHITE), "d6");

        assertEquals(false, bishop.canAttack(board, "e5", "c7"));
    }

    @Test
    void shouldNotModifyBoardWhenCalculatingPossibleMoves() {
        Bishop bishop = new Bishop(PieceColor.WHITE);
        board.placePiece(bishop, "e5");

        board.placePiece(new Pawn(PieceColor.BLACK), "d6");
        board.placePiece(new Pawn(PieceColor.BLACK), "f4");

        String boardBefore = board.toString();

        bishop.getPossibleMoves(board, "e5");

        assertEquals(boardBefore, board.toString());
    }
}