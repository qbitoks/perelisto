package app.perelisto.feature.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import app.perelisto.core.designsystem.Perelisto
import app.perelisto.core.designsystem.PerelistoType
import app.perelisto.core.designsystem.ReaderPalette
import app.perelisto.core.designsystem.components.GlassSurface
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/** Pure geometry for the right-edge scroll scrubber; unit-tested directly. */
internal object ScrollScrubberMath {
    fun progressForY(y: Float, trackHeight: Float, thumbHeight: Float): Float {
        val travel = (trackHeight - thumbHeight).coerceAtLeast(1f)
        return ((y - thumbHeight / 2f) / travel).coerceIn(0f, 1f)
    }

    fun thumbTop(progress: Float, trackHeight: Float, thumbHeight: Float): Float {
        val travel = (trackHeight - thumbHeight).coerceAtLeast(0f)
        return progress.coerceIn(0f, 1f) * travel
    }
}

/**
 * Right-edge draggable scrubber for Scroll mode: wakes up while scrolling, fades out on idle,
 * and shows a floating «Глава … / с. N» glass bubble while dragging before committing one jump.
 */
@Composable
internal fun ScrollScrubber(
    vm: ReaderViewModel,
    palette: ReaderPalette,
    topPadding: Dp,
    bottomPadding: Dp,
    endPadding: Dp,
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    val state = vm.state
    if (!visible || state.page == null || vm.book?.totalChars == 0L) return
    var draft by remember { mutableStateOf<Float?>(null) }
    var awake by remember { mutableStateOf(false) }
    var initialized by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    LaunchedEffect(state.progress) {
        if (!initialized) {
            initialized = true
            return@LaunchedEffect
        }
        awake = true
        delay(1600)
        if (draft == null) awake = false
    }

    val dragging = draft != null
    val shownProgress = draft ?: state.progress
    val alpha by animateFloatAsState(if (dragging) 1f else if (awake) 0.85f else 0f, tween(220), label = "scrubberAlpha")
    val thumbWidth by animateDpAsState(if (dragging) 6.dp else 4.dp, tween(140), label = "thumbWidth")

    BoxWithConstraints(
        modifier
            .fillMaxSize()
            .padding(top = topPadding + 12.dp, bottom = bottomPadding + 12.dp, end = endPadding),
    ) {
        val trackHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val thumbHeight = 46.dp
        val thumbHeightPx = with(density) { thumbHeight.toPx() }
        val thumbTopPx = ScrollScrubberMath.thumbTop(shownProgress, trackHeightPx, thumbHeightPx)

        // Floating chapter + page bubble while dragging.
        val preview = draft?.let(vm::previewProgress)
        AnimatedVisibility(
            visible = dragging,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(140)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 36.dp)
                .offset {
                    val bubbleH = with(density) { 54.dp.toPx() }
                    val y = (thumbTopPx + thumbHeightPx / 2f - bubbleH / 2f)
                        .coerceIn(0f, (trackHeightPx - bubbleH).coerceAtLeast(0f))
                    IntOffset(0, y.roundToInt())
                },
        ) {
            GlassSurface(
                RoundedCornerShape(14.dp),
                tint = palette.menuCapsule().copy(alpha = 0.90f),
                elevation = 8.dp,
                modifier = Modifier.widthIn(min = 120.dp, max = 240.dp),
            ) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Text(
                        preview?.chapter ?: state.chapterTitle ?: stringResource(R.string.reader_untitled),
                        style = PerelistoType.footnote.copy(fontWeight = PerelistoType.headline.fontWeight),
                        color = Perelisto.colors.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val posLabel = preview?.page?.let { stringResource(R.string.reader_scrub_page, it) }
                        ?: stringResource(R.string.reader_percent, (shownProgress * 100).toInt())
                    Text(posLabel, style = PerelistoType.caption, color = Perelisto.colors.secondaryLabel, maxLines = 1)
                }
            }
        }

        // Right-edge touch strip + pill thumb.
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .width(32.dp)
                .fillMaxHeight()
                .pointerInput(trackHeightPx, thumbHeightPx) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val slop = viewConfiguration.touchSlop
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: return@awaitEachGesture
                            if (change.isConsumed || !change.pressed) return@awaitEachGesture
                            val d = change.position - down.position
                            if (kotlin.math.abs(d.y) > slop || kotlin.math.abs(d.x) > slop) {
                                if (kotlin.math.abs(d.y) <= kotlin.math.abs(d.x)) return@awaitEachGesture
                                change.consume()
                                break
                            }
                        }
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        awake = true
                        var latest = ScrollScrubberMath.progressForY(down.position.y, trackHeightPx, thumbHeightPx)
                        draft = latest
                        var released = false
                        try {
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (change.isConsumed) break
                                latest = ScrollScrubberMath.progressForY(change.position.y, trackHeightPx, thumbHeightPx)
                                draft = latest
                                event.changes.forEach { it.consume() }
                                if (!change.pressed) {
                                    released = true
                                    break
                                }
                            }
                        } finally {
                            draft = null
                            if (released) vm.goToProgress(latest)
                        }
                    }
                },
        ) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 4.dp)
                    .offset { IntOffset(0, thumbTopPx.roundToInt()) }
                    .alpha(alpha)
                    .width(thumbWidth)
                    .height(thumbHeight)
                    .clip(CircleShape)
                    .background(if (dragging) Perelisto.colors.label else palette.text.copy(alpha = 0.35f)),
            )
        }
    }
}
