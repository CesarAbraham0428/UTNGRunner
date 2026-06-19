package com.mamr.utngrunner.presentation.game

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mamr.utngrunner.data.health.HeartRateDataSource
import com.mamr.utngrunner.domain.model.GamePhase
import com.mamr.utngrunner.domain.model.GameState
import com.mamr.utngrunner.domain.model.Player
import com.mamr.utngrunner.domain.usecase.GetHighScoreUseCase
import com.mamr.utngrunner.domain.usecase.SaveHighScoreUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class HapticType { JUMP, HIT }

class GameViewModel(
    private val getHighScore: GetHighScoreUseCase,
    private val saveHighScore: SaveHighScoreUseCase,
    private val heartRateSource: HeartRateDataSource
) : ViewModel() {

    private val _state = MutableStateFlow(GameState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    private val _hapticChannel = Channel<HapticType>(Channel.CONFLATED)
    val hapticEvents = _hapticChannel.receiveAsFlow()

    private var gameFrame = 0L
    private var gameJob: Job? = null

    init {
        loadHighScore()
        observeHeartRate()
        // Iniciar el monitoreo del sensor con protección
        try {
            heartRateSource.startMonitoring()
        } catch (e: Exception) {
            Log.e("GameViewModel", "Error al iniciar sensores: ${e.message}")
        }
    }

    fun startGame() {
        Log.d("GameViewModel", "Iniciando juego...")
        _state.update { it.copy(
            phase = GamePhase.PLAYING,
            score = 0,
            lives = 3,
            obstacles = emptyList(),
            coins = emptyList()
        )}
        gameFrame = 0L
        gameJob?.cancel()
        gameJob = viewModelScope.launch {
            while (_state.value.phase == GamePhase.PLAYING) {
                delay(16L)
                val oldLives = _state.value.lives
                _state.update { GameEngine.update(it, gameFrame++) }
                
                if (_state.value.lives < oldLives) {
                    _hapticChannel.trySend(HapticType.HIT)
                }
            }
            if (_state.value.phase == GamePhase.DEAD) {
                Log.d("GameViewModel", "Juego terminado. Score: ${_state.value.score}")
                saveHighScore(_state.value.score)
            }
        }
    }

    fun onJump() {
        val s = _state.value
        when (s.phase) {
            GamePhase.IDLE, GamePhase.DEAD -> startGame()
            GamePhase.PLAYING -> {
                if (!s.player.isJumping && s.player.y >= Player.FLOOR_Y - 5f) {
                    _hapticChannel.trySend(HapticType.JUMP)
                    _state.update { it.copy(player = it.player.copy(
                        velocityY = Player.JUMP_VELOCITY, isJumping = true
                    ))}
                }
            }
            else -> {}
        }
    }

    fun onSlide() {
        if (_state.value.phase != GamePhase.PLAYING || _state.value.player.isJumping) return
        _state.update { it.copy(player = it.player.copy(
            slideFrames = Player.SLIDE_DURATION
        ))}
    }

    private fun loadHighScore() {
        viewModelScope.launch {
            val hs = getHighScore()
            _state.update { it.copy(highScore = hs) }
        }
    }

    private fun observeHeartRate() {
        viewModelScope.launch {
            heartRateSource.heartRate.collect { bpm ->
                _state.update { it.copy(heartRate = bpm) }
            }
        }
    }

    override fun onCleared() { gameJob?.cancel() }
}
