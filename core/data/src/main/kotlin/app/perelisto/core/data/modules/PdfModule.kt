package app.perelisto.core.data.modules

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.content.FileProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Perelisto ↔ Perelisto Документы (`documents/` in qbitoks/perelisto-modules, GPL-3.0, a separate app).
 * Perelisto starts it with [ACTION_OPEN], a read-only `content://` book and the extras below; the module reports
 * the page back through Perelisto's provider ([AUTHORITY], method [METHOD_POSITION]), which only apps signed
 * with Perelisto's key may call ([PERMISSION]). Names are stable API: the module has its own copy.
 */
object PdfModule {
    const val PACKAGE = "app.perelisto.documents"
    const val ACTION_OPEN = "app.perelisto.action.OPEN_PDF"
    const val EXTRA_BOOK_ID = "app.perelisto.extra.BOOK_ID"
    /** Zero-based page to open. */
    const val EXTRA_PAGE = "app.perelisto.extra.PAGE"
    const val EXTRA_TITLE = "app.perelisto.extra.TITLE"
    /** `auto`, `light` or `dark`: Perelisto's appearance setting. */
    const val EXTRA_APPEARANCE = "app.perelisto.extra.APPEARANCE"

    const val AUTHORITY = "app.perelisto.reading"
    /** `call(METHOD_POSITION, bookId, {page, pages})`: saves the reading position of a PDF. */
    const val METHOD_POSITION = "position"
    const val KEY_PAGE = "page"
    const val KEY_PAGES = "pages"
    const val PERMISSION = "app.perelisto.permission.READING"
}

/** Opens PDF and DjVu books in Perelisto Документы when it is installed and signed with Perelisto's key. */
@Singleton
class PdfModuleLauncher @Inject constructor(@ApplicationContext private val context: Context) {
    /** Installed and signed like Perelisto: anything else under that package name never gets a book. */
    fun available(): Boolean = runCatching {
        context.packageManager.getPackageInfo(PdfModule.PACKAGE, 0)
        context.packageManager.checkSignatures(context.packageName, PdfModule.PACKAGE) == PackageManager.SIGNATURE_MATCH
    }.getOrDefault(false)

    /** [file] is a PDF, or a DjVu when [djvu]: the module tells them apart by the MIME type. */
    fun intent(bookId: String, file: File, page: Int, title: String, appearance: String, djvu: Boolean = false): Intent {
        val uri = FileProvider.getUriForFile(context, context.packageName + ".files", file)
        return Intent(PdfModule.ACTION_OPEN)
            .setPackage(PdfModule.PACKAGE)
            .setDataAndType(uri, if (djvu) "image/vnd.djvu" else "application/pdf")
            .putExtra(PdfModule.EXTRA_BOOK_ID, bookId)
            .putExtra(PdfModule.EXTRA_PAGE, page)
            .putExtra(PdfModule.EXTRA_TITLE, title)
            .putExtra(PdfModule.EXTRA_APPEARANCE, appearance)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            .also { it.clipData = ClipData.newRawUri(title, uri) }
    }
}
