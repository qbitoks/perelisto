package app.perelisto.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/**
 * Interface roles inside the reader, derived from the page so every button, sheet and menu opened
 * from a book shares its tone (sepia page → sepia sheets). All text/action roles keep WCAG AA
 * contrast (≥ 4.5:1) against reader surfaces, and [fill] stays visibly separated from [card].
 */
private fun ReaderPalette.mix(light: Float, dark: Float): Color = lerp(background, text, if (isDark) dark else light)

/** Keeps dark chrome surfaces below [maxLum] so light text/accents always retain WCAG AA headroom. */
private fun capDarkLuminance(color: Color, maxLum: Float): Color {
    if (color.luminance() <= maxLum) return color
    var lo = 0f
    var hi = 1f
    repeat(14) {
        val mid = (lo + hi) * 0.5f
        if (lerp(color, Color.Black, mid).luminance() <= maxLum) hi = mid else lo = mid
    }
    return lerp(color, Color.Black, hi)
}

/** Sheets and panels over the page (search, contents, position, notes). */
fun ReaderPalette.sheetColor(): Color =
    mix(0.045f, 0.12f).let { if (isDark) capDarkLuminance(it, 0.11f) else it }

/** Round buttons and cards: a step above the page, lighter on a light page. */
fun ReaderPalette.controlColor(): Color =
    (if (isDark) mix(0f, 0.19f) else lerp(background, Color.White, 0.35f))
        .let { if (isDark) capDarkLuminance(it, 0.135f) else it }

/** Capsules and menus raised over the page. */
fun ReaderPalette.capsuleColor(): Color =
    (if (isDark) mix(0f, 0.24f) else lerp(background, Color.White, 0.3f))
        .let { if (isDark) capDarkLuminance(it, 0.15f) else it }

fun ReaderPalette.selectedRowColor(): Color =
    mix(0.11f, 0.27f).let { if (isDark) capDarkLuminance(it, 0.165f) else it }

/** Labels on reader chrome: the page text pushed to full contrast, so «Тихая» controls stay legible. */
fun ReaderPalette.labelColor(): Color = lerp(text, if (isDark) Color.White else Color.Black, if (isDark) 0.8f else 0.4f)

internal fun contrastRatio(a: Color, b: Color): Float {
    val la = a.luminance()
    val lb = b.luminance()
    val hi = maxOf(la, lb)
    val lo = minOf(la, lb)
    return (hi + 0.05f) / (lo + 0.05f)
}

/** Shifts [fg] minimally toward white or black until it reaches [minRatio] on every background in [backgrounds]. */
private fun ensureContrast(fg: Color, backgrounds: List<Color>, minRatio: Float): Color {
    fun ok(c: Color) = backgrounds.all { contrastRatio(c, it) >= minRatio }
    if (ok(fg)) return fg
    val whiteMin = backgrounds.minOf { contrastRatio(Color.White, it) }
    val blackMin = backgrounds.minOf { contrastRatio(Color.Black, it) }
    val pole = if (whiteMin >= blackMin) Color.White else Color.Black
    var lo = 0f
    var hi = 1f
    repeat(16) {
        val mid = (lo + hi) * 0.5f
        if (ok(lerp(fg, pole, mid))) hi = mid else lo = mid
    }
    return lerp(fg, pole, hi)
}

/** Keeps a subtle control fill visibly separated from [card] (contrast ≥ [minRatio] after compositing). */
private fun ensureFillContrast(base: Color, card: Color, pole: Color, minRatio: Float): Color {
    if (contrastRatio(base.compositeOver(card), card) >= minRatio) return base
    var lo = 0f
    var hi = 1f
    repeat(14) {
        val mid = (lo + hi) * 0.5f
        val candidate = lerp(base, pole, mid)
        if (contrastRatio(candidate.compositeOver(card), card) >= minRatio) hi = mid else lo = mid
    }
    return lerp(base, pole, hi)
}

/** [PerelistoColors] for the reader's subtree; semantic accents adapt to maintain WCAG AA legibility. */
fun ReaderPalette.uiColors(): PerelistoColors {
    val base = perelistoColors(isDark)
    val sheet = sheetColor()
    val control = controlColor()
    val capsule = capsuleColor()
    val selected = selectedRowColor()
    val primarySurfaces = listOf(sheet, control)
    val label = ensureContrast(labelColor(), listOf(background, sheet, control, selected, capsule), 4.5f)
    val secondaryLabel = ensureContrast(secondary, primarySurfaces, 4.5f)
    val tertiaryLabel = ensureContrast(mix(0.32f, 0.38f), primarySurfaces, 3.0f)
    val accent = ensureContrast(base.accent, primarySurfaces, 4.5f)
    val onAccent = if (contrastRatio(Color.White, accent) >= contrastRatio(Color.Black, accent)) Color.White else Color.Black
    val destructive = ensureContrast(base.destructive, primarySurfaces, 4.5f)
    // On mid-tone dark cards (e.g. «Тишина»), recess `fill` darker than `card` so raised `selectedRow`
    // stays visibly brighter than its track. On very dark OLED cards, lift `fill` slightly while keeping
    // `selectedRow` brighter than `fill`.
    val darkRecess = isDark && control.luminance() >= 0.055f
    val rawFill = when {
        darkRecess -> lerp(control, Color.Black, 0.28f)
        isDark -> lerp(control, Color.White, 0.08f)
        else -> mix(0.09f, 0f)
    }
    val fillPole = if (darkRecess || !isDark) Color.Black else Color.White
    val fill = ensureFillContrast(rawFill, control, fillPole, 1.2f)
    val raisedSelected = if (isDark && selected.luminance() <= fill.luminance()) {
        capDarkLuminance(lerp(fill, Color.White, 0.14f), 0.165f)
    } else {
        selected
    }
    return base.copy(
        background = background,
        groupedBackground = sheet,
        surface = sheet,
        card = control,
        elevatedCard = control,
        selectedRow = raisedSelected,
        label = label,
        secondaryLabel = secondaryLabel,
        tertiaryLabel = tertiaryLabel,
        separator = mix(0.14f, 0.22f),
        fill = fill,
        capsule = capsule,
        glass = control.copy(alpha = if (isDark) 0.78f else 0.82f),
        glassFallback = control.copy(alpha = 0.98f),
        bandTop = background,
        bandBottom = sheet,
        accent = accent,
        onAccent = onAccent,
        destructive = destructive,
    )
}
