package com.mindfulmomentum.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.mindfulmomentum.app.data.local.ReflectionEntity
import com.mindfulmomentum.app.data.local.TaskLogEntity
import com.mindfulmomentum.app.data.usage.DailyUsagePoint
import com.mindfulmomentum.app.data.usage.PersonalBaselineSummary
import com.mindfulmomentum.app.ui.components.CalmCard
import com.mindfulmomentum.app.ui.components.ScreenHeaderRow
import com.mindfulmomentum.app.ui.components.StarBalancePill
import com.mindfulmomentum.app.ui.components.TrendPill
import com.mindfulmomentum.app.ui.theme.MindfulTheme
import java.time.LocalDate

@Composable
fun PatternsScreen(
    baseline: PersonalBaselineSummary,
    recentLogs: List<TaskLogEntity>,
    reflections: List<ReflectionEntity>,
    starBalance: Int,
    onOpenStars: () -> Unit,
    onRequestUsageAccess: () -> Unit,
    onRefreshBaseline: () -> Unit
) {
    val c = MindfulTheme.colors
    val weekStartIso = LocalDate.now().minusDays(6).toString()
    val doneLast7 = recentLogs.count { it.dateIso >= weekStartIso && it.status == "DONE" }
    val restLast7 = recentLogs.count { it.dateIso >= weekStartIso && it.status == "REST" }
    val latestMood = reflections.firstOrNull { !it.mood.isNullOrBlank() }?.mood

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.canvas)
    ) {
        ScreenHeaderRow(
            title = "Patterns",
            subtitle = "Compared with your own usual — never a score",
            trailing = { StarBalancePill(balance = starBalance, onClick = onOpenStars) }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!baseline.hasUsagePermission) {
                item {
                    CalmCard(containerColor = c.slateSoft) {
                        Text(
                            text = "Optional on-device screen summaries",
                            style = MaterialTheme.typography.titleMedium,
                            color = c.textPrimary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Allow Android Usage Access to compare screen time, phone checks, and late-night use against your own 14-day baseline. Raw data never leaves this phone.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.textSecondary
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onRequestUsageAccess,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = c.slate,
                                    contentColor = c.canvas
                                ),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Enable on-device access")
                            }
                            TextButton(onClick = onRefreshBaseline) {
                                Text("Refresh", color = c.slate)
                            }
                        }
                    }
                }
            } else {
                item {
                    BaselineMetricCard(
                        title = "Screen time today",
                        valueText = "${baseline.todayMinutes} min",
                        usualText = "Your usual: ${baseline.usualMinutes} min",
                        trend = baseline.trendLabel(baseline.todayMinutes, baseline.usualMinutes, "min"),
                        points = baseline.last7Days,
                        selector = { it.screenMinutes }
                    )
                }
                item {
                    BaselineMetricCard(
                        title = "Phone checks (unlocks)",
                        valueText = "${baseline.todayUnlocks}",
                        usualText = "Your usual: ${baseline.usualUnlocks}",
                        trend = baseline.trendLabel(baseline.todayUnlocks, baseline.usualUnlocks, "checks"),
                        points = baseline.last7Days,
                        selector = { it.unlockCount }
                    )
                }
                item {
                    BaselineMetricCard(
                        title = "Late-night checks",
                        valueText = "${baseline.todayLateNightChecks}",
                        usualText = "Your usual: ${baseline.usualLateNightChecks}",
                        trend = baseline.trendLabel(
                            baseline.todayLateNightChecks,
                            baseline.usualLateNightChecks,
                            "checks"
                        ),
                        points = baseline.last7Days,
                        selector = { it.lateNightChecks }
                    )
                }
            }

            item {
                CalmCard {
                    Text(
                        text = "Tasks & rest days (last 7 days)",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.textPrimary
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(c.sageSoft)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "$doneLast7",
                                style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"),
                                color = c.sage
                            )
                            Text("Tasks completed", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(c.claySoft)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "$restLast7",
                                style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"),
                                color = c.clay
                            )
                            Text("Rest days taken", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                        }
                    }
                }
            }

            item {
                CalmCard {
                    Text(
                        text = "Optional mood check-in",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.textPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = latestMood?.let { "Most recent check-in: $it" }
                            ?: "Log an optional mood check-in in the Reflect tab whenever it helps.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.textSecondary
                    )
                }
            }

            item {
                Text(
                    text = "These trends are descriptive only—not a health score, risk level, or diagnosis.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textTertiary,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                )
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun BaselineMetricCard(
    title: String,
    valueText: String,
    usualText: String,
    trend: String,
    points: List<DailyUsagePoint>,
    selector: (DailyUsagePoint) -> Int
) {
    val c = MindfulTheme.colors
    CalmCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                Text(usualText, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                color = c.textPrimary
            )
        }
        Spacer(Modifier.height(8.dp))
        TrendPill(text = trend)

        if (points.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            val maxVal = points.maxOf { selector(it) }.coerceAtLeast(1)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                points.forEachIndexed { idx, p ->
                    val ratio = (selector(p).toFloat() / maxVal.toFloat()).coerceIn(0.12f, 1f)
                    val isToday = idx == points.lastIndex
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.55f)
                                .height((44f * ratio).dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isToday) c.sage else c.surfaceMuted)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = p.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isToday) c.textPrimary else c.textTertiary
                        )
                    }
                }
            }
        }
    }
}
