package com.milev.bookcatalog.data

import androidx.appcompat.app.AppCompatDelegate

/** The app's colour theme as chosen by the user. */
enum class ThemeMode(val nightMode: Int) {
    /** Follow the phone's light/dark setting (the default). */
    SYSTEM(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM),
    LIGHT(AppCompatDelegate.MODE_NIGHT_NO),
    DARK(AppCompatDelegate.MODE_NIGHT_YES)
    ;

    companion object {
        /** Reads a stored name back; anything unknown or missing falls back to [SYSTEM]. */
        fun fromName(name: String?): ThemeMode = entries.firstOrNull { it.name == name } ?: SYSTEM
    }
}
