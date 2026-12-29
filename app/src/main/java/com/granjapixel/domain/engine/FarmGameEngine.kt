package com.granjapixel.domain.engine

import com.granjapixel.data.SafeTimeDeltaResult
import com.granjapixel.data.SeedCatalog
import com.granjapixel.domain.model.ActiveTool
import com.granjapixel.domain.model.ChristmasMinigameOutcome
import com.granjapixel.domain.model.ChristmasMinigameType
import com.granjapixel.domain.model.CropMutation
import com.granjapixel.domain.model.CropRarity
import com.granjapixel.domain.model.DailyMission
import com.granjapixel.domain.model.EggType
import com.granjapixel.domain.model.FarmExpansionTier
import com.granjapixel.domain.model.FishingOutcome
import com.granjapixel.domain.model.FishingTargetType
import com.granjapixel.domain.model.FloatingPopup
import com.granjapixel.domain.model.GameState
import com.granjapixel.domain.model.GoldenEggPickup
import com.granjapixel.domain.model.HarvestType
import com.granjapixel.domain.model.HarvestedCrop
import com.granjapixel.domain.model.HatchOutcome
import com.granjapixel.domain.model.IncubatorEgg
import com.granjapixel.domain.model.MemoryOutcome
import com.granjapixel.domain.model.MissionDifficulty
import com.granjapixel.domain.model.MissionType
import com.granjapixel.domain.model.OfflineProgressSummary
import com.granjapixel.domain.model.PetMutation
import com.granjapixel.domain.model.PetRarity
import com.granjapixel.domain.model.PetType
import com.granjapixel.domain.model.ShopSlotState
import com.granjapixel.domain.model.SprinklerShopSlot
import com.granjapixel.domain.model.SprinklerType
import com.granjapixel.domain.model.SurpriseGiftPickup
import com.granjapixel.domain.model.TileState
import com.granjapixel.domain.model.WeatherState
import com.granjapixel.domain.model.WeatherType
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Motor lógico puro y determinista de Rancho Solar (Fases 1–4 + Feria Navideña + Mutaciones de Mascotas).
 * Incluye:
 * - Clima dinámico ágil (Soleado 3–4 min <-> Evento Especial 1.5–2 min) con anti-repetición.
 * - Balance de mutaciones: máx. 3 por cultivo y valor por suma de multiplicadores.
 * - Aspersores consumibles 3x3 con regla anti-abuso (solo aplica el de mayor nivel).
 * - Tienda de Huevos con Soles, Incubadora offline (1->2 ranuras) y reembolso 40% por repetidas.
 * - Catálogo de 7 Mascotas (6 base + Reno Festivo Épico con tope 5 Soles/día vía SafeTimeManager).
 * - Sistema de Mutaciones de Mascotas (Normal, Frenética, Espectral, Afortunada, Alfa, Celestial)
 *   con bonos aditivos, efectos globales no acumulables y protección estricta de Soles.
 * - Feria Navideña con 3 pestañas: Minijuegos (3 boletos/24h), Tienda Navideña (Coins) y Huevo Navideño.
 */
object FarmGameEngine {

    const val SHOP_RESET_DURATION_SECONDS = 300f // 5 minutos
    const val DAILY_MISSIONS_RESET_SECONDS = 86_400f // 24 horas (controlado por SafeTimeManager)
    const val DAILY_BONUS_CHEST_SOLES = 15
    const val CHRISTMAS_TICKETS_RESET_SECONDS = 86_400f // 24 horas (controlado por SafeTimeManager)
    const val FREE_DAILY_CHRISTMAS_TICKETS = 3
    const val MAX_CHRISTMAS_TICKETS = 15
    const val EXTRA_CHRISTMAS_TICKET_COST_COINS = 250L
    const val WINTER_PINE_SPEED_MULTIPLIER = 2.0f
    const val WATERED_SPEED_MULTIPLIER = 1.5f
    const val MAX_OFFLINE_SECONDS = 86_400f
    const val POPUP_LIFETIME_MS = 2_400L

    const val SUNNY_MIN_SECONDS = 180f
    const val SUNNY_MAX_SECONDS = 240f
    const val EVENT_MIN_SECONDS = 90f
    const val EVENT_MAX_SECONDS = 120f
    const val WEATHER_EXPOSURE_INTERVAL_SECONDS = 10f

    // Constantes de balance de mascotas (incluye Reno Festivo Épico)
    const val DOG_SPEED_BONUS = 0.15f
    const val DOG_ABILITY_BOOST_SECONDS = 10f
    const val HEN_SELL_BONUS = 0.10
    const val MAX_GOLDEN_EGG_PICKUPS = 3
    const val PIG_WEIGHT_BONUS = 0.15
    const val BEE_MULTI_HARVEST_SPEED_BONUS = 0.20f
    const val CAT_MUTATION_BONUS = 0.15
    const val CAT_GOLDEN_BLESS_CHANCE = 0.65
    const val FOX_MUTATED_VALUE_BONUS = 0.25
    const val FOX_RAINBOW_BLESS_CHANCE = 0.50
    const val REINDEER_CHRISTMAS_SPEED_BONUS = 0.15f
    const val REINDEER_CHILL_MUTATION_BONUS = 0.10
    const val REINDEER_GIFT_DURATION_SECONDS = 45f
    const val REINDEER_GIFT_SOL_CHANCE = 0.04 // 4% Sol, 96% Coins
    const val REINDEER_DAILY_SOLES_CAP = 5
    const val REINDEER_DAILY_CAP_RESET_SECONDS = 86_400f // 24h vía SafeTimeManager

    // Constantes de Mutaciones de Mascotas (aditivas, globales no acumulables, protección estricta de Soles)
    const val FRENETICA_COOLDOWN_REDUCTION = 0.12f // -12% cooldown habilidad activa de ESA mascota
    const val ESPECTRAL_OFFLINE_BONUS = 0.10f      // +10% eficiencia offline (global, aplica 1 sola vez)
    const val AFORTUNADA_DOUBLE_CHANCE = 0.10      // 10% prob. de duplicar recompensa activa (NUNCA Soles)
    const val ALFA_PASSIVE_BONUS = 0.05            // +5% aditivo a pasiva base de OTRAS mascotas (aplica 1 sola vez)
    const val CELESTIAL_HATCH_REDUCTION = 0.10f    // -10% tiempo en incubadora (global, aplica 1 sola vez)

    // Minijuegos del Rancho (Pesca en el Estanque y Memorama de Semillas, controlados por SafeTimeManager)
    const val FISHING_MAX_CASTS = 5
    const val FISHING_RESET_SECONDS = 1_800f // 30 minutos
    const val MEMORY_MAX_PLAYS = 3
    const val MEMORY_RESET_SECONDS = 3_600f // 60 minutos
    const val MEMORY_DURATION_SECONDS = 35
    const val MEMORY_PERFECT_BONUS_THRESHOLD_SECONDS = 15

    /**
     * Cooldown efectivo de la habilidad activa de [pet].
     * - FRENETICA reduce 12% el cooldown de ESA mascota.
     * - Protección de Soles: el Reno Festivo (cuyo regalo puede otorgar Soles) NO acelera su cooldown.
     */
    fun effectiveAbilityCooldown(
        state: GameState,
        pet: PetType,
        mutationOverride: PetMutation? = null
    ): Float {
        if (pet == PetType.FESTIVE_REINDEER) return pet.abilityCooldownSeconds
        val mutation = mutationOverride ?: state.petMutationOf(pet)
        return if (mutation == PetMutation.FRENETICA) {
            pet.abilityCooldownSeconds * (1f - FRENETICA_COOLDOWN_REDUCTION)
        } else {
            pet.abilityCooldownSeconds
        }
    }

    /**
     * Eficiencia de progreso offline (ESPECTRAL suma +10% aditivo una sola vez, no acumulable).
     */
    fun effectiveOfflineEfficiency(state: GameState): Float =
        1f + if (state.hasEquippedMutation(PetMutation.ESPECTRAL)) ESPECTRAL_OFFLINE_BONUS else 0f

    /**
     * Duración de incubación efectiva (CELESTIAL reduce 10% una sola vez, no acumulable).
     */
    fun effectiveEggHatchDurationSeconds(state: GameState, eggType: EggType): Float {
        val factor = if (state.hasEquippedMutation(PetMutation.CELESTIAL)) {
            1f - CELESTIAL_HATCH_REDUCTION
        } else {
            1f
        }
        return eggType.hatchDurationSeconds.toFloat() * factor
    }

    fun createNewGame(
        nowEpochMs: Long = System.currentTimeMillis(),
        random: Random = Random.Default
    ): GameState {
        return GameState(
            shopSlots = generateShopStock(guaranteeStarterCommons = true, random = random),
            sprinklerShopSlots = generateSprinklerShopStock(random = random),
            shopResetRemainingSeconds = SHOP_RESET_DURATION_SECONDS,
            dailyMissions = generateDailyMissions(random),
            dailyBonusChestClaimed = false,
            dailyMissionsResetRemainingSeconds = DAILY_MISSIONS_RESET_SECONDS,
            christmasTickets = FREE_DAILY_CHRISTMAS_TICKETS,
            christmasTicketsResetRemainingSeconds = CHRISTMAS_TICKETS_RESET_SECONDS,
            reindeerSolesEarnedToday = 0,
            reindeerDailyCapResetRemainingSeconds = REINDEER_DAILY_CAP_RESET_SECONDS,
            weather = WeatherState(
                type = WeatherType.SUNNY,
                remainingSeconds = randomDuration(SUNNY_MIN_SECONDS, SUNNY_MAX_SECONDS, random)
            ),
            lastSavedEpochMs = nowEpochMs
        )
    }

    /**
     * Genera el stock rotativo de los 10 cultivos normales (excluye semillas exclusivas de eventos):
     * Común (95%, Zanahoria siempre disponible), Rara (50%), Épica (20%), Mítica (5%, 1-2 uds).
     */
    fun generateShopStock(
        guaranteeStarterCommons: Boolean = false,
        random: Random = Random.Default
    ): List<ShopSlotState> {
        return SeedCatalog.normalShopSeeds.map { seed ->
            val guaranteed = seed.alwaysInStock ||
                (guaranteeStarterCommons && (seed.rarity == CropRarity.COMMON || seed.id == "tomate"))
            val appears = guaranteed || random.nextDouble() <= seed.rarity.shopAppearChance
            val stock = if (appears) {
                random.nextInt(seed.shopMinStock, seed.shopMaxStock + 1)
            } else {
                0
            }
            ShopSlotState(
                seedId = seed.id,
                stock = stock,
                maxStock = seed.shopMaxStock
            )
        }
    }

    fun generateSprinklerShopStock(random: Random = Random.Default): List<SprinklerShopSlot> {
        return SprinklerType.entries.map { type ->
            SprinklerShopSlot(
                type = type,
                stock = random.nextInt(type.shopMinStock, type.shopMaxStock + 1),
                maxStock = type.shopMaxStock
            )
        }
    }

    /**
     * Regla anti-abuso de aspersores: solo aplica el aspersor de mayor nivel en área 3x3.
     */
    fun bestSprinklerForTile(tile: TileState, tiles: List<TileState>): SprinklerType? {
        var best: SprinklerType? = null
        for (other in tiles) {
            val type = other.sprinklerType ?: continue
            if (!other.hasSprinkler) continue
            if (abs(other.row - tile.row) <= 1 && abs(other.col - tile.col) <= 1) {
                if (best == null || type.tier > best.tier) {
                    best = type
                }
            }
        }
        return best
    }

