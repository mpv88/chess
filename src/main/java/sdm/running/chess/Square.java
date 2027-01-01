package sdm.running.chess;

public record Square(int row, int column) {

    private static final int BOARD_SIZE = 8;

    public Square {
        if (row < 0 || row >= BOARD_SIZE) {
            throw new IllegalArgumentException("Invalid row: " + row);
        }
        if (column < 0 || column >= BOARD_SIZE) {
            throw new IllegalArgumentException("Invalid column: " + column);
        }
    }

    public static Square fromNotation(String notation) {
        if (notation == null || notation.length() != 2) {
            throw new IllegalArgumentException("Invalid chess notation: " + notation);
        }

        char file = notation.charAt(0);
        char rank = notation.charAt(1);

        if (file < 'a' || file > 'h') {
            throw new IllegalArgumentException("Invalid file: " + file);
        }
        if (rank < '1' || rank > '8') {
            throw new IllegalArgumentException("Invalid rank: " + rank);
        }

        int column = file - 'a';
        int row = '8' - rank;

        return new Square(row, column);
    }

    public String toNotation() {
        char file = (char) ('a' + column);
        char rank = (char) ('8' - row);

        return "" + file + rank;
    }
}