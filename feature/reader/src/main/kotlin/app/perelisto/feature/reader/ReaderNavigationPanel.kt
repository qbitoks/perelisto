package app.perelisto.feature.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.window.Popup
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarViewDay
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.perelisto.core.data.settings.PageTurn
import app.perelisto.core.data.settings.ReaderSettings
import app.perelisto.core.designsystem.Perelisto
import app.perelisto.core.designsystem.PerelistoType
import app.perelisto.core.designsystem.ReaderPalette
import app.perelisto.core.designsystem.components.AdaptiveWidth
import app.perelisto.core.designsystem.components.centeredMaxWidth
import app.perelisto.core.designsystem.components.glass
import app.perelisto.core.designsystem.components.horizontalSafePadding

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ReaderNavigationPanel(
    vm: ReaderViewModel, settings: ReaderSettings, palette: ReaderPalette, controls: ReaderControls,
    fragments: Int, bottomInset: Dp, compact: Boolean, maxHeight: Dp,
) {
    val state = vm.state
    // This draft is local to the visible panel; only release records one navigation jump.
    var draft by remember { mutableStateOf<Float?>(null) }
    LaunchedEffect(state.layoutGeneration, state.progress, controls.chromeVisible) { draft = null }
    val progress = draft ?: state.progress
    val preview = draft?.let(vm::previewProgress)
    val percent = stringResource(R.string.reader_book_percent, (progress * 100).toInt())
    val haptic = LocalHapticFeedback.current
    val guideAvailable = settings.pageTurn != PageTurn.Scroll
    val c = Perelisto.colors
    val speech by vm.speechState.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxWidth().heightIn(max = maxHeight).glass(RectangleShape, tint = c.surface.copy(alpha = 0.88f))
        .readerPanelInput().padding(bottom = bottomInset)) {
        HorizontalDivider(color = c.separator, thickness = 0.5.dp)
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState(), overscrollEffect = null)
            .horizontalSafePadding().centeredMaxWidth(AdaptiveWidth.ReaderChrome).padding(horizontal = 16.dp)) {
            Row(Modifier.padding(top = 8.dp).fillMaxWidth().heightIn(min = 48.dp).clip(CircleShape)
                .clickable(role = Role.Button) { controls.sheet = ReaderSheet.Contents }
                .padding(horizontal = 16.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.AutoMirrored.Outlined.List, stringResource(R.string.reader_contents), tint = c.label, modifier = Modifier.size(24.dp))
                Text(if (draft != null) preview?.chapter ?: stringResource(R.string.reader_untitled)
                    else state.chapterTitle ?: stringResource(R.string.reader_contents),
                    style = PerelistoType.headline, color = c.label, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                if (draft != null) {
                    Text(preview?.page?.let { stringResource(R.string.reader_scrub_page, it) } ?: stringResource(R.string.reader_scrub_loading),
                        style = PerelistoType.footnote, color = c.secondaryLabel)
                } else state.pagesLeftInChapter?.takeIf { state.page != null }?.let { remaining ->
                    Text(if (remaining == 0) stringResource(R.string.reader_chapter_end)
                        else androidx.compose.ui.res.pluralStringResource(R.plurals.footer_left_in_chapter, remaining, remaining),
                        style = PerelistoType.footnote, color = c.secondaryLabel, maxLines = 2,
                        modifier = Modifier.widthIn(max = 110.dp), textAlign = TextAlign.End)
                }
            }
            val progressDescription = stringResource(R.string.reader_progress)
            ReaderProgressSlider(progress, palette = palette, onValueChange = { draft = it },
                onValueChangeFinished = {
                    val target = draft
                    draft = null
                    if (target != null) vm.goToProgress(target)
                }, onValueChangeCancelled = { draft = null }, enabled = state.page != null && vm.book?.totalChars != 0L,
                contentDescription = progressDescription, modifier = Modifier.padding(horizontal = 8.dp))
            ReaderHistoryProgress(vm, percent, Modifier.padding(horizontal = 8.dp), onPosition = { controls.sheet = ReaderSheet.Position })
        }
        Row(Modifier.horizontalSafePadding().centeredMaxWidth(AdaptiveWidth.ReaderChrome)
            .padding(horizontal = 24.dp).padding(top = if (compact) 0.dp else 4.dp, bottom = if (compact) 0.dp else 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween) {
                NavigationAction(Icons.Outlined.EditNote, stringResource(R.string.reader_fragments),
                    badge = fragments, modifier = Modifier.weight(1f)) { controls.sheet = ReaderSheet.Bookmarks }
                NavigationAction(if (state.bookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                    stringResource(if (state.bookmarked) R.string.reader_remove_bookmark else R.string.reader_bookmark),
                    active = state.bookmarked, activeTint = c.bookmark, modifier = Modifier.weight(1f)) {
                    haptic.performHapticFeedback(if (state.bookmarked) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn)
                    vm.toggleBookmark()
                }
                NavigationAction(Icons.Outlined.TextFields, stringResource(R.string.reader_themes), modifier = Modifier.weight(1f)) {
                    controls.sheet = ReaderSheet.Themes
                }
                NavigationAction(Icons.Outlined.CalendarViewDay, stringResource(R.string.reader_guide_line),
                    active = settings.guideLine && guideAvailable, enabled = guideAvailable, modifier = Modifier.weight(1f)) {
                    vm.setGuideLine(!settings.guideLine)
                }
                val speaking = speech.bookId == vm.bookId
                NavigationAction(if (controls.speechPlayer || speaking) Icons.Rounded.Headphones else Icons.Outlined.Headphones, stringResource(R.string.speech_listen),
                    active = controls.speechPlayer || speaking, enabled = state.page != null, modifier = Modifier.weight(1f)) {
                    // Opens the player; the second tap stops reading and closes it.
                    if (controls.speechPlayer || speaking) {
                        if (speaking) vm.stopSpeech()
                        controls.speechPlayer = false
                    } else controls.speechPlayer = true
                }
                NavigationAction(Icons.Outlined.Search, stringResource(R.string.reader_search), modifier = Modifier.weight(1f)) {
                    controls.sheet = ReaderSheet.Search
                }
            }
    }
}

@Composable
private fun NavigationAction(
    icon: ImageVector, description: String, modifier: Modifier,
    active: Boolean = false, enabled: Boolean = true, activeTint: Color? = null, badge: Int = 0, onClick: () -> Unit,
) {
    val c = Perelisto.colors
    val label = if (badge > 0) "$description, $badge" else description
    Box(modifier.heightIn(min = 52.dp).clip(CircleShape)
        .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
        .semantics {
            if (activeTint != null || icon == Icons.Outlined.CalendarViewDay || icon == Icons.Rounded.Headphones || icon == Icons.Outlined.Headphones) selected = active
        }, contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(if (active) c.label.copy(alpha = if (c.isDark) 0.14f else 0.09f) else Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            Box {
                Icon(icon, label, tint = if (!enabled) c.secondaryLabel.copy(alpha = 0.45f) else if (active) activeTint ?: c.label else c.label,
                    modifier = Modifier.size(26.dp))
                if (badge > 0) {
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 3.dp, y = (-2).dp)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(c.label),
                    )
                }
            }
        }
    }
}
