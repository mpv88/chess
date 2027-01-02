# TODO list

> **PURPOSE:** This document tracks the practical development of the project, translating the high-level acceptance criteria defined in `REQUIREMENTS.md` into concrete development objectives and maintaining an overview of the behaviours covered by the tests.
>
> Unlike `REQUIREMENTS.md`, which defines the project's high-level requirements, this is a continuously evolving document, updated throughout development as new objectives and tests are identified.
>
> **STATUS:** `[TODO]` = not started; `[DOING]` = under development; `[DONE]` = implementation/tests completed.

# 1. Project setup & development practices

## 1.1 Build automation
- [DONE] Initialize the project with Gradle and the Java plugin.
- [DONE] Configure a modern, supported Java LTS version.
- [DONE] Add and commit the Gradle Wrapper for reproducible builds.
- [DONE] Organize production code in `src/main/java`.
- [DONE] Organize test code in `src/test/java`.
- [DONE] Configure `build`, `test` and `run` Gradle tasks.
- [DONE] Keep the build script readable and documented.

## 1.2 Continuous integration
- [DONE] Add a GitHub Actions workflow for Java with Gradle.
- [DONE] Run the workflow on every push and pull request.
- [DONE] Compile the project and execute all JUnit tests.
- [DONE] Make CI fail if compilation or tests fail.
- [DONE] Cache Gradle dependencies to speed up workflow runs.
- [DONE] Enable Gradle configuration cache.
- [DONE] Review CI results before merging branches.

## 1.3 Testing framework
- [DONE] Add JUnit as the testing framework.
- [DONE] Configure Gradle to execute JUnit tests.
- [TODO] Consider AssertJ for more expressive assertions where appropriate.
- [TODO] Introduce Mockito where mocking provides a genuine advantage.
- [TODO] Consider mutation testing (PIT) where appropriate.
- [DONE] Consider property-based testing (jqwik) where appropriate.
- [TODO] Periodically run static analysis and the agentic AI skills for review.


# 2. Development objectives

## Phase 1: Board & setup
- [DONE] Represent the chessboard as an 8×8 matrix (AC1.1).
- [DONE] Convert standard chess coordinates into matrix indices (AC1.2).
- [DONE] Reject invalid coordinates (AC1.3).
- [DONE] Display the board in a readable layout with rank and file labels (AC1.4).
- [DONE] Visually distinguish empty and occupied squares (AC1.5).
- [DONE] Manage piece positions on the Board, allowing pieces to be placed, retrieved and removed (AC1.6).

## Phase 2: Pieces & state
- [DONE] Model each chess piece with its type and color, with its position determined by the Board (AC2.1).
- [DONE] Provide distinct textual representations for all six piece types, distinguishing white and black pieces (AC2.2).
- [DONE] Initialize a new game with all 32 pieces in their standard starting positions (AC2.3, AC2.4).

## Phase 3: Piece movement
1. **Establish the common movement abstraction**
   - [DONE] Refactor `Piece` into an abstract class and introduce the six concrete piece classes (AC3.1).
   - [DONE] Define the common interface for calculating possible movements, receiving the `Board` and the piece's current position as arguments (AC3.1).

2. **Implement individual piece movements**
   - [DONE] Implement movement calculation for Rook, Bishop and Queen, respecting directional movement, board boundaries and piece occupancy (AC3.1, AC3.2, AC3.3).
   - [DONE] Implement Knight movement, allowing it to jump over other pieces (AC3.1, AC3.2, AC3.4).
   - [DONE] Implement King movement to adjacent squares (AC3.1, AC3.2).
   - [DONE] Implement Pawn movement, including its initial two-square advance and diagonal captures (AC3.1, AC3.2, AC3.5).

3. **Review and consolidate shared movement mechanisms**
   - [DONE] Extract common board-boundary and piece-colour checks into `Piece`.
   - [DONE] Introduce `SlidingPiece` to centralise the movement algorithm shared by Rook, Bishop and Queen.
   - [DONE] Retain piece-specific movement directions in the concrete sliding piece classes.

## Phase 4: Legal moves and chess rules
- [DONE] Introduce a `Move` representation and separate move validation from execution, ensuring that only validated moves modify the actual game state (AC4.1–AC4.3).
- [DONE] Implement move validation, ensuring that moves originate from the player's own pieces, follow the respective piece movement rules and cannot capture friendly pieces (AC3.1, AC4.1).
- [DONE] Implement attack detection and King-safety validation, using board copying to evaluate hypothetical moves without modifying the actual game state and ensuring that moves resolve an existing check (AC4.2, AC4.3).
- [DONE] Implement Pawn promotion, including validation of the player's promotion choice and replacement of the Pawn with the selected piece (AC4.4).
- [DONE] Introduce `GameState` to centralise the Board, current turn and chronological move history. Adapt `Game`, `MoveValidator` and `MoveExecutor` to operate on the complete game state, and ensure hypothetical validation uses an independent copy.
- [DONE] Implement kingside and queenside castling for both players, including King and Rook movement-history restrictions, path clearance, King-safety validation and execution of both piece movements (AC4.5).
- [DONE] Implement en passant captures, including eligibility validation, removal of the captured Pawn, promotion-choice rejection and King-safety validation (AC4.6).

