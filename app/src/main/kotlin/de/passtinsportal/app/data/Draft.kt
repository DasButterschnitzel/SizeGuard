package de.passtinsportal.app.data

import de.passtinsportal.app.export.BitmapLoader
import de.passtinsportal.core.ColorMode
import de.passtinsportal.core.ImageFormat
import de.passtinsportal.core.FileNames
import de.passtinsportal.core.PageFormat
import de.passtinsportal.core.Quad
import de.passtinsportal.core.SizeLimit
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Eine Seite im Entwurf.
 * @param fileName lokale Kopie in [AppFiles.draftDir]
 * @param uprightWidth/uprightHeight Maße nach EXIF-Ausrichtung, vor Drehung durch die Person
 * @param crop Zuschnitt mit Entzerrung, bezogen auf das angezeigte (gedrehte) Foto; null = ganzes Foto
 */
data class DraftPage(
    val id: String,
    val fileName: String,
    val displayName: String,
    val rotation: Int,
    val format: ImageFormat,
    val uprightWidth: Int,
    val uprightHeight: Int,
    val crop: Quad? = null,
) {
    /** Maße des Fotos so, wie es angezeigt wird (nach der Drehung durch die Person), ohne Zuschnitt. */
    val displayWidth: Int get() = if (BitmapLoader.normalize(rotation) % 180 == 0) uprightWidth else uprightHeight
    val displayHeight: Int get() = if (BitmapLoader.normalize(rotation) % 180 == 0) uprightHeight else uprightWidth

    val isLandscape: Boolean
        get() {
            val (w, h) = crop?.outputSize(displayWidth, displayHeight) ?: (displayWidth to displayHeight)
            return w > h
        }
}

data class Draft(
    val pages: List<DraftPage> = emptyList(),
    val limit: SizeLimit = SizeLimit.DEFAULT,
    val fileBaseName: String = FileNames.DEFAULT_BASE,
    val pageFormat: PageFormat = PageFormat.A4,
    val colorMode: ColorMode = ColorMode.COLOR,
)

/** Speichert den Entwurf als kleine JSON-Datei neben den Fotokopien (nicht im Backup). */
class DraftStore(private val files: AppFiles) {

    private val index get() = File(files.draftDir, INDEX_FILE)

    /**
     * [defaultName]: Dateiname für einen neuen Entwurf, in der Sprache des Geräts.
     * [defaultFormat]: Seitenformat für einen neuen Entwurf (nach Region: Letter in den USA, sonst A4).
     */
    fun load(defaultName: String = FileNames.DEFAULT_BASE, defaultFormat: PageFormat = PageFormat.A4): Draft = try {
        if (!index.exists()) Draft(fileBaseName = defaultName, pageFormat = defaultFormat)
        else parse(index.readText(), defaultName, defaultFormat)
    } catch (e: Exception) {
        Draft(fileBaseName = defaultName, pageFormat = defaultFormat)
    }

    fun save(draft: Draft) {
        files.draftDir.mkdirs()
        val tmp = File(files.draftDir, "$INDEX_FILE.tmp")
        tmp.writeText(serialize(draft))
        tmp.renameTo(index)
    }

    companion object {
        const val INDEX_FILE = "entwurf.json"

        fun serialize(draft: Draft): String = JSONObject().apply {
            put("version", 1)
            put("limitBytes", draft.limit.limitBytes)
            put("name", draft.fileBaseName)
            put("pageFormat", draft.pageFormat.name)
            put("colorMode", draft.colorMode.name)
            put("pages", JSONArray().apply {
                draft.pages.forEach { p ->
                    put(JSONObject().apply {
                        put("id", p.id); put("file", p.fileName); put("name", p.displayName)
                        put("rotation", p.rotation); put("format", p.format.name)
                        put("w", p.uprightWidth); put("h", p.uprightHeight)
                        p.crop?.let { q -> put("crop", JSONArray().apply { q.toList().forEach { v -> put(v) } }) }
                    })
                }
            })
        }.toString()

        fun parse(text: String, defaultName: String = FileNames.DEFAULT_BASE, defaultFormat: PageFormat = PageFormat.A4): Draft {
            val o = JSONObject(text)
            val arr = o.getJSONArray("pages")
            val pages = (0 until arr.length()).map { i ->
                val p = arr.getJSONObject(i)
                DraftPage(
                    id = p.getString("id"), fileName = p.getString("file"), displayName = p.getString("name"),
                    rotation = p.getInt("rotation"),
                    format = runCatching { ImageFormat.valueOf(p.getString("format")) }.getOrDefault(ImageFormat.UNKNOWN),
                    uprightWidth = p.getInt("w"), uprightHeight = p.getInt("h"),
                    crop = p.optJSONArray("crop")?.let { a -> Quad.fromList((0 until a.length()).map { a.optDouble(it) }) },
                )
            }
            val limit = runCatching { SizeLimit(o.getLong("limitBytes")) }.getOrDefault(SizeLimit.DEFAULT)
            val format = PageFormat.parse(o.optString("pageFormat", ""), defaultFormat)
            val color = ColorMode.parse(o.optString("colorMode", ""))
            return Draft(pages, limit, o.optString("name", defaultName), format, color)
        }
    }
}
