18.12.2026 - anil
Improved and added objectives to phase 1 and phase 2, to accurately demonstrate the chess logic (displayable layout, empty logic, etc.)
I have refactored the notation feature so it’s more generalized version of the tests.
Added occupied and board display features

21.12.2026 - anil
Added chess piece class, with enums because it’s the more appropriate option for hard-coded strings instead of using inside of class.

mattia
IDEAS for improving/refactoring the chess game logic include:
- COMMON METHODS ACROSS PIECES (to be evaluated after finishing all 6 pieces implementation), for example:
    - protected boolean isInsideBoard(int row, int col)
    - protected boolean isFriendlyPiece(Piece piece)
    - protected boolean isOpponentPiece(Piece piece)
- PROPERTY-BASED TESTING: Implement property-based testing for the current getPossibleMoves method which seems particularly useful for ensuring the correctness of the move generation logic. This could be done in a separate Test module, while retaining all the current example-based unit tests. I would in any case wait i) until all 6 pieces are implemented and ii) until the common methods across pieces are implemented, so that the property-based tests can be applied to all pieces and not just one.

25.12.2026 - anil
Refactored directions, shifted from instantiation at every method to static variable
Refactored Pawn.java, the logic shifted to exiting immediately when the move is out/blocked, instead of wrapping the rest of methods inside if blocks.
