package com.peerloomlabs.unrush.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import java.time.LocalDate
import java.time.YearMonth

@Database(
    entities = [
        GoalEntity::class,
        TaskLogEntity::class,
        AppRuleEntity::class,
        ReflectionEntity::class,
        StarLedgerEntity::class,
        SettingEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun goalDao(): GoalDao
    abstract fun taskLogDao(): TaskLogDao
    abstract fun appRuleDao(): AppRuleDao
    abstract fun reflectionDao(): ReflectionDao
    abstract fun starLedgerDao(): StarLedgerDao
    abstract fun settingDao(): SettingDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mindful_momentum.db"
                ).build().also { instance = it }
            }
        }
    }
}

object DefaultSeedData {
    suspend fun ensureSeeded(db: AppDatabase) {
        if (db.settingDao().getValue(SettingKeys.ONBOARDING_COMPLETE) != null) return

        val today = LocalDate.now()
        val yearMonth = YearMonth.now().toString()

        val walkId = db.goalDao().insert(
            GoalEntity(
                title = "Walk more",
                smallTask = "Walk for 15 minutes",
                rewardType = "EARNED_TIME",
                rewardLabel = "1 Star (20 min optional app time)",
                reminderHour = 17,
                reminderMinute = 30,
                remindersEnabled = false
            )
        )
        val bedtimeId = db.goalDao().insert(
            GoalEntity(
                title = "Keep a regular bedtime",
                smallTask = "Put my phone away 30 min before bed",
                rewardType = "NON_SCREEN",
                rewardLabel = "Read 5 pages or stretch",
                reminderHour = 22,
                reminderMinute = 0,
                remindersEnabled = false
            )
        )
        db.goalDao().insert(
            GoalEntity(
                title = "Spend less time scrolling",
                smallTask = "Pause and check in before opening social apps",
                rewardType = "FOCUS_SESSION",
                rewardLabel = "25-min calm focus block",
                remindersEnabled = false
            )
        )

        // Gentle starter history so consistency summary feels alive without faking perfection
        listOf(1L, 2L, 4L, 5L).forEach { daysAgo ->
            db.taskLogDao().upsert(
                TaskLogEntity(walkId, today.minusDays(daysAgo).toString(), "DONE")
            )
        }
        db.taskLogDao().upsert(
            TaskLogEntity(bedtimeId, today.minusDays(1).toString(), "DONE")
        )
        db.taskLogDao().upsert(
            TaskLogEntity(bedtimeId, today.minusDays(3).toString(), "REST")
        )

        db.appRuleDao().upsert(
            AppRuleEntity("com.instagram.android", "Instagram", pauseEnabled = true, starUnlockEnabled = true, sessionMinutes = 20, pauseSeconds = 4)
        )
        db.appRuleDao().upsert(
            AppRuleEntity("com.zhiliaoapp.musically", "TikTok", pauseEnabled = true, starUnlockEnabled = true, sessionMinutes = 15, pauseSeconds = 4)
        )
        db.appRuleDao().upsert(
            AppRuleEntity("com.google.android.youtube", "YouTube Shorts", pauseEnabled = true, starUnlockEnabled = false, sessionMinutes = 20, pauseSeconds = 3)
        )

        db.starLedgerDao().insert(
            StarLedgerEntity(
                delta = 2,
                source = "TASK",
                note = "Welcome starter Stars from your recent habits",
                yearMonth = yearMonth
            )
        )

        val defaultSettings = listOf(
            SettingEntity(SettingKeys.WIND_DOWN_DARK, "false"),
            SettingEntity(SettingKeys.MONTHLY_PAID_STAR_CAP, "10"),
            SettingEntity(SettingKeys.ALLOW_OPEN_ONCE_OVERRIDE, "true"),
            SettingEntity(SettingKeys.REDUCED_MOTION, "false"),
            SettingEntity(SettingKeys.BEDTIME_START_HOUR, "22"),
            SettingEntity(SettingKeys.BEDTIME_END_HOUR, "7"),
            SettingEntity(SettingKeys.OFFLINE_ALTERNATIVES, "5-min walk|Drink water|Stretch|Listen to a song|Read 2 pages"),
            SettingEntity(SettingKeys.ONBOARDING_COMPLETE, "true")
        )
        defaultSettings.forEach { db.settingDao().upsert(it) }
    }
}
