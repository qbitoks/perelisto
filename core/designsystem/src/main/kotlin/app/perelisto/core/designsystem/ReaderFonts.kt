package app.perelisto.core.designsystem

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.annotation.FontRes
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.res.ResourcesCompat
import app.perelisto.core.layout.TypefaceProvider
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import androidx.compose.ui.text.font.Font as ComposeFont

/** Reading fonts bundled with the app (all SIL OFL, all with Cyrillic). */
enum class ReaderFont(val key: String, val displayName: String, @FontRes val family: Int?) {
    Literata("literata", "Literata", R.font.literata),
    PtSerif("pt_serif", "PT Serif", R.font.pt_serif),
    SourceSerif("source_serif", "Source Serif", R.font.source_serif),
    Lora("lora", "Lora", R.font.lora),
    Inter("inter", "Inter", R.font.inter),
    System("system", "System", null);

    /** Compose family used to preview the font name in the font picker. */
    val composeFamily: FontFamily
        get() = when (this) {
            Literata -> FontFamily(ComposeFont(R.font.literata_regular_400), ComposeFont(R.font.literata_regular_700, FontWeight.Bold), ComposeFont(R.font.literata_italic_400, FontWeight.Normal, FontStyle.Italic))
            PtSerif -> FontFamily(ComposeFont(R.font.pt_serif_regular_400), ComposeFont(R.font.pt_serif_regular_700, FontWeight.Bold))
            SourceSerif -> FontFamily(ComposeFont(R.font.source_serif_regular_400), ComposeFont(R.font.source_serif_regular_600, FontWeight.SemiBold), ComposeFont(R.font.source_serif_regular_700, FontWeight.Bold))
            Lora -> FontFamily(ComposeFont(R.font.lora_regular_400), ComposeFont(R.font.lora_regular_700, FontWeight.Bold))
            Inter -> FontFamily(interFont(FontWeight.Normal), interFont(FontWeight.Bold), ComposeFont(R.font.inter_italic_400, FontWeight.Normal, FontStyle.Italic))
            System -> FontFamily.Default
        }

    companion object {
        fun of(key: String): ReaderFont = entries.firstOrNull { it.key == key } ?: Literata

        /** Resolves a built-in or user-imported [CustomFonts] key to a Compose [FontFamily]. */
        fun composeFamily(context: Context, key: String): FontFamily =
            CustomFonts.composeFamily(context, key) ?: of(key).composeFamily
    }
}

/** A user-imported TTF/OTF font stored in `files/fonts/`. */
data class CustomFontItem(val key: String, val displayName: String, val file: File)

/** Manages user-imported reading fonts in `files/fonts/` (key format: `custom:<filename>`). */
object CustomFonts {
    const val PREFIX = "custom:"
    const val MAX_FONT_BYTES = 15L * 1024 * 1024
    private val validExtensions = setOf("ttf", "otf")

    fun isCustom(key: String): Boolean = key.startsWith(PREFIX)

    fun dir(context: Context): File = File(context.filesDir, "fonts").apply { mkdirs() }

    fun list(context: Context): List<CustomFontItem> = dir(context)
        .listFiles { f -> f.isFile && f.extension.lowercase() in validExtensions }
        .orEmpty()
        .sortedBy { it.name.lowercase() }
        .map { CustomFontItem("$PREFIX${it.name}", displayNameForFile(it.name), it) }

    fun fileFor(context: Context, key: String): File? {
        if (!isCustom(key)) return null
        val name = key.removePrefix(PREFIX)
        if (name.isBlank() || '/' in name || '\\' in name || ".." in name) return null
        return File(dir(context), name)
    }

    fun displayNameForFile(fileName: String): String = fileName
        .substringBeforeLast('.')
        .replace(Regex("[_\\-]+"), " ")
        .trim()
        .ifEmpty { fileName }

    fun typeface(context: Context, key: String): Typeface? {
        val file = fileFor(context, key)?.takeIf { it.isFile } ?: return null
        return runCatching { Typeface.createFromFile(file) }.getOrNull()
    }

    fun composeFamily(context: Context, key: String): FontFamily? {
        val file = fileFor(context, key)?.takeIf { it.isFile } ?: return null
        return runCatching { FontFamily(ComposeFont(file)) }.getOrNull()
    }

