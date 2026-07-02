package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "login_streak")
data class LoginStreakEntity(
    @PrimaryKey val id: Int = 1,
    val streakCount: Int = 0,
    val lastLoginTimestamp: Long = 0L
)
