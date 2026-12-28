package com.granjapixel

import com.granjapixel.data.GameStateCodec
import com.granjapixel.data.SafeTimeManager
import com.granjapixel.domain.engine.FarmGameEngine
import com.granjapixel.domain.model.EggType
import com.granjapixel.domain.model.SprinklerType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SafeTimeManagerTest {

    @Test
    fun forwardWallClockCheatIsIgnoredWhenDeviceDidNotReboot() {
        // El usuario adelantó el reloj del teléfono 3 días, pero solo pasaron 30 segundos reales
        val result = SafeTimeManager.computeSafeDelta(
            lastElapsedRealtimeMs = 100_000L,
            lastWallClockTimeMs = 1_700_000_000_000L,
            currentElapsedRealtimeMs = 130_000L, // +30 segundos reales
            currentWallClockTimeMs = 1_700_000_000_000L + 3L * 24 * 60 * 60 * 1000 // +3 días falsos
        )

        assertFalse(result.clockTampered)
        assertFalse(result.usedRebootFallback)
        assertEquals(30_000L, result.deltaMs)
        assertEquals(30f, result.deltaSeconds, 0.01f)
    }

    @Test
    fun rebootFallbackCapsOfflineProgressAtEightHours() {
        // El teléfono se reinició (currentElapsed < lastElapsed) y pasaron 24h en wallClock
        val result = SafeTimeManager.computeSafeDelta(
            lastElapsedRealtimeMs = 500_000L,
            lastWallClockTimeMs = 1_700_000_000_000L,
            currentElapsedRealtimeMs = 10_000L, // reiniciado
            currentWallClockTimeMs = 1_700_000_000_000L + 24L * 60 * 60 * 1000 // 24h después
        )

        assertFalse(result.clockTampered)
        assertTrue(result.usedRebootFallback)
        assertEquals(SafeTimeManager.REBOOT_MAX_OFFLINE_MS, result.deltaMs)
    }

    @Test
    fun backwardWallClockTriggersZeroDeltaAndDiscreetWarning() {
        val result = SafeTimeManager.computeSafeDelta(
            lastElapsedRealtimeMs = 100_000L,
            lastWallClockTimeMs = 1_700_000_500_000L,
            currentElapsedRealtimeMs = 160_000L,
            currentWallClockTimeMs = 1_700_000_100_000L // reloj atrasado
        )

        assertTrue(result.clockTampered)
        assertEquals(0L, result.deltaMs)
        assertEquals(SafeTimeManager.CLOCK_TAMPER_WARNING, result.warningMessage)

        // Al aplicarlo al motor: ni cultivos, ni aspersores, ni tienda, ni incubadora avanzan
        var state = FarmGameEngine.createNewGame(nowEpochMs = 100_000L, random = Random(1)).copy(
            soles = 50,
            coins = 500
        )
        state = FarmGameEngine.selectSeed(state, "calabaza")
        state = state.copy(seedBag = mapOf("calabaza" to 1))
        state = FarmGameEngine.onTileTapped(state, 0, nowEpochMs = 100_000L)
        state = FarmGameEngine.buyEggForIncubator(state, EggType.FARM_EGG)
        val shopBefore = state.shopResetRemainingSeconds

        val afterTamper = FarmGameEngine.applySafeOfflineProgress(state, result, nowMonotonicMs = 160_000L)
        assertEquals(0f, afterTamper.tiles[0].elapsedSeconds, 0.001f)
        assertEquals(180f, afterTamper.incubatorEggs[0].remainingSeconds, 0.001f)
        assertEquals(shopBefore, afterTamper.shopResetRemainingSeconds, 0.001f)
        assertEquals(SafeTimeManager.CLOCK_TAMPER_WARNING, afterTamper.statusBanner)
        assertNull(afterTamper.offlineSummary)
    }

    @Test
    fun safeOfflineDeltaAdvancesCropsSprinklersShopAndIncubatorTogether() {
        var state = FarmGameEngine.createNewGame(nowEpochMs = 1_000L, random = Random(3)).copy(
            coins = 500,
            soles = 60
        )
        // 1. Sembrar zanahoria (10s)
        state = FarmGameEngine.selectSeed(state, "zanahoria")
        state = FarmGameEngine.onTileTapped(state, 0, nowEpochMs = 1_000L)
        // 2. Colocar Aspersor Básico (120s)
        state = FarmGameEngine.buySprinklerFromShop(state, SprinklerType.BASIC)
        state = FarmGameEngine.selectSprinklerToPlace(state, SprinklerType.BASIC)
        state = FarmGameEngine.onTileTapped(state, 1, nowEpochMs = 1_000L)
        // 3. Incubar Huevo de Granja (180s)
        state = FarmGameEngine.buyEggForIncubator(state, EggType.FARM_EGG)

        // Simular 360 segundos reales válidos (6 minutos) por elapsedRealtime
        val safeDelta = SafeTimeManager.computeSafeDelta(
            lastElapsedRealtimeMs = 10_000L,
            lastWallClockTimeMs = 1_700_000_000_000L,
            currentElapsedRealtimeMs = 370_000L,
            currentWallClockTimeMs = 1_700_000_360_000L
        )
        val resumed = FarmGameEngine.applySafeOfflineProgress(state, safeDelta, nowMonotonicMs = 370_000L)

        // Cultivo maduro, aspersor expirado (120s < 360s), tienda rotada (300s < 360s), huevo listo (180s < 360s)
        assertTrue(resumed.tiles[0].isMature)
        assertFalse(resumed.tiles[1].hasSprinkler)
        assertEquals(240, resumed.shopResetSecondsInt)
        assertTrue(resumed.incubatorEggs[0].isReady)
        assertEquals(1, resumed.offlineSummary?.eggsReadyToHatch)
        assertEquals(1, resumed.offlineSummary?.cropsMatured)
        assertEquals(1, resumed.offlineSummary?.shopRotationsPassed)

        // Persistencia JSON de incubadora con remainingSeconds
        val decoded = GameStateCodec.decode(GameStateCodec.encode(resumed))
        assertNotNull(decoded)
        assertTrue(decoded!!.incubatorEggs[0].isReady)
    }
}
