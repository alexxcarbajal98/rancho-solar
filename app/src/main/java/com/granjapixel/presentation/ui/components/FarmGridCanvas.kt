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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.granjapixel.data.SeedCatalog
import com.granjapixel.domain.engine.FarmGameEngine
import com.granjapixel.domain.model.CropMutation
import com.granjapixel.domain.model.FloatingPopup
import com.granjapixel.domain.model.GameState
import com.granjapixel.domain.model.GoldenEggPickup
import com.granjapixel.domain.model.GrowthVisualStage
import com.granjapixel.domain.model.PetMutation
import com.granjapixel.domain.model.PetType
import com.granjapixel.domain.model.SprinklerType
import com.granjapixel.domain.model.SurpriseGiftPickup
import com.granjapixel.domain.model.TileState
import com.granjapixel.domain.model.WeatherType
import com.granjapixel.presentation.ui.graphics.PixelGoldenEggIcon
import com.granjapixel.presentation.ui.graphics.PixelPetIcon
import com.granjapixel.presentation.ui.graphics.PixelSpriteImage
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Escenario interactivo completo estilo Stardew Valley en orientación horizontal (16:9):
 * - Estaciones tocables en el mapa: Banco de Herramientas (`env_tool_shed`), Baúl/Cofre de Inventario
 *   (`env_shipping_bin`) y Puesto de Tienda (`env_shop_stall`).
 * - Bloques de parcelas limpios (3x3 / 3x4 / 4x3) adaptados dinámicamente de 6x4 a 8x6.
 * - Mutaciones con aura brillante, partículas, escala Gigante y globos de peso/multiplicador.
 * - Mascotas paseando libremente por la granja.
 */
