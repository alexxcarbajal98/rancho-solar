package com.granjapixel.presentation.ui.graphics

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.granjapixel.domain.model.CropMutation
import com.granjapixel.domain.model.CropSpriteId
import com.granjapixel.domain.model.EggType
import com.granjapixel.domain.model.GrowthVisualStage
import com.granjapixel.domain.model.PetType
import com.granjapixel.domain.model.WeatherType
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt

/**
 * Cargador seguro y en caché de sprites Pixel Art reales desde `res/drawable-nodpi/`.
 * - Renderiza SIEMPRE con [FilterQuality.None] para mantener los bordes pixelados nítidos.
 * - Protección anti-crashes: si falta un archivo en `drawable-nodpi/`, devuelve `null` y
 *   el renderizador usa el fallback procedural sin cerrar la app.
 */
object PixelSpriteLoader {

    const val TILE_GRASS = "tile_grass"
    const val TILE_FARM_DIRT = "tile_farm_dirt"
    const val TILE_SOIL_DRY = "tile_soil_dry"
    const val TILE_SOIL_WET = "tile_soil_wet"
    const val TILE_SOIL_SNOW = "tile_soil_snow"
    const val TILE_DIRT_PATH = "tile_dirt_path"
    const val TILE_WATER = "tile_water"

    const val ENV_HOUSE = "env_house"
    const val ENV_TREE = "env_tree"
    const val ENV_BLOSSOM_TREE = "env_blossom_tree"
    const val ENV_FENCE = "env_fence"
    const val ENV_FENCE_V = "env_fence_v"
    const val ENV_WELL = "env_well"
    const val ENV_BEEHIVE = "env_beehive"
    const val ENV_SHIPPING_BIN = "env_shipping_bin"
    const val ENV_SHOP_STALL = "env_shop_stall"
    const val ENV_TOOL_SHED = "env_tool_shed"
    const val ENV_FARMER = "env_farmer"

    const val OBJ_SPRINKLER = "obj_sprinkler"
    const val OBJ_INCUBATOR = "obj_incubator"
    const val OBJ_GOLDEN_EGG = "obj_golden_egg"
    const val OBJ_GIFT_BOX = "obj_gift_box"

    const val IC_COIN = "ic_coin"
    const val IC_SOL = "ic_sol"
    const val IC_TICKET_XMAS = "ic_ticket_xmas"
    const val IC_WEATHER_SUN = "ic_weather_sun"
    const val IC_WEATHER_RAIN = "ic_weather_rain"
    const val IC_WEATHER_SNOW = "ic_weather_snow"
    const val IC_WEATHER_STAR = "ic_weather_star"
    const val IC_WEATHER_BLOODMOON = "ic_weather_bloodmoon"

    const val CROP_STAGE_SEED = "crop_stage_seed"
    const val CROP_STAGE_SPROUT = "crop_stage_sprout"

    private class CachedEntry(val bitmap: ImageBitmap?)

    private val cache = ConcurrentHashMap<String, CachedEntry>()

    /**
     * Carga (y guarda en caché) un sprite PNG de `res/drawable-nodpi/` por nombre sin extensión.
     * Nunca lanza excepción si el archivo no existe o no se puede decodificar.
     */
    fun loadOrNull(context: Context, resourceName: String): ImageBitmap? {
        cache[resourceName]?.let { return it.bitmap }

        val decoded = runCatching {
            val res = context.resources
            val resId = res.getIdentifier(resourceName, "drawable", context.packageName)
            if (resId == 0) {
                null
            } else {
                val opts = BitmapFactory.Options().apply {
                    inScaled = false
                }
                BitmapFactory.decodeResource(res, resId, opts)?.asImageBitmap()
            }
        }.getOrNull()

        cache[resourceName] = CachedEntry(decoded)
        return decoded
    }

    fun soilSpriteName(
        isWatered: Boolean,
        hasSprinklerCoverage: Boolean,
        weather: WeatherType
    ): String = when {
        weather == WeatherType.SNOW -> TILE_SOIL_SNOW
        isWatered || hasSprinklerCoverage -> TILE_SOIL_WET
        else -> TILE_SOIL_DRY
    }

    fun cropSpriteName(spriteId: CropSpriteId, stage: GrowthVisualStage): String? = when (stage) {
        GrowthVisualStage.EMPTY -> null
        GrowthVisualStage.SEED -> CROP_STAGE_SEED
        GrowthVisualStage.SPROUT, GrowthVisualStage.GROWING -> CROP_STAGE_SPROUT
        GrowthVisualStage.MATURE -> matureCropSpriteName(spriteId)
    }

