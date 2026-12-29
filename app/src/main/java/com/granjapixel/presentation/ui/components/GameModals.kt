package com.granjapixel.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.granjapixel.audio.AudioSettings
import com.granjapixel.data.SeedCatalog
import com.granjapixel.domain.engine.FarmGameEngine
import com.granjapixel.domain.model.DailyMission
import com.granjapixel.domain.model.EggType
import com.granjapixel.domain.model.FarmExpansionTier
import com.granjapixel.domain.model.GameState
import com.granjapixel.domain.model.HarvestedCrop
import com.granjapixel.domain.model.IncubatorEgg
import com.granjapixel.domain.model.OfflineProgressSummary
import com.granjapixel.domain.model.PetMutation
import com.granjapixel.domain.model.PetType
import com.granjapixel.domain.model.SprinklerType
import com.granjapixel.presentation.ui.graphics.PixelCropIcon
import com.granjapixel.presentation.ui.graphics.PixelEggIcon
import com.granjapixel.presentation.ui.graphics.PixelIncubatorIcon
import com.granjapixel.presentation.ui.graphics.PixelPetIcon
import com.granjapixel.presentation.ui.graphics.PixelSprinklerIcon
import com.granjapixel.presentation.ui.theme.CoinGold
import com.granjapixel.presentation.ui.theme.ParchmentBg
import com.granjapixel.presentation.ui.theme.ParchmentLight
import com.granjapixel.presentation.ui.theme.ParchmentPanel
import com.granjapixel.presentation.ui.theme.ParchmentText
import com.granjapixel.presentation.ui.theme.ProgressGreen
import com.granjapixel.presentation.ui.theme.SunOrange
import com.granjapixel.presentation.ui.theme.WoodOutline
import com.granjapixel.presentation.ui.theme.WoodPanel
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * Bandeja flotante de selección de semillas encima de la barra inferior.
 */
