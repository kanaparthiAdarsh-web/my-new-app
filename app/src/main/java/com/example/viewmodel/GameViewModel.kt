package com.example.viewmodel

import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.Log
import com.example.haptic.HapticManager
import com.example.audio.AudioManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.LevelProgressEntity
import com.example.data.local.LocalStorage
import com.example.data.repository.ProgressRepository
import com.example.data.repository.SettingsRepository
import com.example.domain.engine.WordSearchEngine
import com.example.domain.generator.DifficultyCalculator
import com.example.domain.generator.GridGenerator
import com.example.domain.generator.ScoreCalculator
import com.example.domain.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.abs

class GameViewModel(
    private val settingsRepository: SettingsRepository,
    private val progressRepository: ProgressRepository,
    private val levelNumber: Int,
    private val category: WordCategory,
    private val hapticManager: HapticManager? = null,
    private val localStorage: LocalStorage? = null,
    private val audioManager: AudioManager? = null
) : ViewModel() {

    private val TAG = "GameViewModel"
    private val wordSearchEngine = WordSearchEngine()

    private val _gameState = MutableStateFlow<GameState?>(null)
    val gameState: StateFlow<GameState?> = _gameState.asStateFlow()

    // Persistent settings
    val soundEnabled = settingsRepository.soundEnabled.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val vibrationEnabled = settingsRepository.vibrationEnabled.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val colorPalette = settingsRepository.colorPalette.stateIn(viewModelScope, SharingStarted.Eagerly, "cosmic")

    private var timerJob: Job? = null
    private var placements: List<WordPlacement> = emptyList()

    init {
        setupGame()
    }

    fun setupGame() {
        viewModelScope.launch {
            val config = DifficultyCalculator.calculateConfig(levelNumber, category)
            
            // Check for saved game state to resume
            val savedState = localStorage?.getSavedGameState(levelNumber, category.id)
            if (savedState != null) {
                placements = savedState.placements
                _gameState.value = GameState(
                    levelConfig = config,
                    grid = savedState.grid,
                    wordBank = savedState.wordBank,
                    timeLeftSeconds = savedState.timeLeftSeconds,
                    score = savedState.score,
                    hintsUsed = savedState.hintsUsed,
                    extraTimeUsed = savedState.extraTimeUsed
                )
                Log.d(TAG, "Successfully resumed saved game state for level $levelNumber, category ${category.id}")
            } else {
                val result = wordSearchEngine.generatePuzzle(config)
                placements = result.placements

                // Convert raw grid and assign distinct colors to found words later
                val initialWordBank = placements.map { placement ->
                    WordItem(word = placement.word, isFound = false, highlightColor = 0)
                }

                _gameState.value = GameState(
                    levelConfig = config,
                    grid = result.grid,
                    wordBank = initialWordBank,
                    timeLeftSeconds = config.timeLimitSeconds
                )
            }

            startTimer()
        }
    }

    private fun saveCurrentState() {
        val state = _gameState.value ?: return
        if (state.isLevelComplete || state.isGameOver) {
            localStorage?.clearSavedGameState(levelNumber, category.id)
        } else {
            localStorage?.saveGameState(levelNumber, category.id, state, placements)
        }
    }

    private fun getExtraSecondsForDifficulty(): Int {
        val difficultyText = when {
            levelNumber <= 3 -> "Easy"
            levelNumber <= 7 -> "Medium"
            levelNumber <= 15 -> "Hard"
            else -> "Very Hard"
        }
        return when (difficultyText) {
            "Easy" -> 45
            "Medium" -> 35
            "Hard" -> 25
            else -> 20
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
                    handleEvent(GameEvent.TimerFinished)
                } else {
                    _gameState.value = state.copy(timeLeftSeconds = newTime)
                    saveCurrentState()
                }
            }
        }
    }

    fun handleEvent(event: GameEvent) {
        val currentState = _gameState.value ?: return

        when (event) {
            GameEvent.TimerFinished -> {
                if (!currentState.extraTimeUsed) {
                    val extraSecs = getExtraSecondsForDifficulty()
                    _gameState.value = currentState.copy(
                        timeLeftSeconds = 0,
                        isTimeUp = true,
                        canWatchAdForExtraTime = true,
                        extraTimeSecondsAvailable = extraSecs
                    )
                    hapticManager?.triggerGameOverWaveform(vibrationEnabled.value)
                } else {
                    _gameState.value = currentState.copy(timeLeftSeconds = 0, isGameOver = true)
                    hapticManager?.triggerGameOverWaveform(vibrationEnabled.value)
                    timerJob?.cancel()
                }
            }
            GameEvent.WatchAdForExtraTimeClicked -> {
                _gameState.value = currentState.copy(isRewardAdLoading = true, userMessage = null)
            }
            GameEvent.RewardedExtraTimeEarned -> {
                _gameState.value = currentState.copy(
                    timeLeftSeconds = currentState.extraTimeSecondsAvailable,
                    isTimeUp = false,
                    extraTimeUsed = true,
                    canWatchAdForExtraTime = false,
                    isRewardAdLoading = false,
                    userMessage = "Rewarded extra time granted!"
                )
            }
            GameEvent.RewardedExtraTimeFailed -> {
                _gameState.value = currentState.copy(
                    isRewardAdLoading = false,
                    userMessage = "Ad not ready. Please try again in a moment."
                )
            }
            GameEvent.RestartAfterTimeUp -> {
                _gameState.value = currentState.copy(
                    isTimeUp = false,
                    isRewardAdLoading = false,
                    extraTimeUsed = false,
                    canWatchAdForExtraTime = true
                )
                setupGame()
            }
            GameEvent.ExitAfterTimeUp -> {
                _gameState.value = currentState.copy(
                    isTimeUp = false,
                    isRewardAdLoading = false,
                    extraTimeUsed = false,
                    canWatchAdForExtraTime = true
                )
            }
            GameEvent.DismissMessage -> {
                _gameState.value = currentState.copy(
                    message = null,
                    userMessage = null,
                    isRewardAdLoading = false
                )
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
                if (currentState.isGameOver || currentState.isLevelComplete || currentState.isTimeUp) return
                if (currentState.isPaused) return
                validateSelection()
            }
            GameEvent.UseHint -> {
                if (currentState.isGameOver || currentState.isLevelComplete || currentState.isTimeUp) return
                if (currentState.isPaused) return
                triggerHint()
            }
            is GameEvent.StartDrag -> {
                if (currentState.isGameOver || currentState.isLevelComplete || currentState.isTimeUp) return
                if (currentState.isPaused) return
                val selection = listOf(event.cell)
                _gameState.value = currentState.copy(
                    dragStartCell = event.cell,
                    selectedCells = selection
                )
                handleCellSelection(selection)
            }
            is GameEvent.HoverCell -> {
                if (currentState.isGameOver || currentState.isLevelComplete || currentState.isTimeUp) return
                if (currentState.isPaused) return
                val startCell = currentState.dragStartCell ?: return
                val hoverCell = event.cell

                val lineCells = calculateStraightLine(startCell, hoverCell, currentState.grid)
                if (lineCells.isNotEmpty()) {
                    if (lineCells.size != currentState.selectedCells.size) {
                        handleCellSelection(lineCells)
                    }
                    _gameState.value = currentState.copy(selectedCells = lineCells)
                }
            }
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

                if (result.allFound) {
                    // Celebration haptic feedback (Level complete)
                    checkWordFound(isSuccess = true, isLevelComplete = true)

                    timerJob?.cancel()
                    val stars = ScoreCalculator.calculateStars(
                        levelConfig = state.levelConfig,
                        timeLeftSeconds = state.timeLeftSeconds,
                        hintsUsed = state.hintsUsed,
                        extraTimeUsed = state.extraTimeUsed
                    )
                    val finalScore = ScoreCalculator.calculateScore(state.levelConfig, state.timeLeftSeconds, state.hintsUsed)
                    val baseCoins = 15 + stars * 10
                    
                    _gameState.value = state.copy(
                        grid = updatedGrid,
                        wordBank = updatedWordBank,
                        selectedCells = emptyList(),
                        dragStartCell = null,
                        score = finalScore,
                        earnedStars = stars,
                        coinsEarned = baseCoins,
                        isLevelComplete = true
                    )

                    saveProgressToDatabase(stars, finalScore, state.levelConfig.timeLimitSeconds - state.timeLeftSeconds)
                    localStorage?.clearSavedGameState(levelNumber, category.id)
                } else {
                    // Word success haptic feedback (Word complete)
                    checkWordFound(isSuccess = true, isLevelComplete = false)

                    _gameState.value = state.copy(
                        grid = updatedGrid,
                        wordBank = updatedWordBank,
                        selectedCells = emptyList(),
                        dragStartCell = null,
                        score = newScore,
                        message = "Found: $foundWord!"
                    )
                    saveCurrentState()
                }
            }
            WordSearchEngine.SelectionResult.InvalidSelection,
            WordSearchEngine.SelectionResult.AlreadyFound -> {
                // Unsuccessful selection - trigger negative/miss feedback
                checkWordFound(isSuccess = false, isLevelComplete = false)
                _gameState.value = state.copy(
                    selectedCells = emptyList(),
                    dragStartCell = null
                )
            }
        }
    }

    private fun isWordAlreadyFound(state: GameState, word: String): Boolean {
        return state.wordBank.find { it.word == word }?.isFound == true
    }

    private fun triggerHint() {
        val state = _gameState.value ?: return
        viewModelScope.launch {
            // Deduct coins first (50 coins per hint)
            val cost = 50
            val success = settingsRepository.deductCoins(cost)
            if (!success) {
                _gameState.value = state.copy(message = "Not enough coins! (Need $cost)")
                return@launch
            }

            // Find an unfound word placement
            val unfoundWords = placements.filter { p -> !isWordAlreadyFound(state, p.word) }
            if (unfoundWords.isEmpty()) return@launch

            val targetPlacement = unfoundWords.random()
            val hintPos = targetPlacement.positions.random()

            // Flash the letter in grid
            val updatedGrid = state.grid.map { rowList ->
                rowList.map { cell ->
                    if (cell.position.row == hintPos.row && cell.position.col == hintPos.col) {
                        cell.copy(isSelected = true) // Color selected temporarily to guide player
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
            saveCurrentState()

            // Let it flash for 1.5 seconds, then clear the select highlight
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
            saveCurrentState()
        }
    }

    fun doubleCoinsOnAdSuccess() {
        val state = _gameState.value ?: return
        viewModelScope.launch {
            val additionalCoins = state.coinsEarned
            settingsRepository.addCoins(additionalCoins)
            _gameState.value = state.copy(
                coinsEarned = state.coinsEarned * 2,
                message = "Coins doubled! +$additionalCoins Coins"
            )
        }
    }

    fun addExtraTimeOnAdSuccess() {
        val state = _gameState.value ?: return
        viewModelScope.launch {
            val extraSeconds = 60
            _gameState.value = state.copy(
                timeLeftSeconds = extraSeconds,
                isGameOver = false
            )
            startTimer()
        }
    }

    private fun saveProgressToDatabase(stars: Int, finalScore: Int, timeTakenSeconds: Int) {
        viewModelScope.launch {
            val entity = LevelProgressEntity(
                levelNumber = levelNumber,
                categoryId = category.id,
                stars = stars,
                bestScore = finalScore,
                bestTimeSeconds = timeTakenSeconds,
                completed = true,
                hintsUsed = _gameState.value?.hintsUsed ?: 0
            )
            // Save the progress
            progressRepository.saveProgress(entity)

            // Calculate total stars and save them
            val progressList = progressRepository.allProgress.first()
            val totalStarsSum = progressList.sumOf { it.stars }
            settingsRepository.setTotalStars(totalStarsSum)

            // Add coins earned to wallet
            val earnedCoins = _gameState.value?.coinsEarned ?: 0
            settingsRepository.addCoins(earnedCoins)

            // Unlock next level in Settings
            val currentMaxUnlocked = settingsRepository.currentLevel.first()
            if (levelNumber == currentMaxUnlocked) {
                settingsRepository.setCurrentLevel(levelNumber + 1)
            }
        }
    }

    private fun handleCellSelection(selectedCells: List<GridCell>) {
        hapticManager?.triggerTick(vibrationEnabled.value)
        audioManager?.playSound(AudioManager.SoundType.SELECTION_TICK, soundEnabled.value)
    }

    private fun checkWordFound(isSuccess: Boolean, isLevelComplete: Boolean) {
        if (isSuccess) {
            if (isLevelComplete) {
                hapticManager?.triggerSuccessWaveform(vibrationEnabled.value)
                audioManager?.playSound(AudioManager.SoundType.PUZZLE_COMPLETE, soundEnabled.value)
            } else {
                hapticManager?.triggerHeavyClick(vibrationEnabled.value)
                audioManager?.playSound(AudioManager.SoundType.WORD_FOUND, soundEnabled.value)
            }
        } else {
            hapticManager?.triggerErrorWaveform(vibrationEnabled.value)
            audioManager?.playSound(AudioManager.SoundType.INVALID_SELECTION, soundEnabled.value)
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    class Factory(
        private val settingsRepository: SettingsRepository,
        private val progressRepository: ProgressRepository,
        private val levelNumber: Int,
        private val category: WordCategory,
        private val hapticManager: HapticManager?,
        private val localStorage: LocalStorage? = null,
        private val audioManager: AudioManager? = null
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return GameViewModel(settingsRepository, progressRepository, levelNumber, category, hapticManager, localStorage, audioManager) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
