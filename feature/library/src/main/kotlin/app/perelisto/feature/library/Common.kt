package app.perelisto.feature.library

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import app.perelisto.core.data.library.BookSharing
import app.perelisto.core.designsystem.Perelisto
import app.perelisto.core.designsystem.PerelistoType
import app.perelisto.core.designsystem.components.PerelistoConfirmDialog
import app.perelisto.core.designsystem.components.PerelistoInputDialog
import app.perelisto.core.designsystem.components.MenuAction
import app.perelisto.core.designsystem.components.NewBadge
import app.perelisto.core.designsystem.components.PullDownMenu

/** Optional host navigator for opening a [Shelf] (e.g. a book's series from [BookInfoSheet]). */
val LocalOpenShelf = compositionLocalOf<((Shelf) -> Unit)?> { null }

/** Where a book menu is opened from: decides which items it shows (guideline, white spots 17–18, 22, 27). */
internal sealed interface MenuContext {
    data object Library : MenuContext
    data object Continue : MenuContext
    data class InShelf(val shelf: Shelf, val name: String) : MenuContext
}

/** Progress («22 %») or the «НОВАЯ» badge, then «•••» with the book menu. */
@Composable
internal fun BookCaption(
    vm: LibraryViewModel,
    item: BookItem,
    context: MenuContext,
    modifier: Modifier = Modifier,
    style: TextStyle = PerelistoType.subheadline,
    interactive: Boolean = true,
    onAddToCollection: (BookItem) -> Unit,
) {
    Row(modifier.fillMaxWidth().alpha(if (interactive) 1f else 0f), verticalAlignment = Alignment.CenterVertically) {
        val e = item.entity
        Box(Modifier.weight(1f)) {
            when {
                !e.isStarted && !e.isFinished -> NewBadge(stringResource(R.string.book_new))
                e.isFinished -> Text(stringResource(R.string.book_finished), style = style, color = Perelisto.colors.secondaryLabel)
                else -> Text(stringResource(R.string.book_percent, (e.progress * 100).toInt()), style = style, color = Perelisto.colors.secondaryLabel)
            }
        }
        MoreButton(vm, item, context, onAddToCollection, enabled = interactive)
    }
}

@Composable
internal fun MoreButton(
    vm: LibraryViewModel,
    item: BookItem,
    context: MenuContext,
    onAddToCollection: (BookItem) -> Unit,
    tint: Color = Perelisto.colors.secondaryLabel,
    enabled: Boolean = true,
) {
    var open by remember { mutableStateOf(false) }
    Box {
        Box(
            Modifier
                .size(38.dp)
                .clip(CircleShape)
                .clickable(enabled = enabled, role = Role.Button) { open = true },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Rounded.MoreHoriz,
                contentDescription = stringResource(R.string.library_more),
                tint = tint,
                modifier = Modifier.size(22.dp),
            )
        }
        BookMenu(vm, item, context, open, onDismiss = { open = false }, onAddToCollection = onAddToCollection)
    }
}

@Composable
internal fun BookMenu(
    vm: LibraryViewModel,
    item: BookItem,
    context: MenuContext,
    expanded: Boolean,
    onDismiss: () -> Unit,
    onAddToCollection: (BookItem) -> Unit,
) {
    val ctx = LocalContext.current
    var renaming by remember { mutableStateOf(false) }
    var infoOpen by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    val e = item.entity
    val share = MenuAction(stringResource(R.string.action_share), Icons.Rounded.IosShare) { shareBook(ctx, vm, item) }
    val want = MenuAction(
        stringResource(R.string.action_want_to_read),
        if (e.wantToRead) Icons.Rounded.CheckCircle else Icons.Rounded.AddCircle,
    ) { vm.setWantToRead(item.id, !e.wantToRead) }

    PullDownMenu(expanded, onDismiss, width = 280.dp) {
        if (context is MenuContext.InShelf) Actions(share) else Actions(share, want)
        if (context is MenuContext.InShelf && context.shelf != Shelf.Books && context.shelf !is Shelf.Series) {
            Item(stringResource(R.string.action_remove_from, context.name), { vm.removeFrom(context.shelf, item.id) }, icon = Icons.Rounded.RemoveCircleOutline)
        }
        Item(stringResource(R.string.action_add_to_collection), { onAddToCollection(item) }, icon = Icons.AutoMirrored.Rounded.PlaylistAdd)
        Item(
            stringResource(if (e.isFinished) R.string.action_mark_unfinished else R.string.action_mark_finished),
            { vm.setFinished(item.id, !e.isFinished) },
            icon = Icons.Rounded.CheckCircleOutline,
        )
        Divider()
        Item(stringResource(R.string.action_book_info), { infoOpen = true }, icon = Icons.Rounded.Info)
        Item(stringResource(R.string.action_rename), { renaming = true }, icon = Icons.Rounded.DriveFileRenameOutline)
        Divider()
        if (context == MenuContext.Continue) {
            Item(stringResource(R.string.action_remove_from_continue), { vm.removeFromContinue(item.id) }, icon = Icons.Rounded.RemoveCircleOutline)
        }
        Item(stringResource(R.string.action_delete), { deleting = true }, icon = Icons.Rounded.DeleteOutline, destructive = true)
    }

    if (infoOpen) {
        BookInfoSheet(vm, item, onDismiss = { infoOpen = false })
    }
    if (renaming) {
        TextInputDialog(
            title = stringResource(R.string.rename_title),
            hint = stringResource(R.string.rename_hint),
            confirm = stringResource(R.string.ok),
            initial = item.title,
            onConfirm = { vm.rename(item.id, it); renaming = false },
            onDismiss = { renaming = false },
        )
    }
    if (deleting) {
        DeleteBooksDialog(count = 1, onConfirm = { vm.delete(listOf(item.id)); deleting = false }, onDismiss = { deleting = false })
    }
}

internal fun shareBook(context: Context, vm: LibraryViewModel, item: BookItem) {
    val file = vm.bookFile(item) ?: return
    BookSharing.share(context, listOf(file to item.title))
}

@Composable
internal fun TextInputDialog(
    title: String,
    hint: String,
    confirm: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    initial: String = "",
) {
    PerelistoInputDialog(
        title = title,
        hint = hint,
        confirmText = confirm,
        cancelText = stringResource(R.string.cancel),
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        initial = initial,
    )
}

@Composable
internal fun DeleteBooksDialog(count: Int, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    PerelistoConfirmDialog(
        title = if (count == 1) stringResource(R.string.delete_title) else pluralStringResource(R.plurals.delete_many_title, count, count),
        text = stringResource(R.string.delete_text),
        confirmText = stringResource(R.string.delete_confirm),
        cancelText = stringResource(R.string.cancel),
        destructive = true,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    )
}
