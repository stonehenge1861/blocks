package pub.mctubbys.blocks.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Background = Color(0xFF1B2545)
val BoardBackground = Color(0xFF111934)
val EmptyCell = Color(0xFF222D52)
val TextDim = Color(0xFF9AA6CC)

/** Piece colours, indexed by colour number 1..7 (index 0 unused). */
val BlockColors = listOf(
    Color.Transparent,
    Color(0xFFE5484D),
    Color(0xFFF2994A),
    Color(0xFFF2C94C),
    Color(0xFF6FCF97),
    Color(0xFF56CCF2),
    Color(0xFF2F80ED),
    Color(0xFF9B51E0),
)

@Composable
fun BlocksTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF56CCF2),
            background = Background,
            surface = Color(0xFF26325C),
            onSurface = Color.White,
        ),
        content = content,
    )
}
