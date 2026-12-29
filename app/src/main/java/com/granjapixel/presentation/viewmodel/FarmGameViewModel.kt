package com.granjapixel.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.granjapixel.audio.AudioManager
import com.granjapixel.audio.AudioSettings
import com.granjapixel.audio.BgmTrack
import com.granjapixel.audio.SfxType
import com.granjapixel.data.GameRepository
import com.granjapixel.data.SafeTimeManager
import com.granjapixel.domain.engine.FarmGameEngine
import com.granjapixel.domain.model.ActiveTool
import com.granjapixel.domain.model.ChristmasMinigameType
import com.granjapixel.domain.model.EggType
import com.granjapixel.domain.model.FishingTargetType
import com.granjapixel.domain.model.GameState
import com.granjapixel.domain.model.PetType
import com.granjapixel.domain.model.SprinklerType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * ViewModel principal integrado con [SafeTimeManager] y [AudioManager]:
 * - Usa SystemClock.elapsedRealtime() para el bucle en vivo y el progreso offline.
 * - Protege cultivos, aspersores, tienda, incubadora, misiones, boletos y tope del Reno.
 * - Gestiona SFX de baja latencia (SoundPool) y música de fondo (bgm_rancho / bgm_navidad).
 */
class FarmGameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(application)
    private val safeTimeManager = SafeTimeManager(application)
    private val audioManager = AudioManager(application)

    private val _state = MutableStateFlow(loadOrCreateGame())
    val state: StateFlow<GameState> = _state.asStateFlow()

    val audioSettings: StateFlow<AudioSettings> = audioManager.settings

    init {
        audioManager.playBgm(BgmTrack.RANCHO)
        startGameLoop()
    }

    private fun loadOrCreateGame(): GameState {
        val nowMonotonic = safeTimeManager.currentElapsedRealtimeMs()
        val saved = repository.load()
        if (saved == null) {
            safeTimeManager.saveCheckpoint()
            val fresh = FarmGameEngine.createNewGame(nowMonotonic)
            repository.save(fresh)
            return fresh
        }
        val safeDelta = safeTimeManager.consumeOfflineDelta()
        val restored = FarmGameEngine.applySafeOfflineProgress(
            savedState = saved,
            timeDelta = safeDelta,
            nowMonotonicMs = nowMonotonic
        )
        repository.save(restored)
        return restored
    }

    private fun startGameLoop() {
        viewModelScope.launch {
            var lastTickElapsedMs = safeTimeManager.currentElapsedRealtimeMs()
            var ticksSinceSave = 0
            while (isActive) {
                delay(TICK_MS)
                val nowElapsedMs = safeTimeManager.currentElapsedRealtimeMs()
                val deltaSec = ((nowElapsedMs - lastTickElapsedMs).coerceIn(0L, 2_000L)) / 1000f
                lastTickElapsedMs = nowElapsedMs

                if (deltaSec > 0f) {
                    _state.update { current ->
                        FarmGameEngine.tick(current, deltaSec, nowElapsedMs)
                    }
                }
                ticksSinceSave++
                if (ticksSinceSave >= 20) { // autoguardado cada ~5s
                    persistCheckpoint()
                    ticksSinceSave = 0
                }
            }
        }
    }

    fun onAppResumed() {
        audioManager.onResume()
        val safeDelta = safeTimeManager.consumeOfflineDelta()
        if (safeDelta.clockTampered || safeDelta.deltaMs >= 1_000L) {
            val nowMonotonic = safeTimeManager.currentElapsedRealtimeMs()
            _state.update { current ->
                FarmGameEngine.applySafeOfflineProgress(
                    savedState = current,
                    timeDelta = safeDelta,
                    nowMonotonicMs = nowMonotonic
                )
            }
            repository.save(_state.value)
        }
    }

    /**
     * Llamado en onPause y onStop: pausa la música y guarda checkpoint de SafeTimeManager.
     */
    fun onAppBackgrounded() {
        audioManager.onPause()
        persistCheckpoint()
    }

    fun onSetChristmasFairOpen(isOpen: Boolean) {
        audioManager.playBgm(if (isOpen) BgmTrack.NAVIDAD else BgmTrack.RANCHO)
    }

    fun onToggleMusic() = audioManager.toggleMusic()

    fun onToggleSfx() = audioManager.toggleSfx()

    fun onPlayUiClick() = audioManager.playSfx(SfxType.UI_CLICK)

    private fun persistCheckpoint() {
        val nowElapsed = safeTimeManager.currentElapsedRealtimeMs()
        val nowWall = safeTimeManager.currentWallClockTimeMs()
        safeTimeManager.saveCheckpoint(elapsedRealtimeMs = nowElapsed, wallClockTimeMs = nowWall)
        val snapshot = _state.value.copy(lastSavedEpochMs = nowElapsed)
        _state.value = snapshot
        repository.save(snapshot)
    }

    private fun mutateAndSave(
        transform: (GameState, Long) -> GameState,
        onAfter: (before: GameState, after: GameState) -> Unit = { _, _ -> }
    ) {
        val before = _state.value
        val nowElapsed = safeTimeManager.currentElapsedRealtimeMs()
        val after = transform(before, nowElapsed).copy(lastSavedEpochMs = nowElapsed)
        _state.value = after
        safeTimeManager.saveCheckpoint(elapsedRealtimeMs = nowElapsed)
        repository.save(after)
        onAfter(before, after)
    }

    fun onTileTapped(tileIndex: Int) = mutateAndSave(
        transform = { s, now -> FarmGameEngine.onTileTapped(s, tileIndex, now) },
        onAfter = { before, after ->
            val beforeTile = before.tiles.getOrNull(tileIndex)
            val afterTile = after.tiles.getOrNull(tileIndex)
            when {
                after.totalHarvests > before.totalHarvests -> {
                    val harvestedMutated = after.harvestedInventory.lastOrNull()?.mutations?.isNotEmpty() == true
                    audioManager.playSfx(if (harvestedMutated) SfxType.MUTATION else SfxType.HARVEST)
                    if (after.soles > before.soles) {
                        audioManager.playSfx(SfxType.SOL)
                    }
                }
                beforeTile?.seedId == null && afterTile?.seedId != null -> {
                    audioManager.playSfx(SfxType.PLANT)
                }
                else -> {
                    audioManager.playSfx(SfxType.UI_CLICK)
                }
            }
        }
    )

    fun onSelectTool(tool: ActiveTool) = mutateAndSave(
        transform = { s, _ -> FarmGameEngine.selectTool(s, tool) },
        onAfter = { _, _ -> audioManager.playSfx(SfxType.UI_CLICK) }
    )

    fun onSelectSeed(seedId: String) = mutateAndSave(
        transform = { s, _ -> FarmGameEngine.selectSeed(s, seedId) },
        onAfter = { _, _ -> audioManager.playSfx(SfxType.UI_CLICK) }
    )

    fun onBuySeed(seedId: String, quantity: Int = 1) = mutateAndSave(
        transform = { s, _ -> FarmGameEngine.buySeedFromShop(s, seedId, quantity) },
        onAfter = { before, after ->
            audioManager.playSfx(if (after.coins < before.coins) SfxType.COINS else SfxType.UI_CLICK)
        }
    )

    fun onBuySprinkler(type: SprinklerType) = mutateAndSave(
        transform = { s, _ -> FarmGameEngine.buySprinklerFromShop(s, type) },
        onAfter = { before, after ->
            val bought = after.coins < before.coins || after.soles < before.soles
            audioManager.playSfx(if (bought) SfxType.COINS else SfxType.UI_CLICK)
        }
    )

    fun onSelectSprinklerToPlace(type: SprinklerType) = mutateAndSave(
        transform = { s, _ -> FarmGameEngine.selectSprinklerToPlace(s, type) },
        onAfter = { _, _ -> audioManager.playSfx(SfxType.UI_CLICK) }
    )

    fun onBuyEgg(eggType: EggType) = mutateAndSave(
        transform = { s, _ -> FarmGameEngine.buyEggForIncubator(s, eggType) },
        onAfter = { before, after ->
            audioManager.playSfx(if (after.incubatorEggs.size > before.incubatorEggs.size) SfxType.SOL else SfxType.UI_CLICK)
        }
    )

    fun onHatchEgg(eggId: Long) = mutateAndSave(
        transform = { s, _ -> FarmGameEngine.hatchIncubatorEgg(s, eggId) },
        onAfter = { before, after ->
            if (after.incubatorEggs.size < before.incubatorEggs.size) {
                audioManager.playSfx(SfxType.EGG_HATCH)
                if (after.soles > before.soles) {
                    audioManager.playSfx(SfxType.SOL)
                }
            }
        }
    )

    fun onUnlockSecondIncubatorSlot() = mutateAndSave(
        transform = { s, _ -> FarmGameEngine.unlockSecondIncubatorSlot(s) },
        onAfter = { before, after ->
            audioManager.playSfx(if (after.incubatorSlotsUnlocked > before.incubatorSlotsUnlocked) SfxType.SOL else SfxType.UI_CLICK)
        }
    )

    fun onUnlockThirdPetSlot() = mutateAndSave(
        transform = { s, _ -> FarmGameEngine.unlockThirdPetEquipSlot(s) },
        onAfter = { before, after ->
            audioManager.playSfx(if (after.petEquipSlotsUnlocked > before.petEquipSlotsUnlocked) SfxType.SOL else SfxType.UI_CLICK)
        }
    )

    fun onToggleEquipPet(pet: PetType) = mutateAndSave(
        transform = { s, _ -> FarmGameEngine.toggleEquipPet(s, pet) },
        onAfter = { _, _ -> audioManager.playSfx(SfxType.UI_CLICK) }
    )

    fun onCollectGoldenEgg(pickupId: Long) = mutateAndSave(
        transform = { s, _ -> FarmGameEngine.collectGoldenEggPickup(s, pickupId) },
        onAfter = { before, after ->
            if (after.coins > before.coins) audioManager.playSfx(SfxType.COINS)
        }
    )

    fun onClaimDailyMission(missionId: String) = mutateAndSave(
        transform = { s, _ -> FarmGameEngine.claimDailyMission(s, missionId) },
        onAfter = { before, after ->
            if (after.soles > before.soles) audioManager.playSfx(SfxType.SOL)
        }
    )

    fun onClaimDailyBonusChest() = mutateAndSave(
        transform = { s, _ -> FarmGameEngine.claimDailyBonusChest(s) },
        onAfter = { before, after ->
            if (after.soles > before.soles) {
                audioManager.playSfx(SfxType.SOL)
                audioManager.playSfx(SfxType.COINS)
            }
        }
    )

    fun onBuyFarmExpansion() = mutateAndSave(
        transform = { s, _ -> FarmGameEngine.buyFarmExpansion(s) },
        onAfter = { before, after ->
            audioManager.playSfx(if (after.expansionLevel > before.expansionLevel) SfxType.SOL else SfxType.UI_CLICK)
        }
    )

    fun onBuyChristmasTicket() = mutateAndSave(
        transform = { s, _ -> FarmGameEngine.buyChristmasTicket(s) },
        onAfter = { before, after ->
            audioManager.playSfx(if (after.christmasTickets > before.christmasTickets) SfxType.COINS else SfxType.UI_CLICK)
        }
    )

    fun onBuyChristmasShopSeed(seedId: String, quantity: Int = 1) = mutateAndSave(
        transform = { s, _ -> FarmGameEngine.buyChristmasShopSeed(s, seedId, quantity) },
        onAfter = { before, after ->
            audioManager.playSfx(if (after.coins < before.coins) SfxType.COINS else SfxType.UI_CLICK)
        }
    )

    fun onCollectSurpriseGift() = mutateAndSave(
        transform = { s, now -> FarmGameEngine.collectSurpriseGift(s, nowEpochMs = now) },
        onAfter = { before, after ->
            if (before.activeSurpriseGift != null && after.activeSurpriseGift == null) {
                audioManager.playSfx(SfxType.GIFT_OPEN)
                if (after.soles > before.soles) {
                    audioManager.playSfx(SfxType.SOL)
                } else if (after.coins > before.coins) {
                    audioManager.playSfx(SfxType.COINS)
                }
            }
        }
    )

    fun onConsumeChristmasTicket(gameType: ChristmasMinigameType) = mutateAndSave(
        transform = { s, _ -> FarmGameEngine.consumeChristmasTicket(s, gameType) },
        onAfter = { _, _ -> audioManager.playSfx(SfxType.UI_CLICK) }
    )

    fun onFinishChristmasMinigame(
        gameType: ChristmasMinigameType,
        score: Int
    ) = mutateAndSave(
        transform = { s, _ -> FarmGameEngine.finishChristmasMinigame(s, gameType, score) },
        onAfter = { _, after ->
            if (after.lastMinigameOutcome?.won == true) {
                audioManager.playSfx(SfxType.GIFT_OPEN)
            } else {
                audioManager.playSfx(SfxType.COINS)
            }
        }
    )

    fun onClearMinigameOutcome() {
        _state.update { FarmGameEngine.clearMinigameOutcome(it) }
    }

    fun onPlayHarvestMatchSfx() = audioManager.playSfx(SfxType.HARVEST)

    fun onConsumeFishingCast() = mutateAndSave(
        transform = { s, _ -> FarmGameEngine.consumeFishingCast(s) },
        onAfter = { _, _ -> audioManager.playSfx(SfxType.UI_CLICK) }
    )

    fun onFinishFishingMiniGame(
        targetType: FishingTargetType,
        caught: Boolean
    ) = mutateAndSave(
        transform = { s, _ -> FarmGameEngine.finishFishingMiniGame(s, targetType, caught) },
        onAfter = { _, after ->
            val outcome = after.lastFishingOutcome ?: return@mutateAndSave
            if (outcome.caught) {
                if (outcome.targetType == FishingTargetType.COMMON) {
                    audioManager.playSfx(SfxType.COINS)
                } else {
                    audioManager.playSfx(SfxType.GIFT_OPEN)
                    audioManager.playSfx(SfxType.COINS)
                }
                if (outcome.solesGained > 0) {
                    audioManager.playSfx(SfxType.SOL)
                }
            } else {
                audioManager.playSfx(SfxType.UI_CLICK)
            }
        }
    )

    fun onClearFishingOutcome() {
        _state.update { FarmGameEngine.clearFishingOutcome(it) }
    }

    fun onConsumeMemoryPlay() = mutateAndSave(
        transform = { s, _ -> FarmGameEngine.consumeMemoryPlay(s) },
        onAfter = { _, _ -> audioManager.playSfx(SfxType.UI_CLICK) }
    )

    fun onFinishMemoryMiniGame(
        won: Boolean,
        moves: Int,
        remainingSeconds: Int
    ) = mutateAndSave(
        transform = { s, _ -> FarmGameEngine.finishMemoryMiniGame(s, won, moves, remainingSeconds) },
        onAfter = { _, after ->
            val outcome = after.lastMemoryOutcome ?: return@mutateAndSave
            if (outcome.won) {
                audioManager.playSfx(SfxType.GIFT_OPEN)
                audioManager.playSfx(SfxType.COINS)
                if (outcome.solesGained > 0) {
                    audioManager.playSfx(SfxType.SOL)
                }
            } else {
                audioManager.playSfx(SfxType.COINS)
            }
        }
    )

    fun onClearMemoryOutcome() {
        _state.update { FarmGameEngine.clearMemoryOutcome(it) }
    }

    fun onClearHatchOutcome() {
        _state.update { FarmGameEngine.clearHatchOutcome(it) }
    }

    fun onSellCrop(instanceId: Long) = mutateAndSave(
        transform = { s, _ -> FarmGameEngine.sellHarvestedCrop(s, instanceId) },
        onAfter = { before, after ->
            if (after.coins > before.coins) audioManager.playSfx(SfxType.COINS)
        }
    )

    fun onSellAllCrops() = mutateAndSave(
        transform = { s, _ -> FarmGameEngine.sellAllHarvestedCrops(s) },
        onAfter = { before, after ->
            if (after.coins > before.coins) audioManager.playSfx(SfxType.COINS)
        }
    )

    fun onDismissOfflineSummary() {
        audioManager.playSfx(SfxType.UI_CLICK)
        _state.update { FarmGameEngine.dismissOfflineSummary(it) }
    }

    fun onClearStatusBanner() {
        _state.update { FarmGameEngine.clearStatusBanner(it) }
    }

    override fun onCleared() {
        persistCheckpoint()
        audioManager.release()
        super.onCleared()
    }

    companion object {
        private const val TICK_MS = 250L
    }
}
