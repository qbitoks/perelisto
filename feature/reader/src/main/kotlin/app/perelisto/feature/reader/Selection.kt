package app.perelisto.feature.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.StickyNote2
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FindInPage
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.perelisto.core.designsystem.Perelisto
import app.perelisto.core.designsystem.PerelistoRadius
import app.perelisto.core.designsystem.PerelistoType
import app.perelisto.core.designsystem.ReaderPalette
import app.perelisto.core.designsystem.components.glass
import app.perelisto.core.layout.Page
import app.perelisto.core.layout.PageRenderer
import app.perelisto.core.layout.TextSpan
import kotlin.math.roundToInt

/** iOS tint of the selection handles (measured on #19). */
internal val SelectionBlue = Color(0xFF007AFF)

/** Selection fill: the tint at ≈20 % over the page (190/215/237 on a 237 grey page in #19). */
internal fun selectionFill(palette: ReaderPalette) = SelectionBlue.copy(alpha = if (palette.isDark) 0.35f else 0.2f)

/** What the selection menu can do; [canRemove] when the selection touches saved highlights («Убрать», #76). */
internal class SelectionActions(
    val canRemove: Boolean,
    val onHighlight: () -> Unit,
    val onRemove: () -> Unit,
    val onNote: () -> Unit,
    val onSpeak: () -> Unit,
    val onLookup: (() -> Unit)?,
    val onFind: () -> Unit,
    val onCopy: () -> Unit,
    val onShare: () -> Unit,
)

/**
 * Handles and the edit menu over a selection (white spot 2, #19–#20). The blue fill itself is
 * drawn with the page. Handles drag the boundaries within the page; the capsule
 * «Выделить │ Добавить заметку │ ›» sits under the selection and › opens the full menu.
 *
 * @param origin top-left of the page's content box in this layer's coordinates.
 * @param limit lowest y the menu may reach before it moves above the selection.
 */
@Composable
internal fun SelectionLayer(
    page: Page,
    selection: TextSpan,
    origin: Offset,
    topLimit: Float,
    limit: Float,
    palette: ReaderPalette,
    actions: SelectionActions,
    onChange: (TextSpan) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val start = PageRenderer.caret(page, selection.start, atEnd = false) ?: return
    val end = PageRenderer.caret(page, selection.end, atEnd = true) ?: return
    val latest by rememberUpdatedState(selection)
    var expanded by remember(selection.start, selection.end) { mutableStateOf(false) }

    Box(modifier) {
        Handle(
            x = origin.x + start.left, top = origin.y + start.top, bottom = origin.y + start.bottom, knobOnTop = true,
        ) { point ->
            val p = PageRenderer.positionNear(page, point.x - origin.x, point.y - origin.y) ?: return@Handle
            if (p < latest.end) onChange(TextSpan(p, latest.end))
        }
        Handle(
            x = origin.x + end.left, top = origin.y + end.top, bottom = origin.y + end.bottom, knobOnTop = false,
        ) { point ->
            val p = PageRenderer.positionNear(page, point.x - origin.x, point.y - origin.y) ?: return@Handle
            if (p > latest.start) onChange(TextSpan(latest.start, p))
        }

        // Under the selection when there is room, otherwise above it.
        var menuSize by remember { mutableStateOf(IntSize.Zero) }
        val gap = with(density) { 14.dp.toPx() }
        val below = origin.y + end.bottom + gap
        Box(
            Modifier
                .fillMaxWidth()
                .offset {
                    val raw = if (below + menuSize.height <= limit) below else origin.y + start.top - gap - menuSize.height
                    val maxY = (limit - menuSize.height).coerceAtLeast(topLimit)
                    IntOffset(0, raw.coerceIn(topLimit, maxY).roundToInt())
                }
                .onSizeChanged { menuSize = it },
            contentAlignment = Alignment.TopCenter,
        ) {
            if (expanded) SelectionMenu(palette, actions, Modifier.align(Alignment.TopEnd).padding(end = 22.dp))
            else SelectionCapsule(palette, actions) { expanded = true }
        }
    }
}

