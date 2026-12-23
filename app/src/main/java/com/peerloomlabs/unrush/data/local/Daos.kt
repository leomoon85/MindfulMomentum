package com.peerloomlabs.unrush.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals WHERE isArchived = 0 ORDER BY createdAtEpochMs ASC")
    fun observeActiveGoals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals ORDER BY createdAtEpochMs ASC")
    suspend fun getAllGoals(): List<GoalEntity>

    @Query("SELECT * FROM goals WHERE id = :id LIMIT 1")
    suspend fun getGoalById(id: Long): GoalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(goal: GoalEntity): Long

    @Update
    suspend fun update(goal: GoalEntity)

    @Query("DELETE FROM goals")
    suspend fun clearAll()
}

@Dao
interface TaskLogDao {
    @Query("SELECT * FROM task_logs WHERE dateIso >= :sinceIso ORDER BY dateIso DESC")
    fun observeLogsSince(sinceIso: String): Flow<List<TaskLogEntity>>

    @Query("SELECT * FROM task_logs ORDER BY dateIso DESC")
    suspend fun getAllLogs(): List<TaskLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(log: TaskLogEntity)

    @Query("DELETE FROM task_logs WHERE goalId = :goalId AND dateIso = :dateIso")
    suspend fun delete(goalId: Long, dateIso: String)

    @Query("DELETE FROM task_logs")
    suspend fun clearAll()
}

@Dao
interface AppRuleDao {
    @Query("SELECT * FROM app_rules ORDER BY appLabel ASC")
    fun observeRules(): Flow<List<AppRuleEntity>>

    @Query("SELECT * FROM app_rules ORDER BY appLabel ASC")
    suspend fun getAllRules(): List<AppRuleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(rule: AppRuleEntity)

    @Query("DELETE FROM app_rules WHERE packageName = :packageName")
    suspend fun delete(packageName: String)

    @Query("DELETE FROM app_rules")
    suspend fun clearAll()
}

@Dao
interface ReflectionDao {
    @Query("SELECT * FROM reflections ORDER BY createdAtEpochMs DESC")
    fun observeReflections(): Flow<List<ReflectionEntity>>

    @Query("SELECT * FROM reflections ORDER BY createdAtEpochMs DESC")
    suspend fun getAllReflections(): List<ReflectionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reflection: ReflectionEntity): Long

    @Query("DELETE FROM reflections")
    suspend fun clearAll()
}

@Dao
interface StarLedgerDao {
    @Query("SELECT * FROM star_ledger ORDER BY createdAtEpochMs DESC")
    fun observeLedger(): Flow<List<StarLedgerEntity>>

    @Query("SELECT COALESCE(SUM(delta), 0) FROM star_ledger")
    fun observeBalance(): Flow<Int>

    @Query("SELECT COALESCE(SUM(delta), 0) FROM star_ledger")
    suspend fun getBalance(): Int

    @Query("SELECT COALESCE(SUM(delta), 0) FROM star_ledger WHERE source = 'PURCHASE' AND yearMonth = :yearMonth")
    fun observeMonthlyPurchased(yearMonth: String): Flow<Int>

    @Query("SELECT COALESCE(SUM(delta), 0) FROM star_ledger WHERE source = 'PURCHASE' AND yearMonth = :yearMonth")
    suspend fun getMonthlyPurchased(yearMonth: String): Int

    @Query("SELECT * FROM star_ledger ORDER BY createdAtEpochMs DESC")
    suspend fun getAllEntries(): List<StarLedgerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: StarLedgerEntity): Long

    @Query("DELETE FROM star_ledger")
    suspend fun clearAll()
}

@Dao
interface SettingDao {
    @Query("SELECT * FROM settings")
    fun observeAll(): Flow<List<SettingEntity>>

    @Query("SELECT * FROM settings")
    suspend fun getAll(): List<SettingEntity>

    @Query("SELECT value FROM settings WHERE key = :key LIMIT 1")
    suspend fun getValue(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(setting: SettingEntity)

    @Query("DELETE FROM settings")
    suspend fun clearAll()
}
