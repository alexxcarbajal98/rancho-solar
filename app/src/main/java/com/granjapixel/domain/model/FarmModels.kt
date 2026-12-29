package com.granjapixel.domain.model

import com.granjapixel.data.SeedCatalog

/**
 * Herramienta rápida activa para interactuar con el Tilemap.
 */
enum class ActiveTool(val label: String) {
    PLANT("Sembrar"),
    WATER("Regadera"),
    SHOVEL("Pala"),
    PLACE_SPRINKLER("Aspersor")
}

/**
 * Tipos de clima dinámico de la Fase 2.
 * Ciclo: SOLEADO (3–4 min) -> Evento Especial (1.5–2 min, sin repetir el anterior) -> SOLEADO.
 */
enum class WeatherType(
    val displayName: String,
    val shortBonusLabel: String,
    val growthMultiplier: Float,
    val weightMultiplier: Double,
    val mutationChanceBonus: Double,
    val eventProbability: Double,
    val badgeColorHex: Long,
    val isSpecialEvent: Boolean
) {
    SUNNY(
        displayName = "SOLEADO",
        shortBonusLabel = "x1.0 Crecimiento",
        growthMultiplier = 1.0f,
        weightMultiplier = 1.0,
        mutationChanceBonus = 0.0,
        eventProbability = 0.0,
        badgeColorHex = 0xFF3E8CC8,
        isSpecialEvent = false
    ),
    RAIN(
        displayName = "LLUVIA",
        shortBonusLabel = "x1.5 Crec. • Mojado x2",
        growthMultiplier = 1.5f,
        weightMultiplier = 1.0,
        mutationChanceBonus = 0.0,
        eventProbability = 0.35,
        badgeColorHex = 0xFF2D78B8,
        isSpecialEvent = true
    ),
    HIGH_WIND(
        displayName = "VIENTO FUERTE",
        shortBonusLabel = "+20% Peso • Ventoso x3",
        growthMultiplier = 1.0f,
        weightMultiplier = 1.20,
        mutationChanceBonus = 0.0,
        eventProbability = 0.25,
        badgeColorHex = 0xFF2E8B7A,
        isSpecialEvent = true
    ),
    SNOW(
        displayName = "NEVADA",
        shortBonusLabel = "x0.85 Crec. • Helado x4",
        growthMultiplier = 0.85f,
        weightMultiplier = 1.0,
        mutationChanceBonus = 0.0,
        eventProbability = 0.15,
        badgeColorHex = 0xFF4A90C2,
        isSpecialEvent = true
    ),
    HEATWAVE(
        displayName = "OLA DE CALOR",
        shortBonusLabel = "x1.3 Crec. • Tostado x5",
        growthMultiplier = 1.3f,
        weightMultiplier = 1.0,
        mutationChanceBonus = 0.0,
        eventProbability = 0.10,
        badgeColorHex = 0xFFD96426,
        isSpecialEvent = true
    ),
    THUNDERSTORM(
        displayName = "TORMENTA",
        shortBonusLabel = "x1.8 Crec. • Electro x8",
        growthMultiplier = 1.8f,
        weightMultiplier = 1.0,
        mutationChanceBonus = 0.0,
        eventProbability = 0.10,
        badgeColorHex = 0xFF3B4D8C,
        isSpecialEvent = true
    ),
    BLOOD_MOON(
        displayName = "LUNA DE SANGRE",
        shortBonusLabel = "+40% Mut. • Lunar x12",
        growthMultiplier = 1.0f,
        weightMultiplier = 1.0,
        mutationChanceBonus = 0.40,
        eventProbability = 0.035,
        badgeColorHex = 0xFF8E1F28,
        isSpecialEvent = true
    ),
    METEOR_SHOWER(
        displayName = "LLUVIA ESTRELLAS",
        shortBonusLabel = "x2 Crec. +50% Peso",
        growthMultiplier = 2.0f,
        weightMultiplier = 1.50,
        mutationChanceBonus = 0.10,
        eventProbability = 0.015,
        badgeColorHex = 0xFF56329A,
        isSpecialEvent = true
    );

    companion object {
        val specialEvents: List<WeatherType> = entries.filter { it.isSpecialEvent }
    }
}