    /** True when [head] starts with TTF (`00 01 00 00` / `true`), OTF (`OTTO`) or TTC (`ttcf`) magic. */
    fun hasFontMagic(head: ByteArray): Boolean {
        if (head.size < 4) return false
        val b0 = head[0].toInt() and 0xFF
        val b1 = head[1].toInt() and 0xFF
        val b2 = head[2].toInt() and 0xFF
        val b3 = head[3].toInt() and 0xFF
        return (b0 == 0x00 && b1 == 0x01 && b2 == 0x00 && b3 == 0x00) ||
            (b0 == 'O'.code && b1 == 'T'.code && b2 == 'T'.code && b3 == 'O'.code) ||
            (b0 == 't'.code && b1 == 'r'.code && b2 == 'u'.code && b3 == 'e'.code) ||
            (b0 == 't'.code && b1 == 't'.code && b2 == 'c'.code && b3 == 'f'.code)
    }

    /** Sanitizes a user file name into a safe `<slug>.<ext>` name. */
    fun sanitizeFileName(rawName: String, isOtf: Boolean): String {
        val ext = when (rawName.substringAfterLast('.', "").lowercase()) {
            "otf" -> "otf"
            "ttf" -> "ttf"
            else -> if (isOtf) "otf" else "ttf"
        }
        val base = rawName.substringBeforeLast('.')
            .replace(Regex("[^\\p{L}\\p{N}_\\- ]+"), "")
            .trim()
            .replace(Regex("\\s+"), "_")
            .take(48)
            .ifEmpty { "Font_${System.currentTimeMillis() % 10000}" }
        return "$base.$ext"
    }

    /** Copies and validates a font file from [uri]; returns null when invalid or unreadable. */
    fun importFont(context: Context, uri: Uri): CustomFontItem? {
        val targetDir = dir(context)
        val tmp = File.createTempFile("font_import", ".tmp", context.cacheDir)
        try {
            val input = context.contentResolver.openInputStream(uri) ?: return null
            val head = ByteArray(4)
            var headLen = 0
            var total = 0L
            input.use { src ->
                tmp.outputStream().use { out ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = src.read(buf)
                        if (n < 0) break
                        if (headLen < 4) {
                            val take = minOf(4 - headLen, n)
                            System.arraycopy(buf, 0, head, headLen, take)
                            headLen += take
                        }
                        total += n
                        if (total > MAX_FONT_BYTES) return null
                        out.write(buf, 0, n)
                    }
                }
            }
            if (headLen < 4 || !hasFontMagic(head)) return null
            val loaded = runCatching { Typeface.createFromFile(tmp) }.getOrNull() ?: return null
            if (loaded === Typeface.DEFAULT) return null
            val isOtf = head[0].toInt() == 'O'.code
            val rawName = displayName(context, uri) ?: "Font"
            val safe = sanitizeFileName(rawName, isOtf)
            val dest = File(targetDir, safe)
            if (!tmp.renameTo(dest)) tmp.copyTo(dest, overwrite = true)
            return CustomFontItem("$PREFIX${dest.name}", displayNameForFile(dest.name), dest)
        } finally {
            tmp.delete()
        }
    }

    fun delete(context: Context, key: String): Boolean = fileFor(context, key)?.delete() == true

    private fun displayName(context: Context, uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        }
    }.getOrNull() ?: uri.lastPathSegment?.substringAfterLast('/')
}

class ResourceTypefaceProvider(private val context: Context) : TypefaceProvider {
    private val cache = ConcurrentHashMap<String, Typeface>()

    override fun typeface(font: String): Typeface {
        if (CustomFonts.isCustom(font)) {
            val file = CustomFonts.fileFor(context, font)
            if (file == null || !file.isFile) {
                cache.remove(font)
                return Typeface.DEFAULT
            }
            return cache.getOrPut(font) { CustomFonts.typeface(context, font) ?: Typeface.DEFAULT }
        }
        return cache.getOrPut(font) {
            ReaderFont.of(font).family?.let { ResourcesCompat.getFont(context, it) } ?: Typeface.DEFAULT
        }
    }
}
