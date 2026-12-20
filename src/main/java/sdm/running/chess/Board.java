package sdm.running.chess;

public class Board {
    private static final int ROWS = 8;
    private static final int COLUMNS = 8;
    private final boolean[][] occupied = new boolean[ROWS][COLUMNS];

    public int getRowCount() {
        return ROWS;
    }

    public int getColumnCount() {
        return COLUMNS;
    }

    public int[] parseCoordinates(String notation) {

        if (notation == null || notation.length() != 2) {
            throw new IllegalArgumentException("Invalid chess notation: " + notation);
        }

        char file = notation.charAt(0);
        char rank = notation.charAt(1);

        if (file < 'A' || file > 'H' || rank < '1' || rank > '8') {
            throw new IllegalArgumentException("Invalid chess notation: " + notation);
        }

        int col = file - 'A';
        int row = '8' - rank;

        return new int[] {row, col};
    }

    public boolean isOccupied(String notation) {
        int[] indices = parseCoordinates(notation);
        return occupied[indices[0]][indices[1]];
    }

    public void occupy(String notation) {
        int[] indices = parseCoordinates(notation);
        occupied[indices[0]][indices[1]] = true;
    }

    public void empty(String notation) {
        int[] indices = parseCoordinates(notation);
        occupied[indices[0]][indices[1]] = false;
    }

    /* demonstrate board */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int row = 0; row < ROWS; row++) {
            sb.append(ROWS - row);
            for (int col = 0; col < COLUMNS; col++) {
                sb.append(occupied[row][col] ? " X" : " .");
            }
            sb.append("\n");
        }
        sb.append("  a b c d e f g h");
        return sb.toString();
    }

}