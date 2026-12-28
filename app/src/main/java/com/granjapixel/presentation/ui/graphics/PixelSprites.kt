package com.granjapixel.presentation.ui.graphics

import androidx.compose.animation.core.FastOutSlowInEasing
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
import com.granjapixel.domain.model.CropMutation
import com.granjapixel.domain.model.CropSpriteId
import com.granjapixel.domain.model.EggType
import com.granjapixel.domain.model.GrowthVisualStage
import com.granjapixel.domain.model.PetType
import com.granjapixel.domain.model.SprinklerType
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

    fun drawScenicFarmyard(
        scope: DrawScope,
        grassBitmap: androidx.compose.ui.graphics.ImageBitmap? = null
    ) {
        val w = scope.size.width
        val h = scope.size.height
        val px = (w / 110f).coerceAtLeast(3f)

        if (grassBitmap != null) {
            val tileSide = (w / 14f).coerceAtLeast(48f).toInt()
            var y = 0
            while (y < h.toInt()) {
                var x = 0
                while (x < w.toInt()) {
                    scope.drawImage(
                        image = grassBitmap,
                        dstOffset = androidx.compose.ui.unit.IntOffset(x, y),
                        dstSize = androidx.compose.ui.unit.IntSize(tileSide + 1, tileSide + 1),
                        filterQuality = androidx.compose.ui.graphics.FilterQuality.None
                    )
                    x += tileSide
                }
                y += tileSide
            }
        } else {
            scope.drawRect(color = GrassBase, topLeft = Offset.Zero, size = Size(w, h))

            for (i in 0..24) {
                val gx = ((i * 37) % 100) / 100f * w
                val gy = ((i * 53) % 100) / 100f * h
                scope.drawRect(
                    color = if (i % 2 == 0) GrassLight else GrassDark,
                    topLeft = Offset(gx, gy),
                    size = Size(px * 3f, px * 1.4f)
                )
            }
        }

        val yardLeft = w * 0.11f
        val yardTop = h * 0.16f
        val yardW = w * 0.78f
        val yardH = h * 0.72f

        scope.drawRect(
            color = YardDirtShade,
            topLeft = Offset(yardLeft - px, yardTop - px),
            size = Size(yardW + px * 2f, yardH + px * 2f)
        )
        scope.drawRect(color = YardDirt, topLeft = Offset(yardLeft, yardTop), size = Size(yardW, yardH))

        for (i in 0..18) {
            val dx = yardLeft + ((i * 43 + 11) % 92) / 100f * yardW
            val dy = yardTop + ((i * 29 + 7) % 90) / 100f * yardH
            scope.drawRect(
                color = YardDirtShade.copy(alpha = 0.7f),
                topLeft = Offset(dx, dy),
                size = Size(px * 1.5f, px * 1.1f)
            )
        }

        // Casa de madera rústica
        val houseW = w * 0.24f
        val houseH = h * 0.22f
        val houseX = w * 0.38f
        val houseY = h * 0.02f

        scope.drawRect(Color(0xFF432312), Offset(houseX - px, houseY), Size(houseW + px * 2f, houseH * 0.42f))
        scope.drawRect(Color(0xFFB53B2A), Offset(houseX, houseY + px * 0.6f), Size(houseW, houseH * 0.34f))
        scope.drawRect(Color(0xFFD9533B), Offset(houseX + px, houseY + px * 1.1f), Size(houseW - px * 2f, houseH * 0.12f))
        scope.drawRect(Color(0xFF432312), Offset(houseX + px, houseY + houseH * 0.38f), Size(houseW - px * 2f, houseH * 0.62f))
        scope.drawRect(Color(0xFFC47D3E), Offset(houseX + px * 1.8f, houseY + houseH * 0.42f), Size(houseW - px * 3.6f, houseH * 0.52f))
        scope.drawRect(Color(0xFF6B3C1B), Offset(houseX + houseW * 0.46f, houseY + houseH * 0.56f), Size(houseW * 0.16f, houseH * 0.38f))
        scope.drawRect(Color(0xFFFFD447), Offset(houseX + houseW * 0.58f, houseY + houseH * 0.75f), Size(px * 0.8f, px * 0.8f))
        scope.drawRect(Color(0xFF4D8E24), Offset(houseX + houseW * 0.16f, houseY + houseH * 0.55f), Size(houseW * 0.18f, houseH * 0.22f))
        scope.drawRect(Color(0xFF9BE1F5), Offset(houseX + houseW * 0.19f, houseY + houseH * 0.58f), Size(houseW * 0.12f, houseH * 0.16f))

        // Valla izquierda
        val fenceX = w * 0.09f
        for (i in 0..6) {
            val fy = h * 0.22f + i * (h * 0.09f)
            scope.drawRect(Color(0xFF432312), Offset(fenceX, fy), Size(px * 2.2f, px * 5.2f))
            scope.drawRect(Color(0xFFB37039), Offset(fenceX + px * 0.4f, fy + px * 0.4f), Size(px * 1.4f, px * 4.4f))
        }

        // Pozo derecho
        val wellX = w * 0.83f
        val wellY = h * 0.43f
        val wellW = w * 0.095f
        val wellH = h * 0.18f
        scope.drawRect(Color(0xFF432312), Offset(wellX - px * 0.5f, wellY), Size(wellW + px, wellH * 0.32f))
        scope.drawRect(Color(0xFF8C462A), Offset(wellX, wellY + px * 0.5f), Size(wellW, wellH * 0.24f))
        scope.drawRect(Color(0xFF5C3218), Offset(wellX + px, wellY + wellH * 0.30f), Size(px * 1.2f, wellH * 0.28f))
        scope.drawRect(Color(0xFF5C3218), Offset(wellX + wellW - px * 2.2f, wellY + wellH * 0.30f), Size(px * 1.2f, wellH * 0.28f))
        scope.drawRect(Color(0xFF3E3B39), Offset(wellX + px * 0.4f, wellY + wellH * 0.54f), Size(wellW - px * 0.8f, wellH * 0.46f))
        scope.drawRect(Color(0xFF8C8984), Offset(wellX + px * 1.0f, wellY + wellH * 0.60f), Size(wellW - px * 2.0f, wellH * 0.34f))
        scope.drawRect(Color(0xFF2D6FA8), Offset(wellX + px * 1.8f, wellY + wellH * 0.62f), Size(wellW - px * 3.6f, wellH * 0.12f))

        drawPixelTree(scope, Offset(w * 0.045f, h * 0.72f), px, Color(0xFF3C8A27), Color(0xFF65BD3C))
        drawPixelTree(scope, Offset(w * 0.955f, h * 0.56f), px, Color(0xFFC272C8), Color(0xFFEBA8F0))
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
    flipX: Boolean = false
) {
    val bitmap = rememberPixelSprite(PixelSpriteLoader.petSpriteName(pet))
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val side = size.minDimension * 0.94f
        if (bitmap != null) {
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
            with(PixelSpriteLoader) {
                drawCrispSprite(
                    bitmap = bitmap,
                    center = center,
                    maxSide = side,
                    colorFilter = petColorFilter(pet),
                    flipX = flipX
                )
            }
        } else {
            PixelSprites.drawPetSprite(
                scope = this,
                pet = pet,
                topLeft = Offset((size.width - side) / 2f, (size.height - side) / 2f),
                spriteSize = side
            )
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
