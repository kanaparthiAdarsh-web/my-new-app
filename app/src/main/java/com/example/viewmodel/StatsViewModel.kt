package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.ProgressRepository
import com.example.data.repository.SettingsRepository
import com.example.domain.generator.DifficultyCalculator
import com.example.domain.model.WordCategory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class GameSessionStat(
    val levelNumber: Int,
    val categoryName: String,
    val wordsFound: Int,
    val solveTimeSeconds: Int,
    val score: Int,
    val stars: Int,
    val isMock: Boolean = false
)

data class StatsDashboardState(
    val last10Games: List<GameSessionStat>,
    val averageSolveTimeSeconds: Double,
    val totalWordsFound: Int,
    val totalGamesPlayed: Int,
    val highestScore: Int,
    val hasRealData: Boolean
)

class StatsViewModel(
    private val settingsRepository: SettingsRepository,
    private val progressRepository: ProgressRepository
) : ViewModel() {

    val dashboardState: StateFlow<StatsDashboardState> = progressRepository.allProgress
        .map { list ->
            val completedList = list.filter { it.completed }.sortedBy { it.completedAt }
            
            if (completedList.isEmpty()) {
                // Generate mock stats for visual reference if no levels played
                val mockGames = listOf(
                    GameSessionStat(1, "Animals", 4, 38, 480, 3, isMock = true),
                    GameSessionStat(2, "Food", 5, 45, 520, 3, isMock = true),
                    GameSessionStat(3, "Sports", 5, 62, 420, 2, isMock = true),
                    GameSessionStat(4, "Nature", 6, 55, 610, 3, isMock = true),
                    GameSessionStat(5, "Space", 6, 78, 550, 2, isMock = true),
                    GameSessionStat(6, "Travel", 6, 85, 580, 2, isMock = true),
                    GameSessionStat(7, "Technology", 7, 92, 720, 3, isMock = true),
                    GameSessionStat(8, "Movies", 7, 105, 680, 2, isMock = true),
                    GameSessionStat(9, "Music", 7, 88, 790, 3, isMock = true),
                    GameSessionStat(10, "Festivals", 8, 115, 850, 3, isMock = true)
                )
                StatsDashboardState(
                    last10Games = mockGames,
                    averageSolveTimeSeconds = 76.3,
                    totalWordsFound = 61,
                    totalGamesPlayed = 0,
                    highestScore = 850,
                    hasRealData = false
                )
            } else {
                val last10 = completedList.takeLast(10).map { entity ->
                    val cat = WordCategory.fromId(entity.categoryId)
                    val config = DifficultyCalculator.calculateConfig(entity.levelNumber, cat)
                    GameSessionStat(
                        levelNumber = entity.levelNumber,
                        categoryName = cat.displayName,
                        wordsFound = config.targetWordsCount,
                        solveTimeSeconds = entity.bestTimeSeconds,
                        score = entity.bestScore,
                        stars = entity.stars,
                        isMock = false
                    )
                }

                val avgTime = last10.map { it.solveTimeSeconds }.average()
                val totalWords = completedList.sumOf { 
                    val cat = WordCategory.fromId(it.categoryId)
                    DifficultyCalculator.calculateConfig(it.levelNumber, cat).targetWordsCount 
                }
                val maxScore = list.maxOfOrNull { it.bestScore } ?: 0

                StatsDashboardState(
                    last10Games = last10,
                    averageSolveTimeSeconds = if (avgTime.isNaN()) 0.0 else avgTime,
                    totalWordsFound = totalWords,
                    totalGamesPlayed = completedList.size,
                    highestScore = maxScore,
                    hasRealData = true
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = StatsDashboardState(
                last10Games = emptyList(),
                averageSolveTimeSeconds = 0.0,
                totalWordsFound = 0,
                totalGamesPlayed = 0,
                highestScore = 0,
                hasRealData = false
            )
        )

    class Factory(
        private val settingsRepository: SettingsRepository,
        private val progressRepository: ProgressRepository
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(StatsViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return StatsViewModel(settingsRepository, progressRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
