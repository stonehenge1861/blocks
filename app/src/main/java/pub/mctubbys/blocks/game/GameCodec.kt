package pub.mctubbys.blocks.game

/** Saves a Game in progress as a single string. */
object GameCodec {
    private const val VERSION = "1"

    fun encode(s: GameState): String = listOf(
        VERSION,
        s.score,
        s.streak,
        s.misses,
        if (s.over) 1 else 0,
        s.board.encode(),
        s.tray.joinToString(",") { it?.let { "${it.piece.id}:${it.color}" } ?: "-" },
    ).joinToString(";")

    /** Null for anything unreadable, so the caller can fall back to a new Game. */
    fun decode(text: String): GameState? = runCatching {
        val p = text.split(";")
        if (p.size != 7 || p[0] != VERSION) return null
        val board = Board.decode(p[5]) ?: return null
        val tray = p[6].split(",").map { slot ->
            if (slot == "-") null
            else {
                val (id, color) = slot.split(":")
                TrayPiece(PieceCatalog.byId(id) ?: return null, color.toInt())
            }
        }
        if (tray.size != 3) return null
        GameState(board, tray, p[1].toInt(), p[2].toInt(), p[3].toInt(), p[4] == "1")
    }.getOrNull()
}
