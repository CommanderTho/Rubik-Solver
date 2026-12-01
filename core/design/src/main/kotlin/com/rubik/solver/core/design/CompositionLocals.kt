package com.rubik.solver.core.design

import androidx.compose.runtime.compositionLocalOf

/**
 * Current user preferences (language + visual style). Provided once at the root of the UI.
 */
val LocalAppSettings = compositionLocalOf { AppSettings() }

/**
 * Localized copy for the current [AppLanguage].
 */
val LocalAppStrings = compositionLocalOf<AppStrings> { StringsVi }

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.VIETNAMESE -> StringsVi
    AppLanguage.ENGLISH -> StringsEn
}
