package app.perelisto.core.designsystem.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Pure tablet/phone breakpoint and sizing math; unit-tested directly without an Android runtime. */
object AdaptiveMath {
    const val TABLET_MIN_WIDTH_DP = 600f
    const val SHELF_TWO_COLUMN_DP = 720f
    const val SHEET_MAX_WIDTH_DP = 580f
    const val WIDE_SHEET_MAX_WIDTH_DP = 860f
    const val SHEET_SIDE_MARGIN_DP = 24f

    fun isTablet(widthDp: Float): Boolean = widthDp >= TABLET_MIN_WIDTH_DP

    /** 2 columns on phones (< 600 dp), scaling cleanly up to 6 columns on large tablets. */
    fun libraryGridColumns(widthDp: Float): Int {
        if (widthDp < TABLET_MIN_WIDTH_DP) return 2
        return ((widthDp - 64f + 24f) / (156f + 24f)).toInt().coerceIn(3, 6)
    }

    /** Collection cards («Хочу прочесть», etc.): 1 column on phones, 2 side-by-side on wide screens. */
    fun shelfColumns(widthDp: Float): Int = if (widthDp >= SHELF_TWO_COLUMN_DP) 2 else 1

    /** Modal sheet width: full width on phones, centred iPad-style form sheet on tablets. */
    fun sheetWidth(widthDp: Float, wide: Boolean = false): Float {
        if (widthDp <= 0f) return 0f
        if (!isTablet(widthDp)) return widthDp
        val cap = if (wide) WIDE_SHEET_MAX_WIDTH_DP else SHEET_MAX_WIDTH_DP
        return minOf(widthDp - SHEET_SIDE_MARGIN_DP * 2f, cap)
    }
}

/** Shared comfortable maximum widths for centred content columns on tablets (no-op on phones). */
object AdaptiveWidth {
    val TabBar: Dp = 460.dp
    val ActionBar: Dp = 520.dp
    val SearchBar: Dp = 600.dp
    val Settings: Dp = 680.dp
    val ReaderChrome: Dp = 680.dp
    val List: Dp = 760.dp
    val Catalog: Dp = 840.dp
}

/**
 * Centres content in a column of at most [maxWidth] on wide screens while keeping exact full width
 * on phones. Apply before inner horizontal padding so phone geometry stays unchanged.
 */
fun Modifier.centeredMaxWidth(maxWidth: Dp): Modifier = this
    .fillMaxWidth()
    .wrapContentWidth(Alignment.CenterHorizontally)
    .widthIn(max = maxWidth)
    .fillMaxWidth()

/** Protects content from landscape display cutouts and side navigation bars without affecting portrait phones. */
@Composable
fun Modifier.horizontalSafePadding(): Modifier = windowInsetsPadding(
    WindowInsets.displayCutout.union(WindowInsets.navigationBars).only(WindowInsetsSides.Horizontal),
)
