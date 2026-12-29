package app.perelisto.feature.reader

import org.junit.Assert.assertEquals
import org.junit.Test

class ScrollScrubberTest {

    @Test
    fun mapsVerticalDragToClampedProgressAndThumbTop() {
        assertEquals(0f, ScrollScrubberMath.progressForY(0f, trackHeight = 500f, thumbHeight = 50f), 1e-4f)
        assertEquals(0f, ScrollScrubberMath.progressForY(25f, trackHeight = 500f, thumbHeight = 50f), 1e-4f)
        assertEquals(0.5f, ScrollScrubberMath.progressForY(250f, trackHeight = 500f, thumbHeight = 50f), 1e-4f)
        assertEquals(1f, ScrollScrubberMath.progressForY(475f, trackHeight = 500f, thumbHeight = 50f), 1e-4f)
        assertEquals(1f, ScrollScrubberMath.progressForY(600f, trackHeight = 500f, thumbHeight = 50f), 1e-4f)

        assertEquals(0f, ScrollScrubberMath.thumbTop(-0.2f, trackHeight = 500f, thumbHeight = 50f), 1e-4f)
        assertEquals(225f, ScrollScrubberMath.thumbTop(0.5f, trackHeight = 500f, thumbHeight = 50f), 1e-4f)
        assertEquals(450f, ScrollScrubberMath.thumbTop(1.4f, trackHeight = 500f, thumbHeight = 50f), 1e-4f)
    }
}
