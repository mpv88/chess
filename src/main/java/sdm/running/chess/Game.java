package sdm.running.chess;
import java.util.ArrayList;
import java.util.List;

public class Game {

    private final Board board;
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
        Piece piece = validateMoveBasics(from, to);

        if (wouldLeaveKingInCheck(from, to, piece)) {
            throw new IllegalArgumentException("Move from " + from + " to " + to + " leaves the king in check");
        }

        applyMove(from, to, piece);
        currentTurn = oppositeColor(currentTurn);
    }

    private Piece validateMoveBasics(String from, String to) {
        Piece piece = board.getPieceAt(from);

        if (piece == null) {
            throw new IllegalArgumentException("No piece at " + from);
        }
        if (piece.getColor() != currentTurn) {
            throw new IllegalArgumentException("It is " + currentTurn + "'s turn");
        }
        if (!piece.getPossibleMoves(board, from).contains(to)) {
            throw new IllegalArgumentException("Illegal move from " + from + " to " + to);
        }
        return piece;
    }

    private boolean wouldLeaveKingInCheck(String from, String to, Piece piece) {
        Piece captured = applyMove(from, to, piece);
        boolean inCheck = isKingInCheck(currentTurn);
        undoMove(from, to, piece, captured);
        return inCheck;
    }

    private Piece applyMove(String from, String to, Piece piece) {
        Piece captured = board.removePiece(to);
        board.removePiece(from);
        board.placePiece(piece, to);
        return captured;
    }

    private void undoMove(String from, String to, Piece piece, Piece captured) {
        board.removePiece(to);
        board.placePiece(piece, from);
        if (captured != null) {
            board.placePiece(captured, to);
        }
    }

    public boolean isKingInCheck(PieceColor color) {
        String kingSquare = findKingSquare(color);
        return isSquareUnderAttack(kingSquare, oppositeColor(color));
    }

    public boolean isSquareUnderAttack(String targetSquare, PieceColor attackingColor) {
        for (String from : getSquaresOccupiedBy(attackingColor)) {
            Piece piece = board.getPieceAt(from);
            if (piece.canAttack(board, from, targetSquare)) {
                return true;
            }
        }
        return false;
    }

    private String findKingSquare(PieceColor color) {
        for (String square : getSquaresOccupiedBy(color)) {
            if (board.getPieceAt(square).getType() == PieceType.KING) {
                return square;
            }
        }
        throw new IllegalStateException("King not found for color: " + color);
    }

    private PieceColor oppositeColor(PieceColor color) {
        return (color == PieceColor.WHITE) ? PieceColor.BLACK : PieceColor.WHITE;
    }

    private List<String> getSquaresOccupiedBy(PieceColor color) {
        List<String> squares = new ArrayList<>();
        for (int row = 0; row < board.getRowCount(); row++) {
            for (int col = 0; col < board.getColumnCount(); col++) {
                String square = board.getSquareName(row, col);
                Piece piece = board.getPieceAt(square);
                if (piece != null && piece.getColor() == color) {
                    squares.add(square);
                }
            }
        }
        return squares;
    }
}