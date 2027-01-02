package sdm.running.chess;

public class KingSafetyValidator {

    private final AttackDetector attackDetector = new AttackDetector();
    private final MoveExecutor moveExecutor;

    public KingSafetyValidator() {
        this(new MoveExecutor());
    }

    public KingSafetyValidator(MoveExecutor moveExecutor) {
        this.moveExecutor = moveExecutor;
    }

    public void validate(
            GameState gameState,
            Move move,
            PieceColor movingColor) {

        GameState hypotheticalState = gameState.copy();
        moveExecutor.execute(hypotheticalState, move);

        if (attackDetector.isKingInCheck(
                hypotheticalState.getBoard(),
                movingColor)) {

            throw new IllegalArgumentException(
                    "Move from " + move.from() + " to " + move.to()
                            + " leaves the king in check");
        }
    }

    public void validateCastlingDestination(
            GameState gameState,
            Move move,
            PieceColor kingColor) {

        GameState hypotheticalState = gameState.copy();
        moveExecutor.execute(hypotheticalState, move);

        if (attackDetector.isKingInCheck(
                hypotheticalState.getBoard(),
                kingColor)) {

            throw new IllegalArgumentException(
                    "Cannot castle onto an attacked square");
        }
    }
}