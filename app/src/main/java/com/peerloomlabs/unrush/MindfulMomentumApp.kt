package com.peerloomlabs.unrush

import android.app.Application
import com.peerloomlabs.unrush.data.export.LocalBackupManager
import com.peerloomlabs.unrush.data.local.AppDatabase
import com.peerloomlabs.unrush.data.reminder.QuietReminderWorker
import com.peerloomlabs.unrush.data.repository.MindfulRepository
import com.peerloomlabs.unrush.data.usage.UsageStatsRepository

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
