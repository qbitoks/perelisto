package app.perelisto.core.data.backup

import app.perelisto.core.data.settings.SettingsBackupSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupCodecTest {

    @Test
    fun roundTripPreservesAllDataAndOmitsSecrets() {
        val input = BackupData(
            exportedAt = 1_735_000_000_000L,
            settings = SettingsBackupSnapshot(
                appAppearance = "Dark",
                libraryLayout = "List",
                librarySort = "Author",
                hiddenSystemCollections = listOf("Finished"),
                volumeKeys = false,
                pdfInModule = false,
                edgeBrightness = true,
                dailyGoalMinutes = 30,
                highlightColor = "blue",
                sharedReader = "font=lora",
                bookOverrides = mapOf("abc123" to "font=inter"),
            ),
            books = listOf(
                BackupBook(
                    id = "abc123",
                    customTitle = "Дюна",
                    authors = "Фрэнк Герберт",
                    series = "Хроники Дюны",
                    seriesIndex = 1,
                    position = "2:15:0",
                    progress = 0.42f,
                    lastOpenedAt = 1_735_000_001_000L,
                    finishedAt = null,
                    wantToRead = true,
                    hiddenFromContinue = false,
                    manualOrder = 7,
                ),
            ),
            bookmarks = listOf(
                BackupBookmark("abc123", "2:15:0", "Глава 2", "Песок и ветер", 0.42f, 1_735_000_002_000L),
            ),
            highlights = listOf(
                BackupHighlight("abc123", "2:15:0", "2:15:24", "Страх убивает разум.", "yellow", "Классика", 0.42f, 1_735_000_003_000L),
            ),
            collections = listOf(
                BackupCollection("Фантастика", 1, 1_735_000_004_000L, listOf("abc123")),
            ),
            sessions = listOf(
                BackupSession("abc123", 1_735_000_005_000L, 900_000L),
            ),
        )

        val encoded = BackupCodec.encode(input)
        assertTrue(!encoded.contains("password", ignoreCase = true))

        val decoded = BackupCodec.decode(encoded)
        assertEquals(input.exportedAt, decoded.exportedAt)
        assertNotNull(decoded.settings)
        assertEquals(input.settings, decoded.settings)
        assertEquals(input.books, decoded.books)
        assertEquals(input.bookmarks, decoded.bookmarks)
        assertEquals(input.highlights, decoded.highlights)
        assertEquals(input.collections, decoded.collections)
        assertEquals(input.sessions, decoded.sessions)
    }

    @Test
    fun rejectsUnsupportedVersionOrMalformedJson() {
        assertThrows(IllegalArgumentException::class.java) {
            BackupCodec.decode("""{"version": 99}""")
        }
        assertThrows(IllegalArgumentException::class.java) {
            BackupCodec.decode("not json")
        }
        assertThrows(IllegalArgumentException::class.java) {
            BackupCodec.decode("""{"books": []}""")
        }
    }
}
