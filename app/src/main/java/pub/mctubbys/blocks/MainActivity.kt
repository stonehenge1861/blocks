package pub.mctubbys.blocks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import pub.mctubbys.blocks.ui.BlocksTheme
import pub.mctubbys.blocks.ui.GameScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BlocksTheme {
                GameScreen(viewModel())
            }
        }
    }
}
