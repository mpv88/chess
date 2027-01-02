package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class EnPassantTest {

    private Game game;
    private Board board;

    @BeforeEach
    void setUp() {
        game = new Game();
        board = game.getBoard();
    }

    @Test
    void shouldAllowWhiteToCaptureEnPassant() {
        prepareWhiteEnPassant();

        assertDoesNotThrow(() -> move("e5", "d6"));
    }

    @Test
    void shouldMoveWhitePawnToEnPassantDestination() {
        prepareWhiteEnPassant();

        move("e5", "d6");

        assertEquals(
                PieceType.PAWN,
                board.getPieceAt(Square.fromNotation("d6")).getType());
    }

    @Test
    void shouldRemoveCapturedBlackPawnFromOriginalSquare() {
        prepareWhiteEnPassant();

        move("e5", "d6");

        assertNull(board.getPieceAt(Square.fromNotation("d5")));
    }

    @Test
    void shouldEmptyOriginalSquareOfWhitePawn() {
        prepareWhiteEnPassant();

        move("e5", "d6");

        assertNull(board.getPieceAt(Square.fromNotation("e5")));
    }

    @Test
    void shouldSwitchTurnAfterWhiteCapturesEnPassant() {
        prepareWhiteEnPassant();

        move("e5", "d6");

        assertEquals(PieceColor.BLACK, game.getCurrentTurn());
    }

    @Test
    void shouldAllowBlackToCaptureEnPassant() {
        prepareBlackEnPassant();

        assertDoesNotThrow(() -> move("e4", "d3"));
    }

    @Test
    void shouldMoveBlackPawnToEnPassantDestination() {
        prepareBlackEnPassant();

        move("e4", "d3");

        assertEquals(
                PieceType.PAWN,
                board.getPieceAt(Square.fromNotation("d3")).getType());
    }

    @Test
    void shouldRemoveCapturedWhitePawnFromOriginalSquare() {
        prepareBlackEnPassant();

        move("e4", "d3");

        assertNull(board.getPieceAt(Square.fromNotation("d4")));
    }

    @Test
    void shouldEmptyOriginalSquareOfBlackPawn() {
        prepareBlackEnPassant();

        move("e4", "d3");

        assertNull(board.getPieceAt(Square.fromNotation("e4")));
    }

    @Test
    void shouldSwitchTurnAfterBlackCapturesEnPassant() {
        prepareBlackEnPassant();

        move("e4", "d3");

        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
    }

    @Test
    void shouldRejectEnPassantWhenOpponentPawnAdvancedOnlyOneSquare() {
        move("e2", "e4");
        move("d7", "d6");
        move("e4", "e5");
        move("d6", "d5");

        assertThrows(
                IllegalArgumentException.class,
                () -> move("e5", "d6"));
    }

    @Test
    void shouldRejectEnPassantWhenCapturingPawnIsNotOnRequiredRank() {
        move("e2", "e4");
        move("a7", "a6");
        move("b2", "b3");
        move("d7", "d5");

        assertThrows(
                IllegalArgumentException.class,
                () -> move("e4", "d6"));
    }

    @Test
    void shouldRejectEnPassantWhenCapturingPawnIsNotAdjacent() {
        move("f2", "f4");
        move("a7", "a6");
        move("f4", "f5");
        move("d7", "d5");

        assertThrows(
                IllegalArgumentException.class,
                () -> move("f5", "d6"));
    }

    @Test
    void shouldRejectEnPassantWhenAnotherMoveHasIntervened() {
        move("e2", "e4");
        move("a7", "a6");
        move("e4", "e5");
        move("d7", "d5");
        move("g1", "f3");
        move("a6", "a5");

        assertThrows(
                IllegalArgumentException.class,
                () -> move("e5", "d6"));
    }

    @Test
    void shouldRejectEnPassantWhenDestinationIsOccupied() {
        prepareWhiteEnPassant();
        board.placePiece(
                new Knight(PieceColor.WHITE),
                Square.fromNotation("d6"));

        assertThrows(
                IllegalArgumentException.class,
                () -> move("e5", "d6"));
    }

    @Test
    void shouldRejectEnPassantWhenItLeavesWhiteKingInCheck() {
        prepareWhiteEnPassant();
        clearBoard();

        board.placePiece(new King(PieceColor.WHITE), Square.fromNotation("h5"));
        board.placePiece(new King(PieceColor.BLACK), Square.fromNotation("h8"));
        board.placePiece(new Rook(PieceColor.BLACK), Square.fromNotation("a5"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("e5"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("d5"));

        assertThrows(
                IllegalArgumentException.class,
                () -> move("e5", "d6"));
    }

    @Test
    void shouldAllowEnPassantToResolveExistingCheck() {
        prepareWhiteEnPassant();
        clearBoard();

        board.placePiece(new King(PieceColor.WHITE), Square.fromNotation("e4"));
        board.placePiece(new King(PieceColor.BLACK), Square.fromNotation("h8"));
        board.placePiece(new Pawn(PieceColor.WHITE), Square.fromNotation("e5"));
        board.placePiece(new Pawn(PieceColor.BLACK), Square.fromNotation("d5"));

        assertDoesNotThrow(() -> move("e5", "d6"));
    }

    @Test
    void shouldRejectEnPassantWithPromotionChoice() {
        prepareWhiteEnPassant();

        Move move = new Move(
                Square.fromNotation("e5"),
                Square.fromNotation("d6"),
                Optional.of(PieceType.QUEEN));

        assertThrows(
                IllegalArgumentException.class,
                () -> game.move(move));
    }

    private void prepareWhiteEnPassant() {
        move("e2", "e4");
        move("a7", "a6");
        move("e4", "e5");
        move("d7", "d5");
    }

    private void prepareBlackEnPassant() {
        move("a2", "a3");
        move("e7", "e5");
        move("a3", "a4");
        move("e5", "e4");
        move("d2", "d4");
    }

    private void clearBoard() {
        for (Square square : new ArrayList<>(board.getOccupiedSquares().keySet())) {
            board.removePiece(square);
        }
    }

    private void move(String from, String to) {
        game.move(new Move(
                Square.fromNotation(from),
                Square.fromNotation(to),
                Optional.empty()));
    }
}