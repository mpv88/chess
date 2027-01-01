18.12.2026 - anil
Improved and added objectives to phase 1 and phase 2, to accurately demonstrate the chess logic (displayable layout, empty logic, etc.)
I have refactored the notation feature so it’s more generalized version of the tests.
Added occupied and board display features

21.12.2026 - anil
Added chess piece class, with enums because it’s the more appropriate option for hard-coded strings instead of using inside of class.

22.12.2026 - mattia
IDEAS for improving/refactoring the chess game logic include:
- ~~COMMON METHODS ACROSS PIECES (to be evaluated after finishing all 6 pieces implementation), for example:~~
    - ~~protected boolean isInsideBoard(Board board, int row, int col)~~
    - ~~protected boolean isFriendlyPiece(Piece piece)~~
    - ~~protected boolean isOpponentPiece(Piece piece)~~
- ~~PROPERTY-BASED TESTING: Implement property-based testing for the current getPossibleMoves method, which seems particularly useful for ensuring the correctness of the move generation logic. This was implemented in a separate test module, while retaining all the existing example-based unit tests.~~

25.12.2026 - anil
Refactored directions, shifted from instantiation at every method to static variable
Refactored Pawn.java, the logic shifted to exiting immediately when the move is out/blocked, instead of wrapping the rest of methods inside if blocks.

26.12.2026 - mattia
~~Introduced a small abstract `SlidingPiece` class to centralise the movement algorithm shared by Rook, Bishop and Queen. This reduces code duplication and improves maintainability while preserving the specific movement directions defined by each concrete piece. No additional tests were necessary, as the existing unit tests for the three concrete pieces and the property-based movement tests already cover the shared behaviour and continue to pass after the refactoring.~~

01.01.2027 - mattia
~~Performed mutation testing with PIT, achieving 97% mutation coverage. Added Pawn attack-detection tests to eliminate a surviving mutant, while retaining the King and Knight survivors as equivalent mutants, since their mutations do not change the set of possible moves.~~