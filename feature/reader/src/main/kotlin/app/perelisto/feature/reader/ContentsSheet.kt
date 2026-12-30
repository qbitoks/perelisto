package app.perelisto.feature.reader

import android.content.Intent
import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.RemoveCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.perelisto.core.designsystem.BookCover
import app.perelisto.core.designsystem.Perelisto
import app.perelisto.core.designsystem.PerelistoRadius
import app.perelisto.core.designsystem.PerelistoType
import app.perelisto.core.designsystem.ReaderPalette
import app.perelisto.core.designsystem.labelColor
import app.perelisto.core.designsystem.UiSans
import app.perelisto.core.designsystem.components.CircleButton
import app.perelisto.core.designsystem.components.CircleButtonStyle
import app.perelisto.core.designsystem.components.PerelistoSheet
import app.perelisto.core.designsystem.components.SegmentedControl
import app.perelisto.core.designsystem.components.SheetHeader
import app.perelisto.core.model.Position
import java.text.DateFormat
import java.util.Date
import androidx.compose.ui.text.font.FontFamily
import app.perelisto.core.data.db.HighlightEntity
import app.perelisto.core.designsystem.selectedRowColor
import app.perelisto.core.designsystem.sheetColor

internal fun ReaderPalette.sheet(): Color = sheetColor()
private fun ReaderPalette.selectedRow(): Color = selectedRowColor()
private fun ReaderPalette.rule(): Color = secondary.copy(alpha = 0.25f)

/**
 * Contents (guideline § 6.4): a header with the cover, title and «Страница X из Y»; chapters
 * named as in the book with their page numbers; the current chapter on a highlight.
 */
@Composable
internal fun ContentsSheet(vm: ReaderViewModel, palette: ReaderPalette, onDismiss: () -> Unit) {
    val state = vm.state
    PerelistoSheet(onDismiss = onDismiss, containerColor = palette.sheet()) {
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp, top = 18.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            BookCover(state.title, null, vm.coverFile, Modifier.width(46.dp), elevation = 3.dp, titleSize = 6.sp)
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text(state.title, style = PerelistoType.bookTitle, color = Perelisto.colors.label, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (state.globalPage != null && state.totalPages != null) {
                    Text(
                        buildAnnotatedString {
                            withStyle(SpanStyle(color = Perelisto.colors.secondaryLabel)) { append(stringResource(R.string.reader_page_word) + " ") }
                            append(stringResource(R.string.reader_page_of, state.globalPage, state.totalPages))
                        },
                        color = Perelisto.colors.label.copy(alpha = 0.85f), fontFamily = UiSans, fontSize = 15.sp,
                    )
                }
            }
            CircleButton(Icons.Outlined.Close, stringResource(R.string.reader_close), onDismiss)
        }
        HorizontalDivider(color = palette.rule(), thickness = 0.5.dp)
        val rows = vm.tocRows
        val currentIndex = state.currentTocIndex
        val listState = rememberLazyListState(initialFirstVisibleItemIndex = ((currentIndex ?: 0) - 3).coerceAtLeast(0))
        val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        LazyColumn(state = listState, modifier = Modifier.fillMaxHeight(), contentPadding = PaddingValues(bottom = navBottom + 16.dp)) {
            items(rows.size) { i ->
                val row = rows[i]
                val selected = i == currentIndex
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 7.dp)
                        .clip(RoundedCornerShape(PerelistoRadius.Small))
                        .background(if (selected) palette.selectedRow() else Color.Transparent)
                        .clickable {
                            vm.goTo(row.entry.position)
                            onDismiss()
                        }
                        .heightIn(min = 52.dp)
                        .padding(start = 17.dp + (row.depth.coerceAtMost(3) * 16).dp, end = 17.dp, top = 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        row.entry.title,
                        color = palette.labelColor().copy(alpha = 0.85f),
                        fontFamily = UiSans,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    vm.pageNumberOf(row.entry.position)?.let {
                        Text(it.toString(), color = Perelisto.colors.secondaryLabel, fontFamily = UiSans, fontSize = 15.sp, modifier = Modifier.padding(start = 12.dp))
                    }
                }
                if (!selected && i + 1 != currentIndex) {
                    HorizontalDivider(color = palette.rule(), thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 24.dp))
                }
            }
        }
    }
}

