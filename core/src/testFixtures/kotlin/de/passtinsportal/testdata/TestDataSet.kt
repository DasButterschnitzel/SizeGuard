package de.passtinsportal.testdata

import de.passtinsportal.testdata.SyntheticDocuments.Kind
import java.io.File

/**
 * Der synthetische Testdatensatz. Wird beim ersten Zugriff erzeugt und zwischengespeichert
 * (Erzeugung großer Fotos dauert ein paar Sekunden). Inhalte sind deterministisch (feste Seeds).
 */
object TestDataSet {

    data class Item(val name: String, val description: String, val make: () -> ByteArray)

    /** Handykamera 12 MP, Hochformat-Aufnahme. */
    const val PHOTO_LONG = 4032
    const val PHOTO_SHORT = 3024

    val items: List<Item> = listOf(
        Item("foto1_entgelt_exif6.jpg", "Hochformat-Dokument, Sensor quer gespeichert, EXIF-Ausrichtung 6, GPS + Kameradaten") {
            val upright = SyntheticDocuments.photograph(SyntheticDocuments.document(Kind.ENTGELT, 1), PHOTO_SHORT, PHOTO_LONG, seed = 11)
            TestJpeg.withExif(TestJpeg.encodeJpeg(TestJpeg.storeForOrientation(upright, 6), 92), orientation = 6)
        },
        Item("foto2_kontoauszug_quer.jpg", "Querformat-Tabelle, EXIF-Ausrichtung 1, GPS + Kameradaten") {
            val upright = SyntheticDocuments.photograph(SyntheticDocuments.document(Kind.KONTOAUSZUG, 2, landscape = true), PHOTO_LONG, PHOTO_SHORT, seed = 22, tiltDegrees = -1.2)
            TestJpeg.withExif(TestJpeg.encodeJpeg(upright, 92), orientation = 1)
        },
        Item("foto3_miete_exif3.jpg", "Hochformat-Dokument, kopfüber gespeichert, EXIF-Ausrichtung 3") {
            val upright = SyntheticDocuments.photograph(SyntheticDocuments.document(Kind.MIETE, 3), PHOTO_SHORT, PHOTO_LONG, seed = 33, tiltDegrees = 0.7)
            TestJpeg.withExif(TestJpeg.encodeJpeg(TestJpeg.storeForOrientation(upright, 3), 92), orientation = 3)
        },
        Item("foto4_entgelt_exif8.jpg", "Hochformat-Dokument, EXIF-Ausrichtung 8") {
            val upright = SyntheticDocuments.photograph(SyntheticDocuments.document(Kind.ENTGELT, 4), PHOTO_SHORT, PHOTO_LONG, seed = 44, tiltDegrees = 2.5)
            TestJpeg.withExif(TestJpeg.encodeJpeg(TestJpeg.storeForOrientation(upright, 8), 92), orientation = 8)
        },
        Item("foto5_kontoauszug_exif6.jpg", "Hochformat-Kontoauszug, EXIF-Ausrichtung 6, leicht schief") {
            val upright = SyntheticDocuments.photograph(SyntheticDocuments.document(Kind.KONTOAUSZUG, 5), PHOTO_SHORT, PHOTO_LONG, seed = 56, tiltDegrees = -1.6)
            TestJpeg.withExif(TestJpeg.encodeJpeg(TestJpeg.storeForOrientation(upright, 6), 92), orientation = 6)
        },
        Item("foto6_miete_exif1.jpg", "Hochformat-Dokument, EXIF-Ausrichtung 1") {
            val upright = SyntheticDocuments.photograph(SyntheticDocuments.document(Kind.MIETE, 6), PHOTO_SHORT, PHOTO_LONG, seed = 66, tiltDegrees = 1.1)
            TestJpeg.withExif(TestJpeg.encodeJpeg(upright, 92), orientation = 1)
        },
        Item("foto7_entgelt_exif6.jpg", "Hochformat-Dokument, EXIF-Ausrichtung 6, stärker schief") {
            val upright = SyntheticDocuments.photograph(SyntheticDocuments.document(Kind.ENTGELT, 7), PHOTO_SHORT, PHOTO_LONG, seed = 77, tiltDegrees = 3.0)
            TestJpeg.withExif(TestJpeg.encodeJpeg(TestJpeg.storeForOrientation(upright, 6), 92), orientation = 6)
        },
        Item("screenshot_transparent.png", "PNG 1080×2400 mit transparentem Hintergrund") {
            TestJpeg.encodePng(SyntheticDocuments.transparentScreenshot(1080, 2400, 5))
        },
        Item("riesig_50mp.jpg", "Dokumentfoto 6120×8160 (50 MP), Speicher-/Dekodiertest") {
            val upright = SyntheticDocuments.photograph(SyntheticDocuments.document(Kind.MIETE, 5), 6120, 8160, seed = 55)
            TestJpeg.encodeJpeg(upright, 90)
        },
        Item("kaputt_abgeschnitten.jpg", "JPEG nach 60 % abgeschnitten (unvollständige Übertragung)") {
            val full = file("foto3_miete_exif3.jpg").readBytes()
            full.copyOf(full.size * 6 / 10)
        },
        Item("kaputt_kein_bild.jpg", "Textdatei mit .jpg-Endung") {
            "Das ist kein Bild, nur Text mit falscher Endung.\n".toByteArray()
        },
    ) + (1..10).map { n ->
        Item("bildlastig_%02d.jpg".format(n), "Farbfoto mit viel Detail 4032×3024, Qualität 95") {
            TestJpeg.encodeJpeg(SyntheticDocuments.colorPhoto(PHOTO_LONG, PHOTO_SHORT, seed = 100 + n, pageNumber = n), 95)
        }
    }

