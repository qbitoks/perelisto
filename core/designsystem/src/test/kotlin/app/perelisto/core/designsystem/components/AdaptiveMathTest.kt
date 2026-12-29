package app.perelisto.core.designsystem.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveMathTest {
    @Test fun phonesKeepTwoLibraryGridColumns() {
        assertEquals(2, AdaptiveMath.libraryGridColumns(360f))
        assertEquals(2, AdaptiveMath.libraryGridColumns(392f))
        assertEquals(2, AdaptiveMath.libraryGridColumns(599f))
    }

    @Test fun tabletsScaleLibraryGridColumnsWithWidth() {
        assertEquals(3, AdaptiveMath.libraryGridColumns(600f))
        assertEquals(4, AdaptiveMath.libraryGridColumns(800f))
        assertEquals(5, AdaptiveMath.libraryGridColumns(1024f))
        assertEquals(6, AdaptiveMath.libraryGridColumns(1280f))
        assertEquals(6, AdaptiveMath.libraryGridColumns(2000f))
    }

    @Test fun shelfUsesTwoColumnsOnlyOnWideScreens() {
        assertEquals(1, AdaptiveMath.shelfColumns(392f))
        assertEquals(1, AdaptiveMath.shelfColumns(600f))
        assertEquals(1, AdaptiveMath.shelfColumns(719f))
        assertEquals(2, AdaptiveMath.shelfColumns(720f))
        assertEquals(2, AdaptiveMath.shelfColumns(1280f))
    }

    @Test fun phoneSheetsStayFullWidth() {
        assertEquals(392f, AdaptiveMath.sheetWidth(392f, wide = false), 0.001f)
        assertEquals(599f, AdaptiveMath.sheetWidth(599f, wide = true), 0.001f)
        assertEquals(0f, AdaptiveMath.sheetWidth(0f, wide = false), 0.001f)
        assertEquals(0f, AdaptiveMath.sheetWidth(-20f, wide = false), 0.001f)
    }

    @Test fun tabletSheetsCapWidthAndLeaveSideScrim() {
        assertEquals(552f, AdaptiveMath.sheetWidth(600f, wide = false), 0.001f)
        assertEquals(580f, AdaptiveMath.sheetWidth(800f, wide = false), 0.001f)
        assertEquals(580f, AdaptiveMath.sheetWidth(1280f, wide = false), 0.001f)
        assertEquals(752f, AdaptiveMath.sheetWidth(800f, wide = true), 0.001f)
        assertEquals(860f, AdaptiveMath.sheetWidth(1280f, wide = true), 0.001f)
    }

    @Test fun tabletBreakpointStartsAt600Dp() {
        assertFalse(AdaptiveMath.isTablet(392f))
        assertFalse(AdaptiveMath.isTablet(599.9f))
        assertTrue(AdaptiveMath.isTablet(600f))
        assertTrue(AdaptiveMath.isTablet(1280f))
    }
}
