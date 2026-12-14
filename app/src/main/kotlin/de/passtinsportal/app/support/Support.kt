package de.passtinsportal.app.support

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import androidx.core.net.toUri
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.util.Locale

/**
 * „Problem melden": Die App schickt selbst nichts (keine Internet-Berechtigung). Sie bereitet eine E-Mail vor,
 * die Person sieht alle technischen Angaben vorher und sendet sie selbst mit ihrer Mail-App.
 * Siehe docs/DATENSCHUTZ-TECHNIK.md, Abschnitt „Problem melden".
 */
object SupportContact {
    /**
     * Support-Adresse. Bewusst nicht als zusammenhängende Zeichenkette im Quelltext: Das Repository ist
     * öffentlich, und Sammelprogramme suchen dort nach E-Mail-Adressen. In der App selbst ist sie sichtbar.
     */
    val address: String = listOf("sizeguard", listOf("butterweich", "media").joinToString(".")).joinToString("@")
}

/**
 * Entfernt aus technischen Texten, was auf Personen oder Inhalte schließen lässt: Adressen von Dateien
 * (content://, file://, Pfade), Dateinamen von Fotos und PDFs und E-Mail-Adressen. Klassen- und
 * Paketnamen im Stacktrace bleiben erhalten (z. B. android.graphics.pdf.PdfRenderer).
 */
object Redactor {
    private val uri = Regex("""\b(content|file)://\S+""")
    private val path = Regex("""(?<![\w.])/(storage|sdcard|data|mnt|proc|system|cache)/\S*""")
    private val email = Regex("""[\w.+-]+@[\w-]+(\.[\w-]+)+""")
    private val fileName = Regex(
        """[^\s/\\:"'()\[\]{}<>,;]+\.(jpe?g|png|webp|heic|heif|gif|bmp|tiff?|pdf)(?![\w.]*[A-Za-z0-9_])""",
        RegexOption.IGNORE_CASE,
    )

    fun redact(text: String): String = text
        .replace(uri) { "${it.groupValues[1]}://…" }
        .replace(path, "…")
        .replace(email, "[E-Mail]")
        .replace(fileName, "[Datei]")
}

/**
 * Die letzten Schritte in der App seit ihrem Start, nur im Arbeitsspeicher. Einträge sind technische
 * Kurzangaben ohne Dateinamen und Inhalte (z. B. „export ok: pages=7 bytes=4731531"). Nach einem Absturz
 * landen sie im Fehlerbericht.
 */
class SessionLog(private val capacity: Int = 40, private val clock: () -> Long = SystemClock::elapsedRealtime) {
    private val start = clock()
    private val lines = ArrayDeque<String>()

    @Synchronized
    fun add(event: String) {
        val seconds = ((clock() - start) / 1000).coerceAtLeast(0)
        lines.addLast(String.format(Locale.ROOT, "%d:%02d %s", seconds / 60, seconds % 60, Redactor.redact(event).take(300)))
        while (lines.size > capacity) lines.removeFirst()
    }

    @Synchronized
    fun snapshot(): List<String> = lines.toList()
}

/**
 * Fehlerbericht nach einem Absturz, im privaten Speicher ohne Backup. Es gibt immer nur einen (der neueste
 * ersetzt den alten). Gelöscht, sobald er an die Mail-App übergeben oder verworfen wird, spätestens nach
 * [MAX_AGE_MS].
 */
class CrashStore(private val dir: File) {
    private val file get() = File(dir, "absturz.txt")
    private val askedMarker get() = File(dir, "absturz.gefragt")

    fun save(text: String) {
        dir.mkdirs()
        val tmp = File(dir, "absturz.tmp")
        tmp.writeText(text)
        askedMarker.delete()
        if (!tmp.renameTo(file)) {
            file.delete()
            tmp.renameTo(file)
        }
    }

    fun load(now: Long = System.currentTimeMillis()): String? {
        val f = file
        if (!f.exists()) return null
        if (now - f.lastModified() > MAX_AGE_MS) {
            clear()
            return null
        }
        return try { f.readText() } catch (e: Exception) { null }
    }

    /** Ob beim Start schon einmal gefragt wurde. Danach bleibt der Bericht nur unter „Problem melden". */
    val asked: Boolean get() = askedMarker.exists()

    fun markAsked() {
        if (file.exists()) try { askedMarker.writeText("") } catch (e: Exception) { }
    }

    fun clear() {
        file.delete()
        askedMarker.delete()
        File(dir, "absturz.tmp").delete()
    }

    companion object {
        const val MAX_AGE_MS = 30L * 24 * 60 * 60 * 1000
    }
}

