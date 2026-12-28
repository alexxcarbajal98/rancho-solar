package com.granjapixel

import com.granjapixel.data.GameStateCodec
import com.granjapixel.data.SafeTimeManager
import com.granjapixel.data.SeedCatalog
import com.granjapixel.domain.engine.FarmGameEngine
import com.granjapixel.domain.model.CropRarity
import com.granjapixel.domain.model.DailyMission
import com.granjapixel.domain.model.HarvestType
import com.granjapixel.domain.model.MissionDifficulty
import com.granjapixel.domain.model.MissionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class Phase3SystemsTest {

    @Test
    fun expandedCatalogHasTenNormalCropsAndSevenChristmasCrops() {
        assertEquals(10, SeedCatalog.normalShopSeeds.size)
        assertEquals(3, SeedCatalog.christmasExclusiveSeeds.size)
        assertEquals(4, SeedCatalog.christmasShopSeeds.size)
        assertEquals(7, SeedCatalog.christmasAllSeeds.size)
        assertEquals(17, SeedCatalog.allSeeds.size)
        assertEquals(3, SeedCatalog.normalShopSeeds.count { it.rarity == CropRarity.COMMON })
        assertEquals(2, SeedCatalog.normalShopSeeds.count { it.rarity == CropRarity.RARE })
        assertEquals(3, SeedCatalog.normalShopSeeds.count { it.rarity == CropRarity.EPIC })
        assertEquals(2, SeedCatalog.normalShopSeeds.count { it.rarity == CropRarity.MYTHIC })

        val blueberry = SeedCatalog.getById("arandano")!!
        assertEquals(HarvestType.MULTI_HARVEST, blueberry.harvestType)
        assertEquals(3, blueberry.fruitsPerHarvest)

        val pumpkin = SeedCatalog.getById("calabaza")!!
        assertTrue(pumpkin.extraGiantChance > 0.0)

        val lotus = SeedCatalog.getById("loto_estelar")!!
        assertEquals(900, lotus.growthSeconds)
        assertEquals(2, lotus.shopMaxStock)
    }

    @Test
    fun dailyMissionsAwardExactSolesAndBonusChestAndResistClockTampering() {
        var state = FarmGameEngine.createNewGame(nowEpochMs = 1_000L, random = Random(10))
        assertEquals(3, state.dailyMissions.size)
        assertEquals(MissionDifficulty.EASY, state.dailyMissions[0].difficulty)
        assertEquals(MissionDifficulty.MEDIUM, state.dailyMissions[1].difficulty)
        assertEquals(MissionDifficulty.HARD, state.dailyMissions[2].difficulty)
        assertEquals(5, state.dailyMissions[0].rewardSoles)
        assertEquals(10, state.dailyMissions[1].rewardSoles)
        assertEquals(15, state.dailyMissions[2].rewardSoles)

        // Simular 3 misiones completadas y reclamarlas + Cofre Bonus
        val readyMissions = listOf(
            DailyMission("m1", MissionDifficulty.EASY, MissionType.HARVEST_CROPS, "Cosecha 8", 8, 8),
            DailyMission("m2", MissionDifficulty.MEDIUM, MissionType.MUTATED_HARVESTS, "Mutados 3", 3, 3),
            DailyMission("m3", MissionDifficulty.HARD, MissionType.EARN_COINS_SELLING, "Coins 2500", 2500, 2500)
        )
        state = state.copy(level = 4, soles = 10, coins = 100, dailyMissions = readyMissions)
        assertEquals(4, state.claimableMissionCount) // 3 misiones + 1 cofre bonus

        state = FarmGameEngine.claimDailyMission(state, "m1") // +5
        state = FarmGameEngine.claimDailyMission(state, "m2") // +10
        state = FarmGameEngine.claimDailyMission(state, "m3") // +15
        assertEquals(40, state.soles)

        val expectedChestCoins = state.bonusChestCoinsReward // 150 + 4*120 = 630
        state = FarmGameEngine.claimDailyBonusChest(state) // +15 Soles + bonusCoins
        assertEquals(55, state.soles)
        assertEquals(100L + expectedChestCoins, state.coins)
        assertTrue(state.dailyBonusChestClaimed)
        assertEquals(0, state.claimableMissionCount)

        // Adelantar fecha del teléfono +2 días sin reiniciar NO reinicia misiones diarias
        val forwardCheat = SafeTimeManager.computeSafeDelta(
            lastElapsedRealtimeMs = 10_000L,
            lastWallClockTimeMs = 1_700_000_000_000L,
            currentElapsedRealtimeMs = 20_000L, // solo 10s reales
            currentWallClockTimeMs = 1_700_000_000_000L + 2L * 86_400_000L
        )
        val afterCheat = FarmGameEngine.applySafeOfflineProgress(state, forwardCheat, nowMonotonicMs = 20_000L)
        assertTrue(afterCheat.dailyBonusChestClaimed)
        assertTrue(afterCheat.dailyResetSecondsInt > 86_000)

        // Tras 24h reales (86,400s), las misiones se renuevan
        val nextDay = FarmGameEngine.tick(afterCheat, 86_400f, nowEpochMs = 86_420_000L, random = Random(99))
        assertFalse(nextDay.dailyBonusChestClaimed)
        assertEquals(3, nextDay.dailyMissions.size)
        assertTrue(nextDay.dailyMissions.all { it.progress == 0 && !it.claimed })
    }

    @Test
    fun farmExpansionsGrowGridTo8x6PreservingPlantsAndPersistCleanly() {
        var state = FarmGameEngine.createNewGame(nowEpochMs = 1_000L, random = Random(1)).copy(
            level = 15,
            coins = 50_000L,
            soles = 500
        )

        // Plantar una zanahoria en fila 2, col 3 (index = 2*6 + 3 = 15)
        state = FarmGameEngine.selectSeed(state, "zanahoria")
        state = FarmGameEngine.onTileTapped(state, 15, nowEpochMs = 1_000L)
        assertEquals("zanahoria", state.tiles[15].seedId)

        // Expansión 1: 7x4 (28)
        state = FarmGameEngine.buyFarmExpansion(state)
        assertEquals(7, state.gridCols)
        assertEquals(4, state.gridRows)
        assertEquals(28, state.tiles.size)
        assertEquals("zanahoria", state.tiles[2 * 7 + 3].seedId)

        // Expansión 2: 7x5 (35)
        state = FarmGameEngine.buyFarmExpansion(state)
        assertEquals(7, state.gridCols)
        assertEquals(5, state.gridRows)
        assertEquals(35, state.tiles.size)

        // Expansión 3: 8x5 (40)
        state = FarmGameEngine.buyFarmExpansion(state)
        assertEquals(8, state.gridCols)
        assertEquals(5, state.gridRows)
        assertEquals(40, state.tiles.size)

        // Expansión 4 (Máxima): 8x6 (48)
        state = FarmGameEngine.buyFarmExpansion(state)
        assertEquals(8, state.gridCols)
        assertEquals(6, state.gridRows)
        assertEquals(48, state.tiles.size)
        assertNull(state.nextExpansionTier)
        assertEquals("zanahoria", state.tiles[2 * 8 + 3].seedId)

        // Persistencia JSON completa
        val decoded = GameStateCodec.decode(GameStateCodec.encode(state))
        assertNotNull(decoded)
        assertEquals(4, decoded!!.expansionLevel)
        assertEquals(8, decoded.gridCols)
        assertEquals(6, decoded.gridRows)
        assertEquals(48, decoded.tiles.size)
        assertEquals("zanahoria", decoded.tiles[2 * 8 + 3].seedId)
        assertEquals(3, decoded.dailyMissions.size)
    }
}
