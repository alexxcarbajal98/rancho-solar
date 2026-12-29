package com.granjapixel.presentation.ui.graphics

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.granjapixel.domain.model.CropMutation
import com.granjapixel.domain.model.CropSpriteId
import com.granjapixel.domain.model.EggType
import com.granjapixel.domain.model.GrowthVisualStage
import com.granjapixel.domain.model.PetMutation
import com.granjapixel.domain.model.PetType
import com.granjapixel.domain.model.SprinklerType
import kotlin.math.PI
import kotlin.math.sin
import com.granjapixel.presentation.ui.theme.GrassBase
import com.granjapixel.presentation.ui.theme.GrassDark
import com.granjapixel.presentation.ui.theme.GrassLight
import com.granjapixel.presentation.ui.theme.YardDirt
import com.granjapixel.presentation.ui.theme.YardDirtShade

/**
 * Motor de renderizado Pixel Art 16-bit en Compose Canvas.
 * Dibuja cultivos (con VFX de mutaciones Fase 1 y Fase 2), aspersores 3x3,
 * 6 mascotas equipadas, huevos pixelados y el fondo escénico cozy de la granja.
 */
object PixelSprites {

    private val SEED_GRID = listOf(
        "............",
        "............",
        "............",
        "............",
        "............",
        "............",
        "............",
        "....OO......",
        "...OYYO.OO..",
        "....OO.OYYO.",
        "........OO..",
        "............"
    )

    private val SPROUT_GRID = listOf(
        "............",
        "............",
        "............",
        "............",
        "...OO..OO...",
        "..OGGOOGGO..",
        "...OOGGOO...",
        ".....GG.....",
        ".....GG.....",
        "....OGGO....",
        ".....OO.....",
        "............"
    )

    private val GROWING_BUSH_GRID = listOf(
        "............",
        "............",
        "....OOOO....",
        "..OOGLLGOO..",
        ".OGGLGGLGGO.",
        ".OGGGGGGGGO.",
        "..OGGDDGGO..",
        "...OODDOO...",
        "....ODDO....",
        ".....OO.....",
        "............",
        "............"
    )

    private val CARROT_GRID = listOf(
        "...OO..OO...",
        "..OGGOOGGO..",
        "...OOGGOO...",
        "....OGGO....",
        "...OAAAAO...",
        "..OALAAAOO..",
        "..OAAAAAOO..",
        "...OAAADO...",
        "...OAADO....",
        "....OADO....",
        "....OAO.....",
        ".....O......"
    )

    private val STRAWBERRY_GRID = listOf(
        "....OOOO....",
        "..OOGLLGOO..",
        ".OGGOGGOGGO.",
        ".OGALGGALGO.",
        ".OGAAOGAAOG.",
        ".OGGOGGOGGO.",
        "..OGALGGGO..",
        "..OGAAOGGO..",
        "...OODDOO...",
        "....OOOO....",
        "............",
        "............"
    )

    private val PUMPKIN_GRID = listOf(
        ".....OO.....",
        "....OGGO....",
        ".....OG.....",
        "..OOOOOOOO..",
        ".OALAAADAAO.",
        "OALAADAAADAO",
        "OALAADAAADAO",
        "OAAAADAAADAO",
        "OAAAADAAADAO",
        ".OAAADAAADO.",
        "..OOOOOOOO..",
        "............"
    )

    private val LETTUCE_GRID = listOf(
        "............",
        "...OOOOOO...",
        "..OALAAALO..",
        ".OALAAALAAO.",
        "OAAALLLAAAAO",
        "OALAALAAALAO",
        "OAAALLLAAAAO",
        ".OAAADAAADO.",
        "..OADDDDDO..",
        "...OOOOOO...",
        "............",
        "............"
    )

    private val TOMATO_GRID = listOf(
        "....OOOO....",
        "..OOGLLGOO..",
        ".OGGOAAOGGO.",
        ".OGALAAALGO.",
        ".OGAAADAAOG.",
        ".OGGOGGOGGO.",
        "..OGALAGGO..",
        "..OGAAOGGO..",
        "...OODDOO...",
        "....OOOO....",
        "............",
        "............"
    )

    private val CORN_GRID = listOf(
        "....OOOO....",
        "...OALAAO...",
        "...OALAAO...",
        "..GOAAAAOG..",
        ".GGOALAAOGG.",
        ".GGOAAAAOGG.",
        "..GOAAADOG..",
        "..GGOOOOGG..",
        "...GGGGGG...",
        "....OGGO....",
        "....OGGO....",
        ".....OO....."
    )

    private val BLUEBERRY_GRID = listOf(
        "....OOOO....",
        "..OOGLLGOO..",
        ".OGALGGALGO.",
        ".OGAAOGAAOG.",
        ".OGGOGGOGGO.",
        ".OGALGGALGO.",
        "..OGAAOGGO..",
        "..OGALGGGO..",
        "...OODDOO...",
        "....OOOO....",
        "............",
        "............"
    )

    private val MANGO_GRID = listOf(
        ".....OO.....",
        "....OGGGO...",
        "...OGG.OG...",
        "...OOOOOO...",
        "..OALAAAAO..",
        ".OALAAAAADO.",
        ".OAAAAAAADO.",
        "..OAAAAADO..",
        "..OAAAADDO..",
        "...OADDDO...",
        "....OOOO....",
        "............"
    )

    private val DRAGON_FRUIT_GRID = listOf(
        "..G..OO..G..",
        ".GGOOAAOOGG.",
        "..GOAAAAOG..",
        ".GOALAAALGO.",
        ".GOAAAAAAOG.",
        "..OAAAAAADO.",
        ".GOAAADAAOG.",
        "..OAAADADO..",
        "...OADDDO...",
        "....OOOO....",
        "............",
        "............"
    )

    private val STAR_LOTUS_GRID = listOf(
        ".....OO.....",
        "....OLLO....",
        "..OOALAAOO..",
        ".OALALLALAO.",
        "OAAALLLAAAAO",
        ".OAAALAAAAO.",
        "..OOAAAAOO..",
        ".OGGOOOOGGO.",
        "OGGGLLLLGGGO",
        ".OOOOOOOOOO.",
        "............",
        "............"
    )

    // 3 cultivos exclusivos de la Feria Navideña
    private val POINSETTIA_GRID = listOf(
        "....OOOO....",
        "...OALAAO...",
        ".OOAALLAAOO.",
        "OALAAYYAALAO",
        "OAAAYYYYAAAO",
        ".OAAAYYAAAO.",
        ".OOGAAAAOGO.",
        "OGGOALLAAOGG",
        ".OOGADDAOGO.",
        "...OOGGOO...",
        "....OOOO....",
        "............"
    )

    private val MISTLETOE_GRID = listOf(
        "....OOOO....",
        "...OAAAAO...",
        "..OALAAALO..",
        ".OGGOOOOGGO.",
        "OGGGOYYOGGGO",
        "OGGOOLLOOGGO",
        ".OGGYYYYGGO.",
        "..OOGLLGOO..",
        "...OALAAO...",
        "..OALLAAAO..",
        "...OADADO...",
        "....OOOO...."
    )

    private val CRYSTAL_PINE_GRID = listOf(
        ".....YY.....",
        "....OYYO....",
        "....OLLO....",
        "...OALAAO...",
        "..OALAAALO..",
        "...OADADO...",
        "..OALAAALO..",
        ".OALAAAALAO.",
        "OAAAALAAAAAO",
        ".OADDDDDDAO.",
        "....OOOO....",
        "....ODDO...."
    )

    // 4 cultivos de la Tienda Navideña (Coins)
    private val GINGERBREAD_GRID = listOf(
        "....OGGO....",
        "...OOGGOO...",
        "....OOOO....",
        "...OAAAAO...",
        "..OALAAALO..",
        "..OAAAAADO..",
        ".OOAALLAAOO.",
        "OAAALAAALAAO",
        ".OOAAAAAADO.",
        "...OAAADO...",
        "..OAO..OAO..",
        "..OO....OO.."
    )

    private val CANDY_CANE_GRID = listOf(
        "...OOOOOO...",
        "..OALLAAAO..",
        ".OALAAALAAO.",
        ".OAAOOOAALO.",
        ".OALO..OAAO.",
        "..OO...OALO.",
        "......OGAAO.",
        ".....OGGALO.",
        "......OGAAO.",
        ".......OALO.",
        ".......OAAO.",
        "........OO.."
    )

    private val CARAMEL_APPLE_GRID = listOf(
        ".....OO.....",
        ".....YY.....",
        "....OYYGO...",
        "..OOOOOOOO..",
        ".OALLLAAAAO.",
        "OALLALAAAAAO",
        "OALAAAAAAAOO",
        "OAAAAAAAAADO",
        ".OAAAAAAADO.",
        "..OAAAAADO..",
        "...OADADO...",
        "....OOOO...."
    )

