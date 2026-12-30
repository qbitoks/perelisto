package app.perelisto.feature.reader

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventTimeoutCancellationException
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.perelisto.core.layout.Page
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs

enum class TapAction { Next, Prev, ToggleChrome, Handled }

data class PageTurnEvent(val active: Boolean, val direction: Int = 0, val from: Page? = null, val to: Page? = null)

/**
 * Horizontal page turner. Only three pages exist at any time (previous, current, next),
 * so turning never depends on knowing the total page count.
 *
 * @param mode «Скольжение» slides the top page over the lower one (Apple's overlay),
 *   «Загиб» curls the turning sheet over a dynamic cylinder,
 *   «Без анимации» replaces the page at once; a swipe only picks the direction.
 * @param canPrev / [canNext] whether the book goes on; the neighbouring page itself may still be
 *   laying out (a new chapter), and a turn then waits for it instead of bouncing.
 * @param onTap decides what a tap at a point means (edge zones, links, chrome toggle).
 * @param onSwipeDown a long downward swipe closes the book.
 * @param onLongPress a finger held still; returns true if it started a selection, which then
 *   follows the finger through [onLongPressDrag] until release. Otherwise the finger can still
 *   drag the page.
 */
@Composable
fun HorizontalPageTurner(
    current: Page?,
    prev: Page?,
    next: Page?,
    canPrev: Boolean,
    canNext: Boolean,
    mode: TurnMode,
    onNext: () -> Boolean,
    onPrev: () -> Boolean,
    onTap: (Offset, width: Float) -> TapAction,
    onDragStart: () -> Unit,
    onSwipeDown: () -> Unit,
    pageColor: Color,
    onLongPress: (Offset) -> Boolean = { false },
    onLongPressDrag: (Offset) -> Unit = {},
    modifier: Modifier = Modifier,
    onTurnEvent: (PageTurnEvent) -> Unit = {},
    /** Turns asked from outside (hardware keys): +1 forward, −1 back. */
    keyTurns: kotlinx.coroutines.flow.Flow<Int> = kotlinx.coroutines.flow.emptyFlow(),
    /** Corner radius of a sliding page; match the container's so the corners don't jump when the turn ends. */
    pageCorner: Dp = 27.dp,
    content: @Composable (Page?) -> Unit,
) {
    /** Offset of an animation; while a finger drags, [dragOffset] is shown instead. */
    val offset = remember { Animatable(0f) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }
    var gesturing by remember { mutableStateOf(false) }
    /** True only while a cancelled drag is springing back to 0 (safe to grab mid-flight without jumping). */
    var settling by remember { mutableStateOf(false) }
    /** A turn is waiting for the next chapter to lay out. */
    var waiting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var width by remember { mutableFloatStateOf(1f) }
    var height by remember { mutableFloatStateOf(1f) }
    val density = LocalDensity.current
    val swipeDownDistance = with(density) { 140.dp.toPx() }
    val flingVelocity = with(density) { 350.dp.toPx() }
    val latestNext by rememberUpdatedState(next)
    val latestPrev by rememberUpdatedState(prev)
    val latestCurrent by rememberUpdatedState(current)
    val latestCanNext by rememberUpdatedState(canNext)
    val latestCanPrev by rememberUpdatedState(canPrev)
    val latestOnNext by rememberUpdatedState(onNext)
    val latestOnPrev by rememberUpdatedState(onPrev)
    val latestOnTap by rememberUpdatedState(onTap)
    val latestOnDragStart by rememberUpdatedState(onDragStart)
    val latestOnSwipeDown by rememberUpdatedState(onSwipeDown)
    val latestOnLongPress by rememberUpdatedState(onLongPress)
    val latestOnLongPressDrag by rememberUpdatedState(onLongPressDrag)
    val latestOnTurnEvent by rememberUpdatedState(onTurnEvent)
    val latestMode by rememberUpdatedState(mode)
    var turnJob by remember { mutableStateOf<Job?>(null) }
    var committedFrom by remember { mutableStateOf<Page?>(null) }
    var committedTo by remember { mutableStateOf<Page?>(null) }
    /** Finger vertical anchor for «Загиб» tilt; negative until first touch or layout, defaulting to thumb height. */
    var curlAnchorY by remember { mutableFloatStateOf(-1f) }
    val step = width

    fun defaultCurlAnchor(forward: Boolean = true): Float = height * if (forward) 0.72f else 0.65f
    fun activeCurlAnchor(): Float = if (curlAnchorY >= 0f) curlAnchorY else defaultCurlAnchor()

    /** Current horizontal shift of the turning page; read only inside layer/draw blocks, so frames skip recomposition. */
    fun shift(): Float = if (dragging) dragOffset else offset.value

    /** Takes over a finished drag at [from] so the page never jumps back for a frame. */
    suspend fun takeOver(from: Float?) {
        if (from == null) return
        offset.snapTo(from)
        dragging = false
    }

    fun turn(scope: CoroutineScope, direction: Int, velocity: Float = 0f, from: Float? = null) {
        val previous = turnJob
        turnJob = scope.launch {
            // A tap during an animation finishes the running turn immediately, then starts the next.
            previous?.let {
                it.cancel()
                it.join()
            }
            val departed = committedFrom
            val landed = committedTo
            if (landed != null && latestCurrent === departed) {
                // Navigation is synchronous, but new page/neighbor parameters arrive at recomposition.
                withTimeoutOrNull(WAIT_FOR_PAGE_MS) {
                    snapshotFlow { latestCurrent }.first { it === landed || it !== departed }
                }
            }
            committedFrom = null
            committedTo = null
            takeOver(from)
            val origin = latestCurrent
            var destination: Page? = null
            var commit = false
            latestOnTurnEvent(PageTurnEvent(active = true))
            fun target() = if (direction > 0) latestNext else latestPrev
            val possible = if (direction > 0) latestCanNext else latestCanPrev
            try {
                if (possible && target() == null) {
                    // The next chapter is still laying out: hold the page and wait rather than bounce.
                    waiting = true
                    try {
                        withTimeoutOrNull(WAIT_FOR_PAGE_MS) { snapshotFlow { target() }.first { it != null } }
                    } finally {
                        waiting = false
                    }
                }
                destination = target()
                if (!possible || destination == null || latestCurrent !== origin) {
                    offset.animateTo(0f, spring(dampingRatio = 0.92f, stiffness = 520f))
                    return@launch
                }
                commit = true
                when (latestMode) {
                    TurnMode.Slide, TurnMode.Curl -> {
                        val goal = -direction * step
                        val full = if (latestMode == TurnMode.Curl) CURL_TURN_MS else SLIDE_TURN_MS
                        val easing = when {
                            velocity != 0f -> FlingEasing
                            latestMode == TurnMode.Curl -> CurlTapEasing
                            else -> SlideTapEasing
                        }
                        offset.animateTo(
                            goal,
                            tween(
                                durationMillis = turnDuration(abs(goal - offset.value), step, velocity, full),
                                easing = easing,
                            ),
                        )
                    }
                    // «Без анимации»: the page is replaced at once.
                    TurnMode.None -> offset.snapTo(0f)
                }
            } finally {
                withContext(NonCancellable) {
                    val moved = commit && latestCurrent === origin &&
                        if (direction > 0) latestOnNext() else latestOnPrev()
                    if (moved) {
                        committedFrom = origin
                        committedTo = destination
                    }
                    offset.snapTo(0f)
                    latestOnTurnEvent(PageTurnEvent(active = gesturing || dragging, direction = direction, from = origin, to = destination.takeIf { moved }))
                }
            }
        }
    }

    fun settleBack(scope: CoroutineScope, from: Float) {
        turnJob = scope.launch {
            takeOver(from)
            settling = true
            latestOnTurnEvent(PageTurnEvent(active = true))
            try {
                offset.animateTo(0f, spring(dampingRatio = 0.92f, stiffness = 520f))
            } finally {
                settling = false
                latestOnTurnEvent(PageTurnEvent(active = gesturing || dragging || offset.value != 0f))
            }
        }
    }

    LaunchedEffect(keyTurns) {
        keyTurns.collect { direction ->
            latestOnDragStart()
            curlAnchorY = defaultCurlAnchor(direction > 0)
            turn(scope, direction)
        }
    }

    Box(
        modifier
            .onSizeChanged {
                width = it.width.toFloat().coerceAtLeast(1f)
                height = it.height.toFloat().coerceAtLeast(1f)
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    // A drag lifts the sheet where the finger is; a tap curls gently from thumb height.
                    curlAnchorY = down.position.y.coerceIn(0f, height)
                    val tracker = VelocityTracker()
                    tracker.addPosition(down.uptimeMillis, down.position)
                    var overSlop = 0f
                    val onSlop = { change: PointerInputChange, over: Float ->
                        change.consume()
                        overSlop = over
                    }
                    var held = false
                    var drag = try {
                        withTimeout(viewConfiguration.longPressTimeoutMillis) {
                            awaitHorizontalTouchSlopOrCancellation(down.id, onSlop)
                        }
                    } catch (_: PointerEventTimeoutCancellationException) {
                        held = true
                        null
                    }
                    if (held) {
                        if (!down.isConsumed && latestOnLongPress(down.position)) {
                            while (true) {
                                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) break
                                change.consume()
                                if (change.positionChanged()) latestOnLongPressDrag(change.position)
                            }
                            return@awaitEachGesture
                        }
                        // Held over blank space or a page button: a slow drag still turns the page.
                        drag = awaitHorizontalTouchSlopOrCancellation(down.id, onSlop) ?: return@awaitEachGesture
                    }
                    if (drag == null) {
                        // No horizontal movement: a tap, a downward swipe, or nothing.
                        val up = currentEvent.changes.firstOrNull()
                        // A control above the page (note marker, palette) that consumed the tap keeps it.
                        if (up != null && !up.pressed && !up.isConsumed) {
                            val d = up.position - down.position
                            when (classifyRelease(d.x, d.y, viewConfiguration.touchSlop, swipeDownDistance)) {
                                Release.Tap -> when (latestOnTap(down.position, width)) {
                                    TapAction.Next -> { curlAnchorY = defaultCurlAnchor(forward = true); turn(scope, +1) }
                                    TapAction.Prev -> { curlAnchorY = defaultCurlAnchor(forward = false); turn(scope, -1) }
                                    else -> Unit
                                }
                                Release.SwipeDown -> latestOnSwipeDown()
                                Release.None -> Unit
                            }
                        }
                        return@awaitEachGesture
                    }
                    latestOnDragStart()
                    gesturing = true
                    val resumeFrom = if (settling) offset.value else 0f
                    turnJob?.cancel()
                    latestOnTurnEvent(PageTurnEvent(active = true))
                    if (latestMode == TurnMode.None) {
                        // Without animation the page does not follow the finger: the swipe only picks the direction.
                        var dx = overSlop
                        val released = horizontalDrag(drag.id) { change ->
                            dx += change.positionChange().x
                            change.consume()
                        }
                        gesturing = false
                        if (released) {
                            if (dx < 0f) turn(scope, +1) else turn(scope, -1)
                        } else {
                            latestOnTurnEvent(PageTurnEvent(active = false))
                        }
                        return@awaitEachGesture
                    }
                    // Past the first/last page the page follows the finger with resistance.
                    fun resisted(v: Float) = (v < 0f && !latestCanNext) || (v > 0f && !latestCanPrev)
                    fun resist(raw: Float) = if (resisted(raw)) raw * BOUNDARY_RESIST else raw
                    var raw = (if (resisted(resumeFrom)) resumeFrom / BOUNDARY_RESIST else resumeFrom) + overSlop
                    dragOffset = resist(raw)
                    dragging = true
                    val released = horizontalDrag(drag.id) { change ->
                        tracker.addPosition(change.uptimeMillis, change.position)
                        raw += change.positionChange().x
                        change.consume()
                        dragOffset = resist(raw)
                        // Follow vertical finger movement smoothly so dragging diagonally tilts the curl organically.
                        curlAnchorY += (change.position.y.coerceIn(0f, height) - curlAnchorY) * 0.25f
                    }
                    gesturing = false
                    if (!released) {
                        settleBack(scope, dragOffset)
                        return@awaitEachGesture
                    }
                    val velocity = tracker.calculateVelocity().x
                    val o = dragOffset
                    when (settleDirection(o, velocity, width, flingVelocity, latestCanNext, latestCanPrev)) {
                        1 -> turn(scope, +1, velocity, from = o)
                        -1 -> turn(scope, -1, velocity, from = o)
                        else -> settleBack(scope, o)
                    }
                }
            },
    ) {
        // Each page keeps its composition and drawn layer while its role changes with a turn
        // (next → current → previous), so turning never redraws all three pages on landing.
        val roles = listOfNotNull(
            next?.let { it to ROLE_NEXT },
            current?.let { it to ROLE_CURRENT },
            prev?.let { it to ROLE_PREV },
        )
        if (latestMode == TurnMode.Curl && PageCurl.supported) {
            CurlPageLayers(roles, step, pageColor, ::shift, ::activeCurlAnchor, content)
        } else {
            SlidePageLayers(roles, prev != null, step, pageColor, pageCorner, ::shift, content)
        }

        // A spinner only if the next chapter takes noticeably long to lay out.
        var spinner by remember { mutableStateOf(false) }
        LaunchedEffect(waiting) {
            if (waiting) delay(200)
            spinner = waiting
        }
        if (spinner) {
            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.align(Alignment.Center).size(28.dp))
        }
    }
}

enum class TurnMode { None, Slide, Curl }

private val SlideTapEasing = CubicBezierEasing(0.22f, 0.61f, 0.36f, 1f)
private val CurlTapEasing = CubicBezierEasing(0.26f, 0.08f, 0.20f, 1f)
private val FlingEasing = CubicBezierEasing(0.16f, 0.84f, 0.32f, 1f)

private const val SLIDE_TURN_MS = 300
private const val CURL_TURN_MS = 440
private const val BOUNDARY_RESIST = 0.3f
private const val WAIT_FOR_PAGE_MS = 5000L
