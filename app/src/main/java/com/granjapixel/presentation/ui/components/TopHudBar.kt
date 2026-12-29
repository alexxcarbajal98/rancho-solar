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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.granjapixel.domain.engine.FarmGameEngine
import com.granjapixel.domain.model.GameState
import com.granjapixel.domain.model.WeatherType
import com.granjapixel.presentation.ui.graphics.PixelSpriteImage
import com.granjapixel.presentation.ui.graphics.PixelSpriteLoader
import com.granjapixel.presentation.ui.theme.CoinGold
import com.granjapixel.presentation.ui.theme.SunOrange
import com.granjapixel.presentation.ui.theme.WoodOutline
import com.granjapixel.presentation.ui.theme.WoodPanel
import java.text.NumberFormat
import java.util.Locale

/**
 * Barra superior estilo madera tallada pixel art fiel a la referencia visual (una sola fila):
 * - Izquierda: Nivel + placa Granjero con barra XP dorada.
 * - Centro-izq: Cápsulas de Monedas (`ic_coin`) y Soles (`ic_sol`).
 * - Derecha: Tarjeta de Clima (`ic_weather_*`), placa `TIENDA: mm:ss`, accesos Feria/Misiones
 *   con badge y botón de Ajustes/Audio (`⚙`).
 */
