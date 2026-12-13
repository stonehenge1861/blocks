package pub.mctubbys.blocks.ui

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import pub.mctubbys.blocks.game.Cell
import pub.mctubbys.blocks.game.GameCodec
import pub.mctubbys.blocks.game.GameState
import pub.mctubbys.blocks.game.PlacementResult
import pub.mctubbys.blocks.game.Rules

/** A Clear to animate; [id] changes for every Clear so repeats re-trigger. */
data class ClearEvent(val id: Long, val cells: Map<Cell, Int>)

class GameViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("blocks", Context.MODE_PRIVATE)

    var state by mutableStateOf(prefs.getString(KEY_GAME, null)?.let(GameCodec::decode) ?: Rules.newGame())
        private set
    var highScore by mutableIntStateOf(prefs.getInt(KEY_HIGH, 0))
        private set
    /** Whether the finished Game set a new High Score. */
    var newHighScore by mutableStateOf(prefs.getBoolean(KEY_NEW_HIGH, false))
        private set
    var lastClear by mutableStateOf<ClearEvent?>(null)
        private set
    private var clears = 0L

    fun place(slot: Int, row: Int, col: Int): PlacementResult? {
        val result = Rules.place(state, slot, row, col) ?: return null
        state = result.state
        if (result.cleared.isNotEmpty()) lastClear = ClearEvent(++clears, result.cleared)
        if (state.over && state.score > highScore) {
            highScore = state.score
            newHighScore = true
        }
        save()
        return result
    }

    /** Starts over; an unfinished Game becomes an Abandoned Game and its score is dropped. */
    fun newGame() {
        state = Rules.newGame()
        newHighScore = false
        lastClear = null
        save()
    }

    private fun save() = prefs.edit()
        .putString(KEY_GAME, GameCodec.encode(state))
        .putInt(KEY_HIGH, highScore)
        .putBoolean(KEY_NEW_HIGH, newHighScore)
        .apply()

    private companion object {
        const val KEY_GAME = "game"
        const val KEY_HIGH = "highScore"
        const val KEY_NEW_HIGH = "newHighScore"
    }
}
