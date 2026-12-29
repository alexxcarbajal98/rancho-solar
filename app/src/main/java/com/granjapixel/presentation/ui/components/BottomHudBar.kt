package com.granjapixel.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.SportsEsports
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
 * Barra inferior fiel a la referencia visual de Rancho Solar:
 * - Tabla de madera centrada con los 5 botones amplios: SEMILLAS, HERRAMIENTAS, MASCOTAS, TIENDA, MEJORAS.
 * - Esquina inferior derecha: globo "Crecimiento Offline Activo ⏳" (o "Vender todo") sobre
 *   los 3 botones cuadrados de madera: Regadera, Pala e Inventario.
 */
@Composable
fun BottomHudOverlay(
    state: GameState,
    seedDrawerOpen: Boolean,
    onToggleSeedDrawer: () -> Unit,
    onOpenTools: () -> Unit,
    onOpenPets: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenChristmasFair: () -> Unit,
    onOpenMiniGames: () -> Unit = {},
    onOpenMissions: () -> Unit,
    onOpenUpgrades: () -> Unit,
    onSelectWaterTool: () -> Unit,
    onSelectShovelTool: () -> Unit,
    onOpenInventory: () -> Unit,
    onQuickSellAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Globo flotante en esquina inferior derecha (Crecimiento Offline / Vender Todo)
        if (state.harvestedInventory.isNotEmpty()) {
            ParchmentPanel(
                highlighted = true,
                cornerRadius = 8.dp,
                contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                onClick = onQuickSellAll
            ) {
                Text(
                    text = "💰 Vender todo (+${state.totalHarvestInventoryValue} Coins)",
                    color = ParchmentText,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        } else {
            ParchmentPanel(
                cornerRadius = 8.dp,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "Crecimiento Offline Activo ⏳",
                    color = ParchmentText,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Tabla inferior de madera centrada (Inventario, Tienda y Herramientas ahora se abren tocando sus puestos en el mapa)
            WoodPanel(
                modifier = Modifier.weight(1f),
                cornerRadius = 10.dp,
                contentPadding = PaddingValues(horizontal = 7.dp, vertical = 5.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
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
                        label = "MASCOTAS",
                        icon = Icons.Rounded.Pets,
                        iconTint = Color(0xFFA8642D),
                        highlighted = state.readyEggCount > 0,
                        badgeCount = state.readyEggCount,
                        badgeColor = Color(0xFFE67E22),
                        onClick = onOpenPets
                    )
                    BottomMenuButton(
                        label = "MINIJUEGOS",
                        icon = Icons.Rounded.SportsEsports,
                        iconTint = Color(0xFF1F6E9C),
                        highlighted = state.totalMiniGameChargesAvailable > 0,
                        badgeCount = state.totalMiniGameChargesAvailable,
                        badgeColor = Color(0xFF1F6E9C),
                        onClick = onOpenMiniGames
                    )
                    BottomMenuButton(
                        label = "FERIA",
                        icon = Icons.Rounded.CardGiftcard,
                        iconTint = Color(0xFFB3242D),
                        highlighted = state.christmasTickets > 0,
                        badgeCount = state.christmasTickets,
                        badgeColor = Color(0xFF1F6E3C),
                        onClick = onOpenChristmasFair
                    )
                    BottomMenuButton(
                        label = "MISIONES",
                        icon = Icons.Rounded.Assignment,
                        iconTint = Color(0xFFC77416),
                        highlighted = state.claimableMissionCount > 0,
                        badgeCount = state.claimableMissionCount,
                        badgeColor = Color(0xFFE53935),
                        onClick = onOpenMissions
                    )
                    BottomMenuButton(
                        label = "MEJORAS",
                        icon = Icons.Rounded.TrendingUp,
                        iconTint = Color(0xFF7D4822),
                        onClick = onOpenUpgrades
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Botones rápidos de campo a la derecha (Regadera y Pala; Inventario se abre tocando el Baúl/Cofre)
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuickToolSquareButton(
                    icon = Icons.Rounded.WaterDrop,
                    contentDesc = "Regadera",
                    iconTint = Color(0xFF8CD9F8),
                    active = state.activeTool == ActiveTool.WATER,
                    onClick = onSelectWaterTool
                )
                QuickToolSquareButton(
                    icon = Icons.Rounded.Construction,
                    contentDesc = "Pala",
                    iconTint = Color(0xFFE6DEC8),
                    active = state.activeTool == ActiveTool.SHOVEL,
                    onClick = onSelectShovelTool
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
    badgeCount: Int = 0,
    badgeColor: Color = Color(0xFFE53935),
    onClick: () -> Unit
) {
    Box {
        ParchmentPanel(
            cornerRadius = 7.dp,
            highlighted = highlighted,
            contentPadding = PaddingValues(horizontal = 9.dp, vertical = 6.dp),
            onClick = onClick
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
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
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(15.dp)
                    .clip(CircleShape)
                    .background(badgeColor)
                    .border(1.2.dp, CoinGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (badgeCount > 9) "9+" else "$badgeCount",
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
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
            modifier = Modifier.size(40.dp),
            cornerRadius = 8.dp,
            highlighted = active,
            contentPadding = PaddingValues(0.dp),
            onClick = onClick
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDesc,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD93B3B))
                    .border(1.2.dp, WoodOutline, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (badgeCount > 99) "99" else "$badgeCount",
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }
    }
}
