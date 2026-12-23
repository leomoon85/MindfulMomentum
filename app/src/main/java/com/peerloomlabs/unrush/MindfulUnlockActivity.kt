package com.peerloomlabs.unrush

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.lifecycleScope
import com.peerloomlabs.unrush.data.local.SettingKeys
import com.peerloomlabs.unrush.data.unlock.UnlockCooldownTracker
import com.peerloomlabs.unrush.ui.screens.MindfulUnlockOverlay
import com.peerloomlabs.unrush.ui.theme.MindfulMomentumTheme
import kotlinx.coroutines.launch
import java.time.YearMonth

/**
 * Standalone full-screen pause activity launched by MindfulAccessibilityService
 * when the user opens a selected social app.
 */
class MindfulUnlockActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val targetPackage = intent.getStringExtra(EXTRA_PACKAGE_NAME) ?: run {
            finish()
            return
        }
        val repo = (application as MindfulMomentumApp).repository

        setContent {
            val rules by repo.appRules.collectAsState(initial = emptyList())
            val settings by repo.settingsMap.collectAsState(initial = emptyMap())
            val starBalance by repo.starBalance.collectAsState(initial = 0)
            val monthlyPurchased by repo.monthlyPurchasedStars.collectAsState(initial = 0)

            val rule = rules.firstOrNull { it.packageName == targetPackage }
            val windDownDark = settings[SettingKeys.WIND_DOWN_DARK] == "true"
            val reducedMotion = settings[SettingKeys.REDUCED_MOTION] == "true"
            val allowOverride = settings[SettingKeys.ALLOW_OPEN_ONCE_OVERRIDE] != "false"
            val monthlyCap = settings[SettingKeys.MONTHLY_PAID_STAR_CAP]?.toIntOrNull() ?: 10
            val alternatives = (settings[SettingKeys.OFFLINE_ALTERNATIVES]
                ?: "5-min walk|Drink water|Stretch|Read 2 pages")
                .split("|")
                .filter { it.isNotBlank() }

            MindfulMomentumTheme(windDownDark = windDownDark) {
                if (rule != null) {
                    MindfulUnlockOverlay(
                        rule = rule,
                        starBalance = starBalance,
                        reducedMotion = reducedMotion,
                        allowOpenOnceOverride = allowOverride,
                        monthlyCapReached = monthlyPurchased >= monthlyCap,
                        alternatives = alternatives,
                        onCloseApp = {
                            lifecycleScope.launch {
                                repo.recordMindfulClose(rule)
                                goHomeAndFinish()
                            }
                        },
                        onUseStarAndContinue = {
                            lifecycleScope.launch {
                                if (repo.spendStarForUnlock(rule)) {
                                    UnlockCooldownTracker.allowPackageForMinutes(
                                        this@MindfulUnlockActivity,
                                        rule.packageName,
                                        rule.sessionMinutes
                                    )
                                }
                                finish()
                            }
                        },
                        onOpenWithoutStar = {
                            lifecycleScope.launch {
                                repo.recordOpenWithoutStar(rule)
                                UnlockCooldownTracker.allowPackageForMinutes(
                                    this@MindfulUnlockActivity,
                                    rule.packageName,
                                    rule.sessionMinutes
                                )
                                finish()
                            }
                        },
                        onOpenStars = {
                            val openMain = Intent(this@MindfulUnlockActivity, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            }
                            startActivity(openMain)
                            finish()
                        },
                        onPickAlternative = {
                            lifecycleScope.launch {
                                repo.recordMindfulClose(rule)
                                goHomeAndFinish()
                            }
                        }
                    )
                }
            }
        }
    }

    private fun goHomeAndFinish() {
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(homeIntent)
        finish()
    }

    companion object {
        const val EXTRA_PACKAGE_NAME = "extra_package_name"
    }
}
