package app.perelisto.feature.reader

import app.perelisto.core.data.db.BookmarkEntity
import app.perelisto.core.data.db.HighlightEntity
import app.perelisto.core.model.Position

internal class ExportLabels(
    val bookmarksTitle: String,
    val highlightsTitle: String,
    val untitled: String,
    val pageLabel: (Int) -> String,
)

/** Formats a book's bookmarks and highlights into clean Markdown for sharing or archiving. */
internal fun formatAnnotationsMarkdown(
    title: String,
    author: String?,
    bookmarks: List<BookmarkEntity>,
    highlights: List<HighlightEntity>,
    pageOf: (Position) -> Int?,
    labels: ExportLabels,
): String = buildString {
    append("# ").append(title.ifBlank { labels.untitled }).append('\n')
    if (!author.isNullOrBlank()) append(author).append('\n')
    if (highlights.isNotEmpty()) {
        append("\n## ").append(labels.highlightsTitle).append("\n\n")
        for (h in highlights) {
            val page = Position.decode(h.start)?.let(pageOf)
            val lines = h.text.trim().lines()
            lines.forEach { line -> append("> ").append(line).append('\n') }
            val note = h.note?.trim()
            if (!note.isNullOrEmpty()) {
                append('\n').append(note).append('\n')
            }
            if (page != null) {
                append("— ").append(labels.pageLabel(page)).append('\n')
            }
            append('\n')
        }
    }
    if (bookmarks.isNotEmpty()) {
        if (!endsWith("\n\n")) append('\n')
        append("## ").append(labels.bookmarksTitle).append("\n\n")
        for (bm in bookmarks) {
            val page = Position.decode(bm.position)?.let(pageOf)
            val name = bm.chapterTitle?.takeIf { it.isNotBlank() } ?: labels.untitled
            append("- ").append(name)
            if (page != null) append(" (").append(labels.pageLabel(page)).append(')')
            append('\n')
        }
    }
}.trimEnd() + '\n'