data class WeatherState(
    val type: WeatherType = WeatherType.SUNNY,
    val remainingSeconds: Float = 210f,
    val lastSpecialWeather: WeatherType? = null,
    val exposureTimerSeconds: Float = 0f
) {
    val remainingSecondsInt: Int
        get() = kotlin.math.ceil(remainingSeconds.toDouble()).toInt().coerceAtLeast(0)
}

/**
 * Aspersores consumibles en área 3x3.
 * Regla anti-abuso: si varios cubren la misma casilla, solo aplica el de mayor [tier].
 */
enum class SprinklerType(
    val displayName: String,
    val tier: Int,
    val durationSeconds: Float,
    val speedBonus: Float,
    val weightBonus: Double,
    val mutationChanceBonus: Double,
    val costCoins: Int?,
    val costSoles: Int?,
    val shopMinStock: Int,
    val shopMaxStock: Int,
    val description: String
) {
    BASIC(
        displayName = "Aspersor Básico",
        tier = 1,
        durationSeconds = 120f,
        speedBonus = 0.35f,
        weightBonus = 0.0,
        mutationChanceBonus = 0.0,
        costCoins = 120,
        costSoles = null,
        shopMinStock = 2,
        shopMaxStock = 4,
        description = "Dura 2 min en área 3×3: +35% velocidad de crecimiento."
    ),
    MASTER(
        displayName = "Aspersor Maestro",
        tier = 2,
        durationSeconds = 210f,
        speedBonus = 0.60f,
        weightBonus = 0.20,
        mutationChanceBonus = 0.10,
        costCoins = null,
        costSoles = 4,
        shopMinStock = 1,
        shopMaxStock = 2,
        description = "Dura 3.5 min en área 3×3: +60% velocidad, +20% peso y +10% mutación."
    )
}

/**
 * Rareza de mascotas para la tienda de huevos e incubadora.
 */
enum class PetRarity(
    val displayName: String,
    val colorHex: Long
) {
    COMMON("Común", 0xFF69A83B),
    RARE("Raro", 0xFF3E8EE0),
    EPIC("Épico", 0xFFA252D6),
    MYTHIC("Mítico", 0xFFE6A21E)
}

/**
 * Tipos de huevos comprables con Soles para incubar mascotas.
 */
enum class EggType(
    val displayName: String,
    val costSoles: Int,
    val hatchDurationSeconds: Long,
    val rarityWeights: Map<PetRarity, Double>,
    val primaryColorHex: Long,
    val accentColorHex: Long,
    val oddsSummary: String,
    val isEventEgg: Boolean = false
) {
    FARM_EGG(
        displayName = "Huevo de Granja",
        costSoles = 15,
        hatchDurationSeconds = 180L, // 3 min
        rarityWeights = mapOf(
            PetRarity.COMMON to 0.75,
            PetRarity.RARE to 0.25
        ),
        primaryColorHex = 0xFFF3E2B8,
        accentColorHex = 0xFF8C5C32,
        oddsSummary = "75% Común • 25% Raro"
    ),
    GOLDEN_EGG(
        displayName = "Huevo Dorado",
        costSoles = 45,
        hatchDurationSeconds = 480L, // 8 min
        rarityWeights = mapOf(
            PetRarity.RARE to 0.55,
            PetRarity.EPIC to 0.40,
            PetRarity.MYTHIC to 0.05
        ),
        primaryColorHex = 0xFFFFD447,
        accentColorHex = 0xFFC98212,
        oddsSummary = "55% Raro • 40% Épico • 5% Mítico"
    ),
    STAR_EGG(
        displayName = "Huevo Estelar",
        costSoles = 100,
        hatchDurationSeconds = 900L, // 15 min
        rarityWeights = mapOf(
            PetRarity.EPIC to 0.75,
            PetRarity.MYTHIC to 0.25
        ),
        primaryColorHex = 0xFF7B5CFF,
        accentColorHex = 0xFF80F8FF,
        oddsSummary = "75% Épico • 25% Mítico"
    ),
    CHRISTMAS_EGG(
        displayName = "Huevo Navideño",
        costSoles = 55,
        hatchDurationSeconds = 360L, // 6 min
        rarityWeights = mapOf(
            PetRarity.RARE to 0.60,
            PetRarity.EPIC to 0.40
        ),
        primaryColorHex = 0xFFC62828,
        accentColorHex = 0xFFFFD447,
        oddsSummary = "60% Raro aleatorio • 40% Reno Festivo (Épico)",
        isEventEgg = true
    );

    val duplicateRefundSoles: Int
        get() = kotlin.math.round(costSoles * 0.40).toInt()

    companion object {
        val regularEggs: List<EggType> = entries.filterNot { it.isEventEgg }
    }
}

