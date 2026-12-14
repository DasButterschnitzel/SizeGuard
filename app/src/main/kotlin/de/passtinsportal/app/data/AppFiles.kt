package de.passtinsportal.app.data

import android.content.Context
import java.io.File

/**
 * Ablageorte und Aufräum-Strategie (siehe docs/DATENSCHUTZ-TECHNIK.md):
 *
 * - Entwurf (Kopien der ausgewählten Fotos + Seitenliste): noBackupFilesDir/entwurf.
 *   Nie in Backups (zusätzlich allowBackup=false). Gelöscht bei „Neu beginnen"; Dateien, die
 *   zu keiner Seite mehr gehören, beim nächsten App-Start.
 * - Arbeitsdateien eines Exports: cacheDir/arbeit. Der Export löscht sie selbst (auch bei Abbruch);
 *   übrig gebliebene Reste (z. B. nach Absturz) beim nächsten App-Start, wenn kein Export läuft.
 * - Kamerafoto: cacheDir/kamera. Die Kamera-App schreibt genau eine Datei dorthin (Freigabe nur für diese
 *   Datei). Nach der Übernahme in den Entwurf wird sie gelöscht, Reste beim nächsten App-Start.
 * - Import einer PDF: Arbeitskopie in cacheDir/arbeit, sofort nach dem Lesen gelöscht.
 * - Fertige PDFs: „Meine PDFs" in filesDir/ablage (siehe [PdfLibrary]). Sie bleiben, bis die Person
 *   sie löscht; nicht im Backup. Abgebrochene Exporte werden beim nächsten App-Start entfernt.
 * - Originalfotos werden nur gelesen, nie verändert.
 */
class AppFiles(context: Context) {
    val draftDir: File = File(context.noBackupFilesDir, "entwurf")
    val workDir: File = File(context.cacheDir, "arbeit")
    val libraryRoot: File = File(context.filesDir, "ablage")
    val cameraDir: File = File(context.cacheDir, "kamera")

    /** Export-Ordner der Version 0.1.0 (Cache, 24 h). Wird beim Start einmalig entfernt. */
    val legacyExportDir: File = File(context.cacheDir, "export")

    fun draftFile(name: String) = File(draftDir, name)

    fun cleanWorkDir() {
        workDir.listFiles()?.forEach { it.deleteRecursively() }
    }

    /**
     * Entfernt übrig gebliebene Kamerafotos. Jüngere bleiben: Wurde die App während der Aufnahme vom
     * System beendet, kommt das Foto nach dem Neustart noch an und wird dann übernommen.
     */
    fun cleanCameraDir(now: Long = System.currentTimeMillis()) {
        cameraDir.listFiles()?.forEach { f -> if (now - f.lastModified() > CAMERA_MIN_AGE_MS) f.deleteRecursively() }
    }

    /**
     * Entfernt Entwurfsdateien, die zu keiner Seite gehören und älter als 10 Minuten sind
     * (jüngere könnten gerade importiert werden, bevor die Seitenliste gespeichert ist).
     */
    fun cleanDraft(referenced: Set<String>, now: Long = System.currentTimeMillis()) {
        draftDir.listFiles()?.forEach { f ->
            val orphan = f.name != DraftStore.INDEX_FILE && f.name !in referenced
            if (orphan && now - f.lastModified() > ORPHAN_MIN_AGE_MS) f.deleteRecursively()
        }
    }

    fun deleteDraft() {
        draftDir.listFiles()?.forEach { it.deleteRecursively() }
    }

    companion object {
        const val ORPHAN_MIN_AGE_MS = 10L * 60 * 1000
        const val CAMERA_MIN_AGE_MS = 30L * 60 * 1000
    }
}
