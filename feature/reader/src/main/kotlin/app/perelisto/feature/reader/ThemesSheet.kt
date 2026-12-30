package app.perelisto.feature.reader

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.perelisto.core.data.settings.BookOverrides
import app.perelisto.core.designsystem.*
import app.perelisto.core.designsystem.components.*

/** Semantic tabs of the reading settings sheet, in panel order. */
internal enum class SettingsTab(val labelRes: Int, val overrideKeys: List<String>) {
    Theme(R.string.settings_tab_theme, BookOverrides.THEME_TAB_KEYS),
    Text(R.string.settings_tab_text, BookOverrides.TEXT_TAB_KEYS),
    Page(R.string.settings_tab_page, BookOverrides.PAGE_TAB_KEYS),
    Reading(R.string.settings_tab_reading, BookOverrides.READING_TAB_KEYS),
}

/** Window brightness controls; only the reader has a window to brighten. */
internal class SheetBrightness(val value: Float, val onChange: (Float) -> Unit)
internal class SheetRotation(val locked: Boolean, val onChange: (Boolean) -> Unit)

/** A switch the sheet shows but [SettingsEditor] doesn't own (shared by all books, saved at once). */
internal class SheetToggle(val on: Boolean, val onChange: (Boolean) -> Unit)

/** «Темы и настройки» in a book: the book's own settings or the shared ones, chosen under the title. */
@Composable
internal fun ThemesSheet(vm: ReaderViewModel, brightness: SheetBrightness, rotation: SheetRotation, onDismiss: () -> Unit) {
    val shared by vm.sharedSettings.collectAsStateWithLifecycle()
    val effective by vm.settings.collectAsStateWithLifecycle()
    val own by vm.ownSettings.collectAsStateWithLifecycle()
    val volumeKeys by vm.volumeKeys.collectAsStateWithLifecycle()
    val edgeBrightness by vm.edgeBrightness.collectAsStateWithLifecycle()
    // A book with its own settings opens on them; otherwise edits go to all books.
    var bookScope by rememberSaveable { mutableStateOf(!vm.ownSettings.value.isEmpty) }
    val editor = rememberSettingsEditor(if (bookScope) effective else shared, own, bookScope,
        save = { change -> vm.saveSettings(bookScope, change).join() })
    ReadingSettingsSheet(
        editor = editor,
        title = stringResource(R.string.themes_title),
        subtitle = {
            SettingsScopeButton(bookScope, own, onScope = { bookScope = it },
                onShare = { vm.shareOwnSettings(); bookScope = false },
                onReset = { vm.resetOwnSettings(); bookScope = false })
        },
        preview = samplePreviewSource(),
        brightness = brightness,
        rotation = rotation,
        volumeKeys = SheetToggle(volumeKeys, vm::setVolumeKeys),
        edgeBrightness = SheetToggle(edgeBrightness, vm::setEdgeBrightness),
        onDismiss = onDismiss,
    )
}

