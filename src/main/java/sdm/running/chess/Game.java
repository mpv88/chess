package sdm.running.chess;

public class Game {

    private final Board board;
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
            Piece piece = new Piece(backRank[i], color);
            board.placePiece(piece, "" + (char) ('A' + i) + (color == PieceColor.WHITE ? "1" : "8"));
        }
    }

    private void initializePawnRank(PieceColor color) {
        for (int i = 0; i < 8; i++) {
            Piece pawn = new Piece(PieceType.PAWN, color);
            board.placePiece(pawn, "" + (char) ('A' + i) + (color == PieceColor.WHITE ? "2" : "7"));
        }

    }

}