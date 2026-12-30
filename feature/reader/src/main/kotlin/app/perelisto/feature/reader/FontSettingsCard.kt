package app.perelisto.feature.reader

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.perelisto.core.data.settings.TextSet
import app.perelisto.core.designsystem.CustomFontItem
import app.perelisto.core.designsystem.CustomFonts
import app.perelisto.core.designsystem.Perelisto
import app.perelisto.core.designsystem.PerelistoType
import app.perelisto.core.designsystem.ReaderFont
import app.perelisto.core.designsystem.components.GroupedCard
import app.perelisto.core.designsystem.components.IosSlider
import app.perelisto.core.designsystem.components.PerelistoConfirmDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

private val fontMimeTypes = arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "application/x-font-otf", "application/octet-stream", "*/*")

/** Font group: text size slider, built-in and user-imported fonts + Add tile; bold sits in the header. */
@Composable
internal fun FontSettingsCard(
    fontSize: Float,
    text: TextSet,
    own: Boolean,
    onFontSize: (Float) -> Unit,
    update: (TextSet) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var reload by remember { mutableIntStateOf(0) }
    var importError by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<CustomFontItem?>(null) }
    val customFonts = remember(reload) { CustomFonts.list(context) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        importError = false
        scope.launch {
            val imported = withContext(Dispatchers.IO) { CustomFonts.importFont(context, uri) }
            if (imported != null) {
                reload++
                update(text.copy(font = imported.key))
            } else {
                importError = true
            }
        }
    }

    Column {
        SettingsGroupHeader(stringResource(R.string.settings_font), own = own) {
            BoldButton(text.boldText) { update(text.copy(boldText = it)) }
        }
        GroupedCard {
            FontSizeSlider(fontSize, onFontSize)
            SettingsDivider()
            Row(Modifier.horizontalScroll(rememberScrollState()).padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReaderFont.entries.forEach { font ->
                    val selected = !CustomFonts.isCustom(text.font) && font.key == ReaderFont.of(text.font).key
                    FontTile(font.displayName, font.composeFamily, text.boldText, selected) {
                        importError = false
                        update(text.copy(font = font.key))
                    }
                }
                customFonts.forEach { item ->
                    val family = remember(item.key, item.file.lastModified()) {
                        CustomFonts.composeFamily(context, item.key) ?: FontFamily.Default
                    }
                    CustomFontTile(
                        name = item.displayName,
                        family = family,
                        bold = text.boldText,
                        selected = text.font == item.key,
                        onSelect = {
                            importError = false
                            update(text.copy(font = item.key))
                        },
                        onLongPress = { pendingDelete = item },
                    )
                }
                AddFontTile { picker.launch(fontMimeTypes) }
            }
            if (importError) {
                Text(
                    stringResource(R.string.settings_font_invalid),
                    style = PerelistoType.footnote,
                    color = Perelisto.colors.destructive,
                    modifier = Modifier.padding(start = 18.dp, end = 18.dp, bottom = 12.dp),
                )
            }
        }
    }

    pendingDelete?.let { item ->
        PerelistoConfirmDialog(
            title = stringResource(R.string.settings_font_delete_title, item.displayName),
            text = stringResource(R.string.settings_font_delete_text),
            confirmText = stringResource(R.string.settings_font_delete_confirm),
            cancelText = stringResource(R.string.settings_cancel),
            destructive = true,
            onConfirm = {
                CustomFonts.delete(context, item.key)
                if (text.font == item.key) update(text.copy(font = ReaderFont.Literata.key))
                reload++
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null },
        )
    }
}

@Composable
private fun FontTile(name: String, family: FontFamily, bold: Boolean, selected: Boolean, onClick: () -> Unit) =
    ChoiceTile(name, selected, Perelisto.colors.card, Modifier.width(84.dp), onClick = onClick) {
        Text("Аа", color = Perelisto.colors.label, maxLines = 1, style = PerelistoType.body.copy(fontFamily = family,
            fontSize = 24.sp, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal))
    }

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CustomFontTile(
    name: String,
    family: FontFamily,
    bold: Boolean,
    selected: Boolean,
    onSelect: () -> Unit,
    onLongPress: () -> Unit,
) {
    val c = Perelisto.colors
    val tick = rememberSelectionTick()
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(12.dp)
    Column(
        Modifier
            .width(84.dp)
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                role = Role.RadioButton,
                onClick = { if (!selected) tick(); onSelect() },
                onLongClick = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); onLongPress() },
            )
            .semantics(mergeDescendants = true) { contentDescription = name },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth().selectionRing(selected, 12.dp)) {
            Box(
                Modifier.fillMaxWidth().height(64.dp).clip(shape).background(c.card).border(0.5.dp, c.separator, shape),
                contentAlignment = Alignment.Center,
            ) {
                Text("Аа", color = c.label, maxLines = 1, style = PerelistoType.body.copy(fontFamily = family,
                    fontSize = 24.sp, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal))
            }
        }
        Text(name, style = PerelistoType.caption, color = if (selected) c.label else c.secondaryLabel,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, maxLines = 1,
            overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp).clearAndSetSemantics { })
    }
}

@Composable
private fun AddFontTile(onClick: () -> Unit) {
    val c = Perelisto.colors
    val label = stringResource(R.string.settings_font_add)
    ChoiceTile(label, false, c.fill, Modifier.width(84.dp), onClick = onClick) {
        Icon(Icons.Rounded.Add, null, tint = c.label, modifier = Modifier.size(26.dp))
    }
}

/** Compact bold toggle; 44 dp touch target around a smaller filled/outlined glyph. */
@Composable
private fun BoldButton(on: Boolean, onChange: (Boolean) -> Unit) {
    val c = Perelisto.colors
    val label = stringResource(R.string.settings_bold_text)
    val shape = RoundedCornerShape(10.dp)
    Box(Modifier.padding(start = 12.dp).size(44.dp)
        .toggleable(on, role = Role.Switch, onValueChange = onChange)
        .semantics { contentDescription = label }, contentAlignment = Alignment.Center) {
        Box(Modifier.size(34.dp).clip(shape).background(if (on) c.label else c.fill), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.settings_bold_glyph), color = if (on) c.card else c.label,
                style = PerelistoType.body.copy(fontWeight = FontWeight.Bold))
        }
    }
}

/** Books-style size row: a small and a large «A» frame the slider; the value sits in the title row. */
@Composable
private fun FontSizeSlider(size: Float, onChange: (Float) -> Unit) {
    val c = Perelisto.colors
    val title = stringResource(R.string.settings_font_size)
    val range = 13f..42f
    val change by rememberUpdatedState(onChange)
    Column(Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = PerelistoType.body, color = c.label, modifier = Modifier.weight(1f))
            Text("${size.roundToInt()}", style = PerelistoType.subheadline, color = c.secondaryLabel)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("A", fontFamily = ReaderFont.of("literata").composeFamily, fontSize = 14.sp, color = c.secondaryLabel,
                modifier = Modifier.clearAndSetSemantics { })
            IosSlider(value = size, onValueChange = { change(it) }, valueRange = range, steps = 1f,
                contentDescription = title,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).semantics {
                    progressBarRangeInfo = ProgressBarRangeInfo(size, range, (range.endInclusive - range.start).toInt() - 1)
                    setProgress { change(it.coerceIn(range).roundToInt().toFloat()); true }
                })
            Text("A", fontFamily = ReaderFont.of("literata").composeFamily, fontSize = 24.sp, color = c.secondaryLabel,
                modifier = Modifier.clearAndSetSemantics { })
        }
    }
}
