package app.perelisto.core.designsystem.components

import kotlin.math.abs
import kotlin.math.max

internal enum class SheetRefreshAction { Keep, Cancel, Animate }

/**
 * Pure sheet motion. Offsets are the sheet top in px from the window top: [top] where it rests,
 * [hidden] below the window. Velocity is px/s, positive downwards.
 */
internal object SheetMath {
    /** Whether a released sheet closes: only after a long pull or a deliberate fast swipe. */
    fun closes(offset: Float, velocity: Float, top: Float, hidden: Float, flingVelocity: Float, minTravel: Float, dismissFraction: Float): Boolean {
        if (velocity <= -flingVelocity) return false
        if (velocity >= flingVelocity && offset - top >= minTravel) return true
        return offset - top >= dismissFraction * (hidden - top)
    }

    /** Moves the sheet by a finger [delta]; above [top] it follows ever more stiffly, at most [limit] px. */
    fun drag(offset: Float, delta: Float, top: Float, limit: Float): Float {
        if (delta >= 0f || offset + delta >= top) return offset + delta
        var from = offset
        var rest = delta
        if (from > top) { rest += from - top; from = top }
        val factor = 0.35f * (1f - (top - from) / limit).coerceIn(0f, 1f)
        return max(from + rest * factor, top - limit)
    }

    /** What an active sheet animation should do when [top] changes. */
    fun refreshAction(offset: Float, top: Float, jobActive: Boolean, jobTarget: Float): SheetRefreshAction {
        val atTarget = abs(offset - top) <= 0.5f
        val movingToTarget = jobActive && abs(jobTarget - top) < 0.5f
        return when {
            !atTarget && !movingToTarget -> SheetRefreshAction.Animate
            atTarget && jobActive && !movingToTarget -> SheetRefreshAction.Cancel
            else -> SheetRefreshAction.Keep
        }
    }
}