@Composable
fun TopHudBar(
    state: GameState,
    isAudioMuted: Boolean,
    onOpenShop: () -> Unit,
    onOpenMissions: () -> Unit,
    onOpenChristmasFair: () -> Unit,
    onOpenAudioSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val numberFmt = NumberFormat.getIntegerInstance(Locale.US)
    val weather = state.weather
    val weatherBaseColor = Color(weather.type.badgeColorHex)
    val weatherIcon = when (weather.type) {
        WeatherType.SUNNY -> Icons.Rounded.WbSunny
        WeatherType.RAIN -> Icons.Rounded.WaterDrop
        WeatherType.HIGH_WIND -> Icons.Rounded.Air
        WeatherType.SNOW -> Icons.Rounded.AcUnit
        WeatherType.HEATWAVE -> Icons.Rounded.Whatshot
        WeatherType.THUNDERSTORM -> Icons.Rounded.Bolt
        WeatherType.BLOOD_MOON -> Icons.Rounded.Nightlight
        WeatherType.METEOR_SHOWER -> Icons.Rounded.AutoAwesome
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // 1. IZQUIERDA: Nivel + Granjero + Barra XP + Monedas + Soles
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            WoodPanel(
                cornerRadius = 8.dp,
                contentPadding = PaddingValues(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF6B3A1B))
                            .border(1.2.dp, WoodOutline, RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "Nivel",
                            color = Color(0xFFFFF3D1),
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = "${state.level}",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                    Column {
                        Text(
                            text = state.farmerName,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .width(64.dp)
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF4F2B14))
                                .border(1.dp, WoodOutline, RoundedCornerShape(4.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(state.xpProgress.coerceIn(0.08f, 1f))
                                    .background(CoinGold)
                            )
                        }
                    }
                }
            }

            // Cápsula de Monedas (ic_coin)
            WoodPanel(
                cornerRadius = 8.dp,
                contentPadding = PaddingValues(horizontal = 7.dp, vertical = 5.dp),
                onClick = onOpenShop
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PixelSpriteImage(
                        resourceName = PixelSpriteLoader.IC_COIN,
                        modifier = Modifier.size(17.dp),
                        fallback = {
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = "Monedas",
                                tint = CoinGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                    Text(
                        text = numberFmt.format(state.coins),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }

            // Cápsula de Soles (ic_sol)
            WoodPanel(
                cornerRadius = 8.dp,
                contentPadding = PaddingValues(horizontal = 7.dp, vertical = 5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PixelSpriteImage(
                        resourceName = PixelSpriteLoader.IC_SOL,
                        modifier = Modifier.size(17.dp),
                        fallback = {
                            Icon(
                                imageVector = Icons.Rounded.WbSunny,
                                contentDescription = "Soles",
                                tint = SunOrange,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                    Text(
                        text = "${state.soles}",
                        color = Color(0xFFFFF4D2),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }

        // 2. DERECHA: Clima + TIENDA: mm:ss + Feria/Misiones + Ajustes/Audio (⚙)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Tarjeta redondeada de Clima (como el recuadro azul LLUVIA en la referencia)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(weatherBaseColor, weatherBaseColor.copy(alpha = 0.80f))
                        )
                    )
                    .border(
                        width = 2.dp,
                        color = if (weather.type.isSpecialEvent) Color(0xFFA9E4FF) else WoodOutline,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PixelSpriteImage(
                            resourceName = PixelSpriteLoader.weatherSpriteName(weather.type),
                            modifier = Modifier.size(14.dp),
                            fallback = {
                                Icon(
                                    imageVector = weatherIcon,
                                    contentDescription = "Clima",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        )
                        Text(
                            text = weather.type.displayName.uppercase(),
                            color = Color.White,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = "${weather.type.shortBonusLabel} (${FarmGameEngine.formatTimer(weather.remainingSecondsInt)})",
                        color = Color(0xFFEAF8FF),
                        fontSize = 7.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            // Placa de madera TIENDA: mm:ss ⏰ (como en la referencia)
            WoodPanel(
                cornerRadius = 8.dp,
                contentPadding = PaddingValues(horizontal = 7.dp, vertical = 5.dp),
                onClick = onOpenShop
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "TIENDA: ${FarmGameEngine.formatTimer(state.shopResetSecondsInt)}",
                        color = Color.White,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                    Icon(
                        imageVector = Icons.Rounded.Alarm,
                        contentDescription = "Reinicio de tienda",
                        tint = Color(0xFFFF6B6B),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            // Botón compacto Feria Navideña con badge de boletos
            Box {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFFB3242D), Color(0xFF7D161E))
                            )
                        )
                        .border(1.8.dp, CoinGold, RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenChristmasFair)
                        .padding(horizontal = 6.dp, vertical = 5.dp)
                ) {
                    PixelSpriteImage(
                        resourceName = PixelSpriteLoader.IC_TICKET_XMAS,
                        modifier = Modifier.size(16.dp),
                        fallback = {
                            Icon(
                                imageVector = Icons.Rounded.CardGiftcard,
                                contentDescription = "Feria",
                                tint = CoinGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
                if (state.christmasTickets > 0) {
                    NotificationDotBadge(
                        count = state.christmasTickets,
                        bgColor = Color(0xFF1F6E3C),
                        textColor = CoinGold,
                        modifier = Modifier.align(Alignment.TopEnd)
                    )
                }
            }

            // Botón compacto Misiones con badge de recompensa lista
            Box {
                WoodPanel(
                    highlighted = state.claimableMissionCount > 0,
                    cornerRadius = 8.dp,
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp),
                    onClick = onOpenMissions
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Assignment,
                        contentDescription = "Misiones",
                        tint = CoinGold,
                        modifier = Modifier.size(16.dp)
                    )
                }
                if (state.claimableMissionCount > 0) {
                    NotificationDotBadge(
                        count = state.claimableMissionCount,
                        bgColor = Color(0xFFE53935),
                        textColor = Color.White,
                        modifier = Modifier.align(Alignment.TopEnd)
                    )
                }
            }

            // Botón cuadrado de madera Ajustes / Audio (⚙ como en la esquina derecha de la referencia)
            WoodPanel(
                highlighted = !isAudioMuted,
                cornerRadius = 8.dp,
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp),
                onClick = onOpenAudioSettings
            ) {
                Icon(
                    imageVector = if (isAudioMuted) Icons.Rounded.VolumeOff else Icons.Rounded.Settings,
                    contentDescription = "Ajustes y Audio",
                    tint = if (isAudioMuted) Color(0xFFFF8A80) else Color(0xFFFFF3D1),
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

@Composable
private fun NotificationDotBadge(
    count: Int,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(14.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(1.2.dp, CoinGold, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (count > 9) "9+" else "$count",
            color = textColor,
            fontSize = 7.5.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1
        )
    }
}
