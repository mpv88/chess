package sdm.running.chess;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.function.Function;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class PieceTest {

    static Stream<org.junit.jupiter.params.provider.Arguments> providePieces() {
        return Stream.of(
                arguments((Function<PieceColor, Piece>) Rook::new, PieceType.ROOK, PieceColor.WHITE, "R"),
                arguments((Function<PieceColor, Piece>) Rook::new, PieceType.ROOK, PieceColor.BLACK, "r"),
                arguments((Function<PieceColor, Piece>) Knight::new, PieceType.KNIGHT, PieceColor.WHITE, "N"),
                arguments((Function<PieceColor, Piece>) Knight::new, PieceType.KNIGHT, PieceColor.BLACK, "n"),
                arguments((Function<PieceColor, Piece>) Bishop::new, PieceType.BISHOP, PieceColor.WHITE, "B"),
                arguments((Function<PieceColor, Piece>) Bishop::new, PieceType.BISHOP, PieceColor.BLACK, "b"),
                arguments((Function<PieceColor, Piece>) Queen::new, PieceType.QUEEN, PieceColor.WHITE, "Q"),
                arguments((Function<PieceColor, Piece>) Queen::new, PieceType.QUEEN, PieceColor.BLACK, "q"),
                arguments((Function<PieceColor, Piece>) King::new, PieceType.KING, PieceColor.WHITE, "K"),
                arguments((Function<PieceColor, Piece>) King::new, PieceType.KING, PieceColor.BLACK, "k"),
                arguments((Function<PieceColor, Piece>) Pawn::new, PieceType.PAWN, PieceColor.WHITE, "P"),
                arguments((Function<PieceColor, Piece>) Pawn::new, PieceType.PAWN, PieceColor.BLACK, "p")
        );
    }

    @ParameterizedTest
    @MethodSource("providePieces")
    void shouldCreatePieceWithCorrectTypeColorAndSymbol(
            Function<PieceColor, Piece> factory,
            PieceType expectedType,
            PieceColor color,
            String expectedSymbol) {

        Piece piece = factory.apply(color);

        assertEquals(expectedType, piece.getType());
        assertEquals(color, piece.getColor());
        assertEquals(expectedSymbol, piece.getSymbol());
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