@Composable
fun FarmWorldViewport(
    state: GameState,
    onTileTap: (Int) -> Unit,
    onOpenInventory: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenTools: () -> Unit,
    onOpenFishing: () -> Unit = {},
    onCollectGoldenEgg: (Long) -> Unit,
    onCollectSurpriseGift: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "farmWorldAnim")
    val pulse by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    // Ciclo suave 0..1 para el paseo libre de mascotas por caminos y praderas
    val petWalkCycle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = LinearEasing),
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
        targetValue = -4f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "petHop"
    )
    // Salto 20% más rápido (350ms vs 420ms) para mascotas con mutación FRENETICA
    val freneticPetHop by infinite.animateFloat(
        initialValue = 0f,
        targetValue = -5f,
        animationSpec = infiniteRepeatable(
            animation = tween(350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "freneticPetHop"
    )

    // Sprites reales de entorno (FilterQuality.None + fallback automático)
    val grassBitmap = rememberPixelSprite(PixelSpriteLoader.TILE_GRASS)
    val farmDirtBitmap = rememberPixelSprite(PixelSpriteLoader.TILE_FARM_DIRT)
    val dirtPathBitmap = rememberPixelSprite(PixelSpriteLoader.TILE_DIRT_PATH)
    val waterBitmap = rememberPixelSprite(PixelSpriteLoader.TILE_WATER)
    val houseBitmap = rememberPixelSprite(PixelSpriteLoader.ENV_HOUSE)
    val treeBitmap = rememberPixelSprite(PixelSpriteLoader.ENV_TREE)
    val blossomTreeBitmap = rememberPixelSprite(PixelSpriteLoader.ENV_BLOSSOM_TREE)
    val fenceBitmap = rememberPixelSprite(PixelSpriteLoader.ENV_FENCE)
    val fenceVBitmap = rememberPixelSprite(PixelSpriteLoader.ENV_FENCE_V)
    val wellBitmap = rememberPixelSprite(PixelSpriteLoader.ENV_WELL)
    val beehiveBitmap = rememberPixelSprite(PixelSpriteLoader.ENV_BEEHIVE)
    val shippingBinBitmap = rememberPixelSprite(PixelSpriteLoader.ENV_SHIPPING_BIN)
    val farmerBitmap = rememberPixelSprite(PixelSpriteLoader.ENV_FARMER)

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val worldW = maxWidth
        val worldH = maxHeight

        // Factor de expansión 0f (6x4) -> 0.5f (7x5) -> 1f (8x6)
        val colExp = ((state.gridCols - 6f) / 2f).coerceIn(0f, 1f)
        val rowExp = ((state.gridRows - 4f) / 2f).coerceIn(0f, 1f)

        // 1. Mapa completo de granja estilo Stardew Valley (vallas, pozo, colmenas y granjero se abren en 8x6)
        Canvas(modifier = Modifier.fillMaxSize()) {
            PixelSprites.drawScenicFarmyard(
                scope = this,
                gridCols = state.gridCols,
                gridRows = state.gridRows,
                grassBitmap = grassBitmap,
                farmDirtBitmap = farmDirtBitmap,
                dirtPathBitmap = dirtPathBitmap,
                waterBitmap = waterBitmap,
                houseBitmap = houseBitmap,
                treeBitmap = treeBitmap,
                blossomTreeBitmap = blossomTreeBitmap,
                fenceBitmap = fenceBitmap,
                fenceVBitmap = fenceVBitmap,
                wellBitmap = wellBitmap,
                beehiveBitmap = beehiveBitmap,
                shippingBinBitmap = shippingBinBitmap,
                farmerBitmap = farmerBitmap
            )
        }

        // 2. Bloques limpios de parcelas integrados directo en la tierra dorada (espacio dinámico en 6x4 -> 8x6)
        val farmStart = worldW * (0.182f - colExp * 0.076f)   // 18.2% -> 10.6% (despeja la valla izq en 6.3%)
        val farmEnd = worldW * (0.292f - colExp * 0.096f)     // 29.2% -> 19.6% (despeja el pozo der en 87.2%)
        val farmTop = (worldH * (0.375f - rowExp * 0.062f)).coerceAtLeast(98.dp)
        val farmBottom = (worldH * (0.145f - rowExp * 0.015f)).coerceAtLeast(52.dp)

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = farmStart, end = farmEnd, top = farmTop, bottom = farmBottom),
            contentAlignment = Alignment.Center
        ) {
            val cols = state.gridCols
            val rows = state.gridRows
            val leftCols = (cols + 1) / 2
            val splitRow = if (rows >= 5) rows / 2 else -1

            val innerGap = if (rows >= 6) 1.5.dp else 2.dp
            val centerPathGap = (worldW * (0.028f - colExp * 0.010f)).coerceIn(9.dp, 22.dp)
            val rowBlockGap = if (splitRow > 0) (if (rows >= 6) 6.dp else 9.dp) else 0.dp

            val totalHGaps = innerGap * (cols - 2).coerceAtLeast(0) + centerPathGap
            val totalVGaps = innerGap * (rows - 1 - if (splitRow > 0) 1 else 0).coerceAtLeast(0) + rowBlockGap

            val maxTileW = (maxWidth - totalHGaps) / cols
            val maxTileH = (maxHeight - totalVGaps) / rows
            val tileSize = min(maxTileW, maxTileH).coerceAtLeast(22.dp)
            val compactMode = rows >= 5 || cols >= 8

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                for (r in 0 until rows) {
                    if (r > 0) {
                        Spacer(modifier = Modifier.height(if (r == splitRow) rowBlockGap else innerGap))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        for (c in 0 until cols) {
                            if (c > 0) {
                                Spacer(modifier = Modifier.width(if (c == leftCols) centerPathGap else innerGap))
                            }
                            val idx = r * cols + c
                            val tile = state.tiles.getOrNull(idx) ?: continue
                            val tilePopups = state.popups.filter { it.tileIndex == idx }
                            val coverageTier = FarmGameEngine
                                .bestSprinklerForTile(tile, state.tiles)?.tier ?: 0
                            val isGiantTile = tile.isMature && CropMutation.GIANT in tile.mutations

                            FarmGridTile(
                                tile = tile,
                                weather = state.weather.type,
                                coverageTier = coverageTier,
                                compact = compactMode,
                                pulse = pulse,
                                rainbowPhase = rainbowPhase,
                                popups = tilePopups,
                                onClick = { onTileTap(idx) },
                                modifier = Modifier
                                    .size(tileSize)
                                    .zIndex(if (isGiantTile || tilePopups.isNotEmpty()) 3f else 1f)
                            )
                        }
                    }
                }
            }
        }

        // 2b. Estaciones interactivas tocables directo en el mapa de la granja
        val stationW = (worldW * 0.115f).coerceIn(66.dp, 108.dp)
        val stationH = (worldH * 0.175f).coerceIn(52.dp, 86.dp)
        // Banco/Cobertizo de Herramientas (arriba a la izquierda, sobre las colmenas/valla)
        InteractiveFarmStation(
            resourceName = PixelSpriteLoader.ENV_TOOL_SHED,
            label = "🛠 Herramientas",
            width = stationW,
            height = stationH,
            onClick = onOpenTools,
            modifier = Modifier
                .offset(
                    x = worldW * 0.175f - stationW / 2,
                    y = worldH * (0.148f - rowExp * 0.015f) - stationH * 0.35f
                )
                .zIndex(5f)
        )
        // Baúl y Cofre de Inventario (césped superior derecho junto a la cabaña)
        InteractiveFarmStation(
            resourceName = PixelSpriteLoader.ENV_SHIPPING_BIN,
            label = "📦 Inventario",
            badgeCount = state.harvestedInventory.size,
            width = stationW,
            height = stationH * 0.90f,
            onClick = onOpenInventory,
            modifier = Modifier
                .offset(
                    x = worldW * 0.678f - stationW / 2,
                    y = worldH * (0.175f - rowExp * 0.015f) - stationH * 0.30f
                )
                .zIndex(5f)
        )
        // Puesto de Tienda de Semillas (césped superior derecho, a la derecha del baúl)
        InteractiveFarmStation(
            resourceName = PixelSpriteLoader.ENV_SHOP_STALL,
            label = "🛒 Tienda",
            width = stationW * 1.06f,
            height = stationH,
            onClick = onOpenShop,
            modifier = Modifier
                .offset(
                    x = worldW * 0.855f - stationW / 2,
                    y = worldH * (0.165f - rowExp * 0.015f) - stationH * 0.35f
                )
                .zIndex(5f)
        )

        // 3. Mascotas paseando libremente acompañando la nueva posición de la valla y el pozo
        state.equippedPets.forEachIndexed { slotIdx, pet ->
            val route = petPatrolPosition(slotIdx, (petWalkCycle + slotIdx * 0.27f) % 1f, colExp, rowExp)
            val petSize = (worldH * (0.115f - rowExp * 0.018f)).coerceIn(32.dp, 48.dp)
            val periodicBubble = ((petWalkCycle * 3f + slotIdx * 0.9f) % 3f) < 1.35f
            val mutation = state.petMutationOf(pet)
            val hopOffsetDp = when (mutation) {
                PetMutation.FRENETICA -> freneticPetHop.dp
                PetMutation.ESPECTRAL -> 0.dp // Flotación senoidal suave dibujada dentro de PixelPetIcon
                else -> petHop.dp
            }

            RoamPetActor(
                pet = pet,
                mutation = mutation,
                flipX = route.facingLeft,
                showBubble = periodicBubble,
                petSize = petSize,
                modifier = Modifier
                    .offset(
                        x = worldW * route.xFraction - petSize / 2,
                        y = worldH * route.yFraction - petSize / 2 + hopOffsetDp
                    )
                    .zIndex(5f)
            )
        }

        // 4. Huevos dorados tocables generados por la Gallina Ponadora
        state.goldenEggPickups.forEach { pickup ->
            val eggX = worldW * ((0.042f - colExp * 0.018f) + pickup.slotIndex * 0.032f)
            val eggY = worldH * 0.58f
            GoldenEggPickupButton(
                pickup = pickup,
                bobDp = petHop,
                onClick = { onCollectGoldenEgg(pickup.id) },
                modifier = Modifier
                    .offset(x = eggX, y = eggY)
                    .zIndex(6f)
            )
        }

        // 2c. Estanque interactivo para Pesca en el Estanque (ícono flotante de anzuelo/pez sobre el agua)
        val pondHitW = (worldW * 0.136f).coerceIn(58.dp, 120.dp)
        val pondHitH = (worldH * 0.145f).coerceIn(46.dp, 90.dp)
        Box(
            modifier = Modifier
                .offset(
                    x = worldW * 0.842f,
                    y = worldH * (0.335f - rowExp * 0.015f)
                )
                .size(width = pondHitW, height = pondHitH)
                .clickable(onClick = onOpenFishing)
                .zIndex(5f),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .offset(y = (petHop * 0.7f).dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color(0xE6154C75))
                    .border(
                        width = 1.5.dp,
                        color = if (state.fishingCastsRemaining > 0) CoinGold else Color(0xFFB0BEC5),
                        shape = RoundedCornerShape(7.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "🎣🐟 ${state.fishingCastsRemaining}/${FarmGameEngine.FISHING_MAX_CASTS}",
                    color = if (state.fishingCastsRemaining > 0) CoinGold else Color(0xFFE0E0E0),
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }

        // 4b. Regalo Sorpresa tocable del Reno Festivo (orilla libre junto al baúl/estanque)
        state.activeSurpriseGift?.let { gift ->
            SurpriseGiftPickupButton(
                gift = gift,
                bobDp = petHop,
                onClick = onCollectSurpriseGift,
                modifier = Modifier
                    .offset(x = worldW * 0.745f, y = worldH * 0.31f)
                    .zIndex(6f)
            )
        }

        // 5. Capa de VFX climáticos
        WeatherEffectsOverlay(weather = state.weather.type)
    }
}

