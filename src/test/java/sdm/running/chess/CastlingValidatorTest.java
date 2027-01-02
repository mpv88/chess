package sdm.running.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;

class CastlingValidatorTest {

    private GameState gameState;
    private Board board;
    private CastlingValidator castlingValidator;
    private King whiteKing;

    @BeforeEach
    void setUp() {
        gameState = new GameState();
        board = gameState.getBoard();
        castlingValidator = new CastlingValidator(
                new KingSafetyValidator());

        clearBoard();

        whiteKing = new King(PieceColor.WHITE);

        board.placePiece(
                whiteKing,
                Square.fromNotation("e1"));

        board.placePiece(
                new King(PieceColor.BLACK),
                Square.fromNotation("e8"));

        board.placePiece(
                new Rook(PieceColor.WHITE),
                Square.fromNotation("h1"));
    }

    private void clearBoard() {
        for (Square square : board.getOccupiedSquares().keySet()) {
            board.removePiece(square);
        }
    }

    private Move kingsideCastlingMove() {
        return new Move(
                Square.fromNotation("e1"),
                Square.fromNotation("g1"),
                Optional.empty());
    }

    private void validateCastling() {
        castlingValidator.validate(
                gameState,
                kingsideCastlingMove(),
                whiteKing);
    }

    @Test
    void shouldRejectCastlingWhenOriginalRookSquareContainsAnotherPiece() {
        board.removePiece(Square.fromNotation("h1"));

        board.placePiece(
                new Bishop(PieceColor.WHITE),
                Square.fromNotation("h1"));

        assertThrows(
                IllegalArgumentException.class,
                this::validateCastling);
    }

    @Test
    void shouldRejectCastlingWhenOriginalRookSquareContainsOpponentRook() {
        board.removePiece(Square.fromNotation("h1"));

        board.placePiece(
                new Rook(PieceColor.BLACK),
                Square.fromNotation("h1"));

        assertThrows(
                IllegalArgumentException.class,
                this::validateCastling);
    }

    @Test
    void shouldRejectCastlingWhenOriginalRookWasCapturedAndReplaced() {
        board.removePiece(Square.fromNotation("h1"));

        board.placePiece(
                new Rook(PieceColor.WHITE),
                Square.fromNotation("h1"));

        gameState.recordMove(new Move(
                Square.fromNotation("h1"),
                Square.fromNotation("h8"),
                Optional.empty()));

        assertThrows(
                IllegalArgumentException.class,
                this::validateCastling);
    }

    @Test
    void shouldRejectCastlingWhenKingMovedAndReturnedToOriginalSquare() {
        gameState.recordMove(new Move(
                Square.fromNotation("e1"),
                Square.fromNotation("f1"),
                Optional.empty()));

        gameState.recordMove(new Move(
                Square.fromNotation("f1"),
                Square.fromNotation("e1"),
                Optional.empty()));

        assertThrows(
                IllegalArgumentException.class,
                this::validateCastling);
    }
}