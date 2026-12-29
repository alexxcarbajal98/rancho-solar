package com.granjapixel.presentation.ui.components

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
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ConfirmationNumber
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.granjapixel.data.SeedCatalog
import com.granjapixel.domain.engine.FarmGameEngine
import com.granjapixel.domain.model.ChristmasMinigameType
import com.granjapixel.domain.model.EggType
import com.granjapixel.domain.model.GameState
import com.granjapixel.domain.model.PetMutation
import com.granjapixel.domain.model.PetType
import com.granjapixel.presentation.ui.graphics.PixelCropIcon
import com.granjapixel.presentation.ui.graphics.PixelEggIcon
import com.granjapixel.presentation.ui.graphics.PixelPetIcon
import com.granjapixel.presentation.ui.graphics.PixelSpriteImage
import com.granjapixel.presentation.ui.graphics.PixelSpriteLoader
import com.granjapixel.presentation.ui.theme.CoinGold
import com.granjapixel.presentation.ui.theme.WoodOutline
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.sin
import kotlin.random.Random

private val XmasRedDark = Color(0xFF7D161E)
private val XmasRed = Color(0xFFB3242D)
private val XmasPineDark = Color(0xFF153D26)
private val XmasPine = Color(0xFF1F5A38)
private val XmasGold = Color(0xFFFFD447)
private val XmasCream = Color(0xFFFFF8E8)
private val XmasInk = Color(0xFF3A1E14)
private val XmasIceBg = Color(0xFF1A4E6E)

private enum class ChristmasFairTab(val title: String) {
    MINIGAMES("🎮 Minijuegos"),
    SHOP("🛍️ Tienda Navideña"),
    FESTIVE_PET("🦌 Mascota Festiva")
}

/**
 * Modal de la Feria Navideña de Rancho Solar con 3 pestañas:
 * 1. Minijuegos (30s cada uno -> 3 semillas exclusivas + boletos 3/24h vía SafeTimeManager).
 * 2. Tienda Navideña (4 semillas festivas comprables con Coins).
 * 3. Mascota Festiva (Huevo Navideño con Soles -> 60% Raro / 40% Reno Festivo Épico).
 */