    private val FROST_BERRY_GRID = listOf(
        "....OOOO....",
        "..OOGLLGOO..",
        ".OGALGGALGO.",
        ".OGAAOGAAOG.",
        ".OGLGGGGGLO.",
        ".OGALGGALGO.",
        "..OGAAOGGO..",
        "..OGALGGGO..",
        "...OOLLOO...",
        "....OOOO....",
        "............",
        "............"
    )

    private val REINDEER_GRID = listOf(
        ".Y..Y..Y..Y.",
        "..YY....YY..",
        "..OAAOOAAO..",
        "..OALAAALO..",
        ".OABAAAABAO.",
        ".OAAARRRAAO.",
        "..OOGGGGOO..",
        ".OOAAAAAAOO.",
        "OAAALAAAAAO.",
        "..OO....OO..",
        "..OO....OO..",
        "............"
    )

    private val SURPRISE_GIFT_GRID = listOf(
        "..W.OOOO.W..",
        "...OYYYYO...",
        "..OYYOOYYO..",
        ".OOOOOOOOOO.",
        ".ORRRYYRRRO.",
        ".ORRRYYRRRO.",
        ".OYYYYYYYYO.",
        ".ORRRYYRRRO.",
        ".ORRRYYRRRO.",
        ".ORRRYYRRRO.",
        "..OOOOOOOO..",
        "............"
    )

    private val SPRINKLER_GRID = listOf(
        "....WWWW....",
        "..W.OOOO.W..",
        ".W.OLLLLOO.W",
        "...OAAAAO...",
        "....OAAO....",
        "....ODDO....",
        "...OOAAOO...",
        "..OAAAAAOO..",
        "..OADDDAAO..",
        "...OOOOOO...",
        "............",
        "............"
    )

    private val EGG_GRID = listOf(
        "............",
        "....OOOO....",
        "...OAAAAO...",
        "..OALAAAAO..",
        "..OALAAYAO..",
        ".OAAAAAAYAO.",
        ".OAAYAAAAAO.",
        ".OAAAAAYAAO.",
        "..OAAAAAAO..",
        "...OAAAAO...",
        "....OOOO....",
        "............"
    )

    // 6 Mascotas 12x12 pixel art
    private val DOG_GRID = listOf(
        "...OOOOOO...",
        "..OYYYYYYO..",
        ".OOOOOOOOOO.",
        "..OAAOOAAO..",
        "..OABAAABO..",
        "..OAAAAAOO..",
        ".OOAAAAAAO..",
        "OAAALAAAAO..",
        ".OOAAAAAAO..",
        "..OO....OO..",
        "..OO....OO..",
        "............"
    )

    private val HEN_GRID = listOf(
        ".....RRR....",
        "....ORRO....",
        "...OAAAAO...",
        "..OALAAABO..",
        "..OAAAAAYY..",
        ".OAAAAAAAOO.",
        ".OAAALLAAAO.",
        "..OAAAAAAO..",
        "...OOOOOO...",
        "....Y..Y....",
        "...YY..YY...",
        "............"
    )

    private val PIG_GRID = listOf(
        "............",
        "..OO....OO..",
        ".OAAOOOOAAO.",
        ".OALAAAAALO.",
        "OAAABAAABAAO",
        "OAAAOLLOOAAO",
        "OAAAOAAOOAAO",
        ".OAAAAAAAAO.",
        ".OOAAAAAAOO.",
        "..OO....OO..",
        "..OO....OO..",
        "............"
    )

    private val BEE_GRID = listOf(
        "...WW..WW...",
        "..WWWWWWWW..",
        "...OYYYYO...",
        "..OYBYYBYO..",
        ".OYBYYYYBYO.",
        ".OYYBBBBYYO.",
        ".OYYYYYYYYO.",
        "..OYBBBBYO..",
        "...OYYYYO...",
        "....OOOO....",
        ".....OO.....",
        "............"
    )

    private val CAT_GRID = listOf(
        "..OO....OO..",
        ".OAAO..OAAO.",
        ".OAAOOOOAAO.",
        ".OALAAAAALO.",
        ".OABAAAABAO.",
        ".OAAAYYAAAO.",
        "..OAAAAAAO..",
        "..OALAAAOO..",
        ".OOAAAAAAOO.",
        "..OO....OO..",
        "............",
        "............"
    )

    private val FOX_GRID = listOf(
        ".OO......OO.",
        ".OAO....OAO.",
        ".OAAOOOOAAO.",
        ".OALAAAAALO.",
        ".OABAAAABAO.",
        "..OAAWWAAO..",
        ".OOAAAAAAOO.",
        "OLLAALAAALLO",
        ".OOAAAAAAOO.",
        "..OO....OO..",
        "............",
        "............"
    )

    fun drawPixelMatrix(
        scope: DrawScope,
        grid: List<String>,
        palette: Map<Char, Color>,
        topLeft: Offset,
        spriteSize: Float
    ) {
        val rows = grid.size
        val cols = grid.first().length
        val px = spriteSize / cols.toFloat()
        val py = spriteSize / rows.toFloat()

        for (r in 0 until rows) {
            val rowStr = grid[r]
            for (c in 0 until cols) {
                val color = palette[rowStr[c]] ?: continue
                scope.drawRect(
                    color = color,
                    topLeft = Offset(topLeft.x + c * px, topLeft.y + r * py),
                    size = Size(px + 0.6f, py + 0.6f)
                )
            }
        }
    }

    fun drawTilledSoilTile(
        scope: DrawScope,
        topLeft: Offset,
        tileSize: Float,
        isWatered: Boolean,
        isHighlighted: Boolean,
        sprinklerCoverageTier: Int = 0
    ) {
        val base = if (isWatered || sprinklerCoverageTier > 0) Color(0xFF724624) else Color(0xFFB5783B)
        val furrow = if (isWatered || sprinklerCoverageTier > 0) Color(0xFF4F2E16) else Color(0xFF8B5728)
        val light = if (isWatered || sprinklerCoverageTier > 0) Color(0xFF8A5832) else Color(0xFFCE914E)
        val border = when {
            isHighlighted -> Color(0xFFFFE066)
            sprinklerCoverageTier >= 2 -> Color(0xFF7CEEFF)
            sprinklerCoverageTier == 1 -> Color(0xFF63B3ED)
            else -> Color(0xFF5A361A)
        }

        val unit = tileSize / 16f

        scope.drawRect(color = border, topLeft = topLeft, size = Size(tileSize, tileSize))
        scope.drawRect(
            color = base,
            topLeft = Offset(topLeft.x + unit, topLeft.y + unit),
            size = Size(tileSize - unit * 2f, tileSize - unit * 2f)
        )
        for (row in listOf(3, 7, 11)) {
            scope.drawRect(
                color = furrow,
                topLeft = Offset(topLeft.x + unit * 2f, topLeft.y + unit * row),
                size = Size(tileSize - unit * 4f, unit * 1.3f)
            )
            scope.drawRect(
                color = light,
                topLeft = Offset(topLeft.x + unit * 2f, topLeft.y + unit * (row + 1.3f)),
                size = Size(tileSize - unit * 4f, unit * 0.9f)
            )
        }
    }

