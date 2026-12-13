package pub.mctubbys.blocks.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import pub.mctubbys.blocks.game.Piece

/** One flat, slightly bevelled block filling the [size]×[size] square at [topLeft]. */
fun DrawScope.drawBlock(topLeft: Offset, size: Float, color: Color, alpha: Float = 1f) {
    val inset = size * 0.04f
    val x = topLeft.x + inset
    val y = topLeft.y + inset
    val s = size - inset * 2
    val b = s * 0.13f
    drawRect(color, Offset(x, y), Size(s, s), alpha)
    fun quad(vararg p: Float, c: Color) = drawPath(
        Path().apply {
            moveTo(p[0], p[1]); lineTo(p[2], p[3]); lineTo(p[4], p[5]); lineTo(p[6], p[7]); close()
        },
        c, alpha,
    )
    quad(x, y, x + s, y, x + s - b, y + b, x + b, y + b, c = lerp(color, Color.White, 0.35f))
    quad(x, y, x + b, y + b, x + b, y + s - b, x, y + s, c = lerp(color, Color.White, 0.18f))
    quad(x, y + s, x + b, y + s - b, x + s - b, y + s - b, x + s, y + s, c = lerp(color, Color.Black, 0.3f))
    quad(x + s, y, x + s, y + s, x + s - b, y + s - b, x + s - b, y + b, c = lerp(color, Color.Black, 0.18f))
}

fun DrawScope.drawPiece(piece: Piece, topLeft: Offset, cell: Float, color: Color, alpha: Float = 1f) {
    piece.cells.forEach { (r, c) ->
        drawBlock(Offset(topLeft.x + c * cell, topLeft.y + r * cell), cell, color, alpha)
    }
}
