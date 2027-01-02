package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;

class MoveExecutorTest {

    private GameState gameState;
    private Board board;
    private MoveExecutor moveExecutor;

    @BeforeEach
    void setUp() {
        gameState = new GameState();
        board = gameState.getBoard();
        moveExecutor = new MoveExecutor();
    }

    @Test
    void shouldMovePieceToDestinationSquare() {
        Piece rook = new Rook(PieceColor.WHITE);
        board.placePiece(rook, Square.fromNotation("a1"));

        moveExecutor.execute(
                gameState,
                new Move(
                        Square.fromNotation("a1"),
                        Square.fromNotation("a4"),
                        Optional.empty()
                ));

        assertEquals(rook, board.getPieceAt(Square.fromNotation("a4")));
    }

    @Test
    void shouldLeaveSourceSquareEmptyAfterMovingPiece() {
        Piece rook = new Rook(PieceColor.WHITE);
        board.placePiece(rook, Square.fromNotation("a1"));

        moveExecutor.execute(
                gameState,
                new Move(
                        Square.fromNotation("a1"),
                        Square.fromNotation("a4"),
                        Optional.empty()
                ));

        assertNull(board.getPieceAt(Square.fromNotation("a1")));
    }

    @Test
    void shouldCaptureOpponentPieceAtDestinationSquare() {
        Piece rook = new Rook(PieceColor.WHITE);
        Piece opponent = new Knight(PieceColor.BLACK);
        board.placePiece(rook, Square.fromNotation("a1"));
        board.placePiece(opponent, Square.fromNotation("a4"));

        moveExecutor.execute(
                gameState,
                new Move(
                        Square.fromNotation("a1"),
                        Square.fromNotation("a4"),
                        Optional.empty()
                ));

        assertEquals(rook, board.getPieceAt(Square.fromNotation("a4")));
    }

    @Test
    void shouldNotModifyUnrelatedPieces() {
        Piece rook = new Rook(PieceColor.WHITE);
        Piece bishop = new Bishop(PieceColor.BLACK);
        board.placePiece(rook, Square.fromNotation("a1"));
        board.placePiece(bishop, Square.fromNotation("h8"));

        moveExecutor.execute(
                gameState,
                new Move(
                        Square.fromNotation("a1"),
                        Square.fromNotation("a4"),
                        Optional.empty()
                ));

        assertEquals(bishop, board.getPieceAt(Square.fromNotation("h8")));
    }

    @Test
    void shouldNotMoveRookWhenKingMakesNormalMoveToCastlingDestination() {
        Piece king = new King(PieceColor.WHITE);
        Piece rook = new Rook(PieceColor.WHITE);

        board.placePiece(king, Square.fromNotation("f1"));
        board.placePiece(rook, Square.fromNotation("h1"));

        moveExecutor.execute(
                gameState,
                new Move(
                        Square.fromNotation("f1"),
                        Square.fromNotation("g1"),
                        Optional.empty()
                ));

        assertEquals(
                rook,
                board.getPieceAt(Square.fromNotation("h1")));
    }

    private record PromotionScenario(
            PieceColor color,
            String from,
            String to,
            PieceType promotion,
            Class<? extends Piece> expectedClass) {
    }

    static Stream<PromotionScenario> providePromotionScenarios() {
        return Stream.of(
                PieceColor.WHITE,
                PieceColor.BLACK
        ).flatMap(color -> Stream.of(
                new PromotionScenario(
                        color, "a7", "a8",
                        PieceType.QUEEN, Queen.class),
                new PromotionScenario(
                        color, "a7", "a8",
                        PieceType.ROOK, Rook.class),
                new PromotionScenario(
                        color, "a7", "a8",
                        PieceType.BISHOP, Bishop.class),
                new PromotionScenario(
                        color, "a7", "a8",
                        PieceType.KNIGHT, Knight.class)
        ).map(scenario -> color == PieceColor.WHITE
                ? scenario
                : new PromotionScenario(
                color, "a2", "a1",
                scenario.promotion(), scenario.expectedClass())));
    }

    @ParameterizedTest
    @MethodSource("providePromotionScenarios")
    void shouldCreateSelectedPromotionPiece(PromotionScenario scenario) {
        executePromotion(scenario);

        assertInstanceOf(
                scenario.expectedClass(),
                board.getPieceAt(Square.fromNotation(scenario.to())));
    }

    @ParameterizedTest
    @MethodSource("providePromotionScenarios")
    void shouldPreservePawnColorAfterPromotion(PromotionScenario scenario) {
        executePromotion(scenario);

        assertEquals(
                scenario.color(),
                board.getPieceAt(Square.fromNotation(scenario.to())).getColor());
    }

    @ParameterizedTest
    @MethodSource("providePromotionScenarios")
    void shouldRemovePawnFromSourceSquareAfterPromotion(PromotionScenario scenario) {
        executePromotion(scenario);

        assertNull(board.getPieceAt(Square.fromNotation(scenario.from())));
    }

    private void executePromotion(PromotionScenario scenario) {
        board.placePiece(
                new Pawn(scenario.color()),
                Square.fromNotation(scenario.from()));

        moveExecutor.execute(
                gameState,
                new Move(
                        Square.fromNotation(scenario.from()),
                        Square.fromNotation(scenario.to()),
                        Optional.of(scenario.promotion())
                ));
    }
}