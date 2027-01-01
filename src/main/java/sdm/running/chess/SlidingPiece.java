package sdm.running.chess;

import java.util.ArrayList;
import java.util.List;

public abstract class SlidingPiece extends Piece {

    private final int[][] directions;

    protected SlidingPiece(PieceType type, PieceColor color, int[][] directions) {
        super(type, color);
        this.directions = directions;
    }

    @Override
    public final List<Square> getPossibleMoves(Board board, Square position) {
        List<Square> possibleMoves = new ArrayList<>();

        for (Square square : getReachableSquares(board, position)) {
            Piece target = board.getPieceAt(square);

            if (!isFriendlyPiece(target)) {
                possibleMoves.add(square);
            }
        }

        return possibleMoves;
    }

    @Override
    public final boolean canAttack(Board board, Square from, Square targetSquare) {
        return getReachableSquares(board, from).contains(targetSquare);
    }

    private List<Square> getReachableSquares(Board board, Square position) {
        List<Square> reachableSquares = new ArrayList<>();

        for (int[] direction : directions) {
            int newRow = position.row() + direction[0];
            int newColumn = position.column() + direction[1];

            while (board.isInsideBoard(newRow, newColumn)) {
                Square square = new Square(newRow, newColumn);
                reachableSquares.add(square);

                if (board.isOccupied(square)) {
                    break;
                }

                newRow += direction[0];
                newColumn += direction[1];
            }
        }

        return reachableSquares;
    }
}