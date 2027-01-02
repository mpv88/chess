18.12.2026 - anil
Improved and added objectives to phase 1 and phase 2, to accurately demonstrate the chess logic (displayable layout, empty logic, etc.)
I have refactored the notation feature so it’s more generalized version of the tests.
Added occupied and board display features

21.12.2026 - anil
Added chess piece class, with enums because it’s the more appropriate option for hard-coded strings instead of using inside of class.

22.12.2026 - mattia
IDEAS for improving/refactoring the chess game logic include:
- COMMON METHODS ACROSS PIECES (to be evaluated after finishing all 6 pieces implementation), for example:
    - protected boolean isInsideBoard(Board board, int row, int col)
    - protected boolean isFriendlyPiece(Piece piece)
    - protected boolean isOpponentPiece(Piece piece)
- PROPERTY-BASED TESTING: Implement property-based testing for the current getPossibleMoves method, which seems particularly useful for ensuring the correctness of the move generation logic. This was implemented in a separate test module, while retaining all the existing example-based unit tests.

25.12.2026 - anil
Refactored directions, shifted from instantiation at every method to static variable
Refactored Pawn.java, the logic shifted to exiting immediately when the move is out/blocked, instead of wrapping the rest of methods inside if blocks.

26.12.2026 - mattia
Introduced a small abstract `SlidingPiece` class to centralise the movement algorithm shared by Rook, Bishop and Queen. This reduces code duplication and improves maintainability while preserving the specific movement directions defined by each concrete piece. No additional tests were necessary, as the existing unit tests for the three concrete pieces and the property-based movement tests already cover the shared behaviour and continue to pass after the refactoring.

01.01.2027 - mattia
- Performed mutation testing with PIT, achieving 97% mutation coverage. Added Pawn attack-detection tests to eliminate a surviving mutant, while retaining the King and Knight survivors as equivalent mutants, since their mutations do not change the set of possible moves.
- Separated `getPossibleMoves()` from `canAttack()` because they represent different concepts: a piece cannot move onto a square occupied by one of its own pieces, but it still attacks that square. Pawns also have different movement and attack rules: they move forward but attack diagonally, even when the diagonal squares are empty. Each piece therefore implements its own attack behaviour, while Rook, Bishop and Queen share directional traversal through `SlidingPiece` to avoid duplicating movement logic. This allows `AttackDetector` to determine whether a square is attacked by relying on each piece's attack behaviour, without reproducing the movement rules. We also separate the responsibilities involved in processing a move: `Game` coordinates the operation and manages the turn, `MoveValidator` checks whether the move is legal and whether it leaves the player's King in check, `AttackDetector` handles attack detection, and `MoveExecutor` applies the move to a board. The validator evaluates hypothetical moves on a copy of the board, keeping the actual game state unchanged until a move has been validated; accordingly, the validation and rollback logic previously in `Game`, together with its dedicated tests, has been moved into the new validator module and its tests.

02.01.2027 - mattia
- Introduced `GameState` to centralise the information that defines the current state of a chess match: the board, the current player's turn and the chronological move history. `Game` remains responsible for coordinating the game flow, while `MoveValidator` and `MoveExecutor` operate on `GameState` rather than receiving isolated pieces of match information. Validation uses an independent copy of the complete state, ensuring that hypothetical move execution cannot alter the actual game. This provides the foundation for implementing rules that depend on previous moves, starting with castling and en passant, while also supporting future features such as match history and saved-game snapshots.
- `MoveValidator` is being refactored into an orchestrator to avoid accumulating the implementation of every chess rule in a single class. Its responsibility is to check the moving piece and current turn, identify the requested move and delegate validation to specialised components. `PromotionValidator`, `CastlingValidator`, `EnPassantValidator` and `KingSafetyValidator` respectively handle promotion rules, castling restrictions, en passant eligibility and King safety. `MoveExecutor` remains responsible for executing validated moves, including the effects of special moves. Ordinary movement validation remains in `MoveValidator` because its logic is straightforward and does not currently justify another abstraction.