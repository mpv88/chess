# Chess Project — Requirements

> **PROVISIONAL:** This document defines the initial requirements and acceptance criteria of the project. Its contents may be modified, extended or refined as development progresses.

## 1. Board Representation and Operations
The application must provide an 8×8 chessboard supporting standard chess notation and basic board operations.

- [DONE] AC1.1: The board is represented as an 8×8 matrix.
- [DONE] AC1.2: Squares can be identified using standard chess notation (e.g. A8, E4), correctly converted into matrix indices.
- [DONE] AC1.3: Invalid coordinates are rejected.
- [DONE] AC1.4: The board can be displayed in a readable layout with rank and file labels.
- [DONE] AC1.5: Empty and occupied squares are visually distinguishable.
- [DONE] AC1.6: The Board maintains piece positions by associating pieces with specific squares, allowing them to be placed, retrieved and removed.

## 2. Pieces and Initial Game Setup
The application must represent all six chess piece types and correctly initialize a standard chess game.

- [DONE] AC2.1: Each piece has a type and a color.
- [DONE] AC2.2: The six piece types (Pawn, Rook, Knight, Bishop, Queen and King) have distinct textual representations, distinguishing white and black pieces.
- [PLANNED] AC2.3: Creating a new game initializes its board with all 32 pieces in their correct starting positions.
- [PLANNED] AC2.4: Each side (White and Black) starts with 16 pieces.

## 3. Piece Movement
Each piece must follow its corresponding movement rules, including captures and restrictions imposed by other pieces.

- [PLANNED] AC3.1: White moves first, and each piece follows its respective movement rules.
- [PLANNED] AC3.2: Movement respects board boundaries and the presence of friendly and opponent pieces.
- [PLANNED] AC3.3: Sliding pieces (Rook, Bishop and Queen) cannot jump over other pieces.
- [PLANNED] AC3.4: Knights can jump over other pieces.
- [PLANNED] AC3.5: Pawns support their initial two-square advance, diagonal captures and promotion upon reaching the opposite end of the board.

## 4. Legal Moves and Chess Rules
The application must enforce the rules of chess and prevent illegal moves.

- [PLANNED] AC4.1: Players cannot move their own pieces outside their turn or capture their own pieces.
- [PLANNED] AC4.2: Players cannot make moves that leave their own King in check.
- [PLANNED] AC4.3: When a King is in check, the player must resolve the check before making any other move. This can be achieved by moving the King, capturing the attacking piece or blocking its attack, where possible.
- [PLANNED] AC4.4: The application correctly supports special chess rules, including castling and en passant.

## 5. Game Progression and Termination
The application must manage the progression of a chess match and correctly identify its possible outcomes.

- [PLANNED] AC5.1: Players alternate turns.
- [PLANNED] AC5.2: The application recognizes check and checkmate.
- [PLANNED] AC5.3: The game ends when a player is checkmated, declaring the opponent the winner.
- [PLANNED] AC5.4: The application recognizes stalemate and other draw conditions according to the rules of chess.

## 6. Future Extensions
The following are possible ideas for future development, not commitments. Their implementation will depend on the time available and the priorities established during development.

- Graphical user interface (GUI).
- Different gameplay modes: Human vs Human and Human vs Computer, with selectable computer difficulty (random legal moves or Stockfish).
- Timed matches, allowing players to select their available time before the game starts (e.g. 15 or 30 minutes per player).
- Move history and match logging.
- Loading a match from a previously saved board snapshot.
- Network-based multiplayer and server-side game management.

---

## Development Notes
- Requirement and acceptance criterion identifiers should remain stable whenever possible, allowing them to be referenced in GitHub Issues, tests and Pull Requests.
- `[DONE]`, `[IN PROGRESS]` and `[PLANNED]` indicate implementation status.
- Acceptance criteria describe expected application behaviour; detailed unit and integration tests should be defined separately.
- New requirements and extensions can be proposed and incorporated as the project evolves.