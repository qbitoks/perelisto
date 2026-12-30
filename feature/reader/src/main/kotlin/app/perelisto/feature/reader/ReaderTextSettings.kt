package app.perelisto.feature.reader

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatIndentDecrease
import androidx.compose.material.icons.automirrored.rounded.FormatIndentIncrease
import androidx.compose.material.icons.rounded.UnfoldLess
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.perelisto.core.data.settings.BookOverrides
import app.perelisto.core.data.settings.TextSet
import app.perelisto.core.designsystem.Perelisto
import app.perelisto.core.designsystem.PerelistoType
import app.perelisto.core.designsystem.ReaderSpacingIcons
import java.util.Locale
import kotlin.math.roundToInt

/** Text tab: font size and family card, spacing and margins card, and per-tab factory reset. */
@Composable
internal fun TextSettingsTab(editor: SettingsEditor) {
    val settings = editor.settings
    val style = settings.textSet
    fun update(value: TextSet) = editor.edit { it.withText(value) }
    FontSettingsCard(
        fontSize = settings.fontSize,
        text = style,
        own = editor.isOwn(BookOverrides.FONT_KEYS),
        onFontSize = { size -> editor.edit { it.copy(fontSize = size) } },
        update = ::update,
    )
    SpacingSettingsCard(style, editor.isOwn(BookOverrides.SPACING_KEYS), ::update) {
        SettingsSubheader(stringResource(R.string.spacing_sub_lines))
        SettingsSlider(stringResource(R.string.settings_line_spacing), style.lineSpacing, 0.8f..2.5f, 0.05f,
            String.format(Locale.getDefault(), "%.2f", style.lineSpacing), ReaderSpacingIcons.Dense, ReaderSpacingIcons.Loose) {
            update(style.copy(lineSpacing = it))
        }
        SettingsSlider(stringResource(R.string.settings_paragraph_spacing), style.paragraphSpacing, 0f..2f, 0.05f,
            String.format(Locale.getDefault(), "%.2f", style.paragraphSpacing), Icons.Rounded.UnfoldLess, Icons.Rounded.UnfoldMore) {
            update(style.copy(paragraphSpacing = it))
        }
        SettingsSlider(stringResource(R.string.settings_first_line_indent), style.firstLineIndent, 0f..3f, 0.1f,
            String.format(Locale.getDefault(), "%.1f", style.firstLineIndent), Icons.AutoMirrored.Rounded.FormatIndentDecrease, Icons.AutoMirrored.Rounded.FormatIndentIncrease) {
            update(style.copy(firstLineIndent = it))
        }
        SettingsDivider()
        SettingsSubheader(stringResource(R.string.spacing_sub_letters))
        SettingsSlider(stringResource(R.string.settings_character_spacing), style.letterSpacingPct.toFloat(), -10f..10f, 1f,
            "${style.letterSpacingPct} %") { update(style.copy(letterSpacingPct = it.roundToInt())) }
        SettingsSlider(stringResource(R.string.settings_word_spacing), style.wordSpacingPct.toFloat(), -20f..20f, 1f,
            "${style.wordSpacingPct} %") { update(style.copy(wordSpacingPct = it.roundToInt())) }
        SettingsDivider()
        SettingsSubheader(stringResource(R.string.spacing_sub_page))
        SettingsSlider(stringResource(R.string.settings_margins), style.marginsPct.toFloat(), 0f..15f, 1f,
            "${style.marginsPct} %", ReaderSpacingIcons.Narrow, ReaderSpacingIcons.Wide) { update(style.copy(marginsPct = it.roundToInt())) }
        SettingsToggle(stringResource(R.string.settings_justify), style.justify) { update(style.copy(justify = it)) }
    }
    TabResetSection(
        editor = editor,
        buttonText = stringResource(R.string.settings_reset_text),
        bookConfirmText = stringResource(R.string.settings_reset_text_book_text),
        allConfirmText = stringResource(R.string.settings_reset_text_all_text),
    ) { it.withTextDefaults() }
}

@Composable
internal fun SettingRow(title: String, onClick: (() -> Unit)? = null, trailing: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 54.dp)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        .padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = PerelistoType.body, color = Perelisto.colors.label, modifier = Modifier.weight(1f).padding(end = 12.dp))
        trailing()
    }
}
