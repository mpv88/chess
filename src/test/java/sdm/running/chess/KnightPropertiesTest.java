package sdm.running.chess;

import net.jqwik.api.*;
import org.junit.jupiter.api.Assertions;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

class KnightPropertiesTest {

    @Property
    void knightMovementIsIndependentOfIntermediateSquareOccupancy(
            @ForAll PieceColor color,
            @ForAll("rows") int row,
            @ForAll("columns") int col,
            @ForAll("occupiedSquares") Map<Integer, PieceColor> occupiedSquares) {

        Board emptyBoard = new Board();
        Board clutteredBoard = new Board();

        Piece knight = new Knight(color);
        String position = emptyBoard.getSquareName(row, col);

        Set<String> expectedMoves = new HashSet<>(
                knight.getPossibleMoves(emptyBoard, position)
        );

        surroundKnightWithPawns(clutteredBoard, row, col);

        int startingIndex = row * emptyBoard.getColumnCount() + col;

        populateBoardWithAdditionalPieces(
                clutteredBoard,
                startingIndex,
                expectedMoves,
                occupiedSquares
        );

        Set<String> actualMoves = new HashSet<>(
                knight.getPossibleMoves(clutteredBoard, position)
        );

        Assertions.assertEquals(
                expectedMoves,
                actualMoves,
                "Knight movement must not be affected by intermediate square occupancy"
        );
    }

    private void surroundKnightWithPawns(Board board, int row, int col) {

        int[][] adjacentOffsets = {
                {-1, -1}, {-1, 0}, {-1, 1},
                {0, -1},           {0, 1},
                {1, -1},  {1, 0},  {1, 1}
        };

        for (int[] offset : adjacentOffsets) {
            int adjacentRow = row + offset[0];
            int adjacentCol = col + offset[1];

            if (isInsideBoard(board, adjacentRow, adjacentCol)) {
                String adjacentSquare = board.getSquareName(adjacentRow, adjacentCol);
                board.placePiece(new Pawn(PieceColor.WHITE), adjacentSquare);
            }
        }
    }

    private void populateBoardWithAdditionalPieces(
            Board board,
            int startingIndex,
            Set<String> expectedMoves,
            Map<Integer, PieceColor> occupiedSquares) {

        for (Map.Entry<Integer, PieceColor> entry : occupiedSquares.entrySet()) {
            int squareIndex = entry.getKey();

            if (squareIndex != startingIndex) {
                int occupiedRow = squareIndex / board.getColumnCount();
                int occupiedCol = squareIndex % board.getColumnCount();
                String occupiedSquare = board.getSquareName(occupiedRow, occupiedCol);

                if (!expectedMoves.contains(occupiedSquare) && !board.isOccupied(occupiedSquare)) {
                    board.placePiece(new Pawn(entry.getValue()), occupiedSquare);
                }
            }
        }
    }

    private boolean isInsideBoard(Board board, int row, int col) {
        return row >= 0 && row < board.getRowCount()
                && col >= 0 && col < board.getColumnCount();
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
    Arbitrary<Map<Integer, PieceColor>> occupiedSquares() {
        Board board = new Board();

        int squareCount = board.getRowCount() * board.getColumnCount();

        return Arbitraries.maps(
                        Arbitraries.integers().between(0, squareCount - 1),
                        Arbitraries.of(PieceColor.values()))
                .ofMinSize(1)
                .ofMaxSize(Math.min(20, squareCount));
    }
}