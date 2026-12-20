package com.mindfulmomentum.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.mindfulmomentum.app.data.local.ReflectionEntity
import com.mindfulmomentum.app.ui.components.CalmCard
import com.mindfulmomentum.app.ui.components.ScreenHeaderRow
import com.mindfulmomentum.app.ui.components.StarBalancePill
import com.mindfulmomentum.app.ui.theme.MindfulTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReflectScreen(
    reflections: List<ReflectionEntity>,
    starBalance: Int,
    onOpenStars: () -> Unit,
    onSaveReflection: (String?, String, Set<String>, String) -> Unit
) {
    val c = MindfulTheme.colors
    var selectedMood by remember { mutableStateOf<String?>(null) }
    var easiestNote by remember { mutableStateOf("") }
    var selectedTriggers by remember { mutableStateOf(setOf<String>()) }
    var adjustmentNote by remember { mutableStateOf("") }

    val moods = listOf("Calm", "Okay", "Stretched", "Tired")
    val triggers = listOf("Boredom", "Stress", "Habit", "Waiting", "Late night", "Lonely")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.canvas)
    ) {
        ScreenHeaderRow(
            title = "Reflect",
            subtitle = "Brief weekly check-in · +1 Star",
            trailing = { StarBalancePill(balance = starBalance, onClick = onOpenStars) }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                CalmCard {
                    Text(
                        "Optional mood or stress check-in",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.textPrimary
                    )
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        moods.forEach { mood ->
                            val active = selectedMood == mood
                            Text(
                                text = mood,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) c.onSage else c.textSecondary,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (active) c.sage else c.surfaceMuted)
                                    .clickable { selectedMood = if (active) null else mood }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            item {
                CalmCard {
                    Text(
                        "1. Notice",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.textPrimary
                    )
                    Text(
                        "Looking at your week, what made it easiest to follow through on your small tasks?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.textSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = easiestNote,
                        onValueChange = { easiestNote = it },
                        placeholder = { Text("A short note (optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )

                    Spacer(Modifier.height(16.dp))
                    Text(
                        "2. Pause",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.textPrimary
                    )
                    Text(
                        "When you opened social apps without meaning to, what was usually going on?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.textSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        triggers.forEach { tag ->
                            val active = selectedTriggers.contains(tag)
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) c.slate else c.textSecondary,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (active) c.slateSoft else c.surfaceMuted)
                                    .clickable {
                                        selectedTriggers = if (active) selectedTriggers - tag else selectedTriggers + tag
                                    }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Text(
                        "3. Adjust",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.textPrimary
                    )
                    Text(
                        "Want to keep your plan as is, make one task smaller, or swap a reward for next week?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.textSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = adjustmentNote,
                        onValueChange = { adjustmentNote = it },
                        placeholder = { Text("One gentle tweak (optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )

                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = {
                            onSaveReflection(selectedMood, easiestNote, selectedTriggers, adjustmentNote)
                            selectedMood = null
                            easiestNote = ""
                            selectedTriggers = emptySet()
                            adjustmentNote = ""
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = c.sage,
                            contentColor = c.onSage
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Save reflection (+1 Star)", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            if (reflections.isNotEmpty()) {
                item {
                    Text(
                        "Past reflections (stored only on this phone)",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.textPrimary,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                items(reflections, key = { it.id }) { ref ->
                    CalmCard {
                        Text(
                            text = "Week of ${ref.weekStartIso}" + (ref.mood?.let { " · $it" } ?: ""),
                            style = MaterialTheme.typography.labelLarge,
                            color = c.sage
                        )
                        if (ref.easiestNote.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(ref.easiestNote, style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
                        }
                        if (ref.triggerTagsCsv.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Triggers noticed: ${ref.triggerTagsCsv.replace(",", ", ")}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.textSecondary
                            )
                        }
                        if (ref.adjustmentNote.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Next tweak: ${ref.adjustmentNote}",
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