/**
 * «Закладки и фрагменты» (white spot 4): segmented «Закладки / Выделенное»; a bookmark row has
 * the chapter title, the date and the page. The left button switches to removing items.
 */
@Composable
internal fun FragmentsSheet(vm: ReaderViewModel, palette: ReaderPalette, bookFont: FontFamily, onDismiss: () -> Unit) {
    val bookmarks by vm.bookmarks.collectAsStateWithLifecycle()
    val highlights by vm.highlights.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var editing by remember { mutableStateOf(false) }
    val hasAny = bookmarks.isNotEmpty() || highlights.isNotEmpty()
    val bookmarksLabel = stringResource(R.string.reader_bookmarks)
    val highlightsLabel = stringResource(R.string.reader_highlights)
    val untitledLabel = stringResource(R.string.reader_untitled)
    val exportTitle = stringResource(R.string.reader_export_notes)
    PerelistoSheet(onDismiss = onDismiss, containerColor = palette.sheet()) {
        SheetHeader(
            title = vm.state.title,
            leading = {
                CircleButton(
                    icon = if (editing) Icons.Rounded.Check else Icons.Outlined.Checklist,
                    contentDescription = stringResource(if (editing) R.string.themes_done else R.string.reader_edit),
                    onClick = { editing = !editing },
                    style = if (editing) CircleButtonStyle.Confirm else CircleButtonStyle.Glass,
                )
            },
            trailing = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (hasAny && !editing) {
                        CircleButton(
                            icon = Icons.Outlined.IosShare,
                            contentDescription = exportTitle,
                            onClick = {
                                val md = formatAnnotationsMarkdown(
                                    title = vm.state.title,
                                    author = vm.book?.metadata?.authors?.joinToString(", "),
                                    bookmarks = bookmarks,
                                    highlights = highlights,
                                    pageOf = vm::pageNumberOf,
                                    labels = ExportLabels(
                                        bookmarksTitle = bookmarksLabel,
                                        highlightsTitle = highlightsLabel,
                                        untitled = untitledLabel,
                                        pageLabel = { n -> context.getString(R.string.reader_export_page, n) },
                                    ),
                                )
                                val send = Intent(Intent.ACTION_SEND)
                                    .setType("text/plain")
                                    .putExtra(Intent.EXTRA_SUBJECT, vm.state.title)
                                    .putExtra(Intent.EXTRA_TEXT, md)
                                runCatching { context.startActivity(Intent.createChooser(send, exportTitle)) }
                            },
                        )
                    }
                    CircleButton(Icons.Outlined.Close, stringResource(R.string.reader_close), onDismiss)
                }
            },
        )
        Box(Modifier.padding(horizontal = 20.dp)) {
            SegmentedControl(
                listOf(stringResource(R.string.reader_bookmarks), stringResource(R.string.reader_highlights)),
                selected = tab,
                onSelect = { tab = it },
            )
        }
        Spacer(Modifier.height(8.dp))
        val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        if (tab == 1 && highlights.isNotEmpty()) {
            LazyColumn(Modifier.fillMaxHeight(), contentPadding = PaddingValues(bottom = navBottom + 16.dp)) {
                items(highlights, key = { it.id }) { h ->
                    HighlightRow(vm, h, palette, bookFont, editing, onOpen = {
                        vm.spanOf(h)?.let { vm.goTo(it.start) }
                        onDismiss()
                    })
                    HorizontalDivider(color = palette.rule(), thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 24.dp))
                }
            }
            return@PerelistoSheet
        }
        if (tab == 1 || bookmarks.isEmpty()) {
            Text(
                stringResource(if (tab == 1) R.string.reader_no_highlights else R.string.reader_no_bookmarks),
                style = PerelistoType.body,
                color = Perelisto.colors.secondaryLabel,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 60.dp).padding(horizontal = 32.dp),
            )
            Spacer(Modifier.fillMaxHeight())
            return@PerelistoSheet
        }
        LazyColumn(Modifier.fillMaxHeight(), contentPadding = PaddingValues(bottom = navBottom + 16.dp)) {
            items(bookmarks, key = { it.id }) { bm ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !editing) {
                            Position.decode(bm.position)?.let { vm.goTo(it) }
                            onDismiss()
                        }
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (editing) {
                        Icon(
                            Icons.Rounded.RemoveCircle, stringResource(R.string.reader_delete), tint = Perelisto.colors.destructive,
                            modifier = Modifier.padding(end = 14.dp).size(24.dp).clip(RoundedCornerShape(12.dp)).clickable { vm.deleteBookmark(bm.id) },
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        Text(bm.chapterTitle ?: stringResource(R.string.reader_untitled), style = PerelistoType.body, color = Perelisto.colors.label, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(relativeDate(bm.createdAt), style = PerelistoType.subheadline, color = Perelisto.colors.secondaryLabel)
                    }
                    Position.decode(bm.position)?.let(vm::pageNumberOf)?.let {
                        Text(it.toString(), style = PerelistoType.body, color = Perelisto.colors.secondaryLabel, modifier = Modifier.padding(start = 12.dp))
                    }
                }
                HorizontalDivider(color = palette.rule(), thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 24.dp))
            }
        }
    }
}