/**
 * Huevo actualmente en incubación.
 * Avanza únicamente con el delta validado por [SafeTimeManager] (elapsedRealtime)
 * para impedir trampas al adelantar la fecha/hora del dispositivo.
 */
data class IncubatorEgg(
    val id: Long,
    val eggType: EggType,
    val remainingSeconds: Float = eggType.hatchDurationSeconds.toFloat(),
    val totalDurationSeconds: Float = eggType.hatchDurationSeconds.toFloat()
) {
    val isReady: Boolean get() = remainingSeconds <= 0f

    val remainingSecondsInt: Int
        get() = kotlin.math.ceil(remainingSeconds.toDouble()).toInt().coerceAtLeast(0)

    val progress: Float
        get() = (1f - (remainingSeconds / totalDurationSeconds.coerceAtLeast(1f))).coerceIn(0f, 1f)
}

/**
 * Mutaciones especiales que puede obtener una mascota al eclosionar un huevo.
 * Reglas de balanceo:
 * - Probabilidades exactas: NORMAL 85%, FRENETICA 5%, ESPECTRAL 4%, AFORTUNADA 3%, ALFA 2%, CELESTIAL 1%.
 * - Efectos globales (ESPECTRAL, ALFA, CELESTIAL) NO son acumulables entre múltiples mascotas equipadas.
 * - Todos los bonos son ADITIVOS sobre la base y NUNCA duplican ni alteran recompensas en Soles.
 */
enum class PetMutation(
    val displayName: String,
    val probability: Double,
    val colorHex: Long,
    val shortEffect: String,
    val isGlobalEffect: Boolean
) {
    NORMAL(
        displayName = "Normal",
        probability = 0.85,
        colorHex = 0xFF8D7B68,
        shortEffect = "Sin efecto extra",
        isGlobalEffect = false
    ),
    FRENETICA(
        displayName = "Frenética",
        probability = 0.05,
        colorHex = 0xFFFF7043,
        shortEffect = "-12% cooldown habilidad activa",
        isGlobalEffect = false
    ),
    ESPECTRAL(
        displayName = "Espectral",
        probability = 0.04,
        colorHex = 0xFF80DEEA,
        shortEffect = "+10% eficiencia progreso offline",
        isGlobalEffect = true
    ),
    AFORTUNADA(
        displayName = "Afortunada",
        probability = 0.03,
        colorHex = 0xFF00E676,
        shortEffect = "10% prob. ×2 recompensa activa (sin Soles)",
        isGlobalEffect = false
    ),
    ALFA(
        displayName = "Alfa",
        probability = 0.02,
        colorHex = 0xFFFFD54F,
        shortEffect = "+5% aditivo pasiva de otras mascotas",
        isGlobalEffect = true
    ),
    CELESTIAL(
        displayName = "Celestial",
        probability = 0.01,
        colorHex = 0xFFFFF59D,
        shortEffect = "-10% tiempo en incubadora",
        isGlobalEffect = true
    );

    companion object {
        fun roll(random: kotlin.random.Random = kotlin.random.Random.Default): PetMutation {
            val rollPct = random.nextDouble() * 100.0
            var cumulativePct = 0
            for (mutation in entries) {
                cumulativePct += kotlin.math.round(mutation.probability * 100.0).toInt()
                if (rollPct < cumulativePct.toDouble()) return mutation
            }
            return NORMAL
        }
    }
}

/**
 * Modelo de mascota poseída con su mutación persistente (por defecto [PetMutation.NORMAL]).
 */
data class OwnedPet(
    val type: PetType,
    val mutation: PetMutation = PetMutation.NORMAL
)

/**
 * Resultado de eclosionar un huevo (nueva mascota con posible mutación o reembolso del 40% por repetida).
 */
data class HatchOutcome(
    val eggType: EggType,
    val petType: PetType,
    val isDuplicate: Boolean,
    val refundedSoles: Int,
    val message: String,
    val mutation: PetMutation = PetMutation.NORMAL
)

