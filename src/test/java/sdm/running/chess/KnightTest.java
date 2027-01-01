package sdm.running.chess;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class KnightTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void shouldMoveInAllEightLShapedDirectionsOnEmptyBoard() {
        Knight knight = new Knight(PieceColor.WHITE);
        board.placePiece(knight, "d4");

        assertEquals(Set.of("b3", "b5", "c2", "c6", "e2", "e6", "f3", "f5"),
                new HashSet<>(knight.getPossibleMoves(board, "d4"))
        );
    }

    @Test
    void shouldRespectBoardBoundaries() {
        Knight knight = new Knight(PieceColor.BLACK);
        board.placePiece(knight, "a1");

        assertEquals(Set.of("b3", "c2"),
                new HashSet<>(knight.getPossibleMoves(board, "a1"))
        );
    }

    @Test
    void shouldJumpOverFriendlyPieces() {
        Knight knight = new Knight(PieceColor.BLACK);
        board.placePiece(knight, "d4");

        board.placePiece(new Pawn(PieceColor.BLACK), "e5");
        board.placePiece(new Pawn(PieceColor.BLACK), "d5");
        board.placePiece(new Pawn(PieceColor.BLACK), "c5");
        board.placePiece(new Pawn(PieceColor.BLACK), "c4");
        board.placePiece(new Pawn(PieceColor.BLACK), "c3");
        board.placePiece(new Pawn(PieceColor.BLACK), "d3");
        board.placePiece(new Pawn(PieceColor.BLACK), "e3");
        board.placePiece(new Pawn(PieceColor.BLACK), "e4");

        assertEquals(Set.of("b3", "b5", "c2", "c6", "e2", "e6", "f3", "f5"),
                new HashSet<>(knight.getPossibleMoves(board, "d4"))
        );
    }

    @Test
    void shouldJumpOverOpponentPieces() {
        Knight knight = new Knight(PieceColor.WHITE);
        board.placePiece(knight, "d4");

        board.placePiece(new Pawn(PieceColor.BLACK), "e5");
        board.placePiece(new Pawn(PieceColor.BLACK), "d5");
        board.placePiece(new Pawn(PieceColor.BLACK), "c5");
        board.placePiece(new Pawn(PieceColor.BLACK), "c4");
        board.placePiece(new Pawn(PieceColor.BLACK), "c3");
        board.placePiece(new Pawn(PieceColor.BLACK), "d3");
        board.placePiece(new Pawn(PieceColor.BLACK), "e3");
        board.placePiece(new Pawn(PieceColor.BLACK), "e4");

        assertEquals(Set.of("b3", "b5", "c2", "c6", "e2", "e6", "f3", "f5"),
                new HashSet<>(knight.getPossibleMoves(board, "d4"))
        );
    }

    @Test
    void shouldHandleFriendlyPiecesOnDestinationSquares() {
        Knight knight = new Knight(PieceColor.BLACK);
        board.placePiece(knight, "d4");

        board.placePiece(new Pawn(PieceColor.BLACK), "b3");
        board.placePiece(new Pawn(PieceColor.BLACK), "b5");
        board.placePiece(new Pawn(PieceColor.BLACK), "c2");
        board.placePiece(new Pawn(PieceColor.BLACK), "c6");
        board.placePiece(new Pawn(PieceColor.BLACK), "e2");
        board.placePiece(new Pawn(PieceColor.BLACK), "e6");
        board.placePiece(new Pawn(PieceColor.BLACK), "f3");

        assertEquals(Set.of("f5"),
                new HashSet<>(knight.getPossibleMoves(board, "d4"))
        );
    }

    @Test
    void shouldCaptureOpponentPiecesOnDestinationSquares() {
        Knight knight = new Knight(PieceColor.WHITE);
        board.placePiece(knight, "d4");

        board.placePiece(new Pawn(PieceColor.BLACK), "b3");
        board.placePiece(new Pawn(PieceColor.BLACK), "b5");
        board.placePiece(new Pawn(PieceColor.BLACK), "c2");
        board.placePiece(new Pawn(PieceColor.BLACK), "c6");
        board.placePiece(new Pawn(PieceColor.BLACK), "e2");
        board.placePiece(new Pawn(PieceColor.BLACK), "e6");
        board.placePiece(new Pawn(PieceColor.BLACK), "f3");
        board.placePiece(new Pawn(PieceColor.BLACK), "f5");

        assertEquals(Set.of("b3", "b5", "c2", "c6", "e2", "e6", "f3", "f5"),
                new HashSet<>(knight.getPossibleMoves(board, "d4"))
        );
    }

    @Test
    void shouldHandleNoAvailableMoves() {
        Knight knight = new Knight(PieceColor.BLACK);
        board.placePiece(knight, "d4");

        board.placePiece(new Pawn(PieceColor.BLACK), "b3");
        board.placePiece(new Pawn(PieceColor.BLACK), "b5");
        board.placePiece(new Pawn(PieceColor.BLACK), "c2");
        board.placePiece(new Pawn(PieceColor.BLACK), "c6");
        board.placePiece(new Pawn(PieceColor.BLACK), "e2");
        board.placePiece(new Pawn(PieceColor.BLACK), "e6");
        board.placePiece(new Pawn(PieceColor.BLACK), "f3");
        board.placePiece(new Pawn(PieceColor.BLACK), "f5");

        assertEquals(Set.of(),
                new HashSet<>(knight.getPossibleMoves(board, "d4"))
        );
    }

    @Test
    void shouldHandleOpponentAndFriendlyPiecesOnDifferentDestinationSquares() {
        Knight knight = new Knight(PieceColor.WHITE);
        board.placePiece(knight, "d4");

        board.placePiece(new Pawn(PieceColor.WHITE), "b3");
        board.placePiece(new Pawn(PieceColor.BLACK), "b5");
        board.placePiece(new Pawn(PieceColor.WHITE), "c2");
        board.placePiece(new Pawn(PieceColor.BLACK), "c6");
        board.placePiece(new Pawn(PieceColor.WHITE), "e2");
        board.placePiece(new Pawn(PieceColor.BLACK), "e6");
        board.placePiece(new Pawn(PieceColor.WHITE), "f3");

        assertEquals(Set.of("b5", "c6", "e6", "f5"),
                new HashSet<>(knight.getPossibleMoves(board, "d4"))
        );
    }

    @Test
    void shouldAttackFriendlyOccupiedSquare() {
        Knight knight = new Knight(PieceColor.WHITE);
        board.placePiece(knight, "d4");
        board.placePiece(new Pawn(PieceColor.WHITE), "f5");

        assertEquals(true, knight.canAttack(board, "d4", "f5"));
    }

    @Test
    void shouldAttackDestinationDespiteInterveningPieces() {
        Knight knight = new Knight(PieceColor.WHITE);
        board.placePiece(knight, "d4");
        board.placePiece(new Pawn(PieceColor.WHITE), "e5");

        assertEquals(true, knight.canAttack(board, "d4", "f5"));
    }

    @Test
    void shouldNotAttackSquareWithInvalidKnightDisplacement() {
        Knight knight = new Knight(PieceColor.WHITE);
        board.placePiece(knight, "e5");

        assertEquals(false, knight.canAttack(board, "e5", "g7"));
    }

    @Test
    void shouldNotModifyBoardWhenCalculatingPossibleMoves() {
        Knight knight = new Knight(PieceColor.BLACK);
        board.placePiece(knight, "d4");

        board.placePiece(new Pawn(PieceColor.BLACK), "e5");
        board.placePiece(new Pawn(PieceColor.BLACK), "d5");

        String boardBefore = board.toString();

        knight.getPossibleMoves(board, "d4");

        assertEquals(boardBefore, board.toString());
    }
}