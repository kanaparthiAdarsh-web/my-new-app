package com.example.domain.generator

import com.example.domain.model.LevelConfig
import kotlin.math.max

object ScoreCalculator {
    fun calculateScore(
        levelConfig: LevelConfig,
        timeLeftSeconds: Int,
        hintsUsed: Int
    ): Int {
        val baseScore = levelConfig.targetWordsCount * levelConfig.pointsPerWord
        val timeBonus = timeLeftSeconds * 5
        val hintPenalty = hintsUsed * 50
        return max(0, baseScore + timeBonus - hintPenalty)
    }

    fun calculateStars(
        levelConfig: LevelConfig,
        timeLeftSeconds: Int,
        hintsUsed: Int,
        extraTimeUsed: Boolean = false
    ): Int {
        val totalDuration = levelConfig.timeLimitSeconds
        val ratioRemaining = timeLeftSeconds.toFloat() / totalDuration.toFloat()

        var stars = when {
            hintsUsed == 0 && ratioRemaining >= 0.50f -> 3
            hintsUsed <= 1 && ratioRemaining >= 0.25f -> 2
            else -> 1
        }

        if (extraTimeUsed) {
            if (hintsUsed >= 2) {
                stars = 1
            } else {
                stars = stars.coerceAtMost(2)
            }
        }
        return stars
    }
}
