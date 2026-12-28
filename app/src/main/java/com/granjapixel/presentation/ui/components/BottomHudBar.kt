package com.granjapixel.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.granjapixel.domain.model.ActiveTool
import com.granjapixel.domain.model.GameState
import com.granjapixel.presentation.ui.theme.CoinGold
import com.granjapixel.presentation.ui.theme.ParchmentPanel
import com.granjapixel.presentation.ui.theme.ParchmentText
import com.granjapixel.presentation.ui.theme.WoodOutline
import com.granjapixel.presentation.ui.theme.WoodPanel

/**
 * Barra inferior central (Semillas, Herramientas, Mascotas, Tienda y Mejoras)
 * y esquina inferior derecha (Regadera, Pala, Inventario + badge Offline / Vender rápido).
 */
@Composable
fun BottomHudOverlay(
    state: GameState,
    seedDrawerOpen: Boolean,
    onToggleSeedDrawer: () -> Unit,
    onOpenTools: () -> Unit,
    onOpenPets: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenUpgrades: () -> Unit,
    onSelectWaterTool: () -> Unit,
    onSelectShovelTool: () -> Unit,
    onOpenInventory: () -> Unit,
    onQuickSellAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        // Barra inferior central estilo tabla de madera
        WoodPanel(
            modifier = Modifier.align(Alignment.BottomCenter),
            cornerRadius = 10.dp,
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomMenuButton(
                    label = "SEMILLAS",
                    icon = Icons.Rounded.Eco,
                    iconTint = Color(0xFF3A8F28),
                    highlighted = seedDrawerOpen || state.activeTool == ActiveTool.PLANT,
                    onClick = onToggleSeedDrawer
                )
                BottomMenuButton(
                    label = "HERRAMIENTAS",
                    icon = Icons.Rounded.Build,
                    iconTint = Color(0xFF6B5344),
                    highlighted = state.activeTool == ActiveTool.PLACE_SPRINKLER,
                    onClick = onOpenTools
                )
                val readyEggs = state.readyEggCount
                BottomMenuButton(
                    label = when {
                        readyEggs > 0 -> "MASCOTAS 🥚!"
                        state.equippedPets.isNotEmpty() -> "MASCOTAS (${state.equippedPets.size}/${state.petEquipSlotsUnlocked})"
                        else -> "MASCOTAS"
                    },
                    icon = Icons.Rounded.Pets,
                    iconTint = Color(0xFFA8642D),
                    highlighted = readyEggs > 0,
                    onClick = onOpenPets
                )
                BottomMenuButton(
                    label = "TIENDA",
                    icon = Icons.Rounded.ShoppingCart,
                    iconTint = Color(0xFF3E6F9E),
                    onClick = onOpenShop
                )
                BottomMenuButton(
                    label = "MEJORAS",
                    icon = Icons.Rounded.TrendingUp,
                    iconTint = Color(0xFFC77416),
                    onClick = onOpenUpgrades
                )
            }
        }

        // Esquina inferior derecha: tooltip Crecimiento Offline / Vender rápido + Regadera, Pala, Inventario
        Column(
            modifier = Modifier.align(Alignment.BottomEnd),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (state.harvestedInventory.isNotEmpty()) {
                ParchmentPanel(
                    highlighted = true,
                    cornerRadius = 8.dp,
                    contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                    onClick = onQuickSellAll
                ) {
                    Text(
                        text = "💰 Vender Todo (+${state.totalHarvestInventoryValue} Coins)",
                        color = ParchmentText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            } else {
                ParchmentPanel(
                    cornerRadius = 8.dp,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "⏳ Crecimiento Offline Activo",
                        color = ParchmentText,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                QuickToolSquareButton(
                    icon = Icons.Rounded.WaterDrop,
                    contentDesc = "Regadera",
                    iconTint = Color(0xFF56CCF2),
                    active = state.activeTool == ActiveTool.WATER,
                    onClick = onSelectWaterTool
                )
                QuickToolSquareButton(
                    icon = Icons.Rounded.Construction,
                    contentDesc = "Pala",
                    iconTint = Color(0xFFE0D7C6),
                    active = state.activeTool == ActiveTool.SHOVEL,
                    onClick = onSelectShovelTool
                )
                QuickToolSquareButton(
                    icon = Icons.Rounded.Inventory2,
                    contentDesc = "Inventario",
                    iconTint = CoinGold,
                    active = false,
                    badgeCount = state.harvestedInventory.size,
                    onClick = onOpenInventory
                )
            }
        }
    }
}

@Composable
private fun BottomMenuButton(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    ParchmentPanel(
        cornerRadius = 7.dp,
        highlighted = highlighted,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
        onClick = onClick
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                color = ParchmentText,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun QuickToolSquareButton(
    icon: ImageVector,
    contentDesc: String,
    iconTint: Color,
    active: Boolean,
    badgeCount: Int = 0,
    onClick: () -> Unit
) {
    Box {
        WoodPanel(
            modifier = Modifier.size(44.dp),
            cornerRadius = 9.dp,
            highlighted = active,
            contentPadding = PaddingValues(0.dp),
            onClick = onClick
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDesc,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        }
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD93B3B))
                    .border(1.5.dp, WoodOutline, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (badgeCount > 99) "99" else "$badgeCount",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
