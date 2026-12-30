package app.perelisto.feature.reader

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import app.perelisto.core.data.settings.BookOverrides
import app.perelisto.core.designsystem.components.GroupedCard

/** Reading tab: page turning & volume keys, screen gesture/rotation toggles, guide line and reset. */
@Composable
internal fun ReadingSettingsTab(
    editor: SettingsEditor,
    rotation: SheetRotation?,
    volumeKeys: SheetToggle?,
    edgeBrightness: SheetToggle?,
    onPreviewGuide: () -> Unit = {},
) {
    SettingsGroupHeader(stringResource(R.string.settings_page_turn), own = editor.isOwn(BookOverrides.PAGE_TURN))
    ReaderPageTurnSettings(editor, volumeKeys)
    if (edgeBrightness != null || rotation != null) {
        SettingsGroupHeader(stringResource(R.string.settings_basic_screen))
        GroupedCard {
            if (edgeBrightness != null) {
                SettingsToggle(stringResource(R.string.settings_edge_brightness), edgeBrightness.on, edgeBrightness.onChange)
            }
            if (edgeBrightness != null && rotation != null) SettingsDivider()
            if (rotation != null) {
                SettingsToggle(stringResource(R.string.reader_rotation_lock), rotation.locked, rotation.onChange)
            }
        }
    }
    GuideSettingsCard(editor, onPreview = onPreviewGuide)
    TabResetSection(
        editor = editor,
        buttonText = stringResource(R.string.settings_reset_reading_tab),
        bookConfirmText = stringResource(R.string.settings_reset_reading_tab_book_text),
        allConfirmText = stringResource(R.string.settings_reset_reading_tab_all_text),
    ) { it.withReadingDefaults() }
}