    /**
     * Dibuja un aspersor consumible 16-bit con chorros de agua animados.
     */
    fun drawSprinklerSprite(
        scope: DrawScope,
        type: SprinklerType,
        center: Offset,
        baseSize: Float,
        pulse: Float
    ) {
        val isMaster = type == SprinklerType.MASTER
        val palette = mapOf(
            'O' to Color(0xFF2B221C),
            'A' to if (isMaster) Color(0xFFFFC933) else Color(0xFF8E9AA6),
            'L' to if (isMaster) Color(0xFFFFF3A8) else Color(0xFFD5E1EC),
            'D' to if (isMaster) Color(0xFFB3740D) else Color(0xFF54606B),
            'W' to if (isMaster) Color(0xFF80F8FF).copy(alpha = 0.7f + 0.3f * pulse) else Color(0xFF9BE4FF)
        )
        val size = baseSize * 0.90f
        if (isMaster) {
            scope.drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x5580F8FF), Color(0x0080F8FF)),
                    center = center,
                    radius = size * 0.62f
                ),
                radius = size * 0.62f,
                center = center
            )
        }
        drawPixelMatrix(
            scope = scope,
            grid = SPRINKLER_GRID,
            palette = palette,
            topLeft = Offset(center.x - size / 2f, center.y - size / 2f),
            spriteSize = size
        )
    }

    /**
     * Dibuja un huevo pixel art 16-bit (de tienda/incubadora o Huevo Dorado de la Gallina).
     */
    fun drawEggSprite(
        scope: DrawScope,
        primaryColor: Color,
        accentColor: Color,
        topLeft: Offset,
        spriteSize: Float,
        hasGlow: Boolean = false
    ) {
        if (hasGlow) {
            val c = Offset(topLeft.x + spriteSize / 2f, topLeft.y + spriteSize / 2f)
            scope.drawCircle(
                brush = Brush.radialGradient(
                    listOf(primaryColor.copy(alpha = 0.55f), primaryColor.copy(alpha = 0f)),
                    center = c,
                    radius = spriteSize * 0.65f
                ),
                radius = spriteSize * 0.65f,
                center = c
            )
        }
        val palette = mapOf(
            'O' to Color(0xFF3A2010),
            'A' to primaryColor,
            'L' to Color.White.copy(alpha = 0.85f),
            'Y' to accentColor
        )
        drawPixelMatrix(scope, EGG_GRID, palette, topLeft, spriteSize)
    }

    /**
     * Dibuja cualquiera de las 6 mascotas 16-bit del catálogo.
     */
    fun drawPetSprite(
        scope: DrawScope,
        pet: PetType,
        topLeft: Offset,
        spriteSize: Float
    ) {
        if (pet == PetType.CRYSTAL_FOX) {
            val c = Offset(topLeft.x + spriteSize / 2f, topLeft.y + spriteSize / 2f)
            scope.drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x6680F8FF), Color(0x0080F8FF)),
                    center = c,
                    radius = spriteSize * 0.65f
                ),
                radius = spriteSize * 0.65f,
                center = c
            )
        }
        val (grid, palette) = when (pet) {
            PetType.FARM_DOG -> DOG_GRID to mapOf(
                'O' to Color(0xFF3A2010),
                'A' to Color(0xFFC98B4B),
                'L' to Color(0xFFEBC18D),
                'B' to Color(0xFF23160D),
                'Y' to Color(0xFFE6BE53)
            )
            PetType.LAYING_HEN -> HEN_GRID to mapOf(
                'O' to Color(0xFF3A2010),
                'A' to Color(0xFFF6EFE2),
                'L' to Color(0xFFFFFFFF),
                'B' to Color(0xFF1F1714),
                'R' to Color(0xFFD93838),
                'Y' to Color(0xFFF2A922)
            )
            PetType.FORAGER_PIG -> PIG_GRID to mapOf(
                'O' to Color(0xFF4A232C),
                'A' to Color(0xFFF49BB0),
                'L' to Color(0xFFFFCBD6),
                'B' to Color(0xFF2B1318)
            )
            PetType.QUEEN_BEE -> BEE_GRID to mapOf(
                'O' to Color(0xFF3A2010),
                'Y' to Color(0xFFFFD447),
                'B' to Color(0xFF2E2216),
                'W' to Color(0xFFD9F7FF)
            )
            PetType.LUCKY_CAT -> CAT_GRID to mapOf(
                'O' to Color(0xFF2B2B30),
                'A' to Color(0xFFAEB4BE),
                'L' to Color(0xFFE8ECF2),
                'B' to Color(0xFF1E1E24),
                'Y' to Color(0xFFFFD447)
            )
            PetType.FESTIVE_REINDEER -> REINDEER_GRID to mapOf(
                'O' to Color(0xFF3A2010),
                'A' to Color(0xFFA66838),
                'L' to Color(0xFFD9A373),
                'B' to Color(0xFF1F140E),
                'Y' to Color(0xFFE8C478),
                'R' to Color(0xFFE5252B),
                'G' to Color(0xFF1F6E3C)
            )
            PetType.CRYSTAL_FOX -> FOX_GRID to mapOf(
                'O' to Color(0xFF1C3554),
                'A' to Color(0xFF5CE1E6),
                'L' to Color(0xFFD6FCFF),
                'W' to Color(0xFFFFFFFF),
                'B' to Color(0xFF1A1F36)
            )
        }
        drawPixelMatrix(scope, grid, palette, topLeft, spriteSize)
    }

    /**
     * Dibuja el Regalo Sorpresa tocable dejado por el Reno Festivo en la parcela.
     */
    fun drawSurpriseGiftSprite(
        scope: DrawScope,
        topLeft: Offset,
        spriteSize: Float
    ) {
        val c = Offset(topLeft.x + spriteSize / 2f, topLeft.y + spriteSize / 2f)
        scope.drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0x80FFD447), Color(0x00FFD447)),
                center = c,
                radius = spriteSize * 0.68f
            ),
            radius = spriteSize * 0.68f,
            center = c
        )
        val palette = mapOf(
            'O' to Color(0xFF3A1810),
            'R' to Color(0xFFD6222E),
            'Y' to Color(0xFFFFD447),
            'W' to Color(0xFFFFFFFF)
        )
        drawPixelMatrix(scope, SURPRISE_GIFT_GRID, palette, topLeft, spriteSize)
    }

    /**
     * Dibuja el sprite del cultivo con soporte de escala por peso y VFX de todas las mutaciones.
     */
    fun drawCropSprite(
        scope: DrawScope,
        spriteId: CropSpriteId,
        stage: GrowthVisualStage,
        center: Offset,
        baseSize: Float,
        mutations: Set<CropMutation>,
        weightScaleFactor: Float = 1f,
        pulse: Float = 1f
    ) {
        if (stage == GrowthVisualStage.EMPTY) return

        val isGiant = CropMutation.GIANT in mutations
        val isGolden = CropMutation.GOLDEN in mutations
        val isRainbow = CropMutation.RAINBOW in mutations
        val isStarry = CropMutation.STARRY in mutations
        val isElectro = CropMutation.ELECTRO in mutations
        val isLunar = CropMutation.LUNAR in mutations
        val isFrozen = CropMutation.FROZEN in mutations || CropMutation.CHILLED in mutations

        val finalScale = when {
            stage != GrowthVisualStage.MATURE -> 0.86f
            isGiant -> (1.26f * weightScaleFactor).coerceIn(1.24f, 1.44f)
            else -> weightScaleFactor.coerceIn(0.88f, 1.14f)
        }
        val drawSize = baseSize * finalScale

        // Aura mágica según la mutación más rara activa
        if (mutations.isNotEmpty() && (stage == GrowthVisualStage.MATURE || stage == GrowthVisualStage.GROWING)) {
            val highest = mutations.maxByOrNull { it.valueMultiplier }!!
            val auraColors = if (isRainbow) {
                listOf(
                    Color(0xFFFF66CC).copy(alpha = 0.58f * pulse),
                    Color(0xFF64E8F5).copy(alpha = 0.35f * pulse),
                    Color(0x00FFD447)
                )
            } else {
                val baseColor = Color(highest.badgeColorHex)
                listOf(baseColor.copy(alpha = 0.55f * pulse), baseColor.copy(alpha = 0.0f))
            }
            scope.drawCircle(
                brush = Brush.radialGradient(
                    colors = auraColors,
                    center = center,
                    radius = drawSize * 0.70f
                ),
                radius = drawSize * 0.70f,
                center = center
            )
        }

        val grid = when (stage) {
            GrowthVisualStage.EMPTY -> return
            GrowthVisualStage.SEED -> SEED_GRID
            GrowthVisualStage.SPROUT -> SPROUT_GRID
            GrowthVisualStage.GROWING -> GROWING_BUSH_GRID
            GrowthVisualStage.MATURE -> when (spriteId) {
                CropSpriteId.CARROT -> CARROT_GRID
                CropSpriteId.LETTUCE -> LETTUCE_GRID
                CropSpriteId.STRAWBERRY -> STRAWBERRY_GRID
                CropSpriteId.TOMATO -> TOMATO_GRID
                CropSpriteId.GOLDEN_CORN -> CORN_GRID
                CropSpriteId.PUMPKIN -> PUMPKIN_GRID
                CropSpriteId.BLUEBERRY -> BLUEBERRY_GRID
                CropSpriteId.SOLAR_MANGO -> MANGO_GRID
                CropSpriteId.DRAGON_FRUIT -> DRAGON_FRUIT_GRID
                CropSpriteId.STAR_LOTUS -> STAR_LOTUS_GRID
                CropSpriteId.POINSETTIA -> POINSETTIA_GRID
                CropSpriteId.GOLDEN_MISTLETOE -> MISTLETOE_GRID
                CropSpriteId.CRYSTAL_PINE -> CRYSTAL_PINE_GRID
                CropSpriteId.GINGERBREAD_SPROUT -> GINGERBREAD_GRID
                CropSpriteId.CANDY_CANE -> CANDY_CANE_GRID
                CropSpriteId.CARAMEL_APPLE -> CARAMEL_APPLE_GRID
                CropSpriteId.FROST_BERRY -> FROST_BERRY_GRID
            }
        }

        val palette = buildCropPalette(
            spriteId = spriteId,
            isGolden = isGolden,
            isRainbow = isRainbow,
            isStarry = isStarry,
            isElectro = isElectro,
            isLunar = isLunar,
            isFrozen = isFrozen
        )
        val topLeft = Offset(center.x - drawSize / 2f, center.y - drawSize / 2f - baseSize * 0.06f)
        drawPixelMatrix(scope, grid, palette, topLeft, drawSize)

        // Destellos / arcos eléctricos en cultivos mutados
        if (mutations.isNotEmpty() && stage == GrowthVisualStage.MATURE) {
            val highest = mutations.maxByOrNull { it.valueMultiplier }!!
            val spColor = if (isRainbow) Color(0xFFFFA8F5) else Color(highest.badgeColorHex)
            val s = (baseSize * 0.095f) * pulse
            drawPixelSparkle(scope, Offset(center.x - drawSize * 0.36f, center.y - drawSize * 0.32f), s, spColor)
            drawPixelSparkle(scope, Offset(center.x + drawSize * 0.36f, center.y - drawSize * 0.24f), s * 0.85f, Color.White)
            if (isElectro) {
                scope.drawLine(
                    color = Color(0xFF80F8FF),
                    start = Offset(center.x - drawSize * 0.38f, center.y + drawSize * 0.1f),
                    end = Offset(center.x - drawSize * 0.20f, center.y - drawSize * 0.15f),
                    strokeWidth = 2.5f
                )
                scope.drawLine(
                    color = Color(0xFFFFF176),
                    start = Offset(center.x + drawSize * 0.22f, center.y + drawSize * 0.25f),
                    end = Offset(center.x + drawSize * 0.38f, center.y),
                    strokeWidth = 2.5f
                )
            }
        }
    }

    private fun buildCropPalette(
        spriteId: CropSpriteId,
        isGolden: Boolean,
        isRainbow: Boolean,
        isStarry: Boolean,
        isElectro: Boolean,
        isLunar: Boolean,
        isFrozen: Boolean
    ): Map<Char, Color> {
        val (baseAccent, lightAccent, darkAccent) = when {
            isStarry -> Triple(Color(0xFF7B5CFF), Color(0xFFFFF39C), Color(0xFF3E2499))
            isRainbow -> Triple(Color(0xFFFF66CC), Color(0xFF80F8FF), Color(0xFF8A3FFC))
            isLunar -> Triple(Color(0xFFD92332), Color(0xFFFF8A93), Color(0xFF750B16))
            isElectro -> Triple(Color(0xFF1EC8F5), Color(0xFFB5F9FF), Color(0xFF0E6FA3))
            isGolden -> Triple(Color(0xFFFFD447), Color(0xFFFFF5B8), Color(0xFFC98212))
            isFrozen -> Triple(Color(0xFF5DC4F0), Color(0xFFD9F7FF), Color(0xFF2874A6))
            spriteId == CropSpriteId.CARROT -> Triple(Color(0xFFF37B21), Color(0xFFFFB259), Color(0xFFB54B12))
            spriteId == CropSpriteId.LETTUCE -> Triple(Color(0xFF76C945), Color(0xFFCCF59F), Color(0xFF3E8C24))
            spriteId == CropSpriteId.STRAWBERRY -> Triple(Color(0xFFE5314C), Color(0xFFFF8CA0), Color(0xFF9E1832))
            spriteId == CropSpriteId.TOMATO -> Triple(Color(0xFFE53935), Color(0xFFFF8A80), Color(0xFFA61C1C))
            spriteId == CropSpriteId.GOLDEN_CORN -> Triple(Color(0xFFFFCA28), Color(0xFFFFF59D), Color(0xFFD49212))
            spriteId == CropSpriteId.PUMPKIN -> Triple(Color(0xFFE8731E), Color(0xFFFFB04F), Color(0xFFA64611))
            spriteId == CropSpriteId.BLUEBERRY -> Triple(Color(0xFF3F68E0), Color(0xFF90B4FF), Color(0xFF233C8C))
            spriteId == CropSpriteId.SOLAR_MANGO -> Triple(Color(0xFFFF9100), Color(0xFFFFE57F), Color(0xFFE53935))
            spriteId == CropSpriteId.DRAGON_FRUIT -> Triple(Color(0xFFEC2B78), Color(0xFFFF9EC4), Color(0xFF9E144E))
            spriteId == CropSpriteId.POINSETTIA -> Triple(Color(0xFFD6222E), Color(0xFFFF7A85), Color(0xFF8C1119))
            spriteId == CropSpriteId.GOLDEN_MISTLETOE -> Triple(Color(0xFFFFC833), Color(0xFFFFF5B8), Color(0xFFC47D0E))
            spriteId == CropSpriteId.CRYSTAL_PINE -> Triple(Color(0xFF4AD9F5), Color(0xFFE0FCFF), Color(0xFF1F7FA8))
            spriteId == CropSpriteId.GINGERBREAD_SPROUT -> Triple(Color(0xFFC47A3A), Color(0xFFFFF5E1), Color(0xFF874B1A))
            spriteId == CropSpriteId.CANDY_CANE -> Triple(Color(0xFFE52834), Color(0xFFFFFFFF), Color(0xFFA61420))
            spriteId == CropSpriteId.CARAMEL_APPLE -> Triple(Color(0xFFD92B36), Color(0xFFEFA53B), Color(0xFF8F171E))
            spriteId == CropSpriteId.FROST_BERRY -> Triple(Color(0xFF3DA5E0), Color(0xFFE8FAFF), Color(0xFF1F5D99))
            else -> Triple(Color(0xFF8B6BFF), Color(0xFFFFF2A6), Color(0xFF4729A8)) // STAR_LOTUS
        }

        val isChristmas = spriteId == CropSpriteId.POINSETTIA ||
            spriteId == CropSpriteId.GOLDEN_MISTLETOE ||
            spriteId == CropSpriteId.CRYSTAL_PINE ||
            spriteId == CropSpriteId.GINGERBREAD_SPROUT ||
            spriteId == CropSpriteId.CANDY_CANE ||
            spriteId == CropSpriteId.CARAMEL_APPLE ||
            spriteId == CropSpriteId.FROST_BERRY

        val foliage = when {
            isGolden -> Color(0xFFE5B429)
            isFrozen || spriteId == CropSpriteId.FROST_BERRY -> Color(0xFF6AD4EB)
            isLunar -> Color(0xFF8C2A3B)
            isChristmas -> Color(0xFF1F6E3C)
            else -> Color(0xFF4BA632)
        }

        val seedAccent = if (isChristmas) Color(0xFFFFDF59) else Color(0xFFE3C27A)

        return mapOf(
            'O' to Color(0xFF3A2010),
            'G' to foliage,
            'Y' to seedAccent,
            'A' to baseAccent,
            'L' to lightAccent,
            'D' to darkAccent
        )
    }

    fun drawMutationOverlay(
        scope: DrawScope,
        center: Offset,
        drawSize: Float,
        mutations: Set<CropMutation>,
        pulse: Float
    ) {
        if (mutations.isEmpty()) return
        val isRainbow = CropMutation.RAINBOW in mutations
        val isElectro = CropMutation.ELECTRO in mutations
        val highest = mutations.maxByOrNull { it.valueMultiplier }!!

        val auraColors = if (isRainbow) {
            listOf(
                Color(0xFFFF66CC).copy(alpha = 0.50f * pulse),
                Color(0xFF64E8F5).copy(alpha = 0.28f * pulse),
                Color(0x00FFD447)
            )
        } else {
            val baseColor = Color(highest.badgeColorHex)
            listOf(baseColor.copy(alpha = 0.45f * pulse), baseColor.copy(alpha = 0.0f))
        }
        scope.drawCircle(
            brush = Brush.radialGradient(
                colors = auraColors,
                center = center,
                radius = drawSize * 0.68f
            ),
            radius = drawSize * 0.68f,
            center = center
        )

        val spColor = if (isRainbow) Color(0xFFFFA8F5) else Color(highest.badgeColorHex)
        val s = (drawSize * 0.085f) * pulse
        drawPixelSparkle(scope, Offset(center.x - drawSize * 0.34f, center.y - drawSize * 0.30f), s, spColor)
        drawPixelSparkle(scope, Offset(center.x + drawSize * 0.34f, center.y - drawSize * 0.22f), s * 0.85f, Color.White)
        if (isElectro) {
            scope.drawLine(
                color = Color(0xFF80F8FF),
                start = Offset(center.x - drawSize * 0.36f, center.y + drawSize * 0.10f),
                end = Offset(center.x - drawSize * 0.18f, center.y - drawSize * 0.14f),
                strokeWidth = 2.5f
            )
            scope.drawLine(
                color = Color(0xFFFFF176),
                start = Offset(center.x + drawSize * 0.20f, center.y + drawSize * 0.24f),
                end = Offset(center.x + drawSize * 0.36f, center.y),
                strokeWidth = 2.5f
            )
        }
    }

    private fun drawPixelSparkle(scope: DrawScope, c: Offset, r: Float, color: Color) {
        val t = (r * 0.42f).coerceAtLeast(2f)
        scope.drawRect(color, Offset(c.x - r, c.y - t / 2f), Size(r * 2f, t))
        scope.drawRect(color, Offset(c.x - t / 2f, c.y - r), Size(t, r * 2f))
    }

    /**
     * Escenario expansivo estilo Stardew Valley fiel a la referencia visual del usuario:
     * - Suelo completo de tierra dorada/ocre texturizada (`tile_farm_dirt`) sin recuadro plano.
     * - Pradera verde superior derecha (`tile_grass`) con barril y caja de envíos (`env_shipping_bin`).
     * - Cabaña grande arriba al centro (`env_house`) con leña, porche, escalones, maceta y buzón.
     * - Fila de 5 colmenas (`env_beehive`) y cercas de madera horizontales/verticales (`env_fence`, `env_fence_v`).
     * - Pozo de piedra (`env_well`), setos verdes con flores, roble izquierdo (`env_tree`),
     *   cerezo rosado derecho (`env_blossom_tree`) y granjero con canasta (`env_farmer`).
     */
    fun drawScenicFarmyard(
        scope: DrawScope,
        gridCols: Int = 6,
        gridRows: Int = 4,
        grassBitmap: androidx.compose.ui.graphics.ImageBitmap? = null,
        farmDirtBitmap: androidx.compose.ui.graphics.ImageBitmap? = null,
        dirtPathBitmap: androidx.compose.ui.graphics.ImageBitmap? = null,
        waterBitmap: androidx.compose.ui.graphics.ImageBitmap? = null,
        houseBitmap: androidx.compose.ui.graphics.ImageBitmap? = null,
        treeBitmap: androidx.compose.ui.graphics.ImageBitmap? = null,
        blossomTreeBitmap: androidx.compose.ui.graphics.ImageBitmap? = null,
        fenceBitmap: androidx.compose.ui.graphics.ImageBitmap? = null,
        fenceVBitmap: androidx.compose.ui.graphics.ImageBitmap? = null,
        wellBitmap: androidx.compose.ui.graphics.ImageBitmap? = null,
        beehiveBitmap: androidx.compose.ui.graphics.ImageBitmap? = null,
        shippingBinBitmap: androidx.compose.ui.graphics.ImageBitmap? = null,
        farmerBitmap: androidx.compose.ui.graphics.ImageBitmap? = null
    ) {
        val w = scope.size.width
        val h = scope.size.height
        val px = (w / 120f).coerceAtLeast(3f)

        // Factor de expansión 0f (6x4) -> 0.5f (7x5) -> 1f (8x6) para abrir espacio sin ocultar vallas ni pozo
        val colExp = ((gridCols - 6f) / 2f).coerceIn(0f, 1f)
        val rowExp = ((gridRows - 4f) / 2f).coerceIn(0f, 1f)
        val exp = maxOf(colExp, rowExp)

        // 1. Suelo completo de tierra dorada/ocre texturizada estilo Stardew (`tile_farm_dirt`)
        val dirtTile = (w / 14f).coerceAtLeast(48f)
        drawTiledStrip(
            scope = scope,
            bitmap = farmDirtBitmap,
            startX = 0f,
            startY = 0f,
            width = w,
            height = h,
            tileSize = dirtTile,
            fallbackColor = Color(0xFFE0A03E)
        )

        // 2. Pradera verde superior derecha con bordes orgánicos escalonados (`tile_grass`)
        val grassTile = (w / 15f).coerceAtLeast(44f)
        val topLawnH = h * (0.285f - rowExp * 0.035f)
        scope.drawRect(
            color = Color(0xFF457A21),
            topLeft = Offset(w * 0.575f, 0f),
            size = Size(w * 0.425f, topLawnH + px * 2.2f)
        )
        drawTiledStrip(
            scope = scope,
            bitmap = grassBitmap,
            startX = w * 0.585f,
            startY = 0f,
            width = w * 0.415f,
            height = topLawnH,
            tileSize = grassTile,
            fallbackColor = GrassBase
        )
        drawTiledStrip(
            scope = scope,
            bitmap = grassBitmap,
            startX = w * (0.78f + colExp * 0.08f),
            startY = topLawnH - px * 2f,
            width = w * (0.22f - colExp * 0.08f),
            height = h * 0.13f,
            tileSize = grassTile,
            fallbackColor = GrassBase
        )

        // 3. Franja inferior de césped y setos floridos (se abren lateralmente en 8x6)
        drawTiledStrip(
            scope = scope,
            bitmap = grassBitmap,
            startX = 0f,
            startY = h * (0.855f + rowExp * 0.025f),
            width = w,
            height = h * (0.145f - rowExp * 0.025f),
            tileSize = grassTile,
            fallbackColor = GrassBase
        )
        val leftFenceX = w * (0.115f - colExp * 0.052f)        // 11.5% -> 6.3% en 8x6
        val leftHedgeX = leftFenceX + w * 0.012f
        val leftHedgeW = w * (0.042f - colExp * 0.018f)        // más esbelto en 8x6 para dejar la parcela libre
        drawLushHedgeStrip(scope, x = leftHedgeX, y = h * (0.515f - rowExp * 0.08f), width = leftHedgeW, height = h * (0.38f + rowExp * 0.08f), px = px)

        val rightHedgeX = w * (0.832f + colExp * 0.095f)       // 83.2% -> 92.7% en 8x6 (detrás del pozo movido)
        val rightHedgeW = w * (0.072f - colExp * 0.028f)
        drawLushHedgeStrip(scope, x = rightHedgeX, y = h * 0.455f, width = rightHedgeW, height = h * 0.43f, px = px)

        drawLushHedgeStrip(scope, x = leftHedgeX + leftHedgeW, y = h * (0.86f + rowExp * 0.02f), width = w * (0.38f + colExp * 0.14f), height = h * 0.065f, px = px)

        // 4. Las 3 estaciones interactivas (Banco de Herramientas, Baúl/Cofre de Inventario y Puesto de Tienda)
        // se renderizan como nodos táctiles directos en FarmWorldViewport sobre estas zonas despejadas.

        // 5. Cercas de madera conectadas: siempre 100% visibles bordeando la parcela expandida
        val fenceHSize = (w * (0.044f - exp * 0.006f)).coerceAtLeast(22f)
        val northFenceY = h * (0.245f - rowExp * 0.038f)       // sube un poco en 8x6
        var fx = leftFenceX
        while (fx < w * 0.305f) {
            drawEnvSpriteOrFallback(scope, fenceBitmap, Offset(fx + fenceHSize / 2f, northFenceY), fenceHSize) {
                drawFenceFallback(scope, fx, northFenceY - fenceHSize * 0.35f, fenceHSize, px)
            }
            fx += fenceHSize * 0.88f
        }
        val fenceVSize = (h * (0.095f - rowExp * 0.01f)).coerceAtLeast(26f)
        var fy = northFenceY - fenceVSize * 0.15f
        while (fy < h * 0.90f) {
            drawEnvSpriteOrFallback(scope, fenceVBitmap, Offset(leftFenceX, fy + fenceVSize / 2f), fenceVSize) {
                scope.drawRect(Color(0xFF432312), Offset(leftFenceX - px, fy), Size(px * 1.8f, fenceVSize))
                scope.drawRect(Color(0xFFB37039), Offset(leftFenceX - px * 0.7f, fy + 2f), Size(px * 1.2f, fenceVSize - 4f))
            }
            fy += fenceVSize * 0.86f
        }

        // 6. Fila de colmenas de madera (`env_beehive`) alineadas a la nueva valla norte
        val hiveSize = (w * (0.042f - exp * 0.006f)).coerceIn(20f, h * 0.098f)
        val hiveY = northFenceY + h * 0.056f
        for (i in 0..4) {
            val hx = leftFenceX + w * (0.030f + i * (0.034f + colExp * 0.006f))
            if (hx < w * 0.305f) {
                drawEnvSpriteOrFallback(scope, beehiveBitmap, Offset(hx, hiveY), hiveSize) {
                    scope.drawRect(Color(0xFF9E5E2D), Offset(hx - hiveSize * 0.38f, hiveY - hiveSize * 0.4f), Size(hiveSize * 0.76f, hiveSize * 0.85f))
                }
            }
        }

        // 7. Cabaña grande estilo Stardew Valley arriba al centro (`env_house`)
        val houseSide = (w * (0.335f - rowExp * 0.045f)).coerceIn(155f, h * (0.56f - rowExp * 0.09f))
        val houseCenter = Offset(w * 0.455f, h * (0.175f - rowExp * 0.024f))
        drawEnvSpriteOrFallback(scope, houseBitmap, houseCenter, houseSide) {
            val hw = houseSide
            val hh = houseSide * 0.76f
            val hx = houseCenter.x - hw / 2f
            val hy = houseCenter.y - hh / 2f
            scope.drawRect(Color(0xFFB83A28), Offset(hx, hy), Size(hw, hh * 0.38f))
            scope.drawRect(Color(0xFFC48244), Offset(hx + px * 2f, hy + hh * 0.38f), Size(hw - px * 4f, hh * 0.62f))
        }

        // 8. Pozo de piedra a la derecha (`env_well`): se recorre limpiamente hacia la derecha en 8x6 para verse completo
        val wellSide = (w * (0.138f - colExp * 0.022f)).coerceIn(66f, h * 0.30f)
        val wellCenter = Offset(w * (0.782f + colExp * 0.090f), h * (0.585f - rowExp * 0.035f)) // 78.2% -> 87.2% en 8x6
        drawEnvSpriteOrFallback(scope, wellBitmap, wellCenter, wellSide) {
            scope.drawRect(Color(0xFF8C462A), Offset(wellCenter.x - wellSide * 0.42f, wellCenter.y - wellSide * 0.45f), Size(wellSide * 0.84f, wellSide * 0.28f))
            scope.drawRect(Color(0xFF8C8984), Offset(wellCenter.x - wellSide * 0.36f, wellCenter.y + wellSide * 0.04f), Size(wellSide * 0.72f, wellSide * 0.38f))
        }

        // 9. Granjero 16-bit con canasta (`env_farmer`): se mueve al corredor libre entre la parcela y el pozo
        val farmerSide = (h * (0.135f - exp * 0.015f)).coerceIn(34f, 60f)
        val farmerCenter = Offset(w * (0.692f + colExp * 0.135f), h * (0.495f - rowExp * 0.11f)) // arriba-derecha del pozo en 8x6
        drawEnvSpriteOrFallback(scope, farmerBitmap, farmerCenter, farmerSide) {
            scope.drawRect(Color(0xFF3060A8), Offset(farmerCenter.x - px, farmerCenter.y - px * 2f), Size(px * 2.5f, px * 4f))
        }

        // 10. Árboles en los bordes (se abren suavemente en 8x6 para no tapar ni la valla ni el pozo)
        val treeBig = (w * (0.165f - exp * 0.032f)).coerceIn(72f, h * 0.38f)
        drawEnvSpriteOrFallback(scope, treeBitmap, Offset(w * (0.048f - colExp * 0.024f), h * 0.785f), treeBig) {
            drawPixelTree(scope, Offset(w * 0.03f, h * 0.94f), px, Color(0xFF3C8A27), Color(0xFF65BD3C))
        }
        drawEnvSpriteOrFallback(scope, treeBitmap, Offset(w * (0.015f - colExp * 0.012f), h * 0.36f), treeBig * 0.82f, flipX = true) {
            drawPixelTree(scope, Offset(w * 0.01f, h * 0.50f), px, Color(0xFF3C8A27), Color(0xFF65BD3C))
        }
        drawEnvSpriteOrFallback(scope, blossomTreeBitmap ?: treeBitmap, Offset(w * (0.962f + colExp * 0.020f), h * 0.65f), treeBig * 1.06f) {
            drawPixelTree(scope, Offset(w * 0.97f, h * 0.82f), px, Color(0xFFC272C8), Color(0xFFEBA8F0))
        }

        // 10b. Estanque pixel art con agua azul (`tile_water`), borde de piedras y nenúfares (siempre despejado en 6x4..8x6)
        val pondLeft = w * 0.845f
        val pondTop = h * (0.345f - rowExp * 0.015f)
        val pondW = w * 0.132f
        val pondH = h * 0.132f
        scope.drawRoundRect(
            color = Color(0xFF456D25),
            topLeft = Offset(pondLeft - px * 1.1f, pondTop - px * 1.0f),
            size = Size(pondW + px * 2.2f, pondH + px * 2.0f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(px * 3.5f, px * 3.5f)
        )
        scope.drawRoundRect(
            color = Color(0xFF8C7E6A),
            topLeft = Offset(pondLeft - px * 0.5f, pondTop - px * 0.5f),
            size = Size(pondW + px * 1.0f, pondH + px * 1.0f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(px * 2.8f, px * 2.8f)
        )
        drawTiledStrip(
            scope = scope,
            bitmap = waterBitmap,
            startX = pondLeft,
            startY = pondTop,
            width = pondW,
            height = pondH,
            tileSize = (pondW * 0.55f).coerceAtLeast(24f),
            fallbackColor = Color(0xFF2D8AC4)
        )
        // Destellos y nenúfares pixel art en el estanque
        scope.drawRect(Color(0x99B3E5FC), Offset(pondLeft + pondW * 0.16f, pondTop + pondH * 0.24f), Size(px * 2.4f, px * 0.7f))
        scope.drawRect(Color(0x88E1F5FE), Offset(pondLeft + pondW * 0.56f, pondTop + pondH * 0.68f), Size(px * 2.0f, px * 0.6f))
        scope.drawCircle(Color(0xFF3E9E35), radius = px * 1.25f, center = Offset(pondLeft + pondW * 0.24f, pondTop + pondH * 0.68f))
        scope.drawCircle(Color(0xFFFF8AB8), radius = px * 0.55f, center = Offset(pondLeft + pondW * 0.24f, pondTop + pondH * 0.65f))
        scope.drawCircle(Color(0xFF4BB53D), radius = px * 1.05f, center = Offset(pondLeft + pondW * 0.76f, pondTop + pondH * 0.30f))

        // 11. Arbustitos y flores silvestres adaptados a las nuevas posiciones de los setos
        listOf(
            Triple(0.18f, 0.145f, Color(0xFF3D8A24)),
            Triple(0.25f, 0.175f, Color(0xFF4CA22E)),
            Triple((leftHedgeX + leftHedgeW * 0.5f) / w, 0.61f, Color(0xFFFF90B8)),
            Triple((leftHedgeX + leftHedgeW * 0.5f) / w, 0.77f, Color(0xFFFFD447)),
            Triple((rightHedgeX + rightHedgeW * 0.45f) / w, 0.56f, Color(0xFFFF90B8)),
            Triple((rightHedgeX + rightHedgeW * 0.45f) / w, 0.72f, Color(0xFFFFD447)),
            Triple(0.32f, 0.885f, Color(0xFFFF90B8)),
            Triple(0.45f, 0.885f, Color(0xFFFFD447))
        ).forEach { (rx, ry, col) ->
            val cx = w * rx
            val cy = h * ry
            scope.drawRect(Color(0xFF2B5E1A), Offset(cx - px * 1.1f, cy + px * 0.3f), Size(px * 2.2f, px * 1.1f))
            scope.drawRect(col, Offset(cx - px * 0.7f, cy - px * 0.6f), Size(px * 1.4f, px * 1.3f))
            scope.drawRect(Color(0xFFFFF8DC), Offset(cx - px * 0.2f, cy - px * 0.2f), Size(px * 0.5f, px * 0.5f))
        }
    }

    private fun drawLushHedgeStrip(
        scope: DrawScope,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        px: Float
    ) {
        scope.drawRect(Color(0xFF285818), Offset(x - px * 0.4f, y - px * 0.4f), Size(width + px * 0.8f, height + px * 0.8f))
        scope.drawRect(Color(0xFF458C26), Offset(x, y), Size(width, height))
        val step = (px * 3.2f).coerceAtLeast(10f)
        var sy = y + px
        var idx = 0
        while (sy < y + height - px) {
            var sx = x + px
            while (sx < x + width - px) {
                scope.drawRect(
                    color = if (idx % 2 == 0) Color(0xFF72BD39) else Color(0xFF59A62D),
                    topLeft = Offset(sx, sy),
                    size = Size(px * 1.8f, px * 1.6f)
                )
                sx += step
                idx++
            }
            sy += step
        }
    }

    private fun drawTiledStrip(
        scope: DrawScope,
        bitmap: androidx.compose.ui.graphics.ImageBitmap?,
        startX: Float,
        startY: Float,
        width: Float,
        height: Float,
        tileSize: Float,
        fallbackColor: Color
    ) {
        if (bitmap == null) {
            scope.drawRect(fallbackColor, Offset(startX, startY), Size(width, height))
            return
        }
        val step = tileSize.coerceAtLeast(16f)
        var y = startY
        while (y < startY + height) {
            val drawH = (startY + height - y).coerceAtMost(step)
            var x = startX
            while (x < startX + width) {
                val drawW = (startX + width - x).coerceAtMost(step)
                val srcW = ((drawW / step) * bitmap.width).toInt().coerceIn(1, bitmap.width)
                val srcH = ((drawH / step) * bitmap.height).toInt().coerceIn(1, bitmap.height)
                scope.drawImage(
                    image = bitmap,
                    srcOffset = androidx.compose.ui.unit.IntOffset.Zero,
                    srcSize = androidx.compose.ui.unit.IntSize(srcW, srcH),
                    dstOffset = androidx.compose.ui.unit.IntOffset(x.toInt(), y.toInt()),
                    dstSize = androidx.compose.ui.unit.IntSize(drawW.toInt() + 1, drawH.toInt() + 1),
                    filterQuality = androidx.compose.ui.graphics.FilterQuality.None
                )
                x += step
            }
            y += step
        }
    }

    private inline fun drawEnvSpriteOrFallback(
        scope: DrawScope,
        bitmap: androidx.compose.ui.graphics.ImageBitmap?,
        center: Offset,
        maxSide: Float,
        flipX: Boolean = false,
        fallback: () -> Unit
    ) {
        if (bitmap != null) {
            with(PixelSpriteLoader) {
                scope.drawCrispSprite(
                    bitmap = bitmap,
                    center = center,
                    maxSide = maxSide,
                    flipX = flipX
                )
            }
        } else {
            fallback()
        }
    }

    private fun drawFenceFallback(scope: DrawScope, x: Float, y: Float, size: Float, px: Float) {
        scope.drawRect(Color(0xFF432312), Offset(x, y + size * 0.25f), Size(size, px * 1.4f))
        scope.drawRect(Color(0xFFB37039), Offset(x, y + size * 0.28f), Size(size, px * 0.9f))
        scope.drawRect(Color(0xFF432312), Offset(x + size * 0.15f, y), Size(px * 1.8f, size * 0.85f))
        scope.drawRect(Color(0xFFC48244), Offset(x + size * 0.18f, y + px * 0.3f), Size(px * 1.2f, size * 0.76f))
    }

    private fun drawPixelTree(
        scope: DrawScope,
        trunkBottom: Offset,
        px: Float,
        darkCrown: Color,
        lightCrown: Color
    ) {
        scope.drawRect(Color(0xFF432312), Offset(trunkBottom.x - px * 1.8f, trunkBottom.y - px * 6f), Size(px * 3.6f, px * 6f))
        scope.drawRect(Color(0xFF9C5C2E), Offset(trunkBottom.x - px * 1.2f, trunkBottom.y - px * 5.6f), Size(px * 2.4f, px * 5.2f))
        scope.drawRect(Color(0xFF2A3B1E), Offset(trunkBottom.x - px * 5.4f, trunkBottom.y - px * 14f), Size(px * 10.8f, px * 9f))
        scope.drawRect(darkCrown, Offset(trunkBottom.x - px * 4.8f, trunkBottom.y - px * 13.4f), Size(px * 9.6f, px * 7.8f))
        scope.drawRect(lightCrown, Offset(trunkBottom.x - px * 3.6f, trunkBottom.y - px * 12.6f), Size(px * 6.4f, px * 4.4f))
    }
}

@Composable
fun PixelCropIcon(
    spriteId: CropSpriteId,
    modifier: Modifier = Modifier,
    mutations: Set<CropMutation> = emptySet(),
    animate: Boolean = false
) {
    val pulse = if (animate) {
        val transition = rememberInfiniteTransition(label = "iconPulse")
        val p by transition.animateFloat(
            initialValue = 0.75f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(1100, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "p"
        )
        p
    } else {
        1f
    }

    val bitmap = rememberPixelSprite(PixelSpriteLoader.matureCropSpriteName(spriteId))
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        if (bitmap != null) {
            val side = size.minDimension * 0.92f
            if (mutations.isNotEmpty()) {
                PixelSprites.drawMutationOverlay(this, center, side, mutations, pulse)
            }
            with(PixelSpriteLoader) {
                drawCrispSprite(
                    bitmap = bitmap,
                    center = center,
                    maxSide = side,
                    colorFilter = mutationColorFilter(mutations, rainbowPhase = (pulse - 0.75f) * 4f)
                )
            }
        } else {
            PixelSprites.drawCropSprite(
                scope = this,
                spriteId = spriteId,
                stage = GrowthVisualStage.MATURE,
                center = center,
                baseSize = size.minDimension * 0.85f,
                mutations = mutations,
                pulse = pulse
            )
        }
    }
}

@Composable
fun PixelSprinklerIcon(
    type: SprinklerType,
    modifier: Modifier = Modifier
) {
    val bitmap = rememberPixelSprite(PixelSpriteLoader.OBJ_SPRINKLER)
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        if (bitmap != null) {
            val isMaster = type == SprinklerType.MASTER
            if (isMaster) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x6680F8FF), Color(0x0080F8FF)),
                        center = center,
                        radius = size.minDimension * 0.52f
                    ),
                    radius = size.minDimension * 0.52f,
                    center = center
                )
            }
            with(PixelSpriteLoader) {
                drawCrispSprite(
                    bitmap = bitmap,
                    center = center,
                    maxSide = size.minDimension * 0.92f,
                    colorFilter = if (isMaster) {
                        androidx.compose.ui.graphics.ColorFilter.tint(
                            Color(0x40FFD447),
                            androidx.compose.ui.graphics.BlendMode.SrcAtop
                        )
                    } else null
                )
            }
        } else {
            PixelSprites.drawSprinklerSprite(
                scope = this,
                type = type,
                center = center,
                baseSize = size.minDimension * 0.90f,
                pulse = 1f
            )
        }
    }
}

