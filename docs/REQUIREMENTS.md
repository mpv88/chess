# Chess Project — Requirements

> **PROVISIONAL:** This document defines the initial requirements and acceptance criteria of the project. Its contents may be modified, extended or refined as development progresses.

## 1. Board Representation and Operations
The application must provide an 8×8 chessboard supporting standard chess notation and basic board operations.

- [DONE] AC1.1: The board is represented as an 8×8 matrix.
- [DONE] AC1.2: Squares can be identified using standard chess notation (e.g. a8, e4), correctly converted into matrix indices.
- [DONE] AC1.3: Invalid coordinates are rejected.
- [DONE] AC1.4: The board can be displayed in a readable layout with rank and file labels.
- [DONE] AC1.5: Empty and occupied squares are visually distinguishable.
- [DONE] AC1.6: The Board maintains piece positions by associating pieces with specific squares, allowing them to be placed, retrieved and removed.

## 2. Pieces and Initial Game Setup
The application must represent all six chess piece types and correctly initialize a standard chess game.

- [DONE] AC2.1: Each piece has a type and a color.
- [DONE] AC2.2: The six piece types (Pawn, Rook, Knight, Bishop, Queen and King) have distinct textual representations, distinguishing white and black pieces.
- [DONE] AC2.3: Creating a new game initializes its board with all 32 pieces in their correct starting positions.
- [DONE] AC2.4: Each side (White and Black) starts with 16 pieces.

## 3. Piece Movement
Each piece must follow its corresponding movement rules, including captures and restrictions imposed by other pieces.

- [DONE] AC3.1: Each piece follows its respective movement rules.
- [DONE] AC3.2: Movement respects board boundaries and the presence of friendly and opponent pieces.
- [DONE] AC3.3: Sliding pieces (Rook, Bishop and Queen) cannot jump over other pieces.
- [DONE] AC3.4: Knights can jump over other pieces.
- [DONE] AC3.5: Pawns support their initial two-square advance and diagonal captures.

## 4. Legal Moves and Chess Rules
The application must validate requested moves against the rules of chess, preventing illegal moves and ensuring that the player's King remains safe.

- [DONE] AC4.1: A requested move must originate from a piece belonging to the player making the move, and cannot capture a piece of the same colour.
- [DONE] AC4.2: Players cannot make moves that leave their own King in check, including moving the King onto an attacked square.
- [DONE] AC4.3: When a King is in check, any legal move must resolve the check.
- [DONE] AC4.4: When a Pawn reaches the opponent's final rank, it must be promoted to a piece selected by the player: Queen, Rook, Bishop or Knight.
- [DONE] AC4.5: The application correctly supports kingside and queenside castling for both players, enforcing the King and Rook movement-history restrictions, path-clearance requirements and all King-safety restrictions.
- [DONE] AC4.6: The application correctly supports en passant captures, enforcing the conditions under which they are permitted.

## 5. Game Progression and Outcome
The application must manage the progression of a chess game, enforce turn order and correctly identify and handle its possible outcomes.

- [DONE] AC5.1: Players must alternate turns, and a turn changes only after a successful move.
- [PLANNED] AC5.2: The application recognises when a King is in check and detects checkmate when the player is in check and has no legal moves available.
- [PLANNED] AC5.3: The game ends after checkmate, declares the winning player and rejects any subsequent moves.
- [PLANNED] AC5.4: The application recognises draw conditions, including stalemate, dead positions, repeated positions and the fifty-move and seventy-five-move rules, distinguishing between conditions that allow a player to claim a draw and those that end the game automatically.

## 6. Players and Command-line Gameplay
The application must support matches involving human and computer players and provide a command-line interface through which users can start, play and follow a chess match.

- [PLANNED] AC6.1: The application supports human and computer players, allowing matches to be configured as Human vs Human or Human vs Computer.
- [PLANNED] AC6.2: The application supports computer-controlled opponents capable of selecting and executing legal moves, initially using random move selection.
- [PLANNED] AC6.3: The application provides a command-line interface for playing and managing matches, displaying the board and game information, accepting human moves, communicating invalid moves and presenting game outcomes.
- [PLANNED] AC6.4: The application provides access to the move history of a match, allowing players to review the moves played.

## 7. Future Extensions
The following are possible ideas for future development, not commitments. Their implementation will depend on the time available and the priorities established during development.

- Graphical user interface (GUI), reusing the existing game logic and player model.
- Integration with Stockfish to provide a stronger computer opponent and selectable difficulty levels.
- Exporting match history in standard formats such as PGN, and saving and loading matches, including the board position and move history.
- Timed matches, allowing players to select their available time before the game starts (e.g. 15 or 30 minutes per player).
- Draw offers and claims, allowing players to propose or claim a draw during a match.
- Network-based multiplayer and server-side game management.

---

## Development Notes
- Requirement and acceptance criterion identifiers should remain stable whenever possible, allowing them to be referenced in GitHub Issues, tests and Pull Requests.
- `[DONE]`, `[DOING]` and `[PLANNED]` indicate implementation status.
- Acceptance criteria describe expected application behaviour; detailed unit and integration tests should be defined separately.
- New requirements and extensions can be proposed and incorporated as the project evolves.