    /**
     * Bucle principal: avanza clima, crecimiento de cultivos, aspersores,
     * habilidades periódicas de las mascotas equipadas y reinicio de tienda.
     */
    fun tick(
        state: GameState,
        deltaSeconds: Float,
        nowEpochMs: Long = System.currentTimeMillis(),
        random: Random = Random.Default,
        dailyTimerDeltaSeconds: Float? = null
    ): GameState {
        if (deltaSeconds <= 0f) return state
        val safeDelta = deltaSeconds.coerceAtMost(MAX_OFFLINE_SECONDS)
        val safeDailyDelta = (dailyTimerDeltaSeconds ?: safeDelta).coerceIn(0f, MAX_OFFLINE_SECONDS)

        // 1. Ciclo climático con anti-repetición
        val weatherBefore = state.weather.type
        val nextWeather = advanceWeather(state.weather, safeDelta, random)
        val weatherChangedBanner = if (nextWeather.type != weatherBefore) {
            if (nextWeather.type.isSpecialEvent) {
                "🌦️ ¡Evento climático: ${nextWeather.type.displayName}! (${nextWeather.type.shortBonusLabel})"
            } else {
                "☀️ El clima volvió a Soleado."
            }
        } else {
            null
        }

        // 2. Crecimiento de cultivos + duración de aspersores (ALFA suma +5% aditivo a pasivas de OTRAS mascotas)
        val dogAlpha = state.alphaBonusFor(PetType.FARM_DOG).toFloat()
        val beeAlpha = state.alphaBonusFor(PetType.QUEEN_BEE).toFloat()
        val pigAlpha = state.alphaBonusFor(PetType.FORAGER_PIG)
        val catAlpha = state.alphaBonusFor(PetType.LUCKY_CAT)
        val reindeerAlpha = state.alphaBonusFor(PetType.FESTIVE_REINDEER)

        val dogSpeedFactor = if (state.hasDogEquipped) 1f + DOG_SPEED_BONUS + dogAlpha else 1f
        val weatherSpeedFactor = state.weather.type.growthMultiplier
        val sourceTiles = state.tiles

        var nextTiles = sourceTiles.map { tile ->
            when {
                tile.hasSprinkler -> {
                    val rem = tile.sprinklerRemainingSeconds - safeDelta
                    if (rem <= 0f) {
                        tile.copy(sprinklerType = null, sprinklerRemainingSeconds = 0f)
                    } else {
                        tile.copy(sprinklerRemainingSeconds = rem)
                    }
                }
                tile.seedId != null -> {
                    val def = SeedCatalog.getById(tile.seedId)
                    val bestSprinkler = bestSprinklerForTile(tile, sourceTiles)
                    val sprinklerFactor = 1f + (bestSprinkler?.speedBonus ?: 0f)
                    val beeFactor = if (state.hasBeeEquipped && def?.harvestType == HarvestType.MULTI_HARVEST) {
                        1f + BEE_MULTI_HARVEST_SPEED_BONUS + beeAlpha
                    } else {
                        1f
                    }
                    val winterFactor = if (
                        def?.winterWeatherSpeedBonus == true &&
                        (state.weather.type == WeatherType.SNOW || state.weather.type == WeatherType.METEOR_SHOWER)
                    ) {
                        WINTER_PINE_SPEED_MULTIPLIER
                    } else {
                        1f
                    }
                    val reindeerSpeedFactor = if (state.hasReindeerEquipped && def?.isChristmasCrop == true) {
                        1f + REINDEER_CHRISTMAS_SPEED_BONUS + reindeerAlpha.toFloat()
                    } else {
                        1f
                    }

                    if (tile.isMature) {
                        if (tile.rolledWeightKg == null) {
                            rollMaturityTraits(
                                tile = tile,
                                seedId = tile.seedId,
                                weather = state.weather.type,
                                bestSprinkler = bestSprinkler,
                                hasPig = state.hasPigEquipped,
                                hasCat = state.hasCatEquipped,
                                hasReindeer = state.hasReindeerEquipped,
                                pigAlphaBonus = pigAlpha,
                                catAlphaBonus = catAlpha,
                                reindeerAlphaBonus = reindeerAlpha,
                                random = random
                            )
                        } else {
                            tile
                        }
                    } else {
                        val waterFactor = if (tile.isWatered) WATERED_SPEED_MULTIPLIER else 1.0f
                        val effectiveDelta = safeDelta * weatherSpeedFactor * waterFactor *
                            sprinklerFactor * dogSpeedFactor * beeFactor * winterFactor * reindeerSpeedFactor
                        val target = tile.targetSeconds()
                        val nextElapsed = (tile.elapsedSeconds + effectiveDelta).coerceAtMost(target)
                        val grown = tile.copy(elapsedSeconds = nextElapsed)
                        if (grown.isMature) {
                            rollMaturityTraits(
                                tile = grown,
                                seedId = tile.seedId,
                                weather = state.weather.type,
                                bestSprinkler = bestSprinkler,
                                hasPig = state.hasPigEquipped,
                                hasCat = state.hasCatEquipped,
                                hasReindeer = state.hasReindeerEquipped,
                                pigAlphaBonus = pigAlpha,
                                catAlphaBonus = catAlpha,
                                reindeerAlphaBonus = reindeerAlpha,
                                random = random
                            )
                        } else {
                            grown
                        }
                    }
                }
                else -> tile
            }
        }

        // 3. Exposición climática periódica durante eventos especiales
        var finalWeather = nextWeather
        if (nextWeather.type.isSpecialEvent) {
            var acc = nextWeather.exposureTimerSeconds + safeDelta
            if (acc >= WEATHER_EXPOSURE_INTERVAL_SECONDS) {
                val pulses = floor((acc / WEATHER_EXPOSURE_INTERVAL_SECONDS).toDouble())
                    .toInt().coerceAtMost(6)
                acc -= pulses * WEATHER_EXPOSURE_INTERVAL_SECONDS
                repeat(pulses) {
                    nextTiles = applyWeatherExposurePulse(
                        tiles = nextTiles,
                        weather = nextWeather.type,
                        hasCat = state.hasCatEquipped,
                        catAlphaBonus = catAlpha,
                        random = random
                    )
                }
            }
            finalWeather = nextWeather.copy(exposureTimerSeconds = acc)
        } else if (nextWeather.exposureTimerSeconds != 0f) {
            finalWeather = nextWeather.copy(exposureTimerSeconds = 0f)
        }

        // 4. Habilidades periódicas visibles de las mascotas equipadas
        val nextCooldowns = state.petCooldowns.toMutableMap()
        val nextSeedBag = state.seedBag.toMutableMap()
        val nextPickups = state.goldenEggPickups.toMutableList()
        var nextSurpriseGift = state.activeSurpriseGift?.let { gift ->
            val rem = gift.remainingSeconds - safeDelta
            if (rem <= 0f) null else gift.copy(remainingSeconds = rem)
        }
        var nextEntityId = state.nextEntityId
        var activePopups = state.popups.filter { nowEpochMs - it.createdAtMs < POPUP_LIFETIME_MS }
        var petBanner: String? = null

        for (pet in state.equippedPets) {
            val maxCooldown = effectiveAbilityCooldown(state, pet)
            val currentRem = (nextCooldowns[pet] ?: maxCooldown).coerceAtMost(maxCooldown)
            val remaining = currentRem - safeDelta
            if (remaining <= 0f) {
                nextCooldowns[pet] = maxCooldown
                val isLucky = state.petMutationOf(pet) == PetMutation.AFORTUNADA
                val luckyDouble = isLucky && pet != PetType.FESTIVE_REINDEER &&
                    random.nextDouble() < AFORTUNADA_DOUBLE_CHANCE
                when (pet) {
                    PetType.FARM_DOG -> {
                        val growing = nextTiles.filter { it.seedId != null && !it.isMature }.map { it.index }
                        if (growing.isNotEmpty()) {
                            val idx = growing[random.nextInt(growing.size)]
                            val targetTile = nextTiles[idx]
                            val boostSec = DOG_ABILITY_BOOST_SECONDS * if (luckyDouble) 2f else 1f
                            val boosted = (targetTile.elapsedSeconds + boostSec)
                                .coerceAtMost(targetTile.targetSeconds())
                            val bestSp = bestSprinklerForTile(targetTile, nextTiles)
                            val updatedTile = targetTile.copy(elapsedSeconds = boosted).let { t ->
                                if (t.isMature && t.seedId != null) {
                                    rollMaturityTraits(
                                        t, t.seedId, finalWeather.type, bestSp,
                                        state.hasPigEquipped, state.hasCatEquipped, state.hasReindeerEquipped,
                                        pigAlpha, catAlpha, reindeerAlpha, random
                                    )
                                } else t
                            }
                            nextTiles = nextTiles.toMutableList().also { it[idx] = updatedTile }
                            activePopups = (activePopups + FloatingPopup(
                                id = nextEntityId++,
                                tileIndex = idx,
                                coinsText = "🐶 Perrito +${boostSec.roundToInt()}s",
                                detailText = if (luckyDouble) "🍀 ¡Afortunada ×2!" else "¡Crecimiento adelantado!",
                                isMutated = luckyDouble,
                                createdAtMs = nowEpochMs
                            )).takeLast(8)
                        }
                    }

                    PetType.LAYING_HEN -> {
                        if (nextPickups.size < MAX_GOLDEN_EGG_PICKUPS) {
                            val usedSlots = nextPickups.map { it.slotIndex }.toSet()
                            val freeSlot = (0 until MAX_GOLDEN_EGG_PICKUPS).firstOrNull { it !in usedSlots } ?: 0
                            val baseReward = 45 + state.level * 20
                            val reward = if (luckyDouble) baseReward * 2 else baseReward
                            nextPickups.add(
                                GoldenEggPickup(
                                    id = nextEntityId++,
                                    coinsReward = reward,
                                    slotIndex = freeSlot
                                )
                            )
                            petBanner = if (luckyDouble) {
                                "🍀🐔 ¡Gallina Afortunada ×2 puso un Huevo Dorado (+$reward Coins)!"
                            } else {
                                "🐔 ¡Tu Gallina puso un Huevo Dorado tocable (+$reward Coins)!"
                            }
                        }
                    }

                    PetType.FORAGER_PIG -> {
                        val commonPool = SeedCatalog.normalShopSeeds.filter { it.rarity == CropRarity.COMMON }
                        val rarePool = SeedCatalog.normalShopSeeds.filter { it.rarity == CropRarity.RARE }
                        val chosenPool = if (random.nextDouble() < 0.65 || rarePool.isEmpty()) commonPool else rarePool
                        if (chosenPool.isNotEmpty()) {
                            val picked = chosenPool[random.nextInt(chosenPool.size)]
                            val qty = if (luckyDouble) 2 else 1
                            nextSeedBag[picked.id] = (nextSeedBag[picked.id] ?: 0) + qty
                            petBanner = if (luckyDouble) {
                                "🍀🐷 ¡Cerdito Afortunado ×2 desenterró ${qty}× semillas de ${picked.name} gratis!"
                            } else {
                                "🐷 ¡Cerdito desenterró 1× semilla de ${picked.name} gratis!"
                            }
                            val anchorIdx = nextTiles.firstOrNull { it.seedId != null }?.index ?: 0
                            activePopups = (activePopups + FloatingPopup(
                                id = nextEntityId++,
                                tileIndex = anchorIdx,
                                coinsText = "🐷 +$qty ${picked.name}",
                                detailText = if (luckyDouble) "🍀 ¡Afortunada ×2!" else "¡Semilla gratis!",
                                isMutated = luckyDouble,
                                createdAtMs = nowEpochMs
                            )).takeLast(8)
                        }
                    }

                    PetType.QUEEN_BEE -> {
                        val targets = nextTiles.filter { it.seedId != null && !it.isPollinated }.map { it.index }.toMutableList()
                        val picks = if (luckyDouble) 2 else 1
                        var applied = 0
                        while (targets.isNotEmpty() && applied < picks) {
                            val pickPos = random.nextInt(targets.size)
                            val idx = targets.removeAt(pickPos)
                            nextTiles = nextTiles.toMutableList().also {
                                it[idx] = it[idx].copy(isPollinated = true)
                            }
                            activePopups = (activePopups + FloatingPopup(
                                id = nextEntityId++,
                                tileIndex = idx,
                                coinsText = "🐝 Polinizada ×2",
                                detailText = if (luckyDouble) "🍀 ¡Abeja Afortunada!" else "¡Siguiente fruto doble!",
                                isMutated = true,
                                createdAtMs = nowEpochMs
                            )).takeLast(8)
                            applied++
                        }
                    }

                    PetType.LUCKY_CAT -> {
                        val candidates = nextTiles.filter {
                            it.seedId != null && CropMutation.GOLDEN !in it.mutations &&
                                it.mutations.size < CropMutation.MAX_MUTATIONS_PER_CROP
                        }.map { it.index }.toMutableList()
                        val attempts = if (luckyDouble) 2 else 1
                        var tried = 0
                        while (candidates.isNotEmpty() && tried < attempts) {
                            val idx = candidates.removeAt(random.nextInt(candidates.size))
                            val blessed = random.nextDouble() < CAT_GOLDEN_BLESS_CHANCE
                            if (blessed) {
                                val t = nextTiles[idx]
                                val updatedMuts = CropMutation.applyMutation(t.mutations, CropMutation.GOLDEN)
                                nextTiles = nextTiles.toMutableList().also {
                                    it[idx] = t.copy(mutations = updatedMuts)
                                }
                                activePopups = (activePopups + FloatingPopup(
                                    id = nextEntityId++,
                                    tileIndex = idx,
                                    coinsText = "🐱 ¡DORADO x5!",
                                    detailText = if (luckyDouble) "🍀 Gato Afortunado ×2" else "Bendición del Gato",
                                    isMutated = true,
                                    createdAtMs = nowEpochMs
                                )).takeLast(8)
                            } else if (tried == 0) {
                                activePopups = (activePopups + FloatingPopup(
                                    id = nextEntityId++,
                                    tileIndex = idx,
                                    coinsText = "🐱 Suerte +${((CAT_MUTATION_BONUS + catAlpha) * 100).roundToInt()}%",
                                    detailText = "El Gato bendice la parcela",
                                    createdAtMs = nowEpochMs
                                )).takeLast(8)
                            }
                            tried++
                        }
                    }

                    PetType.FESTIVE_REINDEER -> {
                        // Máximo 1 Regalo Sorpresa activo a la vez; desaparece tras 45s si no se toca
                        // Protección de Soles: el ritmo y probabilidad de Soles jamás se ven alterados por mutaciones.
                        if (nextSurpriseGift == null) {
                            nextSurpriseGift = SurpriseGiftPickup(
                                id = nextEntityId++,
                                remainingSeconds = REINDEER_GIFT_DURATION_SECONDS
                            )
                            petBanner = "🦌 ¡Tu Reno Festivo dejó un Regalo Sorpresa en la parcela (45s)!"
                        }
                    }

                    PetType.CRYSTAL_FOX -> {
                        val candidates = nextTiles.filter {
                            it.seedId != null && CropMutation.RAINBOW !in it.mutations &&
                                it.mutations.size < CropMutation.MAX_MUTATIONS_PER_CROP
                        }.map { it.index }.toMutableList()
                        val attempts = if (luckyDouble) 2 else 1
                        var tried = 0
                        while (candidates.isNotEmpty() && tried < attempts) {
                            val idx = candidates.removeAt(random.nextInt(candidates.size))
                            val blessed = random.nextDouble() < FOX_RAINBOW_BLESS_CHANCE
                            if (blessed) {
                                val t = nextTiles[idx]
                                val updatedMuts = CropMutation.applyMutation(t.mutations, CropMutation.RAINBOW)
                                nextTiles = nextTiles.toMutableList().also {
                                    it[idx] = t.copy(mutations = updatedMuts)
                                }
                                activePopups = (activePopups + FloatingPopup(
                                    id = nextEntityId++,
                                    tileIndex = idx,
                                    coinsText = "🦊 ¡ARCOÍRIS x15!",
                                    detailText = if (luckyDouble) "🍀 Zorro Afortunado ×2" else "Zorro de Cristal",
                                    isMutated = true,
                                    createdAtMs = nowEpochMs
                                )).takeLast(8)
                            }
                            tried++
                        }
                    }
                }
            } else {
                nextCooldowns[pet] = remaining
            }
        }

        // 5. Avanzar temporizadores de la incubadora de huevos con el delta seguro
        var eggJustFinished = false
        val nextIncubatorEggs = state.incubatorEggs.map { egg ->
            if (egg.isReady) {
                egg
            } else {
                val nextRem = (egg.remainingSeconds - safeDelta).coerceAtLeast(0f)
                if (nextRem <= 0f) eggJustFinished = true
                egg.copy(remainingSeconds = nextRem)
            }
        }

        // 6. Reinicio de tienda de semillas y aspersores cada 5 minutos
        var remainingShop = state.shopResetRemainingSeconds - safeDelta
        var nextShopSlots = state.shopSlots
        var nextSprinklerSlots = state.sprinklerShopSlots
        var shopRotated = false
        if (remainingShop <= 0f) {
            val cycles = floor((-remainingShop / SHOP_RESET_DURATION_SECONDS).toDouble()).toInt() + 1
            remainingShop += cycles * SHOP_RESET_DURATION_SECONDS
            nextShopSlots = generateShopStock(guaranteeStarterCommons = false, random = random)
            nextSprinklerSlots = generateSprinklerShopStock(random = random)
            shopRotated = true
        }

        // 7. Reinicio anti-trampas de Misiones Diarias cada 24h (siempre con tiempo real, sin boost ESPECTRAL)
        var remainingDaily = state.dailyMissionsResetRemainingSeconds - safeDailyDelta
        var nextMissions = state.dailyMissions
        var nextBonusClaimed = state.dailyBonusChestClaimed
        var dailyReset = false
        if (remainingDaily <= 0f || nextMissions.isEmpty()) {
            if (remainingDaily <= 0f) {
                val cycles = floor((-remainingDaily / DAILY_MISSIONS_RESET_SECONDS).toDouble()).toInt() + 1
                remainingDaily += cycles * DAILY_MISSIONS_RESET_SECONDS
                dailyReset = true
            }
            nextMissions = generateDailyMissions(random)
            nextBonusClaimed = false
        }

        // 8. Reinicio anti-trampas de Boletos Navideños gratis (3 cada 24h con tiempo real)
        var remainingTicketsReset = state.christmasTicketsResetRemainingSeconds - safeDailyDelta
        var nextChristmasTickets = state.christmasTickets
        var christmasTicketsRefilled = false
        if (remainingTicketsReset <= 0f) {
            val cycles = floor((-remainingTicketsReset / CHRISTMAS_TICKETS_RESET_SECONDS).toDouble()).toInt() + 1
            remainingTicketsReset += cycles * CHRISTMAS_TICKETS_RESET_SECONDS
            nextChristmasTickets = (nextChristmasTickets + cycles * FREE_DAILY_CHRISTMAS_TICKETS)
                .coerceAtMost(MAX_CHRISTMAS_TICKETS)
            christmasTicketsRefilled = true
        }

        // 9. Reinicio anti-trampas del tope diario de Soles del Reno Festivo (5 Soles/24h con tiempo real)
        var remainingReindeerCap = state.reindeerDailyCapResetRemainingSeconds - safeDailyDelta
        var nextReindeerSolesToday = state.reindeerSolesEarnedToday
        if (remainingReindeerCap <= 0f) {
            val cycles = floor((-remainingReindeerCap / REINDEER_DAILY_CAP_RESET_SECONDS).toDouble()).toInt() + 1
            remainingReindeerCap += cycles * REINDEER_DAILY_CAP_RESET_SECONDS
            nextReindeerSolesToday = 0
        }

        // 10. Recarga anti-trampas de Pesca en el Estanque (5 lanzamientos cada 30 min con tiempo real)
        var nextFishingCasts = state.fishingCastsRemaining.coerceIn(0, FISHING_MAX_CASTS)
        var nextFishingReset = state.fishingResetRemainingSeconds
        if (nextFishingCasts < FISHING_MAX_CASTS) {
            nextFishingReset -= safeDailyDelta
            if (nextFishingReset <= 0f) {
                nextFishingCasts = FISHING_MAX_CASTS
                nextFishingReset = FISHING_RESET_SECONDS
            }
        } else {
            nextFishingReset = FISHING_RESET_SECONDS
        }

        // 11. Recarga anti-trampas de Memorama de Semillas (3 partidas cada 60 min con tiempo real)
        var nextMemoryPlays = state.memoryPlaysRemaining.coerceIn(0, MEMORY_MAX_PLAYS)
        var nextMemoryReset = state.memoryResetRemainingSeconds
        if (nextMemoryPlays < MEMORY_MAX_PLAYS) {
            nextMemoryReset -= safeDailyDelta
            if (nextMemoryReset <= 0f) {
                nextMemoryPlays = MEMORY_MAX_PLAYS
                nextMemoryReset = MEMORY_RESET_SECONDS
            }
        } else {
            nextMemoryReset = MEMORY_RESET_SECONDS
        }

        val banner = when {
            weatherChangedBanner != null -> weatherChangedBanner
            christmasTicketsRefilled -> "🎄 ¡Recibiste $FREE_DAILY_CHRISTMAS_TICKETS Boletos Navideños gratis en la Feria!"
            dailyReset -> "📜 ¡Se renovaron tus Misiones Diarias!"
            eggJustFinished -> "🥚 ¡Un huevo de tu incubadora está listo para eclosionar!"
            petBanner != null -> petBanner
            shopRotated -> "¡Se renovó el stock de semillas y aspersores!"
            else -> state.statusBanner
        }

        return state.copy(
            tiles = nextTiles,
            seedBag = nextSeedBag,
            shopSlots = nextShopSlots,
            sprinklerShopSlots = nextSprinklerSlots,
            shopResetRemainingSeconds = remainingShop,
            weather = finalWeather,
            incubatorEggs = nextIncubatorEggs,
            petCooldowns = nextCooldowns,
            goldenEggPickups = nextPickups,
            activeSurpriseGift = nextSurpriseGift,
            reindeerSolesEarnedToday = nextReindeerSolesToday,
            reindeerDailyCapResetRemainingSeconds = remainingReindeerCap,
            dailyMissions = nextMissions,
            dailyBonusChestClaimed = nextBonusClaimed,
            dailyMissionsResetRemainingSeconds = remainingDaily,
            christmasTickets = nextChristmasTickets,
            christmasTicketsResetRemainingSeconds = remainingTicketsReset,
            fishingCastsRemaining = nextFishingCasts,
            fishingResetRemainingSeconds = nextFishingReset,
            memoryPlaysRemaining = nextMemoryPlays,
            memoryResetRemainingSeconds = nextMemoryReset,
            nextEntityId = nextEntityId,
            popups = activePopups,
            statusBanner = banner,
            lastSavedEpochMs = nowEpochMs
        )
    }

