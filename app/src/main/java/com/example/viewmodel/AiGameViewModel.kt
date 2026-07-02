package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.api.PuzzlePayload
import com.example.data.repository.ProgressRepository
import com.example.data.repository.SettingsRepository
import com.example.domain.engine.WordSearchEngine
import com.example.domain.generator.GridGenerator
import com.example.domain.model.*
import com.example.haptic.HapticManager
import com.example.audio.AudioManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.abs

class AiGameViewModel(
    private val settingsRepository: SettingsRepository,
    private val payload: PuzzlePayload,
    private val hapticManager: HapticManager? = null,
    private val audioManager: AudioManager? = null
) : ViewModel() {

    private val TAG = "AiGameViewModel"
    private val wordSearchEngine = WordSearchEngine()

    private val _gameState = MutableStateFlow<GameState?>(null)
    val gameState: StateFlow<GameState?> = _gameState.asStateFlow()

    val vibrationEnabled = settingsRepository.vibrationEnabled.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val soundEnabled = settingsRepository.soundEnabled.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val colorPalette = settingsRepository.colorPalette.stateIn(viewModelScope, SharingStarted.Eagerly, "cosmic")

    private var timerJob: Job? = null
    private var placements: List<WordPlacement> = emptyList()

    val themeTitle: String get() = payload.theme
    val themeDescription: String get() = payload.description

    init {
        setupGame()
    }

    fun setupGame() {
        viewModelScope.launch {
            // Find longest word to determine ideal grid size
            val maxLen = payload.words.maxOfOrNull { it.length } ?: 6
            val diff = payload.difficulty.lowercase()

            val baseGridSize = when (diff) {
                "easy" -> 8
                "hard" -> 12
                else -> 10
            }
            val gridSize = baseGridSize.coerceAtLeast(maxLen)

            val timeLimit = when (diff) {
                "easy" -> 240
                "hard" -> 150
                else -> 180
            }

            val coinsReward = when (diff) {
                "easy" -> 15
                "hard" -> 45
                else -> 25
            }

            // Setup a custom level configuration for AI sandbox
            val config = LevelConfig(
                levelNumber = 1,
                category = WordCategory.ANIMALS, // fallback category
                gridSize = gridSize,
                targetWordsCount = payload.words.size,
                timeLimitSeconds = timeLimit,
                allowDiagonal = diff != "easy",
                allowReverse = diff == "hard"
            )

            val result = wordSearchEngine.generatePuzzle(config, payload.words)
            placements = result.placements

            val initialWordBank = placements.map { placement ->
                WordItem(word = placement.word, isFound = false, highlightColor = 0)
            }

            _gameState.value = GameState(
                levelConfig = config,
                grid = result.grid,
                wordBank = initialWordBank,
                timeLeftSeconds = config.timeLimitSeconds,
                coinsEarned = coinsReward
            )

            startTimer()
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val state = _gameState.value ?: continue
                if (state.isPaused || state.isGameOver || state.isLevelComplete || state.isTimeUp) continue

                val newTime = state.timeLeftSeconds - 1
                if (newTime <= 0) {
                    _gameState.value = state.copy(timeLeftSeconds = 0, isGameOver = true)
                    hapticManager?.triggerGameOverWaveform(vibrationEnabled.value)
                    timerJob?.cancel()
                } else {
                    _gameState.value = state.copy(timeLeftSeconds = newTime)
                }
            }
        }
    }

    fun handleEvent(event: GameEvent) {
        val currentState = _gameState.value ?: return

        when (event) {
            GameEvent.TimerFinished -> {
                _gameState.value = currentState.copy(timeLeftSeconds = 0, isGameOver = true)
                hapticManager?.triggerGameOverWaveform(vibrationEnabled.value)
                timerJob?.cancel()
            }
            GameEvent.DismissMessage -> {
                _gameState.value = currentState.copy(message = null, userMessage = null)
            }
            GameEvent.ResetLevel -> {
                setupGame()
            }
            GameEvent.TogglePause -> {
                val nextPause = !currentState.isPaused
                _gameState.value = currentState.copy(isPaused = nextPause)
                if (nextPause) {
                    timerJob?.cancel()
                } else {
                    startTimer()
                }
            }
            GameEvent.EndDrag -> {
                if (currentState.isGameOver || currentState.isLevelComplete) return
                if (currentState.isPaused) return
                validateSelection()
            }
            GameEvent.UseHint -> {
                if (currentState.isGameOver || currentState.isLevelComplete) return
                if (currentState.isPaused) return
                triggerHint()
            }
            is GameEvent.StartDrag -> {
                if (currentState.isGameOver || currentState.isLevelComplete) return
                if (currentState.isPaused) return
                val selection = listOf(event.cell)
                _gameState.value = currentState.copy(
                    dragStartCell = event.cell,
                    selectedCells = selection
                )
                hapticManager?.triggerTick(vibrationEnabled.value)
                audioManager?.playSound(AudioManager.SoundType.SELECTION_TICK, soundEnabled.value)
            }
            is GameEvent.HoverCell -> {
                if (currentState.isGameOver || currentState.isLevelComplete) return
                if (currentState.isPaused) return
                val startCell = currentState.dragStartCell ?: return
                val hoverCell = event.cell

                val lineCells = calculateStraightLine(startCell, hoverCell, currentState.grid)
                if (lineCells.isNotEmpty()) {
                    if (lineCells.size != currentState.selectedCells.size) {
                        hapticManager?.triggerTick(vibrationEnabled.value)
                        audioManager?.playSound(AudioManager.SoundType.SELECTION_TICK, soundEnabled.value)
                    }
                    _gameState.value = currentState.copy(selectedCells = lineCells)
                }
            }
            else -> {}
        }
    }

    private fun calculateStraightLine(
        start: GridCell,
        end: GridCell,
        grid: List<List<GridCell>>
    ): List<GridCell> {
        return wordSearchEngine.calculateStraightLine(start, end, grid)
    }

    private fun validateSelection() {
        val state = _gameState.value ?: return
        val selected = state.selectedCells
        if (selected.isEmpty()) return

        when (val result = wordSearchEngine.validateSelection(selected, placements, state.wordBank, state.grid, state.levelConfig)) {
            is WordSearchEngine.SelectionResult.WordFound -> {
                val foundWord = result.word
                val updatedGrid = result.updatedGrid
                val updatedWordBank = result.updatedWordBank
                val pointsGained = result.pointsGained
                val newScore = state.score + pointsGained

                val allFound = result.allFound
                if (allFound) {
                    hapticManager?.triggerSuccessWaveform(vibrationEnabled.value)
                    audioManager?.playSound(AudioManager.SoundType.PUZZLE_COMPLETE, soundEnabled.value)
                    timerJob?.cancel()

                    val baseCoins = state.coinsEarned
                    viewModelScope.launch {
                        settingsRepository.addCoins(baseCoins)
                    }

                    _gameState.value = state.copy(
                        grid = updatedGrid,
                        wordBank = updatedWordBank,
                        selectedCells = emptyList(),
                        dragStartCell = null,
                        score = newScore + state.timeLeftSeconds * 5, // time bonus
                        isLevelComplete = true
                    )
                } else {
                    hapticManager?.triggerHeavyClick(vibrationEnabled.value)
                    audioManager?.playSound(AudioManager.SoundType.WORD_FOUND, soundEnabled.value)
                    _gameState.value = state.copy(
                        grid = updatedGrid,
                        wordBank = updatedWordBank,
                        selectedCells = emptyList(),
                        dragStartCell = null,
                        score = newScore,
                        message = "Found: $foundWord!"
                    )
                }
            }
            WordSearchEngine.SelectionResult.InvalidSelection,
            WordSearchEngine.SelectionResult.AlreadyFound -> {
                hapticManager?.triggerErrorWaveform(vibrationEnabled.value)
                audioManager?.playSound(AudioManager.SoundType.INVALID_SELECTION, soundEnabled.value)
                _gameState.value = state.copy(
                    selectedCells = emptyList(),
                    dragStartCell = null
                )
            }
        }
    }

    private fun isWordAlreadyFound(state: GameState, word: String): Boolean {
        return wordSearchEngine.isWordAlreadyFound(state.wordBank, word)
    }

    private fun triggerHint() {
        val state = _gameState.value ?: return
        viewModelScope.launch {
            val cost = 50
            val success = settingsRepository.deductCoins(cost)
            if (!success) {
                _gameState.value = state.copy(message = "Not enough coins! (Need $cost)")
                return@launch
            }

            val unfoundWords = placements.filter { p -> !isWordAlreadyFound(state, p.word) }
            if (unfoundWords.isEmpty()) return@launch

            val targetPlacement = unfoundWords.random()
            val hintPos = targetPlacement.positions.random()

            val updatedGrid = state.grid.map { rowList ->
                rowList.map { cell ->
                    if (cell.position.row == hintPos.row && cell.position.col == hintPos.col) {
                        cell.copy(isSelected = true)
                    } else {
                        cell
                    }
                }
            }

            hapticManager?.triggerHeavyClick(vibrationEnabled.value)

            _gameState.value = state.copy(
                grid = updatedGrid,
                hintsUsed = state.hintsUsed + 1,
                message = "Revealed a letter for '${targetPlacement.word}'!"
            )

            delay(1500)
            val resetState = _gameState.value ?: return@launch
            val clearedGrid = resetState.grid.map { rowList ->
                rowList.map { cell ->
                    if (cell.position.row == hintPos.row && cell.position.col == hintPos.col) {
                        cell.copy(isSelected = false)
                    } else {
                        cell
                    }
                }
            }
            _gameState.value = resetState.copy(grid = clearedGrid)
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    class Factory(
        private val settingsRepository: SettingsRepository,
        private val payload: PuzzlePayload,
        private val hapticManager: HapticManager?,
        private val audioManager: AudioManager? = null
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AiGameViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return AiGameViewModel(settingsRepository, payload, hapticManager, audioManager) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
