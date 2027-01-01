package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RookTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void shouldTraverseAllSquaresInRankAndFileOnEmptyBoard() {
        Rook rook = new Rook(PieceColor.WHITE);
        Square position = Square.fromNotation("d4");
        board.placePiece(rook, position);

        assertEquals(
                Set.of(
                        Square.fromNotation("d1"), Square.fromNotation("d2"),
                        Square.fromNotation("d3"), Square.fromNotation("d5"),
                        Square.fromNotation("d6"), Square.fromNotation("d7"),
                        Square.fromNotation("d8"), Square.fromNotation("a4"),
                        Square.fromNotation("b4"), Square.fromNotation("c4"),
                        Square.fromNotation("e4"), Square.fromNotation("f4"),
                        Square.fromNotation("g4"), Square.fromNotation("h4")
                ),
                new HashSet<>(rook.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldRespectBoardBoundaries() {
        Rook rook = new Rook(PieceColor.BLACK);
        Square position = Square.fromNotation("a1");
        board.placePiece(rook, position);

        assertEquals(
                Set.of(
                        Square.fromNotation("a2"), Square.fromNotation("a3"),
                        Square.fromNotation("a4"), Square.fromNotation("a5"),
                        Square.fromNotation("a6"), Square.fromNotation("a7"),
                        Square.fromNotation("a8"), Square.fromNotation("b1"),
                        Square.fromNotation("c1"), Square.fromNotation("d1"),
                        Square.fromNotation("e1"), Square.fromNotation("f1"),
                        Square.fromNotation("g1"), Square.fromNotation("h1")
                ),
                new HashSet<>(rook.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldHandleFriendlyPiecesBlockingCorrectly() {
        Rook rook = new Rook(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        board.placePiece(rook, position);

        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("e7"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("d5"));

        assertEquals(
                Set.of(
                        Square.fromNotation("e6"), Square.fromNotation("e4"),
                        Square.fromNotation("e3"), Square.fromNotation("e2"),
                        Square.fromNotation("e1"), Square.fromNotation("f5"),
                        Square.fromNotation("g5"), Square.fromNotation("h5")
                ),
                new HashSet<>(rook.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldHandleOpponentPiecesBlockingCorrectly() {
        Rook rook = new Rook(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        board.placePiece(rook, position);

        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("e7"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("d5"));

        assertEquals(
                Set.of(
                        Square.fromNotation("e6"), Square.fromNotation("e7"),
                        Square.fromNotation("e4"), Square.fromNotation("e3"),
                        Square.fromNotation("e2"), Square.fromNotation("e1"),
                        Square.fromNotation("d5"), Square.fromNotation("f5"),
                        Square.fromNotation("g5"), Square.fromNotation("h5")
                ),
                new HashSet<>(rook.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldHandleMultipleBlockersIndependently() {
        Rook rook = new Rook(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        board.placePiece(rook, position);

        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("e7"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("d5"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("f5"));

        assertEquals(
                Set.of(
                        Square.fromNotation("e6"), Square.fromNotation("e7"),
                        Square.fromNotation("e4"), Square.fromNotation("e3"),
                        Square.fromNotation("e2"), Square.fromNotation("e1"),
                        Square.fromNotation("f5")
                ),
                new HashSet<>(rook.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldHandleNoAvailableMoves() {
        Rook rook = new Rook(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        board.placePiece(rook, position);

        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("e6"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("e4"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("d5"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("f5"));

        assertEquals(
                Set.of(),
                new HashSet<>(rook.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldHandleCaptureOnAllSides() {
        Rook rook = new Rook(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        board.placePiece(rook, position);

        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("e6"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("e4"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("d5"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("f5"));

        assertEquals(
                Set.of(
                        Square.fromNotation("e6"), Square.fromNotation("e4"),
                        Square.fromNotation("d5"), Square.fromNotation("f5")
                ),
                new HashSet<>(rook.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldAttackFriendlyOccupiedSquare() {
        Rook rook = new Rook(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        Square target = Square.fromNotation("e7");
        board.placePiece(rook, position);
        board.placePiece(new Pawn(PieceColor.WHITE), target);

        assertTrue(rook.canAttack(board, position, target));
    }

    @Test
    void shouldNotAttackBeyondFriendlyBlocker() {
        Rook rook = new Rook(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        Square target = Square.fromNotation("e8");
        board.placePiece(rook, position);
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("e7"));

        assertFalse(rook.canAttack(board, position, target));
    }

    @Test
    void shouldNotModifyBoardWhenCalculatingPossibleMoves() {
        Rook rook = new Rook(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        board.placePiece(rook, position);

        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("e6"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("e4"));

        String boardBefore = board.toString();

        rook.getPossibleMoves(board, position);

        assertEquals(boardBefore, board.toString());
    }
}