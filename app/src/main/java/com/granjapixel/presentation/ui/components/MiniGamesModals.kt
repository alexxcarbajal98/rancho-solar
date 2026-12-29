package com.granjapixel.presentation.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.granjapixel.domain.engine.FarmGameEngine
import com.granjapixel.domain.model.FishingTargetType
import com.granjapixel.domain.model.GameState
import com.granjapixel.presentation.ui.graphics.PixelSpriteImage
import com.granjapixel.presentation.ui.graphics.PixelSpriteLoader
import com.granjapixel.presentation.ui.theme.CoinGold
import com.granjapixel.presentation.ui.theme.ParchmentBg
import com.granjapixel.presentation.ui.theme.ParchmentLight
import com.granjapixel.presentation.ui.theme.ParchmentPanel
import com.granjapixel.presentation.ui.theme.ParchmentText
import com.granjapixel.presentation.ui.theme.ProgressGreen
import com.granjapixel.presentation.ui.theme.SunOrange
import com.granjapixel.presentation.ui.theme.WoodOutline
import com.granjapixel.presentation.ui.theme.WoodPanel
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * Selector limpio de Minijuegos del Rancho (estilo madera rústica / pergamino en horizontal):
 * permite entrar a Pesca en el Estanque o Memorama de Semillas sin saturar el HUD.
 */
