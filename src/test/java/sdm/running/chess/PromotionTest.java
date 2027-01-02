package sdm.running.chess;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PromotionTest {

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
    void shouldPromotePawnToSelectedPiece(PromotionScenario scenario) {
        Game game = preparePromotionGame(scenario.color());

        promote(game, scenario);

        assertInstanceOf(
                scenario.expectedClass(),
                game.getBoard().getPieceAt(Square.fromNotation(scenario.to()))
        );
    }

    @ParameterizedTest
    @MethodSource("providePromotionScenarios")
    void shouldPreservePawnColorAfterPromotion(PromotionScenario scenario) {
        Game game = preparePromotionGame(scenario.color());

        promote(game, scenario);

        assertEquals(
                scenario.color(),
                game.getBoard().getPieceAt(
                        Square.fromNotation(scenario.to())).getColor()
        );
    }

    @ParameterizedTest
    @MethodSource("providePromotionScenarios")
    void shouldRemovePawnFromSourceSquareAfterPromotion(
            PromotionScenario scenario) {

        Game game = preparePromotionGame(scenario.color());

        promote(game, scenario);

        assertNull(
                game.getBoard().getPieceAt(Square.fromNotation(scenario.from()))
        );
    }

    @ParameterizedTest
    @MethodSource("providePromotionScenarios")
    void shouldSwitchTurnAfterPromotion(PromotionScenario scenario) {
        Game game = preparePromotionGame(scenario.color());

        promote(game, scenario);

        PieceColor expectedTurn = scenario.color() == PieceColor.WHITE
                ? PieceColor.BLACK
                : PieceColor.WHITE;

        assertEquals(expectedTurn, game.getCurrentTurn());
    }

    private void promote(Game game, PromotionScenario scenario) {
        game.move(new Move(
                Square.fromNotation(scenario.from()),
                Square.fromNotation(scenario.to()),
                Optional.of(scenario.promotion())
        ));
    }

    private Game preparePromotionGame(PieceColor color) {
        Game game = new Game();
        Board board = game.getBoard();

        clearBoardExceptKings(board);

        if (color == PieceColor.WHITE) {
            board.placePiece(
                    new Pawn(PieceColor.WHITE),
                    Square.fromNotation("a7")
            );
        } else {
            board.placePiece(
                    new Pawn(PieceColor.BLACK),
                    Square.fromNotation("a2")
            );

            // White must make a move before Black can promote.
            game.move(new Move(
                    Square.fromNotation("e1"),
                    Square.fromNotation("e2"),
                    Optional.empty()
            ));
        }

        return game;
    }

    private void clearBoardExceptKings(Board board) {
        for (Map.Entry<Square, Piece> entry
                : board.getOccupiedSquares().entrySet()) {
            if (entry.getValue().getType() != PieceType.KING) {
                board.removePiece(entry.getKey());
            }
        }
    }

    @Test
    void shouldRejectPromotionWithoutAChoice() {
        Game game = preparePromotionGame(PieceColor.WHITE);
        String originalBoard = game.getBoard().toString();
        PieceColor originalTurn = game.getCurrentTurn();

        assertThrows(
                IllegalArgumentException.class,
                () -> game.move(new Move(
                        Square.fromNotation("a7"),
                        Square.fromNotation("a8"),
                        Optional.empty()
                ))
        );

        assertEquals(originalBoard, game.getBoard().toString());
        assertEquals(originalTurn, game.getCurrentTurn());
    }

    @ParameterizedTest
    @MethodSource("provideInvalidPromotionChoices")
    void shouldRejectInvalidPromotionChoices(PieceType promotion) {
        Game game = preparePromotionGame(PieceColor.WHITE);

        assertThrows(
                IllegalArgumentException.class,
                () -> game.move(new Move(
                        Square.fromNotation("a7"),
                        Square.fromNotation("a8"),
                        Optional.of(promotion)
                ))
        );
    }

    static Stream<PieceType> provideInvalidPromotionChoices() {
        return Stream.of(PieceType.PAWN, PieceType.KING);
    }

    @Test
    void shouldRejectPromotionBeforeReachingFinalRank() {
        Game game = preparePromotionGame(PieceColor.WHITE);

        game.getBoard().placePiece(
                new Pawn(PieceColor.WHITE),
                Square.fromNotation("a6")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> game.move(new Move(
                        Square.fromNotation("a6"),
                        Square.fromNotation("a7"),
                        Optional.of(PieceType.QUEEN)
                ))
        );
    }

    @Test
    void shouldRejectPromotionForNonPawnMove() {
        Game game = preparePromotionGame(PieceColor.WHITE);

        game.getBoard().placePiece(
                new Rook(PieceColor.WHITE),
                Square.fromNotation("a1")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> game.move(new Move(
                        Square.fromNotation("a1"),
                        Square.fromNotation("a2"),
                        Optional.of(PieceType.QUEEN)
                ))
        );
    }
}