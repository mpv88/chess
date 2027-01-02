package sdm.running.chess;

import java.util.List;

public class EnPassantValidator {

    public boolean isEnPassantMove(GameState gameState, Move move) {
        Board board = gameState.getBoard();
        Piece piece = board.getPieceAt(move.from());

        if (!(piece instanceof Pawn)) {
            return false;
        }

        if (board.isOccupied(move.to())) {
            return false;
        }

        int direction = getDirection(piece.getColor());

        boolean movesOneSquareForward =
                move.to().row() == move.from().row() + direction;

        boolean movesOneSquareDiagonally =
                Math.abs(move.to().column() - move.from().column()) == 1;

        return movesOneSquareForward && movesOneSquareDiagonally;
    }

    public void validate(GameState gameState, Move move) {
        if (!isEnPassantMove(gameState, move)) {
            throw new IllegalArgumentException("Invalid en passant move");
        }

        Piece capturingPawn = gameState.getBoard().getPieceAt(move.from());

        validatePreviousMove(gameState, move, capturingPawn.getColor());
    }

    private void validatePreviousMove(
            GameState gameState,
            Move move,
            PieceColor capturingColor) {

        List<Move> history = gameState.getMoveHistory();

        if (history.isEmpty()) {
            throw new IllegalArgumentException(
                    "En passant requires a preceding Pawn move");
        }

        Move previousMove = history.getLast();

        Square capturedPawnSquare = new Square(
                move.from().row(),
                move.to().column());

        Piece capturedPawn = gameState.getBoard()
                .getPieceAt(capturedPawnSquare);

        if (!(capturedPawn instanceof Pawn)
                || capturedPawn.getColor() == capturingColor) {

            throw new IllegalArgumentException(
                    "En passant requires an adjacent opposing Pawn");
        }

        if (!previousMove.to().equals(capturedPawnSquare)
                || !isTwoSquarePawnAdvance(
                previousMove, capturedPawn.getColor())) {

            throw new IllegalArgumentException(
                    "The opposing Pawn must have just advanced two squares");
        }
    }

    private boolean isTwoSquarePawnAdvance(
            Move move,
            PieceColor pawnColor) {

        int startingRow = pawnColor == PieceColor.WHITE ? 6 : 1;
        int direction = getDirection(pawnColor);

        boolean startsOnInitialRank =
                move.from().row() == startingRow;

        boolean advancesTwoSquares =
                move.to().row() == startingRow + 2 * direction;

        boolean staysOnSameFile =
                move.from().column() == move.to().column();

        return startsOnInitialRank
                && advancesTwoSquares
                && staysOnSameFile;
    }

    private int getDirection(PieceColor color) {
        return color == PieceColor.WHITE ? -1 : 1;
    }
}