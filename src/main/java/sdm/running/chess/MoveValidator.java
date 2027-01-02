package sdm.running.chess;

public class MoveValidator {

    private final PromotionValidator promotionValidator;
    private final CastlingValidator castlingValidator;
    private final KingSafetyValidator kingSafetyValidator;
    private final EnPassantValidator enPassantValidator;

    public MoveValidator() {
        this(new EnPassantValidator());
    }

    private MoveValidator(EnPassantValidator enPassantValidator) {
        this(
                enPassantValidator,
                new KingSafetyValidator(
                        new MoveExecutor(enPassantValidator)));
    }

    public MoveValidator(
            EnPassantValidator enPassantValidator,
            KingSafetyValidator kingSafetyValidator) {

        this.enPassantValidator = enPassantValidator;
        this.kingSafetyValidator = kingSafetyValidator;
        this.promotionValidator = new PromotionValidator();
        this.castlingValidator = new CastlingValidator(kingSafetyValidator);
    }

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

        if (castlingValidator.isCastlingMove(piece, move)) {
            promotionValidator.validateNotRequested(move);
            castlingValidator.validate(gameState, move, piece);
            return;
        }

        if (enPassantValidator.isEnPassantMove(gameState, move)) {
            enPassantValidator.validate(gameState, move);
            promotionValidator.validate(piece, move);
            kingSafetyValidator.validate(gameState, move, currentTurn);
            return;
        }

        if (!piece.getPossibleMoves(board, move.from()).contains(move.to())) {
            throw new IllegalArgumentException(
                    "Illegal move from " + move.from() + " to " + move.to());
        }

        promotionValidator.validate(piece, move);
        kingSafetyValidator.validate(gameState, move, currentTurn);
    }
}