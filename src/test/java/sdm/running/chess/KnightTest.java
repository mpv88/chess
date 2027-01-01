package sdm.running.chess;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KnightTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void shouldMoveInAllEightLShapedDirectionsOnEmptyBoard() {
        Knight knight = new Knight(PieceColor.WHITE);
        Square position = Square.fromNotation("d4");

        board.placePiece(knight, position);

        assertEquals(
                Set.of(
                        Square.fromNotation("b3"),
                        Square.fromNotation("b5"),
                        Square.fromNotation("c2"),
                        Square.fromNotation("c6"),
                        Square.fromNotation("e2"),
                        Square.fromNotation("e6"),
                        Square.fromNotation("f3"),
                        Square.fromNotation("f5")
                ),
                new HashSet<>(knight.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldRespectBoardBoundaries() {
        Knight knight = new Knight(PieceColor.BLACK);
        Square position = Square.fromNotation("a1");

        board.placePiece(knight, position);

        assertEquals(
                Set.of(
                        Square.fromNotation("b3"),
                        Square.fromNotation("c2")
                ),
                new HashSet<>(knight.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldJumpOverFriendlyPieces() {
        Knight knight = new Knight(PieceColor.BLACK);
        Square position = Square.fromNotation("d4");

        board.placePiece(knight, position);

        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("e5"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("d5"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("c5"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("c4"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("c3"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("d3"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("e3"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("e4"));

        assertEquals(
                Set.of(
                        Square.fromNotation("b3"),
                        Square.fromNotation("b5"),
                        Square.fromNotation("c2"),
                        Square.fromNotation("c6"),
                        Square.fromNotation("e2"),
                        Square.fromNotation("e6"),
                        Square.fromNotation("f3"),
                        Square.fromNotation("f5")
                ),
                new HashSet<>(knight.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldJumpOverOpponentPieces() {
        Knight knight = new Knight(PieceColor.WHITE);
        Square position = Square.fromNotation("d4");

        board.placePiece(knight, position);

        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("e5"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("d5"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("c5"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("c4"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("c3"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("d3"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("e3"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("e4"));

        assertEquals(
                Set.of(
                        Square.fromNotation("b3"),
                        Square.fromNotation("b5"),
                        Square.fromNotation("c2"),
                        Square.fromNotation("c6"),
                        Square.fromNotation("e2"),
                        Square.fromNotation("e6"),
                        Square.fromNotation("f3"),
                        Square.fromNotation("f5")
                ),
                new HashSet<>(knight.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldHandleFriendlyPiecesOnDestinationSquares() {
        Knight knight = new Knight(PieceColor.BLACK);
        Square position = Square.fromNotation("d4");

        board.placePiece(knight, position);

        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("b3"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("b5"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("c2"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("c6"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("e2"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("e6"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("f3"));

        assertEquals(
                Set.of(Square.fromNotation("f5")),
                new HashSet<>(knight.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldCaptureOpponentPiecesOnDestinationSquares() {
        Knight knight = new Knight(PieceColor.WHITE);
        Square position = Square.fromNotation("d4");

        board.placePiece(knight, position);

        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("b3"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("b5"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("c2"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("c6"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("e2"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("e6"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("f3"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("f5"));

        assertEquals(
                Set.of(
                        Square.fromNotation("b3"),
                        Square.fromNotation("b5"),
                        Square.fromNotation("c2"),
                        Square.fromNotation("c6"),
                        Square.fromNotation("e2"),
                        Square.fromNotation("e6"),
                        Square.fromNotation("f3"),
                        Square.fromNotation("f5")
                ),
                new HashSet<>(knight.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldHandleNoAvailableMoves() {
        Knight knight = new Knight(PieceColor.BLACK);
        Square position = Square.fromNotation("d4");

        board.placePiece(knight, position);

        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("b3"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("b5"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("c2"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("c6"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("e2"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("e6"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("f3"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("f5"));

        assertEquals(
                Set.of(),
                new HashSet<>(knight.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldHandleOpponentAndFriendlyPiecesOnDifferentDestinationSquares() {
        Knight knight = new Knight(PieceColor.WHITE);
        Square position = Square.fromNotation("d4");

        board.placePiece(knight, position);

        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("b3"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("b5"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("c2"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("c6"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("e2"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("e6"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("f3"));

        assertEquals(
                Set.of(
                        Square.fromNotation("b5"),
                        Square.fromNotation("c6"),
                        Square.fromNotation("e6"),
                        Square.fromNotation("f5")
                ),
                new HashSet<>(knight.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldAttackFriendlyOccupiedSquare() {
        Knight knight = new Knight(PieceColor.WHITE);
        Square position = Square.fromNotation("d4");
        Square target = Square.fromNotation("f5");

        board.placePiece(knight, position);
        board.placePiece(new Pawn(PieceColor.WHITE), target);

        assertTrue(knight.canAttack(board, position, target));
    }

    @Test
    void shouldAttackDestinationDespiteInterveningPieces() {
        Knight knight = new Knight(PieceColor.WHITE);
        Square position = Square.fromNotation("d4");
        Square target = Square.fromNotation("f5");

        board.placePiece(knight, position);
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("e5"));

        assertTrue(knight.canAttack(board, position, target));
    }

    @Test
    void shouldNotAttackSquareWithInvalidKnightDisplacement() {
        Knight knight = new Knight(PieceColor.WHITE);
        Square position = Square.fromNotation("e5");
        Square target = Square.fromNotation("g7");

        board.placePiece(knight, position);

        assertFalse(knight.canAttack(board, position, target));
    }

    @Test
    void shouldNotModifyBoardWhenCalculatingPossibleMoves() {
        Knight knight = new Knight(PieceColor.BLACK);
        Square position = Square.fromNotation("d4");

        board.placePiece(knight, position);

        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("e5"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("d5"));

        String boardBefore = board.toString();

        knight.getPossibleMoves(board, position);

        assertEquals(boardBefore, board.toString());
    }
}