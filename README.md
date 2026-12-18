# Chess in Java

A provisional Java implementation of the classic two-player chess game.

The project aims to implement the standard rules of chess, including piece movement, captures, check, checkmate, castling, en passant, and pawn promotion. For a general reference to the rules, see [Chess — Wikipedia](https://en.wikipedia.org/wiki/Chess).

## Status

Work in progress for a university final project.

## Requirements

- Java
- IntelliJ IDEA (recommended)

## Running

Instructions will be added once the project structure is finalized.

## Objectives

### Phase 1: Board & Setup

#### Board Specifications
- [DONE] Board is represented as 8x8 matrix.
- [DONE] Each square is accessible through standard chess notation (like "A8" or "E4") as input and converting them into matrix indices:
  - [DONE] Files: Vertical columns on the board, labeled from a to h.
  - [DONE] Ranks: Horizontal rows on the board, labeled from 1 to 8
- [DONE] The board can be displayed visually in a readable 8x8 layout with rank and file labels.
- [DONE] Squares clearly distinguish between being empty and occupied.
- The board can be initialized to the standard starting layout with all 32 pieces in their correct positions (after the formalization of the pieces).

### Phase 2: Pieces & Movement
- Pieces can be placed on and removed from specific coordinates, with distinct visual representations (names/symbols) for type and color.
- Abstract "Piece" concept defining shared attributes such as color and position.
- Specific piece types (Pawn, Rook, Knight, Bishop, Queen, King) define their own valid movement patterns.
- Movement respects board boundaries and distinguishes between empty squares, friendly pieces, and opponent pieces (captures).
- Sliding pieces (Rook, Bishop, Queen) cannot jump over other pieces blocking their path.

## Tests (If you are working on some Phase, please add the tests here.)
- ~~Chess board must have 8 rows.~~
- ~~Chess board must have 8 columns.~~
- ~~The "A7" will correspond to the [1,0] indices of the matrix.~~
- ~~The "B8" will correspond to the [0,1] indices of the matrix.~~
- ~~The "D3" will correspond to the [5,3] indices of the matrix.~~
- ~~The "E6" will correspond to the [2,4] indices of the matrix.~~
- ~~The "C1" will correspond to the [7,2] indices of the matrix.~~
- ~~The "G7" will correspond to the [1,6] indices of the matrix.~~
- ~~The "I8" will fail, return an error.~~
- ~~The "A9" will fail, return an error.~~
- ~~The empty board is displayable as with empty cells and rank/file labels.~~
- ~~By default, all the empty board should be empty (demonstrated as dots).~~
- ~~After running a method (e.g. E6.occupied()), the visual board should return E6 is occupied (by a notation X).~~
- ~~After running a method (e.g. E6.empty()), the visual board should return E6 is empty (again, by a notation dot).~~