    // =========================================================================
    // FERIA NAVIDEÑA: BOLETOS, TIENDA NAVIDEÑA (COINS), MINIJUEGOS Y REGALO DEL RENO
    // =========================================================================

    fun buyChristmasShopSeed(state: GameState, seedId: String, quantity: Int = 1): GameState {
        if (quantity <= 0) return state
        val def = SeedCatalog.getById(seedId) ?: return state
        if (!def.isChristmasShopSeed) return state

        val totalCost = def.seedPriceCoins.toLong() * quantity
        if (state.coins < totalCost) {
            return state.copy(
                statusBanner = "Necesitas $totalCost Coins para comprar ${def.name}."
            )
        }
        val nextBag = state.seedBag.toMutableMap()
        nextBag[seedId] = (nextBag[seedId] ?: 0) + quantity
        return state.copy(
            coins = state.coins - totalCost,
            seedBag = nextBag,
            selectedSeedId = state.selectedSeedId ?: seedId,
            statusBanner = "🎄 Compraste ${quantity}× ${def.name} en la Tienda Navideña (-$totalCost Coins)."
        )
    }

    /**
     * Recolecta el Regalo Sorpresa tocable dejado por el Reno Festivo:
     * - 96%: Coins extra moderadas escaladas al nivel del jugador.
     * - 4%: +1 Sol (con texto flotante especial), limitado a máximo 5 Soles diarios (SafeTimeManager).
     * - Al alcanzar el tope de 5 Soles/día, todos los regalos restantes del día otorgan Coins.
     */
    fun collectSurpriseGift(
        state: GameState,
        nowEpochMs: Long = System.currentTimeMillis(),
        random: Random = Random.Default
    ): GameState {
        if (state.activeSurpriseGift == null) return state

        val underDailyCap = state.reindeerSolesEarnedToday < REINDEER_DAILY_SOLES_CAP
        val wonSol = underDailyCap && random.nextDouble() < REINDEER_GIFT_SOL_CHANCE
        val anchorIdx = state.tiles.firstOrNull { it.seedId != null }?.index ?: 0
        val nextId = state.nextEntityId + 1

        return if (wonSol) {
            val newDailyCount = state.reindeerSolesEarnedToday + 1
            val popup = FloatingPopup(
                id = state.nextEntityId,
                tileIndex = anchorIdx,
                coinsText = "🎁✨ ¡SUERTE! +1 SOL",
                detailText = "Reno Festivo ($newDailyCount/$REINDEER_DAILY_SOLES_CAP hoy)",
                solesGained = 1,
                isMutated = true,
                createdAtMs = nowEpochMs
            )
            state.copy(
                soles = state.soles + 1,
                activeSurpriseGift = null,
                reindeerSolesEarnedToday = newDailyCount,
                nextEntityId = nextId,
                popups = (state.popups + popup).takeLast(8),
                statusBanner = "🦌✨ ¡Qué suerte! El Regalo Sorpresa del Reno te dio +1 Sol ☀ ($newDailyCount/$REINDEER_DAILY_SOLES_CAP hoy)"
            )
        } else {
            val luckyCoinsDouble = state.petMutationOf(PetType.FESTIVE_REINDEER) == PetMutation.AFORTUNADA &&
                random.nextDouble() < AFORTUNADA_DOUBLE_CHANCE
            val coinsReward = state.reindeerGiftCoinsReward * if (luckyCoinsDouble) 2L else 1L
            val detail = when {
                luckyCoinsDouble -> "🍀 Reno Afortunado ×2 (Coins)"
                !underDailyCap -> "Reno Festivo (tope $REINDEER_DAILY_SOLES_CAP☀/día)"
                else -> "Regalo del Reno Festivo"
            }
            val popup = FloatingPopup(
                id = state.nextEntityId,
                tileIndex = anchorIdx,
                coinsText = if (luckyCoinsDouble) "🍀🎁 +$coinsReward Coins" else "🎁 +$coinsReward Coins",
                detailText = detail,
                isMutated = luckyCoinsDouble,
                createdAtMs = nowEpochMs
            )
            state.copy(
                coins = state.coins + coinsReward,
                activeSurpriseGift = null,
                nextEntityId = nextId,
                popups = (state.popups + popup).takeLast(8),
                statusBanner = if (luckyCoinsDouble) {
                    "🍀🎁 ¡Reno Afortunado ×2! Regalo Sorpresa duplicado: +$coinsReward Coins"
                } else {
                    "🎁 ¡Abriste el Regalo Sorpresa del Reno! +$coinsReward Coins"
                }
            )
        }
    }

