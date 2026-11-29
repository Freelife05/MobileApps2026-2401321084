package com.milev.bookcatalog.data

import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit

/**
 * Remembers the chosen [ThemeMode] in SharedPreferences, so it survives app restarts,
 * and applies it to the whole app through AppCompatDelegate.
 */
class ThemeSettings(private val preferences: SharedPreferences) {

    var themeMode: ThemeMode
        get() = ThemeMode.fromName(preferences.getString(KEY_THEME_MODE, null))
        set(value) = preferences.edit { putString(KEY_THEME_MODE, value.name) }

    /** Switches every screen to the saved theme; open screens are redrawn automatically. */
    fun applySavedTheme() {
        AppCompatDelegate.setDefaultNightMode(themeMode.nightMode)
    }

    /** Saves [mode] and applies it immediately. */
    fun changeTheme(mode: ThemeMode) {
        themeMode = mode
        applySavedTheme()
    }

    private companion object {
        const val KEY_THEME_MODE = "theme_mode"
    }
}
