package app.perelisto.core.designsystem

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Shared corner radius tokens (`.agents/design/design-system.md`). Concentric inner radii = outer − padding. */
object PerelistoRadius {
    val Cover: Dp = 1.5.dp
    val Ripple: Dp = 8.dp
    val Small: Dp = 12.dp
    val Medium: Dp = 16.dp
    val Large: Dp = 20.dp
    /** Floating menus, dialogs and modal sheet top corners. */
    val Overlay: Dp = 22.dp
}

/** Shared animation durations (ms) and springs (`.agents/design/design-system.md`). */
object PerelistoMotion {
    const val FastMs: Int = 150
    const val StandardMs: Int = 220
    const val MenuOpenAlphaMs: Int = 120
    const val MenuOpenScaleMs: Int = 160
    const val MenuCloseMs: Int = 90
    const val MenuScale: Float = 0.92f
    const val NavPushInMs: Int = 260
    const val NavPushOutMs: Int = 220
    const val NavPushFadeMs: Int = 220
    const val NavFadeMs: Int = 180
    const val BookOpenMs: Int = 420
    const val BookCloseMs: Int = 400
    const val BookFallbackOpenMs: Int = 320
    const val BookFallbackCloseMs: Int = 260
    const val BookFallbackScale: Float = 0.92f
    val PillSpring: SpringSpec<Dp> = spring(dampingRatio = 0.85f, stiffness = 550f)
    val SheetSpring: SpringSpec<Float> = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
}

/**
 * Semantic colours of Perelisto (`.agents/design/design-system.md`).
 * Primary UI is monochrome; [accent] is the single brand green across switches, inline actions,
 * favorites, overrides, downloaded checks and reading goals.
 */
@Immutable
data class PerelistoColors(
    val background: Color,
    val groupedBackground: Color,
    val surface: Color,
    /** Card inside a grouped screen or standalone card; stepped up via [inSheet] inside modal sheets. */
    val card: Color,
    /** Card and dialog surface one step above [surface] in dark modal sheets. */
    val elevatedCard: Color,
    /** Selected row inside a sheet (current TOC chapter) and raised segment in dark mode. */
    val selectedRow: Color,
    val label: Color,
    val secondaryLabel: Color,
    val tertiaryLabel: Color,
    val separator: Color,
    val fill: Color,
    /** Filled secondary capsule button on plain/grouped screen surfaces. */
    val capsule: Color,
    /** Tint over blurred content for glass surfaces, and the solid fallback where blur is unavailable. */
    val glass: Color,
    val glassFallback: Color,
    /** Top and bottom of a Home/Catalog section band gradient. */
    val bandTop: Color,
    val bandBottom: Color,
    val accent: Color,
    /** Foreground drawn on solid [accent] fills. */
    val onAccent: Color,
    val destructive: Color,
    val bookmark: Color,
    val badgeBackground: Color,
    val badgeText: Color,
    val isDark: Boolean,
) {
    /**
     * Surface elevation inside a modal sheet: in dark app chrome, steps grouped sheets from `#000000`
     * to `#1C1C1E` and cards/dialogs inside them to `#2C2C2E`. In reader chrome (already stepped off
     * the page), elevates [surface] to [card] so dialogs stand out above reader sheets.
     */
    fun inSheet(): PerelistoColors = when {
        !isDark -> this
        groupedBackground == background -> copy(
            groupedBackground = surface,
            surface = elevatedCard,
            card = elevatedCard,
            glass = elevatedCard.copy(alpha = 0.78f),
            glassFallback = elevatedCard.copy(alpha = 0.98f),
        )
        else -> copy(surface = card)
    }
}

private val Light = PerelistoColors(
    background = Color(0xFFFFFFFF),
    groupedBackground = Color(0xFFF2F1F7),
    surface = Color(0xFFFFFFFF),
    card = Color(0xFFFFFFFF),
    elevatedCard = Color(0xFFFFFFFF),
    selectedRow = Color(0xFFE5E5EA),
    label = Color(0xFF000000),
    secondaryLabel = Color(0xFF6C6C70),
    tertiaryLabel = Color(0xFF8E8E93),
    separator = Color(0xFFDCDCDE),
    fill = Color(0xFFE8E8EC),
    capsule = Color(0xFFE5E5E7),
    glass = Color(0xB8F7F7F7),
    glassFallback = Color(0xFAF7F7F7),
    bandTop = Color(0xFFFFFFFF),
    bandBottom = Color(0xFFF1F1F1),
    accent = Color(0xFF2E6A4F),
    onAccent = Color(0xFFFFFFFF),
    destructive = Color(0xFFD70015),
    bookmark = Color(0xFFFF3B30),
    badgeBackground = Color(0xFFDDEBFB),
    badgeText = Color(0xFF1C416E),
    isDark = false,
)

private val Dark = PerelistoColors(
    background = Color(0xFF000000),
    groupedBackground = Color(0xFF000000),
    surface = Color(0xFF1C1C1E),
    card = Color(0xFF1C1C1E),
    elevatedCard = Color(0xFF2C2C2E),
    selectedRow = Color(0xFF525256),
    label = Color(0xFFFFFFFF),
    secondaryLabel = Color(0xFFA5A5A7),
    tertiaryLabel = Color(0xFF7C7C80),
    separator = Color(0xFF38383A),
    fill = Color(0x3D787880),
    capsule = Color(0xFF343434),
    glass = Color(0xB31C1C1E),
    glassFallback = Color(0xFA1C1C1E),
    bandTop = Color(0xFF1E1E1E),
    bandBottom = Color(0xFF010101),
    accent = Color(0xFF5FB38A),
    onAccent = Color(0xFF000000),
    destructive = Color(0xFFFF6961),
    bookmark = Color(0xFFFF3B30),
    badgeBackground = Color(0xFF1C416E),
    badgeText = Color(0xFFD8F5FF),
    isDark = true,
)

