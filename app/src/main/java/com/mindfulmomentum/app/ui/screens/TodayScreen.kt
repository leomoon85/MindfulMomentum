package com.mindfulmomentum.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.PauseCircle
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.mindfulmomentum.app.data.local.AppRuleEntity
import com.mindfulmomentum.app.data.local.GoalEntity
import com.mindfulmomentum.app.data.local.TaskLogEntity
import com.mindfulmomentum.app.data.usage.PersonalBaselineSummary
import com.mindfulmomentum.app.ui.components.CalmCard
import com.mindfulmomentum.app.ui.components.ScreenHeaderRow
import com.mindfulmomentum.app.ui.components.StarBalancePill
import com.mindfulmomentum.app.ui.theme.MindfulTheme
import java.time.LocalDate

@Composable
fun TodayScreen(
    goals: List<GoalEntity>,
    recentLogs: List<TaskLogEntity>,
    appRules: List<AppRuleEntity>,
    starBalance: Int,
    baseline: PersonalBaselineSummary,
    onToggleTask: (GoalEntity, Boolean) -> Unit,
    onRestDay: (GoalEntity) -> Unit,
    onOpenStars: () -> Unit,
    onOpenResearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onTriggerUnlockPause: (AppRuleEntity) -> Unit
) {
    val c = MindfulTheme.colors
    val todayIso = LocalDate.now().toString()
    val weekStartIso = LocalDate.now().minusDays(6).toString()

    val logsByGoalToday = recentLogs
        .filter { it.dateIso == todayIso }
        .associateBy { it.goalId }

    val activeDaysThisWeek = recentLogs
        .filter { it.dateIso >= weekStartIso && it.status == "DONE" }
        .map { it.dateIso }
        .distinct()
        .size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.canvas)
    ) {
        ScreenHeaderRow(
            title = "Today",
            subtitle = "Active $activeDaysThisWeek of the last 7 days · No streak resets",
            trailing = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StarBalancePill(balance = starBalance, onClick = onOpenStars)
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Settings and Privacy",
                            tint = c.textSecondary
                        )
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                val note = if (baseline.hasUsagePermission) {
                    baseline.trendLabel(
                        baseline.todayLateNightChecks,
                        baseline.usualLateNightChecks,
                        "checks"
                    ) + " late-night checks today."
                } else {
                    "Everything stays 100% on this phone. Small steps add up at your own pace."
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = c.sageSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = note,
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.sage,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }

            item {
                Text(
                    text = "Your small tasks",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textPrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(goals, key = { it.id }) { goal ->
                val todayStatus = logsByGoalToday[goal.id]?.status
                val isDone = todayStatus == "DONE"
                val isRest = todayStatus == "REST"
                val doneCount7d = recentLogs.count {
                    it.goalId == goal.id && it.dateIso >= weekStartIso && it.status == "DONE"
                }

                CalmCard(
                    containerColor = if (isRest) c.claySoft else c.surface
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val checkBg by animateColorAsState(
                            if (isDone) c.sage else c.surfaceMuted,
                            label = "task_check_bg"
                        )
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(checkBg)
                                .clickable { onToggleTask(goal, isDone) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isDone) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Done",
                                    tint = c.onSage,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = goal.smallTask,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = if (isDone) c.textSecondary else c.textPrimary
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${goal.title} · $doneCount7d/7 days · +1 Star",
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.textSecondary
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isRest) "Rest day saved — progress intact" else goal.rewardLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isRest) c.clay else c.textTertiary,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isRest) c.claySoft else c.surfaceMuted)
                                .clickable { onRestDay(goal) }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Bedtime,
                                contentDescription = "Take a rest day",
                                tint = c.clay,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isRest) "Resting" else "Rest day",
                                style = MaterialTheme.typography.labelMedium,
                                color = c.clay
                            )
                        }
                    }
                }
            }

            if (appRules.any { it.pauseEnabled }) {
                item {
                    val sampleRule = appRules.first { it.pauseEnabled }
                    CalmCard(containerColor = c.surface) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.PauseCircle,
                                contentDescription = null,
                                tint = c.sage,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Mindful Unlock pause",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = c.textPrimary
                                )
                                Text(
                                    text = "Take a quick breath before opening ${sampleRule.appLabel}.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = c.textSecondary
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { onTriggerUnlockPause(sampleRule) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, c.sage),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Try pause for ${sampleRule.appLabel}",
                                color = c.sage,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            item {
                CalmCard(
                    containerColor = c.slateSoft,
                    modifier = Modifier.clickable(onClick = onOpenResearch)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.AutoStories,
                            contentDescription = null,
                            tint = c.slate,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Research Corner",
                                style = MaterialTheme.typography.titleMedium,
                                color = c.textPrimary
                            )
                            Text(
                                text = "Plain-language notes separating established evidence from early findings.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.textSecondary
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
