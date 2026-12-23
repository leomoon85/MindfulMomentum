package com.peerloomlabs.unrush.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.peerloomlabs.unrush.data.local.AppRuleEntity
import com.peerloomlabs.unrush.data.local.GoalEntity
import com.peerloomlabs.unrush.service.MindfulAccessibilityService
import com.peerloomlabs.unrush.ui.components.CalmCard
import com.peerloomlabs.unrush.ui.components.ScreenHeaderRow
import com.peerloomlabs.unrush.ui.components.StarBalancePill
import com.peerloomlabs.unrush.ui.theme.MindfulTheme

@Composable
fun GoalsScreen(
    goals: List<GoalEntity>,
    appRules: List<AppRuleEntity>,
    starBalance: Int,
    onOpenStars: () -> Unit,
    onAddGoal: (String, String, String, String, Boolean) -> Unit,
    onToggleReminder: (GoalEntity, Boolean) -> Unit,
    onArchiveGoal: (GoalEntity) -> Unit,
    onUpdateRule: (AppRuleEntity) -> Unit,
    onPreviewUnlock: (AppRuleEntity) -> Unit
) {
    val c = MindfulTheme.colors
    var showAddForm by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var smallTask by remember { mutableStateOf("") }
    var rewardLabel by remember { mutableStateOf("1 Star (20 min optional app time)") }
    var rewardType by remember { mutableStateOf("EARNED_TIME") }
    var remindMe by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val watcherEnabled = remember(appRules) { MindfulAccessibilityService.isEnabled(context) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.canvas)
    ) {
        ScreenHeaderRow(
            title = "Goals & Rules",
            subtitle = "Adjust anytime · You stay in charge",
            trailing = { StarBalancePill(balance = starBalance, onClick = onOpenStars) }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                if (!showAddForm) {
                    Button(
                        onClick = { showAddForm = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = c.sage,
                            contentColor = c.onSage
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Add a personal goal", style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    CalmCard {
                        Text(
                            "New personal goal",
                            style = MaterialTheme.typography.titleMedium,
                            color = c.textPrimary
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Goal (e.g., Take screen breaks)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = smallTask,
                            onValueChange = { smallTask = it },
                            label = { Text("One small task") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                "EARNED_TIME" to "App time",
                                "FOCUS_SESSION" to "Focus",
                                "NON_SCREEN" to "Non-screen"
                            ).forEach { (key, label) ->
                                val active = rewardType == key
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) c.onSage else c.textSecondary,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (active) c.sage else c.surfaceMuted)
                                        .clickable {
                                            rewardType = key
                                            rewardLabel = when (key) {
                                                "EARNED_TIME" -> "1 Star (20 min optional app time)"
                                                "FOCUS_SESSION" -> "25-min calm focus block"
                                                else -> "Tea, stretch, or short walk"
                                            }
                                        }
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = rewardLabel,
                            onValueChange = { rewardLabel = it },
                            label = { Text("Reward or rule") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Quiet daily reminder (auto-pauses after 2 skips)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.textSecondary,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = remindMe,
                                onCheckedChange = { remindMe = it },
                                colors = SwitchDefaults.colors(checkedTrackColor = c.sage)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { showAddForm = false }) {
                                Text("Cancel", color = c.textSecondary)
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (title.isNotBlank() && smallTask.isNotBlank()) {
                                        onAddGoal(title, smallTask, rewardType, rewardLabel, remindMe)
                                        title = ""
                                        smallTask = ""
                                        remindMe = false
                                        showAddForm = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = c.sage,
                                    contentColor = c.onSage
                                ),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Save")
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "Active goals & quiet reminders",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textPrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(goals, key = { it.id }) { goal ->
                CalmCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(goal.title, style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                            Text(goal.smallTask, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                        }
                        IconButton(onClick = { onArchiveGoal(goal) }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Archive goal",
                                tint = c.textTertiary
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (goal.consecutiveSkips >= 2)
                                "Reminder softened after 2 skips"
                            else
                                "Quiet reminder",
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.textSecondary
                        )
                        Switch(
                            checked = goal.remindersEnabled,
                            onCheckedChange = { onToggleReminder(goal, it) },
                            colors = SwitchDefaults.colors(checkedTrackColor = c.sage)
                        )
                    }
                }
            }

            item {
                Text(
                    "Social-app unlock rules",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textPrimary,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Text(
                    "Optional brief pause or 1-Star (${'\u20B9'}10 value) unlock. You can change these anytime.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textSecondary
                )
                Spacer(Modifier.height(10.dp))
                CalmCard(containerColor = if (watcherEnabled) c.sageSoft else c.slateSoft) {
                    Text(
                        text = if (watcherEnabled)
                            "Automatic Mindful Unlocks: Active"
                        else
                            "Automatic Mindful Unlocks (optional)",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (watcherEnabled) c.sage else c.textPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Checks only which app opened so your breathing pause appears automatically. Cannot read screen text, messages, or passwords.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.textSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    TextButton(
                        onClick = {
                            runCatching {
                                context.startActivity(MindfulAccessibilityService.createSettingsIntent())
                            }
                        }
                    ) {
                        Text(
                            text = if (watcherEnabled) "Manage in Accessibility Settings" else "Enable in Accessibility Settings",
                            color = c.sage
                        )
                    }
                }
            }

            items(appRules, key = { it.packageName }) { rule ->
                CalmCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rule.appLabel, style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                            Text(
                                text = "Paused ${rule.mindfulCloses} of ${rule.unlockAttempts} times · ${rule.sessionMinutes} min session",
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.textSecondary
                            )
                        }
                        Switch(
                            checked = rule.pauseEnabled,
                            onCheckedChange = { onUpdateRule(rule.copy(pauseEnabled = it)) },
                            colors = SwitchDefaults.colors(checkedTrackColor = c.sage)
                        )
                    }
                    if (rule.pauseEnabled) {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Use 1 Star (optional)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.textSecondary
                            )
                            Switch(
                                checked = rule.starUnlockEnabled,
                                onCheckedChange = { onUpdateRule(rule.copy(starUnlockEnabled = it)) },
                                colors = SwitchDefaults.colors(checkedTrackColor = c.star)
                            )
                        }
                        TextButton(onClick = { onPreviewUnlock(rule) }) {
                            Text("Preview Mindful Unlock", color = c.sage)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
