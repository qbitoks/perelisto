package app.perelisto.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeColorsTest {
    private fun contrast(a: Color, b: Color): Float {
        val (hi, lo) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (hi + 0.05f) / (lo + 0.05f)
    }

    @Test
    fun `app labels stay legible on cards and selected segments`() {
        for (dark in listOf(false, true)) {
            val c = perelistoColors(dark)
            assertTrue("label on card (dark=$dark)", contrast(c.label, c.card) >= 7f)
            assertTrue("label on selectedRow (dark=$dark)", contrast(c.label, c.selectedRow) >= 7f)
            assertTrue("secondaryLabel on card (dark=$dark)", contrast(c.secondaryLabel, c.card) >= 3f)
            assertTrue("tertiaryLabel on card (dark=$dark)", contrast(c.tertiaryLabel, c.card) >= 2f)
        }
    }
}
