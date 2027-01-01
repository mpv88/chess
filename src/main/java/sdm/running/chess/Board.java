package sdm.running.chess;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class Board {

    private static final int ROWS = 8;
    private static final int COLUMNS = 8;

    private final Piece[][] pieces = new Piece[ROWS][COLUMNS];

    public int getRowCount() {
        return ROWS;
    }

    public int getColumnCount() {
        return COLUMNS;
    }

    public boolean isInsideBoard(int row, int column) {
        if (row < 0 || row >= ROWS) {
            return false;
        }
        if (column < 0 || column >= COLUMNS) {
            return false;
        }
        return true;
    }

    public Board copy() {
        Board copiedBoard = new Board();

        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                copiedBoard.pieces[row][column] = pieces[row][column];
            }
        }

        return copiedBoard;
    }

    public boolean isOccupied(Square square) {
        return getPieceAt(square) != null;
    }

    public void placePiece(Piece piece, Square square) {
        if (piece == null) {
            throw new IllegalArgumentException("Piece cannot be null");
        }

        if (isOccupied(square)) {
            throw new IllegalArgumentException(
                    "Square " + square.toNotation() + " is already occupied");
        }

        pieces[square.row()][square.column()] = piece;
    }

    public Piece getPieceAt(Square square) {
        return pieces[square.row()][square.column()];
    }

    public Piece removePiece(Square square) {
        Piece piece = getPieceAt(square);
        pieces[square.row()][square.column()] = null;
        return piece;
    }

    public Map<Square, Piece> getOccupiedSquares() {
        Map<Square, Piece> occupiedSquares = new LinkedHashMap<>();

        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                Piece piece = pieces[row][column];

                if (piece != null) {
                    occupiedSquares.put(new Square(row, column), piece);
                }
            }
        }

        return Collections.unmodifiableMap(occupiedSquares);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        for (int row = 0; row < ROWS; row++) {
            sb.append(ROWS - row);

            for (int column = 0; column < COLUMNS; column++) {
                Piece piece = pieces[row][column];
                sb.append(piece != null ? " " + piece.getSymbol() : " .");
            }

            sb.append("\n");
        }

        sb.append("  a b c d e f g h");
        return sb.toString();
    }
}