## Phase 5: Game progression and outcome
- [DONE] Manage turn order, ensuring that players alternate turns and that a turn changes only after a successful move (AC5.1).
- [TODO] Detect checkmate when the current player is in check and has no legal moves available (AC5.2).
- [TODO] Represent the outcome of a game, including its termination status and winning player when applicable (AC5.3, AC5.4).
- [TODO] End the game after checkmate or an automatic draw, and reject any subsequent moves (AC5.3, AC5.4).
- [TODO] Detect stalemate and dead positions as automatic draw conditions (AC5.4).
- [TODO] Detect threefold and fivefold repetition by evaluating the relevant position history (AC5.4).
- [TODO] Detect the fifty-move and seventy-five-move conditions using the move history, distinguishing claimable draws from automatic termination (AC5.4).

---

# 3. Test coverage

## Phase 1: Board & setup

### Board representation (AC1.1)
- ~~The chessboard contains exactly 8 rows.~~
- ~~Each row contains exactly 8 columns.~~

### Coordinate system (AC1.2, AC1.3)
- ~~Coordinate "a7" corresponds to matrix indices [1, 0].~~
- ~~Coordinate "b8" corresponds to matrix indices [0, 1].~~
- ~~Coordinate "d3" corresponds to matrix indices [5, 3].~~
- ~~Coordinate "e6" corresponds to matrix indices [2, 4].~~
- ~~Coordinate "c1" corresponds to matrix indices [7, 2].~~
- ~~Coordinate "g7" corresponds to matrix indices [1, 6].~~
- ~~Invalid coordinate "i8" is rejected with an error.~~
- ~~Invalid coordinate "a9" is rejected with an error.~~

### Board display (AC1.4, AC1.5, AC2.2)
- ~~An empty board can be displayed with all eight ranks and files correctly labelled.~~
- ~~All empty squares are represented by dots.~~
- ~~An occupied square displays the symbol of the piece it contains (e.g. e6).~~
- ~~White and black pieces are displayed using uppercase and lowercase symbols, respectively.~~

### Property-based testing (AC1.2, AC1.3)
- ~~Coordinates with an invalid file and valid rank are rejected.~~
- ~~Coordinates with a valid file and invalid rank are rejected.~~
- ~~Valid coordinates produce matrix indices within the board boundaries.~~

### Board piece management (AC1.6)
- ~~A piece can be placed on an empty coordinate.~~
- ~~Placing a piece on an occupied coordinate is rejected.~~
- ~~The piece at an occupied coordinate can be retrieved.~~
- ~~Retrieving a piece from an empty coordinate returns null.~~
- ~~Removing a piece returns the removed piece.~~
- ~~Removing a piece from an empty coordinate returns null.~~
- ~~Placing a null piece is rejected.~~

## Phase 2: Pieces & state

### Piece model (AC2.1)
- ~~A piece stores its type (Pawn, Rook, Knight, Bishop, Queen, or King).~~
- ~~A piece stores its color (white or black).~~
- ~~Null piece types and colors are rejected with an error.~~

### Piece rendering (AC2.2)
- ~~A white Pawn is represented by "P", and a black Pawn by "p".~~
- ~~A white Rook is represented by "R", and a black Rook by "r".~~
- ~~A white Knight is represented by "N", and a black Knight by "n".~~
- ~~A white Bishop is represented by "B", and a black Bishop by "b".~~
- ~~A white Queen is represented by "Q", and a black Queen by "q".~~
- ~~A white King is represented by "K", and a black King by "k".~~

### Initial game setup (AC2.3, AC2.4)

- ~~A newly created game has a board.~~
- ~~The board of a newly created game contains exactly 32 pieces.~~
- ~~All pieces occupy their correct standard starting coordinates.~~
- ~~White has exactly 16 pieces.~~
- ~~Black has exactly 16 pieces.~~
- ~~All remaining squares are empty.~~

## Phase 3: Piece movement

### Common movement behaviour (AC3.1, AC3.2)
- ~~Each of the six concrete piece types can be instantiated with a color.~~
- ~~Each concrete piece provides possible movement calculation according to its movement rules.~~
- ~~Possible movements are calculated using the board and the piece's current position.~~
- ~~Calculating possible movements does not modify the board.~~
- ~~Movement respects board boundaries and piece occupancy.~~
- ~~Friendly pieces cannot be captured or moved onto, while opponent pieces can be captured when reachable.~~