/** «Выделенное» row (#27): the passage in the book's font with the highlight on yellow, the note, the date. */
@Composable
private fun HighlightRow(
    vm: ReaderViewModel,
    h: HighlightEntity,
    palette: ReaderPalette,
    bookFont: FontFamily,
    editing: Boolean,
    onOpen: () -> Unit,
) {
    val span = vm.spanOf(h)
    val (before, after) = remember(h.id) { span?.let(vm::contextOf) ?: ("" to "") }
    val passage = buildAnnotatedString {
        append(before)
        val color = HighlightColor.of(h.color)
        val style = if (color == HighlightColor.Underline) {
            SpanStyle(textDecoration = TextDecoration.Underline, color = color.base)
        } else {
            SpanStyle(background = color.dot.copy(alpha = if (palette.isDark) 0.5f else 0.85f))
        }
        withStyle(style) { append(h.text) }
        append(after)
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = !editing, onClick = onOpen)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top,
    ) {
        if (editing) {
            Icon(
                Icons.Rounded.RemoveCircle, stringResource(R.string.reader_delete), tint = Perelisto.colors.destructive,
                modifier = Modifier.padding(end = 14.dp, top = 2.dp).size(24.dp).clip(RoundedCornerShape(12.dp)).clickable { vm.deleteHighlight(h.id) },
            )
        }
        Column(Modifier.weight(1f)) {
            Text(passage, color = Perelisto.colors.label, fontFamily = bookFont, fontSize = 17.sp, lineHeight = 24.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            h.note?.let {
                Text(it, style = PerelistoType.subheadline, color = Perelisto.colors.label, maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 6.dp))
            }
            Text(relativeDate(h.createdAt), style = PerelistoType.subheadline, color = Perelisto.colors.secondaryLabel, modifier = Modifier.padding(top = 8.dp))
        }
        span?.start?.let(vm::pageNumberOf)?.let {
            Text(it.toString(), style = PerelistoType.body, color = Perelisto.colors.secondaryLabel, modifier = Modifier.padding(start = 12.dp))
        }
    }
}

@Composable
private fun relativeDate(time: Long): String = when {
    DateUtils.isToday(time) -> stringResource(R.string.reader_today)
    DateUtils.isToday(time + DateUtils.DAY_IN_MILLIS) -> stringResource(R.string.reader_yesterday)
    else -> DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(time))
}
