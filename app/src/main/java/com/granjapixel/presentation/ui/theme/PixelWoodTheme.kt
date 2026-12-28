package com.granjapixel.presentation.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Paleta 16-bit Cozy: madera rústica, pergamino, tierra cálida y pradera vibrante
val WoodOutline = Color(0xFF432312)
val WoodDark = Color(0xFF7D4822)
val WoodMid = Color(0xFFA76734)
val WoodLight = Color(0xFFC9864B)
val WoodHighlight = Color(0xFFE0A66C)

val ParchmentBg = Color(0xFFF6E7C1)
val ParchmentLight = Color(0xFFFFF6DC)
val ParchmentBorder = Color(0xFF8B5E34)
val ParchmentText = Color(0xFF3E2411)

val GrassBase = Color(0xFF6CB536)
val GrassDark = Color(0xFF4D8E24)
val GrassLight = Color(0xFF86CF49)
val YardDirt = Color(0xFFE1A645)
val YardDirtShade = Color(0xFFCC8D34)

val CoinGold = Color(0xFFFFD447)
val CoinShadow = Color(0xFFC98212)
val SunOrange = Color(0xFFFF9F1C)
val WeatherSky = Color(0xFF3B8BC4)
val WeatherSkyDark = Color(0xFF235C8C)
val ProgressGreen = Color(0xFF62C741)

private val PixelWoodColorScheme = lightColorScheme(
    primary = WoodMid,
    onPrimary = Color.White,
    secondary = GrassBase,
    onSecondary = Color.White,
    tertiary = CoinGold,
    onTertiary = WoodOutline,
    background = GrassBase,
    onBackground = ParchmentText,
    surface = ParchmentBg,
    onSurface = ParchmentText,
    surfaceVariant = ParchmentLight,
    onSurfaceVariant = Color(0xFF6E4726),
    outline = WoodOutline
)

private val PixelTypography = Typography(
    titleLarge = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 18.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 14.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 12.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 10.sp)
)

@Composable
fun GranjaPixelTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PixelWoodColorScheme,
        typography = PixelTypography,
        content = content
    )
}

/**
 * Panel rústico de madera 16-bit con doble borde pixelado y bisel superior claro.
 */
@Composable
fun WoodPanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 8.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 8.dp, vertical = 5.dp),
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val bgBrush = if (highlighted) {
        Brush.verticalGradient(listOf(WoodHighlight, WoodLight, WoodMid))
    } else {
        Brush.verticalGradient(listOf(WoodLight, WoodMid, WoodDark))
    }

    val baseMod = modifier
        .clip(shape)
        .background(bgBrush)
        .border(width = 2.dp, color = WoodOutline, shape = shape)
        .padding(1.5.dp)
        .border(
            width = 1.dp,
            color = if (highlighted) CoinGold else WoodHighlight.copy(alpha = 0.65f),
            shape = RoundedCornerShape((cornerRadius - 2.dp).coerceAtLeast(2.dp))
        )

    Box(
        modifier = if (onClick != null) {
            baseMod.clickable(onClick = onClick).padding(contentPadding)
        } else {
            baseMod.padding(contentPadding)
        },
        contentAlignment = Alignment.Center,
        content = content
    )
}

/**
 * Panel estilo pergamino rústico para botones grandes, tooltips y modales.
 */
@Composable
fun ParchmentPanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 8.dp,
    contentPadding: PaddingValues = PaddingValues(10.dp),
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val bg = if (highlighted) Color(0xFFFFF2B8) else ParchmentBg

    val baseMod = modifier
        .clip(shape)
        .background(bg)
        .border(
            width = 2.dp,
            color = if (highlighted) CoinShadow else WoodOutline,
            shape = shape
        )
        .padding(1.5.dp)
        .border(
            width = 1.dp,
            color = ParchmentLight,
            shape = RoundedCornerShape((cornerRadius - 2.dp).coerceAtLeast(2.dp))
        )

    Box(
        modifier = if (onClick != null) {
            baseMod.clickable(onClick = onClick).padding(contentPadding)
        } else {
            baseMod.padding(contentPadding)
        },
        contentAlignment = Alignment.Center,
        content = content
    )
}
