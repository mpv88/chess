package sdm.running.chess;

import net.jqwik.api.*;
import org.junit.jupiter.api.Assertions;

import java.util.HashSet;
import java.util.Set;

class KingPropertiesTest {

    @Property
    void kingMovesToExactlyTheAdjacentSquaresWithinBoard(
            @ForAll PieceColor color,
            @ForAll("rows") int row,
            @ForAll("columns") int col) {

        Board board = new Board();

        King king = new King(color);
        String position = board.getSquareName(row, col);

        Set<String> expectedMoves = new HashSet<>();

        for (int rowOffset = -1; rowOffset <= 1; rowOffset++) {
            for (int colOffset = -1; colOffset <= 1; colOffset++) {

                if (rowOffset == 0 && colOffset == 0) {
                    continue;
                }

                int targetRow = row + rowOffset;
                int targetCol = col + colOffset;

                if (isInsideBoard(board, targetRow, targetCol)) {
                    expectedMoves.add(board.getSquareName(targetRow, targetCol));
                }
            }
        }

        Assertions.assertEquals(
                expectedMoves,
                new HashSet<>(king.getPossibleMoves(board, position)),
                "King must move to exactly the adjacent squares within board bounds"
        );
    }

    @Property
    void kingAttacksExactlyTheAdjacentSquares(
            @ForAll PieceColor color,
            @ForAll("rows") int row,
            @ForAll("columns") int col,
            @ForAll("rows") int targetRow,
            @ForAll("columns") int targetCol) {

        Board board = new Board();

        King king = new King(color);

        String position = board.getSquareName(row, col);
        String targetSquare = board.getSquareName(targetRow, targetCol);

        int rowDifference = Math.abs(targetRow - row);
        int colDifference = Math.abs(targetCol - col);

        boolean expectedAttack = Math.max(rowDifference, colDifference) == 1;

        Assertions.assertEquals(
                expectedAttack,
                king.canAttack(board, position, targetSquare),
                "King must attack exactly the adjacent squares"
        );
    }

    @Property
    void kingAttacksAdjacentSquaresRegardlessOfOccupancy(
            @ForAll PieceColor color,
            @ForAll PieceColor targetColor,
            @ForAll("rows") int row,
            @ForAll("columns") int col,
            @ForAll("directionIndexes") int directionIndex) {

        Board board = new Board();

        King king = new King(color);

        int[][] directions = {
                {-1, 0},
                {1, 0},
                {0, -1},
                {0, 1},
                {-1, -1},
                {-1, 1},
                {1, -1},
                {1, 1}
        };

        int[] direction = directions[directionIndex];

        int targetRow = row + direction[0];
        int targetCol = col + direction[1];

        if (!isInsideBoard(board, targetRow, targetCol)) {
            return;
        }

        String position = board.getSquareName(row, col);
        String targetSquare = board.getSquareName(targetRow, targetCol);

        board.placePiece(new Pawn(targetColor), targetSquare);

        Assertions.assertTrue(
                king.canAttack(board, position, targetSquare),
                "King must attack an adjacent square regardless of its occupancy"
        );
    }

    @Provide
    Arbitrary<Integer> rows() {
        Board board = new Board();

        return Arbitraries.integers()
                .between(0, board.getRowCount() - 1);
    }

    @Provide
    Arbitrary<Integer> columns() {
        Board board = new Board();

        return Arbitraries.integers()
                .between(0, board.getColumnCount() - 1);
    }

    @Provide
    Arbitrary<Integer> directionIndexes() {
        return Arbitraries.integers().between(0, 7);
    }

    private boolean isInsideBoard(Board board, int row, int col) {
        return row >= 0 && row < board.getRowCount()
                && col >= 0 && col < board.getColumnCount();
    }
}