package app.perelisto.core.designsystem

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CustomFontsTest {

    @Test
    fun recognisesValidFontMagicHeaders() {
        assertTrue(CustomFonts.hasFontMagic(byteArrayOf(0x00, 0x01, 0x00, 0x00)))
        assertTrue(CustomFonts.hasFontMagic("OTTO".toByteArray()))
        assertTrue(CustomFonts.hasFontMagic("true".toByteArray()))
        assertTrue(CustomFonts.hasFontMagic("ttcf".toByteArray()))
        assertFalse(CustomFonts.hasFontMagic("PK\u0003\u0004".toByteArray()))
        assertFalse(CustomFonts.hasFontMagic(byteArrayOf(0x00, 0x01)))
    }

    @Test
    fun sanitizesFileNamesAndFormatsDisplayNames() {
        assertEquals("Charis_SIL_Regular.ttf", CustomFonts.sanitizeFileName("../Charis SIL (Regular).ttf", isOtf = false))
        assertEquals("MyFont.otf", CustomFonts.sanitizeFileName("MyFont", isOtf = true))
        assertEquals("Bookerly Regular", CustomFonts.displayNameForFile("Bookerly_Regular.ttf"))
        assertEquals("PT Sans", CustomFonts.displayNameForFile("PT-Sans.otf"))
    }
}