@Composable
fun PixelPetIcon(
    pet: PetType,
    modifier: Modifier = Modifier,
    flipX: Boolean = false,
    mutation: PetMutation = PetMutation.NORMAL
) {
    val bitmap = rememberPixelSprite(PixelSpriteLoader.petSpriteName(pet))

    // Animaciones por código según mutación (sin crear transiciones extra para NORMAL)
    val phase = if (mutation != PetMutation.NORMAL) {
        val transition = rememberInfiniteTransition(label = "petMut_${pet.name}_${mutation.name}")
        val durationMs = when (mutation) {
            PetMutation.FRENETICA -> 350   // 20% más rápida que el salto estándar (420ms)
            PetMutation.ESPECTRAL -> 2200  // Flotación senoidal suave
            PetMutation.AFORTUNADA -> 1400 // Destellos verde esmeralda intermitentes
            PetMutation.ALFA -> 1800       // Brillo sutil en la corona dorada
            PetMutation.CELESTIAL -> 2600  // Halo y destellos lentos
            PetMutation.NORMAL -> 1000
        }
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = durationMs,
                    easing = if (mutation == PetMutation.FRENETICA) FastOutSlowInEasing else LinearEasing
                ),
                repeatMode = if (mutation == PetMutation.FRENETICA) RepeatMode.Reverse else RepeatMode.Restart
            ),
            label = "petMutPhase"
        )
        anim
    } else {
        0f
    }

    Canvas(modifier = modifier) {
        val baseCenter = Offset(size.width / 2f, size.height / 2f)
        val baseSide = size.minDimension * 0.90f

        // Desplazamiento vertical y escala por mutación
        val floatOffsetY = when (mutation) {
            PetMutation.ESPECTRAL -> (sin(phase * 2.0 * PI) * size.minDimension * 0.085).toFloat()
            PetMutation.FRENETICA -> -phase * size.minDimension * 0.05f
            else -> 0f
        }
        val side = when (mutation) {
            PetMutation.FRENETICA -> baseSide * (0.97f + phase * 0.10f)
            else -> baseSide
        }
        val center = Offset(baseCenter.x, baseCenter.y + floatOffsetY)
        val spriteAlpha = if (mutation == PetMutation.ESPECTRAL) 0.65f else 1f

        // 1. Halo / aura trasera según mutación (o brillo cristalino del Zorro)
        when (mutation) {
            PetMutation.CELESTIAL -> {
                val pulse = (0.72f + 0.28f * sin(phase * 2.0 * PI).toFloat())
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            Color(0xFFFFF59D).copy(alpha = 0.68f * pulse),
                            Color(0xFFFFFFFF).copy(alpha = 0.30f * pulse),
                            Color(0x00FFF59D)
                        ),
                        center = center,
                        radius = side * 0.64f
                    ),
                    radius = side * 0.64f,
                    center = center
                )
                drawCircle(
                    color = Color(0xFFFFF59D).copy(alpha = 0.72f * pulse),
                    radius = side * 0.48f,
                    center = center,
                    style = Stroke(width = (side * 0.045f).coerceAtLeast(1.5f))
                )
            }
            PetMutation.ESPECTRAL -> {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x5580DEEA), Color(0x0080DEEA)),
                        center = center,
                        radius = side * 0.58f
                    ),
                    radius = side * 0.58f,
                    center = center
                )
            }
            PetMutation.FRENETICA -> {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x38FF7043), Color(0x00FF7043)),
                        center = center,
                        radius = side * 0.54f
                    ),
                    radius = side * 0.54f,
                    center = center
                )
            }
            else -> {
                if (pet == PetType.CRYSTAL_FOX) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color(0x7080F8FF), Color(0x0080F8FF)),
                            center = center,
                            radius = side * 0.56f
                        ),
                        radius = side * 0.56f,
                        center = center
                    )
                }
            }
        }

        // 2. Sprite principal con FilterQuality.None, tinte y alpha por código
        if (bitmap != null) {
            with(PixelSpriteLoader) {
                drawCrispSprite(
                    bitmap = bitmap,
                    center = center,
                    maxSide = side,
                    colorFilter = petMutationColorFilter(pet, mutation),
                    flipX = flipX,
                    alpha = spriteAlpha
                )
            }
        } else {
            PixelSprites.drawPetSprite(
                scope = this,
                pet = pet,
                topLeft = Offset(center.x - side / 2f, center.y - side / 2f),
                spriteSize = side
            )
        }

        // 3. Superposiciones por código (partículas esmeralda, corona dorada, destellos celestiales)
        when (mutation) {
            PetMutation.AFORTUNADA -> {
                val emerald = Color(0xFF00E676)
                val brightMint = Color(0xFFB9F6CA)
                val pts = listOf(
                    Offset(center.x - side * 0.42f, center.y - side * 0.30f),
                    Offset(center.x + side * 0.42f, center.y - side * 0.24f),
                    Offset(center.x - side * 0.36f, center.y + side * 0.28f),
                    Offset(center.x + side * 0.38f, center.y + side * 0.24f)
                )
                pts.forEachIndexed { idx, p ->
                    val blink = ((sin((phase + idx * 0.25f) * 2.0 * PI) + 1.0) * 0.5).toFloat()
                    if (blink > 0.35f) {
                        val r = side * (0.055f + 0.055f * blink)
                        val t = (r * 0.42f).coerceAtLeast(1.5f)
                        val col = if (idx % 2 == 0) emerald else brightMint
                        drawRect(col.copy(alpha = blink), Offset(p.x - r, p.y - t / 2f), Size(r * 2f, t))
                        drawRect(col.copy(alpha = blink), Offset(p.x - t / 2f, p.y - r), Size(t, r * 2f))
                    }
                }
            }

            PetMutation.ALFA -> {
                // Corona dorada pixel art encima de la mascota
                val cw = side * 0.38f
                val ch = side * 0.22f
                val cx = center.x
                val cy = (center.y - side * 0.46f).coerceAtLeast(ch * 0.55f)
                val px = (cw / 7f).coerceAtLeast(1.3f)
                val goldDark = Color(0xFF6B4200)
                val gold = Color(0xFFFFD54F)
                val goldHi = Color(0xFFFFF59D)
                val ruby = Color(0xFFFF5252)
                // Base oscura y cuerpo dorado con 3 picos
                drawRect(goldDark, Offset(cx - cw / 2f - px * 0.3f, cy - ch * 0.1f), Size(cw + px * 0.6f, ch * 0.72f))
                drawRect(gold, Offset(cx - cw / 2f, cy), Size(cw, ch * 0.55f))
                // 3 picos de la corona
                drawRect(gold, Offset(cx - cw / 2f, cy - ch * 0.45f), Size(px * 1.5f, ch * 0.55f))
                drawRect(goldHi, Offset(cx - px * 0.85f, cy - ch * 0.62f), Size(px * 1.7f, ch * 0.72f))
                drawRect(gold, Offset(cx + cw / 2f - px * 1.5f, cy - ch * 0.45f), Size(px * 1.5f, ch * 0.55f))
                // Gema roja central
                drawRect(ruby, Offset(cx - px * 0.55f, cy + ch * 0.12f), Size(px * 1.1f, ch * 0.28f))
            }

            PetMutation.CELESTIAL -> {
                val starGold = Color(0xFFFFF59D)
                val starWhite = Color(0xFFFFFFFF)
                val pts = listOf(
                    Offset(center.x - side * 0.44f, center.y - side * 0.36f),
                    Offset(center.x + side * 0.44f, center.y - side * 0.32f),
                    Offset(center.x, center.y - side * 0.48f),
                    Offset(center.x + side * 0.36f, center.y + side * 0.34f)
                )
                pts.forEachIndexed { idx, p ->
                    val twinkle = ((sin((phase + idx * 0.33f) * 2.0 * PI) + 1.0) * 0.5).toFloat()
                    val r = side * (0.04f + 0.06f * twinkle)
                    val t = (r * 0.38f).coerceAtLeast(1.4f)
                    val col = if (idx % 2 == 0) starGold else starWhite
                    drawRect(col.copy(alpha = 0.45f + 0.55f * twinkle), Offset(p.x - r, p.y - t / 2f), Size(r * 2f, t))
                    drawRect(col.copy(alpha = 0.45f + 0.55f * twinkle), Offset(p.x - t / 2f, p.y - r), Size(t, r * 2f))
                }
            }

            else -> Unit
        }
    }
}

