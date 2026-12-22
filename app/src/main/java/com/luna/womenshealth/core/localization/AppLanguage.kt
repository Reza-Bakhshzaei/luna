package com.luna.womenshealth.core.localization

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object AppLanguage {

    private const val PREFS_NAME = "luna_preferences"
    private const val KEY_LANGUAGE = "app_language"

    const val ENGLISH = "en"
    const val PERSIAN = "fa"

    fun getLanguage(context: Context): String {
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, ENGLISH)
            ?: ENGLISH
    }

    fun setLanguage(context: Context, language: String) {
        require(language == ENGLISH || language == PERSIAN)

        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, language)
            .apply()
    }

    fun wrap(context: Context): Context {
        val language = getLanguage(context)
        val locale = Locale.forLanguageTag(language)

        Locale.setDefault(locale)

        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)

        return context.createConfigurationContext(configuration)
    }
}