@Composable
private fun Handle(x: Float, top: Float, bottom: Float, knobOnTop: Boolean, onDrag: (Offset) -> Unit) {
    val density = LocalDensity.current
    val knob = with(density) { 14.dp.toPx() }
    val stem = with(density) { 2.dp.toPx() }
    val touch = with(density) { 44.dp.toPx() }
    val latestDrag by rememberUpdatedState(onDrag)
    val anchor = Offset(x, if (knobOnTop) top else bottom)
    val latestAnchor by rememberUpdatedState(anchor)
    // Stem across the line, knob on top for the start and at the bottom for the end.
    Box(
        Modifier
            .offset { IntOffset((x - stem / 2).roundToInt(), top.roundToInt()) }
            .size(with(density) { stem.toDp() }, with(density) { (bottom - top).toDp() })
            .background(SelectionBlue),
    )
    val knobY = if (knobOnTop) top - knob + 1 else bottom - 1
    Box(
        Modifier
            .offset { IntOffset((x - knob / 2).roundToInt(), knobY.roundToInt()) }
            .size(with(density) { knob.toDp() })
            .background(SelectionBlue, CircleShape),
    )
    // Generous invisible touch target around the knob.
    Box(
        Modifier
            .offset { IntOffset((x - touch / 2).roundToInt(), (knobY + knob / 2 - touch / 2).roundToInt()) }
            .size(with(density) { touch.toDp() })
            .pointerInput(Unit) {
                var point = Offset.Zero
                detectDragGestures(
                    onDragStart = { point = latestAnchor + Offset(0f, if (knobOnTop) knob else -knob) },
                    onDrag = { change, amount ->
                        change.consume()
                        point += amount
                        latestDrag(point)
                    },
                )
            },
    )
}

@Composable
private fun SelectionCapsule(palette: ReaderPalette, actions: SelectionActions, onMore: () -> Unit) {
    val label = Perelisto.colors.label
    Row(
        Modifier
            .height(IntrinsicSize.Min)
            .heightIn(min = 44.dp)
            .glass(CircleShape, tint = palette.menuCapsule().copy(alpha = 0.86f), elevation = 10.dp)
            .padding(start = 6.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CapsuleItem(stringResource(R.string.selection_highlight), label, actions.onHighlight)
        CapsuleDivider(label)
        CapsuleItem(stringResource(R.string.selection_add_note), label, actions.onNote)
        Box(
            Modifier
                .padding(start = 4.dp)
                .size(34.dp)
                .clip(CircleShape)
                .background(label.copy(alpha = 0.08f))
                .clickable(onClick = onMore),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, stringResource(R.string.selection_more), tint = label, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun CapsuleItem(text: String, color: Color, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxHeight().clip(CircleShape).clickable(onClick = onClick).padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = PerelistoType.subheadline, color = color, maxLines = 1)
    }
}

@Composable
private fun CapsuleDivider(color: Color) {
    Box(Modifier.width(0.5.dp).height(22.dp).background(color.copy(alpha = 0.2f)))
}

/** The full menu behind › (#20). «Перевести» and «Искать» are left out (decision A). */
@Composable
private fun SelectionMenu(palette: ReaderPalette, actions: SelectionActions, modifier: Modifier) {
    val label = Perelisto.colors.label
    Column(
        modifier
            .width(250.dp)
            .glass(RoundedCornerShape(PerelistoRadius.Overlay), tint = palette.menuCapsule().copy(alpha = 0.90f), elevation = 14.dp)
            .padding(vertical = 6.dp),
    ) {
        MenuRow(Icons.Outlined.Edit, stringResource(R.string.selection_highlight), actions.onHighlight, tint = label)
        MenuRow(Icons.AutoMirrored.Outlined.StickyNote2, stringResource(R.string.selection_add_note), actions.onNote, tint = label)
        if (actions.canRemove) {
            MenuRow(Icons.Outlined.RemoveCircleOutline, stringResource(R.string.selection_remove), actions.onRemove, tint = Perelisto.colors.destructive)
        }
        MenuDivider(label)
        MenuRow(Icons.Outlined.Headphones, stringResource(R.string.selection_read_aloud), actions.onSpeak, tint = label)
        actions.onLookup?.let { lookup ->
            MenuRow(Icons.Outlined.Translate, stringResource(R.string.selection_lookup), lookup, tint = label)
        }
        MenuRow(Icons.Outlined.FindInPage, stringResource(R.string.selection_find), actions.onFind, tint = label)
        MenuRow(Icons.Outlined.ContentCopy, stringResource(R.string.selection_copy), actions.onCopy, tint = label)
        MenuDivider(label)
        MenuRow(Icons.Outlined.IosShare, stringResource(R.string.selection_share), actions.onShare, tint = label)
    }
}

@Composable
private fun MenuRow(icon: ImageVector, text: String, onClick: () -> Unit, tint: Color) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 46.dp).clickable(onClick = onClick).padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
        Text(text, style = PerelistoType.body, color = tint)
    }
}

@Composable
private fun MenuDivider(color: Color) {
    HorizontalDivider(color = Perelisto.colors.separator, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp))
}

/** Shares a passage as Apple does: the quote, then where it comes from. */
internal fun passageForSharing(text: String, title: String, author: String?): String =
    buildString {
        append('«').append(text).append('»')
        append("\n\n").append(title)
        if (!author.isNullOrBlank()) append(", ").append(author)
    }
