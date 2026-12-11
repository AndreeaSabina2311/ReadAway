package com.example.readaway.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.readaway.data.model.UserGoalStats
import kotlinx.coroutines.flow.Flow

@Dao
interface UserStatsDao {
    @Query("SELECT * FROM user_goal_stats WHERE id = 1")
    fun getUserStats(): Flow<UserGoalStats?>

    @Query("SELECT * FROM user_goal_stats WHERE id = 1")
    suspend fun getUserStatsSync(): UserGoalStats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateStats(stats: UserGoalStats)

    @Update
    suspend fun updateStats(stats: UserGoalStats)
}
