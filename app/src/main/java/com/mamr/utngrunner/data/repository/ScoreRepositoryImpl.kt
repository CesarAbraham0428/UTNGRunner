package com.mamr.utngrunner.data.repository

import com.mamr.utngrunner.data.datasource.PreferencesDataSource
import com.mamr.utngrunner.domain.repository.ScoreRepository

/** Implementación concreta — la capa de datos implementa la interfaz del dominio */
class ScoreRepositoryImpl(
    private val dataSource: PreferencesDataSource
) : ScoreRepository {

    override suspend fun getHighScore(): Int =
        dataSource.getHighScore()

    override suspend fun saveHighScore(score: Int) =
        dataSource.saveHighScore(score)
}
