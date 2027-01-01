package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BishopTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void shouldTraverseAllDiagonalSquaresOnEmptyBoard() {
        Bishop bishop = new Bishop(PieceColor.WHITE);
        Square position = Square.fromNotation("d4");
        board.placePiece(bishop, position);

        assertEquals(
                Set.of(
                        Square.fromNotation("c3"), Square.fromNotation("b2"),
                        Square.fromNotation("a1"), Square.fromNotation("e5"),
                        Square.fromNotation("f6"), Square.fromNotation("g7"),
                        Square.fromNotation("h8"), Square.fromNotation("c5"),
                        Square.fromNotation("b6"), Square.fromNotation("a7"),
                        Square.fromNotation("e3"), Square.fromNotation("f2"),
                        Square.fromNotation("g1")
                ),
                new HashSet<>(bishop.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldRespectBoardBoundaries() {
        Bishop bishop = new Bishop(PieceColor.BLACK);
        Square position = Square.fromNotation("a1");
        board.placePiece(bishop, position);

        assertEquals(
                Set.of(
                        Square.fromNotation("b2"), Square.fromNotation("c3"),
                        Square.fromNotation("d4"), Square.fromNotation("e5"),
                        Square.fromNotation("f6"), Square.fromNotation("g7"),
                        Square.fromNotation("h8")
                ),
                new HashSet<>(bishop.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldHandleFriendlyPiecesBlockingCorrectly() {
        Bishop bishop = new Bishop(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        board.placePiece(bishop, position);

        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("d6"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("f4"));

        assertEquals(
                Set.of(
                        Square.fromNotation("d4"), Square.fromNotation("c3"),
                        Square.fromNotation("b2"), Square.fromNotation("a1"),
                        Square.fromNotation("f6"), Square.fromNotation("g7"),
                        Square.fromNotation("h8")
                ),
                new HashSet<>(bishop.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldHandleOpponentPiecesBlockingCorrectly() {
        Bishop bishop = new Bishop(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        board.placePiece(bishop, position);

        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("d6"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("f4"));

        assertEquals(
                Set.of(
                        Square.fromNotation("d4"), Square.fromNotation("c3"),
                        Square.fromNotation("b2"), Square.fromNotation("a1"),
                        Square.fromNotation("f6"), Square.fromNotation("g7"),
                        Square.fromNotation("h8"), Square.fromNotation("d6"),
                        Square.fromNotation("f4")
                ),
                new HashSet<>(bishop.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldHandleMultipleBlockersIndependently() {
        Bishop bishop = new Bishop(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        board.placePiece(bishop, position);

        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("d6"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("f4"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("d4"));

        assertEquals(
                Set.of(
                        Square.fromNotation("d4"), Square.fromNotation("f6"),
                        Square.fromNotation("g7"), Square.fromNotation("h8"),
                        Square.fromNotation("d6")
                ),
                new HashSet<>(bishop.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldHandleNoAvailableMoves() {
        Bishop bishop = new Bishop(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        board.placePiece(bishop, position);

        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("d6"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("d4"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("f6"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("f4"));

        assertEquals(
                Set.of(),
                new HashSet<>(bishop.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldHandleCaptureOnAllSides() {
        Bishop bishop = new Bishop(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        board.placePiece(bishop, position);

        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("d6"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("d4"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("f6"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("f4"));

        assertEquals(
                Set.of(
                        Square.fromNotation("d6"), Square.fromNotation("d4"),
                        Square.fromNotation("f6"), Square.fromNotation("f4")
                ),
                new HashSet<>(bishop.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldAttackFriendlyOccupiedSquare() {
        Bishop bishop = new Bishop(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        Square target = Square.fromNotation("d6");
        board.placePiece(bishop, position);
        board.placePiece(new Pawn(PieceColor.WHITE), target);

        assertTrue(bishop.canAttack(board, position, target));
    }

    @Test
    void shouldNotAttackBeyondFriendlyBlocker() {
        Bishop bishop = new Bishop(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        Square target = Square.fromNotation("c7");
        board.placePiece(bishop, position);
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("d6"));

        assertFalse(bishop.canAttack(board, position, target));
    }

    @Test
    void shouldNotModifyBoardWhenCalculatingPossibleMoves() {
        Bishop bishop = new Bishop(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        board.placePiece(bishop, position);

        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("d6"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("f4"));

        String boardBefore = board.toString();

        bishop.getPossibleMoves(board, position);

        assertEquals(boardBefore, board.toString());
    }
}