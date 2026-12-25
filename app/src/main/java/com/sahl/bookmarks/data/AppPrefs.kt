package com.sahl.bookmarks.data

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

enum class AppLanguage(val code: String) {
    SYSTEM("system"),
    ENGLISH("en"),
    ARABIC("ar");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: SYSTEM
    }
}

enum class AppAppearance(val code: String) {
    EMERALD("emerald"),
    DEEP_EMERALD("deep_emerald");

    companion object {
        fun fromCode(code: String?): AppAppearance =
            entries.firstOrNull { it.code == code } ?: EMERALD
    }
}

object AppPrefs {
    private const val PREFS_NAME = "sahl_bookmarks_prefs"
    private const val KEY_LANGUAGE = "language"
    private const val KEY_APPEARANCE = "appearance"
    private const val KEY_GENTLE_REMEMBRANCE = "gentle_remembrance_enabled"
    private const val KEY_STARTER_TAG_SEEDED = "starter_benefits_tag_seeded"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getLanguage(context: Context): AppLanguage =
        AppLanguage.fromCode(prefs(context).getString(KEY_LANGUAGE, AppLanguage.SYSTEM.code))

    fun setLanguage(context: Context, language: AppLanguage) {
        prefs(context).edit().putString(KEY_LANGUAGE, language.code).apply()
    }

    fun getAppearance(context: Context): AppAppearance =
        AppAppearance.fromCode(prefs(context).getString(KEY_APPEARANCE, AppAppearance.EMERALD.code))

    fun setAppearance(context: Context, appearance: AppAppearance) {
        prefs(context).edit().putString(KEY_APPEARANCE, appearance.code).apply()
    }

    fun isGentleRemembranceEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_GENTLE_REMEMBRANCE, true)

    fun setGentleRemembranceEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_GENTLE_REMEMBRANCE, enabled).apply()
    }

    fun isStarterTagSeeded(context: Context): Boolean =
        prefs(context).getBoolean(KEY_STARTER_TAG_SEEDED, false)

    fun setStarterTagSeeded(context: Context, seeded: Boolean) {
        prefs(context).edit().putBoolean(KEY_STARTER_TAG_SEEDED, seeded).apply()
    }

    fun wrapContext(base: Context): Context {
        val lang = getLanguage(base)
        if (lang == AppLanguage.SYSTEM) return base
        val locale = Locale(lang.code)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return base.createConfigurationContext(config)
    }
}
