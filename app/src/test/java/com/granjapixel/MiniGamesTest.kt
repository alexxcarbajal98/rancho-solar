package com.granjapixel

import com.granjapixel.data.GameStateCodec
import com.granjapixel.data.SafeTimeManager
import com.granjapixel.domain.engine.FarmGameEngine
import com.granjapixel.domain.model.FishingTargetType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MiniGamesTest {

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
    fun fishingTargetProbabilitiesAndRewardsMatchEconomyBalance() {
        assertEquals(1.0, FishingTargetType.entries.sumOf { it.probability }, 1e-9)
        assertEquals(FishingTargetType.COMMON, FishingTargetType.roll(FixedDoubleRandom(listOf(0.0))))
        assertEquals(FishingTargetType.COMMON, FishingTargetType.roll(FixedDoubleRandom(listOf(0.649))))
        assertEquals(FishingTargetType.GOLDEN, FishingTargetType.roll(FixedDoubleRandom(listOf(0.65))))
        assertEquals(FishingTargetType.GOLDEN, FishingTargetType.roll(FixedDoubleRandom(listOf(0.919))))
        assertEquals(FishingTargetType.CHEST, FishingTargetType.roll(FixedDoubleRandom(listOf(0.92))))
        assertEquals(FishingTargetType.CHEST, FishingTargetType.roll(FixedDoubleRandom(listOf(0.999))))

        val base = FarmGameEngine.createNewGame(nowEpochMs = 1_000L, random = Random(1)).copy(
            level = 3,
            coins = 100L,
            soles = 10,
            christmasTickets = 3
        )

        // Común: Coins escaladas al nivel (55 + 3*30 = 145)
        val commonWin = FarmGameEngine.finishFishingMiniGame(base, FishingTargetType.COMMON, caught = true)
        assertEquals(245L, commonWin.coins)
        assertEquals(10, commonWin.soles)
        assertTrue(commonWin.lastFishingOutcome!!.caught)

        // Dorado: Coins (85 + 3*42 = 211) + 1 Boleto (< 0.60) o 1 semilla rara (>= 0.60)
        val goldenTicket = FarmGameEngine.finishFishingMiniGame(
            base, FishingTargetType.GOLDEN, caught = true, random = FixedDoubleRandom(listOf(0.20))
        )
        assertEquals(311L, goldenTicket.coins)
        assertEquals(4, goldenTicket.christmasTickets)
        assertEquals(1, goldenTicket.lastFishingOutcome!!.ticketsGained)

        val goldenSeed = FarmGameEngine.finishFishingMiniGame(
            base, FishingTargetType.GOLDEN, caught = true, random = FixedDoubleRandom(listOf(0.90))
        )
        assertNotNull(goldenSeed.lastFishingOutcome!!.bonusSeedId)
        assertEquals(3, goldenSeed.christmasTickets)

        // Cofre: Coins (110 + 3*50 = 260) + estrictamente 1 Sol
        val chestWin = FarmGameEngine.finishFishingMiniGame(base, FishingTargetType.CHEST, caught = true)
        assertEquals(360L, chestWin.coins)
        assertEquals(11, chestWin.soles)
        assertEquals(1, chestWin.lastFishingOutcome!!.solesGained)

        // Escapado: sin recompensa
        val escaped = FarmGameEngine.finishFishingMiniGame(base, FishingTargetType.CHEST, caught = false)
        assertEquals(100L, escaped.coins)
        assertEquals(10, escaped.soles)
        assertFalse(escaped.lastFishingOutcome!!.caught)
    }

    @Test
    fun fishingLimitFiveCastsPer30MinutesRespectsSafeTimeAntiCheat() {
        var state = FarmGameEngine.createNewGame(nowEpochMs = 1_000L, random = Random(2))
        assertEquals(5, state.fishingCastsRemaining)

        repeat(5) { state = FarmGameEngine.consumeFishingCast(state) }
        assertEquals(0, state.fishingCastsRemaining)
        // Intento extra no baja de 0
        val blocked = FarmGameEngine.consumeFishingCast(state)
        assertEquals(0, blocked.fishingCastsRemaining)

        // Reloj manipulado hacia atrás -> NO recarga
        val tampered = SafeTimeManager.computeSafeDelta(
            lastElapsedRealtimeMs = 10_000L,
            lastWallClockTimeMs = 5_000_000L,
            currentElapsedRealtimeMs = 20_000L,
            currentWallClockTimeMs = 4_000_000L
        )
        val afterTamper = FarmGameEngine.applySafeOfflineProgress(state, tampered, nowMonotonicMs = 20_000L)
        assertEquals(0, afterTamper.fishingCastsRemaining)

        // 30 minutos reales (1800s) -> recarga 5 lanzamientos
        val valid30m = SafeTimeManager.computeSafeDelta(
            lastElapsedRealtimeMs = 10_000L,
            lastWallClockTimeMs = 5_000_000L,
            currentElapsedRealtimeMs = 1_810_000L,
            currentWallClockTimeMs = 6_800_000L
        )
        val recharged = FarmGameEngine.applySafeOfflineProgress(state, valid30m, nowMonotonicMs = 1_810_000L)
        assertEquals(5, recharged.fishingCastsRemaining)
    }

    @Test
    fun memoryGameRewardsPerfectBonusOver15SecondsAnd3PlaysPer60Minutes() {
        var state = FarmGameEngine.createNewGame(nowEpochMs = 1_000L, random = Random(3)).copy(
            level = 2,
            coins = 100L,
            soles = 10,
            christmasTickets = 2
        )
        assertEquals(3, state.memoryPlaysRemaining)

        // Consumir 3 partidas
        repeat(3) { state = FarmGameEngine.consumeMemoryPlay(state) }
        assertEquals(0, state.memoryPlaysRemaining)

        // Victoria con 16s restantes (> 15s) -> Bono Perfecto +1 Sol + Coins (80 + 2*35 = 150) + Boleto
        val perfectWin = FarmGameEngine.finishMemoryMiniGame(
            state = state,
            won = true,
            moves = 8,
            remainingSeconds = 16,
            random = FixedDoubleRandom(listOf(0.10))
        )
        assertEquals(250L, perfectWin.coins)
        assertEquals(11, perfectWin.soles)
        assertEquals(3, perfectWin.christmasTickets)
        assertTrue(perfectWin.lastMemoryOutcome!!.perfectBonus)

        // Victoria con exactamente 15s restantes -> NO otorga Bono Perfecto (+0 Soles)
        val normalWin = FarmGameEngine.finishMemoryMiniGame(
            state = state,
            won = true,
            moves = 11,
            remainingSeconds = 15,
            random = FixedDoubleRandom(listOf(0.95))
        )
        assertEquals(10, normalWin.soles)
        val normalOutcome = normalWin.lastMemoryOutcome
        assertNotNull(normalOutcome)
        assertFalse(normalOutcome!!.perfectBonus)
        assertNotNull(normalOutcome.bonusSeedId)

        // 60 minutos reales (3600s) -> recarga las 3 partidas
        val valid60m = SafeTimeManager.computeSafeDelta(
            lastElapsedRealtimeMs = 10_000L,
            lastWallClockTimeMs = 1_000_000L,
            currentElapsedRealtimeMs = 3_610_000L,
            currentWallClockTimeMs = 4_600_000L
        )
        val recharged = FarmGameEngine.applySafeOfflineProgress(state, valid60m, nowMonotonicMs = 3_610_000L)
        assertEquals(3, recharged.memoryPlaysRemaining)
    }

    @Test
    fun persistenceRoundTripsMiniGameLimitsAndTimers() {
        val state = FarmGameEngine.createNewGame(nowEpochMs = 1_000L, random = Random(4)).copy(
            fishingCastsRemaining = 2,
            fishingResetRemainingSeconds = 745f,
            memoryPlaysRemaining = 1,
            memoryResetRemainingSeconds = 2_120f
        )
        val json = GameStateCodec.encode(state)
        val decoded = GameStateCodec.decode(json)
        assertNotNull(decoded)
        assertEquals(2, decoded!!.fishingCastsRemaining)
        assertEquals(745f, decoded.fishingResetRemainingSeconds, 0.5f)
        assertEquals(1, decoded.memoryPlaysRemaining)
        assertEquals(2_120f, decoded.memoryResetRemainingSeconds, 0.5f)
    }
}
