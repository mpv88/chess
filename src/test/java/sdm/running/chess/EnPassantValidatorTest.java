package sdm.running.chess;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;

class EnPassantValidatorTest {

    @Test
    void shouldRejectEnPassantWhenOpposingPawnDidNotStartOnInitialRank() {
        GameState gameState = new GameState();
        Board board = gameState.getBoard();

        board.placePiece(
                new Pawn(PieceColor.WHITE),
                Square.fromNotation("e5"));

        board.placePiece(
                new Pawn(PieceColor.BLACK),
                Square.fromNotation("d5"));

        gameState.recordMove(new Move(
                Square.fromNotation("d6"),
                Square.fromNotation("d5"),
                Optional.empty()));

        EnPassantValidator validator = new EnPassantValidator();

        Move enPassantMove = new Move(
                Square.fromNotation("e5"),
                Square.fromNotation("d6"),
                Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> validator.validate(gameState, enPassantMove));
    }
}