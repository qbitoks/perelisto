package app.perelisto.feature.reader

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.perelisto.core.data.settings.CustomColors
import app.perelisto.core.designsystem.PerelistoType
import app.perelisto.core.designsystem.ReaderPalettes
import kotlin.math.roundToInt

private val TONE_NAMES = mapOf(
    TonePreset.Normal to R.string.tone_normal,
    TonePreset.Warm to R.string.tone_warm,
    TonePreset.Soft to R.string.tone_soft,
    TonePreset.Crisp to R.string.tone_crisp,
    TonePreset.Night to R.string.tone_night,
    TonePreset.Cool to R.string.tone_cool,
)

/** Compact summary shown when tone/contrast values fall outside the built-in presets. */
internal fun toneOffsetSummary(warmth: Int, contrast: Int): String = "${signed(warmth)} / ${signed(contrast)}"

/**
 * Collapsible tone/contrast row inside the Theme card: shows the active preset or offsets while
 * collapsed and reveals ready swatches plus exact sliders when expanded.
 */
@Composable
internal fun ToneAndContrastDisclosure(editor: SettingsEditor) {
    val settings = editor.settings
    val colors = (settings.customColors ?: CustomColors.of(settings.theme)).copy(base = settings.theme)
    val dark = ReaderPalettes.isDark(settings.appearance, androidInDarkTheme())
    fun paint(value: CustomColors) = editor.edit { it.withColors(value) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    var lastWarmth by rememberSaveable { mutableStateOf<Int?>(null) }
    var lastContrast by rememberSaveable { mutableStateOf(0) }
    val current = TonePreset.of(colors.warmth, colors.contrast)
    if (current == null) {
        lastWarmth = colors.warmth
        lastContrast = colors.contrast
    }
    val summary = current?.let { stringResource(TONE_NAMES.getValue(it)) }
        ?: toneOffsetSummary(colors.warmth, colors.contrast)
    val scroll = rememberScrollState()
    val custom = current == null
    // Slider edits make «Свой» appear at the far end; bring it into view while expanded.
    LaunchedEffect(expanded, custom) { if (expanded && custom) scroll.animateScrollTo(scroll.maxValue) }

    SettingsDetailsRow(expanded, title = stringResource(R.string.settings_tone_contrast), value = summary) {
        expanded = !expanded
    }
    SettingsDetails(expanded) {
        Row(
            Modifier.horizontalScroll(scroll).padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TonePreset.entries.forEach { preset ->
                ToneTile(colors.copy(warmth = preset.warmth, contrast = preset.contrast), dark,
                    stringResource(TONE_NAMES.getValue(preset)), null, current == preset) {
                    paint(colors.copy(warmth = preset.warmth, contrast = preset.contrast))
                }
            }
            lastWarmth?.let { w ->
                val customColors = colors.copy(warmth = w, contrast = lastContrast)
                ToneTile(customColors, dark, stringResource(R.string.tone_custom),
                    toneOffsetSummary(w, lastContrast), current == null) { paint(customColors) }
            }
        }
        SettingsSlider(stringResource(R.string.settings_warmth), colors.warmth.toFloat(), -10f..10f, 1f,
            signed(colors.warmth), Icons.Rounded.AcUnit, Icons.Rounded.WbSunny) {
            paint(colors.copy(warmth = it.roundToInt()))
        }
        SettingsSlider(stringResource(R.string.settings_contrast), colors.contrast.toFloat(), -10f..10f, 1f,
            signed(colors.contrast), Icons.Rounded.BrightnessLow, Icons.Rounded.Contrast) {
            paint(colors.copy(contrast = it.roundToInt()))
        }
        Spacer(Modifier.height(6.dp))
    }
}

/** A swatch of the page with this adjustment over the current theme, as the shared choice tile. */
@Composable
private fun ToneTile(colors: CustomColors, dark: Boolean, name: String, values: String?, selected: Boolean, onClick: () -> Unit) {
    val page = ReaderPalettes.custom(colors, dark)
    ChoiceTile(name, selected, page.background, Modifier.width(84.dp), values, onClick) {
        Text("Аа", color = page.text, maxLines = 1, style = PerelistoType.body.copy(fontSize = 20.sp))
    }
}
