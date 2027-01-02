package sdm.running.chess;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class PieceFactoryTest {

    private final PieceFactory pieceFactory = new PieceFactory();

    private record PieceFactoryTestCase(
            PieceType type,
            PieceColor color,
            Class<? extends Piece> expectedClass) {
    }

    static Stream<PieceFactoryTestCase> providePieceTypesAndColors() {
        return Stream.of(
                new PieceFactoryTestCase(PieceType.ROOK, PieceColor.WHITE, Rook.class),
                new PieceFactoryTestCase(PieceType.ROOK, PieceColor.BLACK, Rook.class),
                new PieceFactoryTestCase(PieceType.KNIGHT, PieceColor.WHITE, Knight.class),
                new PieceFactoryTestCase(PieceType.KNIGHT, PieceColor.BLACK, Knight.class),
                new PieceFactoryTestCase(PieceType.BISHOP, PieceColor.WHITE, Bishop.class),
                new PieceFactoryTestCase(PieceType.BISHOP, PieceColor.BLACK, Bishop.class),
                new PieceFactoryTestCase(PieceType.QUEEN, PieceColor.WHITE, Queen.class),
                new PieceFactoryTestCase(PieceType.QUEEN, PieceColor.BLACK, Queen.class),
                new PieceFactoryTestCase(PieceType.KING, PieceColor.WHITE, King.class),
                new PieceFactoryTestCase(PieceType.KING, PieceColor.BLACK, King.class),
                new PieceFactoryTestCase(PieceType.PAWN, PieceColor.WHITE, Pawn.class),
                new PieceFactoryTestCase(PieceType.PAWN, PieceColor.BLACK, Pawn.class)
        );
    }

    @ParameterizedTest
    @MethodSource("providePieceTypesAndColors")
    void shouldCreateCorrectPieceType(PieceFactoryTestCase testCase) {
        Piece piece = pieceFactory.createPiece(testCase.type(), testCase.color());

        assertInstanceOf(testCase.expectedClass(), piece);
    }

    @ParameterizedTest
    @MethodSource("providePieceTypesAndColors")
    void shouldCreatePieceWithRequestedColor(PieceFactoryTestCase testCase) {
        Piece piece = pieceFactory.createPiece(testCase.type(), testCase.color());

        assertEquals(testCase.color(), piece.getColor());
    }
}