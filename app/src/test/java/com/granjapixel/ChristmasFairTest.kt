package com.granjapixel

import com.granjapixel.data.GameStateCodec
import com.granjapixel.data.SafeTimeManager
import com.granjapixel.data.SeedCatalog
import com.granjapixel.domain.engine.FarmGameEngine
import com.granjapixel.domain.model.ChristmasMinigameType
import com.granjapixel.domain.model.CropRarity
import com.granjapixel.domain.model.EggType
import com.granjapixel.domain.model.HarvestType
import com.granjapixel.domain.model.PetRarity
import com.granjapixel.domain.model.PetType
import com.granjapixel.domain.model.SurpriseGiftPickup
import com.granjapixel.domain.model.WeatherState
import com.granjapixel.domain.model.WeatherType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ChristmasFairTest {

    @Test
    fun christmasSeedsNeverAppearInNormalShopAndChristmasShopHasFourSeeds() {
        val exclusives = SeedCatalog.christmasExclusiveSeeds
        val shopSeeds = SeedCatalog.christmasShopSeeds
        assertEquals(3, exclusives.size)
        assertEquals(4, shopSeeds.size)
        assertEquals(7, SeedCatalog.christmasAllSeeds.size)
        assertTrue(exclusives.all { it.rarity == CropRarity.CHRISTMAS_EXCLUSIVE && it.isChristmasCrop })
        assertTrue(shopSeeds.all { it.isChristmasShopSeed && it.isChristmasCrop && it.isExclusiveEventOnly })

        val ginger = SeedCatalog.getById("jengibre")!!
        assertEquals(HarvestType.SINGLE_HARVEST, ginger.harvestType)
        assertEquals(30, ginger.growthSeconds)

        val candyCane = SeedCatalog.getById("baston_caramelo")!!
        assertEquals(HarvestType.MULTI_HARVEST, candyCane.harvestType)
        assertEquals(90, candyCane.growthSeconds)

        val caramelApple = SeedCatalog.getById("manzana_acaramelada")!!
        assertEquals(CropRarity.RARE, caramelApple.rarity)
        assertEquals(180, caramelApple.growthSeconds)

        val frostBerry = SeedCatalog.getById("baya_escarcha")!!
        assertEquals(CropRarity.EPIC, frostBerry.rarity)
        assertEquals(300, frostBerry.growthSeconds)
        assertTrue(frostBerry.extraChillFreezeChance >= 0.20)

        // 50 rotaciones de tienda normal jamás deben incluir ninguna de las 7 semillas navideñas
        val christmasIds = SeedCatalog.christmasAllSeeds.map { it.id }.toSet()
        repeat(50) { seed ->
            val stock = FarmGameEngine.generateShopStock(guaranteeStarterCommons = false, random = Random(seed))
            assertEquals(10, stock.size)
            assertTrue(stock.none { it.seedId in christmasIds })
        }
    }

    @Test
    fun christmasShopAllowsBuyingWithCoinsAndMinigamesRewardExclusivesOrConsolation() {
        var state = FarmGameEngine.createNewGame(nowEpochMs = 1_000L, random = Random(7))
            .copy(coins = 2_000L)

        // Comprar Brote de Jengibre y Baya de Escarcha con Coins en la Tienda Navideña
        state = FarmGameEngine.buyChristmasShopSeed(state, "jengibre", quantity = 2)
        state = FarmGameEngine.buyChristmasShopSeed(state, "baya_escarcha", quantity = 1)
        assertEquals(2, state.seedBag["jengibre"])
        assertEquals(1, state.seedBag["baya_escarcha"])
        assertEquals(2_000L - 50L - 620L, state.coins)

        // Comprar boleto extra + ganar los 3 minijuegos
        state = FarmGameEngine.buyChristmasTicket(state)
        assertEquals(4, state.christmasTickets)

        state = FarmGameEngine.consumeChristmasTicket(state, ChristmasMinigameType.CATCH_GIFTS)
        state = FarmGameEngine.finishChristmasMinigame(state, ChristmasMinigameType.CATCH_GIFTS, score = 20)
        assertEquals(1, state.seedBag["nochebuena"])

        state = FarmGameEngine.consumeChristmasTicket(state, ChristmasMinigameType.MISCHIEVOUS_ELVES)
        state = FarmGameEngine.finishChristmasMinigame(state, ChristmasMinigameType.MISCHIEVOUS_ELVES, score = 18)
        assertEquals(1, state.seedBag["muerdago_dorado"])

        state = FarmGameEngine.consumeChristmasTicket(state, ChristmasMinigameType.ICE_FISHING)
        state = FarmGameEngine.finishChristmasMinigame(state, ChristmasMinigameType.ICE_FISHING, score = 3)
        assertEquals(1, state.seedBag["pino_cristal"])

        // Consolación al perder
        val coinsBefore = state.coins
        val consolation = state.christmasConsolationCoins
        state = FarmGameEngine.consumeChristmasTicket(state, ChristmasMinigameType.CATCH_GIFTS)
        state = FarmGameEngine.finishChristmasMinigame(state, ChristmasMinigameType.CATCH_GIFTS, score = 10)
        assertFalse(state.lastMinigameOutcome!!.won)
        assertEquals(coinsBefore + consolation, state.coins)
    }

    @Test
    fun christmasEggHatches60Rare40FestiveReindeerAndReindeerBoostsChristmasCrops() {
        assertEquals(360L, EggType.CHRISTMAS_EGG.hatchDurationSeconds)
        assertEquals(0.60, EggType.CHRISTMAS_EGG.rarityWeights[PetRarity.RARE]!!, 0.001)
        assertEquals(0.40, EggType.CHRISTMAS_EGG.rarityWeights[PetRarity.EPIC]!!, 0.001)

        // Probar 100 eclosiones del Huevo Navideño: solo salen Raras normales o Reno Festivo (Épico)
        var reindeerCount = 0
        var rareCount = 0
        for (i in 0 until 100) {
            var s = FarmGameEngine.createNewGame(nowEpochMs = 1_000L, random = Random(i))
                .copy(soles = 200)
            s = FarmGameEngine.buyEggForIncubator(s, EggType.CHRISTMAS_EGG)
            s = FarmGameEngine.tick(s, 360f, nowEpochMs = 361_000L, random = Random(i))
            val hatched = FarmGameEngine.hatchIncubatorEgg(s, s.incubatorEggs.first().id, random = Random(i + 500))
            val pet = hatched.lastHatchOutcome!!.petType
            when (pet) {
                PetType.FESTIVE_REINDEER -> reindeerCount++
                PetType.FORAGER_PIG, PetType.QUEEN_BEE -> rareCount++
                else -> error("Mascota inesperada del Huevo Navideño: $pet")
            }
        }
        assertTrue(reindeerCount in 20..60)
        assertEquals(100, reindeerCount + rareCount)

        // Reno Festivo da +15% velocidad a cultivos navideños (y no a cultivos normales)
        var farm = FarmGameEngine.createNewGame(nowEpochMs = 1_000L, random = Random(4)).copy(
            ownedPets = setOf(PetType.FESTIVE_REINDEER),
            equippedPets = listOf(PetType.FESTIVE_REINDEER),
            seedBag = mapOf("jengibre" to 1, "zanahoria" to 1),
            weather = WeatherState(WeatherType.SUNNY, 200f)
        )
        farm = FarmGameEngine.selectSeed(farm, "jengibre")
        farm = FarmGameEngine.onTileTapped(farm, 0, nowEpochMs = 1_000L)
        farm = FarmGameEngine.selectSeed(farm, "zanahoria")
        farm = FarmGameEngine.onTileTapped(farm, 1, nowEpochMs = 1_000L)

        val ticked = FarmGameEngine.tick(farm, 10f, nowEpochMs = 11_000L, random = Random(4))
        assertEquals(11.5f, ticked.tiles[0].elapsedSeconds, 0.01f) // +15% navideño
        assertEquals(10.0f, ticked.tiles[1].elapsedSeconds, 0.01f) // zanahoria normal sin bono
    }

    @Test
    fun reindeerSurpriseGiftRespects90sSpawn45sExpiry4PercentSolAnd5SolesDailySafeCap() {
        var state = FarmGameEngine.createNewGame(nowEpochMs = 1_000L, random = Random(1)).copy(
            level = 3,
            coins = 100L,
            soles = 10,
            ownedPets = setOf(PetType.FESTIVE_REINDEER),
            equippedPets = listOf(PetType.FESTIVE_REINDEER),
            petCooldowns = mapOf(PetType.FESTIVE_REINDEER to 90f)
        )

        // A los 90s aparece exactamente 1 Regalo Sorpresa con 45s de vida
        state = FarmGameEngine.tick(state, 90f, nowEpochMs = 91_000L, random = Random(2))
        assertNotNull(state.activeSurpriseGift)
        assertEquals(45, state.activeSurpriseGift!!.remainingSecondsInt)
        val firstGiftId = state.activeSurpriseGift!!.id

        // Si se espera 45s sin tocarlo, desaparece automáticamente
        val expired = FarmGameEngine.tick(state, 45f, nowEpochMs = 136_000L, random = Random(3))
        assertNull(expired.activeSurpriseGift)

        // Si un regalo sigue activo y el cooldown vuelve a disparar, NO se reemplaza ni acumula (máx. 1)
        val stillOne = FarmGameEngine.tick(
            state.copy(petCooldowns = mapOf(PetType.FESTIVE_REINDEER to 5f)),
            5f,
            nowEpochMs = 96_000L,
            random = Random(4)
        )
        assertEquals(firstGiftId, stillOne.activeSurpriseGift!!.id)

        // Con un Random determinista que devuelve 0.01 (< 0.04), gana 1 Sol hasta el tope diario de 5
        val luckyRandom = object : Random() {
            override fun nextBits(bitCount: Int): Int = 0
            override fun nextDouble(): Double = 0.01
        }
        var cappedState = state.copy(soles = 10, coins = 100L, reindeerSolesEarnedToday = 0)
        repeat(5) {
            cappedState = cappedState.copy(activeSurpriseGift = SurpriseGiftPickup(id = 100L + it, remainingSeconds = 45f))
            cappedState = FarmGameEngine.collectSurpriseGift(cappedState, nowEpochMs = 200_000L + it, random = luckyRandom)
        }
        assertEquals(15, cappedState.soles)
        assertEquals(5, cappedState.reindeerSolesEarnedToday)
        assertEquals(100L, cappedState.coins)

        // El 6.º regalo del día, incluso con 0.01 (< 4%), DEBE dar solo Coins por el tope de 5 Soles/día
        val expectedCoins = cappedState.reindeerGiftCoinsReward
        cappedState = cappedState.copy(activeSurpriseGift = SurpriseGiftPickup(id = 200L, remainingSeconds = 45f))
        cappedState = FarmGameEngine.collectSurpriseGift(cappedState, nowEpochMs = 205_000L, random = luckyRandom)
        assertEquals(15, cappedState.soles) // sin Sol extra
        assertEquals(5, cappedState.reindeerSolesEarnedToday)
        assertEquals(100L + expectedCoins, cappedState.coins)

        // Adelantar fecha del celular +2 días sin reiniciar NO reinicia el tope de 5 Soles/día ni los boletos
        val cheatDelta = SafeTimeManager.computeSafeDelta(
            lastElapsedRealtimeMs = 10_000L,
            lastWallClockTimeMs = 1_700_000_000_000L,
            currentElapsedRealtimeMs = 15_000L,
            currentWallClockTimeMs = 1_700_000_000_000L + 2L * 86_400_000L
        )
        val afterCheat = FarmGameEngine.applySafeOfflineProgress(
            cappedState.copy(christmasTickets = 0),
            cheatDelta,
            nowMonotonicMs = 15_000L
        )
        assertEquals(5, afterCheat.reindeerSolesEarnedToday)
        assertEquals(0, afterCheat.christmasTickets)

        // Tras 24h reales (86,400s), el tope vuelve a 0/5 y los boletos vuelven a 3
        val nextDay = FarmGameEngine.tick(afterCheat, 86_400f, nowEpochMs = 86_415_000L, random = Random(9))
        assertEquals(0, nextDay.reindeerSolesEarnedToday)
        assertEquals(3, nextDay.christmasTickets)

        // Persistencia JSON completa
        val withGift = nextDay.copy(
            activeSurpriseGift = SurpriseGiftPickup(id = 777L, remainingSeconds = 30f),
            reindeerSolesEarnedToday = 2,
            seedBag = mapOf("jengibre" to 3, "baya_escarcha" to 2, "pino_cristal" to 1)
        )
        val decoded = GameStateCodec.decode(GameStateCodec.encode(withGift))
        assertNotNull(decoded)
        assertEquals(2, decoded!!.reindeerSolesEarnedToday)
        assertEquals(777L, decoded.activeSurpriseGift!!.id)
        assertEquals(3, decoded.seedBag["jengibre"])
        assertEquals(2, decoded.seedBag["baya_escarcha"])
        assertTrue(PetType.FESTIVE_REINDEER in decoded.ownedPets)
    }

    @Test
    fun crystalPineGrowsTwiceAsFastInSnowAndMeteorShower() {
        var base = FarmGameEngine.createNewGame(nowEpochMs = 1_000L, random = Random(3))
            .copy(seedBag = mapOf("pino_cristal" to 2), selectedSeedId = "pino_cristal")
        base = FarmGameEngine.onTileTapped(base, 0, nowEpochMs = 1_000L)

        val snowy = FarmGameEngine.tick(
            base.copy(weather = WeatherState(WeatherType.SNOW, 100f)),
            deltaSeconds = 10f,
            nowEpochMs = 11_000L,
            random = Random(3)
        )
        assertEquals(17f, snowy.tiles[0].elapsedSeconds, 0.01f)

        val meteor = FarmGameEngine.tick(
            base.copy(weather = WeatherState(WeatherType.METEOR_SHOWER, 100f)),
            deltaSeconds = 10f,
            nowEpochMs = 11_000L,
            random = Random(3)
        )
        assertEquals(40f, meteor.tiles[0].elapsedSeconds, 0.01f)
    }
}
