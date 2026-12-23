package com.luna.womenshealth.core.preferences

import android.content.Context

enum class LunaThemeMode {
    SYSTEM,
    LIGHT,
    DARK;

    companion object {
        fun fromStorage(value: String?): LunaThemeMode {
            return entries.firstOrNull { it.name == value } ?: SYSTEM
        }
    }
}

class LunaPreferences(context: Context) {

    private val preferences = context.applicationContext
        .getSharedPreferences(
            "luna_preferences",
            Context.MODE_PRIVATE
        )

    fun getUserName(): String {
        return preferences.getString(KEY_USER_NAME, "").orEmpty()
    }

    fun saveUserName(name: String) {
        preferences.edit()
            .putString(KEY_USER_NAME, name.trim())
            .apply()
    }

    fun getThemeMode(): LunaThemeMode {
        return LunaThemeMode.fromStorage(
            preferences.getString(KEY_THEME_MODE, LunaThemeMode.SYSTEM.name)
        )
    }

    fun saveThemeMode(mode: LunaThemeMode) {
        preferences.edit()
            .putString(KEY_THEME_MODE, mode.name)
            .apply()
    }

    private companion object {
        const val KEY_USER_NAME = "user_name"
        const val KEY_THEME_MODE = "theme_mode"
    }
}