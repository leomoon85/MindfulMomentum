package com.peerloomlabs.unrush.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val smallTask: String,
    val rewardType: String, // "EARNED_TIME" | "FOCUS_SESSION" | "NON_SCREEN"
    val rewardLabel: String,
    val reminderHour: Int? = null,
    val reminderMinute: Int? = null,
    val remindersEnabled: Boolean = false,
    val consecutiveSkips: Int = 0,
    val isArchived: Boolean = false,
    val createdAtEpochMs: Long = System.currentTimeMillis()
)

@Serializable
@Entity(
    tableName = "task_logs",
    primaryKeys = ["goalId", "dateIso"]
)
data class TaskLogEntity(
    val goalId: Long,
    val dateIso: String, // YYYY-MM-DD
    val status: String,  // "DONE" | "REST"
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "app_rules")
data class AppRuleEntity(
    @PrimaryKey val packageName: String,
    val appLabel: String,
    val pauseEnabled: Boolean = true,
    val starUnlockEnabled: Boolean = true,
    val sessionMinutes: Int = 20,
    val pauseSeconds: Int = 4,
    val unlockAttempts: Int = 0,
    val mindfulCloses: Int = 0
)

@Serializable
@Entity(tableName = "reflections")
data class ReflectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val weekStartIso: String,
    val mood: String?,          // "Calm" | "Okay" | "Stretched" | "Tired"
    val easiestNote: String,
    val triggerTagsCsv: String, // e.g. "Boredom,Habit"
    val adjustmentNote: String,
    val createdAtEpochMs: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "star_ledger")
data class StarLedgerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val delta: Int,            // +1 earned, +1 purchased, -1 spent
    val source: String,        // "TASK" | "REFLECTION" | "PURCHASE" | "APP_UNLOCK" | "REWARD"
    val note: String,
    val yearMonth: String,     // YYYY-MM for monthly paid cap calculation
    val createdAtEpochMs: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "settings")
data class SettingEntity(
    @PrimaryKey val key: String,
    val value: String
)

object SettingKeys {
    const val WIND_DOWN_DARK = "wind_down_dark"
    const val MONTHLY_PAID_STAR_CAP = "monthly_paid_star_cap" // default 10 (₹100), 0 = Earn-Only
    const val ALLOW_OPEN_ONCE_OVERRIDE = "allow_open_once_override"
    const val REDUCED_MOTION = "reduced_motion"
    const val BEDTIME_START_HOUR = "bedtime_start_hour"
    const val BEDTIME_END_HOUR = "bedtime_end_hour"
    const val ONBOARDING_COMPLETE = "onboarding_complete"
    const val RULES_PAUSED_UNTIL_MS = "rules_paused_until_ms"
    const val OFFLINE_ALTERNATIVES = "offline_alternatives"
    const val LAST_INTENTIONALITY = "last_intentionality"
}