@Composable
fun MiniGamesHubModal(
    state: GameState,
    onOpenFishing: () -> Unit,
    onOpenMemory: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x991E1008))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        ParchmentPanel(
            modifier = Modifier
                .fillMaxWidth(0.76f)
                .fillMaxHeight(0.74f)
                .clickable(enabled = false) {},
            cornerRadius = 14.dp,
            contentPadding = PaddingValues(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "🎮 Minijuegos de Rancho Solar",
                            color = ParchmentText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Cargas protegidas con reloj seguro • Gana Coins, Boletos, Semillas y Soles",
                            color = Color(0xFF6B4728),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    WoodPanel(
                        modifier = Modifier.size(30.dp),
                        cornerRadius = 7.dp,
                        contentPadding = PaddingValues(0.dp),
                        onClick = onDismiss
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cerrar",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Tarjeta 1: Pesca en el Estanque
                    MiniGameSelectorCard(
                        title = "🎣 Pesca en el Estanque",
                        chargesLabel = "Lanzamientos: ${state.fishingCastsRemaining}/${FarmGameEngine.FISHING_MAX_CASTS}",
                        rechargeLabel = if (state.fishingCastsRemaining < FarmGameEngine.FISHING_MAX_CASTS) {
                            "Recarga en ${FarmGameEngine.formatTimer(state.fishingResetSecondsInt)}"
                        } else {
                            "5 lanzamientos cada 30 min"
                        },
                        rewardsText = "• Pez Común: Coins por nivel\n• Pez Dorado: Coins + Boleto / Semilla rara\n• Cofre (raro): Coins + 1 Sol ☀",
                        buttonLabel = if (state.fishingCastsRemaining > 0) "🎣 Ir al Estanque" else "⏳ Esperando recarga",
                        enabled = state.fishingCastsRemaining > 0,
                        accentColor = Color(0xFF1F6E9C),
                        onClick = onOpenFishing,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )

                    // Tarjeta 2: Memorama de Semillas
                    MiniGameSelectorCard(
                        title = "🃏 Memorama de Semillas",
                        chargesLabel = "Partidas: ${state.memoryPlaysRemaining}/${FarmGameEngine.MEMORY_MAX_PLAYS}",
                        rechargeLabel = if (state.memoryPlaysRemaining < FarmGameEngine.MEMORY_MAX_PLAYS) {
                            "Recarga en ${FarmGameEngine.formatTimer(state.memoryResetSecondsInt)}"
                        } else {
                            "3 partidas cada 60 min"
                        },
                        rewardsText = "• Tablero 4×3 (6 pares) en 35s\n• Victoria: Coins + Boleto o Semilla\n• Bono Perfecto (>15s): +1 Sol ☀",
                        buttonLabel = if (state.memoryPlaysRemaining > 0) "🃏 Jugar Memorama" else "⏳ Esperando recarga",
                        enabled = state.memoryPlaysRemaining > 0,
                        accentColor = Color(0xFF2E7D32),
                        onClick = onOpenMemory,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniGameSelectorCard(
    title: String,
    chargesLabel: String,
    rechargeLabel: String,
    rewardsText: String,
    buttonLabel: String,
    enabled: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(ParchmentLight)
            .border(2.dp, WoodOutline, RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                text = title,
                color = ParchmentText,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = chargesLabel,
                    color = Color.White,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(accentColor)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
                Text(
                    text = rechargeLabel,
                    color = Color(0xFF6B4728),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = rewardsText,
                color = ParchmentText,
                fontSize = 10.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        WoodPanel(
            modifier = Modifier.fillMaxWidth(),
            highlighted = enabled,
            contentPadding = PaddingValues(vertical = 8.dp),
            onClick = onClick
        ) {
            Text(
                text = buttonLabel,
                color = if (enabled) CoinGold else Color(0xFFD7C7B2),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

// =============================================================================
// 1. MINIJUEGO: PESCA EN EL ESTANQUE (60 FPS EN CANVAS, HORIZONTAL)
// =============================================================================

@Composable
fun FishingMiniGameDialog(
    state: GameState,
    onConsumeCast: () -> Unit,
    onFinishFishing: (FishingTargetType, Boolean) -> Unit,
    onClearOutcome: () -> Unit,
    onDismiss: () -> Unit
) {
    var isFishing by remember { mutableStateOf(false) }
    var isHolding by remember { mutableStateOf(false) }
    var activeTarget by remember { mutableStateOf(FishingTargetType.COMMON) }

    // Coordenadas normalizadas 0f (arriba) .. 1f (abajo)
    var barTop by remember { mutableFloatStateOf(0.56f) }
    var barVelocity by remember { mutableFloatStateOf(0f) }
    var fishY by remember { mutableFloatStateOf(0.52f) }
    var fishGoalY by remember { mutableFloatStateOf(0.35f) }
    var fishDecisionTimer by remember { mutableFloatStateOf(0.9f) }
    var catchProgress by remember { mutableFloatStateOf(0.28f) }
    var animTime by remember { mutableFloatStateOf(0f) }

    val barHeight = when (activeTarget) {
        FishingTargetType.COMMON -> 0.28f
        FishingTargetType.GOLDEN -> 0.24f
        FishingTargetType.CHEST -> 0.21f
    }

    fun startCast() {
        if (state.fishingCastsRemaining <= 0 || isFishing) return
        onClearOutcome()
        onConsumeCast()
        activeTarget = FishingTargetType.roll()
        barTop = 0.56f
        barVelocity = 0f
        fishY = 0.50f
        fishGoalY = 0.25f + Random.nextFloat() * 0.55f
        fishDecisionTimer = 0.8f
        catchProgress = 0.28f
        isHolding = false
        isFishing = true
    }

    // Bucle físico a 60 FPS usando withFrameNanos
    LaunchedEffect(isFishing) {
        if (!isFishing) return@LaunchedEffect
        var lastNanos = 0L
        while (isFishing) {
            val dt = withFrameNanos { now ->
                val step = if (lastNanos == 0L) 0.016f else ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNanos = now
                step
            }
            animTime += dt

            // Física de la zona verde: impulso arriba al mantener presionado, gravedad al soltar
            val accel = if (isHolding) -1.95f else 1.65f
            barVelocity = (barVelocity + accel * dt).coerceIn(-1.10f, 1.10f)
            barTop += barVelocity * dt
            if (barTop < 0f) {
                barTop = 0f
                if (barVelocity < 0f) barVelocity = -barVelocity * 0.25f
            } else if (barTop > 1f - barHeight) {
                barTop = 1f - barHeight
                if (barVelocity > 0f) barVelocity = -barVelocity * 0.32f
            }

            // Movimiento vertical del pez / cofre según su rareza
            fishDecisionTimer -= dt
            if (fishDecisionTimer <= 0f || abs(fishGoalY - fishY) < 0.04f) {
                val baseInterval = when (activeTarget) {
                    FishingTargetType.COMMON -> 1.15f
                    FishingTargetType.GOLDEN -> 0.72f
                    FishingTargetType.CHEST -> 0.54f
                }
                fishDecisionTimer = baseInterval + Random.nextFloat() * 0.55f
                fishGoalY = 0.08f + Random.nextFloat() * 0.84f
            }
            val dir = if (fishGoalY > fishY) 1f else -1f
            val stepMove = activeTarget.speedFactor * dt
            fishY = if (abs(fishGoalY - fishY) <= stepMove) {
                fishGoalY
            } else {
                (fishY + dir * stepMove).coerceIn(0.06f, 0.94f)
            }

            // Comprobar si el pez está dentro de la zona verde
            val insideGreen = fishY >= (barTop - 0.03f) && fishY <= (barTop + barHeight + 0.03f)
            val progressDelta = if (insideGreen) 0.28f * dt else -0.17f * dt
            catchProgress = (catchProgress + progressDelta).coerceIn(0f, 1f)

            if (catchProgress >= 1f) {
                isFishing = false
                isHolding = false
                onFinishFishing(activeTarget, true)
            } else if (catchProgress <= 0f) {
                isFishing = false
                isHolding = false
                onFinishFishing(activeTarget, false)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xA6121A24))
            .clickable(onClick = { if (!isFishing) onDismiss() }),
        contentAlignment = Alignment.Center
    ) {
        ParchmentPanel(
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .fillMaxHeight(0.86f)
                .clickable(enabled = false) {},
            cornerRadius = 14.dp,
            contentPadding = PaddingValues(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Encabezado
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "🎣 Pesca en el Estanque",
                            color = ParchmentText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Lanzamientos: ${state.fishingCastsRemaining}/${FarmGameEngine.FISHING_MAX_CASTS} • " +
                                if (state.fishingCastsRemaining < FarmGameEngine.FISHING_MAX_CASTS) {
                                    "Recarga 5 en ${FarmGameEngine.formatTimer(state.fishingResetSecondsInt)}"
                                } else {
                                    "Recarga automática cada 30 min"
                                },
                            color = Color(0xFF6B4728),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    WoodPanel(
                        modifier = Modifier.size(30.dp),
                        cornerRadius = 7.dp,
                        contentPadding = PaddingValues(0.dp),
                        onClick = {
                            isFishing = false
                            isHolding = false
                            onDismiss()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cerrar",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Cuerpo horizontal: Canvas de pesca a la izquierda + Controles y premios a la derecha
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Área Canvas (60 FPS) con columna de agua + barra verde + pez pixel art + medidor lateral
                    Box(
                        modifier = Modifier
                            .weight(0.50f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF143A59))
                            .border(2.5.dp, WoodOutline, RoundedCornerShape(10.dp))
                            .pointerInput(isFishing) {
                                if (!isFishing) return@pointerInput
                                awaitEachGesture {
                                    awaitFirstDown(requireUnconsumed = false)
                                    isHolding = true
                                    waitForUpOrCancellation()
                                    isHolding = false
                                }
                            }
                            .padding(8.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawFishingPondCanvas(
                                scope = this,
                                barTop = barTop,
                                barHeight = barHeight,
                                fishY = fishY,
                                targetType = activeTarget,
                                catchProgress = catchProgress,
                                isHolding = isHolding,
                                isFishing = isFishing,
                                animTime = animTime
                            )
                        }
                    }

                    // Panel derecho de controles táctiles, rareza y resultado
                    Column(
                        modifier = Modifier
                            .weight(0.50f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Indicador de presa actual
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ParchmentLight)
                                    .border(1.5.dp, WoodOutline, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isFishing) "En el anzuelo:" else "Posibles capturas:",
                                    color = ParchmentText,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isFishing) activeTarget.displayName else "Común • Dorado • Cofre",
                                    color = Color(0xFF1D130B),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(if (isFishing) Color(activeTarget.accentColorHex) else Color(0xFFE7D3A3))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }

                            // Progreso numérico
                            val pct = (catchProgress * 100f).roundToInt()
                            Text(
                                text = if (isFishing) {
                                    "Captura: $pct% — Mantén presionado para subir la zona verde"
                                } else {
                                    "Toca 'Lanzar caña' y mantén presionado en el agua o el botón para atrapar la presa."
                                },
                                color = ParchmentText,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            )

                            // Resultado de la última captura
                            state.lastFishingOutcome?.let { outcome ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (outcome.caught) Color(0xFFDFF6D8) else Color(0xFFFFE4D6))
                                        .border(
                                            1.5.dp,
                                            if (outcome.caught) Color(0xFF2E7D32) else Color(0xFFC62828),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(horizontal = 9.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = outcome.message,
                                        color = ParchmentText,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }

                        // Botón táctil grande optimizado para pulgar en horizontal
                        if (isFishing) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(62.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isHolding) Color(0xFF2E9E3C) else Color(0xFF8B5427))
                                    .border(2.5.dp, if (isHolding) CoinGold else WoodOutline, RoundedCornerShape(10.dp))
                                    .pointerInput(isFishing) {
                                        awaitEachGesture {
                                            awaitFirstDown(requireUnconsumed = false)
                                            isHolding = true
                                            waitForUpOrCancellation()
                                            isHolding = false
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isHolding) "⬆️ SUBIENDO BARRA" else "👆 MANTÉN PRESIONADO",
                                    color = if (isHolding) Color.White else CoinGold,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        } else {
                            val canCast = state.fishingCastsRemaining > 0
                            WoodPanel(
                                modifier = Modifier.fillMaxWidth(),
                                highlighted = canCast,
                                contentPadding = PaddingValues(vertical = 12.dp),
                                onClick = { if (canCast) startCast() }
                            ) {
                                Text(
                                    text = if (canCast) {
                                        "🎣 Lanzar caña (${state.fishingCastsRemaining}/${FarmGameEngine.FISHING_MAX_CASTS})"
                                    } else {
                                        "⏳ Recarga en ${FarmGameEngine.formatTimer(state.fishingResetSecondsInt)}"
                                    },
                                    color = if (canCast) CoinGold else Color(0xFFD7C7B2),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun drawFishingPondCanvas(
    scope: DrawScope,
    barTop: Float,
    barHeight: Float,
    fishY: Float,
    targetType: FishingTargetType,
    catchProgress: Float,
    isHolding: Boolean,
    isFishing: Boolean,
    animTime: Float
) {
    val w = scope.size.width
    val h = scope.size.height

    // Fondo acuático profundo + burbujas suaves
    scope.drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF2B7AB0), Color(0xFF195685), Color(0xFF0E3454))
        ),
        cornerRadius = CornerRadius(12f, 12f)
    )
    for (i in 0..5) {
        val bx = w * (0.12f + i * 0.14f)
        val by = ((h - (animTime * (26f + i * 7f) + i * 47f) % h) + h) % h
        scope.drawCircle(
            color = Color(0x55B3E5FC),
            radius = 3.5f + (i % 3) * 1.5f,
            center = Offset(bx, by)
        )
    }

    // Columna principal de pesca (izquierda/centro) y barra de progreso (derecha)
    val trackW = (w * 0.44f).coerceIn(58f, 118f)
    val trackLeft = w * 0.14f
    val trackTop = h * 0.05f
    val trackH = h * 0.90f

    // Marco de madera pixel art de la columna
    scope.drawRoundRect(
        color = Color(0xFF3E220F),
        topLeft = Offset(trackLeft - 5f, trackTop - 5f),
        size = Size(trackW + 10f, trackH + 10f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    scope.drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF53B8E8), Color(0xFF1D6A9E))),
        topLeft = Offset(trackLeft, trackTop),
        size = Size(trackW, trackH),
        cornerRadius = CornerRadius(7f, 7f)
    )

    // Zona verde controlable por el jugador
    val gTop = trackTop + barTop * trackH
    val gHeight = barHeight * trackH
    val insideGreen = isFishing && fishY >= (barTop - 0.03f) && fishY <= (barTop + barHeight + 0.03f)
    scope.drawRoundRect(
        color = when {
            insideGreen -> Color(0xCC43D95E)
            isHolding -> Color(0xBB6EE87C)
            else -> Color(0xAA4BB858)
        },
        topLeft = Offset(trackLeft + 4f, gTop),
        size = Size(trackW - 8f, gHeight),
        cornerRadius = CornerRadius(6f, 6f)
    )
    scope.drawRoundRect(
        color = if (insideGreen) Color(0xFFFFF59D) else Color(0xFF1B5E20),
        topLeft = Offset(trackLeft + 4f, gTop),
        size = Size(trackW - 8f, gHeight),
        cornerRadius = CornerRadius(6f, 6f),
        style = Stroke(width = 3f)
    )

    // Dibujar presa pixel art (3 variantes nítidas: Pez Común, Pez Dorado, Cofre)
    val fishCenter = Offset(trackLeft + trackW / 2f, trackTop + fishY * trackH)
    val spriteSize = (trackW * 0.56f).coerceIn(28f, 48f)
    drawPixelFishingTarget(
        scope = scope,
        type = targetType,
        center = fishCenter,
        spriteSize = spriteSize,
        pulse = (0.75f + 0.25f * sin(animTime * 6f))
    )

    // Barra lateral vertical de progreso (0% -> 100%)
    val meterW = (w * 0.13f).coerceIn(18f, 30f)
    val meterLeft = trackLeft + trackW + (w * 0.12f)
    scope.drawRoundRect(
        color = Color(0xFF3E220F),
        topLeft = Offset(meterLeft - 4f, trackTop - 4f),
        size = Size(meterW + 8f, trackH + 8f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    scope.drawRoundRect(
        color = Color(0xFF1B2632),
        topLeft = Offset(meterLeft, trackTop),
        size = Size(meterW, trackH),
        cornerRadius = CornerRadius(6f, 6f)
    )
    val fillH = trackH * catchProgress.coerceIn(0f, 1f)
    val fillColor = when {
        catchProgress >= 0.65f -> Color(0xFF4CE068)
        catchProgress >= 0.30f -> Color(0xFFFFCA28)
        else -> Color(0xFFEF5350)
    }
    if (fillH > 1f) {
        scope.drawRoundRect(
            color = fillColor,
            topLeft = Offset(meterLeft + 2f, trackTop + trackH - fillH),
            size = Size(meterW - 4f, fillH),
            cornerRadius = CornerRadius(5f, 5f)
        )
    }
}

private val COMMON_FISH_GRID = listOf(
    "....OOOO....",
    "..OOAAAAOO..",
    ".OAAALLLAAO.",
    "OOAALBLAAAO.",
    "OAAAALAAAAOO",
    "OOAAAAAAAAOO",
    ".OAAADDDAAO.",
    "..OOAAAAOO..",
    "....OOOO...."
)

private val CHEST_GRID = listOf(
    ".OOOOOOOOOO.",
    "OYYYYYYYYYYO",
    "OAAYAAAAYAAO",
    "OAAYAAAAYAAO",
    "OOOOYOOYOOOO",
    "OAAAYYYYAAAO",
    "OAAAYOOYAAAO",
    "ODDDYDDYDDDO",
    ".OOOOOOOOOO."
)

private fun drawPixelFishingTarget(
    scope: DrawScope,
    type: FishingTargetType,
    center: Offset,
    spriteSize: Float,
    pulse: Float
) {
    if (type != FishingTargetType.COMMON) {
        val glowColor = Color(type.accentColorHex)
        scope.drawCircle(
            brush = Brush.radialGradient(
                listOf(glowColor.copy(alpha = 0.60f * pulse), glowColor.copy(alpha = 0f)),
                center = center,
                radius = spriteSize * 0.72f
            ),
            radius = spriteSize * 0.72f,
            center = center
        )
    }

    val grid = if (type == FishingTargetType.CHEST) CHEST_GRID else COMMON_FISH_GRID
    val palette = when (type) {
        FishingTargetType.COMMON -> mapOf(
            'O' to Color(0xFF142D47),
            'A' to Color(0xFF4FC3F7),
            'L' to Color(0xFFB3E5FC),
            'D' to Color(0xFF0288D1),
            'B' to Color(0xFF101820)
        )
        FishingTargetType.GOLDEN -> mapOf(
            'O' to Color(0xFF5C3600),
            'A' to Color(0xFFFFCA28),
            'L' to Color(0xFFFFF59D),
            'D' to Color(0xFFE68A00),
            'B' to Color(0xFF23160D)
        )
        FishingTargetType.CHEST -> mapOf(
            'O' to Color(0xFF3A1F0D),
            'A' to Color(0xFFA05B28),
            'D' to Color(0xFF703A16),
            'Y' to Color(0xFFFFD54F)
        )
    }

    val rows = grid.size
    val cols = grid.first().length
    val cell = spriteSize / maxOf(rows, cols)
    val startX = center.x - (cols * cell) / 2f
    val startY = center.y - (rows * cell) / 2f

    for (r in 0 until rows) {
        val rowStr = grid[r]
        for (c in 0 until cols) {
            val col = palette[rowStr[c]] ?: continue
            scope.drawRect(
                color = col,
                topLeft = Offset(startX + c * cell, startY + r * cell),
                size = Size(cell + 0.5f, cell + 0.5f)
            )
        }
    }
}

// =============================================================================
// 2. MINIJUEGO: MEMORAMA DE SEMILLAS (4×3 = 12 CARTAS, SPRITES REALES)
// =============================================================================

private data class MemoryCardModel(
    val id: Int,
    val spriteName: String,
    val isFlipped: Boolean = false,
    val isMatched: Boolean = false
)

private val MEMORY_SPRITE_POOL = listOf(
    "crop_zanahoria",
    "crop_fresa",
    "crop_calabaza",
    "crop_mango_solar",
    "crop_loto_estelar",
    "crop_tomate",
    "crop_fruta_dragon",
    "crop_nochebuena",
    "pet_perrito",
    "pet_gato",
    "pet_reno",
    "pet_cerdito"
)

private fun buildShuffledMemoryDeck(random: Random = Random.Default): List<MemoryCardModel> {
    val chosenSix = MEMORY_SPRITE_POOL.shuffled(random).take(6)
    val doubled = (chosenSix + chosenSix).shuffled(random)
    return doubled.mapIndexed { idx, sprite ->
        MemoryCardModel(id = idx, spriteName = sprite)
    }
}

@Composable
fun MemoryMiniGameDialog(
    state: GameState,
    onConsumePlay: () -> Unit,
    onPlayCardFlipSfx: () -> Unit,
    onPlayMatchSfx: () -> Unit,
    onFinishMemory: (won: Boolean, moves: Int, remainingSeconds: Int) -> Unit,
    onClearOutcome: () -> Unit,
    onDismiss: () -> Unit
) {
    var isPlaying by remember { mutableStateOf(false) }
    var cards by remember { mutableStateOf(buildShuffledMemoryDeck()) }
    var firstSelectedId by remember { mutableStateOf<Int?>(null) }
    var pendingMismatchIds by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var moves by remember { mutableIntStateOf(0) }
    var remainingSeconds by remember { mutableIntStateOf(FarmGameEngine.MEMORY_DURATION_SECONDS) }

    val matchedPairs = cards.count { it.isMatched } / 2

    fun startNewRound() {
        if (state.memoryPlaysRemaining <= 0 || isPlaying) return
        onClearOutcome()
        onConsumePlay()
        cards = buildShuffledMemoryDeck()
        firstSelectedId = null
        pendingMismatchIds = null
        moves = 0
        remainingSeconds = FarmGameEngine.MEMORY_DURATION_SECONDS
        isPlaying = true
    }

    // Temporizador de 35 segundos mientras la partida está activa
    LaunchedEffect(isPlaying) {
        if (!isPlaying) return@LaunchedEffect
        while (isPlaying && remainingSeconds > 0) {
            delay(1_000L)
            if (!isPlaying) break
            remainingSeconds -= 1
            if (remainingSeconds <= 0) {
                isPlaying = false
                pendingMismatchIds = null
                firstSelectedId = null
                onFinishMemory(false, moves, 0)
            }
        }
    }

    // Voltear de nuevo cartas que no coinciden exactamente tras 600 ms
    LaunchedEffect(pendingMismatchIds) {
        val pair = pendingMismatchIds ?: return@LaunchedEffect
        delay(600L)
        cards = cards.map { card ->
            if (card.id == pair.first || card.id == pair.second) {
                card.copy(isFlipped = false)
            } else {
                card
            }
        }
        pendingMismatchIds = null
    }

    fun onCardClicked(cardId: Int) {
        if (!isPlaying || pendingMismatchIds != null) return
        val clicked = cards.firstOrNull { it.id == cardId } ?: return
        if (clicked.isFlipped || clicked.isMatched) return

        onPlayCardFlipSfx()
        val updated = cards.map { if (it.id == cardId) it.copy(isFlipped = true) else it }
        cards = updated

        val firstId = firstSelectedId
        if (firstId == null) {
            firstSelectedId = cardId
            return
        }

        moves += 1
        firstSelectedId = null
        val firstCard = updated.firstOrNull { it.id == firstId } ?: return

        if (firstCard.spriteName == clicked.spriteName) {
            onPlayMatchSfx()
            val matchedDeck = updated.map { card ->
                if (card.id == firstId || card.id == cardId) {
                    card.copy(isMatched = true, isFlipped = true)
                } else {
                    card
                }
            }
            cards = matchedDeck
            if (matchedDeck.all { it.isMatched }) {
                isPlaying = false
                onFinishMemory(true, moves, remainingSeconds)
            }
        } else {
            pendingMismatchIds = firstId to cardId
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xA61E1008))
            .clickable(onClick = { if (!isPlaying) onDismiss() }),
        contentAlignment = Alignment.Center
    ) {
        ParchmentPanel(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .fillMaxHeight(0.88f)
                .clickable(enabled = false) {},
            cornerRadius = 14.dp,
            contentPadding = PaddingValues(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Encabezado
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "🃏 Memorama de Semillas",
                            color = ParchmentText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Partidas: ${state.memoryPlaysRemaining}/${FarmGameEngine.MEMORY_MAX_PLAYS} • " +
                                if (state.memoryPlaysRemaining < FarmGameEngine.MEMORY_MAX_PLAYS) {
                                    "Recarga 3 en ${FarmGameEngine.formatTimer(state.memoryResetSecondsInt)}"
                                } else {
                                    "3 partidas cada 60 min • Bono Perfecto (>15s): +1 Sol ☀"
                                },
                            color = Color(0xFF6B4728),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    WoodPanel(
                        modifier = Modifier.size(30.dp),
                        cornerRadius = 7.dp,
                        contentPadding = PaddingValues(0.dp),
                        onClick = {
                            isPlaying = false
                            onDismiss()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cerrar",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Cuerpo horizontal: Panel izquierdo de stats/control + Cuadrícula 4×3 a la derecha
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Panel izquierdo (34%)
                    Column(
                        modifier = Modifier
                            .weight(0.34f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Temporizador 35s
                            val perfectWindow = remainingSeconds > FarmGameEngine.MEMORY_PERFECT_BONUS_THRESHOLD_SECONDS
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (perfectWindow) Color(0xFFFFF4C2) else Color(0xFFFFE4D6))
                                    .border(
                                        1.5.dp,
                                        if (perfectWindow) Color(0xFFD68B00) else Color(0xFFC62828),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "⏱️ ${remainingSeconds}s",
                                    color = ParchmentText,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = if (perfectWindow) "⭐ Bono Perfecto (+1 ☀) activo" else "Termina los 6 pares",
                                    color = if (perfectWindow) Color(0xFF8C5300) else Color(0xFF8C2D19),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    textAlign = TextAlign.Center
                                )
                            }

                            // Pares y Movimientos
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ParchmentLight)
                                    .border(1.5.dp, WoodOutline, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Pares: $matchedPairs/6",
                                    color = Color(0xFF2E7D32),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Movs: $moves",
                                    color = ParchmentText,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            state.lastMemoryOutcome?.let { outcome ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (outcome.won) Color(0xFFDFF6D8) else Color(0xFFFFE4D6))
                                        .border(
                                            1.5.dp,
                                            if (outcome.won) Color(0xFF2E7D32) else Color(0xFFC62828),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(7.dp)
                                ) {
                                    Text(
                                        text = outcome.message,
                                        color = ParchmentText,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }

                        val canPlay = state.memoryPlaysRemaining > 0 && !isPlaying
                        WoodPanel(
                            modifier = Modifier.fillMaxWidth(),
                            highlighted = canPlay,
                            contentPadding = PaddingValues(vertical = 10.dp),
                            onClick = { if (canPlay) startNewRound() }
                        ) {
                            Text(
                                text = when {
                                    isPlaying -> "🃏 Partida en curso..."
                                    state.memoryPlaysRemaining > 0 -> "🃏 Iniciar (${state.memoryPlaysRemaining}/${FarmGameEngine.MEMORY_MAX_PLAYS})"
                                    else -> "⏳ Recarga ${FarmGameEngine.formatTimer(state.memoryResetSecondsInt)}"
                                },
                                color = if (canPlay) CoinGold else Color(0xFFD7C7B2),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    // Cuadrícula 4 columnas × 3 filas (12 cartas = 6 pares)
                    Column(
                        modifier = Modifier
                            .weight(0.66f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF6B4222))
                            .border(2.dp, WoodOutline, RoundedCornerShape(10.dp))
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (row in 0 until 3) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                for (col in 0 until 4) {
                                    val idx = row * 4 + col
                                    val card = cards[idx]
                                    MemoryPixelCard(
                                        card = card,
                                        enabled = isPlaying && pendingMismatchIds == null,
                                        onClick = { onCardClicked(card.id) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MemoryPixelCard(
    card: MemoryCardModel,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val showFront = card.isFlipped || card.isMatched
    val borderColor = when {
        card.isMatched -> Color(0xFF43D95E)
        showFront -> CoinGold
        else -> WoodOutline
    }
    val bgColor = when {
        card.isMatched -> Color(0xFFE7FBE5)
        showFront -> ParchmentBg
        else -> Color(0xFF8B5326)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(if (card.isMatched) 2.5.dp else 1.8.dp, borderColor, RoundedCornerShape(8.dp))
            .clickable(enabled = enabled && !showFront, onClick = onClick)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        if (showFront) {
            if (card.isMatched) {
                // Brillo suave al quedar fija una pareja encontrada
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color(0x6643D95E), Color(0x0043D95E)),
                            center = Offset(size.width / 2f, size.height / 2f),
                            radius = size.minDimension * 0.62f
                        ),
                        radius = size.minDimension * 0.62f,
                        center = Offset(size.width / 2f, size.height / 2f)
                    )
                }
            }
            PixelSpriteImage(
                resourceName = card.spriteName,
                modifier = Modifier.fillMaxSize(0.84f),
                fallback = {
                    Text(
                        text = "🌱",
                        fontSize = 20.sp
                    )
                }
            )
        } else {
            // Reverso estilo madera pixel art con vetas y emblema solar
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawRect(Color(0xFF74421C), Offset(0f, h * 0.30f), Size(w, 2.5f))
                drawRect(Color(0xFF74421C), Offset(0f, h * 0.66f), Size(w, 2.5f))
                drawRect(Color(0xFFA86A36), Offset(2f, 2f), Size(w - 4f, 3f))
                val c = Offset(w / 2f, h / 2f)
                val r = size.minDimension * 0.19f
                drawCircle(Color(0xFF4A280E), radius = r + 2.5f, center = c)
                drawCircle(Color(0xFFFFD54F), radius = r, center = c)
                drawCircle(Color(0xFFFFF59D), radius = r * 0.45f, center = Offset(c.x - r * 0.2f, c.y - r * 0.2f))
            }
        }
    }
}
