package sdm.running.chess;

import java.util.Map;

public class AttackDetector {

    public boolean isSquareAttacked(
            Board board,
            Square targetSquare,
            PieceColor attackingColor) {

        for (Map.Entry<Square, Piece> entry : board.getOccupiedSquares().entrySet()) {
            Square from = entry.getKey();
            Piece piece = entry.getValue();

            if (piece.getColor() == attackingColor
                    && piece.canAttack(board, from, targetSquare)) {
                return true;
            }
        }

        return false;
    }

    public boolean isKingInCheck(Board board, PieceColor kingColor) {
        Square kingSquare = findKingSquare(board, kingColor);
        PieceColor attackingColor = oppositeColor(kingColor);

        return isSquareAttacked(board, kingSquare, attackingColor);
    }

    private Square findKingSquare(Board board, PieceColor color) {
        for (Map.Entry<Square, Piece> entry : board.getOccupiedSquares().entrySet()) {
            Piece piece = entry.getValue();

            if (piece.getColor() == color && piece.getType() == PieceType.KING) {
                return entry.getKey();
            }
        }

        throw new IllegalStateException("King not found for color: " + color);
    }

    private PieceColor oppositeColor(PieceColor color) {
        return color == PieceColor.WHITE ? PieceColor.BLACK : PieceColor.WHITE;
    }
}