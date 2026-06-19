package com.mamr.utngrunner.presentation

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mamr.utngrunner.presentation.game.GameScreen
import com.mamr.utngrunner.presentation.game.GameViewModel
import com.mamr.utngrunner.presentation.game.GameViewModelFactory
import com.mamr.utngrunner.presentation.theme.UtngRunnerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("MainActivity", "onCreate called")
        setContent {
            UtngRunnerTheme {
                Log.d("MainActivity", "Setting content")
                val gameViewModel: GameViewModel = viewModel(
                    factory = GameViewModelFactory(applicationContext)
                )
                GameScreen(viewModel = gameViewModel)
            }
        }
    }
}
