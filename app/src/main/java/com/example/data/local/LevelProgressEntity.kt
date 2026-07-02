package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "level_progress")
data class LevelProgressEntity(
    @PrimaryKey val levelNumber: Int,
    val categoryId: String,
    val stars: Int,
    val bestScore: Int,
    val bestTimeSeconds: Int,
    val completed: Boolean,
    val hintsUsed: Int,
    val completedAt: Long = System.currentTimeMillis()
)
