package com.example.domain.model

data class GameState(
    val levelConfig: LevelConfig,
    val grid: List<List<GridCell>> = emptyList(),
    val wordBank: List<WordItem> = emptyList(),
    val timeLeftSeconds: Int = 0,
    val score: Int = 0,
    val hintsUsed: Int = 0,
    val isPaused: Boolean = false,
    val isGameOver: Boolean = false,
    val isLevelComplete: Boolean = false,
    val earnedStars: Int = 0,
    val coinsEarned: Int = 0,
    val selectedCells: List<GridCell> = emptyList(),
    val dragStartCell: GridCell? = null,
    val message: String? = null,
    val isTimeUp: Boolean = false,
    val extraTimeUsed: Boolean = false,
    val canWatchAdForExtraTime: Boolean = true,
    val extraTimeSecondsAvailable: Int = 30,
    val isRewardAdLoading: Boolean = false,
    val userMessage: String? = null
)
