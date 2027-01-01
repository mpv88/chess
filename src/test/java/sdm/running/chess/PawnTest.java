package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PawnTest {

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
        board.placePiece(pawn, position);

        assertEquals(
                Set.of(expectedMove),
                new HashSet<>(pawn.getPossibleMoves(board, position))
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
        board.placePiece(pawn, position);

        assertEquals(
                Set.of(oneSquareMove, twoSquareMove),
                new HashSet<>(pawn.getPossibleMoves(board, position))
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
        board.placePiece(pawn, position);

        assertEquals(
                Set.of(position.equals("d3") ? "d4" : "d5"),
                new HashSet<>(pawn.getPossibleMoves(board, position))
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
        board.placePiece(pawn, position);
        board.placePiece(new Pawn(color == PieceColor.WHITE
                ? PieceColor.BLACK : PieceColor.WHITE), blockedSquare);

        assertEquals(
                Set.of(),
                new HashSet<>(pawn.getPossibleMoves(board, position))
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
        board.placePiece(pawn, position);
        board.placePiece(new Pawn(color == PieceColor.WHITE
                ? PieceColor.BLACK : PieceColor.WHITE), blockedSquare);

        assertEquals(
                Set.of(),
                new HashSet<>(pawn.getPossibleMoves(board, position))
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
        board.placePiece(pawn, position);
        board.placePiece(new Pawn(color == PieceColor.WHITE
                ? PieceColor.BLACK : PieceColor.WHITE), blockedSquare);

        assertEquals(
                Set.of(blockedSquare.equals("d4") ? "d3" : "d6"),
                new HashSet<>(pawn.getPossibleMoves(board, position))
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
        board.placePiece(pawn, position);
        board.placePiece(new Pawn(opponentColor), leftSquare);
        board.placePiece(new Pawn(opponentColor), rightSquare);

        assertEquals(
                Set.of(leftSquare, rightSquare, color == PieceColor.WHITE ? "d5" : "d4"),
                new HashSet<>(pawn.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldNotMoveDiagonallyToEmptySquares() {
        Pawn pawn = new Pawn(PieceColor.WHITE);
        board.placePiece(pawn, "d4");

        assertEquals(
                Set.of("d5"),
                new HashSet<>(pawn.getPossibleMoves(board, "d4"))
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
        board.placePiece(pawn, position);
        board.placePiece(new Pawn(color), leftSquare);
        board.placePiece(new Pawn(color), rightSquare);

        assertEquals(
                Set.of(forwardSquare),
                new HashSet<>(pawn.getPossibleMoves(board, position))
        );
    }

    @ParameterizedTest
    @CsvSource({
            "WHITE, h8",
            "BLACK, a1"
    })
    void shouldRespectBoardBoundaries(PieceColor color, String position) {
        Pawn pawn = new Pawn(color);
        board.placePiece(pawn, position);

        assertEquals(
                Set.of(),
                new HashSet<>(pawn.getPossibleMoves(board, position))
        );
    }

    @Test
    void shouldNotModifyBoardWhenCalculatingPossibleMoves() {
        Pawn pawn = new Pawn(PieceColor.WHITE);
        board.placePiece(pawn, "d4");
        board.placePiece(new Pawn(PieceColor.BLACK), "c5");
        board.placePiece(new Pawn(PieceColor.BLACK), "d5");

        String boardBefore = board.toString();

        pawn.getPossibleMoves(board, "d4");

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
        board.placePiece(pawn, position);
        board.placePiece(new Pawn(color), target);

        assertEquals(true, pawn.canAttack(board, position, target));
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
        board.placePiece(pawn, position);

        assertEquals(expected, pawn.canAttack(board, position, target));
    }
}