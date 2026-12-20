package com.mindfulmomentum.app.data.repository

import android.content.Context
import com.mindfulmomentum.app.data.export.LocalBackupManager
import com.mindfulmomentum.app.data.local.AppDatabase
import com.mindfulmomentum.app.data.local.AppRuleEntity
import com.mindfulmomentum.app.data.local.DefaultSeedData
import com.mindfulmomentum.app.data.local.GoalEntity
import com.mindfulmomentum.app.data.local.ReflectionEntity
import com.mindfulmomentum.app.data.local.SettingEntity
import com.mindfulmomentum.app.data.local.SettingKeys
import com.mindfulmomentum.app.data.local.StarLedgerEntity
import com.mindfulmomentum.app.data.local.TaskLogEntity
import com.mindfulmomentum.app.data.reminder.QuietReminderWorker
import com.mindfulmomentum.app.data.usage.PersonalBaselineSummary
import com.mindfulmomentum.app.data.usage.UsageStatsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.YearMonth

/**
 * Clean boundary for future Play Store Billing Library wiring without any backend server.
 */
interface StarPurchaseProvider {
    suspend fun purchaseStars(count: Int): Result<Int>
}

class LocalSimulatedStarPurchaseProvider : StarPurchaseProvider {
    override suspend fun purchaseStars(count: Int): Result<Int> {
        return Result.success(count)
    }
}

