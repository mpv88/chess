package sdm.running.chess;

public class Game {

    private final Board board;
    private final MoveValidator moveValidator = new MoveValidator();
    private final MoveExecutor moveExecutor = new MoveExecutor();
    private PieceColor currentTurn = PieceColor.WHITE;

    private static final PieceType[] backRank = {
            PieceType.ROOK,
            PieceType.KNIGHT,
            PieceType.BISHOP,
            PieceType.QUEEN,
            PieceType.KING,
            PieceType.BISHOP,
            PieceType.KNIGHT,
            PieceType.ROOK
    };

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
        for (int i = 0; i < backRank.length; i++) {
            Piece piece = createPiece(backRank[i], color);
            board.placePiece(piece, "" + (char) ('a' + i) + (color == PieceColor.WHITE ? "1" : "8"));
        }
    }

    private void initializePawnRank(PieceColor color) {
        for (int i = 0; i < 8; i++) {
            Piece pawn = createPiece(PieceType.PAWN, color);
            board.placePiece(pawn, "" + (char) ('a' + i) + (color == PieceColor.WHITE ? "2" : "7"));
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

    public void move(String from, String to) {
        Move move = new Move(from, to, null);

        moveValidator.validate(board, move, currentTurn);
        moveExecutor.execute(board, move);

        currentTurn = oppositeColor(currentTurn);
    }

    private PieceColor oppositeColor(PieceColor color) {
        return color == PieceColor.WHITE ? PieceColor.BLACK : PieceColor.WHITE;
    }
}