package com.streaknotfound.app.data.prefs

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate

data class UserPrefs(
    val darkTheme: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val badgesSeenUntilMillis: Long = 0L,
    val dailyReminderEnabled: Boolean = true,
    val dailyReminderMinutes: Int = 9 * 60,
    val eveningNudgeEnabled: Boolean = true,
    val lastAcknowledgedBrokenDate: String? = null
)

class UserPrefsRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(readPrefs())
    val state: StateFlow<UserPrefs> = _state.asStateFlow()

    val current: UserPrefs
        get() = _state.value

    private fun readPrefs(): UserPrefs = UserPrefs(
        darkTheme = prefs.getBoolean(KEY_DARK_THEME, true),
        onboardingCompleted = prefs.getBoolean(KEY_ONBOARDING_DONE, false),
        badgesSeenUntilMillis = prefs.getLong(KEY_BADGES_SEEN, 0L),
        dailyReminderEnabled = prefs.getBoolean(KEY_DAILY_REMINDER_ENABLED, true),
        dailyReminderMinutes = prefs.getInt(KEY_DAILY_REMINDER_MINUTES, 9 * 60),
        eveningNudgeEnabled = prefs.getBoolean(KEY_EVENING_NUDGE_ENABLED, true),
        lastAcknowledgedBrokenDate = prefs.getString(KEY_LAST_BROKEN_ACK, null)
    )

    private fun update(block: SharedPreferences.Editor.() -> Unit) {
        prefs.edit().apply(block).apply()
        _state.value = readPrefs()
    }

    fun setDarkTheme(enabled: Boolean) = update { putBoolean(KEY_DARK_THEME, enabled) }

    fun toggleTheme() = setDarkTheme(!current.darkTheme)

    fun setOnboardingCompleted(done: Boolean) = update { putBoolean(KEY_ONBOARDING_DONE, done) }

    // without this, every badge earned before the update would flip over at once
    fun ensureBadgesSeen(nowMillis: Long) {
        if (!prefs.contains(KEY_BADGES_SEEN)) setBadgesSeenUntil(nowMillis)
    }

    fun setBadgesSeenUntil(millis: Long) = update { putLong(KEY_BADGES_SEEN, millis) }

    fun setDailyReminder(enabled: Boolean, minutesFromMidnight: Int = current.dailyReminderMinutes) =
        update {
            putBoolean(KEY_DAILY_REMINDER_ENABLED, enabled)
            putInt(KEY_DAILY_REMINDER_MINUTES, minutesFromMidnight.coerceIn(0, 23 * 60 + 59))
        }

    fun setEveningNudgeEnabled(enabled: Boolean) =
        update { putBoolean(KEY_EVENING_NUDGE_ENABLED, enabled) }

    fun acknowledgeBrokenStreak(lastActiveDate: LocalDate) =
        update { putString(KEY_LAST_BROKEN_ACK, lastActiveDate.toString()) }

    fun clearBrokenStreakAck() =
        update { remove(KEY_LAST_BROKEN_ACK) }

    fun resetAll() = update {
        clear()
        putLong(KEY_BADGES_SEEN, System.currentTimeMillis())
    }

    companion object {
        private const val PREFS_NAME = "streak_not_found_prefs"
        private const val KEY_DARK_THEME = "dark_theme"
        private const val KEY_ONBOARDING_DONE = "onboarding_done"
        private const val KEY_BADGES_SEEN = "badges_seen_until"
        private const val KEY_DAILY_REMINDER_ENABLED = "daily_reminder_enabled"
        private const val KEY_DAILY_REMINDER_MINUTES = "daily_reminder_minutes"
        private const val KEY_EVENING_NUDGE_ENABLED = "evening_nudge_enabled"
        private const val KEY_LAST_BROKEN_ACK = "last_broken_ack"
    }
}
