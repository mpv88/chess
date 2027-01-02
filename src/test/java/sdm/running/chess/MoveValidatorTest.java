package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoveValidatorTest {

    private Board board;
    private MoveValidator moveValidator;

    @BeforeEach
    void setUp() {
        board = new Board();
        moveValidator = new MoveValidator();

        board.placePiece(new King(PieceColor.WHITE), Square.fromNotation("e1"));
        board.placePiece(new King(PieceColor.BLACK), Square.fromNotation("h8"));
    }

    @Test
    void shouldRejectMoveFromEmptySquare() {
        assertThrows(IllegalArgumentException.class,
                () -> moveValidator.validate(
                        board,
                        new Move(Square.fromNotation("a3"), Square.fromNotation("a4"),
                                Optional.empty()),
                        PieceColor.WHITE));
    }

    @Test
    void shouldRejectMovingOpponentPiece() {
        board.placePiece(new Rook(PieceColor.BLACK), Square.fromNotation("a8"));

        assertThrows(IllegalArgumentException.class,
                () -> moveValidator.validate(
                        board,
                        new Move(Square.fromNotation("a8"), Square.fromNotation("a7"),
                                Optional.empty()),
                        PieceColor.WHITE));
    }

    @Test
    void shouldRejectCapturingFriendlyPiece() {
        board.placePiece(new Rook(PieceColor.WHITE), Square.fromNotation("a1"));
        board.placePiece(new Bishop(PieceColor.WHITE), Square.fromNotation("a2"));

        assertThrows(IllegalArgumentException.class,
                () -> moveValidator.validate(
                        board,
                        new Move(Square.fromNotation("a1"), Square.fromNotation("a2"),
                                Optional.empty()),
                        PieceColor.WHITE));
    }

    @Test
    void shouldRejectMoveOutsidePieceMovementRules() {
        board.placePiece(new Rook(PieceColor.WHITE), Square.fromNotation("a1"));

        assertThrows(IllegalArgumentException.class,
                () -> moveValidator.validate(
                        board,
                        new Move(Square.fromNotation("a1"), Square.fromNotation("b3"),
                                Optional.empty()),
                        PieceColor.WHITE));
    }

    @Test
    void shouldAcceptValidMove() {
        board.placePiece(new Rook(PieceColor.WHITE), Square.fromNotation("a1"));

        assertDoesNotThrow(
                () -> moveValidator.validate(
                        board,
                        new Move(Square.fromNotation("a1"), Square.fromNotation("a4"),
                                Optional.empty()),
                        PieceColor.WHITE));
    }

    @Test
    void shouldAcceptCaptureOfOpponentPiece() {
        board.placePiece(new Rook(PieceColor.WHITE), Square.fromNotation("a1"));
        board.placePiece(new Knight(PieceColor.BLACK), Square.fromNotation("a4"));

        assertDoesNotThrow(
                () -> moveValidator.validate(
                        board,
                        new Move(Square.fromNotation("a1"), Square.fromNotation("a4"),
                                Optional.empty()),
                        PieceColor.WHITE));
    }

    @Test
    void shouldRejectMoveThatLeavesKingInCheck() {
        board.placePiece(new Rook(PieceColor.WHITE), Square.fromNotation("e2"));
        board.placePiece(new Rook(PieceColor.BLACK), Square.fromNotation("e8"));

        assertThrows(IllegalArgumentException.class,
                () -> moveValidator.validate(
                        board,
                        new Move(Square.fromNotation("e2"), Square.fromNotation("d2"),
                                Optional.empty()),
                        PieceColor.WHITE));
    }

    @Test
    void shouldRejectKingMovingOntoAttackedSquare() {
        board.placePiece(new Rook(PieceColor.BLACK), Square.fromNotation("e8"));

        assertThrows(IllegalArgumentException.class,
                () -> moveValidator.validate(
                        board,
                        new Move(Square.fromNotation("e1"), Square.fromNotation("e2"),
                                Optional.empty()),
                        PieceColor.WHITE));
    }

    @Test
    void shouldAllowResolvingCheckByMovingKing() {
        board.placePiece(new Rook(PieceColor.BLACK), Square.fromNotation("e7"));

        assertDoesNotThrow(
                () -> moveValidator.validate(
                        board,
                        new Move(Square.fromNotation("e1"), Square.fromNotation("f1"),
                                Optional.empty()),
                        PieceColor.WHITE));
    }

    @Test
    void shouldAllowResolvingCheckByBlockingAttack() {
        board.placePiece(new Rook(PieceColor.BLACK), Square.fromNotation("e8"));
        board.placePiece(new Rook(PieceColor.WHITE), Square.fromNotation("a4"));

        assertDoesNotThrow(
                () -> moveValidator.validate(
                        board,
                        new Move(Square.fromNotation("a4"), Square.fromNotation("e4"),
                                Optional.empty()),
                        PieceColor.WHITE));
    }

    @Test
    void shouldAllowResolvingCheckByCapturingAttackingPiece() {
        board.placePiece(new Rook(PieceColor.BLACK), Square.fromNotation("e8"));
        board.placePiece(new Queen(PieceColor.WHITE), Square.fromNotation("b5"));

        assertDoesNotThrow(
                () -> moveValidator.validate(
                        board,
                        new Move(Square.fromNotation("b5"), Square.fromNotation("e8"),
                                Optional.empty()),
                        PieceColor.WHITE));
    }

    @Test
    void shouldPreserveOriginalBoardAfterSuccessfulValidation() {
        board.placePiece(new Rook(PieceColor.WHITE), Square.fromNotation("a1"));
        String originalBoard = board.toString();

        moveValidator.validate(
                board,
                new Move(Square.fromNotation("a1"), Square.fromNotation("a4"),
                        Optional.empty()),
                PieceColor.WHITE);

        assertEquals(originalBoard, board.toString());
    }

    @Test
    void shouldPreserveOriginalBoardAfterRejectedValidation() {
        board.placePiece(new Rook(PieceColor.WHITE), Square.fromNotation("e2"));
        board.placePiece(new Rook(PieceColor.BLACK), Square.fromNotation("e8"));
        String originalBoard = board.toString();

        assertThrows(IllegalArgumentException.class,
                () -> moveValidator.validate(
                        board,
                        new Move(Square.fromNotation("e2"), Square.fromNotation("d2"),
                                Optional.empty()),
                        PieceColor.WHITE));

        assertEquals(originalBoard, board.toString());
    }

    @ParameterizedTest
    @MethodSource("provideValidPromotionScenarios")
    void shouldAcceptValidPromotionChoices(
            PieceColor color, String from, String to, PieceType promotion) {

        board.placePiece(new Pawn(color), Square.fromNotation(from));

        Move move = new Move(
                Square.fromNotation(from),
                Square.fromNotation(to),
                Optional.of(promotion));

        assertDoesNotThrow(() ->
                moveValidator.validate(board, move, color));
    }

    static Stream<Arguments> provideValidPromotionScenarios() {
        return Stream.of(
                PieceColor.WHITE,
                PieceColor.BLACK
        ).flatMap(color -> Stream.of(
                PieceType.QUEEN,
                PieceType.ROOK,
                PieceType.BISHOP,
                PieceType.KNIGHT
        ).map(promotion -> color == PieceColor.WHITE
                ? Arguments.of(color, "a7", "a8", promotion)
                : Arguments.of(color, "a2", "a1", promotion)));
    }

    @ParameterizedTest
    @MethodSource("provideInvalidPromotionScenarios")
    void shouldRejectInvalidPromotionChoices(
            PieceColor color, String from, String to,
            Optional<PieceType> promotion) {

        board.placePiece(new Pawn(color), Square.fromNotation(from));

        Move move = new Move(
                Square.fromNotation(from),
                Square.fromNotation(to),
                promotion);

        assertThrows(IllegalArgumentException.class, () ->
                moveValidator.validate(board, move, color));
    }

    static Stream<Arguments> provideInvalidPromotionScenarios() {
        return Stream.of(
                PieceColor.WHITE,
                PieceColor.BLACK
        ).flatMap(color -> Stream.of(
                Optional.empty(),
                Optional.of(PieceType.PAWN),
                Optional.of(PieceType.KING)
        ).map(promotion -> color == PieceColor.WHITE
                ? Arguments.of(color, "a7", "a8", promotion)
                : Arguments.of(color, "a2", "a1", promotion)));
    }

    @Test
    void shouldRejectPromotionBeforePawnReachesFinalRank() {
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("a2"));

        Move move = new Move(
                Square.fromNotation("a2"),
                Square.fromNotation("a3"),
                Optional.of(PieceType.QUEEN));

        assertThrows(IllegalArgumentException.class, () ->
                moveValidator.validate(board, move, PieceColor.WHITE));
    }

    @Test
    void shouldRejectPromotionForNonPawnPiece() {
        board.placePiece(new Rook(PieceColor.WHITE), Square.fromNotation("a1"));

        Move move = new Move(
                Square.fromNotation("a1"),
                Square.fromNotation("a2"),
                Optional.of(PieceType.QUEEN));

        assertThrows(IllegalArgumentException.class, () ->
                moveValidator.validate(board, move, PieceColor.WHITE));
    }
}