package pub.mctubbys.blocks.game

/** A position on the Board, or an offset within a Piece. */
data class Cell(val row: Int, val col: Int)

/** A fixed shape. Pieces never rotate; each orientation is its own Piece. */
class Piece(val id: String, val cells: List<Cell>, val weight: Int) {
    val height = cells.maxOf { it.row } + 1
    val width = cells.maxOf { it.col } + 1

    override fun toString() = id
}

object PieceCatalog {
    // id, relative frequency, shape ('#' filled, '.' empty, '/' new row).
    private val table = listOf(
        Triple("single", 1, "#"),
        Triple("bar2h", 3, "##"),
        Triple("bar2v", 3, "#/#"),
        Triple("bar3h", 4, "###"),
        Triple("bar3v", 4, "#/#/#"),
        Triple("bar4h", 4, "####"),
        Triple("bar4v", 4, "#/#/#/#"),
        Triple("bar5h", 3, "#####"),
        Triple("bar5v", 3, "#/#/#/#/#"),
        Triple("square2", 4, "##/##"),
        Triple("square3", 2, "###/###/###"),
        Triple("rect2x3", 3, "###/###"),
        Triple("rect3x2", 3, "##/##/##"),
        Triple("smallL1", 3, "#./##"),
        Triple("smallL2", 3, ".#/##"),
        Triple("smallL3", 3, "##/#."),
        Triple("smallL4", 3, "##/.#"),
        Triple("L1", 2, "#./#./##"),
        Triple("L2", 2, ".#/.#/##"),
        Triple("L3", 2, "##/#./#."),
        Triple("L4", 2, "##/.#/.#"),
        Triple("L5", 2, "###/#.."),
        Triple("L6", 2, "###/..#"),
        Triple("L7", 2, "#../###"),
        Triple("L8", 2, "..#/###"),
        Triple("T1", 2, "###/.#."),
        Triple("T2", 2, ".#./###"),
        Triple("T3", 2, "#./##/#."),
        Triple("T4", 2, ".#/##/.#"),
        Triple("S1", 2, ".##/##."),
        Triple("S2", 2, "##./.##"),
        Triple("S3", 2, "#./##/.#"),
        Triple("S4", 2, ".#/##/#."),
        Triple("corner1", 2, "###/#../#.."),
        Triple("corner2", 2, "###/..#/..#"),
        Triple("corner3", 2, "#../#../###"),
        Triple("corner4", 2, "..#/..#/###"),
    )

    val all: List<Piece> = table.map { (id, weight, shape) ->
        val cells = shape.split('/').flatMapIndexed { r, line ->
            line.mapIndexedNotNull { c, ch -> if (ch == '#') Cell(r, c) else null }
        }
        Piece(id, cells, weight)
    }

    val single: Piece = byId("single")!!

    fun byId(id: String): Piece? = all.firstOrNull { it.id == id }
}
