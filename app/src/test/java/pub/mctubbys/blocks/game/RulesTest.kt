package pub.mctubbys.blocks.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class RulesTest {
    private fun tp(id: String) = TrayPiece(PieceCatalog.byId(id)!!, 1)

    private fun state(board: Board, vararg tray: String?, streak: Int = 0, misses: Int = 0) =
        GameState(board, tray.map { it?.let(::tp) }, score = 0, streak = streak, misses = misses, over = false)

    /** Row 0 missing only its last cell. */
    private val almostRow = Board.of(
        "1111111.", "........", "........", "........",
        "........", "........", "........", "........",
    )

    @Test
    fun `placement scores one point per cell`() {
        val r = Rules.place(state(Board(), "square2", "single", "single"), 0, 3, 3)!!
        assertEquals(4, r.points)
        assertEquals(4, r.state.score)
        assertNull(r.state.tray[0])
    }

    @Test
    fun `illegal placements are rejected`() {
        val s = state(almostRow, "bar2h", "single", null)
        assertNull(Rules.place(s, 0, 0, 0))      // overlaps
        assertNull(Rules.place(s, 2, 4, 4))      // empty slot
        assertNull(Rules.place(s.copy(over = true), 1, 4, 4))
    }

    @Test
    fun `clear points grow with the square of lines cleared`() {
        assertEquals(10, Rules.clearPoints(1, 1))
        assertEquals(40, Rules.clearPoints(2, 1))
        assertEquals(90, Rules.clearPoints(3, 1))
        assertEquals(80, Rules.clearPoints(2, 2))
    }

    @Test
    fun `clearing a line starts a streak`() {
        val board = almostRow.place(PieceCatalog.single, 5, 5, 3)
        val r = Rules.place(state(board, "single", "single", "single"), 0, 0, 7)!!
        assertEquals(listOf(0), r.lines.rows)
        assertEquals(1 + 10, r.points)
        assertEquals(1, r.state.streak)
        assertFalse(r.perfectClear)
    }

    @Test
    fun `streak multiplies clear points`() {
        val board = almostRow.place(PieceCatalog.single, 5, 5, 3)
        val r = Rules.place(state(board, "single", "single", "single", streak = 2), 0, 0, 7)!!
        assertEquals(3, r.state.streak)
        assertEquals(1 + 10 * 3, r.points)
    }

    @Test
    fun `streak survives two misses and breaks on the third`() {
        var s = state(Board(), "single", "single", "single", streak = 4)
        s = Rules.place(s, 0, 0, 0)!!.state
        s = Rules.place(s, 1, 2, 2)!!.state
        assertEquals(4, s.streak)
        assertEquals(2, s.misses)
        s = Rules.place(s, 2, 4, 4)!!.state
        assertEquals(0, s.streak)
    }

    @Test
    fun `a clear resets the miss count`() {
        val board = almostRow.place(PieceCatalog.single, 5, 5, 3)
        val r = Rules.place(state(board, "single", "single", "single", streak = 1, misses = 2), 0, 0, 7)!!
        assertEquals(0, r.state.misses)
        assertEquals(2, r.state.streak)
    }

    @Test
    fun `perfect clear earns the bonus`() {
        val r = Rules.place(state(almostRow, "single", "single", "single"), 0, 0, 7)!!
        assertTrue(r.perfectClear)
        assertEquals(1 + 10 + Rules.PERFECT_CLEAR_POINTS, r.points)
        assertTrue(r.state.board.isEmpty())
    }

    @Test
    fun `placing the last tray piece deals a new tray`() {
        val r = Rules.place(state(Board(), "single", null, null), 0, 0, 0)!!
        assertEquals(3, r.state.tray.filterNotNull().size)
    }

    @Test
    fun `game over when no remaining piece fits`() {
        // Checkerboard-ish: only isolated single holes remain.
        val board = Board.of(
            "1.1.1.1.", ".1.1.1.1", "1.1.1.1.", ".1.1.1.1",
            "1.1.1.1.", ".1.1.1.1", "1.1.1.1.", ".1.1.1.1",
        )
        val r = Rules.place(state(board, "single", "bar2h", "square2"), 0, 0, 1)!!
        assertTrue(r.state.over)
    }

    @Test
    fun `not over while some remaining piece fits`() {
        val r = Rules.place(state(Board(), "single", "bar5h", null), 0, 0, 0)!!
        assertFalse(r.state.over)
    }

    @Test
    fun `every deal has a piece that fits even on a cramped board`() {
        val board = Board.of(
            "1.1.1.1.", ".1.1.1.1", "1.1.1.1.", ".1.1.1.1",
            "1.1.1.1.", ".1.1.1.1", "1.1.1.1.", ".1.1.1.1",
        )
        repeat(200) { seed ->
            val tray = Rules.deal(board, Random(seed))
            assertEquals(3, tray.size)
            assertTrue(tray.any { board.fitsAnywhere(it.piece) })
        }
    }

    @Test
    fun `save format round-trips`() {
        val s = Rules.place(Rules.newGame(Random(1)), 0, 0, 0, Random(1))
            ?: Rules.place(Rules.newGame(Random(1)), 1, 0, 0, Random(1))!!
        val original = s.state.copy(score = 1234, streak = 3, misses = 1)
        assertEquals(original, GameCodec.decode(GameCodec.encode(original)))
        assertNull(GameCodec.decode("garbage"))
        assertNull(GameCodec.decode(GameCodec.encode(original).replace(original.tray.filterNotNull().first().piece.id + ":", "nope:")))
    }
}