/** Serif for screen, section and featured book titles. */
val SerifDisplay = FontFamily(
    Font(R.font.source_serif_regular_400, FontWeight.Normal),
    Font(R.font.source_serif_regular_600, FontWeight.SemiBold),
    Font(R.font.source_serif_regular_700, FontWeight.Bold),
    Font(R.font.source_serif_italic_400, FontWeight.Normal, FontStyle.Italic),
)

@OptIn(ExperimentalTextApi::class)
internal fun interFont(weight: FontWeight): Font = Font(
    resId = R.font.inter_variable,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

/** Interface sans with real Medium (500) and SemiBold (600) weights. */
val UiSans = FontFamily(
    interFont(FontWeight.Normal),
    interFont(FontWeight.Medium),
    interFont(FontWeight.SemiBold),
    interFont(FontWeight.Bold),
    Font(R.font.inter_italic_400, FontWeight.Normal, FontStyle.Italic),
)

/** Canonical type scale (`.agents/design/design-system.md`). */
object PerelistoType {
    private fun serif(size: Int, line: Int, weight: FontWeight = FontWeight.Bold) =
        TextStyle(fontFamily = SerifDisplay, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight)

    private fun sans(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) =
        TextStyle(fontFamily = UiSans, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight)

    /** «Главная», «Библиотека», «Каталог», «Настройки». */
    val largeTitle = serif(34, 41)
    /** «Цели по чтению». */
    val title1 = serif(26, 32)
    /** Section headers: «Продолжить», «Хочу прочесть ›». */
    val section = serif(24, 29)
    /** Leading sheet hub title («Коллекции», «Загрузки»), inline screen title («Предыдущие»), empty states. */
    val sheetTitle = serif(22, 28)
    /** Featured book title (large collection rows, catalog book sheet, contents header). */
    val bookTitle = serif(20, 25, FontWeight.SemiBold)
    /** Settings group header: «Текст», «Оформление». */
    val title3 = sans(20, 25, FontWeight.Bold)
    val headline = sans(17, 22, FontWeight.SemiBold)
    val body = sans(17, 22)
    val callout = sans(16, 21)
    val subheadline = sans(15, 20)
    /** Compact card titles, active pills/segments, glass toasts. */
    val subheadlineStrong = sans(15, 20, FontWeight.SemiBold)
    val footnote = sans(13, 18)
    val caption = sans(12, 16)
    /** Uppercase card subheaders (caller uppercases the string). */
    val sectionCaption = sans(12, 16, FontWeight.SemiBold).copy(letterSpacing = 0.6.sp)
    val tab = sans(11, 13, FontWeight.Medium)
    /** Uppercase badges and ActionPill (shared components uppercase the string). */
    val badge = sans(13, 16, FontWeight.SemiBold).copy(letterSpacing = 0.6.sp)
}

val LocalPerelistoColors = staticCompositionLocalOf { Light }

/** The app's own light or dark colours. */
fun perelistoColors(dark: Boolean): PerelistoColors = if (dark) Dark else Light

object Perelisto {
    val colors: PerelistoColors @Composable get() = LocalPerelistoColors.current
}

@Composable
fun PerelistoTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) =
    PerelistoTheme(perelistoColors(dark), content)

/** Theme with explicit [c], e.g. the reader's colours derived from the page ([uiColors]). */
@Composable
fun PerelistoTheme(c: PerelistoColors, content: @Composable () -> Unit) {
    val dark = c.isDark
    val scheme = if (dark) {
        darkColorScheme(
            primary = c.label, onPrimary = c.background,
            background = c.background, onBackground = c.label,
            surface = c.surface, onSurface = c.label,
            surfaceVariant = c.fill, onSurfaceVariant = c.secondaryLabel,
            surfaceContainer = c.surface, surfaceContainerHigh = c.card, surfaceContainerLow = c.surface,
            outline = c.separator, outlineVariant = c.separator, error = c.destructive,
        )
    } else {
        lightColorScheme(
            primary = c.label, onPrimary = c.background,
            background = c.background, onBackground = c.label,
            surface = c.surface, onSurface = c.label,
            surfaceVariant = c.fill, onSurfaceVariant = c.secondaryLabel,
            surfaceContainer = c.groupedBackground, surfaceContainerHigh = c.card, surfaceContainerLow = c.surface,
            outline = c.separator, outlineVariant = c.separator, error = c.destructive,
        )
    }
    val typography = Typography(
        displaySmall = PerelistoType.largeTitle,
        headlineMedium = PerelistoType.title1,
        headlineSmall = PerelistoType.sheetTitle,
        titleLarge = PerelistoType.title3,
        titleMedium = PerelistoType.headline,
        bodyLarge = PerelistoType.body,
        bodyMedium = PerelistoType.subheadline,
        bodySmall = PerelistoType.footnote,
        labelLarge = PerelistoType.callout,
        labelMedium = PerelistoType.footnote,
        labelSmall = PerelistoType.caption,
    )
    CompositionLocalProvider(LocalPerelistoColors provides c) {
        MaterialTheme(colorScheme = scheme, typography = typography, content = content)
    }
}
