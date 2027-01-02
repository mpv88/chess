package sdm.running.chess;

import java.util.List;

public class MoveValidator {

    private final AttackDetector attackDetector = new AttackDetector();
    private final MoveExecutor moveExecutor = new MoveExecutor();

    public void validate(GameState gameState, Move move) {
        Board board = gameState.getBoard();
        PieceColor currentTurn = gameState.getCurrentTurn();

        Piece piece = board.getPieceAt(move.from());

        if (piece == null) {
            throw new IllegalArgumentException("No piece at " + move.from());
        }

        if (piece.getColor() != currentTurn) {
            throw new IllegalArgumentException("It is " + currentTurn + "'s turn");
        }

        if (isCastlingMove(piece, move)) {
            rejectPromotionIfSpecified(move);
            validateCastling(gameState, move, piece);
            return;
        }

        if (!piece.getPossibleMoves(board, move.from()).contains(move.to())) {
            throw new IllegalArgumentException(
                    "Illegal move from " + move.from() + " to " + move.to());
        }

        validatePromotion(piece, move);

        GameState hypotheticalState = gameState.copy();
        moveExecutor.execute(hypotheticalState, move);

        if (attackDetector.isKingInCheck(
                hypotheticalState.getBoard(),
                currentTurn)) {

            throw new IllegalArgumentException(
                    "Move from " + move.from() + " to " + move.to()
                            + " leaves the king in check");
        }
    }

    private boolean isCastlingMove(Piece piece, Move move) {
        return piece instanceof King
                && isKingOnStartingSquare(piece, move.from())
                && isCastlingDestination(piece, move.to());
    }

    private boolean isKingOnStartingSquare(Piece piece, Square square) {
        return square.row() == getStartingRow(piece.getColor())
                && square.column() == 4;
    }

    private boolean isCastlingDestination(Piece piece, Square square) {
        return square.row() == getStartingRow(piece.getColor())
                && (isKingSideDestination(square)
                || isQueenSideDestination(square));
    }

    private boolean isKingSideDestination(Square square) {
        return square.column() == 6;
    }

    private boolean isQueenSideDestination(Square square) {
        return square.column() == 2;
    }

    private int getStartingRow(PieceColor color) {
        return color == PieceColor.WHITE ? 7 : 0;
    }

    private void validateCastling(
            GameState gameState,
            Move move,
            Piece king) {

        Board board = gameState.getBoard();

        boolean kingSide = isKingSideDestination(move.to());

        Square rookFrom = new Square(
                move.from().row(),
                kingSide ? 7 : 0);

        Piece rook = board.getPieceAt(rookFrom);

        if (rook == null
                || rook.getType() != PieceType.ROOK
                || rook.getColor() != king.getColor()) {

            throw new IllegalArgumentException(
                    "Castling requires the original Rook");
        }

        validateCastlingHistory(gameState, move.from(), rookFrom);

        List<Square> squaresBetween = kingSide
                ? List.of(
                new Square(move.from().row(), 5),
                new Square(move.from().row(), 6))
                : List.of(
                new Square(move.from().row(), 1),
                new Square(move.from().row(), 2),
                new Square(move.from().row(), 3));

        for (Square square : squaresBetween) {
            if (board.isOccupied(square)) {
                throw new IllegalArgumentException(
                        "Castling path is blocked at " + square);
            }
        }

        PieceColor opponentColor = oppositeColor(king.getColor());

        if (attackDetector.isSquareAttacked(
                board, move.from(), opponentColor)) {

            throw new IllegalArgumentException(
                    "Cannot castle while the King is in check");
        }

        validateKingTransit(board, move, opponentColor);

        GameState hypotheticalState = gameState.copy();
        moveExecutor.execute(hypotheticalState, move);

        if (attackDetector.isKingInCheck(
                hypotheticalState.getBoard(),
                king.getColor())) {

            throw new IllegalArgumentException(
                    "Cannot castle onto an attacked square");
        }
    }

    private void validateCastlingHistory(
            GameState gameState,
            Square kingFrom,
            Square rookFrom) {

        for (Move previousMove : gameState.getMoveHistory()) {
            if (previousMove.from().equals(kingFrom)) {
                throw new IllegalArgumentException(
                        "Cannot castle after the King has moved");
            }

            if (previousMove.from().equals(rookFrom)
                    || previousMove.to().equals(rookFrom)) {

                throw new IllegalArgumentException(
                        "Cannot castle after the Rook has moved or been replaced");
            }
        }
    }

    private void validateKingTransit(
            Board board,
            Move move,
            PieceColor opponentColor) {

        int direction = isKingSideDestination(move.to()) ? 1 : -1;

        Square transitSquare = new Square(
                move.from().row(),
                move.from().column() + direction);

        Board transitBoard = board.copy();
        transitBoard.removePiece(move.from());

        if (attackDetector.isSquareAttacked(
                transitBoard, transitSquare, opponentColor)) {

            throw new IllegalArgumentException(
                    "Cannot castle through an attacked square");
        }
    }

    private PieceColor oppositeColor(PieceColor color) {
        return color == PieceColor.WHITE
                ? PieceColor.BLACK
                : PieceColor.WHITE;
    }

    private void validatePromotion(Piece piece, Move move) {
        if (!(piece instanceof Pawn)) {
            rejectPromotionIfSpecified(move);
            return;
        }

        boolean reachesFinalRank = piece.getColor() == PieceColor.WHITE
                ? move.to().row() == 0
                : move.to().row() == 7;

        if (!reachesFinalRank) {
            rejectPromotionIfSpecified(move);
            return;
        }

        if (move.promotion().isEmpty()) {
            throw new IllegalArgumentException(
                    "Pawn promotion choice is required");
        }

        PieceType promotion = move.promotion().get();

        boolean validPromotion = switch (promotion) {
            case QUEEN, ROOK, BISHOP, KNIGHT -> true;
            default -> false;
        };

        if (!validPromotion) {
            throw new IllegalArgumentException(
                    "Invalid promotion choice: " + promotion);
        }
    }

    private void rejectPromotionIfSpecified(Move move) {
        if (move.promotion().isPresent()) {
            throw new IllegalArgumentException(
                    "Promotion is not applicable to this move");
        }
    }
}