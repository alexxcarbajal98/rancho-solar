package com.granjapixel.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.granjapixel.domain.model.ActiveTool
import com.granjapixel.presentation.ui.components.AudioSettingsModal
import com.granjapixel.presentation.ui.components.BottomHudOverlay
import com.granjapixel.presentation.ui.components.ChristmasFairModal
import com.granjapixel.presentation.ui.components.DailyMissionsModal
import com.granjapixel.presentation.ui.components.FarmExpansionsModal
import com.granjapixel.presentation.ui.components.FarmWorldViewport
import com.granjapixel.presentation.ui.components.FishingMiniGameDialog
import com.granjapixel.presentation.ui.components.HarvestInventoryModal
import com.granjapixel.presentation.ui.components.MemoryMiniGameDialog
import com.granjapixel.presentation.ui.components.MiniGamesHubModal
import com.granjapixel.presentation.ui.components.OfflineProgressModal
import com.granjapixel.presentation.ui.components.PetsModal
import com.granjapixel.presentation.ui.components.RotatingShopModal
import com.granjapixel.presentation.ui.components.SeedSelectorStrip
import com.granjapixel.presentation.ui.components.ToolsSprinklersModal
import com.granjapixel.presentation.ui.components.TopHudBar
import com.granjapixel.presentation.ui.theme.ParchmentPanel
import com.granjapixel.presentation.ui.theme.ParchmentText
import com.granjapixel.presentation.ui.theme.WoodPanel
import com.granjapixel.presentation.viewmodel.FarmGameViewModel
import kotlinx.coroutines.delay

private enum class ActiveModal {
    NONE,
    SHOP,
    INVENTORY,
    TOOLS,
    PETS,
    UPGRADES,
    MISSIONS,
    CHRISTMAS_FAIR,
    MINIGAMES_HUB,
    FISHING_MINIGAME,
    MEMORY_MINIGAME,
    AUDIO_SETTINGS
}