@Composable
private fun InteractiveFarmStation(
    resourceName: String,
    label: String,
    width: Dp,
    height: Dp,
    onClick: () -> Unit,
    badgeCount: Int = 0,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            PixelSpriteImage(
                resourceName = resourceName,
                modifier = Modifier.size(width = width, height = height),
                fallback = {
                    Box(
                        modifier = Modifier
                            .size(width = width * 0.8f, height = height * 0.7f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF8E5122))
                            .border(2.dp, WoodOutline, RoundedCornerShape(6.dp))
                    )
                }
            )
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE53935))
                        .border(1.5.dp, CoinGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (badgeCount > 99) "99" else "$badgeCount",
                        color = Color.White,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .offset(y = (-4).dp)
                .clip(RoundedCornerShape(5.dp))
                .background(ParchmentBg.copy(alpha = 0.95f))
                .border(1.2.dp, WoodOutline, RoundedCornerShape(5.dp))
                .padding(horizontal = 5.dp, vertical = 1.dp)
        ) {
            Text(
                text = label,
                color = ParchmentText,
                fontSize = 7.5.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
        }
    }
}

private data class PetRoamSample(
    val xFraction: Float,
    val yFraction: Float,
    val facingLeft: Boolean
)

/**
 * Trayectorias naturales para mascotas que acompañan el desplazamiento de la valla y el pozo en 8x6:
 * - Mascota 0: paseando justo fuera de la valla izquierda.
 * - Mascota 1: relajándose junto al pozo de piedra derecho.
 * - Mascota 2: recorriendo el corredor superior derecho libre de cultivos.
 */
