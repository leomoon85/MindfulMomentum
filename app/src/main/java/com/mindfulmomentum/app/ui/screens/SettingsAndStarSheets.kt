package com.mindfulmomentum.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mindfulmomentum.app.data.local.SettingKeys
import com.mindfulmomentum.app.data.local.StarLedgerEntity
import com.mindfulmomentum.app.ui.components.CalmCard
import com.mindfulmomentum.app.ui.theme.MindfulTheme
import kotlin.math.roundToInt

@Composable
fun StarLedgerScreen(
    starBalance: Int,
    monthlyPurchased: Int,
    monthlyCap: Int,
    ledger: List<StarLedgerEntity>,
    onBuyStars: (Int) -> Unit,
    onUpdateCap: (Int) -> Unit,
    onClose: () -> Unit
) {
    val c = MindfulTheme.colors
    val capReached = monthlyPurchased >= monthlyCap

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.canvas)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Your Stars", style = MaterialTheme.typography.headlineSmall, color = c.textPrimary)
                Text(
                    "Earn free with tasks · Optional 1 Star = ${'\u20B9'}10",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textSecondary
                )
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = c.textPrimary)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                CalmCard(containerColor = c.starSoft) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = c.star)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "$starBalance Stars available",
                            style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                            color = c.textPrimary
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Stars never expire and never drop on missed or rest days. Earn +1 Star free for each small task or weekly reflection.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.textSecondary
                    )
                }
            }

            item {
                CalmCard {
                    Text(
                        "Monthly paid-Star cap (ethical safeguard)",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.textPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (monthlyCap == 0)
                            "Earn-Only mode active (${'\u20B9'}0 paid cap)."
                        else
                            "$monthlyPurchased of $monthlyCap paid Stars used this month (${monthlyCap * 10}${'\u20B9'} max).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.textSecondary
                    )
                    Spacer(Modifier.height(6.dp))
                    Slider(
                        value = monthlyCap.toFloat(),
                        onValueChange = { onUpdateCap(it.roundToInt()) },
                        valueRange = 0f..10f,
                        steps = 9,
                        colors = SliderDefaults.colors(
                            thumbColor = c.sage,
                            activeTrackColor = c.sage
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("0 (Earn-Only)", style = MaterialTheme.typography.labelMedium, color = c.textTertiary)
                        Text("10 (${'\u20B9'}100 cap)", style = MaterialTheme.typography.labelMedium, color = c.textTertiary)
                    }
                }
            }

            if (monthlyCap > 0) {
                item {
                    CalmCard {
                        Text(
                            "Optional top-up (on-device billing slot)",
                            style = MaterialTheme.typography.titleMedium,
                            color = c.textPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (capReached)
                                "You reached your self-set monthly cap. Come back next month or earn Stars free with small tasks."
                            else
                                "Fixed, transparent value. No loot boxes, no bonus pressure, no expiring Stars.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.textSecondary
                        )
                        if (!capReached) {
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onBuyStars(1) },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, c.star),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("1 Star (${'\u20B9'}10)", color = c.textPrimary)
                                }
                                if (monthlyPurchased + 5 <= monthlyCap) {
                                    OutlinedButton(
                                        onClick = { onBuyStars(5) },
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, c.star),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("5 Stars (${'\u20B9'}49)", color = c.textPrimary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "Recent activity (local ledger)",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textPrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(ledger.take(15), key = { it.id }) { entry ->
                CalmCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = entry.note,
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (entry.delta > 0) "+${entry.delta}" else "${entry.delta}",
                            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                            color = if (entry.delta > 0) c.sage else c.clay
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun SettingsScreen(
    settings: Map<String, String>,
    onSetSetting: (String, String) -> Unit,
    onExportJson: () -> Unit,
    onWipeAll: () -> Unit,
    onClose: () -> Unit
) {
    val c = MindfulTheme.colors
    val windDownDark = settings[SettingKeys.WIND_DOWN_DARK] == "true"
    val allowOverride = settings[SettingKeys.ALLOW_OPEN_ONCE_OVERRIDE] != "false"
    val reducedMotion = settings[SettingKeys.REDUCED_MOTION] == "true"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.canvas)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Settings & Privacy", style = MaterialTheme.typography.headlineSmall, color = c.textPrimary)
                Text("Zero servers · Zero ads · No login", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = c.textPrimary)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                CalmCard(containerColor = c.sageSoft) {
                    Text("Zero-Server Guarantee", style = MaterialTheme.typography.titleMedium, color = c.sage)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "This app does not request Android INTERNET permission. Your goals, phone-use patterns, Star ledger, and reflections stay strictly on this device.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.textPrimary
                    )
                }
            }

            item {
                CalmCard {
                    SettingSwitchRow(
                        title = "Wind-Down Dusk (Dark theme)",
                        subtitle = "Low-glare pine-charcoal palette for evening rest.",
                        checked = windDownDark,
                        onCheckedChange = { onSetSetting(SettingKeys.WIND_DOWN_DARK, it.toString()) }
                    )
                    Spacer(Modifier.height(12.dp))
                    SettingSwitchRow(
                        title = "Keep 'Open once anyway' override",
                        subtitle = "Preserves autonomy when you have 0 Stars during urgent moments.",
                        checked = allowOverride,
                        onCheckedChange = { onSetSetting(SettingKeys.ALLOW_OPEN_ONCE_OVERRIDE, it.toString()) }
                    )
                    Spacer(Modifier.height(12.dp))
                    SettingSwitchRow(
                        title = "Reduced motion",
                        subtitle = "Replaces breathing ring animation with a calm static ring.",
                        checked = reducedMotion,
                        onCheckedChange = { onSetSetting(SettingKeys.REDUCED_MOTION, it.toString()) }
                    )
                }
            }

            item {
                CalmCard {
                    Text("Your data belongs to you", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Export a local JSON backup to your phone storage anytime, or wipe everything immediately.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.textSecondary
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onExportJson,
                        colors = ButtonDefaults.buttonColors(containerColor = c.sage, contentColor = c.onSage),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Export local JSON backup")
                    }
                    Spacer(Modifier.height(6.dp))
                    TextButton(
                        onClick = onWipeAll,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Clear all local data & reset", color = c.clay)
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val c = MindfulTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = c.sage)
        )
    }
}
