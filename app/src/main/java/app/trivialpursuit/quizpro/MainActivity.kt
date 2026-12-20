package app.trivialpursuit.quizpro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import app.trivialpursuit.quizpro.ui.TriviaAppScreen
import app.trivialpursuit.quizpro.ui.theme.TrivialPursuitTheme
import app.trivialpursuit.quizpro.viewmodel.TriviaViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: TriviaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            TrivialPursuitTheme {
                TriviaAppScreen(viewModel = viewModel)
            }
        }
    }
}
