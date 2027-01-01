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
    public final List<String> getPossibleMoves(Board board, String position) {
        List<String> possibleMoves = new ArrayList<>();

        for (String square : getReachableSquares(board, position)) {
            Piece target = board.getPieceAt(square);

            if (!isFriendlyPiece(target)) {
                possibleMoves.add(square);
            }
        }

        return possibleMoves;
    }

    @Override
    public final boolean canAttack(Board board, String from, String targetSquare) {
        return getReachableSquares(board, from).contains(targetSquare);
    }

    private List<String> getReachableSquares(Board board, String position) {
        List<String> reachableSquares = new ArrayList<>();

        int[] coordinates = board.parseCoordinates(position);
        int row = coordinates[0];
        int col = coordinates[1];

        for (int[] direction : directions) {
            int newRow = row + direction[0];
            int newCol = col + direction[1];

            while (isInsideBoard(board, newRow, newCol)) {
                String square = board.getSquareName(newRow, newCol);
                reachableSquares.add(square);

                if (board.isOccupied(square)) {
                    break;
                }

                newRow += direction[0];
                newCol += direction[1];
            }
        }

        return reachableSquares;
    }
}