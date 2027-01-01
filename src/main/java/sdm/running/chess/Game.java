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

    private final Board board;
    private final MoveValidator moveValidator = new MoveValidator();
    private final MoveExecutor moveExecutor = new MoveExecutor();
    private PieceColor currentTurn = PieceColor.WHITE;

    public Game() {
        this.board = new Board();
        initializeBackRank(PieceColor.WHITE);
        initializePawnRank(PieceColor.WHITE);
        initializeBackRank(PieceColor.BLACK);
        initializePawnRank(PieceColor.BLACK);
    }

    public Board getBoard() {
        return board;
    }

    private void initializeBackRank(PieceColor color) {
        int row = color == PieceColor.WHITE
                ? board.getRowCount() - 1
                : 0;

        for (int column = 0; column < BACK_RANK.length; column++) {
            Piece piece = createPiece(BACK_RANK[column], color);
            board.placePiece(piece, new Square(row, column));
        }
    }

    private void initializePawnRank(PieceColor color) {
        int row = color == PieceColor.WHITE
                ? board.getRowCount() - 2
                : 1;

        for (int column = 0; column < board.getColumnCount(); column++) {
            Piece pawn = createPiece(PieceType.PAWN, color);
            board.placePiece(pawn, new Square(row, column));
        }
    }

    private Piece createPiece(PieceType type, PieceColor color) {
        return switch (type) {
            case ROOK -> new Rook(color);
            case KNIGHT -> new Knight(color);
            case BISHOP -> new Bishop(color);
            case QUEEN -> new Queen(color);
            case KING -> new King(color);
            case PAWN -> new Pawn(color);
        };
    }

    public PieceColor getCurrentTurn() {
        return currentTurn;
    }

    public void move(Square from, Square to) {
        Move move = new Move(from, to, null);

        moveValidator.validate(board, move, currentTurn);
        moveExecutor.execute(board, move);

        currentTurn = oppositeColor(currentTurn);
    }

    private PieceColor oppositeColor(PieceColor color) {
        return color == PieceColor.WHITE ? PieceColor.BLACK : PieceColor.WHITE;
    }
}