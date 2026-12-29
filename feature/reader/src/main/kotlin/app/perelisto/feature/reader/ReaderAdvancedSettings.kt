package app.perelisto.feature.reader

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.perelisto.core.designsystem.components.PerelistoConfirmDialog

/** The Advanced tab owns typography, colour adjustments and page layout, including their reset. */
@Composable
internal fun ReaderAdvancedSettings(editor: SettingsEditor, preview: PreviewSource) {
    var confirmReset by rememberSaveable(editor.bookScope) { mutableStateOf(false) }
    ReaderPageSettings(editor, preview)
    ReadingTextSettings(editor)
    ReadingColorSettings(editor)
    GuideSettingsCard(editor)
    Spacer(Modifier.height(16.dp))
    ResetButton(stringResource(R.string.settings_reset_reading),
        editor.settings != editor.settings.withAdvancedDefaults()) { confirmReset = true }
    if (confirmReset) {
        PerelistoConfirmDialog(
            title = stringResource(R.string.settings_reset_reading),
            text = stringResource(if (editor.bookScope) R.string.settings_reset_reading_book_text else R.string.settings_reset_reading_all_text),
            confirmText = stringResource(R.string.settings_reset_own_confirm),
            cancelText = stringResource(R.string.settings_cancel),
            destructive = true,
            onConfirm = { confirmReset = false; editor.edit { it.withAdvancedDefaults() } },
            onDismiss = { confirmReset = false },
        )
    }
}