@Composable
fun PixelEggIcon(
    eggType: EggType,
    modifier: Modifier = Modifier,
    hasGlow: Boolean = eggType != EggType.FARM_EGG
) {
    val bitmap = rememberPixelSprite(PixelSpriteLoader.eggSpriteName(eggType))
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val side = size.minDimension * 0.92f
        if (bitmap != null) {
            if (hasGlow) {
                val glow = Color(eggType.primaryColorHex)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(glow.copy(alpha = 0.45f), glow.copy(alpha = 0f)),
                        center = center,
                        radius = side * 0.55f
                    ),
                    radius = side * 0.55f,
                    center = center
                )
            }
            with(PixelSpriteLoader) {
                drawCrispSprite(bitmap = bitmap, center = center, maxSide = side)
            }
        } else {
            PixelSprites.drawEggSprite(
                scope = this,
                primaryColor = Color(eggType.primaryColorHex),
                accentColor = Color(eggType.accentColorHex),
                topLeft = Offset((size.width - side) / 2f, (size.height - side) / 2f),
                spriteSize = side,
                hasGlow = hasGlow
            )
        }
    }
}

@Composable
fun PixelGoldenEggIcon(
    modifier: Modifier = Modifier
) {
    val bitmap = rememberPixelSprite(PixelSpriteLoader.OBJ_GOLDEN_EGG)
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val side = size.minDimension * 0.94f
        if (bitmap != null) {
            with(PixelSpriteLoader) {
                drawCrispSprite(bitmap = bitmap, center = center, maxSide = side)
            }
        } else {
            PixelSprites.drawEggSprite(
                scope = this,
                primaryColor = Color(EggType.GOLDEN_EGG.primaryColorHex),
                accentColor = Color(EggType.GOLDEN_EGG.accentColorHex),
                topLeft = Offset((size.width - side) / 2f, (size.height - side) / 2f),
                spriteSize = side,
                hasGlow = true
            )
        }
    }
}

