package sdm.running.chess;

import net.jqwik.api.*;
import org.junit.jupiter.api.Assertions;

class BoardPropertiesTest {

    @Provide
    Arbitrary<Character> invalidFiles() {
        return Arbitraries.chars()
                .filter(file -> file < 'a' || file > 'h');
    }

    @Provide
    Arbitrary<Character> invalidRanks() {
        return Arbitraries.chars()
                .filter(rank -> rank < '1' || rank > '8');
    }

    @Provide
    Arbitrary<Character> validFiles() {
        return Arbitraries.chars().range('a', 'h');
    }

    @Provide
    Arbitrary<Character> validRanks() {
        return Arbitraries.chars().range('1', '8');
    }

    @Property
    void shouldRejectCoordinatesWithInvalidFile(
            @ForAll("invalidFiles") char file,
            @ForAll("validRanks") char rank) {

        Board board = new Board();
        String notation = "" + file + rank;

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> board.parseCoordinates(notation)
        );
    }

    @Property
    void shouldRejectCoordinatesWithInvalidRank(
            @ForAll("validFiles") char file,
            @ForAll("invalidRanks") char rank) {

        Board board = new Board();
        String notation = "" + file + rank;

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> board.parseCoordinates(notation)
        );
    }

    @Property
    void shouldReturnRowWithinBoardBounds(
            @ForAll("validFiles") char file,
            @ForAll("validRanks") char rank) {

        Board board = new Board();
        String notation = "" + file + rank;
        int[] indices = board.parseCoordinates(notation);

        Assertions.assertTrue(indices[0] >= 0 && indices[0] < board.getRowCount());
    }

    @Property
    void shouldReturnColumnWithinBoardBounds(
            @ForAll("validFiles") char file,
            @ForAll("validRanks") char rank) {

        Board board = new Board();
        String notation = "" + file + rank;
        int[] indices = board.parseCoordinates(notation);

        Assertions.assertTrue(indices[1] >= 0 && indices[1] < board.getColumnCount());
    }
}