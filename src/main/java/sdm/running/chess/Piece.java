package sdm.running.chess;

public class Piece {

    private final PieceType type;
    private final PieceColor color;

    public Piece(PieceType type, PieceColor color) {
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

}