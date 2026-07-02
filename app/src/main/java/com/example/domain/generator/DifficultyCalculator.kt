package com.example.domain.generator

import com.example.domain.model.LevelConfig
import com.example.domain.model.WordCategory

object DifficultyCalculator {
    fun calculateConfig(levelNumber: Int, category: WordCategory): LevelConfig {
        // Grid size increases gradually
        val gridSize = when {
            levelNumber <= 3 -> 8
            levelNumber <= 7 -> 9
            levelNumber <= 12 -> 10
            levelNumber <= 18 -> 11
            else -> 12
        }

        // Word count scales up
        val targetWordsCount = when {
            levelNumber == 1 -> 4
            levelNumber <= 3 -> 5
            levelNumber <= 6 -> 6
            levelNumber <= 10 -> 7
            levelNumber <= 15 -> 8
            levelNumber <= 20 -> 9
            else -> 10
        }

        // Feature activation thresholds
        val allowDiagonal = levelNumber >= 3
        val allowReverse = levelNumber >= 5

        // Time limit scales per word but gets tighter for high levels
        val timePerWord = when {
            levelNumber <= 5 -> 40
            levelNumber <= 12 -> 35
            levelNumber <= 20 -> 30
            else -> 25
        }
        val timeLimitSeconds = (targetWordsCount * timePerWord).coerceIn(120, 300)

        return LevelConfig(
            levelNumber = levelNumber,
            category = category,
            gridSize = gridSize,
            targetWordsCount = targetWordsCount,
            timeLimitSeconds = timeLimitSeconds,
            allowDiagonal = allowDiagonal,
            allowReverse = allowReverse
        )
    }
}
