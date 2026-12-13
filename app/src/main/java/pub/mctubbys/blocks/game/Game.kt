package pub.mctubbys.blocks.game

import kotlin.random.Random

/** One Piece in the Tray, with the colour it will have on the Board. */
data class TrayPiece(val piece: Piece, val color: Int)

data class GameState(
    val board: Board,
    /** Always three slots; a placed Piece leaves its slot null until the next Deal. */
    val tray: List<TrayPiece?>,
    val score: Int,
    val streak: Int,
    /** Consecutive Placements without a Clear. */
    val misses: Int,
    val over: Boolean,
)

data class PlacementResult(
    val state: GameState,
    val lines: Lines,
    /** Colours of the Cells removed by the Clear, for animating them away. */
    val cleared: Map<Cell, Int>,
    val points: Int,
    val perfectClear: Boolean,
)

object Rules {
    const val CELL_POINTS = 1
    const val LINE_POINTS = 10
    const val PERFECT_CLEAR_POINTS = 300
    const val STREAK_BREAK = 3
    const val COLORS = 7
    private const val DEAL_ATTEMPTS = 50

    fun newGame(random: Random = Random): GameState {
        val board = Board()
        return GameState(board, deal(board, random), score = 0, streak = 0, misses = 0, over = false)
    }

    /** Three weighted-random Pieces, at least one of which fits [board]. */
    fun deal(board: Board, random: Random = Random): List<TrayPiece> {
        repeat(DEAL_ATTEMPTS) {
            val tray = List(3) { TrayPiece(pick(random), random.nextInt(1, COLORS + 1)) }
            if (tray.any { board.fitsAnywhere(it.piece) }) return tray
        }
        // A Board always has an empty Cell (a full Board would have cleared), so a single fits.
        val tray = List(3) { TrayPiece(pick(random), random.nextInt(1, COLORS + 1)) }
        return listOf(tray[0].copy(piece = PieceCatalog.single)) + tray.drop(1)
    }

    private fun pick(random: Random): Piece {
        var roll = random.nextInt(PieceCatalog.all.sumOf { it.weight })
        for (piece in PieceCatalog.all) {
            roll -= piece.weight
            if (roll < 0) return piece
        }
        error("unreachable")
    }

    fun clearPoints(lines: Int, streak: Int): Int = LINE_POINTS * lines * lines * streak

    /** Places Tray slot [slot] with its top-left at [row],[col]; null if not allowed. */
    fun place(state: GameState, slot: Int, row: Int, col: Int, random: Random = Random): PlacementResult? {
        if (state.over) return null
        val tp = state.tray.getOrNull(slot) ?: return null
        if (!state.board.fits(tp.piece, row, col)) return null

        val placed = state.board.place(tp.piece, row, col, tp.color)
        val lines = placed.completedLines()
        val cleared = lines.cells().associateWith { (r, c) -> placed[r, c] }
        val board = placed.clear(lines)

        var points = tp.piece.cells.size * CELL_POINTS
        var streak = state.streak
        var misses = state.misses
        val perfect = lines.count > 0 && board.isEmpty()
        if (lines.count > 0) {
            streak += 1
            misses = 0
            points += clearPoints(lines.count, streak)
            if (perfect) points += PERFECT_CLEAR_POINTS
        } else {
            misses += 1
            if (misses >= STREAK_BREAK) streak = 0
        }

        var tray = state.tray.toMutableList<TrayPiece?>().also { it[slot] = null }.toList()
        if (tray.all { it == null }) tray = deal(board, random)
        val over = tray.filterNotNull().none { board.fitsAnywhere(it.piece) }

        val next = GameState(board, tray, state.score + points, streak, misses, over)
        return PlacementResult(next, lines, cleared, points, perfect)
    }
}
