package com.mamr.utngrunner.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mamr.utngrunner.presentation.game.GameScreen
import com.mamr.utngrunner.presentation.game.GameViewModel
import com.mamr.utngrunner.presentation.game.GameViewModelFactory
import com.mamr.utngrunner.presentation.presentation.theme.UtngRunnerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UtngRunnerTheme {
                val gameViewModel: GameViewModel = viewModel(
                    factory = GameViewModelFactory(applicationContext)
                )
                GameScreen(viewModel = gameViewModel)
            }
        }
    }
}