private fun petPatrolPosition(slotIdx: Int, t: Float, colExp: Float, rowExp: Float): PetRoamSample {
    val wellX = 0.782f + colExp * 0.090f
    val wellY = 0.585f - rowExp * 0.035f
    val leftBaseX = 0.060f - colExp * 0.028f
    val waypoints: List<Pair<Float, Float>> = when (slotIdx % 3) {
        0 -> listOf(
            leftBaseX to 0.50f,
            (leftBaseX + 0.022f) to 0.52f,
            (leftBaseX + 0.010f) to 0.59f,
            leftBaseX to 0.50f
        )
        1 -> listOf(
            (wellX - 0.010f) to (wellY + 0.135f),
            (wellX + 0.030f) to (wellY + 0.145f),
            (wellX + 0.012f) to (wellY + 0.115f),
            (wellX - 0.010f) to (wellY + 0.135f)
        )
        else -> listOf(
            (0.64f + colExp * 0.14f) to (0.34f - rowExp * 0.04f),
            (0.80f + colExp * 0.10f) to (0.35f - rowExp * 0.04f),
            (0.72f + colExp * 0.13f) to (0.37f - rowExp * 0.04f),
            (0.64f + colExp * 0.14f) to (0.34f - rowExp * 0.04f)
        )
    }
    val segments = waypoints.size - 1
    val scaled = (t.coerceIn(0f, 0.9999f)) * segments
    val segIdx = scaled.toInt().coerceIn(0, segments - 1)
    val localT = scaled - segIdx
    val (x0, y0) = waypoints[segIdx]
    val (x1, y1) = waypoints[segIdx + 1]
    val x = x0 + (x1 - x0) * localT
    val y = y0 + (y1 - y0) * localT
    val facingLeft = (x1 - x0) < -0.002f
    return PetRoamSample(x, y, facingLeft)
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
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        PixelSurpriseGiftIcon(modifier = Modifier.size(36.dp))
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
        PixelGoldenEggIcon(modifier = Modifier.size(34.dp))
    }
}

