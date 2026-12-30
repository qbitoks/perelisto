package app.perelisto.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeColorsTest {
    private fun contrast(a: Color, b: Color): Float {
        val (hi, lo) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (hi + 0.05f) / (lo + 0.05f)
    }

    @Test
    fun `app tokens satisfy WCAG AA contrast on screen and sheet levels`() {
        for (dark in listOf(false, true)) {
            val levels = listOf("screen" to perelistoColors(dark), "sheet" to perelistoColors(dark).inSheet())
            for ((level, c) in levels) {
                val tag = "dark=$dark,$level"
                for ((role, bg) in listOf("card" to c.card, "surface" to c.surface, "grouped" to c.groupedBackground)) {
                    assertTrue("label on $role ($tag)", contrast(c.label, bg) >= 7f)
                    assertTrue("secondaryLabel on $role ($tag)", contrast(c.secondaryLabel, bg) >= 4.5f)
                    assertTrue("accent on $role ($tag)", contrast(c.accent, bg) >= 4.5f)
                    assertTrue("destructive on $role ($tag)", contrast(c.destructive, bg) >= 4.5f)
                }
                assertTrue("label on selectedRow ($tag)", contrast(c.label, c.selectedRow) >= 7f)
                assertTrue("tertiaryLabel on card ($tag)", contrast(c.tertiaryLabel, c.card) >= 3f)
                assertTrue("onAccent on accent ($tag)", contrast(c.onAccent, c.accent) >= 4.5f)
                assertTrue("badgeText on badgeBackground ($tag)", contrast(c.badgeText, c.badgeBackground) >= 7f)
                val compositedFill = c.fill.compositeOver(c.card)
                assertTrue("fill vs card ($tag)", contrast(compositedFill, c.card) >= 1.2f)
            }
        }
    }

    @Test
    fun `dark mode steps elevation across screen, sheet, card and dialog`() {
        val screen = perelistoColors(dark = true)
        val sheet = screen.inSheet()
        assertEquals(screen.background, screen.groupedBackground)
        assertNotEquals(screen.background, screen.card)
        assertNotEquals(screen.background, sheet.groupedBackground)
        assertNotEquals(sheet.groupedBackground, sheet.card)
        assertEquals(sheet.card, sheet.surface)
        assertNotEquals(sheet.groupedBackground, sheet.glassFallback.compositeOver(sheet.groupedBackground))
    }
}