    fun buyChristmasTicket(state: GameState): GameState {
        if (state.christmasTickets >= MAX_CHRISTMAS_TICKETS) {
            return state.copy(
                statusBanner = "Ya tienes el máximo de $MAX_CHRISTMAS_TICKETS Boletos Navideños."
            )
        }
        if (state.coins < EXTRA_CHRISTMAS_TICKET_COST_COINS) {
            return state.copy(
                statusBanner = "Necesitas $EXTRA_CHRISTMAS_TICKET_COST_COINS Coins para comprar un Boleto Navideño."
            )
        }
        return state.copy(
            coins = state.coins - EXTRA_CHRISTMAS_TICKET_COST_COINS,
            christmasTickets = state.christmasTickets + 1,
            statusBanner = "🎟️ ¡Compraste 1 Boleto Navideño! (-$EXTRA_CHRISTMAS_TICKET_COST_COINS Coins)"
        )
    }

    fun consumeChristmasTicket(state: GameState, gameType: ChristmasMinigameType): GameState {
        if (state.christmasTickets <= 0) {
            return state.copy(
                statusBanner = "Sin Boletos Navideños. Compra uno por $EXTRA_CHRISTMAS_TICKET_COST_COINS Coins o espera el reinicio diario."
            )
        }
        return state.copy(
            christmasTickets = state.christmasTickets - 1,
            lastMinigameOutcome = null,
            statusBanner = "🎄 Iniciando ${gameType.title} (-1 Boleto Navideño)."
        )
    }

    /**
     * Resuelve el final de un minijuego navideño:
     * - Si alcanza la meta -> otorga 1× semilla exclusiva Navideña (Flor de Nochebuena,
     *   Muérdago Dorado o Pino de Cristal) que nunca sale en la tienda normal.
     * - Si no la alcanza -> otorga un premio de consolación en Coins.
     */
    fun finishChristmasMinigame(
        state: GameState,
        gameType: ChristmasMinigameType,
        score: Int
    ): GameState {
        val safeScore = score.coerceAtLeast(0)
        val won = safeScore >= gameType.targetScore
        return if (won) {
            val seedDef = SeedCatalog.getById(gameType.rewardSeedId)
            val seedName = seedDef?.name ?: gameType.rewardSeedId
            val nextBag = state.seedBag.toMutableMap()
            nextBag[gameType.rewardSeedId] = (nextBag[gameType.rewardSeedId] ?: 0) + 1
            val msg = "🎄 ¡Ganaste en ${gameType.title}! Premio exclusivo: 1× $seedName"
            state.copy(
                seedBag = nextBag,
                selectedSeedId = state.selectedSeedId ?: gameType.rewardSeedId,
                lastMinigameOutcome = ChristmasMinigameOutcome(
                    gameType = gameType,
                    won = true,
                    score = safeScore,
                    rewardSeedId = gameType.rewardSeedId,
                    consolationCoins = 0L,
                    message = msg
                ),
                statusBanner = msg
            )
        } else {
            val consolation = state.christmasConsolationCoins
            val msg = "❄️ Buen intento en ${gameType.title} ($safeScore/${gameType.targetScore}). Consolación: +$consolation Coins"
            state.copy(
                coins = state.coins + consolation,
                lastMinigameOutcome = ChristmasMinigameOutcome(
                    gameType = gameType,
                    won = false,
                    score = safeScore,
                    rewardSeedId = null,
                    consolationCoins = consolation,
                    message = msg
                ),
                statusBanner = msg
            )
        }
    }

    fun clearMinigameOutcome(state: GameState): GameState =
        state.copy(lastMinigameOutcome = null)

    // =========================================================================
    // MINIJUEGOS DEL RANCHO: PESCA EN EL ESTANQUE Y MEMORAMA DE SEMILLAS
    // =========================================================================

    fun consumeFishingCast(state: GameState): GameState {
        if (state.fishingCastsRemaining <= 0) {
            return state.copy(
                statusBanner = "🎣 Sin lanzamientos. Se recargan 5 en ${formatTimer(state.fishingResetSecondsInt)}."
            )
        }
        val wasFull = state.fishingCastsRemaining >= FISHING_MAX_CASTS
        return state.copy(
            fishingCastsRemaining = state.fishingCastsRemaining - 1,
            fishingResetRemainingSeconds = if (wasFull) FISHING_RESET_SECONDS else state.fishingResetRemainingSeconds,
            lastFishingOutcome = null
        )
    }

    /**
     * Resuelve un lanzamiento en Pesca en el Estanque:
     * - Común: Monedas escaladas al nivel del granjero.
     * - Raro (Dorado): Monedas + Boleto de Feria (si hay espacio) o 1 semilla rara aleatoria.
     * - Cofre: Monedas + 1 Sol (probabilidad baja para proteger la economía).
     */
    fun finishFishingMiniGame(
        state: GameState,
        targetType: FishingTargetType,
        caught: Boolean,
        random: Random = Random.Default
    ): GameState {
        if (!caught) {
            val msg = "🌊 ¡Se escapó ${targetType.displayName}! Intenta mantenerlo en la zona verde."
            return state.copy(
                lastFishingOutcome = FishingOutcome(
                    targetType = targetType,
                    caught = false,
                    message = msg
                ),
                statusBanner = msg
            )
        }

        val rarePool = SeedCatalog.normalShopSeeds.filter { it.rarity == CropRarity.RARE }
        var coinsGained = 0L
        var solesGained = 0
        var ticketsGained = 0
        var bonusSeedId: String? = null
        val nextBag = state.seedBag.toMutableMap()

        when (targetType) {
            FishingTargetType.COMMON -> {
                coinsGained = 55L + state.level * 30L
            }
            FishingTargetType.GOLDEN -> {
                coinsGained = 85L + state.level * 42L
                val giveTicket = state.christmasTickets < MAX_CHRISTMAS_TICKETS && random.nextDouble() < 0.60
                if (giveTicket) {
                    ticketsGained = 1
                } else if (rarePool.isNotEmpty()) {
                    val picked = rarePool[random.nextInt(rarePool.size)]
                    bonusSeedId = picked.id
                    nextBag[picked.id] = (nextBag[picked.id] ?: 0) + 1
                }
            }
            FishingTargetType.CHEST -> {
                coinsGained = 110L + state.level * 50L
                solesGained = 1 // Estrictamente +1 Sol (protección económica)
            }
        }

        val seedName = bonusSeedId?.let { SeedCatalog.getById(it)?.name }
        val msg = buildString {
            append("🎣 ¡Atrapaste ${targetType.displayName}! +$coinsGained Coins")
            if (ticketsGained > 0) append(" • +$ticketsGained Boleto de Feria 🎟️")
            if (seedName != null) append(" • +1× $seedName 🌱")
            if (solesGained > 0) append(" • +$solesGained Sol ☀")
        }

        return state.copy(
            coins = state.coins + coinsGained,
            soles = state.soles + solesGained,
            christmasTickets = (state.christmasTickets + ticketsGained).coerceAtMost(MAX_CHRISTMAS_TICKETS),
            seedBag = nextBag,
            selectedSeedId = state.selectedSeedId ?: bonusSeedId,
            lastFishingOutcome = FishingOutcome(
                targetType = targetType,
                caught = true,
                coinsGained = coinsGained,
                solesGained = solesGained,
                ticketsGained = ticketsGained,
                bonusSeedId = bonusSeedId,
                message = msg
            ),
            statusBanner = msg
        )
    }

    fun clearFishingOutcome(state: GameState): GameState =
        state.copy(lastFishingOutcome = null)

    fun consumeMemoryPlay(state: GameState): GameState {
        if (state.memoryPlaysRemaining <= 0) {
            return state.copy(
                statusBanner = "🃏 Sin partidas de Memorama. Se recargan 3 en ${formatTimer(state.memoryResetSecondsInt)}."
            )
        }
        val wasFull = state.memoryPlaysRemaining >= MEMORY_MAX_PLAYS
        return state.copy(
            memoryPlaysRemaining = state.memoryPlaysRemaining - 1,
            memoryResetRemainingSeconds = if (wasFull) MEMORY_RESET_SECONDS else state.memoryResetRemainingSeconds,
            lastMemoryOutcome = null
        )
    }

