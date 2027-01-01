package sdm.running.chess;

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

    public Board copy() {
        Board copiedBoard = new Board();

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                copiedBoard.pieces[row][col] = pieces[row][col];
            }
        }

        return copiedBoard;
    }

    public int[] parseCoordinates(String notation) {

        if (notation == null || notation.length() != 2) {
            throw new IllegalArgumentException("Invalid chess notation: " + notation);
        }

        char file = notation.charAt(0);
        char rank = notation.charAt(1);

        if (!isValidFile(file) || !isValidRank(rank)) {
            throw new IllegalArgumentException("Invalid chess notation: " + notation);
        }

        int col = file - 'a';
        int row = '8' - rank;

        return new int[] {row, col};
    }

    public String getSquareName(int row, int col) {
        if (!isInsideBoard(row, col)) {
            throw new IllegalArgumentException("Invalid board coordinates");
        }

        char file = (char) ('a' + col);
        char rank = (char) ('8' - row);

        return "" + file + rank;
    }

    public boolean isOccupied(String notation) {
        int[] indices = parseCoordinates(notation);
        return pieces[indices[0]][indices[1]] != null;
    }

    public void placePiece(Piece piece, String notation) {
        if (piece == null) {
            throw new IllegalArgumentException("Piece cannot be null");
        }

        int[] indices = parseCoordinates(notation);
        int row = indices[0];
        int col = indices[1];

        if (pieces[row][col] != null) {
            throw new IllegalArgumentException("Square " + notation + " is already occupied");
        }

        pieces[row][col] = piece;
    }

    public Piece getPieceAt(String notation) {
        int[] indices = parseCoordinates(notation);
        return pieces[indices[0]][indices[1]];
    }

    public Piece removePiece(String notation) {
        int[] indices = parseCoordinates(notation);
        Piece piece = pieces[indices[0]][indices[1]];
        pieces[indices[0]][indices[1]] = null;
        return piece;
    }

    private boolean isValidFile(char file) {
        return file >= 'a' && file <= 'h';
    }

    private boolean isValidRank(char rank) {
        return rank >= '1' && rank <= '8';
    }

    private boolean isInsideBoard(int row, int col) {
        return row >= 0 && row < ROWS
                && col >= 0 && col < COLUMNS;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int row = 0; row < ROWS; row++) {
            sb.append(ROWS - row);
            for (int col = 0; col < COLUMNS; col++) {
                sb.append(pieces[row][col] != null ? " " + pieces[row][col].getSymbol() : " .");
            }
            sb.append("\n");
        }
        sb.append("  a b c d e f g h");
        return sb.toString();
    }
}