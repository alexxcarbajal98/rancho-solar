package com.granjapixel.domain.model

/**
 * Rareza de semillas usada por la tienda rotativa y el HUD.
 * Probabilidades Fase 3: Común (95%), Rara (50%), Épica (20%), Mítica (5%).
 */
enum class CropRarity(
    val displayName: String,
    val colorHex: Long,
    val shopAppearChance: Double
) {
    COMMON("Común", 0xFF69A83B, 0.95),
    RARE("Rara", 0xFF3E8EE0, 0.50),
    EPIC("Épica", 0xFFA252D6, 0.20),
    MYTHIC("Mítica", 0xFFE6A21E, 0.05),
    CHRISTMAS_EXCLUSIVE("Navideña / Exclusiva", 0xFFC62828, 0.0)
}

/**
 * Define si la planta desaparece tras cosechar o permanece produciendo frutos periódicamente.
 */
enum class HarvestType(val label: String) {
    SINGLE_HARVEST("1 Cosecha"),
    MULTI_HARVEST("Multicosecha")
}

/**
 * Mutaciones acumulables (máximo 3 por cultivo).
 * Balance económico: Valor = PrecioBase * FactorPeso * (Suma de multiplicadores activos).
 */
enum class CropMutation(
    val displayName: String,
    val valueMultiplier: Double,
    val weightMultiplier: Double,
    val baseChance: Double,
    val solesBonus: Int,
    val badgeColorHex: Long,
    val isWeatherExclusive: Boolean = false
) {
    GOLDEN(
        displayName = "DORADO",
        valueMultiplier = 5.0,
        weightMultiplier = 1.10,
        baseChance = 0.12,
        solesBonus = 1,
        badgeColorHex = 0xFFFFD447
    ),
    GIANT(
        displayName = "GIGANTE",
        valueMultiplier = 3.0,
        weightMultiplier = 2.40,
        baseChance = 0.14,
        solesBonus = 1,
        badgeColorHex = 0xFF5CE1E6
    ),
    WET(
        displayName = "MOJADO",
        valueMultiplier = 2.0,
        weightMultiplier = 1.05,
        baseChance = 0.35,
        solesBonus = 0,
        badgeColorHex = 0xFF42A5F5,
        isWeatherExclusive = true
    ),
    WINDY(
        displayName = "VENTOSO",
        valueMultiplier = 3.0,
        weightMultiplier = 1.0,
        baseChance = 0.32,
        solesBonus = 0,
        badgeColorHex = 0xFF4DB6AC,
        isWeatherExclusive = true
    ),
    CHILLED(
        displayName = "HELADO",
        valueMultiplier = 4.0,
        weightMultiplier = 1.0,
        baseChance = 0.30,
        solesBonus = 0,
        badgeColorHex = 0xFF81D4FA,
        isWeatherExclusive = true
    ),
    TOASTED(
        displayName = "TOSTADO",
        valueMultiplier = 5.0,
        weightMultiplier = 1.0,
        baseChance = 0.28,
        solesBonus = 1,
        badgeColorHex = 0xFFFF8A3D,
        isWeatherExclusive = true
    ),
    FROZEN(
        displayName = "CONGELADO",
        valueMultiplier = 6.0,
        weightMultiplier = 1.10,
        baseChance = 0.0,
        solesBonus = 1,
        badgeColorHex = 0xFF29B6F6,
        isWeatherExclusive = true
    ),
    ELECTRO(
        displayName = "ELECTRO",
        valueMultiplier = 8.0,
        weightMultiplier = 1.05,
        baseChance = 0.26,
        solesBonus = 1,
        badgeColorHex = 0xFF00E5FF,
        isWeatherExclusive = true
    ),
    LUNAR(
        displayName = "LUNAR",
        valueMultiplier = 12.0,
        weightMultiplier = 1.15,
        baseChance = 0.35,
        solesBonus = 2,
        badgeColorHex = 0xFFE53935,
        isWeatherExclusive = true
    ),
    RAINBOW(
        displayName = "ARCOÍRIS",
        valueMultiplier = 15.0,
        weightMultiplier = 1.20,
        baseChance = 0.04,
        solesBonus = 2,
        badgeColorHex = 0xFFFF66CC,
        isWeatherExclusive = true
    ),
    STARRY(
        displayName = "ESTELAR",
        valueMultiplier = 20.0,
        weightMultiplier = 1.25,
        baseChance = 0.38,
        solesBonus = 3,
        badgeColorHex = 0xFFFFE57F,
        isWeatherExclusive = true
    );

    companion object {
        const val MAX_MUTATIONS_PER_CROP = 3

        fun sumMultiplier(mutations: Set<CropMutation>): Double {
            if (mutations.isEmpty()) return 1.0
            return mutations.sumOf { it.valueMultiplier }
        }

        fun applyMutation(
            current: Set<CropMutation>,
            incoming: CropMutation
        ): Set<CropMutation> {
            if (incoming == CHILLED && WET in current) {
                return (current - WET) + FROZEN
            }
            if (incoming == WET && CHILLED in current) {
                return (current - CHILLED) + FROZEN
            }
            if (FROZEN in current && (incoming == WET || incoming == CHILLED)) {
                return current
            }
            if (incoming in current) return current
            if (current.size >= MAX_MUTATIONS_PER_CROP) return current
            return current + incoming
        }
    }
}

/**
 * Identificador visual para el motor de sprites pixel art 16-bit (10 normales + 7 Navideños).
 */
enum class CropSpriteId {
    CARROT,
    LETTUCE,
    STRAWBERRY,
    TOMATO,
    GOLDEN_CORN,
    PUMPKIN,
    BLUEBERRY,
    SOLAR_MANGO,
    DRAGON_FRUIT,
    STAR_LOTUS,
    POINSETTIA,
    GOLDEN_MISTLETOE,
    CRYSTAL_PINE,
    GINGERBREAD_SPROUT,
    CANDY_CANE,
    CARAMEL_APPLE,
    FROST_BERRY
}

/**
 * Definición inmutable de una semilla/cultivo del catálogo.
 */
data class SeedDefinition(
    val id: String,
    val name: String,
    val rarity: CropRarity,
    val harvestType: HarvestType,
    val spriteId: CropSpriteId,
    val seedPriceCoins: Int,
    val growthSeconds: Int,
    val regrowthSeconds: Int,
    val minWeightKg: Double,
    val maxWeightKg: Double,
    val baseCoinsPerKg: Double,
    val xpReward: Int,
    val shopMinStock: Int,
    val shopMaxStock: Int,
    val description: String,
    val fruitsPerHarvest: Int = 1,
    val extraGiantChance: Double = 0.0,
    val extraChillFreezeChance: Double = 0.0,
    val alwaysInStock: Boolean = false,
    val isExclusiveEventOnly: Boolean = false,
    val isChristmasShopSeed: Boolean = false,
    val isChristmasCrop: Boolean = false,
    val winterWeatherSpeedBonus: Boolean = false
)

/**
 * Fruto cosechado guardado en el inventario del jugador listo para venderse.
 */
data class HarvestedCrop(
    val instanceId: Long,
    val seedId: String,
    val weightKg: Double,
    val mutations: Set<CropMutation>,
    val sellValueCoins: Int,
    val harvestedAtMs: Long
) {
    val totalMultiplier: Double get() = CropMutation.sumMultiplier(mutations)
}
