package pub.mctubbys.blocks.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardTest {
    private fun piece(id: String) = PieceCatalog.byId(id)!!

    @Test
    fun `catalog shapes parse with expected sizes`() {
        assertEquals(5, piece("bar5h").width)
        assertEquals(1, piece("bar5h").height)
        assertEquals(9, piece("square3").cells.size)
        assertEquals(5, piece("corner1").cells.size)
        assertEquals(PieceCatalog.all.size, PieceCatalog.all.map { it.id }.toSet().size)
    }

    @Test
    fun `piece cannot overlap or leave the board`() {
        val board = Board().place(piece("single"), 0, 0, 1)
        assertFalse(board.fits(piece("bar2h"), 0, 0))
        assertTrue(board.fits(piece("bar2h"), 0, 1))
        assertFalse(board.fits(piece("bar2h"), 0, 7))
        assertFalse(board.fits(piece("bar2v"), 7, 3))
        assertFalse(board.fits(piece("single"), -1, 0))
    }

    @Test
    fun `row and column completed together clear together`() {
        val board = Board.of(
            "1111111.",
            ".......1",
            ".......1",
            ".......1",
            ".......1",
            ".......1",
            ".......1",
            ".......1",
        ).place(piece("single"), 0, 7, 2)
        val lines = board.completedLines()
        assertEquals(listOf(0), lines.rows)
        assertEquals(listOf(7), lines.cols)
        assertEquals(15, lines.cells().size)
        assertTrue(board.clear(lines).isEmpty())
    }

    @Test
    fun `fitsAnywhere finds the only gap`() {
        val board = Board.of(*Array(8) { "1111111." })
        assertTrue(board.fitsAnywhere(piece("bar5v")))
        assertFalse(board.fitsAnywhere(piece("bar2h")))
    }
}
