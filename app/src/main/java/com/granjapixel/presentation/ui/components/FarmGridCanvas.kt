package com.granjapixel.presentation.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.granjapixel.data.SeedCatalog
import com.granjapixel.domain.engine.FarmGameEngine
import com.granjapixel.domain.model.CropMutation
import com.granjapixel.domain.model.FloatingPopup
import com.granjapixel.domain.model.GameState
import com.granjapixel.domain.model.GoldenEggPickup
import com.granjapixel.domain.model.GrowthVisualStage
import com.granjapixel.domain.model.PetType
import com.granjapixel.domain.model.SprinklerType
import com.granjapixel.domain.model.SurpriseGiftPickup
import com.granjapixel.domain.model.TileState
import com.granjapixel.domain.model.WeatherType
import com.granjapixel.presentation.ui.graphics.PixelGoldenEggIcon
import com.granjapixel.presentation.ui.graphics.PixelPetIcon
import com.granjapixel.presentation.ui.graphics.PixelSpriteLoader
import com.granjapixel.presentation.ui.graphics.PixelSprites
import com.granjapixel.presentation.ui.graphics.PixelSurpriseGiftIcon
import com.granjapixel.presentation.ui.graphics.WeatherEffectsOverlay
import com.granjapixel.presentation.ui.graphics.rememberPixelSprite
import com.granjapixel.presentation.ui.theme.CoinGold
import com.granjapixel.presentation.ui.theme.ParchmentBg
import com.granjapixel.presentation.ui.theme.ParchmentText
import com.granjapixel.presentation.ui.theme.ProgressGreen
import com.granjapixel.presentation.ui.theme.WoodOutline
import kotlin.math.roundToInt

/**
 * Escenario interactivo completo en vista Top-Down 3/4 con sprites Pixel Art reales (`FilterQuality.None`),
 * suelo dinámico (seco/húmedo/nevado), mutaciones con tinte + escala x1.35 Gigante y mascotas animadas.
 */
@Composable
fun FarmWorldViewport(
    state: GameState,
    onTileTap: (Int) -> Unit,
    onCollectGoldenEgg: (Long) -> Unit,
    onCollectSurpriseGift: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "farmGlow")
    val pulse by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    // Ciclo lineal 0..1: 0..0.5 camina hacia la derecha (+), 0.5..1 camina hacia la izquierda (-)
    val petWalkCycle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "petWalkCycle"
    )
    val rainbowPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rainbowPhase"
    )
    val petHop by infinite.animateFloat(
        initialValue = 0f,
        targetValue = -4.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(480, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "petHop"
    )

    val grassBitmap = rememberPixelSprite(PixelSpriteLoader.TILE_GRASS)

    Box(modifier = modifier.fillMaxSize()) {
        // 1. Fondo escénico 16-bit con tile_grass real (FilterQuality.None) + fallback
        Canvas(modifier = Modifier.fillMaxSize()) {
            PixelSprites.drawScenicFarmyard(this, grassBitmap = grassBitmap)
        }

        // 2. Cuadrícula interactiva autoajustable (6x4 -> 7x4 -> 7x5 -> 8x5 -> 8x6)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 56.dp, bottom = 66.dp, start = 70.dp, end = 118.dp),
            contentAlignment = Alignment.Center
        ) {
            val spacing = if (state.gridRows >= 6) 2.dp else 4.dp
            val totalHSpacing = spacing * (state.gridCols - 1)
            val totalVSpacing = spacing * (state.gridRows - 1)
            val maxTileW = (maxWidth - totalHSpacing) / state.gridCols
            val maxTileH = (maxHeight - totalVSpacing) / state.gridRows
            val tileSize = min(maxTileW, maxTileH).coerceAtLeast(24.dp)
            val compactMode = state.gridRows >= 5 || state.gridCols >= 8

            Column(
                verticalArrangement = Arrangement.spacedBy(spacing),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                for (r in 0 until state.gridRows) {
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing)) {
                        for (c in 0 until state.gridCols) {
                            val idx = r * state.gridCols + c
                            val tile = state.tiles.getOrNull(idx) ?: continue
                            val tilePopups = state.popups.filter { it.tileIndex == idx }
                            val coverageTier = FarmGameEngine
                                .bestSprinklerForTile(tile, state.tiles)?.tier ?: 0

                            FarmGridTile(
                                tile = tile,
                                weather = state.weather.type,
                                coverageTier = coverageTier,
                                compact = compactMode,
                                pulse = pulse,
                                rainbowPhase = rainbowPhase,
                                popups = tilePopups,
                                onClick = { onTileTap(idx) },
                                modifier = Modifier.size(tileSize)
                            )
                        }
                    }
                }
            }
        }

        // 3. Mascotas equipadas (hasta 3) paseando con flip horizontal según dirección + rebote vertical
        state.equippedPets.forEachIndexed { slotIdx, pet ->
            val phase = (petWalkCycle + slotIdx * 0.33f) % 1f
            val movingRight = phase < 0.5f
            val triangle = if (movingRight) (phase * 4f - 1f) else (3f - phase * 4f) // -1..+1
            val strollDp = triangle * 12f
            val flipX = !movingRight

            val (alignment, xOff, yOff) = when (slotIdx) {
                0 -> Triple(Alignment.CenterStart, (14f + strollDp * 0.55f).dp, (-10f + petHop).dp)
                1 -> Triple(Alignment.BottomEnd, (-118f + strollDp * 0.60f).dp, (-78f + petHop).dp)
                else -> Triple(Alignment.TopEnd, (-34f + strollDp * 0.50f).dp, (74f + petHop).dp)
            }

            RoamPetActor(
                pet = pet,
                flipX = flipX,
                modifier = Modifier
                    .align(alignment)
                    .offset(x = xOff, y = yOff)
            )
        }

        // 4. Huevos dorados tocables generados por la Gallina Ponadora (obj_golden_egg)
        state.goldenEggPickups.forEach { pickup ->
            val eggX = (18 + pickup.slotIndex * 38).dp
            GoldenEggPickupButton(
                pickup = pickup,
                bobDp = petHop,
                onClick = { onCollectGoldenEgg(pickup.id) },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = eggX, bottom = 74.dp)
            )
        }

        // 4b. Regalo Sorpresa tocable generado cada 90s por el Reno Festivo (obj_gift_box)
        state.activeSurpriseGift?.let { gift ->
            SurpriseGiftPickupButton(
                gift = gift,
                bobDp = petHop,
                onClick = onCollectSurpriseGift,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 18.dp, top = 74.dp)
            )
        }

        // 5. Capa de VFX climáticos
        WeatherEffectsOverlay(weather = state.weather.type)
    }
}