    /**
     * Resuelve una partida de Memorama de Semillas:
     * - Victoria: Monedas moderadas + 1 Boleto de Feria (o 1 semilla aleatoria).
     * - Bono Perfecto (>15s restantes): +1 Sol adicional.
     * - Tiempo agotado: pequeña consolación en Coins.
     */
    fun finishMemoryMiniGame(
        state: GameState,
        won: Boolean,
        moves: Int,
        remainingSeconds: Int,
        random: Random = Random.Default
    ): GameState {
        val safeMoves = moves.coerceAtLeast(0)
        val safeRem = remainingSeconds.coerceIn(0, MEMORY_DURATION_SECONDS)

        if (!won) {
            val consolation = 25L + state.level * 10L
            val msg = "⏱️ ¡Se acabó el tiempo en Memorama! Consolación: +$consolation Coins"
            return state.copy(
                coins = state.coins + consolation,
                lastMemoryOutcome = MemoryOutcome(
                    won = false,
                    moves = safeMoves,
                    remainingSeconds = 0,
                    perfectBonus = false,
                    coinsGained = consolation,
                    message = msg
                ),
                statusBanner = msg
            )
        }

        val coinsGained = 80L + state.level * 35L
        val perfectBonus = safeRem > MEMORY_PERFECT_BONUS_THRESHOLD_SECONDS
        val solesGained = if (perfectBonus) 1 else 0

        var ticketsGained = 0
        var bonusSeedId: String? = null
        val nextBag = state.seedBag.toMutableMap()

        val giveTicket = state.christmasTickets < MAX_CHRISTMAS_TICKETS && random.nextDouble() < 0.65
        if (giveTicket) {
            ticketsGained = 1
        } else {
            val pool = SeedCatalog.normalShopSeeds.filter {
                it.rarity == CropRarity.COMMON || it.rarity == CropRarity.RARE
            }
            if (pool.isNotEmpty()) {
                val picked = pool[random.nextInt(pool.size)]
                bonusSeedId = picked.id
                nextBag[picked.id] = (nextBag[picked.id] ?: 0) + 1
            }
        }

        val seedName = bonusSeedId?.let { SeedCatalog.getById(it)?.name }
        val msg = buildString {
            append("🃏 ¡Memorama completado en $safeMoves movs! +$coinsGained Coins")
            if (ticketsGained > 0) append(" • +1 Boleto 🎟️")
            if (seedName != null) append(" • +1× $seedName 🌱")
            if (perfectBonus) append(" • ⭐ Bono Perfecto +1 Sol ☀")
        }

        return state.copy(
            coins = state.coins + coinsGained,
            soles = state.soles + solesGained,
            christmasTickets = (state.christmasTickets + ticketsGained).coerceAtMost(MAX_CHRISTMAS_TICKETS),
            seedBag = nextBag,
            selectedSeedId = state.selectedSeedId ?: bonusSeedId,
            lastMemoryOutcome = MemoryOutcome(
                won = true,
                moves = safeMoves,
                remainingSeconds = safeRem,
                perfectBonus = perfectBonus,
                coinsGained = coinsGained,
                solesGained = solesGained,
                ticketsGained = ticketsGained,
                bonusSeedId = bonusSeedId,
                message = msg
            ),
            statusBanner = msg
        )
    }

    fun clearMemoryOutcome(state: GameState): GameState =
        state.copy(lastMemoryOutcome = null)

    // =========================================================================
    // SISTEMA DE HUEVOS E INCUBADORA (CON SOLES Y DELTA SEGURO ANTI-TRAMPAS)
    // =========================================================================

    fun buyEggForIncubator(
        state: GameState,
        eggType: EggType
    ): GameState {
        if (state.incubatorEggs.size >= state.incubatorSlotsUnlocked) {
            return state.copy(
                statusBanner = "Incubadora llena (${state.incubatorEggs.size}/${state.incubatorSlotsUnlocked}). Desbloquea la 2.ª ranura o espera a que eclosione."
            )
        }
        if (state.soles < eggType.costSoles) {
            return state.copy(
                statusBanner = "Necesitas ${eggType.costSoles} Soles para comprar ${eggType.displayName}."
            )
        }

        val durationSec = effectiveEggHatchDurationSeconds(state, eggType)
        val hasCelestial = state.hasEquippedMutation(PetMutation.CELESTIAL)
        val egg = IncubatorEgg(
            id = state.nextEntityId,
            eggType = eggType,
            remainingSeconds = durationSec,
            totalDurationSeconds = durationSec
        )
        val timerLabel = formatTimer(durationSec.roundToInt())
        return state.copy(
            soles = state.soles - eggType.costSoles,
            incubatorEggs = state.incubatorEggs + egg,
            dailyMissions = advanceMissions(state.dailyMissions, MissionType.INCUBATE_EGGS, 1),
            nextEntityId = state.nextEntityId + 1,
            lastHatchOutcome = null,
            statusBanner = if (hasCelestial) {
                "🥚 ${eggType.displayName} puesto a incubar ($timerLabel • ✨ Celestial -10%)."
            } else {
                "🥚 ${eggType.displayName} puesto a incubar ($timerLabel)."
            }
        )
    }

    // =========================================================================
    // MISIONES DIARIAS (1 FÁCIL, 1 MEDIA, 1 DIFÍCIL + COFRE BONUS) Y EXPANSIONES
    // =========================================================================

    fun generateDailyMissions(random: Random = Random.Default): List<DailyMission> {
        data class Template(val type: MissionType, val target: Int, val text: String)

        val easyPool = listOf(
            Template(MissionType.HARVEST_CROPS, 8, "Cosecha 8 cultivos"),
            Template(MissionType.EARN_COINS_SELLING, 250, "Gana 250 Coins vendiendo"),
            Template(MissionType.PLACE_SPRINKLERS, 1, "Coloca 1 aspersor"),
            Template(MissionType.INCUBATE_EGGS, 1, "Incuba 1 huevo")
        )
        val mediumPool = listOf(
            Template(MissionType.HARVEST_CROPS, 18, "Cosecha 18 cultivos"),
            Template(MissionType.MUTATED_HARVESTS, 3, "Consigue 3 frutos mutados"),
            Template(MissionType.EARN_COINS_SELLING, 800, "Gana 800 Coins vendiendo"),
            Template(MissionType.HARVEST_DURING_WEATHER, 5, "Cosecha 5 cultivos en un evento climático"),
            Template(MissionType.PLACE_SPRINKLERS, 2, "Coloca 2 aspersores")
        )
        val hardPool = listOf(
            Template(MissionType.MUTATED_HARVESTS, 7, "Consigue 7 frutos mutados"),
            Template(MissionType.EARN_COINS_SELLING, 2500, "Gana 2,500 Coins vendiendo"),
            Template(MissionType.HARVEST_DURING_WEATHER, 12, "Cosecha 12 cultivos en un evento climático"),
            Template(MissionType.HARVEST_CROPS, 35, "Cosecha 35 cultivos"),
            Template(MissionType.INCUBATE_EGGS, 2, "Incuba 2 huevos")
        )

        val usedTypes = mutableSetOf<MissionType>()
        fun pickUnique(pool: List<Template>, difficulty: MissionDifficulty, idx: Int): DailyMission {
            val candidates = pool.filter { it.type !in usedTypes }.ifEmpty { pool }
            val chosen = candidates[random.nextInt(candidates.size)]
            usedTypes.add(chosen.type)
            return DailyMission(
                id = "${difficulty.name.lowercase()}_${chosen.type.name.lowercase()}_$idx",
                difficulty = difficulty,
                type = chosen.type,
                description = chosen.text,
                targetCount = chosen.target,
                rewardSoles = difficulty.rewardSoles
            )
        }

        return listOf(
            pickUnique(easyPool, MissionDifficulty.EASY, 0),
            pickUnique(mediumPool, MissionDifficulty.MEDIUM, 1),
            pickUnique(hardPool, MissionDifficulty.HARD, 2)
        )
    }

    internal fun advanceMissions(
        missions: List<DailyMission>,
        type: MissionType,
        delta: Int
    ): List<DailyMission> {
        if (delta <= 0 || missions.isEmpty()) return missions
        return missions.map { m ->
            if (m.type == type && !m.isCompleted) {
                m.copy(progress = (m.progress + delta).coerceAtMost(m.targetCount))
            } else {
                m
            }
        }
    }

    fun claimDailyMission(state: GameState, missionId: String): GameState {
        val idx = state.dailyMissions.indexOfFirst { it.id == missionId }
        if (idx == -1) return state
        val mission = state.dailyMissions[idx]
        if (!mission.canClaim) return state

        val updatedMissions = state.dailyMissions.toMutableList()
        updatedMissions[idx] = mission.copy(claimed = true)

        return state.copy(
            soles = state.soles + mission.rewardSoles,
            dailyMissions = updatedMissions,
            statusBanner = "📜 ¡Misión reclamada! +${mission.rewardSoles} Soles ☀"
        )
    }

    fun claimDailyBonusChest(state: GameState): GameState {
        if (!state.canClaimBonusChest) {
            return state.copy(statusBanner = "Completa las 3 misiones diarias para abrir el Cofre Bonus.")
        }
        val bonusCoins = state.bonusChestCoinsReward
        return state.copy(
            soles = state.soles + DAILY_BONUS_CHEST_SOLES,
            coins = state.coins + bonusCoins,
            dailyBonusChestClaimed = true,
            statusBanner = "🎁 ¡Cofre Bonus abierto! +$DAILY_BONUS_CHEST_SOLES Soles ☀ y +$bonusCoins Coins"
        )
    }

    /**
     * Compra la siguiente expansión de terreno (6x4 -> 7x4 -> 7x5 -> 8x5 -> 8x6)
     * preservando todos los cultivos, mutaciones y aspersores en sus coordenadas (row, col).
     */
    fun buyFarmExpansion(state: GameState): GameState {
        val next = state.nextExpansionTier
            ?: return state.copy(statusBanner = "¡Tu granja ya alcanzó el tamaño máximo (8×6)!")

        if (state.level < next.requiredLevel) {
            return state.copy(statusBanner = "Requiere Nivel ${next.requiredLevel} para ${next.title}.")
        }
        if (state.coins < next.costCoins) {
            return state.copy(statusBanner = "Necesitas ${next.costCoins} Coins para ${next.title}.")
        }
        if (state.soles < next.costSoles) {
            return state.copy(statusBanner = "Necesitas ${next.costSoles} Soles para ${next.title}.")
        }

        val expandedTiles = MutableList(next.cols * next.rows) { idx ->
            TileState(index = idx, row = idx / next.cols, col = idx % next.cols)
        }
        for (oldTile in state.tiles) {
            if (oldTile.row < next.rows && oldTile.col < next.cols) {
                val newIdx = oldTile.row * next.cols + oldTile.col
                expandedTiles[newIdx] = oldTile.copy(index = newIdx)
            }
        }

        return state.copy(
            coins = state.coins - next.costCoins,
            soles = state.soles - next.costSoles,
            expansionLevel = next.expansionIndex,
            gridCols = next.cols,
            gridRows = next.rows,
            tiles = expandedTiles,
            statusBanner = "🌾 ¡Terreno expandido a ${next.cols}×${next.rows} (${next.tileCount} casillas)!"
        )
    }

    fun unlockSecondIncubatorSlot(state: GameState): GameState {
        if (state.incubatorSlotsUnlocked >= PetType.MAX_INCUBATOR_SLOTS) {
            return state.copy(statusBanner = "Ya tienes las 2 ranuras de incubadora desbloqueadas.")
        }
        val cost = PetType.SECOND_INCUBATOR_SLOT_COST_SOLES
        if (state.soles < cost) {
            return state.copy(statusBanner = "Necesitas $cost Soles para desbloquear la 2.ª ranura de incubadora.")
        }
        return state.copy(
            soles = state.soles - cost,
            incubatorSlotsUnlocked = PetType.MAX_INCUBATOR_SLOTS,
            statusBanner = "¡2.ª ranura de incubadora desbloqueada!"
        )
    }

