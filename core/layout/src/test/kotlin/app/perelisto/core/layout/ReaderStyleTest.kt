package app.perelisto.core.layout

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReaderStyleTest {
    @Test fun pageMarginMatchesPercentageOnPhoneAndSmallTablet() {
        val style = ReaderStyle(marginPercent = 5f)
        assertEquals(style.horizontalMargin(392f), style.pageMargin(392f), 0.001f)
        assertEquals(style.horizontalMargin(600f), style.pageMargin(600f), 0.001f)
        assertEquals(style.horizontalMargin(700f), style.pageMargin(700f), 0.001f)
        assertEquals(0f, ReaderStyle.pageOuterPadding(392f), 0.001f)
        assertEquals(0f, ReaderStyle.pageOuterPadding(700f), 0.001f)
    }

    @Test fun pageMarginCentersReadingColumnOnWideTablets() {
        val style = ReaderStyle(marginPercent = 5f)
        val margin800 = style.pageMargin(800f)
        val margin1200 = style.pageMargin(1200f)
        // 700 dp column with 5% inner margin => 630 dp text measure on any wide tablet.
        assertEquals(85f, margin800, 0.001f)
        assertEquals(285f, margin1200, 0.001f)
        assertEquals(630f, 800f - 2f * margin800, 0.001f)
        assertEquals(630f, 1200f - 2f * margin1200, 0.001f)
        assertEquals(50f, ReaderStyle.pageOuterPadding(800f), 0.001f)
        assertEquals(250f, ReaderStyle.pageOuterPadding(1200f), 0.001f)
    }

    @Test fun marginSliderStillAdjustsColumnWidthOnTablets() {
        val tight = ReaderStyle(marginPercent = 3f).pageMargin(1200f)
        val medium = ReaderStyle(marginPercent = 5f).pageMargin(1200f)
        val wide = ReaderStyle(marginPercent = 8f).pageMargin(1200f)
        assertTrue(tight < medium && medium < wide)
        assertEquals(700f, 1200f - 2f * ReaderStyle(marginPercent = 0f).pageMargin(1200f), 0.001f)
    }

    @Test fun nonPositiveViewportWidthNeverProducesNegativeMargins() {
        val style = ReaderStyle(marginPercent = 5f)
        assertEquals(0f, style.pageMargin(0f), 0.001f)
        assertEquals(0f, style.pageMargin(-120f), 0.001f)
        assertEquals(0f, ReaderStyle.pageOuterPadding(0f), 0.001f)
        assertEquals(0f, ReaderStyle.pageOuterPadding(-120f), 0.001f)
    }
}
