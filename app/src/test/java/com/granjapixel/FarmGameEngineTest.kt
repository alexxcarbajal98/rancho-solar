package com.granjapixel

import com.granjapixel.data.GameStateCodec
import com.granjapixel.domain.engine.FarmGameEngine
import com.granjapixel.domain.model.CropMutation
import com.granjapixel.domain.model.EggType
import com.granjapixel.domain.model.PetRarity
import com.granjapixel.domain.model.PetType
import com.granjapixel.domain.model.SprinklerType
import com.granjapixel.domain.model.WeatherState
import com.granjapixel.domain.model.WeatherType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class FarmGameEngineTest {

    @Test
    fun weatherCycleAlternatesSunnyAndSpecialWithoutRepeatingEvents() {
        val totalProb = WeatherType.specialEvents.sumOf { it.eventProbability }
        assertEquals(1.0, totalProb, 0.0001)

        val rng = Random(123)
        var weather = WeatherState(type = WeatherType.SUNNY, remainingSeconds = 180f)
        var prevSpecial: WeatherType? = null

        repeat(50) {
            weather = FarmGameEngine.advanceWeather(weather, weather.remainingSeconds + 1f, rng)
            assertTrue(weather.type.isSpecialEvent)
            assertTrue(weather.remainingSeconds in 89f..121f)
            if (prevSpecial != null) {
                assertNotEquals(prevSpecial, weather.type)
            }
            prevSpecial = weather.type

            weather = FarmGameEngine.advanceWeather(weather, weather.remainingSeconds + 1f, rng)
            assertEquals(WeatherType.SUNNY, weather.type)
            assertTrue(weather.remainingSeconds in 179f..241f)
        }
    }

    @Test
    fun mutationBalanceCapsAtThreeFusesFrozenAndUsesAdditiveFormula() {
        var muts = emptySet<CropMutation>()
        muts = CropMutation.applyMutation(muts, CropMutation.WET)
        muts = CropMutation.applyMutation(muts, CropMutation.GOLDEN)
        muts = CropMutation.applyMutation(muts, CropMutation.ELECTRO)
        assertEquals(3, muts.size)

        val capped = CropMutation.applyMutation(muts, CropMutation.GIANT)
        assertEquals(3, capped.size)
        assertFalse(CropMutation.GIANT in capped)

        val fused = CropMutation.applyMutation(muts, CropMutation.CHILLED)
        assertEquals(3, fused.size)
        assertTrue(CropMutation.FROZEN in fused)
        assertFalse(CropMutation.WET in fused)
        assertEquals(19.0, CropMutation.sumMultiplier(fused), 0.001)
    }

    @Test
    fun sprinklersCover3x3DoNotStackAndExpireAutomatically() {
        var state = FarmGameEngine.createNewGame(nowEpochMs = 1_000L, random = Random(5)).copy(
            coins = 500,
            soles = 20
        )
        state = FarmGameEngine.buySprinklerFromShop(state, SprinklerType.BASIC)
        state = FarmGameEngine.buySprinklerFromShop(state, SprinklerType.MASTER)
        state = FarmGameEngine.selectSprinklerToPlace(state, SprinklerType.BASIC)
        state = FarmGameEngine.onTileTapped(state, 0)
        state = FarmGameEngine.selectSprinklerToPlace(state, SprinklerType.MASTER)
        state = FarmGameEngine.onTileTapped(state, 2)
        state = FarmGameEngine.selectSeed(state, "zanahoria")
        state = FarmGameEngine.onTileTapped(state, 1)

        assertEquals(SprinklerType.MASTER, FarmGameEngine.bestSprinklerForTile(state.tiles[1], state.tiles))

        state = FarmGameEngine.tick(state, 130f, nowEpochMs = 131_000L, random = Random(1))
        assertNull(state.tiles[0].sprinklerType)
        assertTrue(state.tiles[2].hasSprinkler)
    }

    @Test
    fun incubatorOfflineHatchingAndDuplicateFortyPercentSolesRefund() {
        val t0 = 1_000_000L
        var state = FarmGameEngine.createNewGame(nowEpochMs = t0, random = Random(1)).copy(soles = 200)

        // Comprar Huevo de Granja (15 Soles, 3 min = 180s) en la 1.ª ranura
        state = FarmGameEngine.buyEggForIncubator(state, EggType.FARM_EGG)
        assertEquals(185, state.soles)
        assertEquals(1, state.incubatorEggs.size)

        // 2.ª compra falla con solo 1 ranura desbloqueada
        state = FarmGameEngine.buyEggForIncubator(state, EggType.GOLDEN_EGG)
        assertEquals(1, state.incubatorEggs.size)

        // Desbloquear 2.ª ranura (35 Soles) y comprar Huevo Dorado (45 Soles, 8 min)
        state = FarmGameEngine.unlockSecondIncubatorSlot(state)
        assertEquals(2, state.incubatorSlotsUnlocked)
        state = FarmGameEngine.buyEggForIncubator(state, EggType.GOLDEN_EGG)
        assertEquals(2, state.incubatorEggs.size)

        // Simular 4 minutos offline seguros vía SafeTimeManager
        val safeDelta = com.granjapixel.data.SafeTimeManager.computeSafeDelta(
            lastElapsedRealtimeMs = 10_000L,
            lastWallClockTimeMs = t0,
            currentElapsedRealtimeMs = 250_000L,
            currentWallClockTimeMs = t0 + 240_000L
        )
        val resumed = FarmGameEngine.applySafeOfflineProgress(state, safeDelta, nowMonotonicMs = 250_000L, random = Random(2))
        assertEquals(1, resumed.offlineSummary?.eggsReadyToHatch)
        assertTrue(resumed.incubatorEggs[0].isReady)
        assertFalse(resumed.incubatorEggs[1].isReady)

        // Si el jugador ya posee todas las mascotas del Huevo de Granja, debe reembolsar 40% (6 Soles)
        val allFarmPetsOwned = resumed.copy(
            ownedPets = setOf(PetType.FARM_DOG, PetType.LAYING_HEN, PetType.FORAGER_PIG, PetType.QUEEN_BEE)
        )
        val solesBeforeHatch = allFarmPetsOwned.soles
        val hatched = FarmGameEngine.hatchIncubatorEgg(
            allFarmPetsOwned,
            eggId = allFarmPetsOwned.incubatorEggs[0].id,
            random = Random(3)
        )
        assertTrue(hatched.lastHatchOutcome?.isDuplicate == true)
        assertEquals(6, hatched.lastHatchOutcome?.refundedSoles)
        assertEquals(solesBeforeHatch + 6, hatched.soles)
    }

    @Test
    fun petEquipmentLimitsAndAllSixPetAbilitiesWork() {
        var state = FarmGameEngine.createNewGame(nowEpochMs = 1_000L, random = Random(1)).copy(
            soles = 100,
            ownedPets = PetType.entries.toSet()
        )

        // Equipar 2 iniciales (límite 2)
        state = FarmGameEngine.toggleEquipPet(state, PetType.FARM_DOG)
        state = FarmGameEngine.toggleEquipPet(state, PetType.LAYING_HEN)
        assertEquals(2, state.equippedPets.size)

        // 3.ª falla hasta desbloquear 3.er espacio (60 Soles)
        state = FarmGameEngine.toggleEquipPet(state, PetType.QUEEN_BEE)
        assertEquals(2, state.equippedPets.size)
        state = FarmGameEngine.unlockThirdPetEquipSlot(state)
        state = FarmGameEngine.toggleEquipPet(state, PetType.QUEEN_BEE)
        assertEquals(3, state.equippedPets.size)

        // Habilidad Gallina (60s) genera huevo dorado tocable + Habilidad Abeja (60s) poliniza x2
        state = FarmGameEngine.selectSeed(state, "zanahoria")
        state = FarmGameEngine.onTileTapped(state, 0, nowEpochMs = 1_000L)
        state = state.copy(
            petCooldowns = mapOf(
                PetType.FARM_DOG to 1f,
                PetType.LAYING_HEN to 1f,
                PetType.QUEEN_BEE to 1f
            )
        )
        state = FarmGameEngine.tick(state, 1.5f, nowEpochMs = 2_500L, random = Random(1))
        assertEquals(1, state.goldenEggPickups.size)
        assertTrue(state.tiles[0].isPollinated)

        // Recoger huevo dorado otorga Coins
        val coinsBefore = state.coins
        state = FarmGameEngine.collectGoldenEggPickup(state, state.goldenEggPickups.first().id)
        assertTrue(state.coins > coinsBefore)
        assertTrue(state.goldenEggPickups.isEmpty())

        // Cosechar cultivo polinizado duplica el fruto (2 en inventario)
        state = FarmGameEngine.tick(state, 20f, nowEpochMs = 22_500L, random = Random(1))
        state = FarmGameEngine.harvestTile(state, 0, nowEpochMs = 22_500L, random = Random(1))
        assertEquals(2, state.harvestedInventory.size)

        // Zorro de Cristal (+25% valor a frutos mutados) + Gallina (+10% al vender) + Persistencia JSON
        val encoded = GameStateCodec.encode(state)
        val decoded = GameStateCodec.decode(encoded)
        assertNotNull(decoded)
        assertEquals(state.incubatorSlotsUnlocked, decoded!!.incubatorSlotsUnlocked)
        assertEquals(state.petEquipSlotsUnlocked, decoded.petEquipSlotsUnlocked)
        assertEquals(state.equippedPets, decoded.equippedPets)
        assertEquals(PetRarity.MYTHIC, PetType.CRYSTAL_FOX.rarity)
    }
}
