package com.rubik.solver.core.design

/**
 * User preferences that drive both language and visual style.
 */
data class AppSettings(
    val language: AppLanguage = AppLanguage.VIETNAMESE,
    val themeStyle: ThemeStyle = ThemeStyle.CLASSIC
)
