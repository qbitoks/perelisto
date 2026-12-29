package app.perelisto.feature.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.perelisto.core.designsystem.Perelisto
import app.perelisto.core.designsystem.PerelistoType
import app.perelisto.core.designsystem.ReaderPalette
import app.perelisto.core.designsystem.components.GlassSurface
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Optional vertical drag near the left edge of the reader to adjust screen brightness without
 * opening the settings sheet. Only claims clearly vertical gestures so horizontal back and
 * page-turn swipes pass through untouched.
 */
@Composable
internal fun EdgeBrightnessOverlay(
    enabled: Boolean,
    brightness: Float,
    palette: ReaderPalette,
    startInset: Dp,
    onChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!enabled) return
    val deviceBrightness = rememberDeviceBrightness()
    val latestBrightness by rememberUpdatedState(if (brightness < 0f) deviceBrightness else brightness)
    val latestOnChange by rememberUpdatedState(onChange)
    var dragging by remember { mutableStateOf(false) }
    var hudVisible by remember { mutableStateOf(false) }
    var shownValue by remember { mutableFloatStateOf(latestBrightness) }

    LaunchedEffect(dragging) {
        if (!dragging && hudVisible) {
            delay(650)
            if (!dragging) hudVisible = false
        }
    }

    Box(modifier) {
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .padding(start = startInset)
                .width(44.dp)
                .fillMaxHeight(0.72f)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val slop = viewConfiguration.touchSlop
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: return@awaitEachGesture
                            if (change.isConsumed || !change.pressed) return@awaitEachGesture
                            val d = change.position - down.position
                            if (abs(d.y) > slop || abs(d.x) > slop) {
                                if (abs(d.y) <= abs(d.x) * 1.4f) return@awaitEachGesture
                                change.consume()
                                break
                            }
                        }
                        val startVal = latestBrightness
                        val dragRange = (size.height * 0.75f).coerceAtLeast(1f)
                        dragging = true
                        hudVisible = true
                        shownValue = startVal
                        try {
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (change.isConsumed) break
                                val dy = down.position.y - change.position.y
                                val next = (startVal + dy / dragRange).coerceIn(0.02f, 1f)
                                shownValue = next
                                latestOnChange(next)
                                event.changes.forEach { it.consume() }
                                if (!change.pressed) break
                            }
                        } finally {
                            dragging = false
                        }
                    }
                },
        )

        AnimatedVisibility(
            visible = hudVisible,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(220)),
            modifier = Modifier.align(Alignment.CenterStart).padding(start = startInset + 20.dp),
        ) {
            GlassSurface(
                RoundedCornerShape(22.dp),
                tint = palette.menuCapsule().copy(alpha = 0.88f),
                elevation = 8.dp,
            ) {
                Column(
                    Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        if (shownValue > 0.5f) Icons.Rounded.BrightnessHigh else Icons.Rounded.BrightnessLow,
                        null,
                        tint = Perelisto.colors.label,
                        modifier = Modifier.size(20.dp),
                    )
                    Box(
                        Modifier
                            .width(6.dp)
                            .height(110.dp)
                            .clip(CircleShape)
                            .background(Perelisto.colors.fill),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(shownValue.coerceIn(0.04f, 1f))
                                .clip(CircleShape)
                                .background(Perelisto.colors.label),
                        )
                    }
                    Text("${(shownValue * 100).roundToInt()}%", style = PerelistoType.caption, color = Perelisto.colors.secondaryLabel)
                }
            }
        }
    }
}
