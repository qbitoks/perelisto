package app.perelisto.core.data.backup

import androidx.room.withTransaction
import app.perelisto.core.data.db.BookmarkEntity
import app.perelisto.core.data.db.CollectionBookEntity
import app.perelisto.core.data.db.CollectionEntity
import app.perelisto.core.data.db.PerelistoDatabase
import app.perelisto.core.data.db.HighlightEntity
import app.perelisto.core.data.db.ReadingSessionEntity
import app.perelisto.core.data.settings.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/** Counts of what a backup import restored onto this device. */
data class BackupImportSummary(
    val booksUpdated: Int,
    val annotationsAdded: Int,
    val collectionsRestored: Int,
    val sessionsAdded: Int,
    val settingsRestored: Boolean,
)

/** Exports and restores local Perelisto progress, annotations, collections, reading sessions and settings. */
@Singleton
class BackupManager @Inject constructor(
    private val db: PerelistoDatabase,
    private val settings: SettingsRepository,
) {
    suspend fun exportJson(): String = withContext(Dispatchers.IO) {
        val books = db.books().all().map { b ->
            BackupBook(
                id = b.id,
                customTitle = b.customTitle,
                authors = b.authors,
                series = b.series,
                seriesIndex = b.seriesIndex,
                position = b.position,
                progress = b.progress,
                lastOpenedAt = b.lastOpenedAt,
                finishedAt = b.finishedAt,
                wantToRead = b.wantToRead,
                hiddenFromContinue = b.hiddenFromContinue,
                manualOrder = b.manualOrder,
            )
        }
        val bookmarks = db.bookmarks().all().map {
            BackupBookmark(it.bookId, it.position, it.chapterTitle, it.snippet, it.progress, it.createdAt)
        }
        val highlights = db.highlights().all().map {
            BackupHighlight(it.bookId, it.start, it.end, it.text, it.color, it.note, it.progress, it.createdAt)
        }
        val linksByCollection = db.collections().allLinks().groupBy { it.collectionId }
        val collections = db.collections().all().map { c ->
            BackupCollection(
                name = c.name,
                sortOrder = c.sortOrder,
                createdAt = c.createdAt,
                bookIds = linksByCollection[c.id].orEmpty().map { it.bookId },
            )
        }
        val sessions = db.sessions().all().map { BackupSession(it.bookId, it.startedAt, it.durationMs) }
        val snapshot = settings.exportSnapshot()
        BackupCodec.encode(
            BackupData(
                exportedAt = System.currentTimeMillis(),
                settings = snapshot,
                books = books,
                bookmarks = bookmarks,
                highlights = highlights,
                collections = collections,
                sessions = sessions,
            ),
        )
    }

    suspend fun importJson(text: String): BackupImportSummary = withContext(Dispatchers.IO) {
        val data = BackupCodec.decode(text)
        var booksUpdated = 0
        var annotationsAdded = 0
        var collectionsRestored = 0
        var sessionsAdded = 0

        db.withTransaction {
            val existingIds = db.books().all().map { it.id }.toHashSet()
            for (b in data.books) {
                if (b.id !in existingIds) continue
                db.books().restoreBook(
                    id = b.id,
                    position = b.position,
                    progress = b.progress,
                    lastOpenedAt = b.lastOpenedAt,
                    finishedAt = b.finishedAt,
                    wantToRead = b.wantToRead,
                    customTitle = b.customTitle,
                    authors = b.authors,
                    series = b.series,
                    seriesIndex = b.seriesIndex,
                    manualOrder = b.manualOrder,
                    hiddenFromContinue = b.hiddenFromContinue,
                )
                booksUpdated++
            }

            val existingBookmarks = db.bookmarks().all().map { it.bookId to it.position }.toHashSet()
            for (bm in data.bookmarks) {
                if (bm.bookId !in existingIds) continue
                if (existingBookmarks.add(bm.bookId to bm.position)) {
                    db.bookmarks().insert(
                        BookmarkEntity(
                            bookId = bm.bookId,
                            position = bm.position,
                            chapterTitle = bm.chapterTitle,
                            snippet = bm.snippet,
                            progress = bm.progress,
                            createdAt = bm.createdAt,
                        ),
                    )
                    annotationsAdded++
                }
            }

            val existingHighlights = db.highlights().all().map { Triple(it.bookId, it.start, it.end) }.toHashSet()
            for (h in data.highlights) {
                if (h.bookId !in existingIds) continue
                if (existingHighlights.add(Triple(h.bookId, h.start, h.end))) {
                    db.highlights().insert(
                        HighlightEntity(
                            bookId = h.bookId,
                            start = h.start,
                            end = h.end,
                            text = h.text,
                            color = h.color,
                            note = h.note,
                            progress = h.progress,
                            createdAt = h.createdAt,
                        ),
                    )
                    annotationsAdded++
                }
            }

            val existingCollections = db.collections().all().associateBy { it.name.lowercase() }.toMutableMap()
            for (c in data.collections) {
                val existing = existingCollections[c.name.lowercase()]
                val colId = existing?.id ?: db.collections().insert(
                    CollectionEntity(name = c.name, createdAt = c.createdAt, sortOrder = c.sortOrder),
                ).also { newId ->
                    existingCollections[c.name.lowercase()] = CollectionEntity(newId, c.name, c.createdAt, c.sortOrder)
                }
                val validBooks = c.bookIds.filter { it in existingIds }
                validBooks.forEach { bookId ->
                    db.collections().add(CollectionBookEntity(colId, bookId, System.currentTimeMillis()))
                }
                if (existing == null || validBooks.isNotEmpty()) collectionsRestored++
            }

            val existingSessions = db.sessions().all().map { Triple(it.bookId, it.startedAt, it.durationMs) }.toHashSet()
            for (s in data.sessions) {
                if (s.bookId !in existingIds) continue
                if (existingSessions.add(Triple(s.bookId, s.startedAt, s.durationMs))) {
                    db.sessions().insert(ReadingSessionEntity(bookId = s.bookId, startedAt = s.startedAt, durationMs = s.durationMs))
                    sessionsAdded++
                }
            }
        }

        data.settings?.let { settings.restoreSnapshot(it) }
        BackupImportSummary(
            booksUpdated = booksUpdated,
            annotationsAdded = annotationsAdded,
            collectionsRestored = collectionsRestored,
            sessionsAdded = sessionsAdded,
            settingsRestored = data.settings != null,
        )
    }
}
