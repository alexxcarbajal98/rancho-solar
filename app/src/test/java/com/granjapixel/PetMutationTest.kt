package com.granjapixel

import com.granjapixel.data.GameStateCodec
import com.granjapixel.data.SafeTimeManager
import com.granjapixel.domain.engine.FarmGameEngine
import com.granjapixel.domain.model.CropMutation
import com.granjapixel.domain.model.EggType
import com.granjapixel.domain.model.IncubatorEgg
import com.granjapixel.domain.model.OwnedPet
import com.granjapixel.domain.model.PetMutation
import com.granjapixel.domain.model.PetType
import com.granjapixel.domain.model.SurpriseGiftPickup
import com.granjapixel.domain.model.WeatherState
import com.granjapixel.domain.model.WeatherType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PetMutationTest {

    private class FixedDoubleRandom(private val values: List<Double>) : Random() {
        private var idx = 0
        override fun nextBits(bitCount: Int): Int = 0
        override fun nextDouble(): Double {
            val v = values[idx.coerceAtMost(values.lastIndex)]
            idx++
            return v
        }
        override fun nextInt(from: Int, until: Int): Int = from
    }

    @Test
    fun probabilitiesSumToOneAndMatchExactThresholds() {
        val total = PetMutation.entries.sumOf { it.probability }
        assertEquals(1.0, total, 1e-9)

        assertEquals(PetMutation.NORMAL, PetMutation.roll(FixedDoubleRandom(listOf(0.0))))
        assertEquals(PetMutation.NORMAL, PetMutation.roll(FixedDoubleRandom(listOf(0.8499))))
        assertEquals(PetMutation.FRENETICA, PetMutation.roll(FixedDoubleRandom(listOf(0.85))))
        assertEquals(PetMutation.FRENETICA, PetMutation.roll(FixedDoubleRandom(listOf(0.8999))))
        assertEquals(PetMutation.ESPECTRAL, PetMutation.roll(FixedDoubleRandom(listOf(0.90))))
        assertEquals(PetMutation.ESPECTRAL, PetMutation.roll(FixedDoubleRandom(listOf(0.9399))))
        assertEquals(PetMutation.AFORTUNADA, PetMutation.roll(FixedDoubleRandom(listOf(0.94))))
        assertEquals(PetMutation.AFORTUNADA, PetMutation.roll(FixedDoubleRandom(listOf(0.9699))))
        assertEquals(PetMutation.ALFA, PetMutation.roll(FixedDoubleRandom(listOf(0.97))))
        assertEquals(PetMutation.ALFA, PetMutation.roll(FixedDoubleRandom(listOf(0.9899))))
        assertEquals(PetMutation.CELESTIAL, PetMutation.roll(FixedDoubleRandom(listOf(0.99))))
        assertEquals(PetMutation.CELESTIAL, PetMutation.roll(FixedDoubleRandom(listOf(0.9999))))
    }

    @Test
    fun hatchRollsMutationStoresOnPetAndIncludesInOutcome() {
        val base = FarmGameEngine.createNewGame(nowEpochMs = 1_000L, random = Random(1)).copy(
            incubatorEggs = listOf(
                IncubatorEgg(id = 10L, eggType = EggType.FARM_EGG, remainingSeconds = 0f, totalDurationSeconds = 180f)
            )
        )
        // 0.1 -> COMMON rarity; nextInt=0 -> FARM_DOG; 0.995 -> CELESTIAL mutation
        val hatched = FarmGameEngine.hatchIncubatorEgg(
            state = base,
            eggId = 10L,
            random = FixedDoubleRandom(listOf(0.1, 0.995))
        )

        assertTrue(PetType.FARM_DOG in hatched.ownedPets)
        assertEquals(PetMutation.CELESTIAL, hatched.petMutationOf(PetType.FARM_DOG))
        assertEquals(OwnedPet(PetType.FARM_DOG, PetMutation.CELESTIAL), hatched.ownedPetModels.single())
        val outcome = hatched.lastHatchOutcome
        assertNotNull(outcome)
        assertEquals(PetMutation.CELESTIAL, outcome!!.mutation)
        assertTrue(outcome.message.contains("Celestial"))
    }

    @Test
    fun freneticaReducesOwnCooldownBy12PercentButProtectsReindeerSoles() {
        val state = FarmGameEngine.createNewGame(nowEpochMs = 1_000L, random = Random(2)).copy(
            ownedPets = setOf(PetType.FARM_DOG, PetType.LAYING_HEN, PetType.FESTIVE_REINDEER),
            equippedPets = listOf(PetType.FARM_DOG, PetType.LAYING_HEN),
            petMutations = mapOf(
                PetType.FARM_DOG to PetMutation.FRENETICA,
                PetType.LAYING_HEN to PetMutation.NORMAL,
                PetType.FESTIVE_REINDEER to PetMutation.FRENETICA
            )
        )

        // FARM_DOG: 45s * 0.88 = 39.6s
        assertEquals(39.6f, FarmGameEngine.effectiveAbilityCooldown(state, PetType.FARM_DOG), 0.01f)
        // LAYING_HEN (NORMAL): 60s sin cambios
        assertEquals(60f, FarmGameEngine.effectiveAbilityCooldown(state, PetType.LAYING_HEN), 0.01f)
        // Protección de Soles: FESTIVE_REINDEER mantiene 90s exactos
        assertEquals(90f, FarmGameEngine.effectiveAbilityCooldown(state, PetType.FESTIVE_REINDEER), 0.01f)
    }

    @Test
    fun globalMutationsEspectralAlfaCelestialDoNotStackWhenMultipleEquipped() {
        val oneEach = FarmGameEngine.createNewGame(nowEpochMs = 1_000L, random = Random(3)).copy(
            petEquipSlotsUnlocked = 3,
            ownedPets = setOf(PetType.FARM_DOG, PetType.LAYING_HEN, PetType.FORAGER_PIG),
            equippedPets = listOf(PetType.FARM_DOG, PetType.LAYING_HEN, PetType.FORAGER_PIG),
            petMutations = mapOf(
                PetType.FARM_DOG to PetMutation.ESPECTRAL,
                PetType.LAYING_HEN to PetMutation.ALFA,
                PetType.FORAGER_PIG to PetMutation.CELESTIAL
            ),
            soles = 200
        )

        val twoEspectral = oneEach.copy(
            petMutations = mapOf(
                PetType.FARM_DOG to PetMutation.ESPECTRAL,
                PetType.LAYING_HEN to PetMutation.ESPECTRAL,
                PetType.FORAGER_PIG to PetMutation.NORMAL
            )
        )
        assertEquals(1.10f, FarmGameEngine.effectiveOfflineEfficiency(oneEach), 0.001f)
        assertEquals(1.10f, FarmGameEngine.effectiveOfflineEfficiency(twoEspectral), 0.001f)

        val twoCelestial = oneEach.copy(
            petMutations = mapOf(
                PetType.FARM_DOG to PetMutation.CELESTIAL,
                PetType.LAYING_HEN to PetMutation.CELESTIAL,
                PetType.FORAGER_PIG to PetMutation.NORMAL
            )
        )
        // 180s * 0.90 = 162s (NO 180 * 0.80 ni 180 * 0.81)
        assertEquals(162f, FarmGameEngine.effectiveEggHatchDurationSeconds(oneEach, EggType.FARM_EGG), 0.01f)
        assertEquals(162f, FarmGameEngine.effectiveEggHatchDurationSeconds(twoCelestial, EggType.FARM_EGG), 0.01f)
        val afterBuy = FarmGameEngine.buyEggForIncubator(twoCelestial, EggType.FARM_EGG)
        assertEquals(162f, afterBuy.incubatorEggs.single().totalDurationSeconds, 0.01f)

        // ALFA: solo boostea a las OTRAS mascotas (+5% aditivo) y NO se acumula con 2 ALFA
        assertEquals(0.0, oneEach.alphaBonusFor(PetType.LAYING_HEN), 1e-9) // no se boostea a sí misma
        assertEquals(0.05, oneEach.alphaBonusFor(PetType.FARM_DOG), 1e-9)
        assertEquals(0.05, oneEach.alphaBonusFor(PetType.FORAGER_PIG), 1e-9)

        val twoAlfa = oneEach.copy(
            petMutations = mapOf(
                PetType.FARM_DOG to PetMutation.ALFA,
                PetType.LAYING_HEN to PetMutation.ALFA,
                PetType.FORAGER_PIG to PetMutation.NORMAL
            )
        )
        // FORAGER_PIG recibe +0.05 UNA sola vez (NO +0.10)
        assertEquals(0.05, twoAlfa.alphaBonusFor(PetType.FORAGER_PIG), 1e-9)
        // LAYING_HEN recibe +0.05 aditivo desde FARM_DOG ALFA -> 1.0 + 0.10 + 0.05 = 1.15
        assertEquals(1.15, twoAlfa.sellBonusMultiplier, 1e-9)
    }

    @Test
    fun espectralBoostsOfflineCropGrowthBy10PercentWithoutAcceleratingDailySolResets() {
        var base = FarmGameEngine.createNewGame(nowEpochMs = 1_000L, random = Random(4)).copy(
            weather = WeatherState(type = WeatherType.SUNNY, remainingSeconds = 500f),
            ownedPets = setOf(PetType.LAYING_HEN),
            equippedPets = listOf(PetType.LAYING_HEN),
            petMutations = mapOf(PetType.LAYING_HEN to PetMutation.ESPECTRAL),
            seedBag = mapOf("loto_estelar" to 1),
            selectedSeedId = "loto_estelar"
        )
        base = FarmGameEngine.plantOnTile(base, 0)

        val delta = SafeTimeManager.computeSafeDelta(
            lastElapsedRealtimeMs = 10_000L,
            lastWallClockTimeMs = 1_000_000L,
            currentElapsedRealtimeMs = 110_000L, // exactamente 100s offline
            currentWallClockTimeMs = 1_100_000L
        )
        val after = FarmGameEngine.applySafeOfflineProgress(base, delta, nowMonotonicMs = 110_000L, random = Random(4))

        // Cultivo avanza 100s * 1.10 = 110s
        assertEquals(110f, after.tiles[0].elapsedSeconds, 0.2f)
        // Temporizadores diarios de Soles (Misiones y Tope Reno) avanzan SOLO 100s reales
        assertEquals(86_300f, after.dailyMissionsResetRemainingSeconds, 0.2f)
        assertEquals(86_300f, after.reindeerDailyCapResetRemainingSeconds, 0.2f)
    }

    @Test
    fun afortunadaDoublesCoinsActiveRewardButNeverDoublesSoles() {
        // 1. Gallina AFORTUNADA duplica Coins del Huevo Dorado cuando sale < 0.10
        val henState = FarmGameEngine.createNewGame(nowEpochMs = 1_000L, random = Random(5)).copy(
            level = 2,
            ownedPets = setOf(PetType.LAYING_HEN),
            equippedPets = listOf(PetType.LAYING_HEN),
            petMutations = mapOf(PetType.LAYING_HEN to PetMutation.AFORTUNADA),
            petCooldowns = mapOf(PetType.LAYING_HEN to 1f)
        )
        val afterHen = FarmGameEngine.tick(henState, deltaSeconds = 2f, nowEpochMs = 3_000L, random = FixedDoubleRandom(listOf(0.05)))
        val baseEggCoins = 45 + 2 * 20 // 85
        assertEquals(baseEggCoins * 2, afterHen.goldenEggPickups.single().coinsReward)

        // 2. Reno AFORTUNADO: si gana Sol (< 0.04), SIEMPRE otorga +1 Sol (NUNCA +2)
        val reindeerState = FarmGameEngine.createNewGame(nowEpochMs = 1_000L, random = Random(6)).copy(
            level = 1,
            soles = 10,
            coins = 100L,
            ownedPets = setOf(PetType.FESTIVE_REINDEER),
            equippedPets = listOf(PetType.FESTIVE_REINDEER),
            petMutations = mapOf(PetType.FESTIVE_REINDEER to PetMutation.AFORTUNADA),
            activeSurpriseGift = SurpriseGiftPickup(id = 77L, remainingSeconds = 40f),
            reindeerSolesEarnedToday = 0
        )
        val solWin = FarmGameEngine.collectSurpriseGift(
            state = reindeerState,
            nowEpochMs = 2_000L,
            random = FixedDoubleRandom(listOf(0.01, 0.01))
        )
        assertEquals(11, solWin.soles) // estrictamente +1 Sol
        assertEquals(1, solWin.reindeerSolesEarnedToday)

        // 3. Reno AFORTUNADO: si sale Coins (>= 0.04) y lucky (< 0.10), SÍ duplica Coins
        val coinsDouble = FarmGameEngine.collectSurpriseGift(
            state = reindeerState,
            nowEpochMs = 2_000L,
            random = FixedDoubleRandom(listOf(0.50, 0.02))
        )
        assertEquals(10, coinsDouble.soles)
        assertEquals(100L + reindeerState.reindeerGiftCoinsReward * 2L, coinsDouble.coins)
    }

    @Test
    fun alfaAddsFivePercentAdditivelyToFoxMutatedCropValue() {
        val state = FarmGameEngine.createNewGame(nowEpochMs = 1_000L, random = Random(8)).copy(
            ownedPets = setOf(PetType.CRYSTAL_FOX, PetType.FARM_DOG),
            equippedPets = listOf(PetType.CRYSTAL_FOX, PetType.FARM_DOG),
            petMutations = mapOf(
                PetType.FARM_DOG to PetMutation.ALFA,
                PetType.CRYSTAL_FOX to PetMutation.NORMAL
            )
        )
        val tileWithGoldenCarrot = state.tiles[0].copy(
            seedId = "zanahoria",
            elapsedSeconds = 20f,
            rolledWeightKg = 1.0,
            mutations = setOf(CropMutation.GOLDEN)
        )
        val ready = state.copy(tiles = state.tiles.toMutableList().also { it[0] = tileWithGoldenCarrot })
        val harvested = FarmGameEngine.harvestTile(ready, 0, nowEpochMs = 2_000L, random = Random(8))
        // zanahoria baseCoinsPerKg=11, weight=1.0, GOLDEN x5 = 55; Fox (+25%) + Alfa (+5%) = 1.30 -> 55 * 1.30 = 71.5 -> 72
        assertEquals(72, harvested.harvestedInventory.single().sellValueCoins)
    }

    @Test
    fun persistenceRoundTripsPetMutationsAndDefaultsLegacySavesToNormal() {
        val state = FarmGameEngine.createNewGame(nowEpochMs = 1_000L, random = Random(9)).copy(
            ownedPets = setOf(PetType.FARM_DOG, PetType.LUCKY_CAT, PetType.FESTIVE_REINDEER),
            equippedPets = listOf(PetType.FARM_DOG, PetType.LUCKY_CAT),
            petMutations = mapOf(
                PetType.FARM_DOG to PetMutation.ALFA,
                PetType.LUCKY_CAT to PetMutation.ESPECTRAL,
                PetType.FESTIVE_REINDEER to PetMutation.CELESTIAL
            )
        )
        val json = GameStateCodec.encode(state)
        val decoded = GameStateCodec.decode(json)
        assertNotNull(decoded)
        assertEquals(PetMutation.ALFA, decoded!!.petMutationOf(PetType.FARM_DOG))
        assertEquals(PetMutation.ESPECTRAL, decoded.petMutationOf(PetType.LUCKY_CAT))
        assertEquals(PetMutation.CELESTIAL, decoded.petMutationOf(PetType.FESTIVE_REINDEER))

        // Compatibilidad hacia atrás: JSON antiguo sin campo petMutations -> NORMAL
        val legacyJson = json.replace(Regex("\"petMutations\":\\{[^}]*\\},?"), "")
        val decodedLegacy = GameStateCodec.decode(legacyJson)
        assertNotNull(decodedLegacy)
        assertEquals(PetMutation.NORMAL, decodedLegacy!!.petMutationOf(PetType.FARM_DOG))
        assertFalse(decodedLegacy.hasEquippedMutation(PetMutation.ALFA))
    }
}
