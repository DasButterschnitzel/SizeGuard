# Sizeguard (Arbeitstitel „Passt ins Portal“)

Android-App: Mehrere Handyfotos werden zu **einer sortierten, lesbaren PDF**, die **unter einer Dateigrenze** bleibt,
etwa 5 MB für ein Upload-Portal.

- Alles läuft auf dem Gerät: keine Internet-Berechtigung, kein Konto, keine Telemetrie.
- Kotlin und Jetpack Compose.
- 9 Sprachen: Deutsch, Englisch (Standard), Spanisch, Französisch, Italienisch, Niederländisch, Polnisch,
  Portugiesisch (Brasilien), Türkisch. Alle Übersetzungen sind **KI-übersetzt und nur KI-lektoriert**, siehe
  [Übersetzung](docs/UEBERSETZUNG.md).
- Name **Sizeguard**: Ergebnis der Namensrecherche, Markenprüfung **vorläufig**, siehe
  [Strategie](docs/STRATEGIE-INTERNATIONAL.md#name). Der Paketname ist noch `de.passtinsportal.app`.

**Was die App kann:**

- Fotos über die Fotoauswahl des Systems holen oder per „Teilen“ aus anderen Apps bekommen.
- Seiten per Ziehen, Pfeilen oder TalkBack sortieren, drehen und entfernen.
- Eine PDF unter 2, 5, 10 MB oder einem eigenen Limit erstellen und die fertige Datei messen.
- Die PDF mit Zoom ansehen, teilen und speichern.
- **„Meine PDFs“:** Fertige PDFs bleiben lokal, bis man sie löscht. Man kann sie erneut teilen, speichern,
  umbenennen oder löschen.
- **„Datenschutz & Info“:** Datenschutzerklärung, Version und Open-Source-Lizenzen stehen direkt in der App.

**Status:** Version 0.1.0, Testversion.

- Nicht veröffentlicht, nichts hochgeladen, keine Werbung geschaltet.
- Getestet nur automatisiert, auf dem Build-Rechner (JVM und Robolectric).
- **Nicht** auf einem Emulator und **nicht** auf einem echten Gerät, siehe [Testbericht](docs/TESTBERICHT.md).

## Installierbare Test-APKs

| Datei | Paket | Was |
|---|---|---|
| `dist/Sizeguard-0.1.0-test.apk` | `de.passtinsportal.app.test` | **Empfohlen für Tests und den Nutzertest.** Optimiert wie der Release (R8), mit Debug-Schlüssel signiert. Noch nie gestartet (kein Gerät verfügbar). |
| `dist/Sizeguard-0.1.0-debug.apk` | `de.passtinsportal.app.debug` | Debug-Build. Diese Variante haben die automatischen Tests geprüft. |
| `dist/Sizeguard-0.1.0-release-unsigned.aab` | `de.passtinsportal.app` | Vorbereitetes Release-Bundle, **unsigniert**, **nicht hochgeladen**. |

Prüfsummen: `dist/SHA256SUMS.txt`.

Installieren (USB-Debugging an oder APK aufs Handy kopieren und öffnen):

```
adb install dist/Sizeguard-0.1.0-test.apk
```

Die APKs sind mit einem Debug-Schlüssel aus der Build-Umgebung signiert. Der Schlüssel liegt nicht im Repo. Ist schon
eine Version mit anderem Schlüssel installiert, zum Beispiel aus einem eigenen Build, vorher deinstallieren:

```
adb uninstall de.passtinsportal.app.test
```

Debug-, Test- und Release-Paket haben verschiedene Paketnamen und können nebeneinander installiert sein.

## Selbst bauen

**Voraussetzungen**

- JDK 17 oder neuer (getestet mit JDK 21).
- Android SDK mit Plattform **android-37.1** (Compose 1.13 verlangt compileSdk 37.1) und Build-Tools 36.1.0.
- Den SDK-Pfad in `local.properties` eintragen (`sdk.dir=/pfad/zum/android-sdk`) oder `ANDROID_HOME` setzen.

**Befehle**

```
./gradlew :app:assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:assembleQa           # app/build/outputs/apk/qa/app-qa.apk (R8, Debug-Signatur)
./gradlew :app:bundleRelease        # app/build/outputs/bundle/release/app-release.aab
./gradlew :core:test :app:testDebugUnitTest   # alle 77 automatischen Tests
./gradlew :app:lintDebug
```

**Signiertes Release-Bundle**

- Ohne Upload-Schlüssel bleibt das AAB unsigniert.
- Der Schlüssel kommt **nur über Umgebungsvariablen** in den Build, nie über das Repo:
  `PIP_KEYSTORE_FILE`, `PIP_KEYSTORE_PASSWORD`, `PIP_KEY_ALIAS`, `PIP_KEY_PASSWORD`.
- Ablauf: [Release-Checkliste](docs/RELEASE-CHECKLISTE.md#d-build-und-signatur).

**Testdaten und Berichte**

- `./gradlew :core:writeTestImages -Pout=/pfad`: erzeugt den synthetischen Testdatensatz und Druckvorlagen
  (Dokumentfotos mit EXIF-Drehungen, bildlastige Fotos, PNG mit Transparenz, 50-MP-Foto, defekte Dateien), etwa
  100 MB. Nur Musterdokumente, keine echten Daten.
- Nach den Tests stehen Messwerte, Beispiel-PDFs und Bildschirmfotos hier:
  - `core/build/reports/export/` und `app/build/reports/export/`: Messwerte und Beispiel-PDFs;
  - `app/build/reports/screenshots/`: Bildschirmfotos.
- `python3 tools/lesbarkeit.py core/build/reports/export/stufen`: OCR-Lesbarkeitsmaß je Qualitätsstufe. Braucht
  `tesseract` mit Sprachpaket `deu`.
- `python3 tools/lesbarkeit_bogen.py core/build/reports/export/stufen bogen.png`: Kontaktbogen der Stufen zur
  Sichtprüfung. Braucht zusätzlich Pillow.

**Hinweis zum Build in Umgebungen mit Proxy oder Ratenbegrenzung**

- Maven Central antwortet bei vielen parallelen Anfragen gelegentlich mit HTTP 429.
- Dann hilft `./gradlew --max-workers=1 …` und ein erneuter Versuch. Danach liegt alles im Gradle-Cache.

## Aufbau

```
core/   Reines Kotlin/JVM, ohne Android: Größenlimit und Puffer, Qualitätsleiter, Planer, PDF-Schreiber,
        Exporter (zwei Durchgänge, Messung, Prüfung), Formatierung, Dateinamen.
        testFixtures/: synthetische Testdokumente, PDF-Prüfwerkzeuge (PDFBox).
app/    Android: Fotoauswahl und Import (EXIF, Formate, defekte Dateien), Entwurf, Bildpipeline
        (Dekodieren mit Zielgröße, JPEG-Kodierung), PdfRenderer-Prüfung, Compose-Oberfläche, Teilen/Speichern.
docs/   Dokumentation (siehe unten), bilder/: Store-Motive und Kontrollbilder.
dist/   Installierbare Test-APKs, vorbereitetes AAB, Prüfsummen.
testmaterial/druckvorlagen/  Musterseiten zum Ausdrucken für den Nutzertest.
tools/  Lesbarkeitsprüfung (OCR) und Kontaktbogen.
marketing/  Marke (brand.json, Logo, Store-Icon), echte App-Bildschirme DE/EN (screens/), Werbebilder
            (ads/src → ads/out, `node marketing/ads/render.cjs de|en`), Promo-Video (promo/, fertige Videos in video/).
```

Der riskanteste Teil, die Größenlogik mit exakt vorhergesagter PDF-Größe, liegt in `core/`. Er ist dort ohne
Android-Gerät testbar.

## Dokumentation

- [Größenlogik](docs/GROESSENLOGIK.md): MB-Definition, Puffer, Qualitätsleiter, Lesbarkeits-Untergrenze, Randfälle.
- [Testbericht](docs/TESTBERICHT.md): Eingangs- und Exportgrößen, Qualität, was **nicht** getestet wurde, offene Punkte.
- [Datenschutz – technischer Stand](docs/DATENSCHUTZ-TECHNIK.md): Speicherorte, „Meine PDFs“, Backups, Entwurf
  für Data Safety und Datenschutzerklärung, und ob ein Link nötig ist oder der Text in der App reicht.
- [Store-Texte und Screenshot-Motive](docs/STORE-TEXTE.md)
- [Prompts für App-Symbol und Funktionsgrafik (Nano Banana)](docs/STORE-GRAFIK-PROMPTS.md)
- [Release-Checkliste (2,99 € / US$ 2.99)](docs/RELEASE-CHECKLISTE.md)
- [Strategie international: Konkurrenz, Name, Sprachen, Preis](docs/STRATEGIE-INTERNATIONAL.md), Einzelberichte in
  [docs/recherche/](docs/recherche/)
- [Übersetzung: Sprachen, Ablauf, offene Fragen](docs/UEBERSETZUNG.md)
- Marketing: [Copy-Deck und Werbebilder](marketing/ads/COPY.md), [Promo-Video: Shotlist](marketing/promo/docs/shotlist.md)
  und [Prüfrunden](marketing/promo/docs/critique.md)
- [Nutzertest: 15 Minuten, 5 Personen](docs/NUTZERTEST.md)
- [Bibliotheken: Pflege, Lizenz, Kompatibilität](docs/BIBLIOTHEKEN.md)

## Bewusst nicht in Version 1

Mögliche spätere Optionen:

- vorhandene PDFs importieren;
- Texterkennung (OCR);
- Unterschrift, Passwortschutz;
- Cloud-Synchronisierung;
- eigener Kamera-Scanner mit Kantenerkennung;
- KI-Funktionen;
- iOS- oder Web-Version;
- automatisches Aufteilen auf mehrere Dateien. Heute schlägt die App eine Aufteilung nur vor.