/** One sheet owns navigation; changing sections never opens a second modal. */
@Composable
internal fun ReadingSettingsSheet(
    editor: SettingsEditor,
    title: String,
    subtitle: @Composable () -> Unit,
    preview: PreviewSource,
    brightness: SheetBrightness?,
    onDismiss: () -> Unit,
    rotation: SheetRotation? = null,
    volumeKeys: SheetToggle? = null,
    edgeBrightness: SheetToggle? = null,
) {
    var section by rememberSaveable { mutableIntStateOf(0) }
    var previewGuide by remember { mutableStateOf(false) }
    val tabStates = rememberSaveableStateHolder()
    val tabs = SettingsTab.entries
    val scrollStates = List(tabs.size) { rememberScrollState() }
    val tabDots = tabs.map { editor.isOwn(it.overrideKeys) }
    val c = Perelisto.colors
    val settings = editor.settings
    LaunchedEffect(section, settings.pageTurn) { previewGuide = false }
    val palette = animatedPalette(readerPalette(settings))
    val config = LocalConfiguration.current
    val wideSheet = config.screenWidthDp > config.screenHeightDp && config.screenWidthDp >= AdaptiveMath.SHELF_TWO_COLUMN_DP
    PerelistoSheet(onDismiss = onDismiss, containerColor = c.groupedBackground, contentColor = c.label, wide = wideSheet) {
        if (brightness != null) {
            val window = (LocalView.current.parent as? DialogWindowProvider)?.window
            DisposableEffect(window, brightness.value) {
                window?.let { it.attributes = it.attributes.apply { screenBrightness = if (brightness.value < 0) -1f else brightness.value.coerceIn(0.02f, 1f) } }
                onDispose { }
            }
        }
        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            Box(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 8.dp)) {
                Column(Modifier.align(Alignment.Center).padding(horizontal = 52.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(title, style = PerelistoType.headline, color = c.label, maxLines = 1, textAlign = TextAlign.Center)
                    subtitle()
                }
                CircleButton(Icons.Rounded.Close, stringResource(R.string.reader_close), onDismiss, Modifier.align(Alignment.CenterEnd))
            }
            BoxWithConstraints(Modifier.weight(1f)) {
                val wide = maxWidth > maxHeight
                val previewHeight = (maxHeight * 0.32f).coerceIn(100.dp, 240.dp)
                val active = section.coerceIn(0, tabs.lastIndex)
                val showGuide = settings.guideLine || previewGuide
                @Composable fun Editor(modifier: Modifier) {
                    Column(modifier) {
                        SettingsTabs(active, tabDots) { section = it }
                        Column(Modifier.weight(1f).verticalScroll(scrollStates[active], overscrollEffect = null).padding(bottom = 24.dp)) {
                            tabStates.SaveableStateProvider(active) {
                                when (tabs[active]) {
                                    SettingsTab.Theme -> ThemeSettingsTab(editor, brightness)
                                    SettingsTab.Text -> TextSettingsTab(editor)
                                    SettingsTab.Page -> PageSettingsTab(editor, preview)
                                    SettingsTab.Reading -> ReadingSettingsTab(editor, rotation, volumeKeys, edgeBrightness) {
                                        previewGuide = true
                                    }
                                }
                            }
                        }
                    }
                }
                if (wide) {
                    Row(Modifier.fillMaxSize()) {
                        PageSettingsPreview(preview, settings, palette, Modifier.weight(0.44f).fillMaxHeight().padding(bottom = 16.dp), showGuide)
                        Editor(Modifier.weight(0.56f).fillMaxHeight())
                    }
                } else {
                    Column(Modifier.fillMaxSize()) {
                        PageSettingsPreview(preview, settings, palette, Modifier.fillMaxWidth().height(previewHeight), showGuide)
                        Editor(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsTabs(selected: Int, dots: List<Boolean>, onSelect: (Int) -> Unit) {
    val c = Perelisto.colors
    val labels = SettingsTab.entries.map { stringResource(it.labelRes) }
    val ownLabel = stringResource(R.string.settings_own_mark)
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val style = PerelistoType.subheadline.copy(fontWeight = FontWeight.SemiBold)
    val widths = labels.mapIndexed { i, label ->
        with(density) { measurer.measure(label, style).size.width.toDp() } + 16.dp + if (dots.getOrElse(i) { false }) 9.dp else 0.dp
    }
    val scroll = rememberScrollState()
    BoxWithConstraints(Modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth()
        .clip(CircleShape).background(c.fill).padding(3.dp)) {
        val fits = widths.sumOf { it.value.toDouble() } <= maxWidth.value
        val raised = if (c.isDark) c.selectedRow else c.card
        LaunchedEffect(selected, fits) {
            if (!fits) scroll.animateScrollTo(with(density) { widths.take(selected).sumOf { it.toPx().toDouble() }.toInt() })
        }
        @Composable fun TabLabel(label: String, isSelected: Boolean, hasDot: Boolean) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(label, style = PerelistoType.subheadline,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = c.label, textAlign = TextAlign.Center, maxLines = 1)
                if (hasDot) Box(Modifier.size(5.dp).clip(CircleShape).background(c.accent))
            }
        }
        if (fits && widths.isNotEmpty() && selected in widths.indices) {
            val totalWeight = widths.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(1f)
            val startFraction = widths.take(selected).sumOf { it.value.toDouble() }.toFloat() / totalWeight
            val widthFraction = widths[selected].value / totalWeight
            val pillOffset by animateDpAsState(maxWidth * startFraction, spring(dampingRatio = 0.85f, stiffness = 550f), label = "tabOffset")
            val pillWidth by animateDpAsState(maxWidth * widthFraction, spring(dampingRatio = 0.85f, stiffness = 550f), label = "tabWidth")
            Box(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                Box(
                    Modifier
                        .offset(x = pillOffset)
                        .width(pillWidth)
                        .fillMaxHeight()
                        .shadow(2.dp, CircleShape)
                        .clip(CircleShape)
                        .background(raised),
                )
                Row(Modifier.fillMaxWidth().selectableGroup()) {
                    labels.forEachIndexed { i, label ->
                        val hasDot = dots.getOrElse(i) { false }
                        Box(Modifier.weight(widths[i].value)
                            .clip(CircleShape)
                            .selectable(i == selected, role = Role.Tab) { onSelect(i) }
                            .semantics { if (hasDot) stateDescription = ownLabel }
                            .heightIn(min = 30.dp).padding(horizontal = 4.dp, vertical = 4.dp), contentAlignment = Alignment.Center) {
                            TabLabel(label, i == selected, hasDot)
                        }
                    }
                }
            }
        } else {
            Row(Modifier.horizontalScroll(scroll).selectableGroup()) {
                labels.forEachIndexed { i, label ->
                    val hasDot = dots.getOrElse(i) { false }
                    Box(Modifier.width(widths[i])
                        .then(if (i == selected) Modifier.shadow(2.dp, CircleShape) else Modifier)
                        .clip(CircleShape)
                        .then(if (i == selected) Modifier.background(raised) else Modifier)
                        .selectable(i == selected, role = Role.Tab) { onSelect(i) }
                        .semantics { if (hasDot) stateDescription = ownLabel }
                        .heightIn(min = 30.dp).padding(horizontal = 4.dp, vertical = 4.dp), contentAlignment = Alignment.Center) {
                        TabLabel(label, i == selected, hasDot)
                    }
                }
            }
        }
    }
}

/** Theme switches cross-fade the preview instead of snapping. */
@Composable
private fun animatedPalette(target: ReaderPalette): ReaderPalette {
    @Composable fun Color.animated() = animateColorAsState(this, tween(220), label = "palette").value
    return target.copy(background = target.background.animated(), text = target.text.animated(),
        secondary = target.secondary.animated(), chrome = target.chrome.animated())
}
