package app.perelisto.feature.reader

import androidx.compose.ui.unit.dp
import app.perelisto.core.data.settings.FooterPage
import app.perelisto.core.data.settings.PageFooter
import app.perelisto.core.data.settings.PageHeader
import app.perelisto.core.model.Position
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PageChromeTest {
    private val words = FooterWords(
        pageOf = { n, total -> "$n из $total" },
        percent = { "$it %" },
        pagesLeft = { "ещё $it стр." },
        chapterEnd = "конец главы",
    )

    private fun center(footer: PageFooter, number: Int? = 42, total: Int? = 586, progress: Float = 0.07f, left: Int? = 3) =
        footerCenter(footer, number, total, progress, left, words)

    @Test fun bareNumberDoesNotExpandWithKnownTotal() {
        assertEquals("42", center(PageFooter(page = FooterPage.Number)))
    }

    @Test fun pageOptions() {
        assertEquals("42 из 586", center(PageFooter(page = FooterPage.NumberOfTotal)))
        assertEquals("7 %", center(PageFooter(page = FooterPage.Percent)))
        assertEquals("", center(PageFooter(page = FooterPage.None)))
    }

    @Test fun percentStandsInUntilTheBookIsCounted() {
        assertEquals("7 %", center(PageFooter(page = FooterPage.Number), number = null, total = null))
        assertEquals("7 %", center(PageFooter(page = FooterPage.NumberOfTotal), total = null))
        // The number is known but not the total: no «из N» even with the controls up.
        assertEquals("42", center(PageFooter(page = FooterPage.Number), total = null))
    }

    @Test fun pagesLeftInChapterFollowTheNumber() {
        assertEquals("42 · ещё 3 стр.", center(PageFooter(page = FooterPage.Number, pagesLeft = true)))
        assertEquals("42 · конец главы", center(PageFooter(page = FooterPage.Number, pagesLeft = true), left = 0))
        assertEquals("ещё 3 стр.", center(PageFooter(page = FooterPage.None, pagesLeft = true)))
        // Chapter not laid out yet: nothing rather than a guess.
        assertEquals("42", center(PageFooter(page = FooterPage.Number, pagesLeft = true), left = null))
    }

    @Test fun footerIsEmptyOnlyWithEverythingOff() {
        assertTrue(PageFooter(page = FooterPage.None, pagesLeft = false, clock = false, battery = false).isEmpty)
        assertEquals(false, PageFooter(page = FooterPage.None, clock = true, battery = false).isEmpty)
    }

    @Test fun headerFallsBackToTheBookForUntitledChapters() {
        assertNull(headerText(PageHeader.None, "Книга", "Глава"))
        assertEquals("Книга", headerText(PageHeader.Book, "Книга", "Глава"))
        assertEquals("Глава", headerText(PageHeader.Chapter, "Книга", "Глава"))
        assertEquals("Книга", headerText(PageHeader.Chapter, "Книга", null))
        assertEquals("Книга", headerText(PageHeader.Chapter, "Книга", " "))
    }

    @Test fun bookmarkRibbonClearsTextWithoutHeader() {
        for (topInset in listOf(0.dp, 16.dp, 24.dp, 36.dp, 47.dp, 60.dp)) {
            val textTop = topTextPadding(headerVisible = false, topInset = topInset, topSpace = 12.dp)
            val ribbon = bookmarkRibbonPlacement(headerVisible = false, topInset = topInset, textTop = textTop)
            assertTrue("top >= 0 for $topInset", ribbon.top >= 0.dp)
            assertTrue("ribbon clears text for $topInset: $ribbon vs $textTop", ribbon.top + ribbon.height <= textTop)
            assertTrue("icon fits for $topInset", ribbon.height >= 26.dp)
        }
        // On typical cutout phones (47 dp status bar), keeps full 48 dp touch target centered in the top band.
        val cutoutTop = topTextPadding(headerVisible = false, topInset = 47.dp, topSpace = 12.dp)
        assertEquals(59.dp, cutoutTop)
        assertEquals(BookmarkRibbonPlacement(top = 5.5.dp, height = 48.dp), bookmarkRibbonPlacement(false, 47.dp, cutoutTop))
        // Without a status-bar inset (multi-window), reserves minimum room so the ribbon still clears line 1.
        assertEquals(HiddenHeaderMinTop, topTextPadding(headerVisible = false, topInset = 0.dp, topSpace = 12.dp))
    }

    @Test fun bookmarkRibbonStaysInHeaderBandWhenHeaderVisible() {
        // Default paged header leaves plenty of room: keep ribbon aligned at topInset.
        assertEquals(BookmarkRibbonPlacement(top = 47.dp, height = 48.dp), bookmarkRibbonPlacement(true, 47.dp, 103.dp))
        // Compact 36 dp scroll header block shifts the 48 dp touch box up so it never crosses textTop.
        val compact = bookmarkRibbonPlacement(true, 47.dp, 83.dp)
        assertEquals(BookmarkRibbonPlacement(top = 35.dp, height = 48.dp), compact)
        assertTrue(compact.top + compact.height <= 83.dp)
        // Zero status-bar inset with compact block shrinks height to fit above text.
        assertEquals(BookmarkRibbonPlacement(top = 0.dp, height = 36.dp), bookmarkRibbonPlacement(true, 0.dp, 36.dp))
    }

    @Test fun noteMarkerFilteringAvoidsDuplicateScrollMarkers() {
        val page1 = Position(0, 0, 0)
        val spanStart = Position(0, 2, 15)
        val page2 = Position(0, 3, 0)
        assertTrue(noteMarkerOnPage(page1, spanStart, onlySpanStart = true))
        assertFalse(noteMarkerOnPage(page2, spanStart, onlySpanStart = true))
        assertTrue(noteMarkerOnPage(page2, spanStart, onlySpanStart = false))
    }
}
