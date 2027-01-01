package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QueenTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void shouldTraverseAllDiagonalAndOrthogonalSquaresOnEmptyBoard() {
        Queen queen = new Queen(PieceColor.WHITE);
        Square position = Square.fromNotation("d4");
        board.placePiece(queen, position);

        assertEquals(
                Set.of(
                        Square.fromNotation("c3"), Square.fromNotation("b2"),
                        Square.fromNotation("a1"), Square.fromNotation("e5"),
                        Square.fromNotation("f6"), Square.fromNotation("g7"),
                        Square.fromNotation("h8"), Square.fromNotation("c5"),
                        Square.fromNotation("b6"), Square.fromNotation("a7"),
                        Square.fromNotation("e3"), Square.fromNotation("f2"),
                        Square.fromNotation("g1"), Square.fromNotation("d5"),
                        Square.fromNotation("d6"), Square.fromNotation("d7"),
                        Square.fromNotation("d8"), Square.fromNotation("d3"),
                        Square.fromNotation("d2"), Square.fromNotation("d1"),
                        Square.fromNotation("a4"), Square.fromNotation("b4"),
                        Square.fromNotation("c4"), Square.fromNotation("e4"),
                        Square.fromNotation("f4"), Square.fromNotation("g4"),
                        Square.fromNotation("h4")
                ),
                new HashSet<>(queen.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldRespectBoardBoundaries() {
        Queen queen = new Queen(PieceColor.BLACK);
        Square position = Square.fromNotation("a1");
        board.placePiece(queen, position);

        assertEquals(
                Set.of(
                        Square.fromNotation("b2"), Square.fromNotation("c3"),
                        Square.fromNotation("d4"), Square.fromNotation("e5"),
                        Square.fromNotation("f6"), Square.fromNotation("g7"),
                        Square.fromNotation("h8"), Square.fromNotation("a2"),
                        Square.fromNotation("a3"), Square.fromNotation("a4"),
                        Square.fromNotation("a5"), Square.fromNotation("a6"),
                        Square.fromNotation("a7"), Square.fromNotation("a8"),
                        Square.fromNotation("b1"), Square.fromNotation("c1"),
                        Square.fromNotation("d1"), Square.fromNotation("e1"),
                        Square.fromNotation("f1"), Square.fromNotation("g1"),
                        Square.fromNotation("h1")
                ),
                new HashSet<>(queen.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldHandleFriendlyPiecesBlockingCorrectly() {
        Queen queen = new Queen(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        board.placePiece(queen, position);

        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("f6"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("f5"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("f4"));

        assertEquals(
                Set.of(
                        Square.fromNotation("d4"), Square.fromNotation("c3"),
                        Square.fromNotation("b2"), Square.fromNotation("a1"),
                        Square.fromNotation("d5"), Square.fromNotation("c5"),
                        Square.fromNotation("b5"), Square.fromNotation("a5"),
                        Square.fromNotation("e6"), Square.fromNotation("e7"),
                        Square.fromNotation("e8"), Square.fromNotation("e4"),
                        Square.fromNotation("e3"), Square.fromNotation("e2"),
                        Square.fromNotation("e1"), Square.fromNotation("d6"),
                        Square.fromNotation("c7"), Square.fromNotation("b8")
                ),
                new HashSet<>(queen.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldHandleOpponentPiecesBlockingCorrectly() {
        Queen queen = new Queen(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        board.placePiece(queen, position);

        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("d6"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("f4"));

        assertEquals(
                Set.of(
                        Square.fromNotation("d4"), Square.fromNotation("c3"),
                        Square.fromNotation("b2"), Square.fromNotation("a1"),
                        Square.fromNotation("f6"), Square.fromNotation("g7"),
                        Square.fromNotation("h8"), Square.fromNotation("d6"),
                        Square.fromNotation("f4"), Square.fromNotation("d5"),
                        Square.fromNotation("c5"), Square.fromNotation("b5"),
                        Square.fromNotation("a5"), Square.fromNotation("f5"),
                        Square.fromNotation("g5"), Square.fromNotation("h5"),
                        Square.fromNotation("e6"), Square.fromNotation("e7"),
                        Square.fromNotation("e8"), Square.fromNotation("e4"),
                        Square.fromNotation("e3"), Square.fromNotation("e2"),
                        Square.fromNotation("e1")
                ),
                new HashSet<>(queen.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldHandleMultipleBlockersIndependently() {
        Queen queen = new Queen(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        board.placePiece(queen, position);

        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("e6"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("e4"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("d5"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("f5"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("f4"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("d6"));

        assertEquals(
                Set.of(
                        Square.fromNotation("e6"), Square.fromNotation("d5"),
                        Square.fromNotation("f4"), Square.fromNotation("d4"),
                        Square.fromNotation("c3"), Square.fromNotation("b2"),
                        Square.fromNotation("a1"), Square.fromNotation("f6"),
                        Square.fromNotation("g7"), Square.fromNotation("h8")
                ),
                new HashSet<>(queen.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldHandleNoAvailableMoves() {
        Queen queen = new Queen(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        board.placePiece(queen, position);

        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("d6"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("e6"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("f6"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("d5"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("d4"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("e4"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("f4"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("f5"));

        assertEquals(
                Set.of(),
                new HashSet<>(queen.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldHandleCaptureOnAllSides() {
        Queen queen = new Queen(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        board.placePiece(queen, position);

        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("d6"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("e6"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("f6"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("d5"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("d4"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("e4"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("f4"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("f5"));

        assertEquals(
                Set.of(
                        Square.fromNotation("d6"), Square.fromNotation("e6"),
                        Square.fromNotation("f6"), Square.fromNotation("d5"),
                        Square.fromNotation("d4"), Square.fromNotation("e4"),
                        Square.fromNotation("f4"), Square.fromNotation("f5")
                ),
                new HashSet<>(queen.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldAttackFriendlyOccupiedSquare() {
        Queen queen = new Queen(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        Square target = Square.fromNotation("e7");
        board.placePiece(queen, position);
        board.placePiece(new Pawn(PieceColor.WHITE), target);

        assertTrue(queen.canAttack(board, position, target));
    }

    @Test
    void shouldNotAttackBeyondFriendlyBlocker() {
        Queen queen = new Queen(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        Square target = Square.fromNotation("e8");
        board.placePiece(queen, position);
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("e7"));

        assertFalse(queen.canAttack(board, position, target));
    }

    @Test
    void shouldNotModifyBoardWhenCalculatingPossibleMoves() {
        Queen queen = new Queen(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        board.placePiece(queen, position);

        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("d6"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("f4"));

        String boardBefore = board.toString();

        queen.getPossibleMoves(board, position);

        assertEquals(boardBefore, board.toString());
    }
}