    private val cacheDir: File by lazy {
        val base = System.getProperty("testdata.cache")?.let(::File)
            ?: File(System.getProperty("java.io.tmpdir"), "passt-ins-portal-testdata-v1")
        base.also { it.mkdirs() }
    }

    @Synchronized
    fun file(name: String): File {
        val item = items.firstOrNull { it.name == name } ?: error("Unbekanntes Testbild $name")
        val f = File(cacheDir, name)
        if (!f.exists() || f.length() == 0L) {
            val tmp = File(cacheDir, "$name.tmp")
            tmp.writeBytes(item.make())
            tmp.renameTo(f)
        }
        return f
    }

    fun bytes(name: String): ByteArray = file(name).readBytes()

    val bildlastig: List<String> get() = (1..10).map { "bildlastig_%02d.jpg".format(it) }

    /** Sieben typische Dokumentfotos (Store-Motiv, Nutzertest). */
    val sieben: List<String> = listOf(
        "foto1_entgelt_exif6.jpg", "foto2_kontoauszug_quer.jpg", "foto3_miete_exif3.jpg", "foto4_entgelt_exif8.jpg",
        "foto5_kontoauszug_exif6.jpg", "foto6_miete_exif1.jpg", "foto7_entgelt_exif6.jpg",
    )
}

/** CLI: schreibt den kompletten Testdatensatz in einen Ordner (z. B. zum Kopieren aufs Handy). */
fun main(args: Array<String>) {
    val out = File(args.firstOrNull() ?: "testbilder")
    out.mkdirs()
    val readme = StringBuilder("Synthetischer Testdatensatz „Passt ins Portal\" – keine echten Dokumente.\n\n")
    TestDataSet.items.forEach { item ->
        val src = TestDataSet.file(item.name)
        src.copyTo(File(out, item.name), overwrite = true)
        readme.append("${item.name}  (${src.length()} Bytes)  – ${item.description}\n")
        println("${item.name}: ${src.length()} Bytes")
    }
    // Druckvorlagen für den Nutzertest: saubere Musterseiten (A4, 300 dpi) zum Ausdrucken und Abfotografieren.
    val druck = File(out, "druckvorlagen").apply { mkdirs() }
    listOf(
        SyntheticDocuments.Kind.ENTGELT to 1, SyntheticDocuments.Kind.KONTOAUSZUG to 2, SyntheticDocuments.Kind.MIETE to 3,
        SyntheticDocuments.Kind.ENTGELT to 4, SyntheticDocuments.Kind.KONTOAUSZUG to 5,
    ).forEach { (kind, n) ->
        val f = File(druck, "muster_seite_$n.png")
        javax.imageio.ImageIO.write(SyntheticDocuments.document(kind, n, landscape = n == 2), "png", f)
        readme.append("druckvorlagen/${f.name}  – Musterseite zum Ausdrucken (A4, 300 dpi)\n")
    }
    File(out, "LIESMICH.txt").writeText(readme.toString())
}
