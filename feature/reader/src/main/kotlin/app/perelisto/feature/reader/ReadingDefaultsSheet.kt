package app.perelisto.feature.reader

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import app.perelisto.core.data.settings.BookOverrides
import app.perelisto.core.data.settings.ReaderSettings
import app.perelisto.core.data.settings.SettingsRepository
import app.perelisto.core.designsystem.Perelisto
import app.perelisto.core.designsystem.PerelistoTheme
import app.perelisto.core.designsystem.uiColors
import app.perelisto.core.designsystem.PerelistoType
import javax.inject.Inject

@HiltViewModel
class ReadingDefaultsViewModel @Inject constructor(private val settingsRepository: SettingsRepository) : ViewModel() {
    val settings: StateFlow<ReaderSettings> = settingsRepository.reader.stateIn(viewModelScope, SharingStarted.Eagerly, ReaderSettings())
    val volumeKeys: StateFlow<Boolean> = settingsRepository.volumeKeys.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val edgeBrightness: StateFlow<Boolean> = settingsRepository.edgeBrightness.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun setVolumeKeys(on: Boolean) = viewModelScope.launch { settingsRepository.setVolumeKeys(on) }
    fun setEdgeBrightness(on: Boolean) = viewModelScope.launch { settingsRepository.setEdgeBrightness(on) }

    /** Closing the panel never cancels a save. */
    fun save(change: (ReaderSettings) -> ReaderSettings) = viewModelScope.launch { settingsRepository.updateReader(change) }
}

/**
 * Library → «Настройки чтения»: the reader's settings panel for all books, over a sample page.
 * Books keep what they set themselves.
 */
@Composable
fun ReadingDefaultsSheet(onDismiss: () -> Unit, vm: ReadingDefaultsViewModel = hiltViewModel()) {
    val saved by vm.settings.collectAsStateWithLifecycle()
    val volumeKeys by vm.volumeKeys.collectAsStateWithLifecycle()
    val edgeBrightness by vm.edgeBrightness.collectAsStateWithLifecycle()
    val editor = rememberSettingsEditor(saved, BookOverrides(), bookScope = false,
        save = { change -> vm.save(change).join() })
    PerelistoTheme(readerPalette(editor.settings).uiColors()) {
        ReadingSettingsSheet(
            editor = editor,
            title = stringResource(R.string.reading_defaults_title),
            subtitle = { Text(stringResource(R.string.settings_scope_all), style = PerelistoType.subheadline, color = Perelisto.colors.secondaryLabel) },
            preview = samplePreviewSource(),
            brightness = null,
            volumeKeys = SheetToggle(volumeKeys) { vm.setVolumeKeys(it) },
            edgeBrightness = SheetToggle(edgeBrightness) { vm.setEdgeBrightness(it) },
            onDismiss = onDismiss,
        )
    }
}