/**
 * Catálogo completo de 7 mascotas (6 base + Reno Festivo navideño) con pasiva + habilidad periódica.
 */
enum class PetType(
    val displayName: String,
    val rarity: PetRarity,
    val abilityCooldownSeconds: Float,
    val badgeText: String,
    val passiveDescription: String,
    val activeDescription: String,
    val isEventExclusive: Boolean = false
) {
    FARM_DOG(
        displayName = "Perrito Granjero",
        rarity = PetRarity.COMMON,
        abilityCooldownSeconds = 45f,
        badgeText = "+15% Vel.",
        passiveDescription = "+15% velocidad de crecimiento global.",
        activeDescription = "Cada 45s adelanta 10s a un cultivo al azar."
    ),
    LAYING_HEN(
        displayName = "Gallina Ponadora",
        rarity = PetRarity.COMMON,
        abilityCooldownSeconds = 60f,
        badgeText = "+10% Venta",
        passiveDescription = "+10% Coins al vender cosechas.",
        activeDescription = "Cada 60s deja un huevo dorado tocable con Coins extra."
    ),
    FORAGER_PIG(
        displayName = "Cerdito Buscador",
        rarity = PetRarity.RARE,
        abilityCooldownSeconds = 90f,
        badgeText = "+15% Peso",
        passiveDescription = "+15% peso en todos los frutos.",
        activeDescription = "Cada 90s desentierra una semilla común o rara gratis."
    ),
    QUEEN_BEE(
        displayName = "Abeja Reina",
        rarity = PetRarity.RARE,
        abilityCooldownSeconds = 60f,
        badgeText = "+20% Multi",
        passiveDescription = "+20% velocidad en cultivos multicosecha.",
        activeDescription = "Cada 60s poliniza una planta para duplicar su siguiente fruto."
    ),
    LUCKY_CAT(
        displayName = "Gato de la Suerte",
        rarity = PetRarity.EPIC,
        abilityCooldownSeconds = 120f,
        badgeText = "+15% Mut.",
        passiveDescription = "+15% probabilidad de mutaciones.",
        activeDescription = "Cada 2 min bendice un cultivo con probabilidad de Dorado (x5)."
    ),
    FESTIVE_REINDEER(
        displayName = "Reno Festivo",
        rarity = PetRarity.EPIC,
        abilityCooldownSeconds = 90f,
        badgeText = "+15% Nav.",
        passiveDescription = "+15% vel. a cultivos navideños y +10% prob. Helado/Congelado.",
        activeDescription = "Cada 90s deja un Regalo Sorpresa (45s): 96% Coins, 4% 1 Sol (máx. 5/día).",
        isEventExclusive = true
    ),
    CRYSTAL_FOX(
        displayName = "Zorro de Cristal",
        rarity = PetRarity.MYTHIC,
        abilityCooldownSeconds = 180f,
        badgeText = "+25% Mut.",
        passiveDescription = "+25% valor a frutos mutados.",
        activeDescription = "Cada 3 min puede aplicar Arcoíris (x15) a un cultivo al azar."
    );

    companion object {
        const val INITIAL_EQUIP_SLOTS = 2
        const val MAX_EQUIP_SLOTS = 3
        const val MAX_MYTHIC_EQUIPPED = 1
        const val THIRD_EQUIP_SLOT_COST_SOLES = 60
        const val SECOND_INCUBATOR_SLOT_COST_SOLES = 35
        const val MAX_INCUBATOR_SLOTS = 2

        fun byRarity(rarity: PetRarity): List<PetType> = entries.filter { it.rarity == rarity }

        fun regularByRarity(rarity: PetRarity): List<PetType> =
            entries.filter { it.rarity == rarity && !it.isEventExclusive }
    }
}

/**
 * Huevo dorado tocable generado por la Gallina Ponadora en el patio de la granja.
 */
data class GoldenEggPickup(
    val id: Long,
    val coinsReward: Int,
    val slotIndex: Int // 0..2 posición visual en el patio
)

/**
 * Regalo Sorpresa tocable generado cada 90s por el Reno Festivo (máx. 1 activo, expira en 45s).
 */
