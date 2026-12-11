package com.example.readaway.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_goal_stats")
data class UserGoalStats(
    @PrimaryKey
    val id: Long = 1,
    val dailyPageGoal: Int = 20,
    val currentStreak: Int = 0,
    val lastReadDate: String = "",
    val totalPagesRead: Int = 0
)
