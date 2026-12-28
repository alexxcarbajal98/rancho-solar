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
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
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
 * Barra superior estilo madera rústica adaptada a pantalla horizontal:
 * Nivel + XP, Coins (`ic_coin`), Soles (`ic_sol`), Feria Navideña (`ic_ticket_xmas`),
 * Misiones Diarias, Clima (`ic_weather_*`), Timer de Tienda y Ajustes de Audio.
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
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Grupo izquierdo: Nivel + XP, Coins y Soles
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            WoodPanel(contentPadding = PaddingValues(horizontal = 7.dp, vertical = 4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Nivel",
                            color = Color(0xFFFFF3D1),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${state.level}",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Column {
                        Text(
                            text = state.farmerName,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .width(58.dp)
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF4F2B14))
                                .border(1.dp, WoodOutline, RoundedCornerShape(4.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(state.xpProgress.coerceIn(0.05f, 1f))
                                    .background(CoinGold)
                            )
                        }
                    }
                }
            }

            WoodPanel(contentPadding = PaddingValues(horizontal = 7.dp, vertical = 5.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PixelSpriteImage(
                        resourceName = PixelSpriteLoader.IC_COIN,
                        modifier = Modifier.size(18.dp),
                        fallback = {
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = "Coins",
                                tint = CoinGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                    Text(
                        text = numberFmt.format(state.coins),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            WoodPanel(contentPadding = PaddingValues(horizontal = 7.dp, vertical = 5.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PixelSpriteImage(
                        resourceName = PixelSpriteLoader.IC_SOL,
                        modifier = Modifier.size(18.dp),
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
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // Grupo derecho: Feria Navideña, Misiones, Clima, Temporizador de Tienda y Audio
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Botón festivo de Feria Navideña con ic_ticket_xmas y badge de boletos
            Box {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFFB3242D), Color(0xFF7D161E))
                            )
                        )
                        .border(2.dp, CoinGold, RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenChristmasFair)
                        .padding(horizontal = 7.dp, vertical = 5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PixelSpriteImage(
                            resourceName = PixelSpriteLoader.IC_TICKET_XMAS,
                            modifier = Modifier.size(17.dp),
                            fallback = {
                                Icon(
                                    imageVector = Icons.Rounded.CardGiftcard,
                                    contentDescription = "Feria Navideña",
                                    tint = CoinGold,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        )
                        Text(
                            text = "FERIA",
                            color = Color.White,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                if (state.christmasTickets > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(15.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1F6E3C))
                            .border(1.5.dp, CoinGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${state.christmasTickets}",
                            color = CoinGold,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Botón de Misiones Diarias con punto/badge de recompensa lista
            Box {
                WoodPanel(
                    highlighted = state.claimableMissionCount > 0,
                    contentPadding = PaddingValues(horizontal = 7.dp, vertical = 5.dp),
                    onClick = onOpenMissions
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Assignment,
                            contentDescription = "Misiones",
                            tint = CoinGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "MISIONES",
                            color = Color.White,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                if (state.claimableMissionCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(15.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE53935))
                            .border(1.5.dp, CoinGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${state.claimableMissionCount}",
                            color = Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Clima dinámico con sprites ic_weather_* (FilterQuality.None)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(weatherBaseColor, weatherBaseColor.copy(alpha = 0.78f))
                        )
                    )
                    .border(
                        width = 2.dp,
                        color = if (weather.type.isSpecialEvent) CoinGold else WoodOutline,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PixelSpriteImage(
                        resourceName = PixelSpriteLoader.weatherSpriteName(weather.type),
                        modifier = Modifier.size(18.dp),
                        fallback = {
                            Icon(
                                imageVector = weatherIcon,
                                contentDescription = "Clima",
                                tint = CoinGold,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${weather.type.displayName} (${FarmGameEngine.formatTimer(weather.remainingSecondsInt)})",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = weather.type.shortBonusLabel,
                            color = Color(0xFFFFF8DC),
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Temporizador de tienda
            WoodPanel(
                contentPadding = PaddingValues(horizontal = 7.dp, vertical = 5.dp),
                onClick = onOpenShop
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "TIENDA: ${FarmGameEngine.formatTimer(state.shopResetSecondsInt)}",
                        color = Color.White,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Icon(
                        imageVector = Icons.Rounded.Alarm,
                        contentDescription = "Reinicio de tienda",
                        tint = Color(0xFFFF7A7A),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            // Botón de Ajustes de Audio (Música ON/OFF y SFX ON/OFF)
            WoodPanel(
                highlighted = !isAudioMuted,
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp),
                onClick = onOpenAudioSettings
            ) {
                Icon(
                    imageVector = if (isAudioMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                    contentDescription = "Ajustes de Audio",
                    tint = if (isAudioMuted) Color(0xFFFF8A80) else CoinGold,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
