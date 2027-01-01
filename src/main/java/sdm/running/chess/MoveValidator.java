package sdm.running.chess;

public class MoveValidator {

    private final AttackDetector attackDetector = new AttackDetector();
    private final MoveExecutor moveExecutor = new MoveExecutor();

    public void validate(Board board, Move move, PieceColor currentTurn) {
        Piece piece = board.getPieceAt(move.from());

        if (piece == null) {
            throw new IllegalArgumentException("No piece at " + move.from());
        }

        if (piece.getColor() != currentTurn) {
            throw new IllegalArgumentException("It is " + currentTurn + "'s turn");
        }

        if (!piece.getPossibleMoves(board, move.from()).contains(move.to())) {
            throw new IllegalArgumentException(
                    "Illegal move from " + move.from() + " to " + move.to());
        }

        Board hypotheticalBoard = board.copy();
        moveExecutor.execute(hypotheticalBoard, move);

        if (attackDetector.isKingInCheck(hypotheticalBoard, currentTurn)) {
            throw new IllegalArgumentException(
                    "Move from " + move.from() + " to " + move.to()
                            + " leaves the king in check");
        }
    }
}