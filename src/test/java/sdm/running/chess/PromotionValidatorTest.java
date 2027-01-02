package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PromotionValidatorTest {

    private PromotionValidator promotionValidator;

    @BeforeEach
    void setUp() {
        promotionValidator = new PromotionValidator();
    }

    @ParameterizedTest
    @MethodSource("provideValidPromotionScenarios")
    void shouldAcceptValidPromotionChoices(
            PieceColor color,
            String from,
            String to,
            PieceType promotion) {

        Piece pawn = new Pawn(color);
        Move move = createMove(from, to, Optional.of(promotion));

        assertDoesNotThrow(
                () -> promotionValidator.validate(pawn, move));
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
            PieceColor color,
            String from,
            String to,
            Optional<PieceType> promotion) {

        Piece pawn = new Pawn(color);
        Move move = createMove(from, to, promotion);

        assertThrows(IllegalArgumentException.class,
                () -> promotionValidator.validate(pawn, move));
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
        Piece pawn = new Pawn(PieceColor.WHITE);
        Move move = createMove("a2", "a3", Optional.of(PieceType.QUEEN));

        assertThrows(IllegalArgumentException.class,
                () -> promotionValidator.validate(pawn, move));
    }

    @Test
    void shouldRejectPromotionForNonPawnPiece() {
        Piece rook = new Rook(PieceColor.WHITE);
        Move move = createMove("a1", "a2", Optional.of(PieceType.QUEEN));

        assertThrows(IllegalArgumentException.class,
                () -> promotionValidator.validate(rook, move));
    }

    private Move createMove(
            String from,
            String to,
            Optional<PieceType> promotion) {

        return new Move(
                Square.fromNotation(from),
                Square.fromNotation(to),
                promotion);
    }
}