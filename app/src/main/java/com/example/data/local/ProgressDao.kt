package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {
    @Query("SELECT * FROM level_progress ORDER BY levelNumber ASC")
    fun getAllProgressFlow(): Flow<List<LevelProgressEntity>>

    @Query("SELECT * FROM level_progress WHERE levelNumber = :level LIMIT 1")
    suspend fun getProgressByLevel(level: Int): LevelProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: LevelProgressEntity)

    @Query("DELETE FROM level_progress")
    suspend fun clearAllProgress()

    @Query("SELECT * FROM login_streak WHERE id = 1 LIMIT 1")
    fun getLoginStreakFlow(): Flow<LoginStreakEntity?>

    @Query("SELECT * FROM login_streak WHERE id = 1 LIMIT 1")
    suspend fun getLoginStreak(): LoginStreakEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLoginStreak(streak: LoginStreakEntity)
}
