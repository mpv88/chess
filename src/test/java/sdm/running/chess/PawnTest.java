package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PawnTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @ParameterizedTest
    @CsvSource({
            "WHITE, d4, d5",
            "BLACK, d5, d4"
    })
    void shouldMoveOneSquareForwardOnEmptyBoard(
            PieceColor color, String position, String expectedMove) {

        Pawn pawn = new Pawn(color);
        Square start = Square.fromNotation(position);
        board.placePiece(pawn, start);

        assertEquals(
                Set.of(Square.fromNotation(expectedMove)),
                new HashSet<>(pawn.getPossibleMoves(board, start))
        );
    }

    @ParameterizedTest
    @CsvSource({
            "WHITE, d2, d3, d4",
            "BLACK, d7, d6, d5"
    })
    void shouldMoveTwoSquaresForwardFromStartingRank(
            PieceColor color, String position, String oneSquareMove, String twoSquareMove) {

        Pawn pawn = new Pawn(color);
        Square start = Square.fromNotation(position);
        board.placePiece(pawn, start);

        assertEquals(
                Set.of(
                        Square.fromNotation(oneSquareMove),
                        Square.fromNotation(twoSquareMove)
                ),
                new HashSet<>(pawn.getPossibleMoves(board, start))
        );
    }

    @ParameterizedTest
    @CsvSource({
            "WHITE, d3",
            "BLACK, d6"
    })
    void shouldNotMoveTwoSquaresAfterLeavingStartingRank(
            PieceColor color, String position) {

        Pawn pawn = new Pawn(color);
        Square start = Square.fromNotation(position);
        board.placePiece(pawn, start);

        String expectedMove = color == PieceColor.WHITE ? "d4" : "d5";

        assertEquals(
                Set.of(Square.fromNotation(expectedMove)),
                new HashSet<>(pawn.getPossibleMoves(board, start))
        );
    }

    @ParameterizedTest
    @CsvSource({
            "WHITE, d4, d5",
            "BLACK, d5, d4"
    })
    void shouldNotMoveForwardWhenBlocked(
            PieceColor color, String position, String blockedSquare) {

        Pawn pawn = new Pawn(color);
        Square start = Square.fromNotation(position);
        board.placePiece(pawn, start);

        PieceColor opponentColor = color == PieceColor.WHITE
                ? PieceColor.BLACK : PieceColor.WHITE;

        board.placePiece(new Pawn(opponentColor), Square.fromNotation(blockedSquare));

        assertEquals(
                Set.of(),
                new HashSet<>(pawn.getPossibleMoves(board, start))
        );
    }

    @ParameterizedTest
    @CsvSource({
            "WHITE, d2, d3",
            "BLACK, d7, d6"
    })
    void shouldNotMoveTwoSquaresWhenIntermediateSquareIsBlocked(
            PieceColor color, String position, String blockedSquare) {

        Pawn pawn = new Pawn(color);
        Square start = Square.fromNotation(position);
        board.placePiece(pawn, start);

        PieceColor opponentColor = color == PieceColor.WHITE
                ? PieceColor.BLACK : PieceColor.WHITE;

        board.placePiece(new Pawn(opponentColor), Square.fromNotation(blockedSquare));

        assertEquals(
                Set.of(),
                new HashSet<>(pawn.getPossibleMoves(board, start))
        );
    }

    @ParameterizedTest
    @CsvSource({
            "WHITE, d2, d4",
            "BLACK, d7, d5"
    })
    void shouldNotMoveTwoSquaresWhenDestinationIsBlocked(
            PieceColor color, String position, String blockedSquare) {

        Pawn pawn = new Pawn(color);
        Square start = Square.fromNotation(position);
        board.placePiece(pawn, start);

        PieceColor opponentColor = color == PieceColor.WHITE
                ? PieceColor.BLACK : PieceColor.WHITE;

        board.placePiece(new Pawn(opponentColor), Square.fromNotation(blockedSquare));

        String expectedMove = color == PieceColor.WHITE ? "d3" : "d6";

        assertEquals(
                Set.of(Square.fromNotation(expectedMove)),
                new HashSet<>(pawn.getPossibleMoves(board, start))
        );
    }

    @ParameterizedTest
    @CsvSource({
            "WHITE, d4, c5, e5",
            "BLACK, d5, c4, e4"
    })
    void shouldCaptureOpponentPiecesDiagonally(
            PieceColor color, String position, String leftSquare, String rightSquare) {

        PieceColor opponentColor = color == PieceColor.WHITE
                ? PieceColor.BLACK : PieceColor.WHITE;

        Pawn pawn = new Pawn(color);
        Square start = Square.fromNotation(position);
        board.placePiece(pawn, start);

        board.placePiece(new Pawn(opponentColor), Square.fromNotation(leftSquare));
        board.placePiece(new Pawn(opponentColor), Square.fromNotation(rightSquare));

        String forwardSquare = color == PieceColor.WHITE ? "d5" : "d4";

        assertEquals(
                Set.of(
                        Square.fromNotation(leftSquare),
                        Square.fromNotation(rightSquare),
                        Square.fromNotation(forwardSquare)
                ),
                new HashSet<>(pawn.getPossibleMoves(board, start))
        );
    }

    @Test
    void shouldNotMoveDiagonallyToEmptySquares() {
        Pawn pawn = new Pawn(PieceColor.WHITE);
        Square position = Square.fromNotation("d4");
        board.placePiece(pawn, position);

        assertEquals(
                Set.of(Square.fromNotation("d5")),
                new HashSet<>(pawn.getPossibleMoves(board, position))
        );
    }

    @ParameterizedTest
    @CsvSource({
            "WHITE, d4, c5, e5, d5",
            "BLACK, d5, c4, e4, d4"
    })
    void shouldNotCaptureFriendlyPieces(
            PieceColor color, String position, String leftSquare,
            String rightSquare, String forwardSquare) {

        Pawn pawn = new Pawn(color);
        Square start = Square.fromNotation(position);
        board.placePiece(pawn, start);

        board.placePiece(new Pawn(color), Square.fromNotation(leftSquare));
        board.placePiece(new Pawn(color), Square.fromNotation(rightSquare));

        assertEquals(
                Set.of(Square.fromNotation(forwardSquare)),
                new HashSet<>(pawn.getPossibleMoves(board, start))
        );
    }

    @ParameterizedTest
    @CsvSource({
            "WHITE, h8",
            "BLACK, a1"
    })
    void shouldRespectBoardBoundaries(PieceColor color, String position) {
        Pawn pawn = new Pawn(color);
        Square start = Square.fromNotation(position);
        board.placePiece(pawn, start);

        assertEquals(
                Set.of(),
                new HashSet<>(pawn.getPossibleMoves(board, start))
        );
    }

    @Test
    void shouldNotModifyBoardWhenCalculatingPossibleMoves() {
        Pawn pawn = new Pawn(PieceColor.WHITE);
        Square position = Square.fromNotation("d4");
        board.placePiece(pawn, position);

        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("c5"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("d5"));

        String boardBefore = board.toString();

        pawn.getPossibleMoves(board, position);

        assertEquals(boardBefore, board.toString());
    }

    @ParameterizedTest
    @CsvSource({
            "WHITE, d4, c5",
            "BLACK, d5, c4"
    })
    void shouldAttackFriendlyOccupiedDiagonalSquares(
            PieceColor color, String position, String target) {

        Pawn pawn = new Pawn(color);
        Square start = Square.fromNotation(position);
        Square targetSquare = Square.fromNotation(target);
        board.placePiece(pawn, start);
        board.placePiece(new Pawn(color), targetSquare);

        assertTrue(pawn.canAttack(board, start, targetSquare));
    }

    @ParameterizedTest
    @CsvSource({
            "WHITE, d4, c5, true",
            "WHITE, d4, e5, true",
            "WHITE, d4, c3, false",
            "WHITE, d4, e3, false",
            "WHITE, d4, b5, false",
            "BLACK, d5, c4, true",
            "BLACK, d5, e4, true",
            "BLACK, d5, c6, false",
            "BLACK, d5, e6, false",
            "BLACK, d5, b4, false"
    })
    void shouldDetectAttackedSquares(
            PieceColor color, String position, String target, boolean expected) {

        Pawn pawn = new Pawn(color);
        Square start = Square.fromNotation(position);
        Square targetSquare = Square.fromNotation(target);
        board.placePiece(pawn, start);

        boolean canAttack = pawn.canAttack(board, start, targetSquare);

        if (expected) {
            assertTrue(canAttack);
        } else {
            assertFalse(canAttack);
        }
    }
}