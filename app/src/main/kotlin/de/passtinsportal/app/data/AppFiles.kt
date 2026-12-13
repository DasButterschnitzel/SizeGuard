package de.passtinsportal.app.data

import android.content.Context
import java.io.File
import java.util.UUID

/**
 * Ablageorte und Aufräum-Strategie (siehe docs/DATENSCHUTZ-TECHNIK.md):
 *
 * - Entwurf (Kopien der ausgewählten Fotos + Seitenliste): noBackupFilesDir/entwurf.
 *   Nie in Backups (zusätzlich allowBackup=false). Gelöscht bei „Neu beginnen"; Dateien, die
 *   zu keiner Seite mehr gehören, beim nächsten App-Start.
 * - Arbeitsdateien eines Exports: cacheDir/arbeit. Der Export löscht sie selbst (auch bei Abbruch);
 *   übrig gebliebene Reste (z. B. nach Absturz) beim nächsten App-Start, wenn kein Export läuft.
 * - Fertige PDFs: cacheDir/export/<eindeutig>/<Name>.pdf – eigener Ordner je Export, damit ein
 *   gleicher Dateiname nie eine gerade geteilte Datei überschreibt. Gelöscht beim App-Start, wenn
 *   älter als 24 Stunden und nicht das aktuell angezeigte Ergebnis. Die 24 Stunden schützen
 *   Dateien, die eine andere App nach dem Teilen noch verzögert liest.
 * - Originalfotos werden nur gelesen, nie verändert.
 */
class AppFiles(context: Context) {
    val draftDir: File = File(context.noBackupFilesDir, "entwurf")
    val workDir: File = File(context.cacheDir, "arbeit")
    val exportRoot: File = File(context.cacheDir, "export")

    fun draftFile(name: String) = File(draftDir, name)

    /** Neuer, eindeutiger Ort für eine fertige PDF mit dem gewünschten Dateinamen. */
    fun newExportFile(fileName: String, now: Long = System.currentTimeMillis()): File {
        val dir = File(exportRoot, "$now-${UUID.randomUUID().toString().take(8)}")
        dir.mkdirs()
        return File(dir, fileName)
    }

    fun cleanWorkDir() {
        workDir.listFiles()?.forEach { it.deleteRecursively() }
    }

    /** Löscht Export-Ordner älter als [maxAgeMs], außer dem von [keep]. */
    fun cleanExports(keep: File?, now: Long = System.currentTimeMillis(), maxAgeMs: Long = EXPORT_MAX_AGE_MS) {
        val keepDir = keep?.parentFile
        exportRoot.listFiles()?.forEach { dir ->
            if (dir == keepDir) return@forEach
            val created = dir.name.substringBefore('-').toLongOrNull() ?: dir.lastModified()
            if (now - created > maxAgeMs) dir.deleteRecursively()
        }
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
        const val EXPORT_MAX_AGE_MS = 24L * 60 * 60 * 1000
        const val ORPHAN_MIN_AGE_MS = 10L * 60 * 1000
    }
}
