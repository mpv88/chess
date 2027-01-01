package sdm.running.chess;

import net.jqwik.api.*;
import org.junit.jupiter.api.Assertions;

import java.util.ArrayList;
import java.util.List;

class SlidingPiecePropertiesTest {

    @Property
    void slidingPiecesCannotMoveBeyondBlockers(
            @ForAll("slidingPieceTypes") PieceType pieceType,
            @ForAll PieceColor color,
            @ForAll PieceColor blockerColor,
            @ForAll("directionIndexes") int directionIndex,
            @ForAll("blockerDistances") int blockerDistance) {

        Board board = new Board();

        Piece piece = createPiece(pieceType, color);

        // Set a central starting position
        int row = board.getRowCount() / 2;
        int col = board.getColumnCount() / 2;

        String position = board.getSquareName(row, col);

        int[][] directions = getSlidingDirections(pieceType);

        // Select a supported direction
        int[] direction = directions[directionIndex % directions.length];

        int rowStep = direction[0];
        int colStep = direction[1];

        // Place the blocker
        int blockerRow = row + rowStep * blockerDistance;
        int blockerCol = col + colStep * blockerDistance;

        String blockerSquare = board.getSquareName(blockerRow, blockerCol);

        board.placePiece(new Pawn(blockerColor), blockerSquare);

        // Collect all squares beyond the blocker
        List<String> squaresBeyondBlocker = new ArrayList<>();

        int nextRow = blockerRow + rowStep;
        int nextCol = blockerCol + colStep;

        while (isInsideBoard(board, nextRow, nextCol)) {
            squaresBeyondBlocker.add(board.getSquareName(nextRow, nextCol));

            nextRow += rowStep;
            nextCol += colStep;
        }

        Assertions.assertTrue(
                piece.getPossibleMoves(board, position).stream()
                        .noneMatch(squaresBeyondBlocker::contains),
                "Sliding pieces must not move beyond an occupied square"
        );
    }

    @Provide
    Arbitrary<PieceType> slidingPieceTypes() {
        return Arbitraries.of(
                PieceType.ROOK,
                PieceType.BISHOP,
                PieceType.QUEEN
        );
    }

    @Provide
    Arbitrary<Integer> directionIndexes() {
        return Arbitraries.integers()
                .between(0, getSlidingDirections(PieceType.QUEEN).length - 1);
    }

    @Provide
    Arbitrary<Integer> blockerDistances() {
        Board board = new Board();

        int row = board.getRowCount() / 2;
        int col = board.getColumnCount() / 2;

        int maxDistance = Math.min(
                Math.min(row, board.getRowCount() - 1 - row),
                Math.min(col, board.getColumnCount() - 1 - col)
        );

        return Arbitraries.integers().between(1, maxDistance - 1);
    }

    private boolean isInsideBoard(Board board, int row, int col) {
        return row >= 0 && row < board.getRowCount()
                && col >= 0 && col < board.getColumnCount();
    }

    private int[][] getSlidingDirections(PieceType pieceType) {

        return switch (pieceType) {
            case ROOK -> new int[][]{
                    {-1, 0}, {1, 0},
                    {0, -1}, {0, 1}
            };

            case BISHOP -> new int[][]{
                    {-1, -1}, {-1, 1},
                    {1, -1}, {1, 1}
            };

            case QUEEN -> new int[][]{
                    {-1, 0}, {1, 0},
                    {0, -1}, {0, 1},
                    {-1, -1}, {-1, 1},
                    {1, -1}, {1, 1}
            };

            default -> throw new IllegalArgumentException(
                    "Not a sliding piece: " + pieceType
            );
        };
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
}