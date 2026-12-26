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
- [DOING] Review CI results before merging branches.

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

### Phase 3 — Piece Movement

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


# 3. Test coverage

## Phase 1: Board & setup

### Board representation (AC1.1)
- ~~The chessboard contains exactly 8 rows.~~
- ~~Each row contains exactly 8 columns.~~

### Coordinate system (AC1.2, AC1.3)
- ~~Coordinate "A7" corresponds to matrix indices [1, 0].~~
- ~~Coordinate "B8" corresponds to matrix indices [0, 1].~~
- ~~Coordinate "D3" corresponds to matrix indices [5, 3].~~
- ~~Coordinate "E6" corresponds to matrix indices [2, 4].~~
- ~~Coordinate "C1" corresponds to matrix indices [7, 2].~~
- ~~Coordinate "G7" corresponds to matrix indices [1, 6].~~
- ~~Invalid coordinate "I8" is rejected with an error.~~
- ~~Invalid coordinate "A9" is rejected with an error.~~

### Board display (AC1.4, AC1.5, AC2.2)
- ~~An empty board can be displayed with all eight ranks and files correctly labelled.~~
- ~~All empty squares are represented by dots.~~
- ~~An occupied square displays the symbol of the piece it contains (e.g. E6).~~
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
- ~~Each concrete piece provides its own implementation of possible movement calculation.~~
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

---

# Development notes
- Acceptance criterion identifiers refer to `REQUIREMENTS.md`: set in advance, they should remain broadly stable.
- Development objectives and corresponding test descriptions should be added incrementally as work progresses.
- Test coverage entries describe behaviours verified by actual tests: should be updated alongside implementation.
- A single development objective may require multiple tests, a single acceptance criterion may correspond to multiple development objectives.
- Completed objectives and tests remain documented in this file.