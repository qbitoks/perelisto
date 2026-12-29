package app.perelisto.feature.reader

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import app.perelisto.core.designsystem.Perelisto
import app.perelisto.core.designsystem.PerelistoType
import app.perelisto.core.designsystem.ReaderPalette
import app.perelisto.core.designsystem.components.glass
import app.perelisto.core.layout.Mark
import app.perelisto.core.layout.MarkStyle
import app.perelisto.core.layout.TextSpan
import app.perelisto.core.model.Position
import app.perelisto.core.speech.SpeechState

/** Speeds the rate chip cycles through. */
internal val SpeechRates = listOf(0.8f, 1f, 1.25f, 1.5f, 2f)

internal fun nextSpeechRate(rate: Float): Float = SpeechRates.firstOrNull { it > rate + 0.01f } ?: SpeechRates.first()

/** The phrase being spoken, as a soft band under the text; null when this book isn't read aloud. */
internal fun speechMark(state: SpeechState, bookId: String, palette: ReaderPalette, corner: Float): Mark? {
    val u = state.current?.takeIf { state.bookId == bookId } ?: return null
    val fill = palette.link.copy(alpha = if (palette.isDark) 0.3f else 0.16f).toArgb()
    return Mark(TextSpan(u.start, u.end), fill, MarkStyle.Highlight, corner)
}

/** «Слушать» asks for the notification permission first: the player lives in the notification. */
@Composable
internal fun rememberListen(vm: ReaderViewModel): () -> Unit {
    val context = LocalContext.current
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { vm.listen() }
    return {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) vm.listen()
        else permission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}

/** Starts reading aloud from an explicit [Position] (selection menu), asking notification permission once. */
@Composable
internal fun rememberListenFrom(vm: ReaderViewModel): (Position) -> Unit {
    val context = LocalContext.current
    var pending by remember { mutableStateOf<Position?>(null) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        pending?.let(vm::readFrom)
        pending = null
    }
    return { pos ->
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            vm.readFrom(pos)
        } else {
            pending = pos
            permission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

/** No voice for the book's language: say so and open the system TTS settings to install one. */
@Composable
internal fun NoVoiceEffect(vm: ReaderViewModel, state: SpeechState) {
    val context = LocalContext.current
    LaunchedEffect(state.noVoice) {
        if (!state.noVoice) return@LaunchedEffect
        Toast.makeText(context, R.string.speech_no_voice, Toast.LENGTH_LONG).show()
        openTtsSettings(context)
        vm.dismissNoVoice()
    }
}

/**
 * Player above the navigation panel; ▶ starts reading from the current page if this book isn't loaded yet. A moon
 * shows while the sleep timer runs; it and the voice button open «Голос».
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SpeechMiniPlayer(
    vm: ReaderViewModel,
    state: SpeechState,
    palette: ReaderPalette,
    onVoice: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Perelisto.colors
    val listen = rememberListen(vm)
    val loaded = state.bookId == vm.bookId
    val playing = loaded && state.playing
    val away = loaded && state.current?.let { !vm.speechShown(it.start) } == true
    Row(modifier.glass(RoundedCornerShape(28.dp), tint = palette.background.copy(alpha = 0.84f), elevation = 6.dp)
        .readerPanelInput().padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        PlayerButton(Icons.Rounded.SkipPrevious, stringResource(R.string.speech_previous)) { if (loaded) vm.skipSpeech(-1) }
        PlayerButton(if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            stringResource(if (playing) R.string.speech_pause else R.string.speech_play)) { if (loaded) vm.toggleSpeech() else listen() }
        PlayerButton(Icons.Rounded.SkipNext, stringResource(R.string.speech_next)) { if (loaded) vm.skipSpeech(1) }
        // Away from the spoken phrase the rate chip gives way to «Читать отсюда» (the row must fit a phone).
        if (away) {
            Box(Modifier.heightIn(min = 48.dp).clip(CircleShape).clickable(role = Role.Button) { vm.readFromHere() }
                .padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.speech_read_from_here), style = PerelistoType.subheadline, color = c.accent)
            }
        } else {
            val rate = state.rate
            // A tap steps the rate, a long press opens «Голос» with the exact sliders.
            Box(Modifier.heightIn(min = 48.dp).widthIn(min = 52.dp).clip(CircleShape)
                .combinedClickable(role = Role.Button, onClickLabel = stringResource(R.string.speech_rate),
                    onLongClickLabel = stringResource(R.string.speech_voice), onLongClick = onVoice) { vm.setSpeechRate(nextSpeechRate(rate)) },
                contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.speech_rate_value, formatRate(rate)), style = PerelistoType.subheadline, color = c.label)
            }
        }
        if (loaded && state.sleep != null) PlayerButton(Icons.Rounded.Bedtime, stringResource(R.string.speech_sleep_on), onVoice)
        PlayerButton(Icons.Rounded.RecordVoiceOver, stringResource(R.string.speech_voice), onVoice)
        PlayerButton(Icons.Rounded.Close, stringResource(R.string.speech_stop), onStop)
    }
}

internal fun openTtsSettings(context: Context) {
    try {
        context.startActivity(Intent("com.android.settings.TTS_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: ActivityNotFoundException) {
    }
}

internal fun formatRate(rate: Float): String = java.text.NumberFormat.getInstance().apply { maximumFractionDigits = 2 }.format(rate)

@Composable
private fun PlayerButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    Box(Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, description, tint = Perelisto.colors.label, modifier = Modifier.size(26.dp))
    }
}