@Composable
private fun SurpriseGiftPickupButton(
    gift: SurpriseGiftPickup,
    bobDp: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .offset(y = bobDp.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFFB3242D))
                .border(1.5.dp, CoinGold, RoundedCornerShape(6.dp))
                .padding(horizontal = 5.dp, vertical = 1.dp)
        ) {
            Text(
                text = "🎁 ${gift.remainingSecondsInt}s",
                color = CoinGold,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        PixelSurpriseGiftIcon(modifier = Modifier.size(40.dp))
    }
}

@Composable
private fun GoldenEggPickupButton(
    pickup: GoldenEggPickup,
    bobDp: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .offset(y = bobDp.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(CoinGold)
                .border(1.5.dp, WoodOutline, RoundedCornerShape(6.dp))
                .padding(horizontal = 4.dp, vertical = 1.dp)
        ) {
            Text(
                text = "+${pickup.coinsReward}",
                color = ParchmentText,
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        PixelGoldenEggIcon(modifier = Modifier.size(36.dp))
    }
}

@Composable
private fun RoamPetActor(
    pet: PetType,
    flipX: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(ParchmentBg)
                .border(1.5.dp, WoodOutline, RoundedCornerShape(6.dp))
                .padding(horizontal = 5.dp, vertical = 1.dp)
        ) {
            Text(
                text = "🐾 ${pet.badgeText}",
                color = ParchmentText,
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        PixelPetIcon(pet = pet, flipX = flipX, modifier = Modifier.size(46.dp))
    }
}

@Composable
private fun FarmGridTile(
    tile: TileState,
    weather: WeatherType,
    coverageTier: Int,
    compact: Boolean,
    pulse: Float,
    rainbowPhase: Float,
    popups: List<FloatingPopup>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val def = tile.seedId?.let { SeedCatalog.getById(it) }
    val weightScale = if (def != null && tile.rolledWeightKg != null) {
        val ratio = ((tile.rolledWeightKg - def.minWeightKg) /
            (def.maxWeightKg - def.minWeightKg).coerceAtLeast(0.1)).toFloat()
        (0.92f + ratio.coerceIn(0f, 1.4f) * 0.14f)
    } else {
        1f
    }

    val effectiveCoverage = if (tile.hasSprinkler) tile.sprinklerType!!.tier else coverageTier
    val soilResName = PixelSpriteLoader.soilSpriteName(
        isWatered = tile.isWatered,
        hasSprinklerCoverage = effectiveCoverage > 0,
        weather = weather
    )
    val soilBitmap = rememberPixelSprite(soilResName)
    val sprinklerBitmap = if (tile.hasSprinkler) rememberPixelSprite(PixelSpriteLoader.OBJ_SPRINKLER) else null
    val cropResName = def?.let { PixelSpriteLoader.cropSpriteName(it.spriteId, tile.visualStage) }
    val cropBitmap = rememberPixelSprite(cropResName)

    Box(
        modifier = modifier.clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val side = size.minDimension
            val center = Offset(size.width / 2f, size.height / 2f)
            val topLeft = Offset((size.width - side) / 2f, (size.height - side) / 2f)

            // 1. Terreno de casilla (tile_soil_dry / tile_soil_wet / tile_soil_snow con FilterQuality.None)
            if (soilBitmap != null) {
                with(PixelSpriteLoader) {
                    drawCrispSprite(
                        bitmap = soilBitmap,
                        center = center,
                        maxSide = side,
                        fillExactSquare = true
                    )
                }
                val highlightBorder = when {
                    tile.isMature && tile.mutations.isNotEmpty() -> Color(0xFFFFE066)
                    effectiveCoverage >= 2 -> Color(0xFF7CEEFF)
                    effectiveCoverage == 1 -> Color(0xFF63B3ED)
                    else -> Color(0x664A2B14)
                }
                drawRect(
                    color = highlightBorder,
                    topLeft = topLeft,
                    size = Size(side, side),
                    style = Stroke(width = if (effectiveCoverage > 0 || (tile.isMature && tile.mutations.isNotEmpty())) 2.6f else 1.2f)
                )
            } else {
                PixelSprites.drawTilledSoilTile(
                    scope = this,
                    topLeft = topLeft,
                    tileSize = side,
                    isWatered = tile.isWatered,
                    isHighlighted = tile.isMature && tile.mutations.isNotEmpty(),
                    sprinklerCoverageTier = effectiveCoverage
                )
            }

            // 2. Aspersor o Cultivo (real PNG con FilterQuality.None + fallback procedural)
            when {
                tile.hasSprinkler -> {
                    val spType = tile.sprinklerType!!
                    if (sprinklerBitmap != null) {
                        val isMaster = spType == SprinklerType.MASTER
                        if (isMaster) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(Color(0x6680F8FF), Color(0x0080F8FF)),
                                    center = center,
                                    radius = side * 0.52f
                                ),
                                radius = side * 0.52f,
                                center = center
                            )
                        }
                        with(PixelSpriteLoader) {
                            drawCrispSprite(
                                bitmap = sprinklerBitmap,
                                center = center,
                                maxSide = side * 0.88f,
                                colorFilter = if (isMaster) {
                                    ColorFilter.tint(Color(0x3DFFD447), BlendMode.SrcAtop)
                                } else null
                            )
                        }
                    } else {
                        PixelSprites.drawSprinklerSprite(
                            scope = this,
                            type = spType,
                            center = center,
                            baseSize = side * 0.85f,
                            pulse = pulse
                        )
                    }
                }
                def != null -> {
                    if (cropBitmap != null) {
                        val isGiant = CropMutation.GIANT in tile.mutations
                        val stageScale = when {
                            tile.visualStage != GrowthVisualStage.MATURE -> 0.86f
                            isGiant -> 1.35f // Escala x1.35 para mutación Gigante
                            else -> weightScale.coerceIn(0.90f, 1.12f)
                        }
                        val drawSize = side * 0.88f * stageScale
                        if (tile.mutations.isNotEmpty() && tile.visualStage == GrowthVisualStage.MATURE) {
                            PixelSprites.drawMutationOverlay(this, center, drawSize, tile.mutations, pulse)
                        }
                        val tintFilter = if (tile.visualStage == GrowthVisualStage.MATURE) {
                            PixelSpriteLoader.mutationColorFilter(tile.mutations, rainbowPhase)
                        } else {
                            null
                        }
                        with(PixelSpriteLoader) {
                            drawCrispSprite(
                                bitmap = cropBitmap,
                                center = Offset(center.x, center.y - side * 0.04f),
                                maxSide = drawSize,
                                colorFilter = tintFilter
                            )
                        }
                    } else {
                        PixelSprites.drawCropSprite(
                            scope = this,
                            spriteId = def.spriteId,
                            stage = tile.visualStage,
                            center = center,
                            baseSize = side * 0.86f,
                            mutations = tile.mutations,
                            weightScaleFactor = weightScale,
                            pulse = pulse
                        )
                    }
                }
            }
        }

        val timerFont = if (compact) 7.sp else 8.sp

        // Temporizador para aspersor activo
        if (tile.hasSprinkler) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 1.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xCC133A5C))
                    .padding(horizontal = 3.dp, vertical = 0.5.dp)
            ) {
                Text(
                    text = FarmGameEngine.formatTimer(tile.sprinklerRemainingInt),
                    color = Color(0xFFB5F9FF),
                    fontSize = timerFont,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        // Temporizador de crecimiento + barra verde para cultivos creciendo
        if (def != null && !tile.isMature) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 3.dp, vertical = 1.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xCC2C1A0E))
                        .padding(horizontal = 3.dp, vertical = 0.5.dp)
                ) {
                    Text(
                        text = FarmGameEngine.formatTimer(tile.remainingSeconds),
                        color = Color.White,
                        fontSize = timerFont,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .height(if (compact) 3.dp else 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFF3E2411))
                        .border(0.5.dp, Color.Black, RoundedCornerShape(2.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(tile.progress.coerceIn(0.04f, 1f))
                            .background(if (tile.isWatered || coverageTier > 0) Color(0xFF56CCF2) else ProgressGreen)
                    )
                }
            }
        }

        // Etiqueta sobre cultivos mutados maduros (muestra suma controlada de multiplicadores)
        if (def != null && tile.isMature && tile.mutations.isNotEmpty()) {
            val multSum = CropMutation.sumMultiplier(tile.mutations).roundToInt()
            val topMut = tile.mutations.maxByOrNull { it.valueMultiplier }!!
            val badgeText = if (compact) {
                "x$multSum"
            } else if (tile.mutations.size == 1) {
                "${topMut.displayName} x$multSum"
            } else {
                "${topMut.displayName}+${tile.mutations.size - 1} x$multSum"
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-5).dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(ParchmentBg)
                    .border(1.2.dp, WoodOutline, RoundedCornerShape(5.dp))
                    .padding(horizontal = 3.dp, vertical = 0.5.dp)
            ) {
                Text(
                    text = badgeText,
                    color = ParchmentText,
                    fontSize = if (compact) 7.sp else 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Insignia de polinización de Abeja Reina (siguiente fruto doble x2)
        if (tile.isPollinated && def != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(RoundedCornerShape(5.dp))
                    .background(CoinGold)
                    .border(1.dp, WoodOutline, RoundedCornerShape(5.dp))
                    .padding(horizontal = 3.dp, vertical = 0.5.dp)
            ) {
                Text(
                    text = "🐝×2",
                    color = ParchmentText,
                    fontSize = 7.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        // Pop-ups flotantes animados al cosechar o activar habilidad de mascota
        popups.forEach { popup ->
            FloatingHarvestPopupView(
                popup = popup,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Composable
private fun FloatingHarvestPopupView(
    popup: FloatingPopup,
    modifier: Modifier = Modifier
) {
    val riseAnim = remember(popup.id) { Animatable(0f) }
    LaunchedEffect(popup.id) {
        riseAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2200, easing = FastOutSlowInEasing)
        )
    }

    val yOffsetDp = (-10f - riseAnim.value * 44f).dp
    val alphaValue = (1f - (riseAnim.value - 0.6f).coerceAtLeast(0f) * 2.5f).coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .offset(y = yOffsetDp)
            .alpha(alphaValue),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (popup.isNewWeightRecord) {
            Text(
                text = "⚖️ ¡NUEVO RÉCORD!",
                color = CoinGold,
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xDD432312))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(if (popup.isMutated) Color(0xFFFFF4C2) else ParchmentBg)
                .border(
                    width = 1.5.dp,
                    color = if (popup.isMutated) Color(0xFFD68B00) else WoodOutline,
                    shape = RoundedCornerShape(6.dp)
                )
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = popup.coinsText + if (popup.solesGained > 0) " • +${popup.solesGained}☀" else "",
                    color = Color(0xFF9E5A00),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
                Text(
                    text = popup.detailText,
                    color = ParchmentText,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