@Composable
fun FarmTycoonScreen(viewModel: FarmGameViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val audioSettings by viewModel.audioSettings.collectAsStateWithLifecycle()
    var activeModal by remember { mutableStateOf(ActiveModal.NONE) }
    var seedDrawerOpen by remember { mutableStateOf(false) }

    // Cambia suavemente la música entre bgm_rancho y bgm_navidad al abrir/cerrar la Feria Navideña
    LaunchedEffect(activeModal) {
        viewModel.onSetChristmasFairOpen(activeModal == ActiveModal.CHRISTMAS_FAIR)
    }

    LaunchedEffect(state.statusBanner) {
        val msg = state.statusBanner
        if (msg != null) {
            delay(if (msg.contains("hora del dispositivo")) 5000L else 2800L)
            viewModel.onClearStatusBanner()
        }
    }

    fun openModal(target: ActiveModal) {
        viewModel.onPlayUiClick()
        seedDrawerOpen = false
        activeModal = target
    }

    fun closeModal() {
        viewModel.onPlayUiClick()
        activeModal = ActiveModal.NONE
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Mundo Top-Down 3/4 con estaciones tocables (Baúl=Inventario, Puesto=Tienda, Cobertizo=Herramientas, Estanque=Pesca)
        FarmWorldViewport(
            state = state,
            onTileTap = { idx ->
                seedDrawerOpen = false
                viewModel.onTileTapped(idx)
            },
            onOpenInventory = { openModal(ActiveModal.INVENTORY) },
            onOpenShop = { openModal(ActiveModal.SHOP) },
            onOpenTools = { openModal(ActiveModal.TOOLS) },
            onOpenFishing = { openModal(ActiveModal.FISHING_MINIGAME) },
            onCollectGoldenEgg = viewModel::onCollectGoldenEgg,
            onCollectSurpriseGift = viewModel::onCollectSurpriseGift
        )

        // 2. Capa HUD horizontal
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            TopHudBar(
                state = state,
                isAudioMuted = !audioSettings.musicEnabled && !audioSettings.sfxEnabled,
                onOpenShop = { openModal(ActiveModal.SHOP) },
                onOpenMissions = { openModal(ActiveModal.MISSIONS) },
                onOpenChristmasFair = { openModal(ActiveModal.CHRISTMAS_FAIR) },
                onOpenAudioSettings = { openModal(ActiveModal.AUDIO_SETTINGS) },
                modifier = Modifier.align(Alignment.TopCenter)
            )

            state.statusBanner?.let { banner ->
                ParchmentPanel(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 48.dp),
                    cornerRadius = 8.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = banner,
                        color = ParchmentText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            if (state.activeTool == ActiveTool.PLACE_SPRINKLER && state.selectedSprinklerType != null) {
                WoodPanel(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 54.dp),
                    highlighted = true,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "💧 Toca una casilla vacía para colocar ${state.selectedSprinklerType!!.displayName}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        ParchmentPanel(
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 3.dp),
                            onClick = { viewModel.onSelectTool(ActiveTool.PLANT) }
                        ) {
                            Text("Cancelar", color = ParchmentText, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            } else if (seedDrawerOpen) {
                SeedSelectorStrip(
                    state = state,
                    onSelectSeed = { id ->
                        viewModel.onSelectSeed(id)
                        seedDrawerOpen = false
                    },
                    onOpenShop = { openModal(ActiveModal.SHOP) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 54.dp)
                )
            }

            BottomHudOverlay(
                state = state,
                seedDrawerOpen = seedDrawerOpen,
                onToggleSeedDrawer = {
                    viewModel.onPlayUiClick()
                    seedDrawerOpen = !seedDrawerOpen
                    if (seedDrawerOpen) viewModel.onSelectTool(ActiveTool.PLANT)
                },
                onOpenTools = { openModal(ActiveModal.TOOLS) },
                onOpenPets = { openModal(ActiveModal.PETS) },
                onOpenShop = { openModal(ActiveModal.SHOP) },
                onOpenChristmasFair = { openModal(ActiveModal.CHRISTMAS_FAIR) },
                onOpenMiniGames = { openModal(ActiveModal.MINIGAMES_HUB) },
                onOpenMissions = { openModal(ActiveModal.MISSIONS) },
                onOpenUpgrades = { openModal(ActiveModal.UPGRADES) },
                onSelectWaterTool = {
                    seedDrawerOpen = false
                    viewModel.onSelectTool(
                        if (state.activeTool == ActiveTool.WATER) ActiveTool.PLANT else ActiveTool.WATER
                    )
                },
                onSelectShovelTool = {
                    seedDrawerOpen = false
                    viewModel.onSelectTool(
                        if (state.activeTool == ActiveTool.SHOVEL) ActiveTool.PLANT else ActiveTool.SHOVEL
                    )
                },
                onOpenInventory = { openModal(ActiveModal.INVENTORY) },
                onQuickSellAll = viewModel::onSellAllCrops,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        // 3. Modales rústicos, Minijuegos y Feria Navideña
        when (activeModal) {
            ActiveModal.NONE -> Unit
            ActiveModal.SHOP -> RotatingShopModal(
                state = state,
                onBuySeed = viewModel::onBuySeed,
                onDismiss = ::closeModal
            )
            ActiveModal.INVENTORY -> HarvestInventoryModal(
                state = state,
                onSellOne = viewModel::onSellCrop,
                onSellAll = viewModel::onSellAllCrops,
                onDismiss = ::closeModal
            )
            ActiveModal.TOOLS -> ToolsSprinklersModal(
                state = state,
                onBuySprinkler = viewModel::onBuySprinkler,
                onPlaceSprinkler = { type ->
                    viewModel.onSelectSprinklerToPlace(type)
                    activeModal = ActiveModal.NONE
                },
                onDismiss = ::closeModal
            )
            ActiveModal.PETS -> PetsModal(
                state = state,
                onBuyEgg = viewModel::onBuyEgg,
                onHatchEgg = viewModel::onHatchEgg,
                onUnlockSecondIncubatorSlot = viewModel::onUnlockSecondIncubatorSlot,
                onUnlockThirdPetSlot = viewModel::onUnlockThirdPetSlot,
                onToggleEquip = viewModel::onToggleEquipPet,
                onDismiss = {
                    viewModel.onClearHatchOutcome()
                    closeModal()
                }
            )
            ActiveModal.UPGRADES -> FarmExpansionsModal(
                state = state,
                onBuyExpansion = viewModel::onBuyFarmExpansion,
                onDismiss = ::closeModal
            )
            ActiveModal.MISSIONS -> DailyMissionsModal(
                state = state,
                onClaimMission = viewModel::onClaimDailyMission,
                onClaimBonusChest = viewModel::onClaimDailyBonusChest,
                onDismiss = ::closeModal
            )
            ActiveModal.CHRISTMAS_FAIR -> ChristmasFairModal(
                state = state,
                onBuyTicket = viewModel::onBuyChristmasTicket,
                onConsumeTicket = viewModel::onConsumeChristmasTicket,
                onFinishMinigame = viewModel::onFinishChristmasMinigame,
                onClearOutcome = viewModel::onClearMinigameOutcome,
                onBuyChristmasSeed = viewModel::onBuyChristmasShopSeed,
                onBuyEgg = viewModel::onBuyEgg,
                onHatchEgg = viewModel::onHatchEgg,
                onToggleEquipPet = viewModel::onToggleEquipPet,
                onClearHatchOutcome = viewModel::onClearHatchOutcome,
                onOpenMemoryMiniGame = { openModal(ActiveModal.MEMORY_MINIGAME) },
                onUiClick = viewModel::onPlayUiClick,
                onDismiss = {
                    viewModel.onClearMinigameOutcome()
                    viewModel.onClearHatchOutcome()
                    closeModal()
                }
            )
            ActiveModal.MINIGAMES_HUB -> MiniGamesHubModal(
                state = state,
                onOpenFishing = { openModal(ActiveModal.FISHING_MINIGAME) },
                onOpenMemory = { openModal(ActiveModal.MEMORY_MINIGAME) },
                onDismiss = ::closeModal
            )
            ActiveModal.FISHING_MINIGAME -> FishingMiniGameDialog(
                state = state,
                onConsumeCast = viewModel::onConsumeFishingCast,
                onFinishFishing = viewModel::onFinishFishingMiniGame,
                onClearOutcome = viewModel::onClearFishingOutcome,
                onDismiss = {
                    viewModel.onClearFishingOutcome()
                    closeModal()
                }
            )
            ActiveModal.MEMORY_MINIGAME -> MemoryMiniGameDialog(
                state = state,
                onConsumePlay = viewModel::onConsumeMemoryPlay,
                onPlayCardFlipSfx = viewModel::onPlayUiClick,
                onPlayMatchSfx = viewModel::onPlayHarvestMatchSfx,
                onFinishMemory = viewModel::onFinishMemoryMiniGame,
                onClearOutcome = viewModel::onClearMemoryOutcome,
                onDismiss = {
                    viewModel.onClearMemoryOutcome()
                    closeModal()
                }
            )
            ActiveModal.AUDIO_SETTINGS -> AudioSettingsModal(
                settings = audioSettings,
                onToggleMusic = viewModel::onToggleMusic,
                onToggleSfx = viewModel::onToggleSfx,
                onDismiss = ::closeModal
            )
        }

        // 4. Resumen de progreso offline
        state.offlineSummary?.let { summary ->
            OfflineProgressModal(
                summary = summary,
                onDismiss = viewModel::onDismissOfflineSummary
            )
        }

        // 5. Splash ligero de bienvenida con el título oficial "Rancho Solar"
        var showSplash by remember { mutableStateOf(true) }
        LaunchedEffect(Unit) {
            delay(1600L)
            showSplash = false
        }
        if (showSplash) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                WoodPanel(
                    highlighted = true,
                    cornerRadius = 14.dp,
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                    onClick = { showSplash = false }
                ) {
                    Text(
                        text = "☀ RANCHO SOLAR ☀",
                        color = Color(0xFFFFF4C2),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}
