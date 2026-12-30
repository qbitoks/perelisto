package app.perelisto.feature.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.perelisto.core.layout.Page
import kotlin.math.min

internal const val ROLE_NEXT = 1
internal const val ROLE_CURRENT = 0
internal const val ROLE_PREV = -1

/**
 * «Загиб» layers: each page keeps its composition across role transitions (`next → current → prev`),
 * and current/previous layers each own a dedicated [PageCurl] shader instance.
 */
@Composable
internal fun CurlPageLayers(
    roles: List<Pair<Page, Int>>,
    step: Float,
    pageColor: Color,
    shift: () -> Float,
    anchorY: () -> Float,
    content: @Composable (Page?) -> Unit,
) {
    val currentCurl = remember { PageCurl() }
    val prevCurl = remember { PageCurl() }
    for ((page, role) in roles) key(page) {
        Box(
            Modifier.fillMaxSize().graphicsLayer {
                val o = shift()
                when (role) {
                    ROLE_NEXT -> {
                        alpha = if (o < 0f) 1f else 0f
                        renderEffect = null
                    }
                    ROLE_CURRENT -> {
                        alpha = 1f
                        renderEffect = if (o < 0f) {
                            currentCurl.effect((-o / step).coerceIn(0f, 1f), size.width, size.height, anchorY(), pageColor)
                        } else {
                            null
                        }
                    }
                    else -> {
                        alpha = if (o > 0f) 1f else 0f
                        renderEffect = if (o > 0f) {
                            prevCurl.effect((1f - o / step).coerceIn(0f, 1f), size.width, size.height, anchorY(), pageColor)
                        } else {
                            null
                        }
                    }
                }
            }.background(pageColor),
        ) { content(page) }
    }
}

/**
 * Apple Books' «Скольжение» overlay: the moving page rounds its right corners (~27 dp),
 * casts a soft horizontal right-edge shadow (~7 dp half-width), and dims the stationary
 * lower page proportionally to the covered fraction.
 */
@Composable
internal fun SlidePageLayers(
    roles: List<Pair<Page, Int>>,
    hasPrev: Boolean,
    step: Float,
    pageColor: Color,
    pageCorner: Dp,
    shift: () -> Float,
    content: @Composable (Page?) -> Unit,
) {
    val dark = pageColor.luminance() < 0.4f
    val dimMax = if (dark) 0.32f else 0.25f
    val movingShape = remember(pageCorner) { RoundedCornerShape(topEnd = pageCorner, bottomEnd = pageCorner) }
    val fadeInPx = with(LocalDensity.current) { 16.dp.toPx() }

    for ((page, role) in roles) key(page) {
        if (role == ROLE_CURRENT) {
            SlideEdgeShadow(
                pageCorner = pageCorner,
                dark = dark,
                rightEdgeX = { step + shift() },
                shadowAlpha = {
                    val o = shift()
                    if (o < 0f) {
                        ((-o / fadeInPx).coerceIn(0f, 1f)) * (((step + o) / (step * 0.15f)).coerceIn(0f, 1f))
                    } else 0f
                },
            )
        } else if (role == ROLE_PREV) {
            SlideEdgeShadow(
                pageCorner = pageCorner,
                dark = dark,
                rightEdgeX = { shift() },
                shadowAlpha = {
                    val o = shift()
                    if (o > 0f) {
                        ((o / (step * 0.15f)).coerceIn(0f, 1f)) * (((step - o) / fadeInPx).coerceIn(0f, 1f))
                    } else 0f
                },
            )
        }
        Box(
            Modifier.fillMaxSize().graphicsLayer {
                val o = shift()
                when (role) {
                    ROLE_NEXT -> {
                        translationX = 0f
                        alpha = if (o < 0f) 1f else 0f
                        clip = false
                    }
                    ROLE_CURRENT -> {
                        translationX = if (o < 0f) o else 0f
                        alpha = 1f
                        shape = movingShape
                        clip = o < 0f
                    }
                    else -> {
                        translationX = if (o > 0f) o - step else -step
                        alpha = if (o > 0f) 1f else 0f
                        shape = movingShape
                        clip = o > 0f
                    }
                }
            }.background(pageColor),
        ) { content(page) }
        if (role != ROLE_PREV) {
            Box(
                Modifier.fillMaxSize().graphicsLayer {
                    val o = shift()
                    alpha = when {
                        role == ROLE_NEXT && o < 0f -> dimMax * (1f + o / step).coerceIn(0f, 1f)
                        role == ROLE_CURRENT && o > 0f && hasPrev -> dimMax * (o / step).coerceIn(0f, 1f)
                        else -> 0f
                    }
                }.background(Color.Black),
            )
        }
    }
}

