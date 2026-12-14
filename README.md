# Sizeguard (Arbeitstitel „Passt ins Portal“)

Android-App: Mehrere Handyfotos werden zu **einer sortierten, lesbaren PDF**, die **unter einer Dateigrenze** bleibt,
etwa 5 MB für ein Upload-Portal.

- Alles läuft auf dem Gerät: keine Internet-Berechtigung, kein Konto, keine Telemetrie.
- Kotlin und Jetpack Compose.
- 10 Sprachen: Deutsch, Englisch (Standard), Spanisch, Französisch, Italienisch, Niederländisch, Polnisch,
  Portugiesisch (Brasilien), Türkisch, Indonesisch. Alle Übersetzungen sind **KI-übersetzt und nur KI-lektoriert**,
  siehe [Übersetzung](docs/UEBERSETZUNG.md).
- Name **Sizeguard**: In EU und DE keine gleiche oder fast gleiche Marke gefunden; UK, US, BR, ID, TR waren nicht
  abfragbar. Siehe [Markenrecherche](docs/recherche/MARKE-SIZEGUARD.md) (keine Rechtsberatung).
- Paketname (`applicationId`): **`media.butterweich.sizeguard`**, die umgekehrte Domain butterweich.media.
  Der Kotlin-Namensraum `de.passtinsportal` bleibt intern unverändert.
- Datenschutzerklärung im Netz: vorbereitet für `https://butterweich.media/sizeguard/datenschutz` (Englisch:
  `/sizeguard/privacy`). Sie liegt als **Entwurf** im Lovable-Projekt der Website und ist **noch nicht veröffentlicht**.

**Was die App kann:**

- Fotos über die Fotoauswahl des Systems holen oder per „Teilen“ aus anderen Apps bekommen. Formate: JPEG, PNG,
  WebP und HEIC/HEIF (HEIC erst ab Android 9; auf Android 8 sagt die App das klar).
- **Foto aufnehmen:** öffnet die Kamera-App des Systems. Sizeguard selbst hat **keine Kamera-Berechtigung**; das
  Foto landet in einem privaten Zwischenordner der App und wird nach dem Übernehmen gelöscht. Was die Kamera-App
  selbst tut (manche legen zusätzlich eine Kopie in der Galerie ab), liegt außerhalb von Sizeguard **[auf Gerät prüfen]**.
- **PDF verkleinern:** eine vorhandene PDF auswählen oder per „Teilen“ öffnen. Jede Seite wird zu einem Bild und läuft
  durch dieselbe Größenlogik. Ehrlich gesagt: Der Text ist danach Teil des Bildes (nicht mehr markier- oder
  durchsuchbar), und eine PDF, die nur aus Text besteht, kann dabei **größer** werden. Mit Passwort geschützte PDFs
  kann die App nicht öffnen und sagt das. Höchstens 100 Seiten je PDF.
- Seiten per Ziehen, Pfeilen oder TalkBack sortieren, drehen und entfernen.
- **Zwei Fotos auf ein Blatt:** etwa Vorder- und Rückseite eines Ausweises auf eine PDF-Seite legen. Unter der
  Seitenliste „Zwei Seiten auf ein Blatt“ tippen, die zwei Seiten antippen (sie müssen nicht nebeneinander liegen),
  dann „Auf ein Blatt legen“. Die weiter oben stehende Seite kommt nach oben bzw. links. Lässt sich rückgängig
  machen; mit TalkBack gibt es zusätzlich die Aktion „Seiten n und n+1 auf ein Blatt legen“.
- **Farbmodus:** Farbe, Graustufen oder „Dokument“ (Papier weiß, Schrift dunkel, für Fotos bei schlechtem Licht).
  Gemessen am Testfoto: Graustufen wurde etwas kleiner, „Dokument“ etwas größer als Farbe. Der Modus ist für die
  Lesbarkeit gedacht, nicht als Größen-Trick.
- **Zuschneiden mit Entzerrung:** Vier Ecken auf die Papierecken ziehen, mit Lupe; die Seite wird gerade gerückt.
  Die App schlägt die Papierkanten selbst vor, auf Wunsch für alle Seiten auf einmal.
- Eine PDF unter 2, 5, 10 MB oder einem eigenen Limit erstellen und die fertige Datei messen.
- **Seitenformat:** A4, US Letter (Vorgabe in USA, Kanada, Mexiko und Teilen Lateinamerikas) oder „wie das Foto“
  (Seite in der Form des Fotos bzw. Zuschnitts, ohne Rand).
- **Automatisch aufteilen:** Passt es auch bei der geringsten gut lesbaren Qualität nicht unter das Limit, erstellt die
  App auf Wunsch mehrere PDFs, jede unter dem Limit (Seiten möglichst gleichmäßig verteilt). Einzeln oder alle auf
  einmal teilen bzw. in einen Ordner speichern.
- Die PDF mit Zoom ansehen, teilen und speichern.
- **„Meine PDFs“:** Fertige PDFs bleiben lokal, bis man sie löscht. Man kann sie erneut teilen, speichern,
  umbenennen oder löschen, **mehrere auswählen** und zusammen teilen oder speichern, und mit **„Seiten ergänzen“**
  eine fertige PDF wieder öffnen, um Seiten hinzuzufügen.
