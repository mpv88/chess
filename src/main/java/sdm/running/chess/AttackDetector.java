package sdm.running.chess;

public class AttackDetector {

    public boolean isSquareAttacked(
            Board board,
            String targetSquare,
            PieceColor attackingColor) {

        for (int row = 0; row < board.getRowCount(); row++) {
            for (int col = 0; col < board.getColumnCount(); col++) {
                String from = board.getSquareName(row, col);
                Piece piece = board.getPieceAt(from);

                if (piece != null
                        && piece.getColor() == attackingColor
                        && piece.canAttack(board, from, targetSquare)) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean isKingInCheck(Board board, PieceColor kingColor) {
        String kingSquare = findKingSquare(board, kingColor);
        PieceColor attackingColor = oppositeColor(kingColor);

        return isSquareAttacked(board, kingSquare, attackingColor);
    }

    private String findKingSquare(Board board, PieceColor color) {
        for (int row = 0; row < board.getRowCount(); row++) {
            for (int col = 0; col < board.getColumnCount(); col++) {
                String square = board.getSquareName(row, col);
                Piece piece = board.getPieceAt(square);

                if (piece != null
                        && piece.getColor() == color
                        && piece.getType() == PieceType.KING) {
                    return square;
                }
            }
        }

        throw new IllegalStateException("King not found for color: " + color);
    }

    private PieceColor oppositeColor(PieceColor color) {
        return color == PieceColor.WHITE ? PieceColor.BLACK : PieceColor.WHITE;
    }
}