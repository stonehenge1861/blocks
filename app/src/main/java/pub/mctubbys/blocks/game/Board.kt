package pub.mctubbys.blocks.game

/** The 8×8 grid. Each Cell holds 0 when empty, otherwise a colour index from 1. */
class Board(private val cells: IntArray = IntArray(SIZE * SIZE)) {

    init {
        require(cells.size == SIZE * SIZE)
    }

    operator fun get(row: Int, col: Int): Int = cells[row * SIZE + col]

    fun isEmpty(): Boolean = cells.all { it == 0 }

    fun fits(piece: Piece, row: Int, col: Int): Boolean = piece.cells.all { (r, c) ->
        val rr = row + r
        val cc = col + c
        rr in 0 until SIZE && cc in 0 until SIZE && this[rr, cc] == 0
    }

    fun fitsAnywhere(piece: Piece): Boolean =
        (0..SIZE - piece.height).any { r -> (0..SIZE - piece.width).any { c -> fits(piece, r, c) } }

    fun place(piece: Piece, row: Int, col: Int, color: Int): Board {
        require(fits(piece, row, col)) { "$piece does not fit at $row,$col" }
        val next = cells.copyOf()
        piece.cells.forEach { (r, c) -> next[(row + r) * SIZE + col + c] = color }
        return Board(next)
    }

    fun completedLines(): Lines = Lines(
        rows = (0 until SIZE).filter { r -> (0 until SIZE).all { c -> this[r, c] != 0 } },
        cols = (0 until SIZE).filter { c -> (0 until SIZE).all { r -> this[r, c] != 0 } },
    )

    fun clear(lines: Lines): Board {
        val next = cells.copyOf()
        lines.cells().forEach { (r, c) -> next[r * SIZE + c] = 0 }
        return Board(next)
    }

    fun encode(): String = cells.joinToString("")

    override fun equals(other: Any?) = other is Board && cells.contentEquals(other.cells)
    override fun hashCode() = cells.contentHashCode()

    companion object {
        const val SIZE = 8

        fun decode(s: String): Board? {
            if (s.length != SIZE * SIZE || !s.all { it.isDigit() }) return null
            return Board(IntArray(SIZE * SIZE) { s[it].digitToInt() })
        }

        /** Builds a Board from rows of '.' (empty) and digits (colour). Handy for tests. */
        fun of(vararg rows: String): Board =
            Board(IntArray(SIZE * SIZE) { i -> rows[i / SIZE][i % SIZE].let { if (it == '.') 0 else it.digitToInt() } })
    }
}

data class Lines(val rows: List<Int>, val cols: List<Int>) {
    val count get() = rows.size + cols.size

    fun cells(): Set<Cell> =
        rows.flatMap { r -> (0 until Board.SIZE).map { Cell(r, it) } }.toSet() +
            cols.flatMap { c -> (0 until Board.SIZE).map { Cell(it, c) } }
}