@Composable
private fun RoamPetActor(
    pet: PetType,
    mutation: PetMutation,
    flipX: Boolean,
    showBubble: Boolean,
    petSize: Dp,
    modifier: Modifier = Modifier
) {
    var pinnedBubble by remember(pet) { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val bubbleVisible = showBubble || pinnedBubble
    val bubbleText = if (mutation != PetMutation.NORMAL) {
        "${pet.badgeText} • ${mutation.displayName}"
    } else {
        pet.badgeText
    }

    Column(
        modifier = modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = { pinnedBubble = !pinnedBubble }
        ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (bubbleVisible) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(ParchmentBg.copy(alpha = 0.94f))
                    .border(
                        width = if (mutation != PetMutation.NORMAL) 1.5.dp else 1.2.dp,
                        color = if (mutation != PetMutation.NORMAL) Color(mutation.colorHex) else WoodOutline,
                        shape = RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = bubbleText,
                    color = ParchmentText,
                    fontSize = 7.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        } else {
            Spacer(modifier = Modifier.height(14.dp))
        }
        PixelPetIcon(
            pet = pet,
            flipX = flipX,
            mutation = mutation,
            modifier = Modifier.size(petSize)
        )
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

            // 1. Suelo integrado directamente en el terreno del mapa (sin marco tipo tarjeta)
            if (soilBitmap != null) {
                with(PixelSpriteLoader) {
                    drawCrispSprite(
                        bitmap = soilBitmap,
                        center = center,
                        maxSide = side,
                        fillExactSquare = true
                    )
                }
                // Sólo contorno sutil cuando hay aspersor activo o cultivo mutado listo
                when {
                    tile.isMature && tile.mutations.isNotEmpty() -> {
                        val topMut = tile.mutations.maxByOrNull { it.valueMultiplier }!!
                        drawRect(
                            color = Color(topMut.badgeColorHex).copy(alpha = 0.85f),
                            topLeft = topLeft,
                            size = Size(side, side),
                            style = Stroke(width = 2.0f)
                        )
                    }
                    effectiveCoverage >= 2 -> {
                        drawRect(
                            color = Color(0xAA7CEEFF),
                            topLeft = topLeft,
                            size = Size(side, side),
                            style = Stroke(width = 1.6f)
                        )
                    }
                    effectiveCoverage == 1 -> {
                        drawRect(
                            color = Color(0x8863B3ED),
                            topLeft = topLeft,
                            size = Size(side, side),
                            style = Stroke(width = 1.2f)
                        )
                    }
                }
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

            // 2. Aspersor o Cultivo (real PNG con FilterQuality.None + VFX de mutación)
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
                        // Chorritos de agua en arco estilo Stardew rociando el área 3x3
                        val sprayPhase = (rainbowPhase * 3f) % 1f
                        val sprayDirs = listOf(-1f to -0.6f, 1f to -0.6f, -0.8f to 0.4f, 0.8f to 0.4f)
                        sprayDirs.forEach { (dx, dy) ->
                            for (drop in 1..3) {
                                val dist = ((drop / 3f + sprayPhase) % 1f) * side * 0.82f
                                val arcY = -sin(((drop / 3f + sprayPhase) % 1f) * PI.toFloat()) * side * 0.34f
                                drawCircle(
                                    color = Color(0xCC9BE9FF),
                                    radius = (side * 0.045f).coerceAtLeast(1.8f),
                                    center = Offset(
                                        center.x + dx * dist,
                                        center.y - side * 0.14f + dy * dist * 0.45f + arcY
                                    )
                                )
                            }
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
                        val isMature = tile.visualStage == GrowthVisualStage.MATURE
                        val stageScale = when {
                            !isMature -> 0.86f
                            isGiant -> 1.44f // Cultivo Gigante ocupa más espacio visual con presencia real
                            else -> weightScale.coerceIn(0.92f, 1.16f)
                        }
                        val drawSize = side * 0.88f * stageScale

                        // Sombra marcada debajo del cultivo (especialmente notable en Gigante)
                        if (isMature) {
                            val shadowW = side * if (isGiant) 0.94f else 0.58f
                            val shadowH = side * if (isGiant) 0.30f else 0.18f
                            drawOval(
                                color = Color(if (isGiant) 0x7A241106 else 0x45241106),
                                topLeft = Offset(center.x - shadowW / 2f, center.y + side * 0.22f),
                                size = Size(shadowW, shadowH)
                            )
                        }

                        // Halo de brillo y destellos orbitando para cultivos mutados maduros
                        if (tile.mutations.isNotEmpty() && isMature) {
                            PixelSprites.drawMutationOverlay(this, center, drawSize, tile.mutations, pulse)
                            val sparkleAngle = rainbowPhase * 2f * PI.toFloat()
                            val orbR = drawSize * 0.44f
                            val sx = center.x + cos(sparkleAngle) * orbR
                            val sy = center.y + sin(sparkleAngle) * orbR * 0.65f
                            drawCircle(
                                color = Color.White.copy(alpha = 0.90f * pulse),
                                radius = (side * 0.06f).coerceAtLeast(2f),
                                center = Offset(sx, sy)
                            )
                        }

                        val tintFilter = if (isMature) {
                            PixelSpriteLoader.mutationColorFilter(tile.mutations, rainbowPhase)
                        } else {
                            null
                        }
                        val yLift = if (isGiant && isMature) side * 0.15f else side * 0.05f
                        with(PixelSpriteLoader) {
                            drawCrispSprite(
                                bitmap = cropBitmap,
                                center = Offset(center.x, center.y - yLift),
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

        val timerFont = if (compact) 7.sp else 7.5.sp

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
                    .padding(horizontal = 2.dp, vertical = 1.dp),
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

        // Etiqueta tipo globo pergamino arriba del cultivo mutado (ej. ★ DORADO x5 (12 kg))
        if (def != null && tile.isMature && tile.mutations.isNotEmpty()) {
            val multSum = CropMutation.sumMultiplier(tile.mutations).roundToInt()
            val topMut = tile.mutations.maxByOrNull { it.valueMultiplier }!!
            val shortLabel = mutationShortLabel(topMut)
            val weightTag = tile.rolledWeightKg?.let { " (${it.roundToInt().coerceAtLeast(1)} kg)" } ?: ""
            val iconPrefix = when (topMut) {
                CropMutation.GOLDEN -> "★ "
                CropMutation.ELECTRO -> "⚡ "
                CropMutation.RAINBOW -> "🌈 "
                CropMutation.FROZEN, CropMutation.CHILLED -> "❄ "
                CropMutation.GIANT -> "💎 "
                else -> "✨ "
            }
            val badgeText = if (compact) {
                "$iconPrefix$shortLabel x$multSum"
            } else {
                "$iconPrefix$shortLabel x$multSum$weightTag"
            }
            val badgeBg = mutationBadgeBg(topMut)
            val badgeFg = mutationBadgeFg(topMut)

            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-8).dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(badgeBg)
                    .border(1.2.dp, WoodOutline, RoundedCornerShape(6.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(
                    text = badgeText,
                    color = badgeFg,
                    fontSize = if (compact) 6.5.sp else 7.5.sp,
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
                    fontSize = 7.sp,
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

private fun mutationShortLabel(mutation: CropMutation): String = when (mutation) {
    CropMutation.GOLDEN -> "DORADO"
    CropMutation.GIANT -> "GIGANTE"
    CropMutation.WET -> "MOJADO"
    CropMutation.WINDY -> "VENTOSO"
    CropMutation.CHILLED -> "HELADO"
    CropMutation.FROZEN -> "CONG"
    CropMutation.TOASTED -> "TOSTADO"
    CropMutation.ELECTRO -> "ELECTRO"
    CropMutation.LUNAR -> "LUNAR"
    CropMutation.RAINBOW -> "ARCOÍRIS"
    CropMutation.STARRY -> "ESTELAR"
}

private fun mutationBadgeBg(mutation: CropMutation): Color = when (mutation) {
    CropMutation.GOLDEN -> Color(0xFFFFE57F)
    CropMutation.FROZEN, CropMutation.CHILLED -> Color(0xFFD6F4FF)
    CropMutation.RAINBOW -> Color(0xFFFFE1F7)
    CropMutation.ELECTRO -> Color(0xFFD6FFFF)
    CropMutation.STARRY -> Color(0xFFEDE0FF)
    CropMutation.LUNAR -> Color(0xFFFFD6DB)
    else -> ParchmentBg
}

private fun mutationBadgeFg(mutation: CropMutation): Color = when (mutation) {
    CropMutation.FROZEN, CropMutation.CHILLED -> Color(0xFF0A4A6E)
    CropMutation.RAINBOW -> Color(0xFF7A145E)
    CropMutation.STARRY -> Color(0xFF3E1878)
    CropMutation.LUNAR -> Color(0xFF7D111A)
    else -> ParchmentText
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
