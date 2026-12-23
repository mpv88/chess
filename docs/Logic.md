IDEAS for improving/refactoring the chess game logic include:
- COMMON METHODS ACROSS PIECES (to be evaluated after finishing all 6 pieces implementation), for example:
    - protected boolean isInsideBoard(int row, int col)
    - protected boolean isFriendlyPiece(Piece piece)
    - protected boolean isOpponentPiece(Piece piece)
- PROPERTY-BASED TESTING: Implement property-based testing for the current getPossibleMoves method which seems particularly useful for ensuring the correctness of the move generation logic. This could be done in a separate Test module, while retaining all the current example-based unit tests. I would in any case wait i) until all 6 pieces are implemented and ii) until the common methods across pieces are implemented, so that the property-based tests can be applied to all pieces and not just one.