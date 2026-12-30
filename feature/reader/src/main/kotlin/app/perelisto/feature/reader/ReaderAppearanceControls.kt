package app.perelisto.feature.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.perelisto.core.data.settings.Appearance
import app.perelisto.core.data.settings.BookOverrides
import app.perelisto.core.data.settings.CustomColors
import app.perelisto.core.data.settings.ReaderTheme
import app.perelisto.core.designsystem.*
import app.perelisto.core.designsystem.components.GroupedCard
import app.perelisto.core.designsystem.components.IosSlider

/** Theme tab: palettes, light/dark, collapsible tone/contrast, brightness (in a book) and reset. */
@Composable
internal fun ThemeSettingsTab(editor: SettingsEditor, brightness: SheetBrightness?) {
    val settings = editor.settings
    val dark = ReaderPalettes.isDark(settings.appearance, androidInDarkTheme())
    SettingsGroupHeader(stringResource(R.string.settings_tab_theme), own = editor.isOwn(BookOverrides.THEME_TAB_KEYS))
    GroupedCard {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 12.dp).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            CustomColors.BASES.forEach { theme ->
                ThemeSwatch(themeName(theme), settings.theme == theme, ReaderPalettes.of(theme, dark), Modifier.weight(1f)) {
                    editor.edit { it.withTheme(theme) }
                }
            }
        }
        SettingsDivider()
        SettingsSegments(settings.appearance, listOf(
            SegmentOption(Appearance.Auto, stringResource(R.string.appearance_app_short), stringResource(R.string.appearance_app), Icons.Rounded.BrightnessAuto),
            SegmentOption(Appearance.Light, stringResource(R.string.appearance_light), icon = Icons.Rounded.LightMode),
            SegmentOption(Appearance.Dark, stringResource(R.string.appearance_dark), icon = Icons.Rounded.DarkMode),
        )) { value -> editor.edit { it.copy(appearance = value) } }
        SettingsDivider()
        ToneAndContrastDisclosure(editor)
    }
    if (brightness != null) BrightnessSettingsCard(brightness)
    TabResetSection(
        editor = editor,
        buttonText = stringResource(R.string.settings_reset_theme),
        bookConfirmText = stringResource(R.string.settings_reset_theme_book_text),
        allConfirmText = stringResource(R.string.settings_reset_theme_all_text),
    ) { it.withThemeDefaults() }
}

@Composable
internal fun themeName(theme: ReaderTheme) = stringResource(when (theme) {
    ReaderTheme.Original -> R.string.theme_original
    ReaderTheme.Quiet -> R.string.theme_quiet
    ReaderTheme.Paper -> R.string.theme_paper
    ReaderTheme.Bold -> R.string.theme_bold
    ReaderTheme.Calm -> R.string.theme_calm
    ReaderTheme.Focus -> R.string.theme_focus
})

/** Identical typography in every palette; the name is spoken and shown under the swatch. */
@Composable
private fun ThemeSwatch(name: String, selected: Boolean, palette: ReaderPalette, modifier: Modifier, onClick: () -> Unit) =
    ChoiceTile(name, selected, palette.background, modifier, onClick = onClick) {
        Text("Aa", fontFamily = ReaderFont.of("literata").composeFamily, fontSize = 20.sp, color = palette.text, maxLines = 1)
    }

/** Brightness card: Auto capsule sits in the group header (like Bold in Font), slider fills the card. */
@Composable
private fun BrightnessSettingsCard(brightness: SheetBrightness) {
    val auto = brightness.value < 0
    val deviceBrightness = rememberDeviceBrightness()
    val c = Perelisto.colors
    SettingsGroupHeader(stringResource(R.string.settings_brightness)) {
        Box(Modifier.padding(start = 12.dp).clip(CircleShape)
            .background(if (auto) c.accent.copy(alpha = 0.16f) else c.fill)
            .toggleable(auto, role = Role.Switch) { brightness.onChange(if (it) -1f else deviceBrightness) }
            .heightIn(min = 32.dp).padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.settings_brightness_auto), style = PerelistoType.subheadline,
                fontWeight = FontWeight.SemiBold, color = if (auto) c.accent else c.secondaryLabel)
        }
    }
    GroupedCard {
        val title = stringResource(R.string.settings_brightness)
        val shown = if (auto) deviceBrightness else brightness.value
        Row(Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Rounded.BrightnessLow, null, tint = c.secondaryLabel, modifier = Modifier.size(18.dp))
            IosSlider(value = shown, onValueChange = { brightness.onChange(it.coerceIn(0.02f, 1f)) },
                valueRange = 0.02f..1f, enabled = !auto,
                contentDescription = title,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).semantics {
                    progressBarRangeInfo = ProgressBarRangeInfo(shown, 0.02f..1f)
                    if (!auto) setProgress { brightness.onChange(it.coerceIn(0.02f, 1f)); true }
                })
            Icon(Icons.Rounded.BrightnessHigh, null, tint = c.secondaryLabel, modifier = Modifier.size(26.dp))
        }
    }
}
