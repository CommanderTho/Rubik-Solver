package com.rubik.solver.core.design

/**
 * Supported application languages. The stored value is the ISO language tag.
 */
enum class AppLanguage(val tag: String) {
    VIETNAMESE("vi"),
    ENGLISH("en");

    /** Language name written in the language itself (never translated). */
    val nativeName: String
        get() = when (this) {
            VIETNAMESE -> "Tiếng Việt"
            ENGLISH -> "English"
        }

    companion object {
        fun fromTag(tag: String?): AppLanguage =
            entries.firstOrNull { it.tag == tag } ?: VIETNAMESE
    }
}
