package com.rubik.solver.core.design

import com.rubik.solver.core.model.Move
import com.rubik.solver.core.model.ValidationIssue
import com.rubik.solver.core.model.ValidationIssueType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppStringsTest {

    @Test
    fun `both languages are available and translated`() {
        assertEquals(StringsVi, stringsFor(AppLanguage.VIETNAMESE))
        assertEquals(StringsEn, stringsFor(AppLanguage.ENGLISH))
        assertTrue(StringsVi.settingsTitle != StringsEn.settingsTitle)
        assertTrue(StringsVi.settingsTitle.isNotBlank())
        assertTrue(StringsEn.settingsTitle.isNotBlank())
    }

    @Test
    fun `incomplete sticker issue uses the selected language`() {
        val issue = ValidationIssue(
            type = ValidationIssueType.INCOMPLETE_STICKERS,
            messageVi = "ignored",
            missingCount = 3
        )
        assertEquals(
            "3 stickers missing (51/54 stickers filled).",
            StringsEn.validationIssueMessage(issue)
        )
        assertEquals(
            "Còn thiếu 3 ô màu (51/54 ô đã điền).",
            StringsVi.validationIssueMessage(issue)
        )
    }

    @Test
    fun `move descriptions reflect clockwise, counter-clockwise and half turns`() {
        assertEquals("Turn the Right face 90° clockwise", StringsEn.moveDescription(Move.R))
        assertEquals("Turn the Right face 90° counter-clockwise", StringsEn.moveDescription(Move.R_PRIME))
        assertEquals("Turn the Right face 180°", StringsEn.moveDescription(Move.R2))
    }

    @Test
    fun `language tags round-trip with a Vietnamese default`() {
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromTag("en"))
        assertEquals(AppLanguage.VIETNAMESE, AppLanguage.fromTag("vi"))
        assertEquals(AppLanguage.VIETNAMESE, AppLanguage.fromTag("fr"))
        assertEquals(ThemeStyle.GLASS, ThemeStyle.fromId("glass"))
        assertEquals(ThemeStyle.CLASSIC, ThemeStyle.fromId(null))
    }
}
