package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KingTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void shouldMoveToAllAdjacentSquaresOnEmptyBoard() {
        King king = new King(PieceColor.WHITE);
        Square position = Square.fromNotation("d4");

        board.placePiece(king, position);

        assertEquals(
                Set.of(
                        Square.fromNotation("c3"),
                        Square.fromNotation("c4"),
                        Square.fromNotation("c5"),
                        Square.fromNotation("d3"),
                        Square.fromNotation("d5"),
                        Square.fromNotation("e3"),
                        Square.fromNotation("e4"),
                        Square.fromNotation("e5")
                ),
                new HashSet<>(king.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldRespectBoardBoundaries() {
        King king = new King(PieceColor.BLACK);
        Square position = Square.fromNotation("a1");

        board.placePiece(king, position);

        assertEquals(
                Set.of(
                        Square.fromNotation("a2"),
                        Square.fromNotation("b1"),
                        Square.fromNotation("b2")
                ),
                new HashSet<>(king.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldHandleFriendlyPiecesBlockingCorrectly() {
        King king = new King(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");

        board.placePiece(king, position);

        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("f6"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("f5"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("f4"));

        assertEquals(
                Set.of(
                        Square.fromNotation("d6"),
                        Square.fromNotation("e6"),
                        Square.fromNotation("d5"),
                        Square.fromNotation("d4"),
                        Square.fromNotation("e4")
                ),
                new HashSet<>(king.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldHandleOpponentPiecesBlockingCorrectly() {
        King king = new King(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");

        board.placePiece(king, position);

        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("f6"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("f4"));

        assertEquals(
                Set.of(
                        Square.fromNotation("d6"),
                        Square.fromNotation("e6"),
                        Square.fromNotation("f6"),
                        Square.fromNotation("d5"),
                        Square.fromNotation("f5"),
                        Square.fromNotation("d4"),
                        Square.fromNotation("e4"),
                        Square.fromNotation("f4")
                ),
                new HashSet<>(king.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldHandleMultipleBlockersIndependently() {
        King king = new King(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");

        board.placePiece(king, position);

        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("e6"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("e4"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("d5"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("f5"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("f4"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("d6"));

        assertEquals(
                Set.of(
                        Square.fromNotation("e6"),
                        Square.fromNotation("d5"),
                        Square.fromNotation("f4"),
                        Square.fromNotation("f6"),
                        Square.fromNotation("d4")
                ),
                new HashSet<>(king.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldHandleNoAvailableMoves() {
        King king = new King(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");

        board.placePiece(king, position);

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
                new HashSet<>(king.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldHandleCaptureOnAllSides() {
        King king = new King(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");

        board.placePiece(king, position);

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
                        Square.fromNotation("d6"),
                        Square.fromNotation("e6"),
                        Square.fromNotation("f6"),
                        Square.fromNotation("d5"),
                        Square.fromNotation("d4"),
                        Square.fromNotation("e4"),
                        Square.fromNotation("f4"),
                        Square.fromNotation("f5")
                ),
                new HashSet<>(king.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldAttackFriendlyOccupiedSquare() {
        King king = new King(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        Square target = Square.fromNotation("f6");

        board.placePiece(king, position);
        board.placePiece(new Pawn(PieceColor.WHITE), target);

        assertTrue(king.canAttack(board, position, target));
    }

    @Test
    void shouldNotAttackSquareTwoRowsAway() {
        King king = new King(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");

        board.placePiece(king, position);

        assertFalse(
                king.canAttack(board, position, Square.fromNotation("e7"))
        );
    }

    @Test
    void shouldNotAttackSquareTwoColumnsAway() {
        King king = new King(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");

        board.placePiece(king, position);

        assertFalse(
                king.canAttack(board, position, Square.fromNotation("g5"))
        );
    }

    @Test
    void shouldNotAttackSquareWithMultipleRowAndColumnDisplacement() {
        King king = new King(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");

        board.placePiece(king, position);

        assertFalse(
                king.canAttack(board, position, Square.fromNotation("g7"))
        );
    }

    @Test
    void shouldNotAttackItsOwnSquare() {
        King king = new King(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");

        board.placePiece(king, position);

        assertFalse(king.canAttack(board, position, position));
    }

    @Test
    void shouldNotModifyBoardWhenCalculatingPossibleMoves() {
        King king = new King(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");

        board.placePiece(king, position);

        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("d6"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("f4"));

        String boardBefore = board.toString();

        king.getPossibleMoves(board, position);

        assertEquals(boardBefore, board.toString());
    }
}