package com.granjapixel.presentation.ui.graphics

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import com.granjapixel.domain.model.WeatherType
import kotlin.math.PI
import kotlin.math.sin

/**
 * Capa de efectos climáticos (VFX) 16-bit sobre el escenario de la granja.
 * Renderiza gotas, hojas volando, copos de nieve, tinte cálido, rayos,
 * filtro nocturno de Luna de Sangre y estrellas fugaces.
 */
@Composable
fun WeatherEffectsOverlay(
    weather: WeatherType,
    modifier: Modifier = Modifier
) {
    if (weather == WeatherType.SUNNY) return

    val transition = rememberInfiniteTransition(label = "weatherVfx")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "weatherPhase"
    )
    val flashPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flashPhase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        when (weather) {
            WeatherType.SUNNY -> Unit

            WeatherType.RAIN -> {
                drawRect(color = Color(0x2216467A), size = size)
                drawRainDrops(w, h, phase, count = 42, color = Color(0xCC9BE4FF), heavy = false)
            }

            WeatherType.HIGH_WIND -> {
                drawRect(color = Color(0x14388E7B), size = size)
                // Ráfagas sutiles + hojas pixeladas volando
                for (i in 0 until 22) {
                    val t = (phase + i * 0.137f) % 1f
                    val x = t * (w + 80f) - 40f
                    val baseY = ((i * 47) % 90) / 100f * h + h * 0.05f
                    val y = baseY + sin(t * 2f * PI.toFloat() + i) * 18f
                    val leafColor = when (i % 3) {
                        0 -> Color(0xFF4BA632)
                        1 -> Color(0xFF7FD957)
                        else -> Color(0xFFE8A435)
                    }
                    drawRect(Color(0xFF2B4D18), Offset(x - 1f, y - 1f), Size(10f, 6f))
                    drawRect(leafColor, Offset(x, y), Size(8f, 4f))
                }
                for (i in 0 until 6) {
                    val t = (phase * 1.4f + i * 0.19f) % 1f
                    val x = t * (w + 180f) - 90f
                    val y = ((i * 17 + 12) % 85) / 100f * h
                    drawLine(
                        color = Color(0x55FFFFFF),
                        start = Offset(x, y),
                        end = Offset(x + 70f, y),
                        strokeWidth = 2.5f,
                        cap = StrokeCap.Round
                    )
                }
            }

            WeatherType.SNOW -> {
                drawRect(color = Color(0x28B8E6FF), size = size)
                for (i in 0 until 44) {
                    val t = (phase + i * 0.091f) % 1f
                    val baseX = ((i * 29 + 7) % 100) / 100f * w
                    val x = baseX + sin(t * 2f * PI.toFloat() + i) * 16f
                    val y = t * (h + 30f) - 15f
                    val flakeSize = if (i % 3 == 0) 6f else 4f
                    drawRect(
                        color = Color(0xFFEAF9FF),
                        topLeft = Offset(x, y),
                        size = Size(flakeSize, flakeSize)
                    )
                }
            }

            WeatherType.HEATWAVE -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0x3CFF7B00), Color(0x24FFAE34), Color(0x18FF5500))
                    ),
                    size = size
                )
                // Ondas térmicas cálidas
                for (i in 0 until 10) {
                    val t = (phase + i * 0.11f) % 1f
                    val x = ((i * 19 + 5) % 92) / 100f * w
                    val y = h - t * h
                    drawRect(
                        color = Color(0x44FFE082),
                        topLeft = Offset(x + sin(t * 9f) * 8f, y),
                        size = Size(22f, 3f)
                    )
                }
            }

            WeatherType.THUNDERSTORM -> {
                drawRect(color = Color(0x44101B38), size = size)
                drawRainDrops(w, h, phase, count = 58, color = Color(0xDDB3ECFF), heavy = true)
                // Destello breve de rayo eléctrico
                val lightningAlpha = when {
                    flashPhase in 0.18f..0.22f -> 0.50f
                    flashPhase in 0.23f..0.25f -> 0.25f
                    flashPhase in 0.74f..0.77f -> 0.42f
                    else -> 0f
                }
                if (lightningAlpha > 0f) {
                    drawRect(color = Color.White.copy(alpha = lightningAlpha), size = size)
                    val bx = if (flashPhase < 0.5f) w * 0.28f else w * 0.72f
                    drawLine(Color(0xFF80F8FF), Offset(bx, 0f), Offset(bx - 18f, h * 0.26f), 6f)
                    drawLine(Color(0xFF80F8FF), Offset(bx - 18f, h * 0.26f), Offset(bx + 12f, h * 0.48f), 5f)
                    drawLine(Color.White, Offset(bx + 12f, h * 0.48f), Offset(bx - 8f, h * 0.72f), 3.5f)
                }
            }

            WeatherType.BLOOD_MOON -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0x663B050B), Color(0x446B0F1A), Color(0x332A0409))
                    ),
                    size = size
                )
                // Luna roja pixelada en la esquina superior derecha
                val moonCenter = Offset(w * 0.86f, h * 0.22f)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x88FF2A3B), Color(0x00FF2A3B)),
                        center = moonCenter,
                        radius = 52f
                    ),
                    radius = 52f,
                    center = moonCenter
                )
                drawRect(Color(0xFFD92638), Offset(moonCenter.x - 16f, moonCenter.y - 16f), Size(32f, 32f))
                drawRect(Color(0xFFFF6B78), Offset(moonCenter.x - 12f, moonCenter.y - 12f), Size(14f, 12f))
            }

            WeatherType.METEOR_SHOWER -> {
                drawRect(color = Color(0x4C13103A), size = size)
                // Estrellas fugaces con estela dorada/celeste
                for (i in 0 until 10) {
                    val t = (phase + i * 0.14f) % 1f
                    val startX = ((i * 31 + 10) % 100) / 100f * w + w * 0.2f
                    val startY = ((i * 23) % 45) / 100f * h
                    val x = startX - t * w * 0.45f
                    val y = startY + t * h * 0.55f
                    val trailColor = if (i % 2 == 0) Color(0xFFFFE57F) else Color(0xFF80F8FF)
                    drawLine(
                        color = trailColor.copy(alpha = 0.85f),
                        start = Offset(x, y),
                        end = Offset(x + 36f, y - 24f),
                        strokeWidth = 3.5f,
                        cap = StrokeCap.Round
                    )
                    drawRect(Color.White, Offset(x - 3f, y - 3f), Size(6f, 6f))
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawRainDrops(
    w: Float,
    h: Float,
    phase: Float,
    count: Int,
    color: Color,
    heavy: Boolean
) {
    val dropLen = if (heavy) 20f else 14f
    val dx = if (heavy) -9f else -5f
    for (i in 0 until count) {
        val t = (phase * (if (heavy) 1.6f else 1.2f) + i * 0.073f) % 1f
        val x = (((i * 41 + 13) % 105) / 100f) * w + t * dx * 8f
        val y = t * (h + 40f) - 20f
        drawLine(
            color = color,
            start = Offset(x, y),
            end = Offset(x + dx, y + dropLen),
            strokeWidth = if (heavy) 2.6f else 2.0f,
            cap = StrokeCap.Round
        )
    }
}
