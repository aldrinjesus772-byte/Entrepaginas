package com.example.game

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.audio.SoundEngine
import com.example.game.data.SaveRepository
import com.example.game.engine.EngineCallbacks
import com.example.game.engine.GameEngine
import com.example.game.model.DialogueMessage
import com.example.game.model.GameScreenMode
import com.example.game.model.InteractionPrompt
import com.example.game.model.MemoryPhoto
import com.example.game.model.MicroMemorySession
import com.example.game.model.ProgressStats
import com.example.game.model.SaveState
import com.example.game.model.ShaderPreset
import com.example.game.model.ZoneId
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameUiState(
    val screenMode: GameScreenMode = GameScreenMode.TITLE_MENU,
    val currentZone: ZoneId = ZoneId.CASA,
    val saveState: SaveState = SaveState(),
    val stats: ProgressStats = ProgressStats(0, 18, 0, 8, 0, 4, 0),
    val memories: List<MemoryPhoto> = emptyList(),
    val muted: Boolean = false,
    val showTouchControls: Boolean = true,
    val isPaused: Boolean = false,
    val albumOpen: Boolean = false,
    val albumUnlockAll: Boolean = false,
    val albumHighlightId: String? = null,
    val worldSelectOpen: Boolean = false,
    val settingsOpen: Boolean = false,
    val prompt: InteractionPrompt = InteractionPrompt(),
    val dialogue: DialogueMessage? = null,
    val dialogueQueueCount: Int = 0,
    val activeMicroMemory: MicroMemorySession? = null
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val saveRepository = SaveRepository(application.applicationContext)
    val soundEngine = SoundEngine()

    private val _uiState = MutableStateFlow(
        GameUiState(
            currentZone = saveRepository.getState().currentZone,
            saveState = saveRepository.getState(),
            stats = saveRepository.getStats(),
            memories = saveRepository.getAllMemories()
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var dialogueDismissJob: Job? = null
    private val dialogueQueue = ArrayDeque<DialogueMessage>()

    val engine: GameEngine = GameEngine(
        saveRepository = saveRepository,
        soundEngine = soundEngine,
        callbacks = object : EngineCallbacks {
            override fun onZoneChanged(zoneId: ZoneId) {
                _uiState.update { it.copy(currentZone = zoneId) }
            }

            override fun onPromptChanged(prompt: InteractionPrompt) {
                _uiState.update { it.copy(prompt = prompt) }
            }

            override fun onDialogueShow(dialogue: DialogueMessage) {
                showDialogue(dialogue)
            }

            override fun onDialogueClear() {
                clearDialogueState()
            }

            override fun onMicroMemoryStart(session: MicroMemorySession) {
                _uiState.update { it.copy(activeMicroMemory = session) }
            }

            override fun onEndingTriggered() {
                soundEngine.playEndingTheme()
                _uiState.update {
                    it.copy(
                        screenMode = GameScreenMode.ENDING,
                        isPaused = false,
                        albumOpen = false,
                        worldSelectOpen = false,
                        settingsOpen = false,
                        activeMicroMemory = null,
                        dialogue = null,
                        dialogueQueueCount = 0,
                        prompt = InteractionPrompt(visible = false)
                    )
                }
                dialogueQueue.clear()
            }
        }
    )

    init {
        soundEngine.stopTheme()
        engine.paused = true

        viewModelScope.launch {
            saveRepository.state.collect { saved ->
                _uiState.update {
                    it.copy(
                        saveState = saved,
                        stats = saveRepository.getStats(saved),
                        memories = saveRepository.getAllMemories()
                    )
                }
            }
        }
    }

    private fun showDialogue(dialogue: DialogueMessage) {
        dialogueDismissJob?.cancel()
        engine.controls.left = false
        engine.controls.right = false
        engine.controls.run = false
        engine.controls.jumpHeld = false

        val current = _uiState.value.dialogue
        if (current == null) {
            _uiState.update {
                it.copy(
                    dialogue = dialogue,
                    dialogueQueueCount = dialogueQueue.size
                )
            }
        } else if (current.text != dialogue.text && dialogueQueue.lastOrNull()?.text != dialogue.text) {
            dialogueQueue.addLast(dialogue)
            _uiState.update { it.copy(dialogueQueueCount = dialogueQueue.size) }
        }
    }

    fun enqueueDialogues(messages: List<DialogueMessage>) {
        messages.forEach { showDialogue(it) }
    }

    fun advanceDialogue() {
        dialogueDismissJob?.cancel()
        val next = dialogueQueue.removeFirstOrNull()
        _uiState.update {
            it.copy(
                dialogue = next,
                dialogueQueueCount = dialogueQueue.size
            )
        }
    }

    private fun clearDialogueState() {
        dialogueDismissJob?.cancel()
        dialogueQueue.clear()
        _uiState.update { it.copy(dialogue = null, dialogueQueueCount = 0) }
    }

    private fun syncEnginePaused() {
        val state = _uiState.value
        engine.paused = state.screenMode != GameScreenMode.PLAYING ||
            state.isPaused ||
            state.albumOpen ||
            state.worldSelectOpen ||
            state.settingsOpen ||
            state.activeMicroMemory != null
    }

    fun startGame(reset: Boolean) {
        if (reset) {
            saveRepository.resetJourney(keepCustomizations = true)
        }
        val targetZone = saveRepository.getState().currentZone
        clearDialogueState()
        _uiState.update {
            it.copy(
                screenMode = GameScreenMode.PLAYING,
                currentZone = targetZone,
                isPaused = false,
                albumOpen = false,
                worldSelectOpen = false,
                settingsOpen = false,
                activeMicroMemory = null,
                dialogue = null,
                dialogueQueueCount = 0,
                prompt = InteractionPrompt(visible = false)
            )
        }
        engine.loadZone(targetZone, playIntro = true)
        syncEnginePaused()
    }

    fun openWorldSelect() {
        _uiState.update {
            it.copy(
                worldSelectOpen = true,
                isPaused = false,
                settingsOpen = false,
                albumOpen = false
            )
        }
        syncEnginePaused()
    }

    fun closeWorldSelect() {
        _uiState.update { it.copy(worldSelectOpen = false) }
        syncEnginePaused()
    }

    fun openSettings() {
        _uiState.update {
            it.copy(
                settingsOpen = true,
                isPaused = false,
                worldSelectOpen = false,
                albumOpen = false
            )
        }
        syncEnginePaused()
    }

    fun closeSettings() {
        _uiState.update { it.copy(settingsOpen = false) }
        syncEnginePaused()
    }

    fun openAlbum(unlockAll: Boolean = false, highlightId: String? = null) {
        soundEngine.playAlbumOpen()
        _uiState.update {
            it.copy(
                albumOpen = true,
                albumUnlockAll = unlockAll || it.saveState.storyCompleted,
                albumHighlightId = highlightId,
                isPaused = false,
                worldSelectOpen = false,
                settingsOpen = false
            )
        }
        syncEnginePaused()
    }

    fun closeAlbum() {
        _uiState.update { it.copy(albumOpen = false) }
        syncEnginePaused()
    }

    fun setPaused(paused: Boolean) {
        _uiState.update { it.copy(isPaused = paused) }
        syncEnginePaused()
    }

    fun toggleTouchControls() {
        _uiState.update { it.copy(showTouchControls = !it.showTouchControls) }
    }

    fun toggleMute() {
        val muted = soundEngine.toggleMute()
        _uiState.update { it.copy(muted = muted) }
    }

    fun setShaderPreset(preset: ShaderPreset) {
        saveRepository.setShaderPreset(preset)
    }

    fun travelToZone(zoneId: ZoneId) {
        val wasMenu = _uiState.value.screenMode != GameScreenMode.PLAYING
        clearDialogueState()
        _uiState.update {
            it.copy(
                screenMode = GameScreenMode.PLAYING,
                currentZone = zoneId,
                isPaused = false,
                worldSelectOpen = false,
                settingsOpen = false,
                albumOpen = false,
                dialogue = null,
                dialogueQueueCount = 0,
                prompt = InteractionPrompt(visible = false)
            )
        }
        if (wasMenu) {
            engine.loadZone(zoneId, playIntro = true)
        } else {
            engine.requestZoneTravel(zoneId)
        }
        syncEnginePaused()
    }

    fun returnToTitle() {
        soundEngine.stopTheme()
        clearDialogueState()
        _uiState.update {
            it.copy(
                screenMode = GameScreenMode.TITLE_MENU,
                isPaused = false,
                albumOpen = false,
                worldSelectOpen = false,
                settingsOpen = false,
                activeMicroMemory = null,
                dialogue = null,
                dialogueQueueCount = 0,
                prompt = InteractionPrompt(visible = false)
            )
        }
        syncEnginePaused()
    }

    fun completeMicroMemory() {
        _uiState.update { it.copy(activeMicroMemory = null) }
        syncEnginePaused()
    }

    fun saveCustomMemory(memoryId: String, title: String, dateLabel: String, message: String) {
        saveRepository.updateCustomMemory(
            memoryId = memoryId,
            title = title,
            dateLabel = dateLabel,
            message = message
        )
    }

    fun pickCustomPhoto(memoryId: String, uri: Uri) {
        viewModelScope.launch {
            saveRepository.saveCustomPhotoFromUri(memoryId, uri)
        }
    }

    fun onAppBackgrounded() {
        soundEngine.onLifecyclePause()
        engine.controls.left = false
        engine.controls.right = false
        engine.controls.run = false
        engine.controls.jumpHeld = false
    }

    fun onAppForegrounded() {
        soundEngine.onLifecycleResume()
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}