/**
 * Rounded right-edge cast shadow for «Скольжение» (plus a hairline rim on dark/OLED pages so
 * page edges stay legible on pure black). Brushes are cached once; frames only update `graphicsLayer`.
 */
@Composable
private fun SlideEdgeShadow(
    pageCorner: Dp,
    dark: Boolean,
    rightEdgeX: () -> Float,
    shadowAlpha: () -> Float,
) {
    val shadowWidth = 14.dp
    val cornerPx = with(LocalDensity.current) { pageCorner.toPx() }
    Spacer(
        Modifier
            .fillMaxHeight()
            .width(pageCorner + shadowWidth)
            .graphicsLayer {
                val a = shadowAlpha()
                val r = min(cornerPx, size.height * 0.5f).coerceAtLeast(0f)
                alpha = a
                translationX = if (a > 0f) rightEdgeX() - r else -size.width * 2f
            }
            .drawWithCache {
                val w = shadowWidth.toPx()
                val r = min(pageCorner.toPx(), size.height * 0.5f).coerceAtLeast(0f)
                val h = size.height
                val peak = if (dark) 0.44f else 0.16f
                val midBrush = Brush.horizontalGradient(
                    0.00f to Color.Black.copy(alpha = peak),
                    0.26f to Color.Black.copy(alpha = peak * 0.52f),
                    0.58f to Color.Black.copy(alpha = peak * 0.16f),
                    1.00f to Color.Transparent,
                    startX = r,
                    endX = r + w,
                )
                val outerR = r + w
                val inner = if (outerR > 0f) r / outerR else 0f
                val cornerStops = arrayOf(
                    0.00f to Color.Black.copy(alpha = peak),
                    inner to Color.Black.copy(alpha = peak),
                    (inner + (1f - inner) * 0.26f) to Color.Black.copy(alpha = peak * 0.52f),
                    (inner + (1f - inner) * 0.58f) to Color.Black.copy(alpha = peak * 0.16f),
                    1.00f to Color.Transparent,
                )
                val topBrush = if (r > 0.5f) Brush.radialGradient(*cornerStops, center = Offset(0f, r), radius = outerR) else null
                val botBrush = if (r > 0.5f) Brush.radialGradient(*cornerStops, center = Offset(0f, h - r), radius = outerR) else null
                val rimColor = Color.White.copy(alpha = 0.10f)
                val rimStroke = Stroke(width = 0.75.dp.toPx())
                onDrawBehind {
                    val straightH = (h - 2f * r).coerceAtLeast(0f)
                    if (straightH > 0f) {
                        drawRect(midBrush, topLeft = Offset(r, r), size = Size(w, straightH))
                    }
                    if (topBrush != null) {
                        clipRect(0f, 0f, outerR, r) { drawCircle(topBrush, radius = outerR, center = Offset(0f, r)) }
                    }
                    if (botBrush != null) {
                        clipRect(0f, h - r, outerR, h) { drawCircle(botBrush, radius = outerR, center = Offset(0f, h - r)) }
                    }
                    if (dark) {
                        val halfStroke = rimStroke.width * 0.5f
                        val rimR = r + halfStroke
                        if (straightH > 0f) {
                            drawLine(rimColor, Offset(rimR, r), Offset(rimR, h - r), strokeWidth = rimStroke.width)
                        }
                        if (r > 0.5f) {
                            val d = 2f * rimR
                            drawArc(rimColor, -90f, 90f, false, Offset(-rimR, r - rimR), Size(d, d), style = rimStroke)
                            drawArc(rimColor, 0f, 90f, false, Offset(-rimR, h - r - rimR), Size(d, d), style = rimStroke)
                        }
                    }
                }
            },
    )
}
