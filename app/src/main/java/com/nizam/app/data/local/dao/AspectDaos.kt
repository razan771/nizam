package com.nizam.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nizam.app.data.local.entity.DhikrCategory
import com.nizam.app.data.local.entity.DhikrEntity
import com.nizam.app.data.local.entity.HabitEntity
import com.nizam.app.data.local.entity.HabitLogEntity
import com.nizam.app.data.local.entity.HealthLogEntity
import com.nizam.app.data.local.entity.SavingsGoalEntity
import com.nizam.app.data.local.entity.SavingsTransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DhikrDao {
    @Query("SELECT * FROM dhikr_items ORDER BY category, id")
    fun observeAll(): Flow<List<DhikrEntity>>

    @Query("SELECT * FROM dhikr_items WHERE category = :category ORDER BY id")
    fun observeByCategory(category: DhikrCategory): Flow<List<DhikrEntity>>

    @Query("SELECT * FROM dhikr_items")
    suspend fun getAll(): List<DhikrEntity>

    @Query("SELECT * FROM dhikr_items WHERE id = :id")
    suspend fun getById(id: Long): DhikrEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<DhikrEntity>)

    @Update
    suspend fun update(item: DhikrEntity)

    @Query("UPDATE dhikr_items SET currentCount = 0, lastResetEpochDay = :epochDay WHERE lastResetEpochDay < :epochDay")
    suspend fun resetOutdatedCounts(epochDay: Long)
}

@Dao
interface SavingsDao {
    @Query("SELECT * FROM savings_goals ORDER BY createdAt DESC")
    fun observeGoals(): Flow<List<SavingsGoalEntity>>

    @Query("SELECT * FROM savings_transactions WHERE goalId = :goalId ORDER BY timestamp DESC")
    fun observeTransactions(goalId: Long): Flow<List<SavingsTransactionEntity>>

    @Query("SELECT * FROM savings_goals WHERE id = :goalId")
    suspend fun getGoalById(goalId: Long): SavingsGoalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: SavingsGoalEntity): Long

    @Update
    suspend fun updateGoal(goal: SavingsGoalEntity)

    @Delete
    suspend fun deleteGoal(goal: SavingsGoalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: SavingsTransactionEntity): Long
}

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE isActive = 1 ORDER BY id DESC")
    fun observeActiveHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE id = :id")
    suspend fun getById(id: Long): HabitEntity?

    @Query("SELECT * FROM habits WHERE isActive = 1")
    suspend fun getActiveHabits(): List<HabitEntity>

    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId AND dateEpochDay = :epochDay LIMIT 1")
    suspend fun getLogForDay(habitId: Long, epochDay: Long): HabitLogEntity?

    @Query("SELECT * FROM habit_logs WHERE dateEpochDay = :epochDay")
    fun observeDayLogs(epochDay: Long): Flow<List<HabitLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity): Long

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Delete
    suspend fun deleteHabit(habit: HabitEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: HabitLogEntity)
}

@Dao
interface HealthDao {
    @Query("SELECT * FROM health_logs WHERE dateEpochDay = :epochDay")
    fun observeDayLog(epochDay: Long): Flow<HealthLogEntity?>

    @Query("SELECT * FROM health_logs WHERE dateEpochDay = :epochDay")
    suspend fun getDayLog(epochDay: Long): HealthLogEntity?

    @Query("SELECT * FROM health_logs ORDER BY dateEpochDay DESC LIMIT 7")
    fun observeRecentLogs(): Flow<List<HealthLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(log: HealthLogEntity)
}
