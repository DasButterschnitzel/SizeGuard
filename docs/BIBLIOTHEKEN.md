# Bibliotheken: Pflege, Lizenz, Kompatibilität

Stand: 13.12.2026.

- Versionen wie in `gradle/libs.versions.toml`.
- Die Angabe „neueste stabile Version“ stammt aus den `maven-metadata.xml` von Google Maven bzw. Maven Central, am
  13.12.2026 abgerufen.
- Lizenzen nach den Angaben der Projekte. Keine Rechtsprüfung.

## 1. In der App enthalten (Release-Build)

Direkt eingebunden:

| Bibliothek | Version | Wofür | Lizenz | Pflege / Stand |
|---|---|---|---|---|
| Jetpack Compose (BOM) – ui, foundation, material3, material-icons-core | BOM 2026.12.00 | Oberfläche | Apache-2.0 | Google; BOM vom 02.12.2026 = neueste |
| androidx.activity:activity-compose | 1.13.0 | Activity, Fotoauswahl-/Speichern-Verträge, Edge-to-Edge, BackHandler | Apache-2.0 | Google; neueste stabile (1.14 ist Alpha) |
| androidx.lifecycle (viewmodel-compose, runtime-compose) | 2.11.1 | ViewModel, Zustand | Apache-2.0 | Google; neueste stabile (2.12 ist Alpha) |
| androidx.core:core-ktx | 1.19.1 | FileProvider, Kompatibilität | Apache-2.0 | Google; neueste stabile (1.20 ist RC) |
| androidx.exifinterface | 1.4.2 | EXIF-Ausrichtung lesen | Apache-2.0 | Google; neueste stabile (1.5 ist Beta) |
| kotlinx-coroutines-android | 1.11.0 | Export im Hintergrund, Abbruch | Apache-2.0 | JetBrains; neueste |
| Kotlin-Standardbibliothek | 2.5.0 | – | Apache-2.0 | JetBrains |

Transitiv mitgeliefert (aus `releaseRuntimeClasspath`):

- weitere AndroidX-Module: annotation, collection, savedstate, navigationevent, startup, profileinstaller, emoji2,
  window, graphics-path, tracing u. a.;
- `kotlinx-serialization-core` 1.7.3, `com.google.guava:listenablefuture` 1.0, `org.jetbrains:annotations` 23.0.0,
  `org.jspecify:jspecify` 1.0.0.

Alle stehen nach Angabe der Projekte unter **Apache-2.0**.

**Native Bibliothek:**

- `libandroidx.graphics.path.so` (aus `androidx.graphics:graphics-path`, über Compose) für 4 ABIs.
- 16-KB-ausgerichtet; geprüft mit `zipalign -c -P 16` und den ELF-Ladesegmenten.

**Keine Bibliothek mit Netzwerk-, Analyse-, Werbe- oder Absturzbericht-Funktion.**

- Eigener Code statt Bibliothek:
  - PDF-Erzeugung: eigener, kleiner PDF-1.4-Schreiber. Er gibt die JPEG-Daten unverändert weiter, damit die Größe
    exakt vorhersagbar ist.
  - JPEG-Kodierung: Android `Bitmap.compress`.
  - PDF-Prüfung: Android `PdfRenderer`.
- Warum nicht `android.graphics.pdf.PdfDocument`? Es zeichnet über Skia und kodiert Bilder selbst neu. Damit hätte
  die App keine Kontrolle über Auflösung und Kompression, siehe GROESSENLOGIK.md, Abschnitt 8.

**Pflicht aus Apache-2.0:** Beim Weitergeben der App müssen Lizenztext und ggf. NOTICE-Hinweise beiliegen.

- Umgesetzt unter „Datenschutz & Info“, ohne zusätzliche Bibliothek: eine statische Liste der mitgelieferten
  Bibliotheken plus der vollständige Apache-2.0-Text als Ressource (`res/raw/apache_license_2_0.txt`).
  - Der Text stammt aus `META-INF/LICENSE` von Guava 33.7.2.
  - Er ist byteweise identisch mit `/usr/share/common-licenses/Apache-2.0`.
- Ein Test öffnet den Bildschirm und klappt den Lizenztext auf.
- NOTICE-Dateien: Im Debug-APK liegt keine (geprüft mit `unzip -l`). Ob die Quellprojekte NOTICE-Dateien
  haben, deren Hinweise beiliegen müssten, ist **nicht geprüft**. **[recht]**
- Bei neuen Bibliotheken die Liste in `LibraryScreens.kt` (`OPEN_SOURCE_LIBRARIES`) nachziehen.

**Kompatibilität:**

- minSdk 26 (Android 8.0), targetSdk 36, compileSdk 37.1. Compose 1.13 verlangt compileSdk 37.1.
- Fotoauswahl: Android 13+ nativ, Android 8–12 über die Nachrüstung der Google-Play-Dienste (`ModuleDependencies` im
  Manifest), sonst Dokumentauswahl. Beides von `activity` 1.13 abgedeckt.

## 2. Nur für Build und Tests (nicht in der App)

| Bibliothek | Version | Wofür | Lizenz | Pflege / Stand |
|---|---|---|---|---|
| Android Gradle Plugin | 9.5.3 | Build | Apache-2.0 | Google |
| Gradle | 9.9.4 | Build | Apache-2.0 | Gradle Inc. |
| Robolectric | 4.18.1 | Android-Tests ohne Gerät | MIT | aktiv; neueste stabile (4.19 Beta vom 29.11.2026) |
| Roborazzi (+compose, +junit-rule) | 1.82.0 | Bildschirmfotos der Compose-Oberfläche | Apache-2.0 | aktiv, Einzel-Maintainer; 1.82.0 vom 13.12.2026 = neueste |
| Apache PDFBox | 3.0.8 | unabhängige PDF-Prüfung und Rendering in Tests | Apache-2.0 | Apache Software Foundation; 3.0.8 = neueste |
| JUnit 4 | 4.13.2 | Testrahmen | EPL-1.0 | **nur noch Wartung**, letzte Version 02/2021. Für Android-Tests weiter Standard; niedriges Risiko, weil nur im Test |
| androidx.test core / ext-junit | 1.7.0 / 1.3.0 | Test-Hilfen | Apache-2.0 | Google |
| compose ui-test-junit4 / ui-test-manifest / ui-tooling | aus BOM | UI-Tests, Vorschau (nur Debug) | Apache-2.0 | Google |
| kotlinx-coroutines-test | 1.11.0 | Tests | Apache-2.0 | JetBrains |

Werkzeuge außerhalb von Gradle:

- `tools/lesbarkeit.py` braucht Python 3 und Tesseract-OCR mit `deu`-Sprachdaten.
- Tesseract ist Apache-2.0 und wird nur auf dem Entwicklungsrechner genutzt.