@Composable
fun PixelSurpriseGiftIcon(
    modifier: Modifier = Modifier
) {
    val bitmap = rememberPixelSprite(PixelSpriteLoader.OBJ_GIFT_BOX)
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val side = size.minDimension * 0.94f
        if (bitmap != null) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x70FFD447), Color(0x00FFD447)),
                    center = center,
                    radius = side * 0.55f
                ),
                radius = side * 0.55f,
                center = center
            )
            with(PixelSpriteLoader) {
                drawCrispSprite(bitmap = bitmap, center = center, maxSide = side)
            }
        } else {
            PixelSprites.drawSurpriseGiftSprite(
                scope = this,
                topLeft = Offset((size.width - side) / 2f, (size.height - side) / 2f),
                spriteSize = side
            )
        }
    }
}

@Composable
fun PixelIncubatorIcon(
    modifier: Modifier = Modifier
) {
    val bitmap = rememberPixelSprite(PixelSpriteLoader.OBJ_INCUBATOR)
    if (bitmap != null) {
        Canvas(modifier = modifier) {
            with(PixelSpriteLoader) {
                drawCrispSprite(
                    bitmap = bitmap,
                    center = Offset(size.width / 2f, size.height / 2f),
                    maxSide = size.minDimension * 0.96f
                )
            }
        }
    }
}
