package sdm.running.chess;

public class Game {

    private static final PieceType[] BACK_RANK = {
            PieceType.ROOK,
            PieceType.KNIGHT,
            PieceType.BISHOP,
            PieceType.QUEEN,
            PieceType.KING,
            PieceType.BISHOP,
            PieceType.KNIGHT,
            PieceType.ROOK
    };

    private final GameState gameState;
    private final PieceFactory pieceFactory = new PieceFactory();
    private final EnPassantValidator enPassantValidator;
    private final MoveExecutor moveExecutor;
    private final MoveValidator moveValidator;

    public Game() {
        this.gameState = new GameState();

        this.enPassantValidator = new EnPassantValidator();
        this.moveExecutor = new MoveExecutor(enPassantValidator);

        KingSafetyValidator kingSafetyValidator =
                new KingSafetyValidator(moveExecutor);

        this.moveValidator = new MoveValidator(
                enPassantValidator,
                kingSafetyValidator);

        initializeBackRank(PieceColor.WHITE);
        initializePawnRank(PieceColor.WHITE);
        initializeBackRank(PieceColor.BLACK);
        initializePawnRank(PieceColor.BLACK);
    }

    public Board getBoard() {
        return gameState.getBoard();
    }

    public PieceColor getCurrentTurn() {
        return gameState.getCurrentTurn();
    }

    public void move(Move move) {
        moveValidator.validate(gameState, move);
        moveExecutor.execute(gameState, move);

        gameState.recordMove(move);
        gameState.switchTurn();
    }

    private void initializeBackRank(PieceColor color) {
        int row = color == PieceColor.WHITE
                ? gameState.getBoard().getRowCount() - 1
                : 0;

        for (int column = 0; column < BACK_RANK.length; column++) {
            Piece piece = pieceFactory.createPiece(BACK_RANK[column], color);
            gameState.getBoard().placePiece(piece, new Square(row, column));
        }
    }

    private void initializePawnRank(PieceColor color) {
        int row = color == PieceColor.WHITE
                ? gameState.getBoard().getRowCount() - 2
                : 1;

        for (int column = 0;
             column < gameState.getBoard().getColumnCount();
             column++) {

            Piece pawn = pieceFactory.createPiece(PieceType.PAWN, color);
            gameState.getBoard().placePiece(pawn, new Square(row, column));
        }
    }
}