@Composable
fun ChristmasFairModal(
    state: GameState,
    onBuyTicket: () -> Unit,
    onConsumeTicket: (ChristmasMinigameType) -> Unit,
    onFinishMinigame: (ChristmasMinigameType, Int) -> Unit,
    onClearOutcome: () -> Unit,
    onBuyChristmasSeed: (String, Int) -> Unit,
    onBuyEgg: (EggType) -> Unit,
    onHatchEgg: (Long) -> Unit,
    onToggleEquipPet: (PetType) -> Unit,
    onClearHatchOutcome: () -> Unit,
    onOpenMemoryMiniGame: () -> Unit = {},
    onUiClick: () -> Unit = {},
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(ChristmasFairTab.MINIGAMES) }
    var activeMinigame by remember { mutableStateOf<ChristmasMinigameType?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB30F1D18))
            .clickable {
                if (activeMinigame == null) onDismiss()
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.verticalGradient(listOf(XmasRedDark, XmasPineDark))
                )
                .border(3.dp, XmasGold, RoundedCornerShape(14.dp))
                .clickable(enabled = false) {}
        ) {
            // Copos de nieve ligeros de fondo en Canvas
            FestiveSnowCanvas(modifier = Modifier.fillMaxSize())

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
            ) {
                // Encabezado navideño
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(XmasRed)
                                .border(2.dp, XmasGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            PixelSpriteImage(
                                resourceName = PixelSpriteLoader.OBJ_GIFT_BOX,
                                modifier = Modifier.size(24.dp),
                                fallback = {
                                    Icon(
                                        imageVector = Icons.Rounded.CardGiftcard,
                                        contentDescription = "Feria Navideña",
                                        tint = XmasGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            )
                        }
                        Column {
                            Text(
                                text = if (activeMinigame == null) {
                                    "🎄 FERIA NAVIDEÑA • RANCHO SOLAR"
                                } else {
                                    "🎄 ${activeMinigame!!.title.uppercase()}"
                                },
                                color = XmasGold,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = if (activeMinigame == null) {
                                    "Coins: ${state.coins} • Soles: ${state.soles} ☀ • 3 boletos en ${FarmGameEngine.formatLongTimer(state.christmasTicketsResetSecondsInt)}"
                                } else {
                                    activeMinigame!!.goalSummary
                                },
                                color = XmasCream,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (activeMinigame == null) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(XmasPine)
                                    .border(1.5.dp, XmasGold, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                PixelSpriteImage(
                                    resourceName = PixelSpriteLoader.IC_TICKET_XMAS,
                                    modifier = Modifier.size(16.dp),
                                    fallback = {
                                        Icon(
                                            imageVector = Icons.Rounded.ConfirmationNumber,
                                            contentDescription = "Boletos",
                                            tint = XmasGold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                )
                                Text(
                                    text = "${state.christmasTickets}",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(XmasPine)
                                    .border(1.5.dp, XmasGold, RoundedCornerShape(8.dp))
                                    .clickable { onOpenMemoryMiniGame() }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "🃏 Memorama (${state.memoryPlaysRemaining}/${FarmGameEngine.MEMORY_MAX_PLAYS})",
                                    color = XmasGold,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            val canBuyTicket = state.coins >= FarmGameEngine.EXTRA_CHRISTMAS_TICKET_COST_COINS &&
                                state.christmasTickets < FarmGameEngine.MAX_CHRISTMAS_TICKETS
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (canBuyTicket) XmasRed else Color(0xFF5A3B3B))
                                    .border(1.5.dp, XmasGold, RoundedCornerShape(8.dp))
                                    .clickable(enabled = canBuyTicket, onClick = onBuyTicket)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "+1 🎟️ (${FarmGameEngine.EXTRA_CHRISTMAS_TICKET_COST_COINS} Coins)",
                                    color = if (canBuyTicket) XmasGold else Color(0xFFCCB8B8),
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(XmasRed)
                                .border(1.5.dp, XmasGold, RoundedCornerShape(8.dp))
                                .clickable {
                                    if (activeMinigame != null) {
                                        val g = activeMinigame!!
                                        activeMinigame = null
                                        onFinishMinigame(g, 0)
                                    } else {
                                        onDismiss()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Cerrar",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Selector de las 3 pestañas (visible cuando no hay minijuego en curso)
                if (activeMinigame == null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ChristmasFairTab.entries.forEach { tab ->
                            val isSelected = selectedTab == tab
                            val label = if (tab == ChristmasFairTab.FESTIVE_PET && state.readyEggCount > 0) {
                                "${tab.title} (${state.readyEggCount}!)"
                            } else {
                                tab.title
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) XmasGold else XmasPine)
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) Color.White else XmasGold,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        onUiClick()
                                        selectedTab = tab
                                    }
                                    .padding(vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSelected) XmasInk else Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(7.dp))

                // Contenido principal: Minijuego activo o una de las 3 pestañas
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (val running = activeMinigame) {
                        null -> when (selectedTab) {
                            ChristmasFairTab.MINIGAMES -> ChristmasFairLobby(
                                state = state,
                                onPlayGame = { gameType ->
                                    if (state.christmasTickets > 0) {
                                        onConsumeTicket(gameType)
                                        activeMinigame = gameType
                                    }
                                },
                                onClearOutcome = onClearOutcome
                            )
                            ChristmasFairTab.SHOP -> ChristmasShopTab(
                                state = state,
                                onBuySeed = onBuyChristmasSeed
                            )
                            ChristmasFairTab.FESTIVE_PET -> FestivePetTab(
                                state = state,
                                onBuyEgg = onBuyEgg,
                                onHatchEgg = onHatchEgg,
                                onToggleEquipPet = onToggleEquipPet,
                                onClearHatchOutcome = onClearHatchOutcome
                            )
                        }

                        ChristmasMinigameType.CATCH_GIFTS -> CatchGiftsMinigame(
                            onComplete = { score ->
                                activeMinigame = null
                                onFinishMinigame(ChristmasMinigameType.CATCH_GIFTS, score)
                            }
                        )

                        ChristmasMinigameType.MISCHIEVOUS_ELVES -> MischievousElvesMinigame(
                            onComplete = { score ->
                                activeMinigame = null
                                onFinishMinigame(ChristmasMinigameType.MISCHIEVOUS_ELVES, score)
                            }
                        )

                        ChristmasMinigameType.ICE_FISHING -> IceFishingMinigame(
                            onComplete = { score ->
                                activeMinigame = null
                                onFinishMinigame(ChristmasMinigameType.ICE_FISHING, score)
                            }
                        )
                    }
                }
            }
        }
    }
}

// =============================================================================
// PESTAÑA 2: TIENDA NAVIDEÑA (4 SEMILLAS FESTIVAS COMPRABLES CON COINS)
// =============================================================================

@Composable
private fun ChristmasShopTab(
    state: GameState,
    onBuySeed: (String, Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        items(SeedCatalog.christmasShopSeeds, key = { it.id }) { def ->
            val owned = state.seedBag[def.id] ?: 0
            val canBuy1 = state.coins >= def.seedPriceCoins
            val canBuy5 = state.coins >= def.seedPriceCoins * 5L
            val rarityColor = Color(def.rarity.colorHex)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(XmasCream)
                    .border(2.dp, XmasGold, RoundedCornerShape(10.dp))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(XmasPineDark)
                        .border(1.5.dp, XmasGold, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    PixelCropIcon(
                        spriteId = def.spriteId,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = def.name,
                            color = XmasRedDark,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "🎄 ${def.rarity.displayName}",
                            color = Color.White,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(rarityColor)
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                        Text(
                            text = "${def.harvestType.label} • ${FarmGameEngine.formatTimer(def.growthSeconds)}",
                            color = XmasPineDark,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = def.description,
                        color = XmasInk,
                        fontSize = 9.5.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "En tu bolsa: $owned • Precio: ${def.seedPriceCoins} Coins",
                        color = Color(0xFF6B4728),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (canBuy1) XmasPine else Color(0xFF8C8C8C))
                            .border(1.5.dp, XmasGold, RoundedCornerShape(8.dp))
                            .clickable(enabled = canBuy1) { onBuySeed(def.id, 1) }
                            .padding(horizontal = 9.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "×1 • ${def.seedPriceCoins}",
                            color = if (canBuy1) XmasGold else Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (canBuy5) XmasRed else Color(0xFF8C8C8C))
                            .border(1.5.dp, XmasGold, RoundedCornerShape(8.dp))
                            .clickable(enabled = canBuy5) { onBuySeed(def.id, 5) }
                            .padding(horizontal = 9.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "×5 • ${def.seedPriceCoins * 5}",
                            color = if (canBuy5) XmasGold else Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

// =============================================================================
// PESTAÑA 3: MASCOTA FESTIVA (HUEVO NAVIDEÑO + INCUBADORA + RENO FESTIVO)
// =============================================================================

@Composable
private fun FestivePetTab(
    state: GameState,
    onBuyEgg: (EggType) -> Unit,
    onHatchEgg: (Long) -> Unit,
    onToggleEquipPet: (PetType) -> Unit,
    onClearHatchOutcome: () -> Unit
) {
    val christmasEgg = EggType.CHRISTMAS_EGG
    val reindeer = PetType.FESTIVE_REINDEER
    val ownsReindeer = reindeer in state.ownedPets
    val equippedReindeer = reindeer in state.equippedPets
    val hasFreeIncubatorSlot = state.incubatorEggs.size < state.incubatorSlotsUnlocked
    val canBuyEgg = hasFreeIncubatorSlot && state.soles >= christmasEgg.costSoles

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Banner de resultado al eclosionar un huevo
        state.lastHatchOutcome?.let { outcome ->
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (outcome.isDuplicate) Color(0xFF6B3E1E) else Color(0xFF23663D))
                        .border(2.dp, XmasGold, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = outcome.message,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f)
                    )
                    if (!outcome.isDuplicate) {
                        PetMutationBadge(
                            mutation = outcome.mutation,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                    }
                    Text(
                        text = "OK",
                        color = XmasInk,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(XmasGold)
                            .clickable(onClick = onClearHatchOutcome)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        // Tarjeta del Huevo Navideño (comprable con Soles -> Incubadora existente)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(XmasCream)
                    .border(2.dp, XmasGold, RoundedCornerShape(10.dp))
                    .padding(9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(XmasRedDark)
                        .border(1.5.dp, XmasGold, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    PixelEggIcon(
                        eggType = christmasEgg,
                        hasGlow = true,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🥚 ${christmasEgg.displayName} • ${christmasEgg.hatchDurationSeconds / 60} min en Incubadora",
                        color = XmasRedDark,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = christmasEgg.oddsSummary,
                        color = XmasPineDark,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Incubadora: ${state.incubatorEggs.size}/${state.incubatorSlotsUnlocked} • Repetida = +${christmasEgg.duplicateRefundSoles} Soles (40%)",
                        color = Color(0xFF6B4728),
                        fontSize = 9.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (canBuyEgg) XmasRed else Color(0xFF8C8C8C))
                        .border(1.5.dp, XmasGold, RoundedCornerShape(8.dp))
                        .clickable(enabled = canBuyEgg) { onBuyEgg(christmasEgg) }
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = if (!hasFreeIncubatorSlot) "Incubadora llena" else "Incubar • ${christmasEgg.costSoles} ☀",
                        color = if (canBuyEgg) XmasGold else Color.White,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // Huevos actualmente en la incubadora (permite eclosionar directamente aquí)
        if (state.incubatorEggs.isNotEmpty()) {
            items(state.incubatorEggs, key = { it.id }) { egg ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1A4D31))
                        .border(1.5.dp, XmasGold, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PixelEggIcon(eggType = egg.eggType, modifier = Modifier.size(30.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = egg.eggType.displayName,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (egg.isReady) {
                                "¡Listo para eclosionar!"
                            } else {
                                "Eclosiona en ${FarmGameEngine.formatTimer(egg.remainingSecondsInt)} (progreso offline seguro)"
                            },
                            color = XmasGold,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (egg.isReady) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(7.dp))
                                .background(XmasGold)
                                .clickable { onHatchEgg(egg.id) }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "Eclosionar 🎉",
                                color = XmasInk,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }

        // Ficha del Reno Festivo (Épico) + contador anti-inflación de Soles diarios (máx. 5/día)
        item {
            val reindeerMutation = if (ownsReindeer) state.petMutationOf(reindeer) else PetMutation.NORMAL
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(XmasCream)
                    .border(2.dp, Color(reindeer.rarity.colorHex), RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(XmasPineDark)
                        .border(2.dp, XmasGold, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    PixelPetIcon(
                        pet = reindeer,
                        mutation = reindeerMutation,
                        modifier = Modifier.size(46.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "🦌 ${reindeer.displayName}",
                            color = XmasRedDark,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = reindeer.rarity.displayName,
                            color = Color.White,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(reindeer.rarity.colorHex))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                        if (ownsReindeer) {
                            PetMutationBadge(mutation = reindeerMutation)
                        }
                    }
                    Text(
                        text = "Pasiva: ${reindeer.passiveDescription}",
                        color = XmasPineDark,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Activa: ${reindeer.activeDescription}",
                        color = XmasInk,
                        fontSize = 9.5.sp
                    )
                    if (ownsReindeer && reindeerMutation != PetMutation.NORMAL) {
                        Text(
                            text = "✨ ${reindeerMutation.displayName}: ${reindeerMutation.shortEffect}",
                            color = XmasRedDark,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text(
                        text = "Tope seguro de Soles hoy: ${state.reindeerSolesEarnedToday}/${FarmGameEngine.REINDEER_DAILY_SOLES_CAP} ☀ (reinicio en ${FarmGameEngine.formatLongTimer(state.reindeerDailyCapResetSecondsInt)})",
                        color = XmasRed,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                if (ownsReindeer) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (equippedReindeer) XmasPine else XmasGold)
                            .border(1.5.dp, WoodOutline, RoundedCornerShape(8.dp))
                            .clickable { onToggleEquipPet(reindeer) }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = if (equippedReindeer) "Equipada ✓" else "Equipar",
                            color = if (equippedReindeer) XmasGold else XmasInk,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                } else {
                    Text(
                        text = "En Huevo\nNavideño 🥚",
                        color = Color(0xFF7B4C24),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun FestiveSnowCanvas(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "xmas_snow")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "xmas_snow_phase"
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        for (i in 0 until 26) {
            val baseX = ((i * 73 + 19) % 100) / 100f
            val baseY = ((i * 41 + 7) % 100) / 100f
            val y = ((baseY + phase * (0.65f + (i % 3) * 0.25f)) % 1f) * h
            val sway = sin((phase * 6.283f + i).toDouble()).toFloat() * 10f
            val x = (baseX * w + sway).coerceIn(0f, w)
            val r = 2f + (i % 3) * 1.1f
            drawCircle(
                color = Color.White.copy(alpha = 0.28f + (i % 3) * 0.12f),
                radius = r,
                center = Offset(x, y)
            )
        }
    }
}

@Composable
private fun ChristmasFairLobby(
    state: GameState,
    onPlayGame: (ChristmasMinigameType) -> Unit,
    onClearOutcome: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Banner de resultado del último minijuego
        state.lastMinigameOutcome?.let { outcome ->
            val rewardDef = outcome.rewardSeedId?.let { SeedCatalog.getById(it) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (outcome.won) Color(0xFF23663D) else Color(0xFF5D2D1E))
                    .border(2.dp, XmasGold, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (rewardDef != null) {
                        PixelCropIcon(
                            spriteId = rewardDef.spriteId,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Column {
                        Text(
                            text = outcome.message,
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (outcome.won && rewardDef != null) {
                            Text(
                                text = "¡Ya está en tu bolsa de SEMILLAS con rareza ${rewardDef.rarity.displayName}!",
                                color = XmasGold,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Text(
                    text = "OK",
                    color = XmasInk,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(XmasGold)
                        .clickable(onClick = onClearOutcome)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        // 3 tarjetas de minijuegos lado a lado para pantalla horizontal
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ChristmasMinigameType.entries.forEach { gameType ->
                val rewardDef = SeedCatalog.getById(gameType.rewardSeedId)
                val ownedCount = state.seedBag[gameType.rewardSeedId] ?: 0
                val canPlay = state.christmasTickets > 0

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .background(XmasCream)
                        .border(2.dp, XmasGold, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (rewardDef != null) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(XmasPineDark)
                                        .border(1.5.dp, XmasGold, RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    PixelCropIcon(
                                        spriteId = rewardDef.spriteId,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = gameType.title,
                                    color = XmasRedDark,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "🎄 Navideña / Exclusiva",
                                    color = Color.White,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(XmasRed)
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }

                        if (rewardDef != null) {
                            Text(
                                text = "Premio: 1× ${rewardDef.name}",
                                color = XmasPineDark,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = rewardDef.description,
                                color = XmasInk,
                                fontSize = 9.5.sp,
                                lineHeight = 12.sp,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Text(
                            text = gameType.goalSummary,
                            color = XmasRed,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 12.sp
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "En bolsa: $ownedCount • Consolación: +${state.christmasConsolationCoins} Coins",
                            color = Color(0xFF6B4728),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (canPlay) XmasPine else Color(0xFF8C8C8C))
                                .border(1.5.dp, if (canPlay) XmasGold else WoodOutline, RoundedCornerShape(8.dp))
                                .clickable(enabled = canPlay) { onPlayGame(gameType) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (canPlay) "▶ JUGAR (1 🎟️)" else "SIN BOLETOS",
                                color = if (canPlay) XmasGold else Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// MINIJUEGO 1: ATRAPA LOS REGALOS (30s, Meta 20 pts -> Flor de Nochebuena)
// =============================================================================

private enum class FallingKind(val points: Int) {
    GIFT(1),
    GOLD_STAR(3),
    COAL(-2)
}

private data class FallingGiftItem(
    val id: Int,
    val kind: FallingKind,
    val xNorm: Float,
    val yNorm: Float,
    val speedPerSec: Float
)

@Composable
private fun CatchGiftsMinigame(onComplete: (Int) -> Unit) {
    val target = ChristmasMinigameType.CATCH_GIFTS.targetScore
    var timeLeft by remember { mutableFloatStateOf(30f) }
    var score by remember { mutableIntStateOf(0) }
    var sackX by remember { mutableFloatStateOf(0.5f) }
    var items by remember { mutableStateOf<List<FallingGiftItem>>(emptyList()) }
    var feedback by remember { mutableStateOf("¡Desliza el saco para atrapar regalos y estrellas!") }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val random = Random(System.currentTimeMillis())
        var nextId = 1
        var spawnAccum = 0.25f
        var lastNs = System.nanoTime()

        while (!finished) {
            delay(16L)
            val nowNs = System.nanoTime()
            val dt = ((nowNs - lastNs) / 1_000_000_000f).coerceIn(0.005f, 0.08f)
            lastNs = nowNs

            timeLeft = (timeLeft - dt).coerceAtLeast(0f)
            spawnAccum += dt

            val updated = mutableListOf<FallingGiftItem>()
            if (spawnAccum >= 0.44f) {
                spawnAccum = 0f
                val roll = random.nextDouble()
                val kind = when {
                    roll < 0.22 -> FallingKind.GOLD_STAR
                    roll < 0.46 -> FallingKind.COAL
                    else -> FallingKind.GIFT
                }
                updated.add(
                    FallingGiftItem(
                        id = nextId++,
                        kind = kind,
                        xNorm = 0.08f + random.nextFloat() * 0.84f,
                        yNorm = -0.04f,
                        speedPerSec = 0.40f + random.nextFloat() * 0.22f
                    )
                )
            }

            var currentScore = score
            for (item in items) {
                val ny = item.yNorm + item.speedPerSec * dt
                val caught = ny in 0.76f..0.93f && abs(item.xNorm - sackX) <= 0.115f
                if (caught) {
                    currentScore = (currentScore + item.kind.points).coerceAtLeast(0)
                    feedback = when (item.kind) {
                        FallingKind.GIFT -> "🎁 ¡Regalo! +1 pt"
                        FallingKind.GOLD_STAR -> "⭐ ¡Estrella Dorada! +3 pts"
                        FallingKind.COAL -> "🪨 ¡Carbón! -2 pts"
                    }
                } else if (ny < 1.04f) {
                    updated.add(item.copy(yNorm = ny))
                }
            }
            score = currentScore
            items = updated

            if (score >= target || timeLeft <= 0f) {
                finished = true
                onComplete(score)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        MinigameHudStrip(
            leftText = "Puntos: $score / $target",
            centerText = feedback,
            timeLeftSec = ceil(timeLeft.toDouble()).toInt()
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF10283E), Color(0xFF1D4E5E))))
                .border(2.dp, XmasGold, RoundedCornerShape(10.dp))
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, dragAmount ->
                        change.consume()
                        if (size.width > 0) {
                            sackX = (sackX + dragAmount / size.width.toFloat()).coerceIn(0.09f, 0.91f)
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        if (size.width > 0) {
                            sackX = (offset.x / size.width.toFloat()).coerceIn(0.09f, 0.91f)
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Suelo nevado
                drawRect(
                    color = Color(0xFFEAF6FF),
                    topLeft = Offset(0f, h * 0.88f),
                    size = Size(w, h * 0.12f)
                )

                // Objetos cayendo
                items.forEach { item ->
                    val cx = item.xNorm * w
                    val cy = item.yNorm * h
                    when (item.kind) {
                        FallingKind.GIFT -> {
                            val sz = h * 0.11f
                            drawRoundRect(
                                color = XmasRed,
                                topLeft = Offset(cx - sz / 2f, cy - sz / 2f),
                                size = Size(sz, sz),
                                cornerRadius = CornerRadius(4f, 4f)
                            )
                            drawRect(XmasGold, Offset(cx - sz * 0.12f, cy - sz / 2f), Size(sz * 0.24f, sz))
                            drawRect(XmasGold, Offset(cx - sz / 2f, cy - sz * 0.12f), Size(sz, sz * 0.24f))
                        }
                        FallingKind.GOLD_STAR -> {
                            val r = h * 0.062f
                            drawCircle(XmasGold.copy(alpha = 0.35f), r * 1.45f, Offset(cx, cy))
                            drawCircle(XmasGold, r, Offset(cx, cy))
                            drawCircle(Color.White, r * 0.42f, Offset(cx - r * 0.2f, cy - r * 0.2f))
                        }
                        FallingKind.COAL -> {
                            val r = h * 0.058f
                            drawCircle(Color(0xFF2B2B30), r, Offset(cx, cy))
                            drawCircle(Color(0xFF54545E), r * 0.45f, Offset(cx - r * 0.25f, cy - r * 0.22f))
                        }
                    }
                }

                // Saco navideño del jugador
                val sackW = w * 0.17f
                val sackH = h * 0.14f
                val sx = (sackX * w - sackW / 2f).coerceIn(4f, w - sackW - 4f)
                val sy = h * 0.78f
                drawRoundRect(
                    color = Color(0xFF6B151B),
                    topLeft = Offset(sx - 3f, sy - 3f),
                    size = Size(sackW + 6f, sackH + 6f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawRoundRect(
                    color = XmasRed,
                    topLeft = Offset(sx, sy),
                    size = Size(sackW, sackH),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                // Borde blanco afelpado del saco
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(sx - 4f, sy - 2f),
                    size = Size(sackW + 8f, sackH * 0.28f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                // Cinta dorada
                drawRect(
                    color = XmasGold,
                    topLeft = Offset(sx + sackW * 0.42f, sy + sackH * 0.28f),
                    size = Size(sackW * 0.16f, sackH * 0.68f)
                )
            }
        }
    }
}

// =============================================================================
// MINIJUEGO 2: DUENDES TRAVIESOS (3x3, 30s, Meta 18 pts -> Muérdago Dorado)
// =============================================================================

private enum class HoleEntity {
    ELF,       // +1 pt
    GOOD_GIFT  // -2 pts
}

private data class HoleSlotState(
    val entity: HoleEntity? = null,
    val remainingSec: Float = 0f
)

@Composable
private fun MischievousElvesMinigame(onComplete: (Int) -> Unit) {
    val target = ChristmasMinigameType.MISCHIEVOUS_ELVES.targetScore
    var timeLeft by remember { mutableFloatStateOf(30f) }
    var score by remember { mutableIntStateOf(0) }
    var holes by remember { mutableStateOf(List(9) { HoleSlotState() }) }
    var feedback by remember { mutableStateOf("¡Toca a los Duendes (+1) y evita las Cajas Buenas (-2)!") }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val random = Random(System.currentTimeMillis() + 31L)
        var spawnAccum = 0.35f
        val stepSec = 0.05f

        while (!finished) {
            delay(50L)
            timeLeft = (timeLeft - stepSec).coerceAtLeast(0f)
            spawnAccum += stepSec

            val updated = holes.map { slot ->
                if (slot.entity != null) {
                    val rem = slot.remainingSec - stepSec
                    if (rem <= 0f) HoleSlotState() else slot.copy(remainingSec = rem)
                } else {
                    slot
                }
            }.toMutableList()

            if (spawnAccum >= 0.48f) {
                spawnAccum = 0f
                val activeCount = updated.count { it.entity != null }
                val emptyIndices = updated.indices.filter { updated[it].entity == null }
                if (activeCount < 3 && emptyIndices.isNotEmpty()) {
                    val idx = emptyIndices[random.nextInt(emptyIndices.size)]
                    val entity = if (random.nextDouble() < 0.77) HoleEntity.ELF else HoleEntity.GOOD_GIFT
                    updated[idx] = HoleSlotState(entity = entity, remainingSec = 1.0f)
                }
            }

            holes = updated

            if (score >= target || timeLeft <= 0f) {
                finished = true
                onComplete(score)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        MinigameHudStrip(
            leftText = "Puntos: $score / $target",
            centerText = feedback,
            timeLeftSec = ceil(timeLeft.toDouble()).toInt()
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFFD9F0FF), Color(0xFFB3DCF2))))
                .border(2.dp, XmasGold, RoundedCornerShape(10.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (r in 0 until 3) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (c in 0 until 3) {
                        val idx = r * 3 + c
                        val slot = holes[idx]
                        val bgColor = when (slot.entity) {
                            HoleEntity.ELF -> XmasPine
                            HoleEntity.GOOD_GIFT -> XmasRed
                            null -> Color(0xFFEDF8FF)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(10.dp))
                                .background(bgColor)
                                .border(
                                    width = 2.dp,
                                    color = if (slot.entity != null) XmasGold else Color(0xFF7CA9C4),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable(enabled = !finished && slot.entity != null) {
                                    val ent = holes[idx].entity ?: return@clickable
                                    holes = holes.toMutableList().also { it[idx] = HoleSlotState() }
                                    when (ent) {
                                        HoleEntity.ELF -> {
                                            score += 1
                                            feedback = "🧝 ¡Duende atrapado! +1 pt"
                                            if (score >= target && !finished) {
                                                finished = true
                                                onComplete(score)
                                            }
                                        }
                                        HoleEntity.GOOD_GIFT -> {
                                            score = (score - 2).coerceAtLeast(0)
                                            feedback = "🎁 ¡Era una caja buena! -2 pts"
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            when (slot.entity) {
                                HoleEntity.ELF -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = "🧝", fontSize = 22.sp)
                                    Text(
                                        text = "DUENDE +1",
                                        color = XmasGold,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                HoleEntity.GOOD_GIFT -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = "🎁", fontSize = 22.sp)
                                    Text(
                                        text = "¡NO! -2",
                                        color = Color.White,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                null -> Text(
                                    text = "❄",
                                    color = Color(0xFF9AC2DA),
                                    fontSize = 18.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// MINIJUEGO 3: PESCA EN EL HIELO (30s, 3 aciertos seguidos -> Pino de Cristal)
// =============================================================================

@Composable
private fun IceFishingMinigame(onComplete: (Int) -> Unit) {
    val targetStreak = ChristmasMinigameType.ICE_FISHING.targetScore
    val random = remember { Random(System.currentTimeMillis() + 97L) }
    var timeLeft by remember { mutableFloatStateOf(30f) }
    var streak by remember { mutableIntStateOf(0) }
    var bestStreak by remember { mutableIntStateOf(0) }
    var pointerPos by remember { mutableFloatStateOf(0.1f) }
    var direction by remember { mutableFloatStateOf(1f) }
    var zoneWidth by remember { mutableFloatStateOf(0.26f) }
    var zoneStart by remember { mutableFloatStateOf(0.37f) }
    var feedback by remember { mutableStateOf("¡Toca justo cuando el indicador pase por la zona verde!") }
    var finished by remember { mutableStateOf(false) }

    fun configureRound(nextStreak: Int) {
        val nextW = when (nextStreak) {
            0 -> 0.26f
            1 -> 0.21f
            else -> 0.16f
        }
        zoneWidth = nextW
        zoneStart = 0.10f + random.nextFloat() * (0.80f - nextW)
    }

    fun attemptCatch() {
        if (finished) return
        val inside = pointerPos >= zoneStart && pointerPos <= (zoneStart + zoneWidth)
        if (inside) {
            val next = streak + 1
            streak = next
            bestStreak = maxOf(bestStreak, next)
            if (next >= targetStreak) {
                finished = true
                onComplete(next)
            } else {
                feedback = "🎣 ¡Excelente! Ronda $next/$targetStreak — ¡Ahora más rápido!"
                configureRound(next)
            }
        } else {
            streak = 0
            feedback = "❄️ ¡Fallaste! Racha reiniciada a 0/$targetStreak"
            configureRound(0)
        }
    }

    LaunchedEffect(Unit) {
        var lastNs = System.nanoTime()
        while (!finished) {
            delay(16L)
            val nowNs = System.nanoTime()
            val dt = ((nowNs - lastNs) / 1_000_000_000f).coerceIn(0.005f, 0.08f)
            lastNs = nowNs

            timeLeft = (timeLeft - dt).coerceAtLeast(0f)
            val speed = when (streak) {
                0 -> 0.92f
                1 -> 1.26f
                else -> 1.62f
            }
            var nextPos = pointerPos + direction * speed * dt
            if (nextPos >= 1f) {
                nextPos = 1f
                direction = -1f
            } else if (nextPos <= 0f) {
                nextPos = 0f
                direction = 1f
            }
            pointerPos = nextPos

            if (timeLeft <= 0f && !finished) {
                finished = true
                onComplete(bestStreak.coerceAtMost(targetStreak - 1))
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MinigameHudStrip(
            leftText = "Racha: $streak / $targetStreak",
            centerText = feedback,
            timeLeftSec = ceil(timeLeft.toDouble()).toInt()
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.verticalGradient(listOf(XmasIceBg, Color(0xFF0E3047))))
                .border(2.dp, XmasGold, RoundedCornerShape(10.dp))
                .clickable(enabled = !finished, onClick = ::attemptCatch)
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Indicadores de rondas (3 peces/estrellas)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(targetStreak) { idx ->
                    val hit = idx < streak
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (hit) Color(0xFF2E9E4F) else Color(0xFF20425C))
                            .border(1.5.dp, if (hit) XmasGold else Color(0xFF6AA2C4), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = if (hit) "🐟 Ronda ${idx + 1} ✓" else "Ronda ${idx + 1}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Barra de precisión sobre el lago congelado
            Canvas(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .height(64.dp)
            ) {
                val w = size.width
                val h = size.height
                val barTop = h * 0.25f
                val barH = h * 0.50f

                // Pista de hielo
                drawRoundRect(
                    color = Color(0xFF8ECAE6),
                    topLeft = Offset(0f, barTop),
                    size = Size(w, barH),
                    cornerRadius = CornerRadius(14f, 14f)
                )

                // Zona verde objetivo
                drawRoundRect(
                    color = Color(0xFF39C455),
                    topLeft = Offset(zoneStart * w, barTop + 2f),
                    size = Size(zoneWidth * w, barH - 4f),
                    cornerRadius = CornerRadius(10f, 10f)
                )

                // Borde de la barra
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.65f),
                    topLeft = Offset(0f, barTop),
                    size = Size(w, barH),
                    cornerRadius = CornerRadius(14f, 14f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
                )

                // Indicador móvil (boya dorada/roja)
                val markerX = (pointerPos * w).coerceIn(6f, w - 6f)
                drawRoundRect(
                    color = XmasRed,
                    topLeft = Offset(markerX - 6f, h * 0.08f),
                    size = Size(12f, h * 0.84f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawCircle(
                    color = XmasGold,
                    radius = 8f,
                    center = Offset(markerX, h * 0.50f)
                )
            }

            // Botón grande táctil para jalar la caña
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(XmasRed)
                    .border(2.dp, XmasGold, RoundedCornerShape(10.dp))
                    .clickable(enabled = !finished, onClick = ::attemptCatch)
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🎣 ¡JALAR CAÑA AHORA!",
                    color = XmasGold,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun MinigameHudStrip(
    leftText: String,
    centerText: String,
    timeLeftSec: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(XmasPine)
            .border(1.5.dp, XmasGold, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = leftText,
            color = XmasGold,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = centerText,
            color = Color.White,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
        )
        Text(
            text = "⏱ ${timeLeftSec}s",
            color = if (timeLeftSec <= 5) Color(0xFFFF8A80) else CoinGold,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
