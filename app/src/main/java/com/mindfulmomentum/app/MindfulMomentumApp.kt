package com.mindfulmomentum.app

import android.app.Application
import com.mindfulmomentum.app.data.export.LocalBackupManager
import com.mindfulmomentum.app.data.local.AppDatabase
import com.mindfulmomentum.app.data.reminder.QuietReminderWorker
import com.mindfulmomentum.app.data.repository.MindfulRepository
import com.mindfulmomentum.app.data.usage.UsageStatsRepository

class MindfulMomentumApp : Application() {
    lateinit var repository: MindfulRepository
        private set

    override fun onCreate() {
        super.onCreate()
        QuietReminderWorker.ensureChannel(this)
        val db = AppDatabase.getInstance(this)
        val usageRepo = UsageStatsRepository(this)
        val backupManager = LocalBackupManager(db)
        repository = MindfulRepository(this, db, usageRepo, backupManager)
    }
}