- **„Datenschutz & Info“:** Datenschutzerklärung, Version und Open-Source-Lizenzen stehen direkt in der App.
- **„Problem melden“:** öffnet die eigene Mail-App mit einer vorbereiteten E-Mail an den Support. Technische Angaben
  (Version, Gerät, letzte Schritte, nach einem Absturz der Fehlerbericht) sieht man vorher und kann sie abwählen.
  Fotos, PDFs und Dateinamen sind nie dabei. Die App selbst sendet nichts, sie hat weiterhin keine
  Internet-Berechtigung. Details: [Datenschutz – technischer Stand](docs/DATENSCHUTZ-TECHNIK.md#2a-problem-melden-support-per-mail-app-ab-100).

**Status:** Version 1.0.0 (`versionCode` 3), Kandidat für den ersten Store-Release. Was bis dahin noch zu tun ist:
[Fahrplan](docs/FAHRPLAN.md).

- Nicht veröffentlicht, nichts hochgeladen, keine Werbung geschaltet.
- Getestet nur automatisiert, auf dem Build-Rechner (JVM und Robolectric).
- **Nicht** auf einem Emulator und **nicht** auf einem echten Gerät, siehe [Testbericht](docs/TESTBERICHT.md).

## Installierbare Test-APKs

| Datei | Paket | Was |
|---|---|---|
| `dist/Sizeguard-1.0.0-test.apk` | `media.butterweich.sizeguard.test` | **Empfohlen für Tests und den Nutzertest.** Optimiert wie der Release (R8), mit Debug-Schlüssel signiert. Noch nie gestartet (kein Gerät verfügbar). |
| `dist/Sizeguard-1.0.0-debug.apk` | `media.butterweich.sizeguard.debug` | Debug-Build. Diese Variante haben die automatischen Tests geprüft. |
| `dist/Sizeguard-1.0.0-release-unsigned.aab` | `media.butterweich.sizeguard` | Vorbereitetes Release-Bundle, **unsigniert**, **nicht hochgeladen**. |

Prüfsummen: `dist/SHA256SUMS.txt`.

Installieren (USB-Debugging an oder APK aufs Handy kopieren und öffnen):

```
adb install dist/Sizeguard-1.0.0-test.apk
```

Die APKs sind mit einem Debug-Schlüssel aus der Build-Umgebung signiert. Der Schlüssel liegt nicht im Repo. Ist schon
eine Version mit anderem Schlüssel installiert, zum Beispiel aus einem eigenen Build, vorher deinstallieren:

```
adb uninstall media.butterweich.sizeguard.test
```

Ältere Testversionen hießen noch `de.passtinsportal.app.test`. Sie sind eine eigene App und bleiben neben der neuen
installiert, bis man sie deinstalliert (`adb uninstall de.passtinsportal.app.test`).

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
./gradlew :core:test :app:testDebugUnitTest   # alle 157 automatischen Tests (Kern 57, App 100)
./gradlew :app:lintDebug
```

**Signiertes Release-Bundle**

- Ohne Upload-Schlüssel bleibt das AAB unsigniert.
- Der Schlüssel kommt **nie** ins Repo. Entweder `keystore.properties` im Projektordner anlegen (Vorlage
  `keystore.properties.example`, die Datei ist in `.gitignore`) oder die Umgebungsvariablen `PIP_KEYSTORE_FILE`,
  `PIP_KEYSTORE_PASSWORD`, `PIP_KEY_ALIAS`, `PIP_KEY_PASSWORD` setzen.
- `tools/release.sh`: Lint, alle Tests, signiertes AAB; prüft die Signatur und legt AAB, `mapping.txt` und
  Prüfsummen in `dist/release-<Version>/` ab (nur lokal, in `.gitignore`). Lädt nichts hoch.
- `tools/retrace.sh <mapping.txt> <bericht.txt>`: macht einen Fehlerbericht aus „Problem melden“ lesbar.
- Ablauf: [Release-Checkliste](docs/RELEASE-CHECKLISTE.md#d-build-und-signatur) und [Fahrplan](docs/FAHRPLAN.md).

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
tools/  Lesbarkeitsprüfung (OCR) und Kontaktbogen, Textprüfung (check_strings.py), Release (release.sh, retrace.sh).
marketing/  Marke (brand.json, Logo, Store-Icon), echte App-Bildschirme DE/EN (screens/), Werbebilder
            (ads/src → ads/out, `node marketing/ads/render.cjs de|en`), Feature-Grafik für den Store (store/),
            Promo- und Store-Videos (promo*/, fertige Videos in video/).
```

Der riskanteste Teil, die Größenlogik mit exakt vorhergesagter PDF-Größe, liegt in `core/`. Er ist dort ohne
Android-Gerät testbar.

## Dokumentation

- [**Fahrplan bis zum Play-Store-Release**](docs/FAHRPLAN.md): was in welcher Reihenfolge zu tun ist, und von wem.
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

- Texterkennung (OCR);
- Unterschrift;
- Passwortschutz für die fertige PDF: Ob Upload-Portale verschlüsselte PDFs annehmen, ist ungewiss (nicht geprüft),
  und die Verschlüsselung müsste in den eigenen PDF-Schreiber. Darum vorerst nicht;
- Mindest-Lesbarkeit abhängig von der Papiergröße (z. B. Ausweis statt A4): Die echte Größe des Papiers kennt die
  App nicht, und die feste Untergrenze ist die wichtigste Ehrlichkeitsregel. Darum bleibt sie fest;
- Cloud-Synchronisierung;
- eigener Kamera-Scanner (die Kantenerkennung gibt es schon beim Zuschneiden von Fotos);
- KI-Funktionen;
- iOS- oder Web-Version;