data class SurpriseGiftPickup(
    val id: Long,
    val remainingSeconds: Float = 45f
) {
    val remainingSecondsInt: Int
        get() = kotlin.math.ceil(remainingSeconds.toDouble()).toInt().coerceAtLeast(0)
}

/**
 * Etapa visual de crecimiento de una casilla del Tilemap.
 */
enum class GrowthVisualStage {
    EMPTY,
    SEED,
    SPROUT,
    GROWING,
    MATURE
}

/**
 * Estado de una casilla individual en la cuadrícula de la granja.
 */
data class TileState(
    val index: Int,
    val row: Int,
    val col: Int,
    val seedId: String? = null,
    val elapsedSeconds: Float = 0f,
    val isRegrowing: Boolean = false,
    val isWatered: Boolean = false,
    val isPollinated: Boolean = false, // Abeja Reina: duplica el siguiente fruto
    val rolledWeightKg: Double? = null,
    val mutations: Set<CropMutation> = emptySet(),
    val sprinklerType: SprinklerType? = null,
    val sprinklerRemainingSeconds: Float = 0f
) {
    val hasSprinkler: Boolean get() = sprinklerType != null && sprinklerRemainingSeconds > 0f
    val isEmpty: Boolean get() = seedId == null && !hasSprinkler

    fun targetSeconds(): Float {
        val def = seedId?.let { SeedCatalog.getById(it) } ?: return 1f
        return (if (isRegrowing) def.regrowthSeconds else def.growthSeconds).toFloat().coerceAtLeast(1f)
    }

    val progress: Float
        get() = if (seedId == null) 0f else (elapsedSeconds / targetSeconds()).coerceIn(0f, 1f)

    val isMature: Boolean
        get() = seedId != null && progress >= 1f

    val remainingSeconds: Int
        get() = if (seedId == null || isMature) {
            0
        } else {
            val rem = (targetSeconds() - elapsedSeconds).coerceAtLeast(0f)
            kotlin.math.ceil(rem.toDouble()).toInt()
        }

    val sprinklerRemainingInt: Int
        get() = kotlin.math.ceil(sprinklerRemainingSeconds.toDouble()).toInt().coerceAtLeast(0)

    val visualStage: GrowthVisualStage
        get() = when {
            seedId == null -> GrowthVisualStage.EMPTY
            isMature -> GrowthVisualStage.MATURE
            !isRegrowing && progress <= 0.35f -> GrowthVisualStage.SEED
            else -> GrowthVisualStage.SPROUT
        }

    val isGiant: Boolean get() = CropMutation.GIANT in mutations
    val isGolden: Boolean get() = CropMutation.GOLDEN in mutations
}

data class ShopSlotState(
    val seedId: String,
    val stock: Int,
    val maxStock: Int
)

data class SprinklerShopSlot(
    val type: SprinklerType,
    val stock: Int,
    val maxStock: Int
)

data class FloatingPopup(
    val id: Long,
    val tileIndex: Int,
    val coinsText: String,
    val detailText: String,
    val solesGained: Int = 0,
    val isNewWeightRecord: Boolean = false,
    val isMutated: Boolean = false,
    val createdAtMs: Long
)

data class OfflineProgressSummary(
    val elapsedSeconds: Long,
    val cropsMatured: Int,
    val shopRotationsPassed: Int,
    val eggsReadyToHatch: Int = 0
)

/**
 * Dificultad y recompensa exacta en Soles de cada misión diaria.
 */
enum class MissionDifficulty(
    val label: String,
    val rewardSoles: Int,
    val badgeColorHex: Long
) {
    EASY("Fácil", 5, 0xFF69A83B),
    MEDIUM("Media", 10, 0xFF3E8EE0),
    HARD("Difícil", 15, 0xFFA252D6)
}

/**
 * Pool variado de objetivos para las 3 misiones diarias.
 */
enum class MissionType {
    HARVEST_CROPS,
    MUTATED_HARVESTS,
    EARN_COINS_SELLING,
    PLACE_SPRINKLERS,
    HARVEST_DURING_WEATHER,
    INCUBATE_EGGS
}

