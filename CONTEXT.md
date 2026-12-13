# Blocks

An ad-free, single-player 8×8 block-placement puzzle for Android.

## Language

**Board**:
The 8×8 grid of cells on which Pieces are placed.
_Avoid_: Grid, field, playfield

**Cell**:
One square of the Board; either empty or filled.
_Avoid_: Square, tile

**Piece**:
A fixed shape of filled cells offered to the player. Pieces never rotate; each orientation is a distinct Piece.
_Avoid_: Block, shape, tetromino

**Tray**:
The set of three Pieces currently offered. A new Tray is dealt only once all three have been placed.
_Avoid_: Hand, queue, rack

**Placement**:
Putting one Piece from the Tray onto empty Cells of the Board.
_Avoid_: Drop, move

**Line**:
A full row or full column of the Board.

**Clear**:
The removal of every completed Line after a Placement. Rows and columns completed by the same Placement clear together.
_Avoid_: Blast, pop, break

**Deal**:
Producing a fresh Tray of three randomly chosen Pieces, at least one of which fits on the Board at the moment of dealing.
_Avoid_: Spawn, refill

**Preview**:
The faint outline of where a dragged Piece would land, together with the highlight of any Lines it would complete.
_Avoid_: Ghost, shadow

**Streak**:
The count of Clear-producing Placements since the Streak last broke. It breaks after three consecutive Placements with no Clear, and it multiplies the points a Clear earns.
_Avoid_: Combo, chain

**Perfect Clear**:
A Clear that leaves the Board entirely empty, earning a flat bonus.
_Avoid_: All clear, board wipe

**Game Over**:
The state reached when no Piece remaining in the Tray fits anywhere on the Board.

**Game**:
One play-through from an empty Board to Game Over. A Game in progress survives the app being closed.
_Avoid_: Run, session, round

**Abandoned Game**:
A Game the player restarts before Game Over. Its score never counts toward the High Score.

**High Score**:
The best final score across all Games that reached Game Over.