    fun matureCropSpriteName(spriteId: CropSpriteId): String = when (spriteId) {
        CropSpriteId.CARROT -> "crop_zanahoria"
        CropSpriteId.LETTUCE -> "crop_lechuga"
        CropSpriteId.STRAWBERRY -> "crop_fresa"
        CropSpriteId.TOMATO -> "crop_tomate"
        CropSpriteId.GOLDEN_CORN -> "crop_maiz_dorado"
        CropSpriteId.PUMPKIN -> "crop_calabaza"
        CropSpriteId.BLUEBERRY -> "crop_arandano"
        CropSpriteId.SOLAR_MANGO -> "crop_mango_solar"
        CropSpriteId.DRAGON_FRUIT -> "crop_fruta_dragon"
        CropSpriteId.STAR_LOTUS -> "crop_loto_estelar"
        CropSpriteId.GINGERBREAD_SPROUT -> "crop_jengibre"
        CropSpriteId.CANDY_CANE -> "crop_baston_caramelo"
        CropSpriteId.CARAMEL_APPLE -> "crop_manzana_acaramelada"
        CropSpriteId.FROST_BERRY -> "crop_baya_escarcha"
        CropSpriteId.POINSETTIA -> "crop_nochebuena"
        CropSpriteId.GOLDEN_MISTLETOE -> "crop_muerdago_dorado"
        CropSpriteId.CRYSTAL_PINE -> "crop_pino_cristal"
    }

    fun petSpriteName(pet: PetType): String = when (pet) {
        PetType.FARM_DOG -> "pet_perrito"
        PetType.LAYING_HEN -> "pet_gallina"
        PetType.FORAGER_PIG -> "pet_cerdito"
        PetType.QUEEN_BEE -> "pet_abeja"
        PetType.LUCKY_CAT -> "pet_gato"
        PetType.CRYSTAL_FOX -> "pet_zorro"
        PetType.FESTIVE_REINDEER -> "pet_reno"
    }

    fun eggSpriteName(eggType: EggType): String = when (eggType) {
        EggType.FARM_EGG -> "egg_farm"
        EggType.GOLDEN_EGG -> "egg_gold"
        EggType.STAR_EGG -> "egg_star"
        EggType.CHRISTMAS_EGG -> "egg_xmas"
    }

    fun weatherSpriteName(weather: WeatherType): String? = when (weather) {
        WeatherType.SUNNY, WeatherType.HEATWAVE -> IC_WEATHER_SUN
        WeatherType.RAIN, WeatherType.THUNDERSTORM -> IC_WEATHER_RAIN
        WeatherType.SNOW -> IC_WEATHER_SNOW
        WeatherType.BLOOD_MOON -> IC_WEATHER_BLOODMOON
        WeatherType.METEOR_SHOWER -> IC_WEATHER_STAR
        WeatherType.HIGH_WIND -> null
    }

    /**
     * Calcula el [ColorFilter] de mutación para teñir sutilmente el sprite maduro sin perder detalle.
     */
    fun mutationColorFilter(mutations: Set<CropMutation>, rainbowPhase: Float = 0f): ColorFilter? {
        if (mutations.isEmpty()) return null
        return when {
            CropMutation.RAINBOW in mutations -> {
                val rainbowColors = listOf(
                    Color(0x55FF55AA),
                    Color(0x55FFD447),
                    Color(0x554CE8FF),
                    Color(0x559B6BFF)
                )
                val idx = ((rainbowPhase * rainbowColors.size).toInt()).coerceIn(0, rainbowColors.lastIndex)
                ColorFilter.tint(rainbowColors[idx], BlendMode.SrcAtop)
            }
            CropMutation.STARRY in mutations -> ColorFilter.tint(Color(0x4D9B6BFF), BlendMode.SrcAtop)
            CropMutation.LUNAR in mutations -> ColorFilter.tint(Color(0x52D92332), BlendMode.SrcAtop)
            CropMutation.ELECTRO in mutations -> ColorFilter.tint(Color(0x4D00E5FF), BlendMode.SrcAtop)
            CropMutation.FROZEN in mutations -> ColorFilter.tint(Color(0x5529B6F6), BlendMode.SrcAtop)
            CropMutation.CHILLED in mutations -> ColorFilter.tint(Color(0x4781D4FA), BlendMode.SrcAtop)
            CropMutation.GOLDEN in mutations -> ColorFilter.tint(Color(0x59FFD447), BlendMode.SrcAtop)
            CropMutation.TOASTED in mutations -> ColorFilter.tint(Color(0x4DFF8A3D), BlendMode.SrcAtop)
            CropMutation.WET in mutations -> ColorFilter.tint(Color(0x3842A5F5), BlendMode.SrcAtop)
            CropMutation.WINDY in mutations -> ColorFilter.tint(Color(0x384DB6AC), BlendMode.SrcAtop)
            else -> null
        }
    }