    /**
     * Eclosiona un huevo listo de la incubadora.
     * Si la mascota ya se posee, reembolsa automáticamente el 40% de los Soles del huevo.
     */
    fun hatchIncubatorEgg(
        state: GameState,
        eggId: Long,
        random: Random = Random.Default
    ): GameState {
        val egg = state.incubatorEggs.firstOrNull { it.id == eggId } ?: return state
        if (!egg.isReady) {
            val rem = formatTimer(egg.remainingSecondsInt)
            return state.copy(statusBanner = "Aún incubando (${egg.eggType.displayName}): falta $rem.")
        }

        val rolledRarity = rollRarityForEgg(egg.eggType, random)
        val rolledPet = if (egg.eggType == EggType.CHRISTMAS_EGG) {
            if (rolledRarity == PetRarity.EPIC) {
                PetType.FESTIVE_REINDEER
            } else {
                val rarePool = PetType.regularByRarity(PetRarity.RARE)
                rarePool[random.nextInt(rarePool.size)]
            }
        } else {
            val pool = PetType.regularByRarity(rolledRarity).ifEmpty { PetType.byRarity(rolledRarity) }
            pool[random.nextInt(pool.size)]
        }

        val remainingEggs = state.incubatorEggs.filterNot { it.id == eggId }
        val isDuplicate = rolledPet in state.ownedPets

        return if (isDuplicate) {
            val refund = egg.eggType.duplicateRefundSoles
            val msg = "¡${rolledPet.displayName} repetida! Reembolso del 40%: +$refund Soles ☀"
            state.copy(
                soles = state.soles + refund,
                incubatorEggs = remainingEggs,
                lastHatchOutcome = HatchOutcome(
                    eggType = egg.eggType,
                    petType = rolledPet,
                    isDuplicate = true,
                    refundedSoles = refund,
                    message = msg,
                    mutation = PetMutation.NORMAL
                ),
                statusBanner = msg
            )
        } else {
            val rolledMutation = PetMutation.roll(random)
            val nextPetMutations = state.petMutations + (rolledPet to rolledMutation)
            val canAutoEquip = state.equippedPets.size < state.petEquipSlotsUnlocked &&
                (rolledPet.rarity != PetRarity.MYTHIC || state.equippedPets.none { it.rarity == PetRarity.MYTHIC })
            val nextEquipped = if (canAutoEquip) state.equippedPets + rolledPet else state.equippedPets
            val initialCooldown = effectiveAbilityCooldown(state, rolledPet, mutationOverride = rolledMutation)
            val nextCooldowns = if (canAutoEquip) {
                state.petCooldowns + (rolledPet to initialCooldown)
            } else {
                state.petCooldowns
            }
            val msg = if (rolledMutation != PetMutation.NORMAL) {
                "🎉 ¡Eclosionó ${rolledPet.displayName} (${rolledPet.rarity.displayName}) • ✨ ${rolledMutation.displayName}!"
            } else {
                "🎉 ¡Eclosionó ${rolledPet.displayName} (${rolledPet.rarity.displayName})!"
            }
            state.copy(
                incubatorEggs = remainingEggs,
                ownedPets = state.ownedPets + rolledPet,
                equippedPets = nextEquipped,
                petMutations = nextPetMutations,
                petCooldowns = nextCooldowns,
                lastHatchOutcome = HatchOutcome(
                    eggType = egg.eggType,
                    petType = rolledPet,
                    isDuplicate = false,
                    refundedSoles = 0,
                    message = msg,
                    mutation = rolledMutation
                ),
                statusBanner = msg
            )
        }
    }

    internal fun rollRarityForEgg(eggType: EggType, random: Random): PetRarity {
        val total = eggType.rarityWeights.values.sum()
        var roll = random.nextDouble() * total
        for ((rarity, weight) in eggType.rarityWeights) {
            roll -= weight
            if (roll <= 0.0) return rarity
        }
        return eggType.rarityWeights.keys.last()
    }

    fun unlockThirdPetEquipSlot(state: GameState): GameState {
        if (state.petEquipSlotsUnlocked >= PetType.MAX_EQUIP_SLOTS) {
            return state.copy(statusBanner = "Ya tienes los 3 espacios de mascotas desbloqueados.")
        }
        val cost = PetType.THIRD_EQUIP_SLOT_COST_SOLES
        if (state.soles < cost) {
            return state.copy(statusBanner = "Necesitas $cost Soles para desbloquear el 3.er espacio de mascotas.")
        }
        return state.copy(
            soles = state.soles - cost,
            petEquipSlotsUnlocked = PetType.MAX_EQUIP_SLOTS,
            statusBanner = "¡3.er espacio activo para mascotas desbloqueado!"
        )
    }

    /**
     * Equipa o desequipa una mascota poseída cumpliendo los límites estrictos:
     * - Sin duplicados.
     * - Tope según [GameState.petEquipSlotsUnlocked] (2 inicial, 3 desbloqueable).
     * - Máximo 1 mascota Mítica equipada a la vez.
     */
    fun toggleEquipPet(state: GameState, pet: PetType): GameState {
        if (pet !in state.ownedPets) {
            return state.copy(statusBanner = "Incuba huevos para obtener a ${pet.displayName}.")
        }
        if (pet in state.equippedPets) {
            return state.copy(
                equippedPets = state.equippedPets - pet,
                statusBanner = "${pet.displayName} descansa en la granja."
            )
        }
        if (state.equippedPets.size >= state.petEquipSlotsUnlocked) {
            return state.copy(
                statusBanner = "Límite alcanzado (${state.petEquipSlotsUnlocked} activas). Desequipa una o desbloquea el 3.er espacio."
            )
        }
        if (pet.rarity == PetRarity.MYTHIC &&
            state.equippedPets.count { it.rarity == PetRarity.MYTHIC } >= PetType.MAX_MYTHIC_EQUIPPED
        ) {
            return state.copy(
                statusBanner = "Solo se permite máximo 1 mascota Mítica equipada a la vez."
            )
        }

        val maxCooldown = effectiveAbilityCooldown(state, pet)
        val nextCooldowns = state.petCooldowns.toMutableMap()
        nextCooldowns[pet] = (nextCooldowns[pet] ?: maxCooldown).coerceAtMost(maxCooldown)
        return state.copy(
            equippedPets = state.equippedPets + pet,
            petCooldowns = nextCooldowns,
            statusBanner = "¡${pet.displayName} equipada y paseando junto a tus cultivos!"
        )
    }

    /**
     * Recolecta un Huevo Dorado tocable generado por la Gallina Ponadora.
     */
    fun collectGoldenEggPickup(state: GameState, pickupId: Long): GameState {
        val pickup = state.goldenEggPickups.firstOrNull { it.id == pickupId } ?: return state
        return state.copy(
            coins = state.coins + pickup.coinsReward,
            goldenEggPickups = state.goldenEggPickups.filterNot { it.id == pickupId },
            statusBanner = "🥚 ¡Huevo Dorado recogido! +${pickup.coinsReward} Coins"
        )
    }

    fun clearHatchOutcome(state: GameState): GameState = state.copy(lastHatchOutcome = null)

    // =========================================================================
    // CLIMA DINÁMICO Y PROGRESO OFFLINE SEGURO (INTEGRADO CON SafeTimeManager)
    // =========================================================================

    internal fun advanceWeather(
        current: WeatherState,
        deltaSeconds: Float,
        random: Random
    ): WeatherState {
        var type = current.type
        var remaining = current.remainingSeconds - deltaSeconds
        var lastSpecial = current.lastSpecialWeather
        var exposure = current.exposureTimerSeconds

        var guard = 0
        while (remaining <= 0f && guard < 120) {
            guard++
            if (type == WeatherType.SUNNY) {
                val nextEvent = pickNextSpecialWeather(lastSpecial, random)
                type = nextEvent
                lastSpecial = nextEvent
                remaining += randomDuration(EVENT_MIN_SECONDS, EVENT_MAX_SECONDS, random)
                exposure = 0f
            } else {
                type = WeatherType.SUNNY
                remaining += randomDuration(SUNNY_MIN_SECONDS, SUNNY_MAX_SECONDS, random)
                exposure = 0f
            }
        }

        return WeatherState(
            type = type,
            remainingSeconds = remaining.coerceAtLeast(1f),
            lastSpecialWeather = lastSpecial,
            exposureTimerSeconds = exposure
        )
    }

    fun pickNextSpecialWeather(
        lastSpecialWeather: WeatherType?,
        random: Random = Random.Default
    ): WeatherType {
        val candidates = WeatherType.specialEvents.filter { it != lastSpecialWeather }
        val totalWeight = candidates.sumOf { it.eventProbability }
        var roll = random.nextDouble() * totalWeight
        for (event in candidates) {
            roll -= event.eventProbability
            if (roll <= 0.0) return event
        }
        return candidates.last()
    }

    /**
     * Aplica progreso offline utilizando ÚNICAMENTE el resultado validado por [SafeTimeManager].
     * Avanza simultáneamente cultivos, aspersores, reinicio de tienda, clima e incubadora de huevos.
     * Si el reloj fue atrasado, ignora el tiempo offline (delta = 0) y muestra el aviso discreto.
     */
    fun applySafeOfflineProgress(
        savedState: GameState,
        timeDelta: SafeTimeDeltaResult,
        nowMonotonicMs: Long = System.currentTimeMillis(),
        random: Random = Random.Default
    ): GameState {
        val ensuredShop = if (
            savedState.shopSlots.size < SeedCatalog.normalShopSeeds.size ||
            savedState.shopSlots.any { SeedCatalog.getById(it.seedId)?.isExclusiveEventOnly == true }
        ) {
            generateShopStock(guaranteeStarterCommons = true, random = random)
        } else {
            savedState.shopSlots
        }
        val ensuredSprinklers = if (savedState.sprinklerShopSlots.isEmpty()) {
            generateSprinklerShopStock(random = random)
        } else {
            savedState.sprinklerShopSlots
        }
        val ensuredMissions = if (savedState.dailyMissions.isEmpty()) {
            generateDailyMissions(random)
        } else {
            savedState.dailyMissions
        }
        val base = savedState.copy(
            shopSlots = ensuredShop,
            sprinklerShopSlots = ensuredSprinklers,
            dailyMissions = ensuredMissions
        )

        if (timeDelta.clockTampered) {
            return base.copy(
                offlineSummary = null,
                statusBanner = timeDelta.warningMessage,
                lastSavedEpochMs = nowMonotonicMs
            )
        }

        val elapsedSeconds = timeDelta.deltaSeconds.coerceIn(0f, MAX_OFFLINE_SECONDS)
        if (elapsedSeconds <= 0f) {
            return base.copy(lastSavedEpochMs = nowMonotonicMs)
        }

        val matureBefore = base.tiles.count { it.isMature }
        val eggsReadyBefore = base.incubatorEggs.count { it.isReady }
        val rotationsPassed = if (elapsedSeconds >= base.shopResetRemainingSeconds) {
            val overflow = elapsedSeconds - base.shopResetRemainingSeconds
            1 + floor((overflow / SHOP_RESET_DURATION_SECONDS).toDouble()).toInt()
        } else {
            0
        }

        val offlineEfficiency = effectiveOfflineEfficiency(base)
        val effectiveOfflineDelta = (elapsedSeconds * offlineEfficiency).coerceAtMost(MAX_OFFLINE_SECONDS)
        val advanced = tick(
            state = base,
            deltaSeconds = effectiveOfflineDelta,
            nowEpochMs = nowMonotonicMs,
            random = random,
            dailyTimerDeltaSeconds = elapsedSeconds
        )
        val matureAfter = advanced.tiles.count { it.isMature }
        val eggsReadyAfter = advanced.incubatorEggs.count { it.isReady }
        val newlyMatured = (matureAfter - matureBefore).coerceAtLeast(0)
        val newlyReadyEggs = (eggsReadyAfter - eggsReadyBefore).coerceAtLeast(0)

        val summary = if (elapsedSeconds >= 10f) {
            OfflineProgressSummary(
                elapsedSeconds = elapsedSeconds.toLong(),
                cropsMatured = newlyMatured,
                shopRotationsPassed = rotationsPassed,
                eggsReadyToHatch = newlyReadyEggs
            )
        } else {
            null
        }

        return advanced.copy(
            offlineSummary = summary,
            statusBanner = null,
            lastSavedEpochMs = nowMonotonicMs
        )
    }

