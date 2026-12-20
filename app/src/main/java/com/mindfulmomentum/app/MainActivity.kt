package com.mindfulmomentum.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mindfulmomentum.app.data.local.AppRuleEntity
import com.mindfulmomentum.app.data.local.SettingKeys
import com.mindfulmomentum.app.ui.MainViewModel
import com.mindfulmomentum.app.ui.screens.GoalsScreen
import com.mindfulmomentum.app.ui.screens.MindfulUnlockOverlay
import com.mindfulmomentum.app.ui.screens.PatternsScreen
import com.mindfulmomentum.app.ui.screens.ReflectScreen
import com.mindfulmomentum.app.ui.screens.ResearchCornerScreen
import com.mindfulmomentum.app.ui.screens.SettingsScreen
import com.mindfulmomentum.app.ui.screens.StarLedgerScreen
import com.mindfulmomentum.app.ui.screens.TodayScreen
import com.mindfulmomentum.app.ui.theme.MindfulMomentumTheme
import com.mindfulmomentum.app.ui.theme.MindfulTheme
import kotlinx.coroutines.launch

private enum class MainTab(val label: String, val icon: ImageVector) {
    TODAY("Today", Icons.Outlined.CheckCircle),
    GOALS("Goals", Icons.Outlined.Flag),
    PATTERNS("Patterns", Icons.Outlined.AutoGraph),
    REFLECT("Reflect", Icons.Outlined.EditNote)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MindfulMomentumRoot()
        }
    }
}