    /** Tinte celeste cristalino opcional para reforzar la apariencia del Zorro de Cristal. */
    fun petColorFilter(pet: PetType): ColorFilter? = when (pet) {
        PetType.CRYSTAL_FOX -> ColorFilter.tint(Color(0x5966F0FF), BlendMode.SrcAtop)
        else -> null
    }

    /**
     * Tinte por código según mutación de mascota (sin sprites extra):
     * - FRENETICA: tinte cálido sutil #FF7043 al 15% (0x26).
     * - ESPECTRAL: tinte azul pálido #80DEEA.
     */
    fun petMutationColorFilter(pet: PetType, mutation: com.granjapixel.domain.model.PetMutation): ColorFilter? = when (mutation) {
        com.granjapixel.domain.model.PetMutation.FRENETICA ->
            ColorFilter.tint(Color(0x26FF7043), BlendMode.SrcAtop)
        com.granjapixel.domain.model.PetMutation.ESPECTRAL ->
            ColorFilter.tint(Color(0x6680DEEA), BlendMode.SrcAtop)
        else -> petColorFilter(pet)
    }

    /**
     * Dibuja un [ImageBitmap] preservando relación de aspecto y aplicando [FilterQuality.None].
     */
    fun DrawScope.drawCrispSprite(
        bitmap: ImageBitmap,
        center: Offset,
        maxSide: Float,
        colorFilter: ColorFilter? = null,
        flipX: Boolean = false,
        fillExactSquare: Boolean = false,
        alpha: Float = 1f
    ) {
        val bw = bitmap.width.toFloat().coerceAtLeast(1f)
        val bh = bitmap.height.toFloat().coerceAtLeast(1f)
        val (dstW, dstH) = if (fillExactSquare) {
            maxSide to maxSide
        } else {
            val scaleFactor = minOf(maxSide / bw, maxSide / bh)
            (bw * scaleFactor) to (bh * scaleFactor)
        }
        val left = (center.x - dstW / 2f).roundToInt()
        val top = (center.y - dstH / 2f).roundToInt()
        val size = IntSize(dstW.roundToInt().coerceAtLeast(1), dstH.roundToInt().coerceAtLeast(1))

        if (flipX) {
            scale(scaleX = -1f, scaleY = 1f, pivot = center) {
                drawImage(
                    image = bitmap,
                    dstOffset = IntOffset(left, top),
                    dstSize = size,
                    alpha = alpha,
                    colorFilter = colorFilter,
                    filterQuality = FilterQuality.None
                )
            }
        } else {
            drawImage(
                image = bitmap,
                dstOffset = IntOffset(left, top),
                dstSize = size,
                alpha = alpha,
                colorFilter = colorFilter,
                filterQuality = FilterQuality.None
            )
        }
    }
}

@Composable
fun rememberPixelSprite(resourceName: String?): ImageBitmap? {
    val context = LocalContext.current
    return remember(resourceName, context) {
        if (resourceName == null) null else PixelSpriteLoader.loadOrNull(context, resourceName)
    }
}

/**
 * Componente reutilizable que dibuja un sprite de `res/drawable-nodpi/` con [FilterQuality.None].
 * Si el archivo no existe, renderiza [fallback] automáticamente (protección anti-crashes).
 */
@Composable
fun PixelSpriteImage(
    resourceName: String?,
    modifier: Modifier = Modifier,
    colorFilter: ColorFilter? = null,
    flipX: Boolean = false,
    fillExactSquare: Boolean = false,
    fallback: @Composable () -> Unit
) {
    val bitmap = rememberPixelSprite(resourceName)
    if (bitmap != null) {
        Canvas(modifier = modifier) {
            with(PixelSpriteLoader) {
                drawCrispSprite(
                    bitmap = bitmap,
                    center = Offset(size.width / 2f, size.height / 2f),
                    maxSide = size.minDimension,
                    colorFilter = colorFilter,
                    flipX = flipX,
                    fillExactSquare = fillExactSquare
                )
            }
        }
    } else {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                fallback()
            }
        }
    }
}
