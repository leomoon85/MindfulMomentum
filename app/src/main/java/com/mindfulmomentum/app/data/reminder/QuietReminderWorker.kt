package com.mindfulmomentum.app.data.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.mindfulmomentum.app.MainActivity
import com.mindfulmomentum.app.R
import com.mindfulmomentum.app.data.local.AppDatabase
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

class QuietReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val goalId = inputData.getLong(KEY_GOAL_ID, -1L)
        if (goalId <= 0L) return Result.success()

        val db = AppDatabase.getInstance(applicationContext)
        val goal = db.goalDao().getGoalById(goalId) ?: return Result.success()
        if (!goal.remindersEnabled || goal.isArchived) return Result.success()

        // Respect quiet auto-softening: after 2 skips, stop repeating automatically
        if (goal.consecutiveSkips >= 2) return Result.success()

        val hasNotifPerm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else true

        if (!hasNotifPerm) return Result.success()

        val openIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            goalId.toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val message = "Time for your small step: \"${goal.smallTask}\" — or tap to take a rest day."
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentTitle(goal.title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_LOW) // Quiet, non-intrusive
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(goalId.toInt(), notification)
        return Result.success()
    }

    companion object {
        const val CHANNEL_ID = "quiet_reminders"
        const val KEY_GOAL_ID = "goal_id"

        fun ensureChannel(context: Context) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.reminder_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = context.getString(R.string.reminder_channel_desc)
                enableVibration(false)
            }
            manager.createNotificationChannel(channel)
        }

        fun schedule(context: Context, goalId: Long, hour: Int, minute: Int) {
            val now = LocalDateTime.now()
            var target = now.toLocalDate().atTime(LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59)))
            if (!target.isAfter(now)) target = target.plusDays(1)
            val initialDelayMinutes = Duration.between(now, target).toMinutes().coerceAtLeast(1L)

            val request = PeriodicWorkRequestBuilder<QuietReminderWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(initialDelayMinutes, TimeUnit.MINUTES)
                .setInputData(workDataOf(KEY_GOAL_ID to goalId))
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                workName(goalId),
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }

        fun cancel(context: Context, goalId: Long) {
            WorkManager.getInstance(context).cancelUniqueWork(workName(goalId))
        }

        private fun workName(goalId: Long) = "quiet_reminder_goal_$goalId"
    }
}
