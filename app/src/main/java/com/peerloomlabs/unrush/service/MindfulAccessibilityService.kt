package com.peerloomlabs.unrush.service

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.text.TextUtils
import android.view.accessibility.AccessibilityEvent
import com.peerloomlabs.unrush.MindfulUnlockActivity
import com.peerloomlabs.unrush.data.local.AppDatabase
import com.peerloomlabs.unrush.data.unlock.UnlockCooldownTracker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Opt-in, zero-server AccessibilityService for automatic Mindful Unlocks.
 *
 * Privacy guarantee:
 * - Listens ONLY to TYPE_WINDOW_STATE_CHANGED package transitions.
 * - canRetrieveWindowContent="false" (cannot read screen text, messages, or passwords).
 * - Checks only against user-configured local Room app_rules.
 */
class MindfulAccessibilityService : AccessibilityService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == packageName || pkg == "com.android.systemui" || pkg == "android") return

        if (!UnlockCooldownTracker.shouldTriggerPrompt(this, pkg)) return

        serviceScope.launch {
            val db = AppDatabase.getInstance(applicationContext)
            val rule = db.appRuleDao().getAllRules().firstOrNull { it.packageName == pkg }
            if (rule != null && rule.pauseEnabled) {
                val intent = Intent(applicationContext, MindfulUnlockActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra(MindfulUnlockActivity.EXTRA_PACKAGE_NAME, rule.packageName)
                }
                startActivity(intent)
            }
        }
    }

    override fun onInterrupt() {
        // No continuous feedback state to interrupt.
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        fun isEnabled(context: Context): Boolean {
            val expected = ComponentName(context, MindfulAccessibilityService::class.java).flattenToString()
            val enabledServices = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false
            val splitter = TextUtils.SimpleStringSplitter(':')
            splitter.setString(enabledServices)
            while (splitter.hasNext()) {
                if (splitter.next().equals(expected, ignoreCase = true)) return true
            }
            return false
        }

        fun createSettingsIntent(): Intent {
            return Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
}
