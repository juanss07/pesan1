package com.example.ui

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeneratedMusicTrack
import com.example.ai.LyriaModelOption
import com.example.ai.LyriaMusicRepository
import com.example.config.UniverseConfig
import com.example.ui.components.ThreeDScenePreset
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class UniverseStep(val number: Int, val label: String) {
    WELCOME(1, "Welcome"),
    WORD_SEARCH(2, "Stars"),
    MEMORIES(3, "Memories"),
    CONFESSION(4, "Confession"),
    SURPRISE(5, "Surprise"),
    ORBITS(6, "Orbits"),
    FINAL_SUCCESS(7, "Forever"),
}

data class GridCell(val row: Int, val col: Int)

data class WordSearchState(
    val foundWords: Set<String> = emptySet(),
    val foundCells: Set<GridCell> = emptySet(),
    val activeSelection: List<GridCell> = emptyList(),
    val lastDiscoveredWord: String? = null,
    val showMismatchFlash: Boolean = false,
    val celebrationTick: Int = 0,
) {
    val allWordsFound: Boolean
        get() = foundWords.size >= UniverseConfig.targetWords.size
}

sealed interface MusicGenUiState {
    data object Idle : MusicGenUiState
    data class Loading(val modelId: String) : MusicGenUiState
    data class Success(val track: GeneratedMusicTrack) : MusicGenUiState
    data class Error(val message: String) : MusicGenUiState
}

data class UniverseUiState(
    val currentStep: UniverseStep = UniverseStep.WELCOME,
    val wordSearch: WordSearchState = WordSearchState(),
    val memoryPhotoUris: Map<String, Uri> = emptyMap(),
    val revealedMemoryIds: Set<String> = emptySet(),
    val focusedMemoryId: String? = null,
    val surpriseRevealed: Boolean = false,
    val orbitAligned: Boolean = false,
    val showSuccessModal: Boolean = false,
    val showNoPressureDialog: Boolean = false,
    val vinylSpinning: Boolean = false,
    // Three.js 3D viewport state
    val explore3DMode: Boolean = false,
    val manual3DScene: ThreeDScenePreset? = null,
    val resetCameraTick: Int = 0,
    // Lyria 3 AI music generation state
    val showMusicStudio: Boolean = false,
    val selectedLyriaModel: LyriaModelOption = LyriaModelOption.CLIP_30S,
    val musicGenState: MusicGenUiState = MusicGenUiState.Idle,
) {
    val active3DScene: ThreeDScenePreset
        get() = manual3DScene ?: when (currentStep) {
            UniverseStep.WELCOME -> ThreeDScenePreset.GRAMOPHONE
            UniverseStep.WORD_SEARCH, UniverseStep.MEMORIES, UniverseStep.CONFESSION -> ThreeDScenePreset.ORRERY
            UniverseStep.SURPRISE -> ThreeDScenePreset.LOCKET
            UniverseStep.ORBITS, UniverseStep.FINAL_SUCCESS -> ThreeDScenePreset.ORBITS
        }
}

class UniverseViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(UniverseUiState())
    val uiState: StateFlow<UniverseUiState> = _uiState.asStateFlow()

    fun setVinylSpinning(spinning: Boolean) {
        _uiState.update { it.copy(vinylSpinning = spinning) }
    }

    fun advanceTo(step: UniverseStep) {
        _uiState.update {
            it.copy(
                currentStep = step,
                manual3DScene = null,
            )
        }
    }

    fun goBack(): Boolean {
        if (_uiState.value.explore3DMode) {
            _uiState.update { it.copy(explore3DMode = false) }
            return true
        }
        val current = _uiState.value.currentStep
        val prev = when (current) {
            UniverseStep.WELCOME -> return false
            UniverseStep.WORD_SEARCH -> UniverseStep.WELCOME
            UniverseStep.MEMORIES -> UniverseStep.WORD_SEARCH
            UniverseStep.CONFESSION -> UniverseStep.MEMORIES
            UniverseStep.SURPRISE -> UniverseStep.CONFESSION
            UniverseStep.ORBITS -> UniverseStep.SURPRISE
            UniverseStep.FINAL_SUCCESS -> UniverseStep.ORBITS
        }
        _uiState.update {
            it.copy(
                currentStep = prev,
                vinylSpinning = if (prev == UniverseStep.WELCOME) false else it.vinylSpinning,
                showSuccessModal = false,
                showNoPressureDialog = false,
                manual3DScene = null,
            )
        }
        return true
    }

    fun toggleExplore3DMode() {
        _uiState.update { it.copy(explore3DMode = !it.explore3DMode) }
    }

    fun select3DScene(preset: ThreeDScenePreset) {
        _uiState.update { it.copy(manual3DScene = preset) }
    }

    fun reset3DCamera() {
        _uiState.update { it.copy(resetCameraTick = it.resetCameraTick + 1) }
    }

    fun setShowMusicStudio(show: Boolean) {
        _uiState.update { it.copy(showMusicStudio = show) }
    }

    fun selectLyriaModel(option: LyriaModelOption) {
        _uiState.update { it.copy(selectedLyriaModel = option) }
    }

    fun generateMusic(
        prompt: String,
        modelOption: LyriaModelOption,
        repository: LyriaMusicRepository,
        onAudioReady: (File, String) -> Unit,
    ) {
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isEmpty()) {
            _uiState.update {
                it.copy(musicGenState = MusicGenUiState.Error("Please enter a mood or prompt for the soundtrack."))
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(musicGenState = MusicGenUiState.Loading(modelOption.modelId)) }
            try {
                val track = repository.generateMusic(cleanPrompt, modelOption)
                _uiState.update { it.copy(musicGenState = MusicGenUiState.Success(track)) }
                onAudioReady(track.audioFile, "Lyria AI • ${modelOption.label}")
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Lyria music generation timed out", e)
                _uiState.update {
                    it.copy(
                        musicGenState = MusicGenUiState.Error(
                            "Music generation timed out after ${modelOption.timeoutMs / 1000}s. Please try again."
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Lyria music generation failed", e)
                _uiState.update {
                    it.copy(
                        musicGenState = MusicGenUiState.Error(
                            e.localizedMessage ?: "Unable to compose music right now."
                        )
                    )
                }
            }
        }
    }

    fun updateActiveSelection(cells: List<GridCell>) {
        _uiState.update {
            it.copy(
                wordSearch = it.wordSearch.copy(
                    activeSelection = cells,
                    showMismatchFlash = false,
                )
            )
        }
    }

    fun commitWordSelection(cells: List<GridCell>) {
        if (cells.isEmpty()) {
            updateActiveSelection(emptyList())
            return
        }
        val grid = UniverseConfig.wordSearchGrid
        val word = cells.joinToString("") { cell ->
            grid.getOrNull(cell.row)?.getOrNull(cell.col)?.toString().orEmpty()
        }
        val reversedWord = word.reversed()
        val target = UniverseConfig.targetWords.firstOrNull { candidate ->
            candidate == word || candidate == reversedWord
        }

        val currentWs = _uiState.value.wordSearch
        if (target != null && !currentWs.foundWords.contains(target)) {
            _uiState.update { state ->
                state.copy(
                    wordSearch = state.wordSearch.copy(
                        foundWords = state.wordSearch.foundWords + target,
                        foundCells = state.wordSearch.foundCells + cells,
                        activeSelection = emptyList(),
                        lastDiscoveredWord = target,
                        showMismatchFlash = false,
                        celebrationTick = state.wordSearch.celebrationTick + 1,
                    )
                )
            }
        } else {
            val isAlreadyFound = target != null && currentWs.foundWords.contains(target)
            _uiState.update { state ->
                state.copy(
                    wordSearch = state.wordSearch.copy(
                        activeSelection = emptyList(),
                        showMismatchFlash = cells.size > 1 && !isAlreadyFound,
                    )
                )
            }
        }
    }

    fun clearMismatchFlash() {
        _uiState.update {
            it.copy(wordSearch = it.wordSearch.copy(showMismatchFlash = false))
        }
    }

    fun toggleMemoryFocus(memoryId: String) {
        _uiState.update { state ->
            state.copy(
                focusedMemoryId = if (state.focusedMemoryId == memoryId) null else memoryId
            )
        }
    }

    fun markMemoryRevealed(memoryId: String) {
        _uiState.update { state ->
            if (state.revealedMemoryIds.contains(memoryId)) {
                state
            } else {
                state.copy(revealedMemoryIds = state.revealedMemoryIds + memoryId)
            }
        }
    }

    fun updateMemoryPhoto(memoryId: String, uri: Uri) {
        _uiState.update { state ->
            state.copy(
                memoryPhotoUris = state.memoryPhotoUris + (memoryId to uri),
                revealedMemoryIds = state.revealedMemoryIds + memoryId,
                focusedMemoryId = memoryId,
            )
        }
    }

    fun revealSurprise() {
        _uiState.update { it.copy(surpriseRevealed = true) }
    }

    fun triggerOrbitSuccess() {
        _uiState.update {
            it.copy(
                orbitAligned = true,
                showSuccessModal = true,
            )
        }
    }

    fun closeSuccessModalAndFinish() {
        _uiState.update {
            it.copy(
                showSuccessModal = false,
                currentStep = UniverseStep.FINAL_SUCCESS,
            )
        }
    }

    fun setNoPressureDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showNoPressureDialog = visible) }
    }

    fun restartJourney() {
        _uiState.update { state ->
            UniverseUiState(
                currentStep = UniverseStep.WELCOME,
                memoryPhotoUris = state.memoryPhotoUris,
                musicGenState = state.musicGenState,
                selectedLyriaModel = state.selectedLyriaModel,
            )
        }
    }

    companion object {
        private const val TAG = "UniverseViewModel"
    }
}
