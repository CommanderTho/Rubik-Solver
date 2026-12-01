package com.rubik.solver.core.design

/**
 * Visual style of the whole application.
 */
enum class ThemeStyle(val id: String) {
    /** Standard Material 3 look with solid surfaces. */
    CLASSIC("classic"),

    /** Frosted-glass panels floating above an animated gradient backdrop. */
    GLASS("glass");

    companion object {
        fun fromId(id: String?): ThemeStyle =
            entries.firstOrNull { it.id == id } ?: CLASSIC
    }
}