class MindfulRepository(
    private val context: Context,
    private val db: AppDatabase,
    private val usageRepo: UsageStatsRepository,
    private val backupManager: LocalBackupManager,
    private val starPurchaseProvider: StarPurchaseProvider = LocalSimulatedStarPurchaseProvider()
) {
    val activeGoals: Flow<List<GoalEntity>> = db.goalDao().observeActiveGoals()
    val appRules: Flow<List<AppRuleEntity>> = db.appRuleDao().observeRules()
    val reflections: Flow<List<ReflectionEntity>> = db.reflectionDao().observeReflections()
    val starBalance: Flow<Int> = db.starLedgerDao().observeBalance()
    val starLedger: Flow<List<StarLedgerEntity>> = db.starLedgerDao().observeLedger()
    val monthlyPurchasedStars: Flow<Int> = db.starLedgerDao().observeMonthlyPurchased(YearMonth.now().toString())
    val recentLogs: Flow<List<TaskLogEntity>> = db.taskLogDao().observeLogsSince(LocalDate.now().minusDays(30).toString())

    val settingsMap: Flow<Map<String, String>> = db.settingDao().observeAll().map { list ->
        list.associate { it.key to it.value }
    }

    suspend fun initialize() {
        DefaultSeedData.ensureSeeded(db)
    }

    fun loadPersonalBaseline(bedtimeStartHour: Int = 22, bedtimeEndHour: Int = 7): PersonalBaselineSummary {
        return usageRepo.loadPersonalBaseline(bedtimeStartHour, bedtimeEndHour)
    }

    fun createUsageAccessIntent() = usageRepo.createUsageAccessSettingsIntent()

    suspend fun toggleTaskDone(goal: GoalEntity, currentlyDone: Boolean) {
        val todayIso = LocalDate.now().toString()
        if (currentlyDone) {
            db.taskLogDao().delete(goal.id, todayIso)
        } else {
            db.taskLogDao().upsert(TaskLogEntity(goal.id, todayIso, "DONE"))
            db.goalDao().update(goal.copy(consecutiveSkips = 0))
            db.starLedgerDao().insert(
                StarLedgerEntity(
                    delta = 1,
                    source = "TASK",
                    note = "Completed: ${goal.smallTask}",
                    yearMonth = YearMonth.now().toString()
                )
            )
        }
    }

    suspend fun markRestDay(goal: GoalEntity) {
        val todayIso = LocalDate.now().toString()
        db.taskLogDao().upsert(TaskLogEntity(goal.id, todayIso, "REST"))
        // Rest days never subtract Stars or break progress
        db.goalDao().update(goal.copy(consecutiveSkips = 0))
    }

    suspend fun addGoal(
        title: String,
        smallTask: String,
        rewardType: String,
        rewardLabel: String,
        remindersEnabled: Boolean,
        reminderHour: Int?,
        reminderMinute: Int?
    ) {
        val id = db.goalDao().insert(
            GoalEntity(
                title = title.trim(),
                smallTask = smallTask.trim(),
                rewardType = rewardType,
                rewardLabel = rewardLabel.trim(),
                remindersEnabled = remindersEnabled,
                reminderHour = reminderHour,
                reminderMinute = reminderMinute
            )
        )
        if (remindersEnabled && reminderHour != null && reminderMinute != null) {
            QuietReminderWorker.schedule(context, id, reminderHour, reminderMinute)
        }
    }

    suspend fun updateGoalReminder(goal: GoalEntity, enabled: Boolean, hour: Int?, minute: Int?) {
        val updated = goal.copy(
            remindersEnabled = enabled,
            reminderHour = hour ?: goal.reminderHour ?: 18,
            reminderMinute = minute ?: goal.reminderMinute ?: 0,
            consecutiveSkips = 0
        )
        db.goalDao().update(updated)
        if (enabled && updated.reminderHour != null && updated.reminderMinute != null) {
            QuietReminderWorker.schedule(context, updated.id, updated.reminderHour, updated.reminderMinute)
        } else {
            QuietReminderWorker.cancel(context, updated.id)
        }
    }

    suspend fun archiveGoal(goal: GoalEntity) {
        QuietReminderWorker.cancel(context, goal.id)
        db.goalDao().update(goal.copy(isArchived = true, remindersEnabled = false))
    }

    suspend fun upsertAppRule(rule: AppRuleEntity) {
        db.appRuleDao().upsert(rule)
    }

    suspend fun recordMindfulClose(rule: AppRuleEntity) {
        db.appRuleDao().upsert(
            rule.copy(
                unlockAttempts = rule.unlockAttempts + 1,
                mindfulCloses = rule.mindfulCloses + 1
            )
        )
    }

    suspend fun recordOpenWithoutStar(rule: AppRuleEntity) {
        db.appRuleDao().upsert(rule.copy(unlockAttempts = rule.unlockAttempts + 1))
    }

    suspend fun spendStarForUnlock(rule: AppRuleEntity): Boolean {
        val balance = db.starLedgerDao().getBalance()
        if (balance <= 0) return false
        db.starLedgerDao().insert(
            StarLedgerEntity(
                delta = -1,
                source = "APP_UNLOCK",
                note = "Used 1 Star for ${rule.sessionMinutes} min in ${rule.appLabel}",
                yearMonth = YearMonth.now().toString()
            )
        )
        db.appRuleDao().upsert(rule.copy(unlockAttempts = rule.unlockAttempts + 1))
        return true
    }

    /**
     * Respects the user's hard monthly paid-Star cap (default 10 Stars = ₹100; 0 = Earn-Only mode).
     */
    suspend fun buyStarsRespectingCap(count: Int): Result<String> {
        val yearMonth = YearMonth.now().toString()
        val cap = db.settingDao().getValue(SettingKeys.MONTHLY_PAID_STAR_CAP)?.toIntOrNull()
            ?: StarPolicy.DEFAULT_MONTHLY_PAID_CAP
        val alreadyPurchased = db.starLedgerDao().getMonthlyPurchased(yearMonth)
        if (!StarPolicy.canPurchase(alreadyPurchased, count, cap)) {
            return Result.failure(
                IllegalStateException("Monthly cap reached ($alreadyPurchased/$cap paid Stars). Earn Stars free with small tasks.")
            )
        }
        return starPurchaseProvider.purchaseStars(count).map { added ->
            val rupees = StarPolicy.priceInRupees(added)
            db.starLedgerDao().insert(
                StarLedgerEntity(
                    delta = added,
                    source = "PURCHASE",
                    note = "Top-up: $added Star${if (added > 1) "s" else ""} (₹$rupees · local demo ledger)",
                    yearMonth = yearMonth
                )
            )
            "Added $added Star${if (added > 1) "s" else ""}."
        }
    }

    suspend fun saveReflection(
        mood: String?,
        easiestNote: String,
        triggerTags: Set<String>,
        adjustmentNote: String
    ) {
        val weekStart = LocalDate.now().with(java.time.DayOfWeek.MONDAY).toString()
        db.reflectionDao().insert(
            ReflectionEntity(
                weekStartIso = weekStart,
                mood = mood,
                easiestNote = easiestNote.trim(),
                triggerTagsCsv = triggerTags.joinToString(","),
                adjustmentNote = adjustmentNote.trim()
            )
        )
        db.starLedgerDao().insert(
            StarLedgerEntity(
                delta = 1,
                source = "REFLECTION",
                note = "Completed Weekly Reflection",
                yearMonth = YearMonth.now().toString()
            )
        )
    }

    suspend fun setSetting(key: String, value: String) {
        db.settingDao().upsert(SettingEntity(key, value))
    }

    suspend fun exportBackupJson(): String = backupManager.exportJson()

    suspend fun importBackupJson(raw: String) = backupManager.importJson(raw)

    suspend fun wipeAllData() {
        db.goalDao().clearAll()
        db.taskLogDao().clearAll()
        db.appRuleDao().clearAll()
        db.reflectionDao().clearAll()
        db.starLedgerDao().clearAll()
        db.settingDao().clearAll()
        DefaultSeedData.ensureSeeded(db)
    }
}
