package com.example

import com.example.data.local.LevelProgressEntity
import com.example.data.local.LoginStreakEntity
import com.example.data.local.ProgressDao
import com.example.data.repository.ProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

class ExampleUnitTest {

    private val dummyProgressDao = object : ProgressDao {
        override fun getAllProgressFlow(): Flow<List<LevelProgressEntity>> = emptyFlow()
        override suspend fun getProgressByLevel(level: Int): LevelProgressEntity? = null
        override suspend fun insertProgress(progress: LevelProgressEntity) {}
        override suspend fun clearAllProgress() {}
        override fun getLoginStreakFlow(): Flow<LoginStreakEntity?> = emptyFlow()
        override suspend fun getLoginStreak(): LoginStreakEntity? = null
        override suspend fun insertLoginStreak(streak: LoginStreakEntity) {}
    }

    @Test
    fun testLoginStreak_FirstTimeLogin() {
        val repo = ProgressRepository(dummyProgressDao)
        val currentTimestamp = System.currentTimeMillis()
        val (newStreak, newTimestamp) = repo.calculateNewStreak(
            lastTimestamp = 0L,
            currentTimestamp = currentTimestamp,
            currentStreak = 0
        )
        assertEquals(1, newStreak)
        assertEquals(currentTimestamp, newTimestamp)
    }

    @Test
    fun testLoginStreak_SameDayLogin() {
        val repo = ProgressRepository(dummyProgressDao)
        val currentTimestamp = System.currentTimeMillis()
        val (newStreak, newTimestamp) = repo.calculateNewStreak(
            lastTimestamp = currentTimestamp,
            currentTimestamp = currentTimestamp,
            currentStreak = 3
        )
        assertEquals(3, newStreak)
        assertEquals(currentTimestamp, newTimestamp)
    }

    @Test
    fun testLoginStreak_NextConsecutiveDayLogin() {
        val repo = ProgressRepository(dummyProgressDao)
        val lastTimestamp = Instant.parse("2026-06-30T10:00:00Z").toEpochMilli()
        val currentTimestamp = Instant.parse("2026-07-01T12:00:00Z").toEpochMilli()
        val (newStreak, newTimestamp) = repo.calculateNewStreak(
            lastTimestamp = lastTimestamp,
            currentTimestamp = currentTimestamp,
            currentStreak = 5
        )
        assertEquals(6, newStreak)
        assertEquals(currentTimestamp, newTimestamp)
    }

    @Test
    fun testLoginStreak_BrokenStreakLogin() {
        val repo = ProgressRepository(dummyProgressDao)
        val lastTimestamp = Instant.parse("2026-06-20T10:00:00Z").toEpochMilli()
        val currentTimestamp = Instant.parse("2026-06-25T12:00:00Z").toEpochMilli()
        val (newStreak, newTimestamp) = repo.calculateNewStreak(
            lastTimestamp = lastTimestamp,
            currentTimestamp = currentTimestamp,
            currentStreak = 10
        )
        assertEquals(1, newStreak)
        assertEquals(currentTimestamp, newTimestamp)
    }
}