    // =========================================================================
    // INTERACCIONES DE PARCELA, COSECHA, TIENDA Y VENTAS
    // =========================================================================

    fun onTileTapped(
        state: GameState,
        tileIndex: Int,
        nowEpochMs: Long = System.currentTimeMillis(),
        random: Random = Random.Default
    ): GameState {
        val tile = state.tiles.getOrNull(tileIndex) ?: return state

        if (tile.isMature && state.activeTool != ActiveTool.SHOVEL) {
            return harvestTile(state, tileIndex, nowEpochMs, random)
        }

        return when (state.activeTool) {
            ActiveTool.PLANT -> plantOnTile(state, tileIndex)
            ActiveTool.WATER -> waterTile(state, tileIndex)
            ActiveTool.SHOVEL -> shovelTile(state, tileIndex)
            ActiveTool.PLACE_SPRINKLER -> placeSprinklerOnTile(state, tileIndex)
        }
    }

    fun plantOnTile(state: GameState, tileIndex: Int): GameState {
        val tile = state.tiles.getOrNull(tileIndex) ?: return state
        if (tile.hasSprinkler) {
            val spName = tile.sprinklerType?.displayName ?: "Aspersor"
            return state.copy(
                statusBanner = "$spName activo (${formatTimer(tile.sprinklerRemainingInt)}) cubriendo área 3×3."
            )
        }
        if (!tile.isEmpty) {
            val def = SeedCatalog.getById(tile.seedId ?: "")
            val rem = formatTimer(tile.remainingSeconds)
            return state.copy(
                statusBanner = "${def?.name ?: "Cultivo"} creciendo ($rem). Riégalo o pon un aspersor cerca."
            )
        }

        val seedId = state.selectedSeedId
            ?: return state.copy(statusBanner = "Elige una semilla en el botón SEMILLAS.")
        val owned = state.seedBag[seedId] ?: 0
        if (owned <= 0) {
            return state.copy(statusBanner = "Sin semillas disponibles. ¡Compra más en la TIENDA!")
        }

        val def = SeedCatalog.getById(seedId) ?: return state
        val nextBag = state.seedBag.toMutableMap()
        if (owned == 1) nextBag.remove(seedId) else nextBag[seedId] = owned - 1

        val nextTiles = state.tiles.toMutableList()
        nextTiles[tileIndex] = tile.copy(
            seedId = seedId,
            elapsedSeconds = 0f,
            isRegrowing = false,
            isWatered = false,
            isPollinated = false,
            rolledWeightKg = null,
            mutations = emptySet()
        )

        val nextSelected = if ((nextBag[seedId] ?: 0) > 0) {
            seedId
        } else {
            nextBag.entries.firstOrNull { it.value > 0 }?.key
        }

        return state.copy(
            tiles = nextTiles,
            seedBag = nextBag,
            selectedSeedId = nextSelected,
            statusBanner = "Plantaste ${def.name}."
        )
    }

    fun waterTile(state: GameState, tileIndex: Int): GameState {
        val tile = state.tiles.getOrNull(tileIndex) ?: return state
        if (tile.seedId == null) {
            return state.copy(statusBanner = "Planta una semilla antes de regar esta parcela.")
        }
        if (tile.isWatered) {
            return state.copy(statusBanner = "Esta parcela ya está húmeda (x1.5 velocidad).")
        }
        val nextTiles = state.tiles.toMutableList()
        nextTiles[tileIndex] = tile.copy(isWatered = true)
        return state.copy(
            tiles = nextTiles,
            statusBanner = "¡Parcela regada! Crecimiento x1.5."
        )
    }

    fun shovelTile(state: GameState, tileIndex: Int): GameState {
        val tile = state.tiles.getOrNull(tileIndex) ?: return state
        if (tile.isEmpty) return state
        val wasSprinkler = tile.hasSprinkler
        val nextTiles = state.tiles.toMutableList()
        nextTiles[tileIndex] = TileState(index = tile.index, row = tile.row, col = tile.col)
        return state.copy(
            tiles = nextTiles,
            statusBanner = if (wasSprinkler) "Aspersor retirado con la pala." else "Cultivo retirado con la pala."
        )
    }

    fun placeSprinklerOnTile(state: GameState, tileIndex: Int): GameState {
        val tile = state.tiles.getOrNull(tileIndex) ?: return state
        if (!tile.isEmpty) {
            return state.copy(statusBanner = "El aspersor solo se puede colocar en una casilla vacía.")
        }
        val type = state.selectedSprinklerType
            ?: return state.copy(statusBanner = "Elige un aspersor en el menú HERRAMIENTAS.")
        val owned = state.sprinklerBag[type] ?: 0
        if (owned <= 0) {
            return state.copy(statusBanner = "No tienes ${type.displayName}. Cómpralo en HERRAMIENTAS.")
        }

        val nextBag = state.sprinklerBag.toMutableMap()
        if (owned == 1) nextBag.remove(type) else nextBag[type] = owned - 1

        val nextTiles = state.tiles.toMutableList()
        nextTiles[tileIndex] = tile.copy(
            sprinklerType = type,
            sprinklerRemainingSeconds = type.durationSeconds
        )

        val nextSelected = if ((nextBag[type] ?: 0) > 0) {
            type
        } else {
            nextBag.entries.firstOrNull { it.value > 0 }?.key
        }

        return state.copy(
            tiles = nextTiles,
            sprinklerBag = nextBag,
            selectedSprinklerType = nextSelected,
            activeTool = if (nextSelected != null) ActiveTool.PLACE_SPRINKLER else ActiveTool.PLANT,
            dailyMissions = advanceMissions(state.dailyMissions, MissionType.PLACE_SPRINKLERS, 1),
            statusBanner = "¡Colocaste ${type.displayName}! Efecto activo en área 3×3."
        )
    }

    /**
     * Cosecha un cultivo maduro:
     * - Valor controlado por suma de multiplicadores.
     * - Zorro de Cristal: +25% valor a frutos mutados.
     * - Arándano: produce varios frutos pequeños por ciclo ([SeedDefinition.fruitsPerHarvest]).
     * - Abeja Reina: si la planta estaba polinizada, duplica los frutos obtenidos (×2).
     */
    fun harvestTile(
        state: GameState,
        tileIndex: Int,
        nowEpochMs: Long = System.currentTimeMillis(),
        random: Random = Random.Default
    ): GameState {
        val rawTile = state.tiles.getOrNull(tileIndex) ?: return state
        val seedId = rawTile.seedId ?: return state
        if (!rawTile.isMature) return state

        val def = SeedCatalog.getById(seedId) ?: return state
        val bestSprinkler = bestSprinklerForTile(rawTile, state.tiles)
        val pigAlpha = state.alphaBonusFor(PetType.FORAGER_PIG)
        val catAlpha = state.alphaBonusFor(PetType.LUCKY_CAT)
        val reindeerAlpha = state.alphaBonusFor(PetType.FESTIVE_REINDEER)
        val tile = if (rawTile.rolledWeightKg == null) {
            rollMaturityTraits(
                tile = rawTile,
                seedId = seedId,
                weather = state.weather.type,
                bestSprinkler = bestSprinkler,
                hasPig = state.hasPigEquipped,
                hasCat = state.hasCatEquipped,
                hasReindeer = state.hasReindeerEquipped,
                pigAlphaBonus = pigAlpha,
                catAlphaBonus = catAlpha,
                reindeerAlphaBonus = reindeerAlpha,
                random = random
            )
        } else {
            rawTile
        }

        val weightKg = tile.rolledWeightKg ?: def.minWeightKg
        val mutations = tile.mutations
        val multSum = CropMutation.sumMultiplier(mutations)
        val foxAlpha = state.alphaBonusFor(PetType.CRYSTAL_FOX)
        val foxMutatedFactor = if (mutations.isNotEmpty() && state.hasFoxEquipped) {
            1.0 + FOX_MUTATED_VALUE_BONUS + foxAlpha
        } else {
            1.0
        }
        val sellValue = (def.baseCoinsPerKg * weightKg * multSum * foxMutatedFactor)
            .roundToInt().coerceAtLeast(1)

        val pollinationFactor = if (tile.isPollinated) 2 else 1
        val yieldCopies = def.fruitsPerHarvest * pollinationFactor
        var nextEntityId = state.nextEntityId
        val newItems = List(yieldCopies) {
            HarvestedCrop(
                instanceId = nextEntityId++,
                seedId = seedId,
                weightKg = weightKg,
                mutations = mutations,
                sellValueCoins = sellValue,
                harvestedAtMs = nowEpochMs
            )
        }

        val isNewRecord = weightKg > state.heaviestCropKg && state.totalHarvests > 0
        val solesFromMutations = mutations.sumOf { it.solesBonus }
        val solesFromRecord = if (isNewRecord) 1 else 0
        val totalSolesGained = solesFromMutations + solesFromRecord

        val nextTiles = state.tiles.toMutableList()
        nextTiles[tileIndex] = if (def.harvestType == HarvestType.MULTI_HARVEST) {
            tile.copy(
                elapsedSeconds = 0f,
                isRegrowing = true,
                isWatered = false,
                isPollinated = false,
                rolledWeightKg = null,
                mutations = emptySet()
            )
        } else {
            TileState(index = tile.index, row = tile.row, col = tile.col)
        }

        val mutationLabel = if (mutations.isEmpty()) {
            "${formatWeight(weightKg)} kg"
        } else {
            val tag = mutations.joinToString("+") { it.displayName }
            "$tag x${multSum.roundToInt()} (${formatWeight(weightKg)} kg)"
        }

        val totalValShown = sellValue * yieldCopies
        val popupCoinsLine = buildString {
            if (tile.isPollinated) append("🐝×2 ")
            else if (yieldCopies > 1) append("×$yieldCopies ")
            append("+$totalValShown Coins")
        }

        val popup = FloatingPopup(
            id = nextEntityId++,
            tileIndex = tileIndex,
            coinsText = popupCoinsLine,
            detailText = mutationLabel,
            solesGained = totalSolesGained,
            isNewWeightRecord = isNewRecord,
            isMutated = mutations.isNotEmpty(),
            createdAtMs = nowEpochMs
        )

        // Actualizar progreso de Misiones Diarias
        var nextMissions = advanceMissions(state.dailyMissions, MissionType.HARVEST_CROPS, yieldCopies)
        if (mutations.isNotEmpty()) {
            nextMissions = advanceMissions(nextMissions, MissionType.MUTATED_HARVESTS, yieldCopies)
        }
        if (state.weather.type.isSpecialEvent) {
            nextMissions = advanceMissions(nextMissions, MissionType.HARVEST_DURING_WEATHER, yieldCopies)
        }

        val nextState = state.copy(
            tiles = nextTiles,
            soles = state.soles + totalSolesGained,
            harvestedInventory = state.harvestedInventory + newItems,
            dailyMissions = nextMissions,
            heaviestCropKg = maxOf(state.heaviestCropKg, weightKg),
            totalHarvests = state.totalHarvests + yieldCopies,
            nextEntityId = nextEntityId,
            popups = (state.popups + popup).takeLast(8),
            statusBanner = buildString {
                append("Cosechaste ${yieldCopies}× ${def.name} (${formatWeight(weightKg)} kg • val. $totalValShown Coins)")
                if (totalSolesGained > 0) append(" • +$totalSolesGained Sol")
            }
        )

        return grantXp(nextState, def.xpReward + if (mutations.isNotEmpty()) 15 else 0)
    }

