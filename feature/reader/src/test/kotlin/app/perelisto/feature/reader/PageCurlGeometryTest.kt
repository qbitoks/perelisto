package app.perelisto.feature.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.hypot

class PageCurlGeometryTest {
    private val viewports = listOf(
        1080f to 2400f, // tall portrait phone
        900f to 2000f,  // reference phone
        2400f to 1600f, // landscape tablet
        900f to 550f,   // settings preview card
    )

    @Test fun zeroProgressHasNoDeadZoneAndLeavesWholePageFlat() {
        for ((w, h) in viewports) {
            for (anchorFrac in listOf(0f, 0.15f, 0.5f, 0.72f, 1f)) {
                val g = curlGeometry(turned = 0f, width = w, height = h, anchorY = h * anchorFrac)
                val corners = cornersOf(w, h).map { (x, y) -> g.distance(x, y) }
                // Every corner starts flat (d <= 0), and the leading corner sits right at d = 0 so dragging curls immediately.
                assertTrue("all corners must be flat at t=0 ($w×$h, anchor=$anchorFrac): $corners", corners.all { it <= 1e-3f })
                assertEquals("leading corner must sit on the fold at t=0", 0f, corners.max(), 1e-3f)
            }
        }
    }

    @Test fun fullProgressClearsEveryCornerIncludingShadow() {
        for ((w, h) in viewports) {
            for (anchorFrac in listOf(0f, 0.2f, 0.5f, 0.8f, 1f)) {
                val g = curlGeometry(turned = 1f, width = w, height = h, anchorY = h * anchorFrac)
                val clear = g.radius + g.shadowReach
                val corners = cornersOf(w, h).map { (x, y) -> g.distance(x, y) }
                // Every corner has passed both the cylinder ridge and its cast shadow, preventing end-of-turn pops.
                assertTrue("all corners must clear curl + shadow at t=1: $corners vs $clear", corners.all { it >= clear - 1e-3f })
                assertEquals("trailing corner should exit right at t=1 without wasted tail", clear, corners.min(), 1e-3f)
            }
        }
    }

    @Test fun foldAdvancesMonotonicallyAndDirectionStaysUnitLength() {
        for ((w, h) in viewports) {
            for (anchorFrac in listOf(0.1f, 0.5f, 0.9f)) {
                var prevFold = Float.POSITIVE_INFINITY
                for (step in 0..20) {
                    val t = step / 20f
                    val g = curlGeometry(t, w, h, h * anchorFrac)
                    assertEquals(1f, hypot(g.dirX, g.dirY), 1e-5f)
                    assertTrue("fold must move strictly left as t grows ($w×$h, anchor=$anchorFrac, t=$t)", g.foldPos < prevFold)
                    prevFold = g.foldPos
                }
            }
        }
    }

    @Test fun tiltStaysBoundedOnTallPhonesAndStraightensNearSpine() {
        val w = 900f
        val h = 2000f
        val early = curlGeometry(turned = 0.1f, width = w, height = h, anchorY = h * 0.95f)
        val late = curlGeometry(turned = 0.95f, width = w, height = h, anchorY = h * 0.95f)
        val center = curlGeometry(turned = 0.5f, width = w, height = h, anchorY = h * 0.5f)

        // Top-to-bottom shift stays within 14% of width so tall phones don't taper into a narrow cone.
        assertTrue("top-to-bottom fold shift must be bounded", h * abs(early.dirY) <= w * 0.145f)
        // Tilt straightens as the page approaches the vertical left spine.
        assertTrue("fold must straighten toward the spine", abs(late.dirY) < abs(early.dirY))
        // Touching the vertical center produces a pure vertical fold.
        assertEquals(0f, center.dirY, 1e-5f)
        assertEquals(1f, center.dirX, 1e-5f)
    }

    @Test fun radiusOpensSmoothlyMidTurnAndClampsOutOfRangeInputs() {
        val start = curlGeometry(0f, 1080f, 2400f, 1200f)
        val mid = curlGeometry(0.5f, 1080f, 2400f, 1200f)
        val end = curlGeometry(1f, 1080f, 2400f, 1200f)
        assertTrue("mid-turn radius should be fuller than edge peel", mid.radius > start.radius)
        assertEquals(start.radius, end.radius, 1e-3f)

        val clamped = curlGeometry(turned = 2.5f, width = 1080f, height = 2400f, anchorY = -500f)
        val exact = curlGeometry(turned = 1f, width = 1080f, height = 2400f, anchorY = 0f)
        assertEquals(exact, clamped)
    }

    private fun cornersOf(w: Float, h: Float) = listOf(0f to 0f, w to 0f, 0f to h, w to h)
}
