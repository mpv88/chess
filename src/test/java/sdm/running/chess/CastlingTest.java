package sdm.running.chess;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CastlingTest {

    private record CastlingScenario(
            PieceColor color,
            String kingFrom,
            String kingTo,
            String rookFrom,
            String rookTo,
            List<String> squaresBetween) {

        Move castlingMove() {
            return createMove(kingFrom, kingTo);
        }

        boolean kingSide() {
            return kingTo.charAt(0) == 'g';
        }

        String transitSquare() {
            String file = kingSide() ? "f" : "d";
            return file + kingFrom.substring(1);
        }
    }

    private static Stream<Arguments> provideCastlingScenarios() {
        return Stream.of(
                Arguments.of(new CastlingScenario(
                        PieceColor.WHITE,
                        "e1", "g1",
                        "h1", "f1",
                        List.of("f1", "g1"))),

                Arguments.of(new CastlingScenario(
                        PieceColor.WHITE,
                        "e1", "c1",
                        "a1", "d1",
                        List.of("b1", "c1", "d1"))),

                Arguments.of(new CastlingScenario(
                        PieceColor.BLACK,
                        "e8", "g8",
                        "h8", "f8",
                        List.of("f8", "g8"))),

                Arguments.of(new CastlingScenario(
                        PieceColor.BLACK,
                        "e8", "c8",
                        "a8", "d8",
                        List.of("b8", "c8", "d8")))
        );
    }

    private static Stream<Arguments> provideOccupiedPathScenarios() {
        return provideCastlingScenarios().flatMap(arguments -> {
            CastlingScenario scenario =
                    (CastlingScenario) arguments.get()[0];

            return scenario.squaresBetween().stream()
                    .map(square -> Arguments.of(scenario, square));
        });
    }

    private static Stream<Arguments> provideTransitAttackScenarios() {
        return provideCastlingScenarios().map(arguments -> {
            CastlingScenario scenario =
                    (CastlingScenario) arguments.get()[0];

            String transitFile = scenario.kingSide() ? "f" : "d";

            String attackingSquare = scenario.color() == PieceColor.WHITE
                    ? transitFile + "4"
                    : transitFile + "5";

            String blockingPawn = scenario.color() == PieceColor.WHITE
                    ? transitFile + "2"
                    : transitFile + "7";

            return Arguments.of(
                    scenario,
                    attackingSquare,
                    blockingPawn);
        });
    }

    private static Stream<Arguments> provideDestinationAttackScenarios() {
        return provideCastlingScenarios().map(arguments -> {
            CastlingScenario scenario =
                    (CastlingScenario) arguments.get()[0];

            String destinationFile =
                    scenario.kingTo().substring(0, 1);

            String attackingSquare = scenario.color() == PieceColor.WHITE
                    ? destinationFile + "4"
                    : destinationFile + "5";

            String blockingPawn = scenario.color() == PieceColor.WHITE
                    ? destinationFile + "2"
                    : destinationFile + "7";

            return Arguments.of(
                    scenario,
                    attackingSquare,
                    blockingPawn);
        });
    }

    private Game prepareGame(CastlingScenario scenario) {
        return prepareGame(scenario, null);
    }

    private Game prepareGame(
            CastlingScenario scenario,
            String squareToKeepOccupied) {

        Game game = new Game();
        Board board = game.getBoard();

        for (String notation : scenario.squaresBetween()) {
            if (!notation.equals(squareToKeepOccupied)) {
                board.removePiece(Square.fromNotation(notation));
            }
        }

        if (scenario.color() == PieceColor.BLACK) {
            play(game, "a2", "a3");
        }

        return game;
    }

    private void prepareKingMovementHistory(
            Game game,
            CastlingScenario scenario) {

        String transitSquare = scenario.transitSquare();

        if (scenario.color() == PieceColor.WHITE) {
            play(game, scenario.kingFrom(), transitSquare);
            play(game, "a7", "a6");
            play(game, transitSquare, scenario.kingFrom());
            play(game, "a6", "a5");
            return;
        }

        play(game, scenario.kingFrom(), transitSquare);
        play(game, "a3", "a4");
        play(game, transitSquare, scenario.kingFrom());
        play(game, "a4", "a5");
    }

    private void prepareRookMovementHistory(
            Game game,
            CastlingScenario scenario) {

        int transitColumn = scenario.kingSide() ? 6 : 1;

        String transitSquare = new Square(
                Square.fromNotation(scenario.rookFrom()).row(),
                transitColumn).toNotation();

        if (scenario.color() == PieceColor.WHITE) {
            play(game, scenario.rookFrom(), transitSquare);
            play(game, "a7", "a6");
            play(game, transitSquare, scenario.rookFrom());
            play(game, "a6", "a5");
            return;
        }

        play(game, scenario.rookFrom(), transitSquare);
        play(game, "a3", "a4");
        play(game, transitSquare, scenario.rookFrom());
        play(game, "a4", "a5");
    }

    private void prepareKingInCheck(
            Game game,
            CastlingScenario scenario) {

        String attackingSquare = scenario.color() == PieceColor.WHITE
                ? "e4"
                : "e5";

        String blockingPawn = scenario.color() == PieceColor.WHITE
                ? "e2"
                : "e7";

        game.getBoard().removePiece(Square.fromNotation(blockingPawn));

        game.getBoard().placePiece(
                new Rook(oppositeColor(scenario.color())),
                Square.fromNotation(attackingSquare));
    }

    private void prepareAttackedSquare(
            Game game,
            CastlingScenario scenario,
            String attackingSquare,
            String blockingPawn) {

        game.getBoard().removePiece(Square.fromNotation(blockingPawn));

        game.getBoard().placePiece(
                new Rook(oppositeColor(scenario.color())),
                Square.fromNotation(attackingSquare));
    }

    private void play(Game game, String from, String to) {
        game.move(createMove(from, to));
    }

    private static Move createMove(String from, String to) {
        return new Move(
                Square.fromNotation(from),
                Square.fromNotation(to),
                Optional.empty());
    }

    private PieceColor oppositeColor(PieceColor color) {
        return color == PieceColor.WHITE
                ? PieceColor.BLACK
                : PieceColor.WHITE;
    }

    @ParameterizedTest
    @MethodSource("provideCastlingScenarios")
    void shouldMoveKingToCastlingDestination(CastlingScenario scenario) {
        Game game = prepareGame(scenario);

        game.move(scenario.castlingMove());

        Piece king = game.getBoard().getPieceAt(
                Square.fromNotation(scenario.kingTo()));

        assertEquals(PieceType.KING, king.getType());
    }

    @ParameterizedTest
    @MethodSource("provideCastlingScenarios")
    void shouldMoveRookToCastlingDestination(CastlingScenario scenario) {
        Game game = prepareGame(scenario);

        game.move(scenario.castlingMove());

        Piece rook = game.getBoard().getPieceAt(
                Square.fromNotation(scenario.rookTo()));

        assertEquals(PieceType.ROOK, rook.getType());
    }

    @ParameterizedTest
    @MethodSource("provideCastlingScenarios")
    void shouldLeaveOriginalKingSquareEmpty(CastlingScenario scenario) {
        Game game = prepareGame(scenario);

        game.move(scenario.castlingMove());

        assertNull(game.getBoard().getPieceAt(
                Square.fromNotation(scenario.kingFrom())));
    }

    @ParameterizedTest
    @MethodSource("provideCastlingScenarios")
    void shouldLeaveOriginalRookSquareEmpty(CastlingScenario scenario) {
        Game game = prepareGame(scenario);

        game.move(scenario.castlingMove());

        assertNull(game.getBoard().getPieceAt(
                Square.fromNotation(scenario.rookFrom())));
    }

    @ParameterizedTest
    @MethodSource("provideCastlingScenarios")
    void shouldSwitchTurnAfterCastling(CastlingScenario scenario) {
        Game game = prepareGame(scenario);

        game.move(scenario.castlingMove());

        assertEquals(
                oppositeColor(scenario.color()),
                game.getCurrentTurn());
    }

    @ParameterizedTest
    @MethodSource("provideCastlingScenarios")
    void shouldRejectCastlingWhenRookIsMissing(CastlingScenario scenario) {
        Game game = prepareGame(scenario);

        game.getBoard().removePiece(
                Square.fromNotation(scenario.rookFrom()));

        assertThrows(
                IllegalArgumentException.class,
                () -> game.move(scenario.castlingMove()));
    }

    @ParameterizedTest
    @MethodSource("provideOccupiedPathScenarios")
    void shouldRejectCastlingWhenAnInterveningSquareIsOccupied(
            CastlingScenario scenario,
            String occupiedSquare) {

        Game game = prepareGame(scenario, occupiedSquare);

        assertThrows(
                IllegalArgumentException.class,
                () -> game.move(scenario.castlingMove()));
    }

    @ParameterizedTest
    @MethodSource("provideCastlingScenarios")
    void shouldRejectCastlingWhenKingHasMovedAndReturned(
            CastlingScenario scenario) {

        Game game = prepareGame(scenario);
        prepareKingMovementHistory(game, scenario);

        assertThrows(
                IllegalArgumentException.class,
                () -> game.move(scenario.castlingMove()));
    }

    @ParameterizedTest
    @MethodSource("provideCastlingScenarios")
    void shouldRejectCastlingWhenRookHasMovedAndReturned(
            CastlingScenario scenario) {

        Game game = prepareGame(scenario);
        prepareRookMovementHistory(game, scenario);

        assertThrows(
                IllegalArgumentException.class,
                () -> game.move(scenario.castlingMove()));
    }

    @ParameterizedTest
    @MethodSource("provideCastlingScenarios")
    void shouldRejectCastlingWhenKingIsInCheck(
            CastlingScenario scenario) {

        Game game = prepareGame(scenario);
        prepareKingInCheck(game, scenario);

        assertThrows(
                IllegalArgumentException.class,
                () -> game.move(scenario.castlingMove()));
    }

    @ParameterizedTest
    @MethodSource("provideTransitAttackScenarios")
    void shouldRejectCastlingWhenKingCrossesAttackedSquare(
            CastlingScenario scenario,
            String attackingSquare,
            String blockingPawn) {

        Game game = prepareGame(scenario);

        prepareAttackedSquare(
                game, scenario, attackingSquare, blockingPawn);

        assertThrows(
                IllegalArgumentException.class,
                () -> game.move(scenario.castlingMove()));
    }

    @ParameterizedTest
    @MethodSource("provideDestinationAttackScenarios")
    void shouldRejectCastlingWhenKingLandsOnAttackedSquare(
            CastlingScenario scenario,
            String attackingSquare,
            String blockingPawn) {

        Game game = prepareGame(scenario);

        prepareAttackedSquare(
                game, scenario, attackingSquare, blockingPawn);

        assertThrows(
                IllegalArgumentException.class,
                () -> game.move(scenario.castlingMove()));
    }

    @ParameterizedTest
    @MethodSource("provideCastlingScenarios")
    void shouldRejectCastlingWithPromotionChoice(CastlingScenario scenario) {
        Game game = prepareGame(scenario);

        Move castlingMove = new Move(
                Square.fromNotation(scenario.kingFrom()),
                Square.fromNotation(scenario.kingTo()),
                Optional.of(PieceType.QUEEN));

        assertThrows(
                IllegalArgumentException.class,
                () -> game.move(castlingMove));
    }

    @Test
    void shouldAllowNormalKingMoveFromTransitSquare() {
        Game game = new Game();

        game.getBoard().removePiece(Square.fromNotation("f1"));
        game.getBoard().removePiece(Square.fromNotation("g1"));

        play(game, "e1", "f1");
        play(game, "a7", "a6");

        game.move(createMove("f1", "g1"));

        Piece king = game.getBoard().getPieceAt(
                Square.fromNotation("g1"));

        assertEquals(PieceType.KING, king.getType());
    }
}