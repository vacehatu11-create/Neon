package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.NeonSkin
import com.example.model.SkinShapeStyle
import com.example.model.TrailPoint
import com.example.model.TrailStyle
import kotlin.math.cos
import kotlin.math.sin

fun DrawScope.drawNeonSkin(
    center: Offset,
    radius: Float,
    skin: NeonSkin,
    pulsePhase: Float = 0f,
    trail: List<TrailPoint> = emptyList(),
    unitScale: Float = 1f
) {
    if (trail.isNotEmpty()) {
        for (i in trail.indices) {
            val tp = trail[i]
            val pCenter = Offset(tp.x * unitScale, tp.y * unitScale)
            val r = radius * (0.28f + 0.58f * (i.toFloat() / trail.size)) * tp.sizeScale
            val color = if (i % 2 == 0) skin.primaryColor else skin.secondaryColor
            when (skin.trailStyle) {
                TrailStyle.SMOOTH_BEAM -> {
                    drawCircle(
                        color = color.copy(alpha = tp.alpha * 0.42f),
                        radius = r * 1.35f,
                        center = pCenter
                    )
                }
                TrailStyle.SPARK_DUST -> {
                    val jitter = sin(i * 2.1f + pulsePhase) * radius * 0.25f
                    drawCircle(
                        color = color.copy(alpha = tp.alpha * 0.65f),
                        radius = r * 0.55f,
                        center = pCenter + Offset(jitter, 0f)
                    )
                }
                TrailStyle.PIXEL_ECHO -> {
                    drawRect(
                        color = color.copy(alpha = tp.alpha * 0.48f),
                        topLeft = Offset(pCenter.x - r * 0.65f, pCenter.y - r * 0.65f),
                        size = Size(r * 1.3f, r * 1.3f)
                    )
                }
                TrailStyle.RING_PULSE -> {
                    drawCircle(
                        color = color.copy(alpha = tp.alpha * 0.5f),
                        radius = r,
                        center = pCenter,
                        style = Stroke(width = (radius * 0.14f).coerceAtLeast(1.5f))
                    )
                }
                TrailStyle.PRISM_SHARD -> {
                    val path = Path().apply {
                        moveTo(pCenter.x, pCenter.y - r)
                        lineTo(pCenter.x + r * 0.8f, pCenter.y)
                        lineTo(pCenter.x, pCenter.y + r)
                        lineTo(pCenter.x - r * 0.8f, pCenter.y)
                        close()
                    }
                    drawPath(path, color = color.copy(alpha = tp.alpha * 0.5f))
                }
            }
        }
    }

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                skin.glowColor.copy(alpha = 0.55f),
                skin.primaryColor.copy(alpha = 0.18f),
                Color.Transparent
            ),
            center = center,
            radius = radius * 2.4f
        ),
        radius = radius * 2.4f,
        center = center
    )

    val angleDeg = (pulsePhase * 57.2958f)

    when (skin.shapeStyle) {
        SkinShapeStyle.ORB -> {
            drawBaseOrb(center, radius, skin)
        }
        SkinShapeStyle.HALO_RING -> {
            drawBaseOrb(center, radius * 0.78f, skin)
            drawCircle(
                color = skin.secondaryColor,
                radius = radius * 1.18f,
                center = center,
                style = Stroke(width = radius * 0.18f)
            )
        }
        SkinShapeStyle.CYBER_PRISM -> {
            rotate(degrees = angleDeg * 0.6f, pivot = center) {
                val path = Path().apply {
                    moveTo(center.x, center.y - radius * 1.15f)
                    lineTo(center.x + radius * 1.05f, center.y)
                    lineTo(center.x, center.y + radius * 1.15f)
                    lineTo(center.x - radius * 1.05f, center.y)
                    close()
                }
                drawPath(
                    path = path,
                    brush = Brush.linearGradient(listOf(skin.primaryColor, skin.secondaryColor))
                )
                drawPath(path = path, color = skin.coreColor, style = Stroke(width = radius * 0.14f))
            }
            drawCircle(color = skin.coreColor, radius = radius * 0.35f, center = center)
        }
        SkinShapeStyle.STAR_CORE -> {
            rotate(degrees = angleDeg * 0.8f, pivot = center) {
                val points = 4
                val outer = radius * 1.25f
                val inner = radius * 0.48f
                val path = Path()
                for (i in 0 until points * 2) {
                    val r = if (i % 2 == 0) outer else inner
                    val a = (i * Math.PI / points).toFloat()
                    val px = center.x + cos(a) * r
                    val py = center.y + sin(a) * r
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path, color = skin.primaryColor)
                drawPath(path, color = skin.coreColor, style = Stroke(width = radius * 0.12f))
            }
            drawCircle(color = skin.coreColor, radius = radius * 0.34f, center = center)
        }
        SkinShapeStyle.ORBIT_SAT -> {
            drawBaseOrb(center, radius * 0.76f, skin)
            val satAngle = pulsePhase * 1.6f
            val sat1 = Offset(
                center.x + cos(satAngle) * radius * 1.25f,
                center.y + sin(satAngle) * radius * 1.25f
            )
            val sat2 = Offset(
                center.x + cos(satAngle + Math.PI.toFloat()) * radius * 1.25f,
                center.y + sin(satAngle + Math.PI.toFloat()) * radius * 1.25f
            )
            drawCircle(color = skin.secondaryColor, radius = radius * 0.24f, center = sat1)
            drawCircle(color = skin.coreColor, radius = radius * 0.24f, center = sat2)
        }
        SkinShapeStyle.VOID_VORTEX -> {
            drawCircle(color = Color(0xFF050510), radius = radius, center = center)
            drawCircle(
                brush = Brush.sweepGradient(
                    listOf(skin.primaryColor, skin.secondaryColor, skin.primaryColor),
                    center = center
                ),
                radius = radius * 1.05f,
                center = center,
                style = Stroke(width = radius * 0.26f)
            )
            drawCircle(color = skin.coreColor, radius = radius * 0.28f, center = center)
        }
        SkinShapeStyle.GLITCH_CUBE -> {
            val side = radius * 1.68f
            drawRoundRect(
                color = skin.secondaryColor.copy(alpha = 0.75f),
                topLeft = Offset(center.x - side * 0.5f + radius * 0.12f, center.y - side * 0.5f - radius * 0.08f),
                size = Size(side, side),
                cornerRadius = CornerRadius(radius * 0.28f)
            )
            drawRoundRect(
                brush = Brush.linearGradient(listOf(skin.primaryColor, skin.secondaryColor)),
                topLeft = Offset(center.x - side * 0.5f, center.y - side * 0.5f),
                size = Size(side, side),
                cornerRadius = CornerRadius(radius * 0.28f)
            )
            drawCircle(color = skin.coreColor, radius = radius * 0.36f, center = center)
        }
        SkinShapeStyle.VOLT_SPIKE -> {
            rotate(degrees = -angleDeg, pivot = center) {
                val path = Path()
                for (i in 0 until 6) {
                    val a = (i * Math.PI / 3.0).toFloat()
                    val x1 = center.x + cos(a) * radius * 1.22f
                    val y1 = center.y + sin(a) * radius * 1.22f
                    val x2 = center.x + cos(a + 0.32f) * radius * 0.65f
                    val y2 = center.y + sin(a + 0.32f) * radius * 0.65f
                    if (i == 0) path.moveTo(x1, y1) else path.lineTo(x1, y1)
                    path.lineTo(x2, y2)
                }
                path.close()
                drawPath(path, color = skin.primaryColor)
            }
            drawCircle(color = skin.coreColor, radius = radius * 0.42f, center = center)
        }
        SkinShapeStyle.SOLAR_CORONA -> {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(skin.coreColor, skin.primaryColor, skin.secondaryColor),
                    center = center,
                    radius = radius * 1.12f
                ),
                radius = radius * 1.12f,
                center = center
            )
            drawCircle(
                color = skin.coreColor.copy(alpha = 0.85f),
                radius = radius * 1.25f,
                center = center,
                style = Stroke(width = radius * 0.1f)
            )
        }
        SkinShapeStyle.HOLO_LOTUS -> {
            rotate(degrees = angleDeg * 0.4f, pivot = center) {
                for (i in 0 until 6) {
                    val a = (i * Math.PI / 3.0).toFloat()
                    val petalCenter = Offset(
                        center.x + cos(a) * radius * 0.48f,
                        center.y + sin(a) * radius * 0.48f
                    )
                    drawCircle(
                        color = if (i % 2 == 0) skin.primaryColor.copy(alpha = 0.85f) else skin.secondaryColor.copy(alpha = 0.85f),
                        radius = radius * 0.56f,
                        center = petalCenter
                    )
                }
            }
            drawCircle(color = skin.coreColor, radius = radius * 0.42f, center = center)
        }
        SkinShapeStyle.QUANTUM_HEX -> {
            rotate(degrees = angleDeg * 0.5f, pivot = center) {
                val path = Path()
                for (i in 0 until 6) {
                    val a = (i * Math.PI / 3.0).toFloat()
                    val px = center.x + cos(a) * radius * 1.1f
                    val py = center.y + sin(a) * radius * 1.1f
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path, color = skin.primaryColor)
                drawPath(path, color = skin.secondaryColor, style = Stroke(width = radius * 0.2f))
            }
            drawCircle(color = skin.coreColor, radius = radius * 0.36f, center = center)
        }
        SkinShapeStyle.OMEGA_CROWN -> {
            drawBaseOrb(center, radius * 0.92f, skin)
            drawCircle(
                color = skin.secondaryColor,
                radius = radius * 1.24f,
                center = center,
                style = Stroke(width = radius * 0.16f)
            )
            rotate(degrees = angleDeg, pivot = center) {
                for (i in 0 until 3) {
                    val a = (i * 2.0 * Math.PI / 3.0).toFloat()
                    val p = Offset(
                        center.x + cos(a) * radius * 1.24f,
                        center.y + sin(a) * radius * 1.24f
                    )
                    drawCircle(color = skin.coreColor, radius = radius * 0.2f, center = p)
                }
            }
        }
    }
}

private fun DrawScope.drawBaseOrb(center: Offset, radius: Float, skin: NeonSkin) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(skin.coreColor, skin.primaryColor, skin.secondaryColor),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
    drawCircle(
        color = skin.coreColor.copy(alpha = 0.9f),
        radius = radius * 0.42f,
        center = center
    )
}
