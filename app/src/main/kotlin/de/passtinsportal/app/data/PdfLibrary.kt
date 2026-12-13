package de.passtinsportal.app.data

import de.passtinsportal.core.FileNames
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.UUID

/** Eine fertige, geprüfte PDF in „Meine PDFs". */
data class SavedPdf(
    val id: String,
    val file: File,
    val pageCount: Int,
    val limitBytes: Long,
    val createdAt: Long,
) {
    val name: String get() = file.name
    val sizeBytes: Long get() = file.length()
}

/**
 * „Meine PDFs": Jede erfolgreich erstellte PDF bleibt lokal liegen, bis die Person sie löscht –
 * zum späteren erneuten Teilen oder Speichern, wie eine kleine Mappe auf dem Gerät.
 *
 * Ablage: `filesDir/ablage/<Zeit>-<Zufall>/<Name>.pdf` plus `info.json`. Ein eigener Ordner je PDF:
 * gleiche Dateinamen kollidieren nie, und eine gerade geteilte Datei wird nie überschrieben.
 * Erst `info.json` macht einen Eintrag sichtbar. Ordner ohne `info.json` sind abgebrochene oder
 * fehlgeschlagene Exporte; sie werden beim App-Start entfernt (siehe [cleanIncomplete]).
 *
 * Nicht im Backup: `allowBackup=false`, und die dataExtractionRules schließen den Bereich „file"
 * für Cloud-Backup und Geräteübertragung aus.
 */
class PdfLibrary(val root: File) {

    /** Neuer, leerer Eintragsordner; die zurückgegebene Datei existiert noch nicht. */
    fun newEntryFile(fileName: String, now: Long = System.currentTimeMillis()): File {
        val dir = File(root, "$now-${UUID.randomUUID().toString().take(8)}")
        dir.mkdirs()
        return File(dir, fileName)
    }

    /** Macht eine fertige, geprüfte PDF als Eintrag sichtbar. */
    @Throws(IOException::class)
    fun complete(file: File, pageCount: Int, limitBytes: Long, now: Long = System.currentTimeMillis()): SavedPdf {
        val dir = file.parentFile ?: throw IOException("Kein Ordner")
        writeInfo(dir, file.name, pageCount, limitBytes, now)
        return SavedPdf(dir.name, file, pageCount, limitBytes, now)
    }

    /** Alle Einträge, neueste zuerst. Defekte Einträge werden übersprungen, nicht gelöscht. */
    fun list(): List<SavedPdf> = root.listFiles().orEmpty()
        .filter { it.isDirectory }
        .mapNotNull { read(it) }
        .sortedByDescending { it.createdAt }

    fun totalBytes(entries: List<SavedPdf> = list()): Long = entries.sumOf { it.sizeBytes }

    /**
     * Benennt die PDF um (Dateiname wird wie beim Erstellen bereinigt). Gibt den neuen Eintrag
     * zurück oder null, wenn das Umbenennen nicht geklappt hat.
     */
    fun rename(entry: SavedPdf, newBaseName: String, defaultBase: String = FileNames.DEFAULT_BASE): SavedPdf? {
        val newName = FileNames.sanitize(newBaseName, defaultBase)
        if (newName == entry.name) return entry
        val dir = entry.file.parentFile ?: return null
        val target = File(dir, newName)
        if (target.exists() || !entry.file.renameTo(target)) return null
        return try {
            writeInfo(dir, newName, entry.pageCount, entry.limitBytes, entry.createdAt)
            entry.copy(file = target)
        } catch (e: IOException) {
            target.renameTo(entry.file)
            null
        }
    }

    fun delete(entry: SavedPdf): Boolean {
        val dir = entry.file.parentFile ?: return false
        if (dir.parentFile != root) return false
        return dir.deleteRecursively()
    }

    fun deleteAll() {
        root.listFiles()?.forEach { it.deleteRecursively() }
    }

    /**
     * Entfernt Ordner ohne `info.json` (abgebrochene/fehlgeschlagene Exporte, z. B. nach einem
     * Absturz). Nur beim App-Start aufrufen, wenn sicher kein Export läuft; zusätzlich werden
     * Ordner jünger als [minAgeMs] geschont.
     */
    fun cleanIncomplete(now: Long = System.currentTimeMillis(), minAgeMs: Long = AppFiles.ORPHAN_MIN_AGE_MS) {
        root.listFiles()?.forEach { dir ->
            if (!dir.isDirectory) {
                dir.delete()
                return@forEach
            }
            val created = dir.name.substringBefore('-').toLongOrNull() ?: dir.lastModified()
            if (!File(dir, INFO_FILE).exists() && now - created > minAgeMs) dir.deleteRecursively()
        }
    }

    private fun read(dir: File): SavedPdf? = try {
        val info = File(dir, INFO_FILE)
        if (!info.exists()) {
            null
        } else {
            val o = JSONObject(info.readText())
            val file = File(dir, o.getString("file"))
            if (!file.isFile || file.parentFile != dir) null
            else SavedPdf(dir.name, file, o.getInt("pages"), o.getLong("limitBytes"), o.getLong("created"))
        }
    } catch (e: Exception) {
        null
    }

    private fun writeInfo(dir: File, fileName: String, pageCount: Int, limitBytes: Long, createdAt: Long) {
        val json = JSONObject().apply {
            put("version", 1)
            put("file", fileName)
            put("pages", pageCount)
            put("limitBytes", limitBytes)
            put("created", createdAt)
        }.toString()
        val tmp = File(dir, "$INFO_FILE.tmp")
        tmp.writeText(json)
        if (!tmp.renameTo(File(dir, INFO_FILE))) throw IOException("info.json nicht geschrieben")
    }

    companion object {
        const val INFO_FILE = "info.json"
    }
}
