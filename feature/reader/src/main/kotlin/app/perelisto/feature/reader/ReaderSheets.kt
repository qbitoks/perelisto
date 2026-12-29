package app.perelisto.feature.reader

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import app.perelisto.core.designsystem.ReaderFont
import app.perelisto.core.designsystem.ReaderPalette
import app.perelisto.core.data.settings.ReaderSettings

@Composable
internal fun ReaderSheets(vm: ReaderViewModel, settings: ReaderSettings, palette: ReaderPalette, controls: ReaderControls) {
    val context = LocalContext.current
    val bookFont = remember(settings.textSet.font) { ReaderFont.composeFamily(context, settings.textSet.font) }
    when (controls.sheet) {
        ReaderSheet.Position -> ReaderPositionSheet(vm, onDismiss = { controls.sheet = null })
        ReaderSheet.Contents -> ContentsSheet(vm, palette, onDismiss = { controls.sheet = null })
        ReaderSheet.Bookmarks -> FragmentsSheet(vm, palette, bookFont, onDismiss = { controls.sheet = null })
        ReaderSheet.Search -> SearchSheet(vm, palette, bookFont, onDismiss = { controls.sheet = null })
        ReaderSheet.Themes -> ThemesSheet(
            vm,
            SheetBrightness(controls.brightness) {
                controls.brightness = it
            },
            SheetRotation(controls.rotationLocked) { controls.rotationLocked = it },
            onDismiss = { controls.sheet = null },
        )
        ReaderSheet.Voice -> VoiceSheet(vm, palette, onDismiss = { controls.sheet = null })
        null -> Unit
    }
    controls.noteFor?.let { target ->
        NoteSheet(
            target = target,
            quote = vm.textOf(target.span),
            bookFont = bookFont,
            palette = palette,
            onDone = { text ->
                if (target.highlightId != null) vm.setHighlightNote(target.highlightId, text)
                else vm.highlightWithNote(target.span, text)
                controls.noteFor = null
            },
        )
    }
    controls.note?.let { FootnoteSheet(it, palette, bookFont, onDismiss = { controls.note = null }) }
    controls.image?.let { ImageViewer(it, onDismiss = { controls.image = null }) }
}
