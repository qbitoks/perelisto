package app.perelisto.feature.reader

import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.perelisto.core.designsystem.Perelisto
import app.perelisto.core.designsystem.PerelistoType
import app.perelisto.core.designsystem.ReaderPalette
import app.perelisto.core.designsystem.components.AdaptiveWidth
import app.perelisto.core.designsystem.components.CircleButton
import app.perelisto.core.designsystem.components.LocalGlassState
import app.perelisto.core.designsystem.components.centeredMaxWidth
import app.perelisto.core.designsystem.components.glass
import app.perelisto.core.designsystem.components.horizontalSafePadding

/** Consume blank panel taps so they cannot reach the reading surface below. */
internal fun Modifier.readerPanelInput(): Modifier = pointerInput(Unit) { detectTapGestures { } }

@Composable
internal fun ReaderTopBar(
    title: String, author: String, palette: ReaderPalette, topInset: Dp,
    onClose: () -> Unit, onShare: () -> Unit,
) {
    val c = Perelisto.colors
    Column(Modifier.fillMaxWidth().glass(RectangleShape, tint = c.surface.copy(alpha = 0.88f))
        .readerPanelInput().padding(top = topInset)) {
        CompositionLocalProvider(LocalGlassState provides null) {
            Row(Modifier.horizontalSafePadding().centeredMaxWidth(AdaptiveWidth.ReaderChrome)
                .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val shareDescription = stringResource(R.string.reader_share)
                Column(Modifier.weight(1f).heightIn(min = 48.dp).clip(CircleShape)
                    .clickable(role = Role.Button, onClickLabel = shareDescription, onClick = onShare)
                    .semantics { contentDescription = "$title. $author. $shareDescription" }
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.Start) {
                    Text(title, style = PerelistoType.headline, color = c.label,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (author.isNotBlank()) Text(author, style = PerelistoType.subheadline, color = c.secondaryLabel,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                CircleButton(Icons.Outlined.Close, stringResource(R.string.reader_close), onClose)
            }
        }
        HorizontalDivider(color = c.separator, thickness = 0.5.dp)
    }
}
