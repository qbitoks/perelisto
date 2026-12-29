package app.perelisto.core.data.backup

import app.perelisto.core.data.settings.SettingsBackupSnapshot
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put

data class BackupBook(
    val id: String,
    val customTitle: String?,
    val authors: String,
    val series: String?,
    val seriesIndex: Int?,
    val position: String?,
    val progress: Float,
    val lastOpenedAt: Long?,
    val finishedAt: Long?,
    val wantToRead: Boolean,
    val hiddenFromContinue: Boolean,
    val manualOrder: Int,
)

data class BackupBookmark(
    val bookId: String,
    val position: String,
    val chapterTitle: String?,
    val snippet: String,
    val progress: Float,
    val createdAt: Long,
)

data class BackupHighlight(
    val bookId: String,
    val start: String,
    val end: String,
    val text: String,
    val color: String,
    val note: String?,
    val progress: Float,
    val createdAt: Long,
)

data class BackupCollection(
    val name: String,
    val sortOrder: Int,
    val createdAt: Long,
    val bookIds: List<String>,
)

data class BackupSession(
    val bookId: String,
    val startedAt: Long,
    val durationMs: Long,
)

data class BackupData(
    val exportedAt: Long,
    val settings: SettingsBackupSnapshot?,
    val books: List<BackupBook>,
    val bookmarks: List<BackupBookmark>,
    val highlights: List<BackupHighlight>,
    val collections: List<BackupCollection>,
    val sessions: List<BackupSession>,
)

/** Encodes and decodes Perelisto local backup JSON (`version: 1`). Never includes catalog passwords. */
object BackupCodec {
    const val VERSION = 1
    const val MAX_BACKUP_BYTES = 20 * 1024 * 1024
    private val json = Json { prettyPrint = true }

    fun encode(data: BackupData): String {
        val root = buildJsonObject {
            put("version", VERSION)
            put("exportedAt", data.exportedAt)
            data.settings?.let { s ->
                put("settings", buildJsonObject {
                    put("appAppearance", s.appAppearance)
                    put("libraryLayout", s.libraryLayout)
                    put("librarySort", s.librarySort)
                    put("hiddenSystemCollections", buildJsonArray { s.hiddenSystemCollections.forEach { add(JsonPrimitive(it)) } })
                    put("volumeKeys", s.volumeKeys)
                    put("pdfInModule", s.pdfInModule)
                    put("edgeBrightness", s.edgeBrightness)
                    put("dailyGoalMinutes", s.dailyGoalMinutes)
                    put("highlightColor", s.highlightColor)
                    put("sharedReader", s.sharedReader)
                    put("bookOverrides", buildJsonObject { s.bookOverrides.forEach { (k, v) -> put(k, v) } })
                })
            }
            put("books", buildJsonArray {
                data.books.forEach { b ->
                    add(buildJsonObject {
                        put("id", b.id)
                        b.customTitle?.let { put("customTitle", it) }
                        put("authors", b.authors)
                        b.series?.let { put("series", it) }
                        b.seriesIndex?.let { put("seriesIndex", it) }
                        b.position?.let { put("position", it) }
                        put("progress", b.progress)
                        b.lastOpenedAt?.let { put("lastOpenedAt", it) }
                        b.finishedAt?.let { put("finishedAt", it) }
                        put("wantToRead", b.wantToRead)
                        put("hiddenFromContinue", b.hiddenFromContinue)
                        put("manualOrder", b.manualOrder)
                    })
                }
            })
            put("bookmarks", buildJsonArray {
                data.bookmarks.forEach { bm ->
                    add(buildJsonObject {
                        put("bookId", bm.bookId)
                        put("position", bm.position)
                        bm.chapterTitle?.let { put("chapterTitle", it) }
                        put("snippet", bm.snippet)
                        put("progress", bm.progress)
                        put("createdAt", bm.createdAt)
                    })
                }
            })
            put("highlights", buildJsonArray {
                data.highlights.forEach { h ->
                    add(buildJsonObject {
                        put("bookId", h.bookId)
                        put("start", h.start)
                        put("end", h.end)
                        put("text", h.text)
                        put("color", h.color)
                        h.note?.let { put("note", it) }
                        put("progress", h.progress)
                        put("createdAt", h.createdAt)
                    })
                }
            })
            put("collections", buildJsonArray {
                data.collections.forEach { c ->
                    add(buildJsonObject {
                        put("name", c.name)
                        put("sortOrder", c.sortOrder)
                        put("createdAt", c.createdAt)
                        put("bookIds", buildJsonArray { c.bookIds.forEach { add(JsonPrimitive(it)) } })
                    })
                }
            })
            put("sessions", buildJsonArray {
                data.sessions.forEach { s ->
                    add(buildJsonObject {
                        put("bookId", s.bookId)
                        put("startedAt", s.startedAt)
                        put("durationMs", s.durationMs)
                    })
                }
            })
        }
        return json.encodeToString(JsonObject.serializer(), root)
    }