@Composable
private fun MindfulMomentumRoot(vm: MainViewModel = viewModel()) {
    val settings by vm.settings.collectAsState()
    val goals by vm.goals.collectAsState()
    val appRules by vm.appRules.collectAsState()
    val recentLogs by vm.recentLogs.collectAsState()
    val reflections by vm.reflections.collectAsState()
    val starBalance by vm.starBalance.collectAsState()
    val starLedger by vm.starLedger.collectAsState()
    val monthlyPurchased by vm.monthlyPurchasedStars.collectAsState()
    val baseline by vm.baseline.collectAsState()
    val statusMessage by vm.statusMessage.collectAsState()

    val windDownDark = settings[SettingKeys.WIND_DOWN_DARK] == "true"
    val reducedMotion = settings[SettingKeys.REDUCED_MOTION] == "true"
    val allowOverride = settings[SettingKeys.ALLOW_OPEN_ONCE_OVERRIDE] != "false"
    val monthlyCap = settings[SettingKeys.MONTHLY_PAID_STAR_CAP]?.toIntOrNull() ?: 10
    val alternatives = (settings[SettingKeys.OFFLINE_ALTERNATIVES]
        ?: "5-min walk|Drink water|Stretch|Read 2 pages")
        .split("|")
        .filter { it.isNotBlank() }

    var currentTab by remember { mutableStateOf(MainTab.TODAY) }
    var showResearch by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showStars by remember { mutableStateOf(false) }
    var activeUnlockRule by remember { mutableStateOf<AppRuleEntity?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = vm.exportBackupJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                }.onSuccess {
                    snackbarHostState.showSnackbar("Local backup saved.")
                }.onFailure {
                    snackbarHostState.showSnackbar("Could not save backup.")
                }
            }
        }
    }

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearStatusMessage()
        }
    }

    MindfulMomentumTheme(windDownDark = windDownDark) {
        val c = MindfulTheme.colors
        val unlockRule = activeUnlockRule

        if (unlockRule != null) {
            MindfulUnlockOverlay(
                rule = unlockRule,
                starBalance = starBalance,
                reducedMotion = reducedMotion,
                allowOpenOnceOverride = allowOverride,
                monthlyCapReached = monthlyPurchased >= monthlyCap,
                alternatives = alternatives,
                onCloseApp = {
                    vm.recordMindfulClose(unlockRule)
                    activeUnlockRule = null
                },
                onUseStarAndContinue = {
                    vm.spendStarForUnlock(unlockRule) {
                        activeUnlockRule = null
                    }
                },
                onOpenWithoutStar = {
                    vm.recordOpenWithoutStar(unlockRule)
                    activeUnlockRule = null
                },
                onOpenStars = {
                    activeUnlockRule = null
                    showStars = true
                },
                onPickAlternative = { choice ->
                    vm.recordMindfulClose(unlockRule)
                    activeUnlockRule = null
                    scope.launch {
                        snackbarHostState.showSnackbar("Nice choice: $choice")
                    }
                }
            )
            return@MindfulMomentumTheme
        }

        if (showResearch) {
            ResearchCornerScreen(onClose = { showResearch = false })
            return@MindfulMomentumTheme
        }

        if (showStars) {
            StarLedgerScreen(
                starBalance = starBalance,
                monthlyPurchased = monthlyPurchased,
                monthlyCap = monthlyCap,
                ledger = starLedger,
                onBuyStars = { vm.buyStars(it) },
                onUpdateCap = { vm.setSetting(SettingKeys.MONTHLY_PAID_STAR_CAP, it.toString()) },
                onClose = { showStars = false }
            )
            return@MindfulMomentumTheme
        }

        if (showSettings) {
            SettingsScreen(
                settings = settings,
                onSetSetting = { k, v -> vm.setSetting(k, v) },
                onExportJson = { exportLauncher.launch("mindful-momentum-backup.json") },
                onWipeAll = { vm.wipeAllData() },
                onClose = { showSettings = false }
            )
            return@MindfulMomentumTheme
        }

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(c.canvas),
            containerColor = c.canvas,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                // Zero red unread dots, zero numeric badges
                NavigationBar(containerColor = c.surface) {
                    MainTab.entries.forEach { tab ->
                        val selected = tab == currentTab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = c.sage,
                                selectedTextColor = c.sage,
                                indicatorColor = c.sageSoft,
                                unselectedIconColor = c.textTertiary,
                                unselectedTextColor = c.textTertiary
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentTab) {
                    MainTab.TODAY -> TodayScreen(
                        goals = goals,
                        recentLogs = recentLogs,
                        appRules = appRules,
                        starBalance = starBalance,
                        baseline = baseline,
                        onToggleTask = { goal, done -> vm.toggleTaskDone(goal, done) },
                        onRestDay = { vm.markRestDay(it) },
                        onOpenStars = { showStars = true },
                        onOpenResearch = { showResearch = true },
                        onOpenSettings = { showSettings = true },
                        onTriggerUnlockPause = { activeUnlockRule = it }
                    )

                    MainTab.GOALS -> GoalsScreen(
                        goals = goals,
                        appRules = appRules,
                        starBalance = starBalance,
                        onOpenStars = { showStars = true },
                        onAddGoal = { title, task, rType, rLabel, remind ->
                            vm.addGoal(title, task, rType, rLabel, remind, 18, 0)
                        },
                        onToggleReminder = { goal, enabled -> vm.toggleReminder(goal, enabled) },
                        onArchiveGoal = { vm.archiveGoal(it) },
                        onUpdateRule = { vm.upsertAppRule(it) },
                        onPreviewUnlock = { activeUnlockRule = it }
                    )

                    MainTab.PATTERNS -> PatternsScreen(
                        baseline = baseline,
                        recentLogs = recentLogs,
                        reflections = reflections,
                        starBalance = starBalance,
                        onOpenStars = { showStars = true },
                        onRequestUsageAccess = {
                            runCatching { context.startActivity(vm.usageAccessIntent()) }
                        },
                        onRefreshBaseline = { vm.refreshBaseline() }
                    )

                    MainTab.REFLECT -> ReflectScreen(
                        reflections = reflections,
                        starBalance = starBalance,
                        onOpenStars = { showStars = true },
                        onSaveReflection = { mood, easiest, triggers, adjust ->
                            vm.saveReflection(mood, easiest, triggers, adjust)
                        }
                    )
                }
            }
        }
    }
}
