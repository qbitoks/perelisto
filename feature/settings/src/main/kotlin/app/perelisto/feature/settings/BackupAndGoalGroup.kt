package app.perelisto.feature.settings

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.perelisto.core.data.backup.BackupCodec
import app.perelisto.core.designsystem.Perelisto
import app.perelisto.core.designsystem.PerelistoType
import app.perelisto.core.designsystem.components.CircleButton
import app.perelisto.core.designsystem.components.PerelistoSheet
import app.perelisto.core.designsystem.components.GroupHeader
import app.perelisto.core.designsystem.components.GroupedCard
import app.perelisto.core.designsystem.components.GroupedRow
import app.perelisto.core.designsystem.components.SheetHeader
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

private val DailyGoalPresets = listOf(0, 5, 10, 15, 20, 30, 45, 60, 90)

/** Local JSON backup export/import group in «Настройки». */
@Composable
internal fun BackupGroup(vm: SettingsViewModel) {
    val c = Perelisto.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    val exportedMsg = stringResource(R.string.settings_backup_exported)
    val errorMsg = stringResource(R.string.settings_backup_error)

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            busy = true
            isError = false
            try {
                val json = vm.exportBackupJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Cannot open output stream")
                }
                status = exportedMsg
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                isError = true
                status = errorMsg
            } finally {
                busy = false
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            busy = true
            isError = false
            try {
                val text = readCappedText(context, uri, BackupCodec.MAX_BACKUP_BYTES)
                val summary = vm.importBackupJson(text)
                status = context.getString(
                    R.string.settings_backup_imported,
                    summary.booksUpdated,
                    summary.annotationsAdded,
                    summary.collectionsRestored,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                isError = true
                status = errorMsg
            } finally {
                busy = false
            }
        }
    }

    GroupHeader(stringResource(R.string.settings_backup))
    GroupedCard {
        GroupedRow(
            stringResource(R.string.settings_backup_export),
            icon = Icons.Outlined.FileUpload,
            enabled = !busy,
            onClick = { exportLauncher.launch("perelisto-backup.json") },
        )
        GroupedRow(
            stringResource(R.string.settings_backup_import),
            icon = Icons.Outlined.FileDownload,
            enabled = !busy,
            showDivider = false,
            onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
        )
    }
    val note = status ?: stringResource(R.string.settings_backup_note)
    Text(
        note,
        style = PerelistoType.footnote,
        color = if (status != null && isError) c.destructive else c.secondaryLabel,
        modifier = Modifier.padding(start = 36.dp, end = 36.dp, top = 8.dp),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DailyGoalSheet(
    currentMinutes: Int,
    onPick: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    PerelistoSheet(onDismiss = onDismiss, grouped = true) {
        val sc = Perelisto.colors
        SheetHeader(
            title = stringResource(R.string.settings_daily_goal),
            trailing = { CircleButton(Icons.Outlined.Close, stringResource(R.string.settings_close), onDismiss) },
        )
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(top = 8.dp, bottom = 24.dp)) {
            GroupedCard {
                FlowRow(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    DailyGoalPresets.forEach { preset ->
                        val selected = currentMinutes == preset
                        val label = if (preset == 0) {
                            stringResource(R.string.settings_daily_goal_off)
                        } else {
                            stringResource(R.string.settings_daily_goal_min, preset)
                        }
                        Box(
                            Modifier
                                .defaultMinSize(minHeight = 44.dp)
                                .clip(CircleShape)
                                .clickable { onPick(preset); onDismiss() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                label,
                                style = if (selected) PerelistoType.subheadlineStrong else PerelistoType.subheadline,
                                color = if (selected) sc.background else sc.label,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (selected) sc.label else sc.fill)
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

private suspend fun readCappedText(context: Context, uri: Uri, maxBytes: Int): String = withContext(Dispatchers.IO) {
    val input = context.contentResolver.openInputStream(uri) ?: error("Cannot open input stream")
    input.use { src ->
        val out = ByteArrayOutputStream()
        val buf = ByteArray(32 * 1024)
        var total = 0
        while (true) {
            val n = src.read(buf)
            if (n < 0) break
            total += n
            require(total <= maxBytes) { "Backup exceeds $maxBytes bytes" }
            out.write(buf, 0, n)
        }
        out.toString(Charsets.UTF_8.name())
    }
}
