package com.crystalgame.magical.data.local.preferences

import android.content.Context
import android.content.SharedPreferences

/**
 * Wrapper for game settings stored in SharedPreferences.
 */
class GamePreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("magical_crystals_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_PLAYER_ID = "player_id"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_MUSIC_ENABLED = "music_enabled"
        private const val KEY_VIBRATION_ENABLED = "vibration_enabled"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_GRAPHICS_QUALITY = "graphics_quality"
        private const val KEY_BRIGHTNESS = "brightness"
        private const val KEY_FIRST_LAUNCH = "first_launch"
        private const val KEY_DAILY_STREAK = "daily_streak"
        private const val KEY_LAST_PLAY_DATE = "last_play_date"
    }

    var playerId: String
        get() = prefs.getString(KEY_PLAYER_ID, "") ?: ""
        set(value) = prefs.edit().putString(KEY_PLAYER_ID, value).apply()

    var soundEnabled: Boolean
        get() = prefs.getBoolean(KEY_SOUND_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_SOUND_ENABLED, value).apply()

    var musicEnabled: Boolean
        get() = prefs.getBoolean(KEY_MUSIC_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_MUSIC_ENABLED, value).apply()

    var vibrationEnabled: Boolean
        get() = prefs.getBoolean(KEY_VIBRATION_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_VIBRATION_ENABLED, value).apply()

    var language: String
        get() = prefs.getString(KEY_LANGUAGE, "uk") ?: "uk"
        set(value) = prefs.edit().putString(KEY_LANGUAGE, value).apply()

    var graphicsQuality: String
        get() = prefs.getString(KEY_GRAPHICS_QUALITY, "HIGH") ?: "HIGH"
        set(value) = prefs.edit().putString(KEY_GRAPHICS_QUALITY, value).apply()

    var brightness: Float
        get() = prefs.getFloat(KEY_BRIGHTNESS, 1.0f)
        set(value) = prefs.edit().putFloat(KEY_BRIGHTNESS, value).apply()

    var isFirstLaunch: Boolean
        get() = prefs.getBoolean(KEY_FIRST_LAUNCH, true)
        set(value) = prefs.edit().putBoolean(KEY_FIRST_LAUNCH, value).apply()

    var dailyStreak: Int
        get() = prefs.getInt(KEY_DAILY_STREAK, 0)
        set(value) = prefs.edit().putInt(KEY_DAILY_STREAK, value).apply()

    var lastPlayDate: String
        get() = prefs.getString(KEY_LAST_PLAY_DATE, "") ?: ""
        set(value) = prefs.edit().putString(KEY_LAST_PLAY_DATE, value).apply()
}
