package pub.mctubbys.blocks.ui

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pub.mctubbys.blocks.game.Board
import pub.mctubbys.blocks.game.Cell
import pub.mctubbys.blocks.game.Piece
import pub.mctubbys.blocks.game.TrayPiece
import kotlin.math.roundToInt

/** How far, in board cells, a dragged Piece floats above the finger. */
private const val LIFT_CELLS = 1.2f

/** Tray cells are this fraction of a board cell. */
private const val TRAY_SCALE = 0.55f

private data class Drag(val slot: Int, val pointer: Offset)

/** Where a dragged Piece would land. */
private data class Preview(val piece: Piece, val color: Int, val at: Cell)

@Composable
fun GameScreen(vm: GameViewModel) {
    val state = vm.state
    val view = LocalView.current
    var boardBounds by remember { mutableStateOf(Rect.Zero) }
    val slotBounds = remember { Array(3) { mutableStateOf(Rect.Zero) } }
    var drag by remember { mutableStateOf<Drag?>(null) }
    var confirmRestart by remember { mutableStateOf(false) }

    // Read through state so the long-lived drag handlers always see the current layout.
    fun cellSize() = boardBounds.width / Board.SIZE

    fun floatingTopLeft(d: Drag, piece: Piece): Offset {
        val cell = cellSize()
        return Offset(
        d.pointer.x - piece.width * cell / 2,
            d.pointer.y - piece.height * cell - LIFT_CELLS * cell,
        )
    }

    fun previewFor(d: Drag?): Preview? {
        val tp = d?.let { vm.state.tray[it.slot] } ?: return null
        val cell = cellSize()
        if (cell <= 0f) return null
        val tl = floatingTopLeft(d, tp.piece)
        val at = Cell(
            ((tl.y - boardBounds.top) / cell).roundToInt(),
            ((tl.x - boardBounds.left) / cell).roundToInt(),
        )
        return if (vm.state.board.fits(tp.piece, at.row, at.col)) Preview(tp.piece, tp.color, at) else null
    }

    val preview = previewFor(drag)
    val cell = cellSize()

    Box(Modifier.fillMaxSize().background(Background)) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TopBar(
                score = state.score,
                highScore = vm.highScore,
                streak = state.streak,
                onRestart = { if (state.over) vm.newGame() else confirmRestart = true },
            )
            Spacer(Modifier.weight(1f))
            BoardView(
                board = state.board,
                preview = preview,
                clear = vm.lastClear,
                onCellsPositioned = { boardBounds = it },
                modifier = Modifier.fillMaxWidth().aspectRatio(1f),
            )
            Spacer(Modifier.weight(1f))
            Row(Modifier.fillMaxWidth().height(140.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                for (slot in 0 until 3) {
                    val tp = state.tray[slot]
                    TraySlot(
                        tp = tp,
                        hidden = drag?.slot == slot,
                        cell = cell * TRAY_SCALE,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .onGloballyPositioned { slotBounds[slot].value = it.boundsInRoot() }
                            .pointerInput(slot, tp) {
                                if (tp == null) return@pointerInput
                                detectDragGestures(
                                    onDragStart = { drag = Drag(slot, slotBounds[slot].value.topLeft + it) },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        drag = Drag(slot, slotBounds[slot].value.topLeft + change.position)
                                    },
                                    onDragEnd = {
                                        val p = previewFor(drag)
                                        drag = null
                                        if (p != null) {
                                            val result = vm.place(slot, p.at.row, p.at.col)
                                            if (result != null) haptics(view, result.lines.count > 0, vm.state.over)
                                        }
                                    },
                                    onDragCancel = { drag = null },
                                )
                            },
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }

        // The dragged Piece, drawn at board size above the finger.
        val d = drag
        val dragged = d?.let { state.tray[it.slot] }
        if (d != null && dragged != null && cell > 0f) {
            Canvas(Modifier.fillMaxSize()) {
                drawPiece(dragged.piece, floatingTopLeft(d, dragged.piece), cell, BlockColors[dragged.color])
            }
        }

        if (state.over) {
            GameOverOverlay(score = state.score, newHighScore = vm.newHighScore, onPlayAgain = vm::newGame)
        }
    }

    if (confirmRestart) {
        AlertDialog(
            onDismissRequest = { confirmRestart = false },
            title = { Text("Start a new game?") },
            text = { Text("This game will be abandoned and its score won't count.") },
            confirmButton = {
                TextButton(onClick = { confirmRestart = false; vm.newGame() }) { Text("New game") }
            },
            dismissButton = {
                TextButton(onClick = { confirmRestart = false }) { Text("Keep playing") }
            },
        )
    }
}

private fun haptics(view: View, cleared: Boolean, over: Boolean) {
    val r = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
    val effect = when {
        over -> if (r) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS
        cleared -> if (r) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.LONG_PRESS
        else -> HapticFeedbackConstants.CONTEXT_CLICK
    }
    view.performHapticFeedback(effect)
}

@Composable
private fun TopBar(score: Int, highScore: Int, streak: Int, onRestart: () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(top = 8.dp)) {
        Column(Modifier.align(Alignment.CenterStart)) {
            Text("BEST", color = TextDim, fontSize = 12.sp)
            Text("$highScore", color = Color(0xFFF2C94C), fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$score", color = Color.White, fontSize = 44.sp, fontWeight = FontWeight.Bold)
            Text(if (streak >= 2) "Streak ×$streak" else "", color = Color(0xFF56CCF2), fontSize = 14.sp)
        }
        TextButton(onClick = onRestart, modifier = Modifier.align(Alignment.CenterEnd)) {
            Text("New", color = TextDim)
        }
    }
}

@Composable
private fun BoardView(
    board: Board,
    preview: Preview?,
    clear: ClearEvent?,
    onCellsPositioned: (Rect) -> Unit,
    modifier: Modifier,
) {
    val progress = remember { Animatable(1f) }
    LaunchedEffect(clear?.id) {
        if (clear != null) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(320))
        }
    }

    // Lines the Preview would complete light up in the dragged Piece's colour.
    val previewBoard = preview?.let { board.place(it.piece, it.at.row, it.at.col, it.color) }
    val highlight = previewBoard?.completedLines()?.cells().orEmpty()

    Canvas(
        modifier
            .clip(RoundedCornerShape(8.dp))
            .background(BoardBackground)
            .padding(4.dp)
            .onGloballyPositioned { onCellsPositioned(it.boundsInRoot()) },
    ) {
        val cell = size.width / Board.SIZE
        for (r in 0 until Board.SIZE) for (c in 0 until Board.SIZE) {
            val tl = Offset(c * cell, r * cell)
            val value = board[r, c]
            when {
                Cell(r, c) in highlight -> drawBlock(tl, cell, BlockColors[preview!!.color])
                value != 0 -> drawBlock(tl, cell, BlockColors[value])
                previewBoard != null && previewBoard[r, c] != 0 ->
                    drawBlock(tl, cell, BlockColors[preview.color], alpha = 0.35f)
                else -> drawRect(
                    EmptyCell,
                    Offset(tl.x + cell * 0.04f, tl.y + cell * 0.04f),
                    androidx.compose.ui.geometry.Size(cell * 0.92f, cell * 0.92f),
                )
            }
        }

        // Cleared blocks shrink and fade away.
        val t = progress.value
        if (clear != null && t < 1f) {
            clear.cells.forEach { (pos, color) ->
                val s = cell * (1f - t)
                val tl = Offset(pos.col * cell + (cell - s) / 2, pos.row * cell + (cell - s) / 2)
                drawBlock(tl, s, lerpWhite(BlockColors[color], 1f - t), alpha = 1f - t * t)
            }
        }
    }
}

private fun lerpWhite(c: Color, amount: Float) = androidx.compose.ui.graphics.lerp(c, Color.White, amount * 0.4f)

@Composable
private fun TraySlot(tp: TrayPiece?, hidden: Boolean, cell: Float, modifier: Modifier) {
    Canvas(modifier) {
        if (tp == null || hidden || cell <= 0f) return@Canvas
        val w = tp.piece.width * cell
        val h = tp.piece.height * cell
        drawPiece(tp.piece, Offset((size.width - w) / 2, (size.height - h) / 2), cell, BlockColors[tp.color])
    }
}

@Composable
private fun GameOverOverlay(score: Int, newHighScore: Boolean, onPlayAgain: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            // Swallow touches so the board and tray underneath are inert.
            .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent() } },
        contentAlignment = Alignment.Center,
    ) {
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(
                Modifier.padding(horizontal = 40.dp, vertical = 28.dp).width(220.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Game Over", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Text("$score", fontSize = 44.sp, fontWeight = FontWeight.Bold)
                if (newHighScore) {
                    Text("New High Score!", color = Color(0xFFF2C94C), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(20.dp))
                Button(onClick = onPlayAgain) { Text("Play Again") }
            }
        }
    }
}
