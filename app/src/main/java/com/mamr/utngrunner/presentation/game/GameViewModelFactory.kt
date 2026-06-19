package com.mamr.utngrunner.presentation.game

import android.content.Context
import androidx.health.services.client.HealthServices
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.mamr.utngrunner.data.datasource.PreferencesDataSource
import com.mamr.utngrunner.data.health.HeartRateDataSource
import com.mamr.utngrunner.data.repository.ScoreRepositoryImpl
import com.mamr.utngrunner.domain.usecase.GetHighScoreUseCase
import com.mamr.utngrunner.domain.usecase.SaveHighScoreUseCase

class GameViewModelFactory(private val context: Context) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Construir el grafo de dependencias de forma explícita
        val healthClient = HealthServices.getClient(context)
        val heartRateDs  = HeartRateDataSource(healthClient)
        val prefsDs      = PreferencesDataSource(context)
        val repository   = ScoreRepositoryImpl(prefsDs)
        return GameViewModel(
            getHighScore  = GetHighScoreUseCase(repository),
            saveHighScore = SaveHighScoreUseCase(repository),
            heartRateSource = heartRateDs
        ) as T
    }
}
