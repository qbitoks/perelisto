package app.perelisto.feature.library

import android.text.format.Formatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.perelisto.core.designsystem.BookCover
import app.perelisto.core.designsystem.Perelisto
import app.perelisto.core.designsystem.PerelistoType
import app.perelisto.core.designsystem.components.CapsuleButton
import app.perelisto.core.designsystem.components.CircleButton
import app.perelisto.core.designsystem.components.CircleButtonStyle
import app.perelisto.core.designsystem.components.PerelistoSheet
import app.perelisto.core.designsystem.components.GroupHeader
import app.perelisto.core.designsystem.components.GroupedCard
import app.perelisto.core.designsystem.components.GroupedRow
import app.perelisto.core.designsystem.components.SheetHeader
import kotlinx.coroutines.launch

/**
 * «О книге…» sheet: shows annotation and file details, lets the user edit title, author(s),
 * series & number, and replace or remove the book cover.
 */
@Composable
internal fun BookInfoSheet(
    vm: LibraryViewModel,
    initial: BookItem,
    onDismiss: () -> Unit,
) {
    val c = Perelisto.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val openShelf = LocalOpenShelf.current
    val allBooks by vm.libraryBooks.collectAsStateWithLifecycle()
    val item = remember(allBooks, initial.id) { allBooks.firstOrNull { it.id == initial.id } ?: initial }
    val entity = item.entity

    var title by remember(initial.id) { mutableStateOf(item.title) }
    var authors by remember(initial.id) { mutableStateOf(entity.authorList.joinToString(", ")) }
    var series by remember(initial.id) { mutableStateOf(entity.series.orEmpty()) }
    var seriesIndex by remember(initial.id) { mutableStateOf(entity.seriesIndex?.toString().orEmpty()) }
    var coverError by remember { mutableStateOf(false) }
    var expandDescription by remember { mutableStateOf(false) }
    val description by produceState<String?>(initialValue = null, key1 = initial.id) {
        value = vm.loadDescription(initial.id)
    }

    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            scope.launch { coverError = !vm.updateCover(item.id, uri) }
        }
    }

    fun saveAndClose() {
        val cleanAuthors = authors.split(',', '\n').map { it.trim() }.filter { it.isNotEmpty() }.joinToString("\n")
        vm.updateMetadata(
            id = item.id,
            title = title,
            authors = cleanAuthors,
            series = series,
            seriesIndex = seriesIndex.toIntOrNull(),
        )
        onDismiss()
    }

    PerelistoSheet(onDismiss = onDismiss, containerColor = c.groupedBackground) {
        SheetHeader(
            title = stringResource(R.string.book_info_title),
            leading = { CircleButton(Icons.Rounded.Close, stringResource(R.string.book_info_close), onDismiss) },
            trailing = { CircleButton(Icons.Rounded.Check, stringResource(R.string.book_info_save), ::saveAndClose, style = CircleButtonStyle.Confirm) },
        )
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 28.dp),
        ) {
            Column(
                Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.width(114.dp).heightIn(max = 172.dp), contentAlignment = Alignment.Center) {
                    BookCover(
                        title = title.ifBlank { item.title },
                        author = authors.substringBefore(',').trim().ifBlank { item.author },
                        coverFile = item.cover,
                        modifier = Modifier.fillMaxWidth().heightIn(max = 172.dp),
                        elevation = 8.dp,
                        naturalAspect = true,
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val buttonStyle = PerelistoType.subheadline.copy(fontWeight = FontWeight.SemiBold)
                    CapsuleButton(
                        text = stringResource(R.string.book_info_change_cover),
                        onClick = { coverError = false; coverPicker.launch("image/*") },
                        container = c.capsule,
                        contentColor = c.label,
                        textStyle = buttonStyle,
                        maxLines = 1,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    )
                    if (entity.hasCover) {
                        CapsuleButton(
                            text = stringResource(R.string.book_info_remove_cover),
                            onClick = { scope.launch { coverError = false; vm.updateCover(item.id, null) } },
                            container = c.capsule,
                            contentColor = c.destructive,
                            textStyle = buttonStyle,
                            maxLines = 1,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        )
                    }
                }
                if (coverError) {
                    Text(
                        stringResource(R.string.book_info_cover_error),
                        style = PerelistoType.footnote,
                        color = c.destructive,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }

            GroupedCard {
                InfoFieldRow(
                    label = stringResource(R.string.book_info_field_title),
                    value = title,
                    onValueChange = { title = it },
                    placeholder = entity.title,
                )
                InfoFieldRow(
                    label = stringResource(R.string.book_info_field_author),
                    value = authors,
                    onValueChange = { authors = it },
                    placeholder = stringResource(R.string.book_unknown_author),
                )
                InfoFieldRow(
                    label = stringResource(R.string.book_info_field_series),
                    value = series,
                    onValueChange = { series = it },
                    placeholder = stringResource(R.string.book_info_optional),
                )
                InfoFieldRow(
                    label = stringResource(R.string.book_info_field_series_index),
                    value = seriesIndex,
                    onValueChange = { seriesIndex = it.filter(Char::isDigit).take(4) },
                    placeholder = stringResource(R.string.book_info_optional),
                    keyboardType = KeyboardType.Number,
                    showDivider = false,
                )
            }

            val savedSeries = entity.series?.trim()?.takeIf { it.isNotEmpty() }
            if (savedSeries != null && openShelf != null) {
                Spacer(Modifier.height(14.dp))
                GroupedCard {
                    GroupedRow(
                        title = stringResource(R.string.book_info_open_series),
                        value = savedSeries,
                        chevron = true,
                        showDivider = false,
                        onClick = { onDismiss(); openShelf(Shelf.Series(savedSeries)) },
                    )
                }
            }

            GroupHeader(stringResource(R.string.book_info_details))
            GroupedCard {
                GroupedRow(stringResource(R.string.book_info_details_format), value = entity.format.uppercase())
                GroupedRow(
                    stringResource(R.string.book_info_details_size),
                    value = Formatter.formatShortFileSize(context, entity.fileSize),
                )
                val lang = entity.language?.trim()?.takeIf { it.isNotEmpty() }
                if (lang != null) {
                    GroupedRow(stringResource(R.string.book_info_details_language), value = lang.uppercase())
                }
                val progressText = when {
                    entity.isFinished -> stringResource(R.string.book_finished)
                    !entity.isStarted -> stringResource(R.string.book_new)
                    else -> stringResource(R.string.book_percent, (entity.progress * 100).toInt())
                }
                GroupedRow(stringResource(R.string.book_info_details_progress), value = progressText, showDivider = false)
            }

            val desc = description
            if (!desc.isNullOrBlank()) {
                GroupHeader(stringResource(R.string.book_info_description))
                GroupedCard {
                    Column(Modifier.fillMaxWidth().padding(18.dp)) {
                        var overflow by remember(desc) { mutableStateOf(false) }
                        Text(
                            desc,
                            style = PerelistoType.subheadline,
                            color = c.label,
                            maxLines = if (expandDescription) Int.MAX_VALUE else 6,
                            overflow = TextOverflow.Ellipsis,
                            onTextLayout = { if (!expandDescription) overflow = it.hasVisualOverflow },
                        )
                        if (overflow && !expandDescription) {
                            Text(
                                stringResource(R.string.book_info_show_more),
                                style = PerelistoType.subheadline.copy(fontWeight = PerelistoType.headline.fontWeight),
                                color = c.label,
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { expandDescription = true }
                                    .padding(vertical = 2.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoFieldRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    showDivider: Boolean = true,
) {
    val c = Perelisto.colors
    Column(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 11.dp)) {
            Text(label, style = PerelistoType.caption, color = c.secondaryLabel)
            Spacer(Modifier.height(3.dp))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = PerelistoType.body.copy(color = c.label),
                cursorBrush = SolidColor(c.label),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    if (value.isEmpty()) Text(placeholder, style = PerelistoType.body, color = c.tertiaryLabel)
                    inner()
                },
            )
        }
        if (showDivider) {
            HorizontalDivider(color = c.separator, thickness = 0.5.dp, modifier = Modifier.padding(start = 18.dp, end = 16.dp))
        }
    }
}
