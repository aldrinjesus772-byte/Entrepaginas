package com.example

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.GameViewModel
import com.example.game.engine.WorldCanvas
import com.example.game.model.GameScreenMode
import com.example.ui.components.PixelDialogueOverlay
import com.example.ui.screens.AlbumModal
import com.example.ui.screens.EndingScreen
import com.example.ui.screens.GameHud
import com.example.ui.screens.MicroMemoryModal
import com.example.ui.screens.PauseModal
import com.example.ui.screens.SettingsModal
import com.example.ui.screens.TitleScreen
import com.example.ui.screens.WorldSelectModal
import com.example.ui.theme.EntrePaginasTheme
import com.example.ui.theme.EspressoDeep

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Lock horizontal landscape gameplay as requested
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(EspressoDeep.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(EspressoDeep.toArgb())
        )
        setContent {
            EntrePaginasTheme {
                EntrePaginasApp(viewModel = viewModel)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.onAppBackgrounded()
    }

    override fun onResume() {
        super.onResume()
        viewModel.onAppForegrounded()
    }
}

@Composable
fun EntrePaginasApp(viewModel: GameViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(
        enabled = uiState.screenMode == GameScreenMode.PLAYING &&
            !uiState.isPaused &&
            !uiState.albumOpen &&
            !uiState.worldSelectOpen &&
            !uiState.settingsOpen &&
            uiState.activeMicroMemory == null
    ) {
        viewModel.setPaused(true)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EspressoDeep)
    ) {
        when (uiState.screenMode) {
            GameScreenMode.TITLE_MENU -> {
                TitleScreen(
                    hasProgress = uiState.saveState.hasSavedProgress,
                    completionPercent = uiState.stats.completionPercent,
                    onStart = { reset -> viewModel.startGame(reset) },
                    onOpenAlbum = { viewModel.openAlbum(unlockAll = uiState.saveState.storyCompleted) },
                    onOpenWorlds = { viewModel.openWorldSelect() },
                    onOpenSettings = { viewModel.openSettings() }
                )
            }

            GameScreenMode.PLAYING -> {
                WorldCanvas(
                    engine = viewModel.engine,
                    shaderPreset = uiState.saveState.shaderPreset,
                    modifier = Modifier.fillMaxSize()
                )
                GameHud(
                    zoneId = uiState.currentZone,
                    saveState = uiState.saveState,
                    stats = uiState.stats,
                    muted = uiState.muted,
                    prompt = uiState.prompt,
                    dialogue = uiState.dialogue,
                    showTouchControls = uiState.showTouchControls,
                    onToggleTouchControls = { viewModel.toggleTouchControls() },
                    onToggleMute = { viewModel.toggleMute() },
                    onOpenAlbum = { viewModel.openAlbum(unlockAll = false) },
                    onPause = { viewModel.setPaused(true) },
                    onLeftChanged = { viewModel.engine.controls.left = it },
                    onRightChanged = { viewModel.engine.controls.right = it },
                    onRunChanged = { viewModel.engine.controls.run = it },
                    onJumpPressed = { viewModel.engine.triggerJumpPressed() },
                    onJumpReleased = { viewModel.engine.triggerJumpReleased() },
                    onInteractPressed = { viewModel.engine.triggerInteract() },
                    onMeowPressed = { viewModel.engine.triggerMeow() }
                )
                PixelDialogueOverlay(
                    dialogue = uiState.dialogue,
                    hasQueuedNext = uiState.dialogueQueueCount > 0,
                    onAdvanceSound = { viewModel.soundEngine.playInteract() },
                    onDialogueFinished = { viewModel.advanceDialogue() }
                )
            }

            GameScreenMode.ENDING -> {
                EndingScreen(
                    finalHiddenMemory = uiState.memories.find { it.id == "mem-final-hidden" },
                    stats = uiState.stats,
                    onOpenCompleteAlbum = {
                        viewModel.openAlbum(unlockAll = true, highlightId = "mem-final-hidden")
                    },
                    onPlayAgain = { viewModel.startGame(reset = true) }
                )
            }
        }

        // Playable Zone 4 Micro-Memory modal
        uiState.activeMicroMemory?.let { session ->
            MicroMemoryModal(
                session = session,
                onInteractSound = { viewModel.soundEngine.playInteract() },
                onPageSound = { viewModel.soundEngine.playAlbumOpen() },
                onCompleteSound = { viewModel.soundEngine.playCollectPhoto() },
                onComplete = { viewModel.completeMicroMemory() }
            )
        }

        // Pause scroll overlay
        if (uiState.screenMode == GameScreenMode.PLAYING && uiState.isPaused && !uiState.albumOpen && !uiState.worldSelectOpen && !uiState.settingsOpen) {
            PauseModal(
                stats = uiState.stats,
                onResume = { viewModel.setPaused(false) },
                onOpenAlbum = { viewModel.openAlbum(unlockAll = false) },
                onOpenWorlds = { viewModel.openWorldSelect() },
                onOpenSettings = { viewModel.openSettings() },
                onReturnTitle = { viewModel.returnToTitle() }
            )
        }

        // World Selector Carousel ("Selecciona un Mundo")
        if (uiState.worldSelectOpen) {
            WorldSelectModal(
                currentZone = uiState.currentZone,
                saveState = uiState.saveState,
                onSelectZone = { viewModel.travelToZone(it) },
                onClose = { viewModel.closeWorldSelect() }
            )
        }

        // Settings & Controls parchment modal ("Configuración")
        if (uiState.settingsOpen) {
            SettingsModal(
                muted = uiState.muted,
                showTouchControls = uiState.showTouchControls,
                shaderPreset = uiState.saveState.shaderPreset,
                canRestart = uiState.saveState.hasSavedProgress || uiState.screenMode == GameScreenMode.PLAYING,
                onToggleMute = { viewModel.toggleMute() },
                onToggleTouchControls = { viewModel.toggleTouchControls() },
                onChangeShaderPreset = { viewModel.setShaderPreset(it) },
                onRestartJourney = { viewModel.startGame(reset = true) },
                onClose = { viewModel.closeSettings() }
            )
        }

        // Interactive Album overlay ("Álbum de Recuerdos")
        if (uiState.albumOpen) {
            AlbumModal(
                memories = uiState.memories,
                saveState = uiState.saveState,
                stats = uiState.stats,
                highlightMemoryId = uiState.albumHighlightId,
                unlockAllView = uiState.albumUnlockAll,
                onSaveCustomMemory = { id, title, date, msg ->
                    viewModel.saveCustomMemory(id, title, date, msg)
                },
                onPickCustomPhoto = { id, uri ->
                    viewModel.pickCustomPhoto(id, uri)
                },
                onClose = { viewModel.closeAlbum() }
            )
        }
    }
}
