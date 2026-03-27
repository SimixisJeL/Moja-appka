package sk.mojaciele.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals")
    fun getAllGoals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals")
    suspend fun getAllGoalsOnce(): List<GoalEntity>

    @Query("SELECT * FROM goals WHERE id = :id")
    suspend fun getGoalById(id: String): GoalEntity?

    @Query("UPDATE goals SET current = :newValue WHERE id = :id")
    suspend fun updateCurrent(id: String, newValue: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: GoalEntity)

    @Insert
    suspend fun insertLogEntry(entry: LogEntry)

    @Query("SELECT * FROM log_entries WHERE goalId = :goalId ORDER BY timestamp DESC")
    fun getLogEntries(goalId: String): Flow<List<LogEntry>>

    @Query("DELETE FROM log_entries WHERE id = :id")
    suspend fun deleteLogEntry(id: Long)

    @Query("SELECT COUNT(*) FROM goals")
    suspend fun getGoalCount(): Int
}
