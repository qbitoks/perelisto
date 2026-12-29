package app.perelisto.feature.reader

import app.perelisto.core.data.db.BookmarkEntity
import app.perelisto.core.data.db.HighlightEntity
import app.perelisto.core.model.Position
import org.junit.Assert.assertEquals
import org.junit.Test

class AnnotationsExportTest {

    private val labels = ExportLabels(
        bookmarksTitle = "Закладки",
        highlightsTitle = "Выделенное",
        untitled = "Без заголовка",
        pageLabel = { "с. $it" },
    )

    @Test
    fun formatsHighlightsNotesAndBookmarksIntoMarkdown() {
        val bookmarks = listOf(
            BookmarkEntity(1L, "b1", Position(0, 0, 0).encode(), "Пролог", "", 0.05f, 100L),
            BookmarkEntity(2L, "b1", Position(1, 0, 0).encode(), null, "", 0.20f, 200L),
        )
        val highlights = listOf(
            HighlightEntity(1L, "b1", Position(0, 2, 0).encode(), Position(0, 2, 20).encode(), "Первая строка\nВторая строка", "yellow", "Важная мысль", 0.1f, 150L),
        )

        val md = formatAnnotationsMarkdown(
            title = "Дюна",
            author = "Фрэнк Герберт",
            bookmarks = bookmarks,
            highlights = highlights,
            pageOf = { pos -> if (pos.chapter == 0) 12 else null },
            labels = labels,
        )

        val expected = """
            # Дюна
            Фрэнк Герберт

            ## Выделенное

            > Первая строка
            > Вторая строка

            Важная мысль
            — с. 12

            ## Закладки

            - Пролог (с. 12)
            - Без заголовка
        """.trimIndent() + "\n"

        assertEquals(expected, md)
    }
}
