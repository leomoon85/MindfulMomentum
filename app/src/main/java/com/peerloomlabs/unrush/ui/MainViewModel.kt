package com.peerloomlabs.unrush.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.peerloomlabs.unrush.MindfulMomentumApp
import com.peerloomlabs.unrush.data.local.AppRuleEntity
import com.peerloomlabs.unrush.data.local.GoalEntity
import com.peerloomlabs.unrush.data.local.ReflectionEntity
import com.peerloomlabs.unrush.data.local.SettingKeys
import com.peerloomlabs.unrush.data.local.StarLedgerEntity
import com.peerloomlabs.unrush.data.local.TaskLogEntity
import com.peerloomlabs.unrush.data.usage.PersonalBaselineSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = (application as MindfulMomentumApp).repository

    val goals: StateFlow<List<GoalEntity>> = repo.activeGoals.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val appRules: StateFlow<List<AppRuleEntity>> = repo.appRules.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val reflections: StateFlow<List<ReflectionEntity>> = repo.reflections.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val starBalance: StateFlow<Int> = repo.starBalance.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), 0
    )
    val starLedger: StateFlow<List<StarLedgerEntity>> = repo.starLedger.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val monthlyPurchasedStars: StateFlow<Int> = repo.monthlyPurchasedStars.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), 0
    )
    val recentLogs: StateFlow<List<TaskLogEntity>> = repo.recentLogs.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val settings: StateFlow<Map<String, String>> = repo.settingsMap.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap()
    )

    private val _baseline = MutableStateFlow(
        PersonalBaselineSummary(
            hasUsagePermission = false,
            todayMinutes = 0,
            usualMinutes = 0,
            todayUnlocks = 0,
            usualUnlocks = 0,
            todayLateNightChecks = 0,
            usualLateNightChecks = 0,
            last7Days = emptyList()
        )
    )
    val baseline: StateFlow<PersonalBaselineSummary> = _baseline.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repo.initialize()
            refreshBaseline()
        }
    }

    fun refreshBaseline() {
        viewModelScope.launch {
            val start = settings.value[SettingKeys.BEDTIME_START_HOUR]?.toIntOrNull() ?: 22
            val end = settings.value[SettingKeys.BEDTIME_END_HOUR]?.toIntOrNull() ?: 7
            val summary = withContext(Dispatchers.IO) {
                repo.loadPersonalBaseline(start, end)
            }
            _baseline.value = summary
        }
    }

    fun usageAccessIntent(): Intent = repo.createUsageAccessIntent()

    fun toggleTaskDone(goal: GoalEntity, currentlyDone: Boolean) {
        viewModelScope.launch {
            repo.toggleTaskDone(goal, currentlyDone)
            if (!currentlyDone) {
                _statusMessage.value = "Nice step. +1 Star earned."
            }
        }
    }

    fun markRestDay(goal: GoalEntity) {
        viewModelScope.launch {
            repo.markRestDay(goal)
            _statusMessage.value = "Rest day saved. Missed days never erase your progress."
        }
    }

    fun addGoal(
        title: String,
        smallTask: String,
        rewardType: String,
        rewardLabel: String,
        remindersEnabled: Boolean,
        hour: Int?,
        minute: Int?
    ) {
        if (title.isBlank() || smallTask.isBlank()) return
        viewModelScope.launch {
            repo.addGoal(title, smallTask, rewardType, rewardLabel, remindersEnabled, hour, minute)
            _statusMessage.value = "Goal added."
        }
    }

    fun toggleReminder(goal: GoalEntity, enabled: Boolean) {
        viewModelScope.launch {
            repo.updateGoalReminder(goal, enabled, goal.reminderHour ?: 18, goal.reminderMinute ?: 0)
            _statusMessage.value = if (enabled) "Quiet reminder on." else "Reminder paused."
        }
    }

    fun archiveGoal(goal: GoalEntity) {
        viewModelScope.launch {
            repo.archiveGoal(goal)
            _statusMessage.value = "Goal archived."
        }
    }

    fun upsertAppRule(rule: AppRuleEntity) {
        viewModelScope.launch { repo.upsertAppRule(rule) }
    }

    fun recordMindfulClose(rule: AppRuleEntity) {
        viewModelScope.launch {
            repo.recordMindfulClose(rule)
            _statusMessage.value = "Paused and closed ${rule.appLabel}."
        }
    }

    fun recordOpenWithoutStar(rule: AppRuleEntity) {
        viewModelScope.launch { repo.recordOpenWithoutStar(rule) }
    }

    fun spendStarForUnlock(rule: AppRuleEntity, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = repo.spendStarForUnlock(rule)
            if (ok) {
                _statusMessage.value = "Used 1 Star for ${rule.sessionMinutes} min in ${rule.appLabel}."
            }
            onResult(ok)
        }
    }

    fun buyStars(count: Int) {
        viewModelScope.launch {
            val res = repo.buyStarsRespectingCap(count)
            res.onSuccess { _statusMessage.value = it }
                .onFailure { _statusMessage.value = it.message ?: "Monthly cap reached." }
        }
    }

    fun saveReflection(mood: String?, easiest: String, triggers: Set<String>, adjustment: String) {
        viewModelScope.launch {
            repo.saveReflection(mood, easiest, triggers, adjustment)
            _statusMessage.value = "Reflection saved locally. +1 Star earned."
        }
    }

    fun setSetting(key: String, value: String) {
        viewModelScope.launch { repo.setSetting(key, value) }
    }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) { repo.exportBackupJson() }

    fun importBackupJson(raw: String) {
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) { repo.importBackupJson(raw) }
            }.onSuccess {
                _statusMessage.value = "Backup restored on this device."
            }.onFailure {
                _statusMessage.value = "Could not read backup file."
            }
        }
    }

    fun wipeAllData() {
        viewModelScope.launch {
            repo.wipeAllData()
            _statusMessage.value = "All local data cleared."
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }
}