/** Schreibt bei einem Absturz den Fehlerbericht und gibt dann an den bisherigen Handler weiter (Android beendet die App). */
class CrashHandler(
    private val store: CrashStore,
    private val header: () -> String,
    private val log: SessionLog,
    val previous: Thread.UncaughtExceptionHandler?,
) : Thread.UncaughtExceptionHandler {

    override fun uncaughtException(thread: Thread, throwable: Throwable) {
        try {
            store.save(format(thread, throwable))
        } catch (e: Throwable) {
            // Der Bericht ist eine Zugabe; der Absturz selbst muss normal weiterlaufen.
        }
        previous?.uncaughtException(thread, throwable)
    }

    fun format(thread: Thread, throwable: Throwable): String = buildString {
        appendLine(header())
        appendLine("Thread: ${Redactor.redact(thread.name)}")
        val steps = log.snapshot()
        if (steps.isNotEmpty()) {
            appendLine("Steps before the crash:")
            steps.forEach { appendLine("  $it") }
        }
        appendLine("Stack trace:")
        val sw = StringWriter()
        throwable.printStackTrace(PrintWriter(sw))
        append(Redactor.redact(sw.toString()).take(MAX_TRACE_CHARS))
    }

    companion object {
        const val MAX_TRACE_CHARS = 12_000

        /** Installiert den Handler einmal je Prozess (ein erneuter Aufruf ersetzt den eigenen, statt ihn zu verketten). */
        fun install(store: CrashStore, log: SessionLog, header: () -> String) {
            val current = Thread.getDefaultUncaughtExceptionHandler()
            val previous = if (current is CrashHandler) current.previous else current
            Thread.setDefaultUncaughtExceptionHandler(CrashHandler(store, header, log, previous))
        }
    }
}

/** Gerätedaten für den Bericht. Keine Kennungen (keine Geräte-ID, keine Werbe-ID, kein Konto). */
data class DeviceInfo(
    val appVersion: String,
    val versionCode: Long,
    val buildType: String,
    val androidRelease: String,
    val sdkInt: Int,
    val device: String,
    val locale: String,
    val freeStorageMb: Long?,
    val memoryClassMb: Int?,
) {
    fun lines(): List<String> = listOfNotNull(
        "App: Sizeguard $appVersion ($versionCode, $buildType)",
        "Android: $androidRelease (API $sdkInt)",
        "Device: $device",
        "Language: $locale",
        freeStorageMb?.let { "Free storage: $it MB" },
        memoryClassMb?.let { "Memory class: $it MB" },
    )

    companion object {
        // „UsableSpace“: Der Wert steht nur als Hinweis im Bericht, die App belegt damit keinen Speicher.
        @SuppressLint("UsableSpace")
        fun of(context: Context, buildType: String): DeviceInfo {
            val pkg = runCatching { context.packageManager.getPackageInfo(context.packageName, 0) }.getOrNull()
            val code = pkg?.let { if (Build.VERSION.SDK_INT >= 28) it.longVersionCode else @Suppress("DEPRECATION") it.versionCode.toLong() } ?: 0L
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            return DeviceInfo(
                appVersion = pkg?.versionName ?: "?",
                versionCode = code,
                buildType = buildType,
                androidRelease = Build.VERSION.RELEASE ?: "?",
                sdkInt = Build.VERSION.SDK_INT,
                device = listOf(Build.MANUFACTURER, Build.MODEL).filter { !it.isNullOrBlank() }.joinToString(" ").ifEmpty { "?" },
                locale = context.resources.configuration.locales[0].toLanguageTag(),
                freeStorageMb = runCatching { context.filesDir.usableSpace / (1024 * 1024) }.getOrNull(),
                memoryClassMb = am?.memoryClass,
            )
        }
    }
}

object SupportReport {
    /** Technische Angaben, wie sie in der E-Mail stehen (Englisch, damit sie in jeder Sprache gleich lesbar sind). */
    fun details(info: DeviceInfo, log: List<String>, crash: String?): String = buildString {
        info.lines().forEach { appendLine(it) }
        if (log.isNotEmpty()) {
            appendLine()
            appendLine("Steps in this session:")
            log.forEach { appendLine("  $it") }
        }
        if (crash != null) {
            appendLine()
            appendLine("Crash report:")
            appendLine(crash.trimEnd())
        }
    }.trimEnd()

    /** Text der E-Mail: Platz für die eigene Beschreibung oben, technische Angaben darunter (optional). */
    fun body(intro: String, detailsHeading: String, details: String?): String = buildString {
        appendLine(intro)
        appendLine()
        appendLine()
        if (details != null) {
            // Kein „-- ": Das ist der Signatur-Trenner, manche Mail-Apps blenden alles darunter aus.
            appendLine("----------")
            appendLine(detailsHeading)
            appendLine(details)
        }
    }

    /**
     * Öffnet eine Mail-App mit der vorbereiteten E-Mail. Der Selektor beschränkt die Auswahl auf Apps, die
     * „mailto:" verstehen; Betreff und Text kommen als Extras (so übernehmen sie die gängigen Mail-Apps).
     * false, wenn es keine Mail-App gibt.
     */
    fun openMail(context: Context, subject: String, body: String): Boolean {
        val send = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_EMAIL, arrayOf(SupportContact.address))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
            selector = Intent(Intent.ACTION_SENDTO, "mailto:".toUri())
        }
        return try {
            context.startActivity(send)
            true
        } catch (e: ActivityNotFoundException) {
            false
        } catch (e: SecurityException) {
            false
        }
    }
}
