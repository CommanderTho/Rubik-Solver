package com.rubik.solver.core.design

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Persists [AppSettings] in [android.content.SharedPreferences] and exposes them as a [StateFlow].
 */
class SettingsRepository(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(read())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    fun setLanguage(language: AppLanguage) {
        if (_settings.value.language == language) return
        prefs.edit().putString(KEY_LANGUAGE, language.tag).apply()
        _settings.update { it.copy(language = language) }
    }

    fun setThemeStyle(style: ThemeStyle) {
        if (_settings.value.themeStyle == style) return
        prefs.edit().putString(KEY_THEME_STYLE, style.id).apply()
        _settings.update { it.copy(themeStyle = style) }
    }

    private fun read(): AppSettings = AppSettings(
        language = AppLanguage.fromTag(prefs.getString(KEY_LANGUAGE, null)),
        themeStyle = ThemeStyle.fromId(prefs.getString(KEY_THEME_STYLE, null))
    )

    private companion object {
        const val PREFS_NAME = "rubik_solver_settings"
        const val KEY_LANGUAGE = "language"
        const val KEY_THEME_STYLE = "theme_style"
    }
}