    fun buySeedFromShop(state: GameState, seedId: String, quantity: Int = 1): GameState {
        if (quantity <= 0) return state
        val def = SeedCatalog.getById(seedId) ?: return state
        val slotIndex = state.shopSlots.indexOfFirst { it.seedId == seedId }
        if (slotIndex == -1) return state

        val slot = state.shopSlots[slotIndex]
        if (slot.stock < quantity) {
            return state.copy(statusBanner = "Sin stock suficiente. Espera el reinicio de la tienda.")
        }
        val totalCost = def.seedPriceCoins.toLong() * quantity
        if (state.coins < totalCost) {
            return state.copy(statusBanner = "Necesitas $totalCost Coins para comprar ${def.name}.")
        }

        val nextSlots = state.shopSlots.toMutableList()
        nextSlots[slotIndex] = slot.copy(stock = slot.stock - quantity)

        val nextBag = state.seedBag.toMutableMap()
        nextBag[seedId] = (nextBag[seedId] ?: 0) + quantity

        return state.copy(
            coins = state.coins - totalCost,
            shopSlots = nextSlots,
            seedBag = nextBag,
            selectedSeedId = state.selectedSeedId ?: seedId,
            statusBanner = "Compraste ${quantity}× ${def.name} (-$totalCost Coins)."
        )
    }

    fun buySprinklerFromShop(state: GameState, type: SprinklerType): GameState {
        val slotIdx = state.sprinklerShopSlots.indexOfFirst { it.type == type }
        if (slotIdx == -1) return state
        val slot = state.sprinklerShopSlots[slotIdx]
        if (slot.stock <= 0) {
            return state.copy(statusBanner = "${type.displayName} agotado hasta el próximo reinicio.")
        }

        val coinCost = type.costCoins?.toLong() ?: 0L
        val solCost = type.costSoles ?: 0
        if (state.coins < coinCost) {
            return state.copy(statusBanner = "Necesitas $coinCost Coins para ${type.displayName}.")
        }
        if (state.soles < solCost) {
            return state.copy(statusBanner = "Necesitas $solCost Soles para ${type.displayName}.")
        }

        val nextSlots = state.sprinklerShopSlots.toMutableList()
        nextSlots[slotIdx] = slot.copy(stock = slot.stock - 1)

        val nextBag = state.sprinklerBag.toMutableMap()
        nextBag[type] = (nextBag[type] ?: 0) + 1

        return state.copy(
            coins = state.coins - coinCost,
            soles = state.soles - solCost,
            sprinklerShopSlots = nextSlots,
            sprinklerBag = nextBag,
            selectedSprinklerType = type,
            statusBanner = "Compraste ${type.displayName}. ¡Toca 'Colocar' y luego una casilla vacía!"
        )
    }

    /**
     * Vende un fruto aplicando la pasiva +10% Coins de la Gallina Ponadora si está equipada.
     */
    fun sellHarvestedCrop(state: GameState, instanceId: Long): GameState {
        val item = state.harvestedInventory.firstOrNull { it.instanceId == instanceId } ?: return state
        val def = SeedCatalog.getById(item.seedId)
        val earned = (item.sellValueCoins * state.sellBonusMultiplier).roundToInt().coerceAtLeast(1)
        val remaining = state.harvestedInventory.filterNot { it.instanceId == instanceId }
        return state.copy(
            coins = state.coins + earned,
            harvestedInventory = remaining,
            dailyMissions = advanceMissions(state.dailyMissions, MissionType.EARN_COINS_SELLING, earned),
            statusBanner = "Vendiste ${def?.name ?: "cosecha"} por +$earned Coins."
        )
    }

    fun sellAllHarvestedCrops(state: GameState): GameState {
        if (state.harvestedInventory.isEmpty()) {
            return state.copy(statusBanner = "Tu inventario de cosechas está vacío.")
        }
        val count = state.harvestedInventory.size
        val earned = state.totalHarvestInventoryValue
        val earnedDelta = earned.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        return state.copy(
            coins = state.coins + earned,
            harvestedInventory = emptyList(),
            dailyMissions = advanceMissions(state.dailyMissions, MissionType.EARN_COINS_SELLING, earnedDelta),
            statusBanner = "¡Vendiste $count cosechas por +$earned Coins!"
        )
    }

    fun selectTool(state: GameState, tool: ActiveTool): GameState =
        state.copy(activeTool = tool)

    fun selectSeed(state: GameState, seedId: String): GameState =
        state.copy(selectedSeedId = seedId, activeTool = ActiveTool.PLANT)

    fun selectSprinklerToPlace(state: GameState, type: SprinklerType): GameState =
        state.copy(
            selectedSprinklerType = type,
            activeTool = ActiveTool.PLACE_SPRINKLER,
            statusBanner = "Toca una casilla vacía para colocar ${type.displayName}."
        )

    fun dismissOfflineSummary(state: GameState): GameState =
        state.copy(offlineSummary = null)

    fun clearStatusBanner(state: GameState): GameState =
        state.copy(statusBanner = null)

    internal fun rollMaturityTraits(
        tile: TileState,
        seedId: String,
        weather: WeatherType,
        bestSprinkler: SprinklerType?,
        hasPig: Boolean,
        hasCat: Boolean,
        hasReindeer: Boolean = false,
        pigAlphaBonus: Double = 0.0,
        catAlphaBonus: Double = 0.0,
        reindeerAlphaBonus: Double = 0.0,
        random: Random = Random.Default
    ): TileState {
        val def = SeedCatalog.getById(seedId) ?: return tile
        val effectiveCatBonus = if (hasCat) CAT_MUTATION_BONUS + catAlphaBonus else 0.0
        val mutationBonus = weather.mutationChanceBonus +
            (bestSprinkler?.mutationChanceBonus ?: 0.0) +
            effectiveCatBonus

        var mutations = tile.mutations

        listOf(CropMutation.GOLDEN, CropMutation.GIANT).forEach { m ->
            val extraSpeciesBonus = if (m == CropMutation.GIANT) def.extraGiantChance else 0.0
            val chance = (m.baseChance + mutationBonus + extraSpeciesBonus).coerceAtMost(0.90)
            if (random.nextDouble() < chance) {
                mutations = CropMutation.applyMutation(mutations, m)
            }
        }

        mutations = rollWeatherMutationForCrop(mutations, weather, mutationBonus, random)

        // Mayor probabilidad de mutación Helado/Congelado (Baya de Escarcha +25% y Reno Festivo +10% [+5% Alfa])
        val effectiveReindeerChill = if (hasReindeer) REINDEER_CHILL_MUTATION_BONUS + reindeerAlphaBonus else 0.0
        val extraFrostChance = def.extraChillFreezeChance + effectiveReindeerChill
        if (extraFrostChance > 0.0 && random.nextDouble() < extraFrostChance.coerceAtMost(0.85)) {
            mutations = CropMutation.applyMutation(mutations, CropMutation.CHILLED)
        }

        val rawWeight = def.minWeightKg + random.nextDouble() * (def.maxWeightKg - def.minWeightKg)
        val mutationWeightFactor = mutations.fold(1.0) { acc, m -> acc * m.weightMultiplier }
        val sprinklerWeightFactor = 1.0 + (bestSprinkler?.weightBonus ?: 0.0)
        val pigWeightFactor = if (hasPig) 1.0 + PIG_WEIGHT_BONUS + pigAlphaBonus else 1.0

        val totalWeight = rawWeight *
            weather.weightMultiplier *
            sprinklerWeightFactor *
            pigWeightFactor *
            mutationWeightFactor
        val finalWeight = (totalWeight * 10.0).roundToInt() / 10.0

        return tile.copy(
            rolledWeightKg = finalWeight,
            mutations = mutations
        )
    }

    internal fun applyWeatherExposurePulse(
        tiles: List<TileState>,
        weather: WeatherType,
        hasCat: Boolean,
        catAlphaBonus: Double = 0.0,
        random: Random = Random.Default
    ): List<TileState> {
        if (!weather.isSpecialEvent) return tiles
        return tiles.map { tile ->
            if (tile.seedId == null) return@map tile
            val bestSprinkler = bestSprinklerForTile(tile, tiles)
            val effectiveCatBonus = if (hasCat) CAT_MUTATION_BONUS + catAlphaBonus else 0.0
            val bonus = (weather.mutationChanceBonus * 0.35) +
                (bestSprinkler?.mutationChanceBonus ?: 0.0) * 0.5 +
                (effectiveCatBonus * 0.4)

            val nextMutations = rollWeatherMutationForCrop(
                current = tile.mutations,
                weather = weather,
                bonusChance = bonus,
                random = random,
                pulseScale = 0.45
            )
            if (nextMutations == tile.mutations) tile else tile.copy(mutations = nextMutations)
        }
    }

    private fun rollWeatherMutationForCrop(
        current: Set<CropMutation>,
        weather: WeatherType,
        bonusChance: Double,
        random: Random,
        pulseScale: Double = 1.0
    ): Set<CropMutation> {
        return when (weather) {
            WeatherType.SUNNY -> current
            WeatherType.RAIN -> tryApply(current, CropMutation.WET, bonusChance, pulseScale, random)
            WeatherType.HIGH_WIND -> tryApply(current, CropMutation.WINDY, bonusChance, pulseScale, random)
            WeatherType.SNOW -> tryApply(current, CropMutation.CHILLED, bonusChance, pulseScale, random)
            WeatherType.HEATWAVE -> tryApply(current, CropMutation.TOASTED, bonusChance, pulseScale, random)
            WeatherType.THUNDERSTORM -> tryApply(current, CropMutation.ELECTRO, bonusChance, pulseScale, random)
            WeatherType.BLOOD_MOON -> tryApply(current, CropMutation.LUNAR, bonusChance, pulseScale, random)
            WeatherType.METEOR_SHOWER -> {
                val target = if (random.nextDouble() < 0.55) CropMutation.STARRY else CropMutation.RAINBOW
                val baseChance = if (target == CropMutation.STARRY) 0.38 else 0.34
                val p = ((baseChance + bonusChance) * pulseScale).coerceIn(0.0, 0.90)
                if (random.nextDouble() < p) CropMutation.applyMutation(current, target) else current
            }
        }
    }

    private fun tryApply(
        current: Set<CropMutation>,
        mutation: CropMutation,
        bonusChance: Double,
        pulseScale: Double,
        random: Random
    ): Set<CropMutation> {
        val chance = ((mutation.baseChance + bonusChance) * pulseScale).coerceIn(0.0, 0.90)
        return if (random.nextDouble() < chance) {
            CropMutation.applyMutation(current, mutation)
        } else {
            current
        }
    }

    private fun randomDuration(minSec: Float, maxSec: Float, random: Random): Float {
        return minSec + random.nextFloat() * (maxSec - minSec)
    }

    private fun grantXp(state: GameState, amount: Int): GameState {
        var xp = state.xp + amount
        var level = state.level
        var leveledUp = 0

        while (true) {
            val needed = 100 + (level - 1) * 75
            if (xp >= needed) {
                xp -= needed
                level++
                leveledUp++
            } else {
                break
            }
        }

        return if (leveledUp > 0) {
            val solesBonus = leveledUp * 2
            state.copy(
                xp = xp,
                level = level,
                soles = state.soles + solesBonus,
                statusBanner = "¡Subiste a Nivel $level! (+$solesBonus Soles)"
            )
        } else {
            state.copy(xp = xp, level = level)
        }
    }

    fun formatTimer(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        return "%02d:%02d".format(mins, secs)
    }

    fun formatLongTimer(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val hours = safe / 3600
        val mins = (safe % 3600) / 60
        val secs = safe % 60
        return if (hours > 0) "%02d:%02d:%02d".format(hours, mins, secs) else "%02d:%02d".format(mins, secs)
    }

    fun formatWeight(kg: Double): String {
        val rounded = (kg * 10.0).roundToInt() / 10.0
        return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else "%.1f".format(rounded)
    }
}
