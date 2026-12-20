package com.mindfulmomentum.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mindfulmomentum.app.data.local.AppRuleEntity
import com.mindfulmomentum.app.ui.components.BreathingRing
import com.mindfulmomentum.app.ui.theme.MindfulTheme
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MindfulUnlockOverlay(
    rule: AppRuleEntity,
    starBalance: Int,
    reducedMotion: Boolean,
    allowOpenOnceOverride: Boolean,
    monthlyCapReached: Boolean,
    alternatives: List<String>,
    onCloseApp: () -> Unit,
    onUseStarAndContinue: () -> Unit,
    onOpenWithoutStar: () -> Unit,
    onOpenStars: () -> Unit,
    onPickAlternative: (String) -> Unit
) {
    val c = MindfulTheme.colors
    var secondsLeft by remember(rule.packageName) { mutableIntStateOf(rule.pauseSeconds.coerceIn(0, 8)) }

    LaunchedEffect(rule.packageName) {
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
    }

    val useStarCopy = rule.starUnlockEnabled
    val headline = when {
        useStarCopy && starBalance > 0 ->
            "Spend 1 Star to open ${rule.appLabel} for ${rule.sessionMinutes} min?"
        useStarCopy && starBalance <= 0 ->
            "You have 0 Stars right now."
        else ->
            "Did you mean to open ${rule.appLabel}?"
    }
    val subline = when {
        useStarCopy && starBalance > 0 ->
            "You have $starBalance Star${if (starBalance == 1) "" else "s"} earned from your tasks. (1 Star = ${'\u20B9'}10 value · pause is always free.)"
        useStarCopy && starBalance <= 0 ->
            "Complete one small task to earn a Star free, pick another activity, or open calmly this time."
        else ->
            "Take one slow breath before you decide."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.canvas)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(Modifier.height(8.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            BreathingRing(reducedMotion = reducedMotion, size = 168.dp)
            Spacer(Modifier.height(24.dp))
            Text(
                text = headline,
                style = MaterialTheme.typography.displaySmall,
                color = c.textPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = subline,
                style = MaterialTheme.typography.bodyLarge,
                color = c.textSecondary,
                textAlign = TextAlign.Center
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Primary prominent Free Close button (research-aligned: easiest dismiss drives impact)
            Button(
                onClick = onCloseApp,
                colors = ButtonDefaults.buttonColors(
                    containerColor = c.sage,
                    contentColor = c.onSage
                ),
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = if (useStarCopy && starBalance <= 0) "Pick a small task (free)" else "Close ${rule.appLabel}",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(Modifier.height(12.dp))

            // Secondary calm choice (never hidden)
            val pauseReady = secondsLeft == 0
            if (useStarCopy && starBalance > 0) {
                OutlinedButton(
                    onClick = onUseStarAndContinue,
                    enabled = pauseReady,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, c.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = if (pauseReady) "Use 1 Star (${rule.sessionMinutes} min)" else "Pause… ${secondsLeft}s",
                        color = if (pauseReady) c.textPrimary else c.textTertiary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            } else if (useStarCopy && starBalance <= 0 && !monthlyCapReached) {
                OutlinedButton(
                    onClick = onOpenStars,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, c.star),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = "Get 1 Star (${'\u20B9'}10)",
                        color = c.textPrimary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            } else if (!useStarCopy) {
                OutlinedButton(
                    onClick = onOpenWithoutStar,
                    enabled = pauseReady,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, c.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = if (pauseReady) "Open for ${rule.sessionMinutes} min" else "Pause… ${secondsLeft}s",
                        color = if (pauseReady) c.textPrimary else c.textTertiary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            if (useStarCopy && starBalance <= 0 && allowOpenOnceOverride) {
                Spacer(Modifier.height(4.dp))
                TextButton(onClick = onOpenWithoutStar) {
                    Text("Open once anyway", color = c.textSecondary)
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = "Or try something offline",
                style = MaterialTheme.typography.labelMedium,
                color = c.textTertiary
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                alternatives.forEach { alt ->
                    Text(
                        text = alt,
                        style = MaterialTheme.typography.labelMedium,
                        color = c.textSecondary,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(c.surfaceMuted)
                            .clickable { onPickAlternative(alt) }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}