    fun decode(text: String): BackupData {
        require(text.length <= MAX_BACKUP_BYTES) { "Backup file is too large" }
        val root = runCatching { Json.parseToJsonElement(text).jsonObject }
            .getOrElse { throw IllegalArgumentException("Not a valid Perelisto backup file", it) }
        val version = root.int("version") ?: throw IllegalArgumentException("Missing backup version")
        require(version == VERSION) { "Unsupported backup version: $version" }
        val settings = root["settings"]?.asObjOrNull()?.let { s ->
            SettingsBackupSnapshot(
                appAppearance = s.str("appAppearance") ?: SettingsBackupSnapshot().appAppearance,
                libraryLayout = s.str("libraryLayout") ?: SettingsBackupSnapshot().libraryLayout,
                librarySort = s.str("librarySort") ?: SettingsBackupSnapshot().librarySort,
                hiddenSystemCollections = s.strList("hiddenSystemCollections"),
                volumeKeys = s.bool("volumeKeys") ?: true,
                pdfInModule = s.bool("pdfInModule") ?: true,
                edgeBrightness = s.bool("edgeBrightness") ?: false,
                dailyGoalMinutes = s.int("dailyGoalMinutes") ?: SettingsBackupSnapshot().dailyGoalMinutes,
                highlightColor = s.str("highlightColor") ?: "yellow",
                sharedReader = s.str("sharedReader").orEmpty(),
                bookOverrides = s["bookOverrides"]?.asObjOrNull()
                    ?.mapNotNull { (k, v) -> v.asStrOrNull()?.let { k to it } }
                    ?.toMap()
                    .orEmpty(),
            )
        }
        val books = root.arr("books").mapNotNull { el ->
            val o = el.asObjOrNull() ?: return@mapNotNull null
            val id = o.str("id")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            BackupBook(
                id = id,
                customTitle = o.str("customTitle"),
                authors = o.str("authors").orEmpty(),
                series = o.str("series"),
                seriesIndex = o.int("seriesIndex"),
                position = o.str("position"),
                progress = (o.flt("progress") ?: 0f).coerceIn(0f, 1f),
                lastOpenedAt = o.lng("lastOpenedAt"),
                finishedAt = o.lng("finishedAt"),
                wantToRead = o.bool("wantToRead") ?: false,
                hiddenFromContinue = o.bool("hiddenFromContinue") ?: false,
                manualOrder = o.int("manualOrder") ?: 0,
            )
        }
        val bookmarks = root.arr("bookmarks").mapNotNull { el ->
            val o = el.asObjOrNull() ?: return@mapNotNull null
            val bookId = o.str("bookId") ?: return@mapNotNull null
            val pos = o.str("position") ?: return@mapNotNull null
            BackupBookmark(bookId, pos, o.str("chapterTitle"), o.str("snippet").orEmpty(), (o.flt("progress") ?: 0f).coerceIn(0f, 1f), o.lng("createdAt") ?: 0L)
        }
        val highlights = root.arr("highlights").mapNotNull { el ->
            val o = el.asObjOrNull() ?: return@mapNotNull null
            val bookId = o.str("bookId") ?: return@mapNotNull null
            val start = o.str("start") ?: return@mapNotNull null
            val end = o.str("end") ?: return@mapNotNull null
            BackupHighlight(bookId, start, end, o.str("text").orEmpty(), o.str("color") ?: "yellow", o.str("note"), (o.flt("progress") ?: 0f).coerceIn(0f, 1f), o.lng("createdAt") ?: 0L)
        }
        val collections = root.arr("collections").mapNotNull { el ->
            val o = el.asObjOrNull() ?: return@mapNotNull null
            val name = o.str("name")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
            BackupCollection(name, o.int("sortOrder") ?: 0, o.lng("createdAt") ?: System.currentTimeMillis(), o.strList("bookIds"))
        }
        val sessions = root.arr("sessions").mapNotNull { el ->
            val o = el.asObjOrNull() ?: return@mapNotNull null
            val bookId = o.str("bookId") ?: return@mapNotNull null
            val startedAt = o.lng("startedAt") ?: return@mapNotNull null
            val durationMs = o.lng("durationMs")?.takeIf { it > 0L } ?: return@mapNotNull null
            BackupSession(bookId, startedAt, durationMs)
        }
        return BackupData(
            exportedAt = root.lng("exportedAt") ?: 0L,
            settings = settings,
            books = books,
            bookmarks = bookmarks,
            highlights = highlights,
            collections = collections,
            sessions = sessions,
        )
    }

    private fun JsonElement.asObjOrNull(): JsonObject? = this as? JsonObject
    private fun JsonElement.asStrOrNull(): String? = (this as? JsonPrimitive)?.takeIf { it.isString }?.content
    private fun JsonObject.str(key: String): String? = this[key]?.takeIf { it !is JsonNull }?.asStrOrNull()
    private fun JsonObject.int(key: String): Int? = this[key]?.takeIf { it !is JsonNull }?.jsonPrimitive?.intOrNull
    private fun JsonObject.lng(key: String): Long? = this[key]?.takeIf { it !is JsonNull }?.jsonPrimitive?.longOrNull
    private fun JsonObject.flt(key: String): Float? = this[key]?.takeIf { it !is JsonNull }?.jsonPrimitive?.floatOrNull
    private fun JsonObject.bool(key: String): Boolean? = this[key]?.takeIf { it !is JsonNull }?.jsonPrimitive?.booleanOrNull
    private fun JsonObject.arr(key: String): List<JsonElement> = (this[key] as? JsonArray)?.toList().orEmpty()
    private fun JsonObject.strList(key: String): List<String> = arr(key).mapNotNull { it.asStrOrNull() }
}
