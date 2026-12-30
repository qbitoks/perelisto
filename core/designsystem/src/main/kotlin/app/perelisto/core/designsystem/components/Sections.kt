package app.perelisto.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.perelisto.core.designsystem.Perelisto
import app.perelisto.core.designsystem.PerelistoRadius
import app.perelisto.core.designsystem.PerelistoType

/** Large serif title with round glass buttons on the right (§ 3.2 of the guideline). */
@Composable
fun LargeTitleHeader(title: String, modifier: Modifier = Modifier, trailing: @Composable () -> Unit = {}) {
    Row(
        modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .horizontalSafePadding()
            .padding(start = 32.dp, end = 16.dp, top = 14.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = PerelistoType.largeTitle, color = Perelisto.colors.label, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) { trailing() }
    }
}

/** Serif section header; with [onClick] it gets a grey chevron and becomes a link («Хочу прочесть ›»). */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, subtitle: String? = null, onClick: (() -> Unit)? = null) {
    val clickable = onClick != null
    Column(
        modifier
            .horizontalSafePadding()
            .padding(start = 32.dp, end = 32.dp, top = if (clickable) 18.dp else 24.dp, bottom = if (clickable) 8.dp else 14.dp),
    ) {
        Row(
            if (onClick != null) {
                Modifier.heightIn(min = 44.dp).clip(RoundedCornerShape(PerelistoRadius.Ripple)).clickable(role = Role.Button, onClick = onClick)
            } else {
                Modifier
            },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text, style = PerelistoType.section, color = Perelisto.colors.label)
            if (onClick != null) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = Perelisto.colors.tertiaryLabel, modifier = Modifier.size(30.dp))
            }
        }
        if (subtitle != null) Text(subtitle, style = PerelistoType.body, color = Perelisto.colors.secondaryLabel)
    }
}

/**
 * A Home section on its gradient band (§ 2.6): the bands' steps separate sections instead of
 * dividers. The first band is plain in dark mode, as in Apple Books.
 */
@Composable
fun SectionBand(first: Boolean = false, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val c = Perelisto.colors
    val brush = if (first && c.isDark) {
        Brush.verticalGradient(listOf(c.background, c.background))
    } else if (first) {
        Brush.verticalGradient(listOf(c.background, c.bandBottom))
    } else {
        Brush.verticalGradient(listOf(c.bandTop, c.bandBottom))
    }
    Column(modifier.fillMaxWidth().background(brush), content = content)
}

/** Thin capsule progress bar filled with the label colour; null [fraction] draws an empty track. */
@Composable
fun ProgressBar(fraction: Float?, modifier: Modifier = Modifier) {
    val c = Perelisto.colors
    Box(modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(c.fill)) {
        if (fraction != null) {
            Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).height(4.dp).clip(CircleShape).background(c.label))
        }
    }
}
