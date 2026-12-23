package com.peerloomlabs.unrush.data.export

import com.peerloomlabs.unrush.data.local.AppDatabase
import com.peerloomlabs.unrush.data.local.AppRuleEntity
import com.peerloomlabs.unrush.data.local.GoalEntity
import com.peerloomlabs.unrush.data.local.ReflectionEntity
import com.peerloomlabs.unrush.data.local.SettingEntity
import com.peerloomlabs.unrush.data.local.StarLedgerEntity
import com.peerloomlabs.unrush.data.local.TaskLogEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class LocalBackupSnapshot(
    val version: Int = 1,
    val exportedAtEpochMs: Long = System.currentTimeMillis(),
    val goals: List<GoalEntity>,
    val taskLogs: List<TaskLogEntity>,
    val appRules: List<AppRuleEntity>,
    val reflections: List<ReflectionEntity>,
    val starLedger: List<StarLedgerEntity>,
    val settings: List<SettingEntity>
)

/**
 * Zero-Server backup utility. User owns the exported JSON file via Android Storage Access Framework.
 */
class LocalBackupManager(private val db: AppDatabase) {
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }

    suspend fun exportJson(): String {
        val snapshot = LocalBackupSnapshot(
            goals = db.goalDao().getAllGoals(),
            taskLogs = db.taskLogDao().getAllLogs(),
            appRules = db.appRuleDao().getAllRules(),
            reflections = db.reflectionDao().getAllReflections(),
            starLedger = db.starLedgerDao().getAllEntries(),
            settings = db.settingDao().getAll()
        )
        return json.encodeToString(snapshot)
    }

    suspend fun importJson(raw: String) {
        val snapshot = json.decodeFromString<LocalBackupSnapshot>(raw)
        db.goalDao().clearAll()
        db.taskLogDao().clearAll()
        db.appRuleDao().clearAll()
        db.reflectionDao().clearAll()
        db.starLedgerDao().clearAll()
        db.settingDao().clearAll()

        snapshot.goals.forEach { db.goalDao().insert(it) }
        snapshot.taskLogs.forEach { db.taskLogDao().upsert(it) }
        snapshot.appRules.forEach { db.appRuleDao().upsert(it) }
        snapshot.reflections.forEach { db.reflectionDao().insert(it) }
        snapshot.starLedger.forEach { db.starLedgerDao().insert(it) }
        snapshot.settings.forEach { db.settingDao().upsert(it) }
    }
}
