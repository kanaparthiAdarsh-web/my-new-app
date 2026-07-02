package com.example.data.repository

import com.example.data.local.LevelProgressEntity
import com.example.data.local.LoginStreakEntity
import com.example.data.local.ProgressDao
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class ProgressRepository(private val progressDao: ProgressDao) {

    val allProgress: Flow<List<LevelProgressEntity>> = progressDao.getAllProgressFlow()
    val loginStreak: Flow<LoginStreakEntity?> = progressDao.getLoginStreakFlow()

    suspend fun getProgressByLevel(level: Int): LevelProgressEntity? {
        return progressDao.getProgressByLevel(level)
    }

    suspend fun saveProgress(progress: LevelProgressEntity) {
        progressDao.insertProgress(progress)
    }

    suspend fun clearProgress() {
        progressDao.clearAllProgress()
    }

    suspend fun recordLogin(currentTimestamp: Long = System.currentTimeMillis()) {
        val currentStreakEntity = progressDao.getLoginStreak() ?: LoginStreakEntity(id = 1, streakCount = 0, lastLoginTimestamp = 0L)
        val (newStreak, newTimestamp) = calculateNewStreak(
            lastTimestamp = currentStreakEntity.lastLoginTimestamp,
            currentTimestamp = currentTimestamp,
            currentStreak = currentStreakEntity.streakCount
        )
        progressDao.insertLoginStreak(
            LoginStreakEntity(
                id = 1,
                streakCount = newStreak,
                lastLoginTimestamp = newTimestamp
            )
        )
    }

    internal fun calculateNewStreak(lastTimestamp: Long, currentTimestamp: Long, currentStreak: Int): Pair<Int, Long> {
        if (lastTimestamp == 0L) {
            return Pair(1, currentTimestamp)
        }
        val lastCal = Calendar.getInstance().apply {
            timeInMillis = lastTimestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val currentCal = Calendar.getInstance().apply {
            timeInMillis = currentTimestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diffMillis = currentCal.timeInMillis - lastCal.timeInMillis
        val daysBetween = diffMillis / (24L * 60L * 60L * 1000L)
        return when {
            daysBetween == 0L -> {
                // Same day, maintain existing streak but keep the earliest login of the day
                Pair(if (currentStreak <= 0) 1 else currentStreak, lastTimestamp)
            }
            daysBetween == 1L -> {
                // Next day, increment streak
                Pair(currentStreak + 1, currentTimestamp)
            }
            else -> {
                // Days between is greater than 1 or negative (due to clock drift), reset streak
                Pair(1, currentTimestamp)
            }
        }
    }
}
