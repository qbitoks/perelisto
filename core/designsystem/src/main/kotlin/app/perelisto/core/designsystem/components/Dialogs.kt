package app.perelisto.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import app.perelisto.core.designsystem.Perelisto
import app.perelisto.core.designsystem.PerelistoType

/**
 * Apple-style modal alert matching [PerelistoTheme] (including reader palettes): rounded surface,
 * hairline border, centred copy and crisp split action buttons.
 */
@Composable
fun PerelistoConfirmDialog(
    title: String,
    text: String,
    confirmText: String,
    cancelText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
) {
    DialogShell(onDismiss = onDismiss) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(title, style = PerelistoType.headline, color = Perelisto.colors.label, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text(text, style = PerelistoType.subheadline, color = Perelisto.colors.secondaryLabel, textAlign = TextAlign.Center)
        }
        DialogButtons(
            cancelText = cancelText,
            confirmText = confirmText,
            confirmEnabled = true,
            destructive = destructive,
            onDismiss = onDismiss,
            onConfirm = onConfirm,
        )
    }
}

/**
 * Apple-style single-line input dialog without Material outlined boxes: rounded filled field
 * that focuses on open with the initial text selected.
 */
@Composable
fun PerelistoInputDialog(
    title: String,
    hint: String,
    confirmText: String,
    cancelText: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    initial: String = "",
) {
    val c = Perelisto.colors
    var value by remember(initial) { mutableStateOf(TextFieldValue(initial, TextRange(0, initial.length))) }
    val focus = remember { FocusRequester() }
    val canConfirm = value.text.isNotBlank()
    fun submit() {
        if (canConfirm) onConfirm(value.text)
    }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    DialogShell(onDismiss = onDismiss) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(title, style = PerelistoType.headline, color = c.label, textAlign = TextAlign.Center)
            Spacer(Modifier.height(14.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.fill)
                    .padding(start = 14.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = { value = it },
                    singleLine = true,
                    textStyle = PerelistoType.body.copy(color = c.label),
                    cursorBrush = SolidColor(c.label),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    modifier = Modifier.weight(1f).padding(vertical = 10.dp).focusRequester(focus),
                    decorationBox = { inner ->
                        if (value.text.isEmpty()) Text(hint, style = PerelistoType.body, color = c.tertiaryLabel)
                        inner()
                    },
                )
                if (value.text.isNotEmpty()) {
                    Box(
                        Modifier.size(36.dp).clip(CircleShape).clickable(role = Role.Button) { value = TextFieldValue("") },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Cancel, null, tint = c.tertiaryLabel, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
        DialogButtons(
            cancelText = cancelText,
            confirmText = confirmText,
            confirmEnabled = canConfirm,
            destructive = false,
            onDismiss = onDismiss,
            onConfirm = ::submit,
        )
    }
}

@Composable
private fun DialogShell(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    val c = Perelisto.colors
    val shape = RoundedCornerShape(22.dp)
    val hairline = if (c.isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.06f)
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .widthIn(min = 270.dp, max = 330.dp)
                .shadow(20.dp, shape, ambientColor = Color.Black.copy(alpha = 0.35f), spotColor = Color.Black.copy(alpha = 0.35f))
                .clip(shape)
                .background(c.surface)
                .border(0.5.dp, hairline, shape),
        ) {
            content()
        }
    }
}

@Composable
private fun DialogButtons(
    cancelText: String,
    confirmText: String,
    confirmEnabled: Boolean,
    destructive: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val c = Perelisto.colors
    HorizontalDivider(color = c.separator, thickness = 0.5.dp)
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Box(
            Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clickable(role = Role.Button, onClick = onDismiss)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(cancelText, style = PerelistoType.body, color = c.secondaryLabel, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Box(Modifier.width(0.5.dp).fillMaxHeight().background(c.separator))
        val confirmColor = when {
            !confirmEnabled -> c.tertiaryLabel
            destructive -> c.destructive
            else -> c.label
        }
        Box(
            Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clickable(enabled = confirmEnabled, role = Role.Button, onClick = onConfirm)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                confirmText,
                style = PerelistoType.body.copy(fontWeight = FontWeight.SemiBold),
                color = confirmColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Floating glass capsule toast used by [androidx.compose.material3.SnackbarHost]. */
@Composable
fun GlassToast(message: String, modifier: Modifier = Modifier) {
    GlassSurface(CircleShape, modifier.padding(horizontal = 24.dp), elevation = 6.dp) {
        Text(
            message,
            style = PerelistoType.subheadline.copy(fontWeight = FontWeight.SemiBold),
            color = Perelisto.colors.label,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
        )
    }
}
