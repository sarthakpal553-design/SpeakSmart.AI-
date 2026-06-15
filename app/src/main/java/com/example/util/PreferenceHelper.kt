package com.example.util

import android.content.Context
import android.content.SharedPreferences
import android.text.format.DateUtils
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class PreferenceHelper(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("ai_english_coach_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_LAST_USED_TIME = "last_used_time"
        private const val KEY_STREAK_COUNT = "streak_count"
        private const val KEY_DARK_MODE = "dark_mode"
        private const val KEY_FIRST_RUN = "first_run"
        private const val KEY_TTS_SPEED = "tts_speed_rate"
        private const val KEY_TTS_COUNTRY = "tts_locale_country"
        private const val KEY_USER_XP = "user_xp"
        private const val KEY_USER_LEVEL = "user_level"
    }

    var userXP: Int
        get() = prefs.getInt(KEY_USER_XP, 120)
        set(value) = prefs.edit().putInt(KEY_USER_XP, value).apply()

    var userLevel: Int
        get() = prefs.getInt(KEY_USER_LEVEL, 1)
        set(value) = prefs.edit().putInt(KEY_USER_LEVEL, value).apply()

    var ttsSpeedRate: Float
        get() = prefs.getFloat(KEY_TTS_SPEED, 0.95f)
        set(value) = prefs.edit().putFloat(KEY_TTS_SPEED, value).apply()

    var ttsLocaleCountry: String
        get() = prefs.getString(KEY_TTS_COUNTRY, "IN") ?: "IN"
        set(value) = prefs.edit().putString(KEY_TTS_COUNTRY, value).apply()

    var lastUsedTimestamp: Long
        get() = prefs.getLong(KEY_LAST_USED_TIME, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_USED_TIME, value).apply()

    var streakCount: Int
        get() = prefs.getInt(KEY_STREAK_COUNT, 0)
        set(value) = prefs.edit().putInt(KEY_STREAK_COUNT, value).apply()

    var isDarkMode: Boolean?
        get() = if (prefs.contains(KEY_DARK_MODE)) prefs.getBoolean(KEY_DARK_MODE, false) else null
        set(value) {
            if (value == null) {
                prefs.edit().remove(KEY_DARK_MODE).apply()
            } else {
                prefs.edit().putBoolean(KEY_DARK_MODE, value).apply()
            }
        }

    var completedCurriculumDays: Set<String>
        get() = prefs.getStringSet("completed_curriculum_days", emptySet()) ?: emptySet()
        set(value) = prefs.edit().putStringSet("completed_curriculum_days", value).apply()

    var activeCurriculumIndex: Int
        get() = prefs.getInt("active_curriculum_index", 0)
        set(value) = prefs.edit().putInt("active_curriculum_index", value).apply()

    var activeCurriculumDay: Int
        get() = prefs.getInt("active_curriculum_day", 1)
        set(value) = prefs.edit().putInt("active_curriculum_day", value).apply()

    var isLoggedIn: Boolean
        get() = prefs.getBoolean("is_logged_in", false)
        set(value) = prefs.edit().putBoolean("is_logged_in", value).apply()

    var userEmail: String
        get() = prefs.getString("user_email", "learner@aienglish.com") ?: "learner@aienglish.com"
        set(value) = prefs.edit().putString("user_email", value).apply()

    var userPasswordPlain: String
        get() = prefs.getString("user_password_plain", "password123") ?: "password123"
        set(value) = prefs.edit().putString("user_password_plain", value).apply()

    var userName: String
        get() = prefs.getString("user_name", "Fluent Learner") ?: "Fluent Learner"
        set(value) = prefs.edit().putString("user_name", value).apply()

    var userAvatarEmoji: String
        get() = prefs.getString("user_avatar_emoji", "🦊") ?: "🦊"
        set(value) = prefs.edit().putString("user_avatar_emoji", value).apply()

    var savedVocabularyTerms: Set<String>
        get() = prefs.getStringSet("saved_vocab_terms", emptySet()) ?: emptySet()
        set(value) = prefs.edit().putStringSet("saved_vocab_terms", value).apply()

    var customVocabularyTerms: Set<String>
        get() = prefs.getStringSet("custom_vocab_terms", emptySet()) ?: emptySet()
        set(value) = prefs.edit().putStringSet("custom_vocab_terms", value).apply()

    var completedStreakDaysOfWeek: Set<String>
        get() = prefs.getStringSet("completed_streak_days", emptySet()) ?: emptySet()
        set(value) = prefs.edit().putStringSet("completed_streak_days", value).apply()

    var dailyGoalXP: Int
        get() = prefs.getInt("daily_goal_xp", 50)
        set(value) = prefs.edit().putInt("daily_goal_xp", value).apply()

    var dailyGoalMinutes: Int
        get() = prefs.getInt("daily_goal_minutes", 15)
        set(value) = prefs.edit().putInt("daily_goal_minutes", value).apply()

    var todayXpEarned: Int
        get() {
            checkAndResetDailyMetrics()
            return prefs.getInt("today_xp_earned", 0)
        }
        set(value) {
            checkAndResetDailyMetrics()
            prefs.edit().putInt("today_xp_earned", value).apply()
        }

    var todayMinutesEarned: Int
        get() {
            checkAndResetDailyMetrics()
            return prefs.getInt("today_minutes_earned", 0)
        }
        set(value) {
            checkAndResetDailyMetrics()
            prefs.edit().putInt("today_minutes_earned", value).apply()
        }

    var lastGoalResetTimestamp: Long
        get() = prefs.getLong("last_goal_reset_timestamp", 0L)
        set(value) = prefs.edit().putLong("last_goal_reset_timestamp", value).apply()

    fun checkAndResetDailyMetrics() {
        val now = System.currentTimeMillis()
        val lastReset = prefs.getLong("last_goal_reset_timestamp", 0L)
        if (lastReset == 0L) {
            prefs.edit().putLong("last_goal_reset_timestamp", now).apply()
            return
        }

        val calNow = Calendar.getInstance().apply { timeInMillis = now }
        val calLast = Calendar.getInstance().apply { timeInMillis = lastReset }

        val dayNow = calNow.get(Calendar.DAY_OF_YEAR)
        val yearNow = calNow.get(Calendar.YEAR)
        val dayLast = calLast.get(Calendar.DAY_OF_YEAR)
        val yearLast = calLast.get(Calendar.YEAR)

        if (dayNow != dayLast || yearNow != yearLast) {
            prefs.edit()
                .putInt("today_xp_earned", 0)
                .putInt("today_minutes_earned", 0)
                .putLong("last_goal_reset_timestamp", now)
                .apply()
        }
    }

    fun trackUsageAndCheckStreak(): Int {
        val lastUsed = lastUsedTimestamp
        val now = System.currentTimeMillis()

        // Auto-record day of the week
        val dayName = Calendar.getInstance().apply { timeInMillis = now }
            .getDisplayName(Calendar.DAY_OF_WEEK, Calendar.SHORT, Locale.US) ?: "Mon"

        if (lastUsed == 0L) {
            // First time using the app! Set streak to 1
            streakCount = 1
            lastUsedTimestamp = now
            completedStreakDaysOfWeek = setOf(dayName)
            return 1
        }

        // Compare calendar dates (day of year and year) to see if it is today, yesterday, or before
        val calNow = Calendar.getInstance().apply { timeInMillis = now }
        val calLast = Calendar.getInstance().apply { timeInMillis = lastUsed }

        // Check if calendar week rolled over
        val calNowWeek = calNow.get(Calendar.WEEK_OF_YEAR)
        val calLastWeek = calLast.get(Calendar.WEEK_OF_YEAR)
        if (calNowWeek != calLastWeek || calNow.get(Calendar.YEAR) != calLast.get(Calendar.YEAR)) {
            completedStreakDaysOfWeek = emptySet()
        }

        // Add today's day of week name
        val updatedDays = completedStreakDaysOfWeek.toMutableSet()
        updatedDays.add(dayName)
        completedStreakDaysOfWeek = updatedDays

        // Clear time fields to compare pure dates
        calNow.apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        calLast.apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val diffMillis = calNow.timeInMillis - calLast.timeInMillis
        val diffDays = diffMillis / (DateUtils.DAY_IN_MILLIS)

        when {
            diffDays == 1L -> {
                // Success: practiced consecutive day. Increment streak!
                val current = streakCount
                val updated = current + 1
                streakCount = updated
                lastUsedTimestamp = now
            }
            diffDays > 1L -> {
                // Lost streak. Reset to 1
                streakCount = 1
                lastUsedTimestamp = now
            }
            diffDays == 0L -> {
                // Practiced again today. Keep streak active!
                lastUsedTimestamp = now
            }
        }
        return streakCount
    }
}
