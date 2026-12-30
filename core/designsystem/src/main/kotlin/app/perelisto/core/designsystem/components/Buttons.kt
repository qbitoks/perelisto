package app.perelisto.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.perelisto.core.designsystem.Perelisto
import app.perelisto.core.designsystem.PerelistoType

enum class CircleButtonStyle {
    /** Translucent glass: ×, ≡, •••, back, settings, downloads. */
    Glass,
    /** Inverted monochrome fill (`label` / `background`): confirming ✓ in sheet headers and selection. */
    Confirm,
}

/** Round header/toolbar button, Ø 44 dp by default. */
@Composable
fun CircleButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: CircleButtonStyle = CircleButtonStyle.Glass,
    size: Dp = 44.dp,
    tint: Color? = null,
    enabled: Boolean = true,
) {
    val c = Perelisto.colors
    val base = modifier.size(size)
    val surface = when (style) {
        CircleButtonStyle.Glass -> base.glass(CircleShape, elevation = 2.dp)
        CircleButtonStyle.Confirm -> base
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(c.label)
    }
    val glyph = tint ?: when (style) {
        CircleButtonStyle.Confirm -> c.background
        CircleButtonStyle.Glass -> c.label
    }
    Box(
        surface.clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription, tint = if (enabled) glyph else glyph.copy(alpha = 0.38f), modifier = Modifier.size(size * 0.5f))
    }
}

/** Glass capsule with text (and optional leading icon): «Править», «Выбрать все», «Добавить в...». */
@Composable
fun GlassCapsule(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    height: Dp = 44.dp,
) {
    Row(
        modifier
            .heightIn(min = height)
            .glass(CircleShape, elevation = 2.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (icon != null) Icon(icon, null, tint = Perelisto.colors.label, modifier = Modifier.size(20.dp))
        Text(text, style = PerelistoType.body, color = Perelisto.colors.label)
    }
}

/**
 * Filled full-width or content-width capsule: primary (`label`/`background`) or secondary (`capsule`/`label`).
 * [subtitle] adds a second, secondary line.
 */
@Composable
fun CapsuleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    container: Color = Perelisto.colors.capsule,
    contentColor: Color = Perelisto.colors.label,
    textStyle: TextStyle = PerelistoType.headline,
    maxLines: Int = Int.MAX_VALUE,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    leading: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .background(container)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(contentPadding),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.invoke(this)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text,
                style = textStyle,
                color = if (enabled) contentColor else Perelisto.colors.tertiaryLabel,
                textAlign = TextAlign.Center,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(subtitle, style = PerelistoType.footnote, color = Perelisto.colors.secondaryLabel, maxLines = 1)
            }
        }
    }
}

/**
 * Compact uppercase action capsule on book rows: «ЧИТАТЬ». Keeps a 44 dp minimum touch target
 * around the sleek visual pill.
 */
@Composable
fun ActionPill(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = Perelisto.colors
    Box(
        modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 44.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .clip(CircleShape)
                .background(c.label)
                .padding(horizontal = 22.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(text.uppercase(), style = PerelistoType.badge, color = c.background)
        }
    }
}

/** «НОВАЯ» badge under a cover. */
@Composable
fun NewBadge(text: String, modifier: Modifier = Modifier) {
    val c = Perelisto.colors
    Text(
        text.uppercase(),
        style = PerelistoType.badge,
        color = c.badgeText,
        modifier = modifier
            .clip(CircleShape)
            .background(c.badgeBackground)
            .padding(horizontal = 9.dp, vertical = 2.dp),
    )
}
