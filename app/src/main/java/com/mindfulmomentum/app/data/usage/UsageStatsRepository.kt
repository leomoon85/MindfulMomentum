package com.mindfulmomentum.app.data.usage

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Process
import android.provider.Settings
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

data class DailyUsagePoint(
    val dateIso: String,
    val label: String,
    val screenMinutes: Int,
    val unlockCount: Int,
    val lateNightChecks: Int
)

data class PersonalBaselineSummary(
    val hasUsagePermission: Boolean,
    val todayMinutes: Int,
    val usualMinutes: Int,
    val todayUnlocks: Int,
    val usualUnlocks: Int,
    val todayLateNightChecks: Int,
    val usualLateNightChecks: Int,
    val last7Days: List<DailyUsagePoint>
) {
    fun trendLabel(today: Int, usual: Int, unit: String): String {
        if (!hasUsagePermission || usual == 0) return "Grant Usage Access for your own trends"
        val diff = today - usual
        return when {
            diff <= -10 && unit == "min" -> "↓ ${-diff} min below your usual"
            diff >= 10 && unit == "min" -> "↑ $diff min above your usual"
            diff <= -2 -> "↓ ${-diff} fewer than your usual"
            diff >= 2 -> "↑ $diff more than your usual"
            else -> "~ near your usual"
        }
    }
}

class UsageStatsRepository(private val context: Context) {

    @Suppress("DEPRECATION")
    fun hasUsageAccess(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        } else {
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun createUsageAccessSettingsIntent(): Intent {
        return Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    /**
     * Computes a rolling 14-day Personal Baseline strictly on-device.
     * Raw events never leave the phone.
     */
    fun loadPersonalBaseline(bedtimeStartHour: Int = 22, bedtimeEndHour: Int = 7): PersonalBaselineSummary {
        if (!hasUsageAccess()) {
            return PersonalBaselineSummary(
                hasUsagePermission = false,
                todayMinutes = 0,
                usualMinutes = 0,
                todayUnlocks = 0,
                usualUnlocks = 0,
                todayLateNightChecks = 0,
                usualLateNightChecks = 0,
                last7Days = emptyList()
            )
        }

        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)

        val dailyPoints = (13L downTo 0L).map { daysAgo ->
            val date = today.minusDays(daysAgo)
            val startMs = date.atStartOfDay(zone).toInstant().toEpochMilli()
            val endMs = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli().coerceAtMost(System.currentTimeMillis())

            val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startMs, endMs)
            val totalMs = stats.orEmpty().sumOf { it.totalTimeInForeground }
            val minutes = (totalMs / 60_000L).toInt().coerceAtLeast(0)

            var unlocks = 0
            var lateNight = 0
            val events = usm.queryEvents(startMs, endMs)
            val event = UsageEvents.Event()
            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                if (event.eventType == UsageEvents.Event.KEYGUARD_HIDDEN) {
                    unlocks += 1
                    val hour = Instant.ofEpochMilli(event.timeStamp).atZone(zone).hour
                    val isLate = if (bedtimeStartHour > bedtimeEndHour) {
                        hour >= bedtimeStartHour || hour < bedtimeEndHour
                    } else {
                        hour in bedtimeStartHour until bedtimeEndHour
                    }
                    if (isLate) lateNight += 1
                }
            }

            val dayLabel = date.dayOfWeek.name.take(2).lowercase().replaceFirstChar { it.uppercase() }
            DailyUsagePoint(
                dateIso = date.toString(),
                label = dayLabel,
                screenMinutes = minutes,
                unlockCount = unlocks,
                lateNightChecks = lateNight
            )
        }

        val todayPoint = dailyPoints.last()
        val prior = dailyPoints.dropLast(1).filter { it.screenMinutes > 0 || it.unlockCount > 0 }
        val usualMinutes = if (prior.isEmpty()) todayPoint.screenMinutes else prior.map { it.screenMinutes }.average().roundToInt()
        val usualUnlocks = if (prior.isEmpty()) todayPoint.unlockCount else prior.map { it.unlockCount }.average().roundToInt()
        val usualLate = if (prior.isEmpty()) todayPoint.lateNightChecks else prior.map { it.lateNightChecks }.average().roundToInt()

        return PersonalBaselineSummary(
            hasUsagePermission = true,
            todayMinutes = todayPoint.screenMinutes,
            usualMinutes = usualMinutes,
            todayUnlocks = todayPoint.unlockCount,
            usualUnlocks = usualUnlocks,
            todayLateNightChecks = todayPoint.lateNightChecks,
            usualLateNightChecks = usualLate,
            last7Days = dailyPoints.takeLast(7)
        )
    }
}
