package de.passtinsportal.app

import android.app.Application
import de.passtinsportal.app.data.AppFiles
import de.passtinsportal.app.data.DraftStore
import de.passtinsportal.app.data.PdfLibrary
import de.passtinsportal.app.data.Thumbnails
import de.passtinsportal.app.export.PdfBackend
import de.passtinsportal.app.export.SystemPdfBackend
import kotlin.concurrent.thread

open class PasstInsPortalApp : Application() {
    /** Prüfen und Anzeigen fertiger PDFs; in Tests ersetzbar (Robolectric hat keinen PdfRenderer). */
    open val pdfBackend: PdfBackend get() = SystemPdfBackend

    lateinit var files: AppFiles
        private set
    lateinit var thumbnails: Thumbnails
        private set
    lateinit var library: PdfLibrary
        private set

    override fun onCreate() {
        super.onCreate()
        files = AppFiles(this)
        thumbnails = Thumbnails(files)
        library = PdfLibrary(files.libraryRoot)
        // Aufräumen beim Start: Es läuft noch kein Export, also dürfen Arbeitsreste weg.
        thread(name = "aufraeumen", priority = Thread.MIN_PRIORITY) {
            try {
                files.cleanWorkDir()
                files.cleanCameraDir()
                library.cleanIncomplete()
                files.legacyExportDir.deleteRecursively()
                val referenced = DraftStore(files).load().pages.map { it.fileName }.toSet()
                files.cleanDraft(referenced)
            } catch (e: Exception) {
                // Aufräumen ist best effort; beim nächsten Start wird es erneut versucht.
            }
        }
    }
}
