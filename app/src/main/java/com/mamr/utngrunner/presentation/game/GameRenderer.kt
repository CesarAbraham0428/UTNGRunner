package com.mamr.utngrunner.presentation.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.sp
import com.mamr.utngrunner.domain.model.Coin
import com.mamr.utngrunner.domain.model.GameState
import com.mamr.utngrunner.domain.model.Obstacle
import com.mamr.utngrunner.domain.model.Player
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sin

object GameRenderer {

    fun draw(canvas: Canvas, size: Size, state: GameState, frame: Long) {
        drawBackground(canvas, size)
        drawGround(canvas, size)
        drawCoins(canvas, state.coins, frame)
        drawObstacles(canvas, state.obstacles)
        drawPlayer(canvas, state.player, frame)
        drawHUD(canvas, size, state)
    }

    private fun drawBackground(canvas: Canvas, size: Size) {
        val paint = Paint().apply {
            shader = LinearGradientShader(
                from = Offset(0f, 0f), to = Offset(0f, size.height),
                colors = listOf(Color(0xFF0D1B4A), Color(0xFF1A237E))
            )
        }
        canvas.drawRect(Rect(Offset.Zero, size), paint)
    }

    private fun drawGround(canvas: Canvas, size: Size) {
        val paint = Paint().apply { color = Color(0xFF333333) }
        canvas.drawRect(Rect(0f, Player.FLOOR_Y + 20f, size.width, size.height), paint)
    }

    private fun drawCoins(canvas: Canvas, coins: List<Coin>, frame: Long) {
        val paint = Paint().apply { color = Color.Yellow }
        coins.filter { !it.collected }.forEach { coin ->
            val bounce = sin(frame * 0.2f + coin.phase) * 3f
            canvas.drawCircle(Offset(coin.x, coin.y + bounce), 6f, paint)
        }
    }

    private fun drawObstacles(canvas: Canvas, obstacles: List<Obstacle>) {
        val paint = Paint().apply { color = Color.Red }
        val floorY = Player.FLOOR_Y + 20f
        obstacles.forEach { obs ->
            canvas.drawRect(
                Rect(obs.x, floorY - obs.height, obs.x + obs.width, floorY),
                paint
            )
        }
    }

    private fun drawPlayer(canvas: Canvas, player: Player, frame: Long) {
        val alpha = if (player.isInvincible && (frame / 4) % 2 == 0L) 0.3f else 1f
        val yPos = player.y

        val bodyPaint = Paint().apply {
            color = Color(0xFFE65100).copy(alpha = alpha)
        }
        val playerHeight = if (player.isSliding) 15f else 30f
        canvas.drawRect(Rect(player.x - 10f, yPos - playerHeight, player.x + 10f, yPos), bodyPaint)

        // Casco
        val helmetPaint = Paint().apply { color = Color(0xFF1A237E).copy(alpha = alpha) }
        if (!player.isSliding) {
            canvas.drawRect(Rect(player.x - 8f, yPos - playerHeight - 10f, player.x + 8f, yPos - playerHeight), helmetPaint)
        }
    }

    private fun drawHUD(canvas: Canvas, size: Size, state: GameState) {
        val cx = size.width / 2f
        
        // Texto con Android Native Canvas para simplicidad de fuentes en este ejemplo
        val textPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = 24f
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
        }

        canvas.nativeCanvas.drawText(getSystemTime(), cx, 40f, textPaint)
        
        textPaint.textSize = 20f
        canvas.nativeCanvas.drawText("${state.score} pts", cx, size.height - 20f, textPaint)

        // Vidas
        val heartPaint = Paint().apply { color = Color.Red }
        repeat(state.lives) { i ->
            canvas.drawCircle(Offset(20f + i * 20f, 40f), 6f, heartPaint)
        }
    }

    private fun getSystemTime(): String {
        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }
}
