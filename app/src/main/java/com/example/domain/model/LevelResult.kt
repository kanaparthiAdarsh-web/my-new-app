package com.example.domain.model

data class LevelResult(
    val levelNumber: Int,
    val category: WordCategory,
    val score: Int,
    val stars: Int,
    val timeLeftSeconds: Int,
    val hintsUsed: Int,
    val isCompleted: Boolean
)
