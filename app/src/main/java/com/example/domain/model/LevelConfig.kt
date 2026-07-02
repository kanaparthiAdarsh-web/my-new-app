package com.example.domain.model

data class LevelConfig(
    val levelNumber: Int,
    val category: WordCategory,
    val gridSize: Int,
    val targetWordsCount: Int,
    val timeLimitSeconds: Int,
    val allowDiagonal: Boolean,
    val allowReverse: Boolean,
    val pointsPerWord: Int = 100,
    val seed: Long = levelNumber * 31L + category.ordinal * 17L
)
