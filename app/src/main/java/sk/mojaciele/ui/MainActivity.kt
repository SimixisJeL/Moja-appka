package sk.mojaciele.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import sk.mojaciele.ui.screens.GoalsScreen
import sk.mojaciele.ui.theme.Background
import sk.mojaciele.ui.theme.MojeCieleTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MojeCieleTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Background,
                ) {
                    val vm: GoalsViewModel = viewModel()
                    GoalsScreen(viewModel = vm)
                }
            }
        }
    }
}