### Individual piece movement (AC3.1, AC3.2, AC3.3, AC3.4, AC3.5)
- ~~Rooks move horizontally and vertically, Bishops diagonally, and Queens in all eight directions.~~
- ~~Sliding pieces cannot move beyond an occupied square.~~
- ~~Knights move in all eight L-shaped directions and can jump over other pieces.~~
- ~~Kings move to adjacent squares in any direction.~~
- ~~Pawns move forward, can advance two squares from their starting rank, and capture diagonally.~~

### Property-based testing (AC3.1, AC3.2, AC3.3, AC3.4, AC3.5)
- ~~Valid destinations remain within board boundaries.~~
- ~~Friendly pieces are never included as possible destinations.~~
- ~~Sliding pieces cannot move beyond blockers.~~
- ~~Piece movement respects the geometry specific to each piece type.~~
- ~~Knight movement is independent of intermediate square occupancy.~~
- ~~Pawn movement respects direction, starting position and occupancy rules.~~

## Phase 4: Legal moves and chess rules

### Move validation and King safety (AC4.1, AC4.2, AC4.3)
- ~~Move validation, including piece ownership and restrictions on capturing friendly pieces.~~
- ~~King safety, including attacked squares and moves that would leave the King in check.~~
- ~~Resolution of check through King movement, capture of the attacking piece or blocking its attack.~~

### Game state and move integrity
- ~~GameState ownership of the Board, current turn and chronological move history.~~
- ~~Turn switching and move recording after successful execution.~~
- ~~Independent GameState copying, including Board and move history.~~
- ~~Preservation of the original game state when a move is rejected or evaluated hypothetically.~~
- ~~General legal-move invariants, including King safety and consistency of the resulting board state.~~
- ~~Move-validation and King-safety logic assessed through mutation testing.~~

### Special chess moves (AC4.4, AC4.5, AC4.6)
**Pawn promotion (AC4.4)**
- ~~Promotion choices, including Queen, Rook, Bishop and Knight, for both players.~~
- ~~Rejection of missing or invalid promotion choices and promotion before reaching the final rank.~~
- ~~Correct replacement of the Pawn, preservation of its colour and turn progression.~~

**Castling (AC4.5)**
- ~~Successful kingside and queenside castling for both White and Black.~~
- ~~Correct relocation of the King and Rook, including emptying their original squares and switching the turn.~~
- ~~Rejection when the required Rook is missing.~~
- ~~Rejection when any square between the King and Rook is occupied, including the queenside b-file square.~~
- ~~Rejection when the King has moved and returned to its original square.~~
- ~~Rejection when the relevant Rook has moved and returned to its original square.~~
- ~~Rejection when the King is currently in check.~~
- ~~Rejection when the King crosses an attacked square.~~
- ~~Rejection when the King lands on an attacked square.~~
- ~~Rejection when castling is requested with a promotion choice.~~
- ~~Acceptance of a normal King move from a transit square, ensuring it is not misidentified as castling.~~

**En passant (AC4.6)**
- ~~Successful en passant captures for White and Black.~~
- ~~Correct relocation of the capturing Pawn, including emptying its original square, and removal of the captured Pawn from its original square.~~
- ~~Correct turn switching and move-history recording after a successful capture.~~
- ~~Rejection when the opposing Pawn has not just advanced two squares.~~
- ~~Rejection when the opposing Pawn advanced only one square.~~
- Rejection when the opposing Pawn advanced two squares from a square other than its starting position.
- ~~Rejection when the capturing Pawn is not on the required rank.~~
- ~~Rejection when the capturing Pawn is not adjacent to the opposing Pawn.~~
- ~~Rejection when another move has occurred since the opposing Pawn's two-square advance.~~
- ~~Rejection when the destination square is occupied.~~
- ~~Rejection when a piece other than a Pawn attempts an en passant capture.~~
- ~~Rejection when en passant is requested with a promotion choice.~~
- ~~Rejection when en passant would leave the capturing player's King in check.~~
- ~~Acceptance when en passant resolves an existing check.~~
- ~~Acceptance of an ordinary diagonal Pawn capture without treating it as en passant.~~

## Phase 5: Game progression and outcome
### Turn management (AC5.1)
- ~~Alternation of turns after successful moves.~~
- ~~Preservation of the current turn after rejected moves.~~

### Checkmate and game termination (AC5.2, AC5.3)
- Detection of checkmate when the current player is in check and has no legal moves available.
- Distinction between checkmate and positions where the King is in check but a legal move exists.
- Declaration of the correct winning player after checkmate.
- Rejection of further moves after the game has ended.

### Draw conditions (AC5.4)
- Detection of stalemate when the current player has no legal moves and is not in check.
- Detection of dead positions where checkmate is impossible.
- Detection of threefold repetition as a claimable draw condition.
- Automatic termination after fivefold repetition.
- Detection of the fifty-move rule as a claimable draw condition.
- Automatic termination under the seventy-five-move rule, including the checkmate exception.
- Distinction between claimable and automatic draw conditions.
- Rejection of further moves after an automatic draw.