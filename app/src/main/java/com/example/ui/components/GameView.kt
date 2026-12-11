package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntSize
import com.example.engine.EnginePhase
import com.example.engine.GameSnapshot
import com.example.model.NeonSkin
import com.example.model.ObstaclePattern
import com.example.ui.theme.DeepSpace
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.VoidBlack
import kotlin.math.sin

@Composable
fun GameView(
    snapshot: GameSnapshot,
    skin: NeonSkin,
    sensitivity: Float,
    onArenaSizeChanged: (Float) -> Unit,
    onDragDelta: (dx: Float, dy: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val currentSensitivity by rememberUpdatedState(sensitivity)
    val currentOnDrag by rememberUpdatedState(onDragDelta)

    val textPaint = remember {
        android.graphics.Paint().apply {
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .testTag("game_arena_canvas")
            .onSizeChanged { size ->
                canvasSize = size
                if (size.width > 0 && size.height > 0) {
                    onArenaSizeChanged(size.height.toFloat() / size.width.toFloat())
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    val w = size.width.toFloat().coerceAtLeast(1f)
                    val dx = (dragAmount.x / w) * currentSensitivity
                    val dy = (dragAmount.y / w) * currentSensitivity
                    currentOnDrag(dx, dy)
                }
            }
    ) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val shakeAmp = snapshot.screenShake * w * 0.022f
        val shakeX = if (shakeAmp > 0.2f) sin(snapshot.elapsedSeconds * 95f) * shakeAmp else 0f
        val shakeY = if (shakeAmp > 0.2f) sin(snapshot.elapsedSeconds * 115f + 1.2f) * shakeAmp else 0f

        withTransform({
            translate(left = shakeX, top = shakeY)
        }) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(VoidBlack, DeepSpace, Color(0xFF100B2E), VoidBlack)
                ),
                size = size
            )

            val gridCols = 8
            val colSpacing = w / gridCols
            for (i in 0..gridCols) {
                val xPos = i * colSpacing
                drawLine(
                    color = NeonPurple.copy(alpha = 0.14f),
                    start = Offset(xPos, 0f),
                    end = Offset(xPos, h),
                    strokeWidth = 1.5f
                )
            }
            val rowSpacing = colSpacing
            val rowOffset = snapshot.gridScroll * rowSpacing
            var yLine = rowOffset - rowSpacing
            while (yLine < h + rowSpacing) {
                drawLine(
                    color = NeonCyan.copy(alpha = 0.11f),
                    start = Offset(0f, yLine),
                    end = Offset(w, yLine),
                    strokeWidth = 1.4f
                )
                yLine += rowSpacing
            }

            drawLine(
                brush = Brush.verticalGradient(listOf(NeonCyan.copy(alpha = 0.6f), NeonMagenta.copy(alpha = 0.6f))),
                start = Offset(2f, 0f),
                end = Offset(2f, h),
                strokeWidth = 4f
            )
            drawLine(
                brush = Brush.verticalGradient(listOf(NeonCyan.copy(alpha = 0.6f), NeonMagenta.copy(alpha = 0.6f))),
                start = Offset(w - 2f, 0f),
                end = Offset(w - 2f, h),
                strokeWidth = 4f
            )

            for (coin in snapshot.coins) {
                val cx = coin.x * w
                val cy = coin.y * w
                val cr = coin.radius * w * (1f + 0.08f * sin(coin.pulsePhase))
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(NeonGold.copy(alpha = 0.45f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = cr * 2.1f
                    ),
                    radius = cr * 2.1f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFFFFF8CC), NeonGold, Color(0xFFFF9500)),
                        center = Offset(cx, cy),
                        radius = cr
                    ),
                    radius = cr,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = Color(0xFFFFF8CC),
                    radius = cr * 0.56f,
                    center = Offset(cx, cy),
                    style = Stroke(width = (cr * 0.15f).coerceAtLeast(2f))
                )
            }

            for (obs in snapshot.obstacles) {
                val left = obs.x * w
                val top = obs.y * w
                val ow = obs.width * w
                val oh = obs.height * w
                val pulse = 0.78f + 0.22f * sin(obs.accentPhase)

                if (obs.pattern == ObstaclePattern.LASER_SHARD) {
                    val shardPath = Path().apply {
                        moveTo(left + ow * 0.5f, top)
                        lineTo(left + ow, top + oh * 0.5f)
                        lineTo(left + ow * 0.5f, top + oh)
                        lineTo(left, top + oh * 0.5f)
                        close()
                    }
                    drawPath(
                        path = shardPath,
                        color = NeonCrimson.copy(alpha = 0.35f * pulse),
                        style = Stroke(width = 16f)
                    )
                    drawPath(
                        path = shardPath,
                        brush = Brush.verticalGradient(listOf(NeonCrimson, NeonMagenta))
                    )
                    drawPath(
                        path = shardPath,
                        color = Color(0xFFFFD1DF),
                        style = Stroke(width = 3f)
                    )
                } else {
                    val corner = CornerRadius(oh * 0.42f)
                    drawRoundRect(
                        color = NeonCrimson.copy(alpha = 0.28f * pulse),
                        topLeft = Offset(left - 6f, top - 6f),
                        size = Size(ow + 12f, oh + 12f),
                        cornerRadius = corner
                    )
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(NeonCrimson, Color(0xFFFF4D6D), NeonCrimson),
                            startX = left,
                            endX = left + ow
                        ),
                        topLeft = Offset(left, top),
                        size = Size(ow, oh),
                        cornerRadius = corner
                    )
                    drawRoundRect(
                        color = Color(0xFFFFD6E0).copy(alpha = 0.92f),
                        topLeft = Offset(left + 6f, top + oh * 0.32f),
                        size = Size((ow - 12f).coerceAtLeast(4f), (oh * 0.36f).coerceAtLeast(3f)),
                        cornerRadius = corner
                    )
                }
            }

            if (snapshot.phase != EnginePhase.GAME_OVER &&
                snapshot.phase != EnginePhase.CRASH_ANIMATING
            ) {
                val pCenter = Offset(snapshot.player.x * w, snapshot.player.y * w)
                val pRadius = snapshot.player.radius * w
                drawNeonSkin(
                    center = pCenter,
                    radius = pRadius,
                    skin = skin,
                    pulsePhase = snapshot.player.shieldPulse,
                    trail = snapshot.player.trail,
                    unitScale = w
                )
            }

            for (pt in snapshot.particles) {
                drawCircle(
                    color = pt.color.copy(alpha = pt.alpha),
                    radius = pt.radius * w,
                    center = Offset(pt.x * w, pt.y * w)
                )
            }

            for (ft in snapshot.floatingTexts) {
                val alpha = (ft.life / ft.maxLife).coerceIn(0f, 1f)
                textPaint.textSize = (w * 0.038f).coerceIn(26f, 46f)
                textPaint.color = android.graphics.Color.argb(
                    (alpha * 255).toInt(),
                    (ft.color.red * 255).toInt(),
                    (ft.color.green * 255).toInt(),
                    (ft.color.blue * 255).toInt()
                )
                drawContext.canvas.nativeCanvas.drawText(
                    ft.text,
                    ft.x * w,
                    ft.y * w,
                    textPaint
                )
            }
        }
    }
}
