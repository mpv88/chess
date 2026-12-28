package sdm.running.chess;

import java.util.List;

public abstract class Piece {

    private final PieceType type;
    private final PieceColor color;

    protected Piece(PieceType type, PieceColor color) {
        if (type == null || color == null) {
            throw new IllegalArgumentException("Piece type and color cannot be null");
        }

        this.type = type;
        this.color = color;
    }

    public PieceType getType() {
        return type;
    }

    public PieceColor getColor() {
        return color;
    }

    public String getSymbol() {
        String symbol = type.getSymbol();
        return color == PieceColor.WHITE ? symbol : symbol.toLowerCase();
    }

    protected boolean isInsideBoard(Board board, int row, int col) {
        return row >= 0 && row < board.getRowCount()
                && col >= 0 && col < board.getColumnCount();
    }

    protected boolean isFriendlyPiece(Piece piece) {
        return piece != null && piece.getColor() == getColor();
    }

    protected boolean isOpponentPiece(Piece piece) {
        return piece != null && piece.getColor() != getColor();
    }

    public abstract List<String> getPossibleMoves(Board board, String position);

    public boolean canAttack(Board board, String from, String targetSquare) {
        return getPossibleMoves(board, from).contains(targetSquare);
    }
}