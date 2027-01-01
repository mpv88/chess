package sdm.running.chess;

import net.jqwik.api.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;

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
        int column = board.getColumnCount() / 2;

        Square position = new Square(row, column);

        int[][] directions = getSlidingDirections(pieceType);

        // Select a supported direction
        int[] direction = directions[directionIndex % directions.length];

        int rowStep = direction[0];
        int columnStep = direction[1];

        // Place the blocker
        int blockerRow = row + rowStep * blockerDistance;
        int blockerColumn = column + columnStep * blockerDistance;

        Square blockerSquare = new Square(blockerRow, blockerColumn);

        board.placePiece(new Pawn(blockerColor), blockerSquare);

        // Collect all squares beyond the blocker
        List<Square> squaresBeyondBlocker = new ArrayList<>();

        int nextRow = blockerRow + rowStep;
        int nextColumn = blockerColumn + columnStep;

        while (board.isInsideBoard(nextRow, nextColumn)) {
            squaresBeyondBlocker.add(new Square(nextRow, nextColumn));

            nextRow += rowStep;
            nextColumn += columnStep;
        }

        boolean canMoveBeyondBlocker = piece.getPossibleMoves(board, position).stream()
                .anyMatch(squaresBeyondBlocker::contains);

        assertFalse(
                canMoveBeyondBlocker,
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
        int column = board.getColumnCount() / 2;

        int maxDistance = Math.min(
                Math.min(row, board.getRowCount() - 1 - row),
                Math.min(column, board.getColumnCount() - 1 - column)
        );

        return Arbitraries.integers().between(1, maxDistance - 1);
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