data class DailyMission(
    val id: String,
    val difficulty: MissionDifficulty,
    val type: MissionType,
    val description: String,
    val targetCount: Int,
    val progress: Int = 0,
    val rewardSoles: Int = difficulty.rewardSoles,
    val claimed: Boolean = false
) {
    val isCompleted: Boolean get() = progress >= targetCount
    val canClaim: Boolean get() = isCompleted && !claimed
    val ratio: Float get() = (progress.toFloat() / targetCount.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
}

/**
 * Niveles de expansión dinámica del terreno (6x4 -> 7x4 -> 7x5 -> 8x5 -> 8x6).
 */
enum class FarmExpansionTier(
    val expansionIndex: Int,
    val title: String,
    val cols: Int,
    val rows: Int,
    val requiredLevel: Int,
    val costCoins: Long,
    val costSoles: Int
) {
    EXPANSION_1(1, "Expansión 1 (7×4)", 7, 4, requiredLevel = 3, costCoins = 600L, costSoles = 15),
    EXPANSION_2(2, "Expansión 2 (7×5)", 7, 5, requiredLevel = 6, costCoins = 1_800L, costSoles = 35),
    EXPANSION_3(3, "Expansión 3 (8×5)", 8, 5, requiredLevel = 10, costCoins = 4_500L, costSoles = 70),
    EXPANSION_4(4, "Expansión 4 (8×6)", 8, 6, requiredLevel = 15, costCoins = 10_000L, costSoles = 120);

    val tileCount: Int get() = cols * rows

    companion object {
        fun nextFor(currentLevel: Int): FarmExpansionTier? =
            entries.firstOrNull { it.expansionIndex == currentLevel + 1 }
    }
}

/**
 * Los 3 minijuegos de la Feria Navideña (30 segundos cada uno).
 */
enum class ChristmasMinigameType(
    val title: String,
    val goalSummary: String,
    val rewardSeedId: String,
    val targetScore: Int,
    val durationSeconds: Int = 30
) {
    CATCH_GIFTS(
        title = "Atrapa los Regalos",
        goalSummary = "Meta: 20 pts en 30s (🎁 +1, ⭐ +3, carbón -2)",
        rewardSeedId = "nochebuena",
        targetScore = 20
    ),
    MISCHIEVOUS_ELVES(
        title = "Duendes Traviesos",
        goalSummary = "Meta: 18 pts en 30s (🧝 +1, caja buena -2)",
        rewardSeedId = "muerdago_dorado",
        targetScore = 18
    ),
    ICE_FISHING(
        title = "Pesca en el Hielo",
        goalSummary = "Meta: 3 aciertos seguidos en zona verde en 30s",
        rewardSeedId = "pino_cristal",
        targetScore = 3
    )
}

/**
 * Resultado tras finalizar un minijuego de la Feria Navideña.
 */
data class ChristmasMinigameOutcome(
    val gameType: ChristmasMinigameType,
    val won: Boolean,
    val score: Int,
    val rewardSeedId: String?,
    val consolationCoins: Long,
    val message: String
)

/**
 * Variantes de presa en el minijuego de Pesca en el Estanque.
 * - COMMON (65%): Monedas escaladas al nivel.
 * - GOLDEN (27%): Monedas + Boleto de Feria o semilla rara.
 * - CHEST  (8%):  Monedas + 1 Sol (probabilidad baja para proteger la economía).
 */
enum class FishingTargetType(
    val displayName: String,
    val probability: Double,
    val speedFactor: Float,
    val accentColorHex: Long
) {
    COMMON("Pez Común", 0.65, 0.24f, 0xFF4FC3F7),
    GOLDEN("Pez Dorado", 0.27, 0.36f, 0xFFFFD54F),
    CHEST("Cofre del Estanque", 0.08, 0.46f, 0xFFFF8F00);

    companion object {
        fun roll(random: kotlin.random.Random = kotlin.random.Random.Default): FishingTargetType {
            val rollPct = random.nextDouble() * 100.0
            var acc = 0
            for (target in entries) {
                acc += kotlin.math.round(target.probability * 100.0).toInt()
                if (rollPct < acc.toDouble()) return target
            }
            return COMMON
        }
    }
}

/**
 * Resultado de un lanzamiento en Pesca en el Estanque.
 */
data class FishingOutcome(
    val targetType: FishingTargetType,
    val caught: Boolean,
    val coinsGained: Long = 0L,
    val solesGained: Int = 0,
    val ticketsGained: Int = 0,
    val bonusSeedId: String? = null,
    val message: String
)

/**
 * Resultado de una partida de Memorama de Semillas.
 */
data class MemoryOutcome(
    val won: Boolean,
    val moves: Int,
    val remainingSeconds: Int,
    val perfectBonus: Boolean = false,
    val coinsGained: Long = 0L,
    val solesGained: Int = 0,
    val ticketsGained: Int = 0,
    val bonusSeedId: String? = null,
    val message: String
)

/**
 * Estado completo del juego en Rancho Solar (Fases 1–3 + Feria Navideña).
 */
data class GameState(
    val farmerName: String = "Granjero",
    val level: Int = 1,
    val xp: Int = 0,
    val coins: Long = 180L,
    val soles: Int = 20,
    val expansionLevel: Int = 0,
    val gridCols: Int = 6,
    val gridRows: Int = 4,
    val tiles: List<TileState> = createEmptyTiles(cols = 6, rows = 4),
    val seedBag: Map<String, Int> = mapOf(
        "zanahoria" to 5,
        "fresa" to 1
    ),
    val sprinklerBag: Map<SprinklerType, Int> = emptyMap(),
    val harvestedInventory: List<HarvestedCrop> = emptyList(),
    val activeTool: ActiveTool = ActiveTool.PLANT,
    val selectedSeedId: String? = "zanahoria",
    val selectedSprinklerType: SprinklerType? = null,
    val shopSlots: List<ShopSlotState> = emptyList(),
    val sprinklerShopSlots: List<SprinklerShopSlot> = emptyList(),
    val shopResetRemainingSeconds: Float = 300f,
    val weather: WeatherState = WeatherState(),
    // Sistema de Incubadora y Mascotas
    val incubatorSlotsUnlocked: Int = 1,
    val incubatorEggs: List<IncubatorEgg> = emptyList(),
    val lastHatchOutcome: HatchOutcome? = null,
    val petEquipSlotsUnlocked: Int = PetType.INITIAL_EQUIP_SLOTS,
    val ownedPets: Set<PetType> = emptySet(),
    val equippedPets: List<PetType> = emptyList(),
    val petMutations: Map<PetType, PetMutation> = emptyMap(),
    val petCooldowns: Map<PetType, Float> = emptyMap(),
    val goldenEggPickups: List<GoldenEggPickup> = emptyList(),
    // Regalo Sorpresa del Reno Festivo (máx. 1 activo, 45s) y tope diario de 5 Soles/día (SafeTimeManager)
    val activeSurpriseGift: SurpriseGiftPickup? = null,
    val reindeerSolesEarnedToday: Int = 0,
    val reindeerDailyCapResetRemainingSeconds: Float = 86_400f,
    // Sistema de Misiones Diarias (reinicio anti-trampas cada 24h por SafeTimeManager)
    val dailyMissions: List<DailyMission> = emptyList(),
    val dailyBonusChestClaimed: Boolean = false,
    val dailyMissionsResetRemainingSeconds: Float = 86_400f,
    // Feria Navideña (3 boletos gratis cada 24h controlados por SafeTimeManager)
    val christmasTickets: Int = 3,
    val christmasTicketsResetRemainingSeconds: Float = 86_400f,
    val lastMinigameOutcome: ChristmasMinigameOutcome? = null,
    // Minijuegos del Rancho (límites anti-trampas vía SafeTimeManager)
    // Pesca en el Estanque: 5 lanzamientos cada 30 min (1800s)
    val fishingCastsRemaining: Int = 5,
    val fishingResetRemainingSeconds: Float = 1_800f,
    val lastFishingOutcome: FishingOutcome? = null,
    // Memorama de Semillas: 3 partidas cada 60 min (3600s)
    val memoryPlaysRemaining: Int = 3,
    val memoryResetRemainingSeconds: Float = 3_600f,
    val lastMemoryOutcome: MemoryOutcome? = null,
    val heaviestCropKg: Double = 0.0,
    val totalHarvests: Int = 0,
    val nextEntityId: Long = 1L,
    val popups: List<FloatingPopup> = emptyList(),
    val offlineSummary: OfflineProgressSummary? = null,
    val statusBanner: String? = null,
    val lastSavedEpochMs: Long = 0L
) {
    val shopResetSecondsInt: Int
        get() = kotlin.math.ceil(shopResetRemainingSeconds.toDouble()).toInt().coerceAtLeast(0)

    val dailyResetSecondsInt: Int
        get() = kotlin.math.ceil(dailyMissionsResetRemainingSeconds.toDouble()).toInt().coerceAtLeast(0)

    val christmasTicketsResetSecondsInt: Int
        get() = kotlin.math.ceil(christmasTicketsResetRemainingSeconds.toDouble()).toInt().coerceAtLeast(0)

    val fishingResetSecondsInt: Int
        get() = kotlin.math.ceil(fishingResetRemainingSeconds.toDouble()).toInt().coerceAtLeast(0)

    val memoryResetSecondsInt: Int
        get() = kotlin.math.ceil(memoryResetRemainingSeconds.toDouble()).toInt().coerceAtLeast(0)

    val totalMiniGameChargesAvailable: Int
        get() = fishingCastsRemaining + memoryPlaysRemaining

    val reindeerDailyCapResetSecondsInt: Int
        get() = kotlin.math.ceil(reindeerDailyCapResetRemainingSeconds.toDouble()).toInt().coerceAtLeast(0)

    val xpForNextLevel: Int
        get() = 100 + (level - 1) * 75

    val xpProgress: Float
        get() = (xp.toFloat() / xpForNextLevel.toFloat()).coerceIn(0f, 1f)

    fun petMutationOf(pet: PetType): PetMutation = petMutations[pet] ?: PetMutation.NORMAL

    val ownedPetModels: List<OwnedPet>
        get() = ownedPets.map { OwnedPet(type = it, mutation = petMutationOf(it)) }

    /**
     * Comprueba si al menos una mascota equipada tiene [mutation].
     * Garantiza que efectos globales (ESPECTRAL, ALFA, CELESTIAL) se apliquen máximo UNA vez.
     */
    fun hasEquippedMutation(mutation: PetMutation): Boolean =
        equippedPets.any { petMutationOf(it) == mutation }

    /**
     * Bono aditivo +5% de ALFA aplicado a la pasiva base de las OTRAS mascotas equipadas (NO acumulable).
     */
    fun alphaBonusFor(targetPet: PetType): Double =
        if (equippedPets.any { it != targetPet && petMutationOf(it) == PetMutation.ALFA }) 0.05 else 0.0

    val sellBonusMultiplier: Double
        get() = if (hasHenEquipped) 1.0 + 0.10 + alphaBonusFor(PetType.LAYING_HEN) else 1.0

    val totalHarvestInventoryValue: Long
        get() = harvestedInventory.sumOf {
            kotlin.math.round(it.sellValueCoins * sellBonusMultiplier).toLong()
        }

    val hasDogEquipped: Boolean get() = PetType.FARM_DOG in equippedPets
    val hasHenEquipped: Boolean get() = PetType.LAYING_HEN in equippedPets
    val hasPigEquipped: Boolean get() = PetType.FORAGER_PIG in equippedPets
    val hasBeeEquipped: Boolean get() = PetType.QUEEN_BEE in equippedPets
    val hasCatEquipped: Boolean get() = PetType.LUCKY_CAT in equippedPets
    val hasReindeerEquipped: Boolean get() = PetType.FESTIVE_REINDEER in equippedPets
    val hasFoxEquipped: Boolean get() = PetType.CRYSTAL_FOX in equippedPets

    val readyEggCount: Int
        get() = incubatorEggs.count { it.isReady }

    val canClaimBonusChest: Boolean
        get() = dailyMissions.size == 3 &&
            dailyMissions.all { it.isCompleted } &&
            !dailyBonusChestClaimed

    val claimableMissionCount: Int
        get() = dailyMissions.count { it.canClaim } + if (canClaimBonusChest) 1 else 0

    val bonusChestCoinsReward: Long
        get() = 150L + level * 120L

    val christmasConsolationCoins: Long
        get() = 60L + level * 25L

    val reindeerGiftCoinsReward: Long
        get() = 70L + level * 35L

    val nextExpansionTier: FarmExpansionTier?
        get() = FarmExpansionTier.nextFor(expansionLevel)

    companion object {
        fun createEmptyTiles(cols: Int, rows: Int): List<TileState> =
            List(cols * rows) { idx ->
                TileState(index = idx, row = idx / cols, col = idx % cols)
            }
    }
}