@Composable
fun SeedSelectorStrip(
    state: GameState,
    onSelectSeed: (String) -> Unit,
    onOpenShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val owned = SeedCatalog.allSeeds.mapNotNull { def ->
        val count = state.seedBag[def.id] ?: 0
        if (count > 0) def to count else null
    }

    WoodPanel(
        modifier = modifier,
        cornerRadius = 10.dp,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
    ) {
        if (owned.isEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Sin semillas en tu bolsa",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                ParchmentPanel(
                    highlighted = true,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    onClick = onOpenShop
                ) {
                    Text(
                        text = "Ir a la Tienda",
                        color = ParchmentText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(owned, key = { it.first.id }) { (def, count) ->
                    val selected = state.selectedSeedId == def.id
                    ParchmentPanel(
                        highlighted = selected,
                        cornerRadius = 8.dp,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp),
                        onClick = { onSelectSeed(def.id) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PixelCropIcon(
                                spriteId = def.spriteId,
                                modifier = Modifier.size(28.dp)
                            )
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${def.name} ×$count",
                                        color = ParchmentText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    if (def.isExclusiveEventOnly) {
                                        Text(
                                            text = "🎄 ${def.rarity.displayName}",
                                            color = Color.White,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color(def.rarity.colorHex))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${def.harvestType.label} • ${FarmGameEngine.formatTimer(def.growthSeconds)}",
                                    color = Color(def.rarity.colorHex),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RusticModalContainer(
    title: String,
    subtitle: String? = null,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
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
                .fillMaxWidth(0.78f)
                .fillMaxHeight(0.86f)
                .clickable(enabled = false) {},
            cornerRadius = 12.dp,
            contentPadding = PaddingValues(12.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = title,
                            color = ParchmentText,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (subtitle != null) {
                            Text(
                                text = subtitle,
                                color = Color(0xFF7B502A),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    WoodPanel(
                        modifier = Modifier.size(32.dp),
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
                Spacer(modifier = Modifier.height(8.dp))
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    content()
                }
            }
        }
    }
}

/**
 * Modal de Tienda Rotativa de Semillas (reinicio cada 5 minutos).
 */
@Composable
fun RotatingShopModal(
    state: GameState,
    onBuySeed: (String, Int) -> Unit,
    onDismiss: () -> Unit
) {
    RusticModalContainer(
        title = "Tienda Rotativa de Semillas",
        subtitle = "Nuevo inventario en ${FarmGameEngine.formatTimer(state.shopResetSecondsInt)} • Tus Coins: ${state.coins}",
        onDismiss = onDismiss
    ) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.shopSlots, key = { it.seedId }) { slot ->
                val def = SeedCatalog.getById(slot.seedId) ?: return@items
                val rarityColor = Color(def.rarity.colorHex)
                val outOfStock = slot.stock <= 0

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (outOfStock) Color(0xFFE2D3B2) else ParchmentLight)
                        .border(1.5.dp, WoodOutline, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(ParchmentBg)
                                .border(1.dp, WoodOutline, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            PixelCropIcon(spriteId = def.spriteId, modifier = Modifier.size(38.dp))
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = def.name,
                                    color = ParchmentText,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = def.rarity.displayName,
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(rarityColor)
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                                Text(
                                    text = def.harvestType.label,
                                    color = ParchmentText,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFE7D3A3))
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                            Text(
                                text = def.description,
                                color = Color(0xFF6B4728),
                                fontSize = 10.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Stock: ${slot.stock}/${slot.maxStock} • Crece en ${FarmGameEngine.formatTimer(def.growthSeconds)} • En bolsa: ${state.seedBag[def.id] ?: 0}",
                                color = ParchmentText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (outOfStock) {
                            Text(
                                text = "AGOTADO",
                                color = Color(0xFF8C3A2B),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                WoodPanel(
                                    highlighted = state.coins >= def.seedPriceCoins,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
                                    onClick = { onBuySeed(def.id, 1) }
                                ) {
                                    Text(
                                        text = "×1 • ${def.seedPriceCoins}",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                if (slot.stock >= 5) {
                                    WoodPanel(
                                        highlighted = state.coins >= def.seedPriceCoins * 5L,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
                                        onClick = { onBuySeed(def.id, 5) }
                                    ) {
                                        Text(
                                            text = "×5 • ${def.seedPriceCoins * 5}",
                                            color = CoinGold,
                                            fontSize = 11.sp,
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
    }
}

/**
 * Modal de Tienda de Herramientas y Aspersores consumibles 3x3 (Fase 2).
 */
@Composable
fun ToolsSprinklersModal(
    state: GameState,
    onBuySprinkler: (SprinklerType) -> Unit,
    onPlaceSprinkler: (SprinklerType) -> Unit,
    onDismiss: () -> Unit
) {
    RusticModalContainer(
        title = "🛠️ Tienda de Herramientas y Aspersores 3×3",
        subtitle = "Stock se renueva en ${FarmGameEngine.formatTimer(state.shopResetSecondsInt)} • Coins: ${state.coins} • Soles: ${state.soles}",
        onDismiss = onDismiss
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFFFF3C8))
                    .border(1.dp, WoodOutline, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Coloca aspersores en casillas vacías (área 3×3). Si varios cubren una misma casilla, solo aplica el de mayor nivel.",
                    color = ParchmentText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SprinklerType.entries, key = { it.name }) { type ->
                    val slot = state.sprinklerShopSlots.firstOrNull { it.type == type }
                    val stock = slot?.stock ?: 0
                    val maxStock = slot?.maxStock ?: type.shopMaxStock
                    val owned = state.sprinklerBag[type] ?: 0

                    val priceLabel = if (type.costCoins != null) {
                        "${type.costCoins} Coins"
                    } else {
                        "${type.costSoles ?: 0} Soles"
                    }
                    val canAfford = (type.costCoins == null || state.coins >= type.costCoins) &&
                        (type.costSoles == null || state.soles >= type.costSoles)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(ParchmentLight)
                            .border(1.5.dp, WoodOutline, RoundedCornerShape(8.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(ParchmentBg)
                                .border(1.dp, WoodOutline, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            PixelSprinklerIcon(type = type, modifier = Modifier.size(40.dp))
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${type.displayName} (Nivel ${type.tier})",
                                color = ParchmentText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = type.description,
                                color = Color(0xFF6B4728),
                                fontSize = 10.sp
                            )
                            Text(
                                text = "Stock: $stock/$maxStock • En mochila: $owned",
                                color = ParchmentText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            WoodPanel(
                                highlighted = stock > 0 && canAfford,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
                                onClick = { if (stock > 0) onBuySprinkler(type) }
                            ) {
                                Text(
                                    text = if (stock > 0) "Comprar • $priceLabel" else "Agotado",
                                    color = if (type.costSoles != null) CoinGold else Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            if (owned > 0) {
                                ParchmentPanel(
                                    highlighted = true,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
                                    onClick = { onPlaceSprinkler(type) }
                                ) {
                                    Text(
                                        text = "Colocar",
                                        color = ParchmentText,
                                        fontSize = 10.sp,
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
}

/**
 * Modal de Mascotas e Incubadora (2 pestañas):
 * 1) Huevos e Incubadora (1->2 ranuras, progreso offline por System.currentTimeMillis, reembolso 40%).
 * 2) Mis Mascotas (catálogo de 6 mascotas, 2->3 espacios activos, máx. 1 Mítica equipada).
 */
@Composable
fun PetsModal(
    state: GameState,
    onBuyEgg: (EggType) -> Unit,
    onHatchEgg: (Long) -> Unit,
    onUnlockSecondIncubatorSlot: () -> Unit,
    onUnlockThirdPetSlot: () -> Unit,
    onToggleEquip: (PetType) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val readyCount = state.readyEggCount

    RusticModalContainer(
        title = "🐾 Mascotas e Incubadora",
        subtitle = "Soles: ${state.soles} ☀ • Mascotas activas: ${state.equippedPets.size}/${state.petEquipSlotsUnlocked} • Incubadora: ${state.incubatorEggs.size}/${state.incubatorSlotsUnlocked}",
        onDismiss = onDismiss
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Selector de pestaña estilo madera/pergamino
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WoodPanel(
                    modifier = Modifier.weight(1f),
                    highlighted = selectedTab == 0,
                    contentPadding = PaddingValues(vertical = 6.dp),
                    onClick = { selectedTab = 0 }
                ) {
                    Text(
                        text = if (readyCount > 0) "🥚 Huevos e Incubadora ($readyCount listo)" else "🥚 Huevos e Incubadora",
                        color = if (selectedTab == 0) CoinGold else Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                WoodPanel(
                    modifier = Modifier.weight(1f),
                    highlighted = selectedTab == 1,
                    contentPadding = PaddingValues(vertical = 6.dp),
                    onClick = { selectedTab = 1 }
                ) {
                    Text(
                        text = "🐾 Mis Mascotas (${state.ownedPets.size}/${PetType.entries.size})",
                        color = if (selectedTab == 1) CoinGold else Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // Resultado flotante de la última eclosión (nueva mascota + mutación o reembolso del 40%)
            state.lastHatchOutcome?.let { outcome ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (outcome.isDuplicate) Color(0xFFFFE9C6) else Color(0xFFDFF6D8))
                        .border(
                            width = 1.5.dp,
                            color = if (outcome.isDuplicate) Color(0xFFC97B18) else Color(0xFF3E8E2E),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = outcome.message,
                        color = ParchmentText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f)
                    )
                    if (!outcome.isDuplicate) {
                        PetMutationBadge(mutation = outcome.mutation)
                    }
                }
            }

            if (selectedTab == 0) {
                IncubatorAndEggsTab(
                    state = state,
                    onBuyEgg = onBuyEgg,
                    onHatchEgg = onHatchEgg,
                    onUnlockSecondSlot = onUnlockSecondIncubatorSlot
                )
            } else {
                PetRosterTab(
                    state = state,
                    onUnlockThirdSlot = onUnlockThirdPetSlot,
                    onToggleEquip = onToggleEquip
                )
            }
        }
    }
}

@Composable
private fun IncubatorAndEggsTab(
    state: GameState,
    onBuyEgg: (EggType) -> Unit,
    onHatchEgg: (Long) -> Unit,
    onUnlockSecondSlot: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Ranuras de Incubadora
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PixelIncubatorIcon(modifier = Modifier.size(26.dp))
                        Text(
                            text = "Incubadora (${state.incubatorEggs.size}/${state.incubatorSlotsUnlocked} ranuras)",
                            color = ParchmentText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    if (state.incubatorSlotsUnlocked < PetType.MAX_INCUBATOR_SLOTS) {
                        val cost = PetType.SECOND_INCUBATOR_SLOT_COST_SOLES
                        WoodPanel(
                            highlighted = state.soles >= cost,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            onClick = onUnlockSecondSlot
                        ) {
                            Text(
                                text = "+2.ª Ranura • $cost ☀",
                                color = SunOrange,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                if (state.incubatorEggs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFEDE0BE))
                            .border(1.dp, WoodOutline, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "Incubadora libre. Compra un huevo abajo con Soles (sigue incubando offline).",
                            color = Color(0xFF6B4728),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    state.incubatorEggs.forEach { egg ->
                        IncubatorEggRow(egg = egg, onHatch = { onHatchEgg(egg.id) })
                    }
                }
            }
        }

        // Tienda de Huevos
        item {
            Text(
                text = "Tienda de Huevos (Mascota repetida = 40% reembolso en Soles)",
                color = ParchmentText,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        items(EggType.regularEggs, key = { it.name }) { eggType ->
            val hasFreeSlot = state.incubatorEggs.size < state.incubatorSlotsUnlocked
            val canAfford = state.soles >= eggType.costSoles

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(ParchmentLight)
                    .border(1.5.dp, WoodOutline, RoundedCornerShape(8.dp))
                    .padding(9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(ParchmentBg)
                        .border(1.dp, WoodOutline, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    PixelEggIcon(eggType = eggType, modifier = Modifier.size(36.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${eggType.displayName} • ${eggType.hatchDurationSeconds / 60} min",
                        color = ParchmentText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = eggType.oddsSummary,
                        color = Color(0xFF6B4728),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Reembolso por repetida: +${eggType.duplicateRefundSoles} Soles (40%)",
                        color = Color(0xFF8B5E34),
                        fontSize = 9.sp
                    )
                }

                WoodPanel(
                    highlighted = hasFreeSlot && canAfford,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
                    onClick = { onBuyEgg(eggType) }
                ) {
                    Text(
                        text = "Incubar • ${eggType.costSoles} ☀",
                        color = SunOrange,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun IncubatorEggRow(
    egg: IncubatorEgg,
    onHatch: () -> Unit
) {
    val ready = egg.isReady
    val remSec = egg.remainingSecondsInt
    val progress = egg.progress

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (ready) Color(0xFFFFF4BE) else ParchmentLight)
            .border(
                width = if (ready) 2.dp else 1.5.dp,
                color = if (ready) Color(0xFFD68B00) else WoodOutline,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PixelEggIcon(eggType = egg.eggType, hasGlow = true, modifier = Modifier.size(34.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = egg.eggType.displayName,
                color = ParchmentText,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF5A361A))
                    .border(1.dp, WoodOutline, RoundedCornerShape(4.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progress.coerceIn(0.04f, 1f))
                        .background(if (ready) CoinGold else ProgressGreen)
                )
            }
            Text(
                text = if (ready) "¡Listo para eclosionar!" else "Eclosiona en ${FarmGameEngine.formatTimer(remSec)}",
                color = if (ready) Color(0xFF8C5300) else Color(0xFF6B4728),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
        if (ready) {
            WoodPanel(
                highlighted = true,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                onClick = onHatch
            ) {
                Text(
                    text = "¡Eclosionar!",
                    color = CoinGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
fun PetMutationBadge(
    mutation: PetMutation,
    modifier: Modifier = Modifier
) {
    val bgColor = Color(mutation.colorHex)
    val darkText = mutation == PetMutation.ESPECTRAL ||
        mutation == PetMutation.AFORTUNADA ||
        mutation == PetMutation.ALFA ||
        mutation == PetMutation.CELESTIAL
    val prefix = when (mutation) {
        PetMutation.ALFA -> "👑 "
        PetMutation.CELESTIAL -> "✦ "
        PetMutation.ESPECTRAL -> "👻 "
        PetMutation.AFORTUNADA -> "🍀 "
        PetMutation.FRENETICA -> "⚡ "
        PetMutation.NORMAL -> ""
    }
    Text(
        text = "$prefix${mutation.displayName}",
        color = if (darkText) Color(0xFF1F160C) else Color.White,
        fontSize = 8.5.sp,
        fontWeight = FontWeight.ExtraBold,
        maxLines = 1,
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .border(1.dp, WoodOutline.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
            .padding(horizontal = 5.dp, vertical = 1.dp)
    )
}

@Composable
private fun PetRosterTab(
    state: GameState,
    onUnlockThirdSlot: () -> Unit,
    onToggleEquip: (PetType) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFFFF3C8))
                    .border(1.dp, WoodOutline, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Activas: ${state.equippedPets.size}/${state.petEquipSlotsUnlocked} • Sin duplicados • Máx. 1 Mítica",
                    color = ParchmentText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                if (state.petEquipSlotsUnlocked < PetType.MAX_EQUIP_SLOTS) {
                    val cost = PetType.THIRD_EQUIP_SLOT_COST_SOLES
                    WoodPanel(
                        highlighted = state.soles >= cost,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        onClick = onUnlockThirdSlot
                    ) {
                        Text(
                            text = "+3.er Espacio • $cost ☀",
                            color = SunOrange,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        items(PetType.entries, key = { it.name }) { pet ->
            val isOwned = pet in state.ownedPets
            val isEquipped = pet in state.equippedPets
            val mutation = if (isOwned) state.petMutationOf(pet) else PetMutation.NORMAL
            val rarityColor = Color(pet.rarity.colorHex)
            val effectiveMaxCd = FarmGameEngine.effectiveAbilityCooldown(state, pet)
            val cdSec = ceil((state.petCooldowns[pet] ?: effectiveMaxCd).coerceAtMost(effectiveMaxCd).toDouble()).toInt()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        when {
                            isEquipped -> Color(0xFFFFF4C2)
                            isOwned -> ParchmentLight
                            else -> Color(0xFFE7DAC0)
                        }
                    )
                    .border(
                        width = if (isEquipped) 2.dp else 1.5.dp,
                        color = if (isEquipped) Color(0xFFD68B00) else WoodOutline,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(ParchmentBg)
                        .border(
                            width = if (isOwned && mutation != PetMutation.NORMAL) 1.5.dp else 1.dp,
                            color = if (isOwned && mutation != PetMutation.NORMAL) Color(mutation.colorHex) else WoodOutline,
                            shape = RoundedCornerShape(8.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    PixelPetIcon(
                        pet = pet,
                        mutation = mutation,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = pet.displayName,
                            color = ParchmentText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = pet.rarity.displayName,
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(rarityColor)
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                        if (isOwned) {
                            PetMutationBadge(mutation = mutation)
                        }
                        if (isEquipped) {
                            Text(
                                text = "Habilidad: ${FarmGameEngine.formatTimer(cdSec)}",
                                color = Color(0xFF2F7D1E),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    Text(
                        text = "Pasiva: ${pet.passiveDescription}",
                        color = ParchmentText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Activa: ${pet.activeDescription}",
                        color = Color(0xFF6B4728),
                        fontSize = 9.5.sp
                    )
                    if (isOwned && mutation != PetMutation.NORMAL) {
                        Text(
                            text = "✨ ${mutation.displayName}: ${mutation.shortEffect}",
                            color = Color(0xFF4A2B12),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                if (!isOwned) {
                    Text(
                        text = "En Huevos 🥚",
                        color = Color(0xFF8B5E34),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                } else {
                    ParchmentPanel(
                        highlighted = isEquipped,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
                        onClick = { onToggleEquip(pet) }
                    ) {
                        Text(
                            text = if (isEquipped) "Equipada ✓" else "Equipar",
                            color = ParchmentText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Modal de Inventario de Cosechas: inspecciona peso, mutaciones (tope 3) y vende frutos por Coins.
 */
@Composable
fun HarvestInventoryModal(
    state: GameState,
    onSellOne: (Long) -> Unit,
    onSellAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val sorted = state.harvestedInventory.sortedByDescending { it.sellValueCoins }
    val recordText = if (state.heaviestCropKg > 0.0) {
        "Récord de peso: ${FarmGameEngine.formatWeight(state.heaviestCropKg)} kg"
    } else {
        "Aún sin récord de peso"
    }

    RusticModalContainer(
        title = "Inventario de Cosechas (${sorted.size})",
        subtitle = "$recordText • Valor total: ${state.totalHarvestInventoryValue} Coins",
        onDismiss = onDismiss
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (sorted.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Cosecha tus cultivos maduros en la cuadrícula para venderlos aquí.",
                        color = ParchmentText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(sorted, key = { it.instanceId }) { crop ->
                        HarvestedCropRow(crop = crop, onSell = { onSellOne(crop.instanceId) })
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                WoodPanel(
                    modifier = Modifier.fillMaxWidth(),
                    highlighted = true,
                    contentPadding = PaddingValues(vertical = 9.dp),
                    onClick = onSellAll
                ) {
                    Text(
                        text = "💰 VENDER TODO (+${state.totalHarvestInventoryValue} Coins)",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun HarvestedCropRow(crop: HarvestedCrop, onSell: () -> Unit) {
    val def = SeedCatalog.getById(crop.seedId) ?: return
    val multSum = crop.totalMultiplier.roundToInt()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (crop.mutations.isNotEmpty()) Color(0xFFFFF5CC) else ParchmentLight)
            .border(1.5.dp, WoodOutline, RoundedCornerShape(8.dp))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PixelCropIcon(
            spriteId = def.spriteId,
            mutations = crop.mutations,
            modifier = Modifier.size(36.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "${def.name} • ${FarmGameEngine.formatWeight(crop.weightKg)} kg",
                    color = ParchmentText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                if (def.isExclusiveEventOnly) {
                    Text(
                        text = "🎄 ${def.rarity.displayName}",
                        color = Color.White,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(def.rarity.colorHex))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
            val mutText = if (crop.mutations.isEmpty()) {
                "Cultivo estándar (x1)"
            } else {
                crop.mutations.joinToString(" + ") { "${it.displayName}(x${it.valueMultiplier.roundToInt()})" } +
                    " = x$multSum"
            }
            Text(
                text = mutText,
                color = if (crop.mutations.isNotEmpty()) Color(0xFFA66200) else Color(0xFF6B4728),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
        WoodPanel(
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            onClick = onSell
        ) {
            Text(
                text = "Vender +${crop.sellValueCoins}",
                color = CoinGold,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun OfflineProgressModal(
    summary: OfflineProgressSummary,
    onDismiss: () -> Unit
) {
    val mins = summary.elapsedSeconds / 60
    val secs = summary.elapsedSeconds % 60
    val timeLabel = if (mins > 0) "${mins}m ${secs}s" else "${secs}s"

    RusticModalContainer(
        title = "⏳ ¡Bienvenido de vuelta a Rancho Solar!",
        subtitle = "Tu rancho siguió creciendo mientras estabas fuera",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(ParchmentLight)
                    .border(1.5.dp, WoodOutline, RoundedCornerShape(8.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Tiempo transcurrido: $timeLabel", color = ParchmentText, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                Text("Cultivos madurados: ${summary.cropsMatured}", color = Color(0xFF2F7D1E), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                if (summary.eggsReadyToHatch > 0) {
                    Text(
                        text = "🥚 Huevos listos para eclosionar: ${summary.eggsReadyToHatch}",
                        color = Color(0xFFB36200),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }
                if (summary.shopRotationsPassed > 0) {
                    Text(
                        text = "Renovaciones de tienda ocurridas: ${summary.shopRotationsPassed}",
                        color = Color(0xFF7B502A),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            WoodPanel(
                modifier = Modifier.width(220.dp),
                highlighted = true,
                contentPadding = PaddingValues(vertical = 9.dp),
                onClick = onDismiss
            ) {
                Text("¡Volver a Rancho Solar!", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            }
        }
    }
}

/**
 * Modal de Misiones Diarias (1 Fácil = 5 Soles, 1 Media = 10 Soles, 1 Difícil = 15 Soles)
 * + Cofre Bonus (+15 Soles extra y Coins según nivel) con reinicio anti-trampas cada 24h.
 */
@Composable
fun DailyMissionsModal(
    state: GameState,
    onClaimMission: (String) -> Unit,
    onClaimBonusChest: () -> Unit,
    onDismiss: () -> Unit
) {
    val completedCount = state.dailyMissions.count { it.isCompleted }

    RusticModalContainer(
        title = "📜 Misiones Diarias ($completedCount/3 completadas)",
        subtitle = "Reinicia en ${FarmGameEngine.formatLongTimer(state.dailyResetSecondsInt)} (reloj seguro) • Soles: ${state.soles} ☀",
        onDismiss = onDismiss
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.dailyMissions, key = { it.id }) { mission ->
                DailyMissionRow(
                    mission = mission,
                    onClaim = { onClaimMission(mission.id) }
                )
            }

            // Cofre Bonus al completar las 3 misiones diarias
            item {
                val canOpen = state.canClaimBonusChest
                val bg = when {
                    state.dailyBonusChestClaimed -> Color(0xFFE2D6B8)
                    canOpen -> Color(0xFFFFF1A8)
                    else -> ParchmentLight
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(bg)
                        .border(
                            width = if (canOpen) 2.dp else 1.5.dp,
                            color = if (canOpen) Color(0xFFD68B00) else WoodOutline,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🎁 Cofre Bonus Diario ($completedCount/3)",
                            color = ParchmentText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Recompensa: +${FarmGameEngine.DAILY_BONUS_CHEST_SOLES} Soles ☀ + ${state.bonusChestCoinsReward} Coins (Nivel ${state.level})",
                            color = Color(0xFF7B502A),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    when {
                        state.dailyBonusChestClaimed -> Text(
                            text = "Reclamado ✓",
                            color = Color(0xFF3E8E2E),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        canOpen -> WoodPanel(
                            highlighted = true,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                            onClick = onClaimBonusChest
                        ) {
                            Text(
                                text = "¡Abrir Cofre!",
                                color = CoinGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        else -> Text(
                            text = "Completa 3/3",
                            color = Color(0xFF8B5E34),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyMissionRow(
    mission: DailyMission,
    onClaim: () -> Unit
) {
    val diffColor = Color(mission.difficulty.badgeColorHex)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (mission.canClaim) Color(0xFFFFF4C2) else ParchmentLight)
            .border(
                width = if (mission.canClaim) 2.dp else 1.5.dp,
                color = if (mission.canClaim) Color(0xFFD68B00) else WoodOutline,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = mission.difficulty.label,
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(diffColor)
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                )
                Text(
                    text = mission.description,
                    color = ParchmentText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF5A361A))
                    .border(1.dp, WoodOutline, RoundedCornerShape(4.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(mission.ratio.coerceIn(0.03f, 1f))
                        .background(if (mission.isCompleted) CoinGold else ProgressGreen)
                )
            }
            Text(
                text = "Progreso: ${mission.progress} / ${mission.targetCount} • Premio: +${mission.rewardSoles} Soles ☀",
                color = Color(0xFF6B4728),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }

        when {
            mission.claimed -> Text(
                text = "Reclamada ✓",
                color = Color(0xFF3E8E2E),
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold
            )
            mission.canClaim -> WoodPanel(
                highlighted = true,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                onClick = onClaim
            ) {
                Text(
                    text = "+${mission.rewardSoles} ☀",
                    color = CoinGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            else -> Text(
                text = "+${mission.rewardSoles} ☀",
                color = SunOrange,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

/**
 * Modal de Mejoras y Expansiones de Terreno (6x4 -> 7x4 -> 7x5 -> 8x5 -> 8x6).
 */
@Composable
fun FarmExpansionsModal(
    state: GameState,
    onBuyExpansion: () -> Unit,
    onDismiss: () -> Unit
) {
    val nextTier = state.nextExpansionTier

    RusticModalContainer(
        title = "📈 Mejoras y Expansiones de Terreno",
        subtitle = "Terreno actual: ${state.gridCols}×${state.gridRows} (${state.tiles.size} casillas) • Nivel ${state.level} • Coins: ${state.coins} • Soles: ${state.soles} ☀",
        onDismiss = onDismiss
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(FarmExpansionTier.entries, key = { it.expansionIndex }) { tier ->
                val isUnlocked = state.expansionLevel >= tier.expansionIndex
                val isNext = nextTier?.expansionIndex == tier.expansionIndex
                val levelOk = state.level >= tier.requiredLevel
                val coinsOk = state.coins >= tier.costCoins
                val solesOk = state.soles >= tier.costSoles
                val canBuy = isNext && levelOk && coinsOk && solesOk

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when {
                                isUnlocked -> Color(0xFFDFF4D8)
                                isNext -> Color(0xFFFFF5CC)
                                else -> Color(0xFFE7DAC0)
                            }
                        )
                        .border(
                            width = if (isNext) 2.dp else 1.5.dp,
                            color = if (isNext) Color(0xFFD68B00) else WoodOutline,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${tier.title} — ${tier.tileCount} casillas",
                            color = ParchmentText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Requisitos: Nivel ${tier.requiredLevel} • ${tier.costCoins} Coins • ${tier.costSoles} Soles ☀",
                            color = Color(0xFF6B4728),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (isNext && !canBuy) {
                            val missing = buildList {
                                if (!levelOk) add("Nivel ${tier.requiredLevel}")
                                if (!coinsOk) add("${tier.costCoins} Coins")
                                if (!solesOk) add("${tier.costSoles} Soles")
                            }.joinToString(", ")
                            Text(
                                text = "Falta: $missing",
                                color = Color(0xFFA63224),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    when {
                        isUnlocked -> Text(
                            text = "Desbloqueada ✓",
                            color = Color(0xFF2F7D1E),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        isNext -> WoodPanel(
                            highlighted = canBuy,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            onClick = onBuyExpansion
                        ) {
                            Text(
                                text = "Expandir",
                                color = if (canBuy) CoinGold else Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        else -> Text(
                            text = "Bloqueada",
                            color = Color(0xFF8B5E34),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Modal de Ajustes de Audio (Fase 4):
 * Permite activar o silenciar Música (bgm_rancho / bgm_navidad) y Efectos SFX (SoundPool),
 * guardando la preferencia en SharedPreferences.
 */
@Composable
fun AudioSettingsModal(
    settings: AudioSettings,
    onToggleMusic: () -> Unit,
    onToggleSfx: () -> Unit,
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
                .fillMaxWidth(0.50f)
                .clickable(enabled = false) {},
            cornerRadius = 12.dp,
            contentPadding = PaddingValues(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🔊 Ajustes de Audio",
                        color = ParchmentText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    WoodPanel(
                        modifier = Modifier.size(28.dp),
                        cornerRadius = 7.dp,
                        contentPadding = PaddingValues(0.dp),
                        onClick = onDismiss
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cerrar",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Música de fondo (MediaPlayer)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(ParchmentLight)
                        .border(1.5.dp, WoodOutline, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "🎵 Música de Fondo",
                            color = ParchmentText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Rancho Solar y Feria Navideña",
                            color = Color(0xFF6B4728),
                            fontSize = 9.5.sp
                        )
                    }
                    WoodPanel(
                        highlighted = settings.musicEnabled,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        onClick = onToggleMusic
                    ) {
                        Text(
                            text = if (settings.musicEnabled) "ON" else "OFF",
                            color = if (settings.musicEnabled) CoinGold else Color(0xFFFFB0B0),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                // Efectos de sonido cortos (SoundPool)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(ParchmentLight)
                        .border(1.5.dp, WoodOutline, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "✨ Efectos de Sonido (SFX)",
                            color = ParchmentText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Siembra, cosecha, monedas, mutaciones y regalos",
                            color = Color(0xFF6B4728),
                            fontSize = 9.5.sp
                        )
                    }
                    WoodPanel(
                        highlighted = settings.sfxEnabled,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        onClick = onToggleSfx
                    ) {
                        Text(
                            text = if (settings.sfxEnabled) "ON" else "OFF",
                            color = if (settings.sfxEnabled) CoinGold else Color(0xFFFFB0B0),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}
