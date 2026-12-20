package com.mindfulmomentum.app.data.unlock

import android.content.Context

/**
 * Tracks temporary user-approved unlock windows strictly on-device so
 * MindfulAccessibilityService does not re-pause during an active session.
 */
object UnlockCooldownTracker {
    private const val PREFS_NAME = "mindful_unlock_cooldowns"
    private const val KEY_LAST_PROMPT_PREFIX = "last_prompt_"
    private const val KEY_ALLOW_UNTIL_PREFIX = "allow_until_"
    private const val PROMPT_DEBOUNCE_MS = 4_000L

    fun allowPackageForMinutes(context: Context, packageName: String, minutes: Int) {
        val untilMs = System.currentTimeMillis() + (minutes.coerceAtLeast(1) * 60_000L)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_ALLOW_UNTIL_PREFIX + packageName, untilMs)
            .apply()
    }

    fun isCurrentlyAllowed(context: Context, packageName: String, nowMs: Long = System.currentTimeMillis()): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val allowUntil = prefs.getLong(KEY_ALLOW_UNTIL_PREFIX + packageName, 0L)
        return nowMs < allowUntil
    }

    fun remainingMinutes(context: Context, packageName: String, nowMs: Long = System.currentTimeMillis()): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val diff = prefs.getLong(KEY_ALLOW_UNTIL_PREFIX + packageName, 0L) - nowMs
        return if (diff <= 0L) 0 else ((diff + 59_999L) / 60_000L).toInt()
    }

    fun shouldTriggerPrompt(context: Context, packageName: String, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (isCurrentlyAllowed(context, packageName, nowMs)) return false
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastPrompt = prefs.getLong(KEY_LAST_PROMPT_PREFIX + packageName, 0L)
        if (nowMs - lastPrompt < PROMPT_DEBOUNCE_MS) return false
        prefs.edit().putLong(KEY_LAST_PROMPT_PREFIX + packageName, nowMs).apply()
        return true
    }

    fun clearAll(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().clear().apply()
    }
}
