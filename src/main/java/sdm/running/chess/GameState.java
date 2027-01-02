package sdm.running.chess;

import java.util.ArrayList;
import java.util.List;

public class GameState {

    private final Board board;
    private final List<Move> moveHistory;
    private PieceColor currentTurn;

    public GameState() {
        this(new Board(), PieceColor.WHITE, List.of());
    }

    private GameState(
            Board board,
            PieceColor currentTurn,
            List<Move> moveHistory) {

        this.board = board;
        this.currentTurn = currentTurn;
        this.moveHistory = new ArrayList<>(moveHistory);
    }

    public Board getBoard() {
        return board;
    }

    public PieceColor getCurrentTurn() {
        return currentTurn;
    }

    public List<Move> getMoveHistory() {
        return List.copyOf(moveHistory);
    }

    public void recordMove(Move move) {
        if (move == null) {
            throw new IllegalArgumentException("Move cannot be null");
        }

        moveHistory.add(move);
    }

    public void switchTurn() {
        currentTurn = currentTurn == PieceColor.WHITE
                ? PieceColor.BLACK
                : PieceColor.WHITE;
    }

    public GameState copy() {
        return new GameState(
                board.copy(),
                currentTurn,
                moveHistory);
    }
}