package sdm.running.chess;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.function.Function;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PieceTest {

    private record PieceTestCase(
            Function<PieceColor, Piece> factory,
            PieceType expectedType,
            PieceColor color,
            String expectedSymbol) {
    }

    static Stream<PieceTestCase> providePieces() {
        return Stream.of(
                new PieceTestCase(Rook::new, PieceType.ROOK, PieceColor.WHITE, "R"),
                new PieceTestCase(Rook::new, PieceType.ROOK, PieceColor.BLACK, "r"),
                new PieceTestCase(Knight::new, PieceType.KNIGHT, PieceColor.WHITE, "N"),
                new PieceTestCase(Knight::new, PieceType.KNIGHT, PieceColor.BLACK, "n"),
                new PieceTestCase(Bishop::new, PieceType.BISHOP, PieceColor.WHITE, "B"),
                new PieceTestCase(Bishop::new, PieceType.BISHOP, PieceColor.BLACK, "b"),
                new PieceTestCase(Queen::new, PieceType.QUEEN, PieceColor.WHITE, "Q"),
                new PieceTestCase(Queen::new, PieceType.QUEEN, PieceColor.BLACK, "q"),
                new PieceTestCase(King::new, PieceType.KING, PieceColor.WHITE, "K"),
                new PieceTestCase(King::new, PieceType.KING, PieceColor.BLACK, "k"),
                new PieceTestCase(Pawn::new, PieceType.PAWN, PieceColor.WHITE, "P"),
                new PieceTestCase(Pawn::new, PieceType.PAWN, PieceColor.BLACK, "p")
        );
    }

    @ParameterizedTest
    @MethodSource("providePieces")
    void shouldCreatePieceWithCorrectType(PieceTestCase testCase) {
        Piece piece = testCase.factory().apply(testCase.color());

        assertEquals(testCase.expectedType(), piece.getType());
    }

    @ParameterizedTest
    @MethodSource("providePieces")
    void shouldCreatePieceWithCorrectColor(PieceTestCase testCase) {
        Piece piece = testCase.factory().apply(testCase.color());

        assertEquals(testCase.color(), piece.getColor());
    }

    @ParameterizedTest
    @MethodSource("providePieces")
    void shouldCreatePieceWithCorrectSymbol(PieceTestCase testCase) {
        Piece piece = testCase.factory().apply(testCase.color());

        assertEquals(testCase.expectedSymbol(), piece.getSymbol());
    }

    static Stream<Function<PieceColor, Piece>> providePieceFactories() {
        return Stream.of(
                Rook::new,
                Knight::new,
                Bishop::new,
                Queen::new,
                King::new,
                Pawn::new
        );
    }

    @ParameterizedTest
    @MethodSource("providePieceFactories")
    void shouldRejectNullPieceColor(Function<PieceColor, Piece> factory) {
        assertThrows(IllegalArgumentException.class, () -> factory.apply(null));
    }
}