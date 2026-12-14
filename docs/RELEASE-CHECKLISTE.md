# Release-Checkliste: kostenpflichtige App, 2,99 € / US$ 2.99 (Google Play)

Stand der Recherche: 13.12.2026, angepasst an Version 1.0.0 am 14.12.2026. Die Reihenfolge zum Abarbeiten steht im
[Fahrplan](FAHRPLAN.md). Kennzeichnung:

- **[belegt]**: aus der vollständigen offiziellen Android-Entwicklerdoku (developer.android.com) gelesen.
- **[prüfen]**: aus Google-Hilfeseiten (support.google.com), die nur als Suchauszug lesbar waren. Vor der
  Veröffentlichung auf der Originalseite bestätigen.
- **[recht]**: Rechtsfrage. Nicht geprüft, keine Zusage. Fachkundig klären lassen.

**Nichts davon wurde ausgeführt:** kein Konto angelegt, nichts hochgeladen, nichts gekauft.

## A. Konto und Verträge (einmalig)

- [ ] Google-Play-Entwicklerkonto (einmalige Gebühr). Persönliches Konto oder Organisation.
- [ ] Identitätsprüfung in der Play Console: amtlicher Ausweis, Daten passend zum Zahlungsprofil. Organisationen
  brauchen eine D-U-N-S-Nummer. Dauer bis ca. 4 Wochen. **[prüfen]**
- [ ] **Zahlungsprofil (Händlerkonto)**: Pflicht für kostenpflichtige Apps, mit rechtlichem Namen und Anschrift.
  **[prüfen]**
- [ ] **Händler-Erklärung (EU-Verbraucherrecht)**:
  - Wer Apps verkauft, ist Händler.
  - Name, Anschrift, Telefon und E-Mail werden im Store **öffentlich** angezeigt.
  - Neue Konten geben sie bei der Registrierung an, bestehende bis 1. Februar 2027. **[prüfen]**
- [ ] Impressum und Anbieterkennzeichnung für das Angebot in Deutschland. **[recht]**
- [ ] Steuern:
  - Laut Google führt Google die Umsatzsteuer für Käufe in der EU ab; Preise in Deutschland sind Bruttopreise.
    **[prüfen]**
  - Eigene steuerliche Pflichten klären, etwa Gewerbe, Einkommensteuer, Kleinunternehmerregelung. **[recht]**
- [ ] Servicegebühr von Google für den EWR (Anteil am Preis) prüfen und die Kalkulation zu 2,99 € danach rechnen.
  **[prüfen]**

## B. Pflichtvorgaben von Google Play

- [x] **Ziel-API 36**: Seit 31.08.2026 Pflicht für neue Apps und Updates, im Build gesetzt. Nächste Stufe: API 37 ab
  August 2027. **[belegt]**
- [x] **App Bundle (AAB) + Play App Signing**: Pflicht für neue Apps. `bundleRelease` erzeugt ein AAB. **[belegt]**
- [x] **16-KB-Speicherseiten**:
  - Betrifft nur nativen Code. Die einzige native Bibliothek (`libandroidx.graphics.path.so`, aus Compose) ist mit
    0x4000 ausgerichtet; `zipalign -c -P 16` bestanden (zuletzt an der Test-APK 1.0.0, 14.12.2026).
  - Ab 01.02.2027 sperrt Google Updates ohne 16 KB. **[belegt]**
- [x] **Edge-to-Edge** (Pflicht ab targetSdk 35/36): `enableEdgeToEdge()` aktiv. **Auf einem Gerät nicht geprüft.**
- [x] **Vorhersagende Zurück-Geste**: `enableOnBackInvokedCallback="true"`, Zurück per Compose-`BackHandler`. Auf einem
  Gerät nicht geprüft.
- [x] **Große Bildschirme**:
  - Keine Sperre der Ausrichtung oder Größe; das System ignoriert sie ab 600 dp ohnehin. **[belegt]**
  - Darstellung auf Tablet und Faltgerät **nicht geprüft**.
- [x] **Fotoauswahl**: Ohne `READ_MEDIA_IMAGES` ist keine Berechtigungs-Erklärung nötig. **[prüfen]**
- [ ] **Data-Safety-Formular**: Pflicht, auch wenn keine Daten erhoben werden. Entwurf in
  [DATENSCHUTZ-TECHNIK.md](DATENSCHUTZ-TECHNIK.md#3-entwurf-data-safety-angaben-play-console). **[prüfen]**
  - Seit 1.0.0 mit „Problem melden“: entscheiden zwischen A („keine Daten erhoben“) und B (Absturzprotokolle,
    Diagnosedaten und E-Mail-Adresse als optional angeben). Empfehlung dort: B. **[recht]**
- [ ] **Datenschutzerklärung**:
  - Pflicht für alle Apps: öffentliche URL (keine PDF) in der Play Console, dazu in der App ein Link **oder der
    Text**. **[prüfen]**
  - [x] In der App: vollständiger Text unter „Datenschutz & Info“, ohne Internet. Ein Test prüft, dass er erreichbar
    ist.
  - [ ] Vier Platzhalter in `strings.xml` füllen: Verantwortlicher, Bestelldaten von Google, Betroffenenrechte,
    Speicherdauer der Support-E-Mails. In allen 10 Sprachen. **[recht]**
  - [ ] Denselben Text als öffentliche Webseite veröffentlichen und die URL in der Play Console eintragen.
  - Entwurf und Begründung: [DATENSCHUTZ-TECHNIK.md](DATENSCHUTZ-TECHNIK.md#in-der-app-oder-als-link).
- [ ] **Inhaltseinstufung (IARC-Fragebogen)**, **Zielgruppe** (Erwachsene; keine Kinder-App), **Werbung: nein**,
  **App-Zugriff: keine Anmeldung nötig**.
- [ ] **Keine falsche Behördennähe**:
  - Google verbietet Apps, die eine Verbindung zu Behörden vortäuschen.
  - Name, Icon und Texte dürfen kein Behördenwappen und keine Portal- oder Behördennamen zeigen.
  - Die Store-Texte sind entsprechend formuliert. Vor dem Einreichen erneut prüfen. **[prüfen]**
- [ ] **Ab April 2027**: neue Qualitätsvorgaben für große Bildschirme mit zusätzlichen Screenshots für Faltgeräte bzw.
  Tablets. Laut Google-Blog vom 18.11.2026, Details prüfen.
- [ ] **Barrierefreiheit (BFSG/EAA)**:
  - Für Kleinstunternehmen (unter 10 Beschäftigte, höchstens 2 Mio. € Umsatz) gibt es eine Ausnahme für
    Dienstleistungen.
  - Ob und wie sie für eine verkaufte App gilt, ist **ungeklärt**. **[recht]**
  - Unabhängig davon:
    - Die Grundlagen sind eingebaut: TalkBack-Beschriftungen, 48-dp-Flächen, 200 % Schrift getestet.
    - Ein Test mit echtem TalkBack fehlt.

## C. Kostenpflichtige App: Besonderheiten

- [ ] Preis in der Play Console: **2,99 €** (Deutschland/Eurozone, Bruttopreis) und **US$ 2.99** (USA, Nettopreis
  ohne Sales Tax). Für die übrigen Länder schlägt die Play Console umgerechnete Preise vor; diese einzeln prüfen
  (glatte Preise, Kaufkraft) statt blind übernehmen. **[prüfen]**
- [ ] Länder nur dort freischalten, wo die App eine geprüfte Übersetzung hat (siehe `STRATEGIE-INTERNATIONAL.md`).
- [ ] Achtung:
  - Eine kostenpflichtige App kann später kostenlos werden, aber eine kostenlose App kann nicht nachträglich
    kostenpflichtig werden. **[prüfen]**
  - Den Preis vor der ersten Veröffentlichung festlegen.
- [ ] Testkäufe:
  - Lizenztester in der Play Console eintragen, damit Tester in der geschlossenen Testphase ohne echte Belastung
    installieren können. **[prüfen]**
  - Ablauf für kostenpflichtige Apps in Testkanälen vorab ausprobieren.
- [ ] **Keine Lizenzprüfung eingebaut.** Folge: Die APK lässt sich technisch weitergeben. Bewusste Entscheidung für
  Version 1. Die Recherche fand Hinweise, dass die Lizenzprüfung (LVL) über die Play-Store-App mit `CHECK_LICENSE`
  ohne eigene INTERNET-Berechtigung läuft. Das ist **unklar**: per Build-Test prüfen, ob sich das Manifest ändert,
  dann neu entscheiden (siehe `STRATEGIE-INTERNATIONAL.md`, „Preis und Modell“).
- [ ] Erstattungen:
  - Google erstattet in einem kurzen Zeitfenster nach dem Kauf automatisch. **[prüfen]**
  - Ein Widerrufsrecht für digitale Inhalte besteht unabhängig davon. **[recht]**

## C2. Name, Marke und Paketname

- [x] Anzeigename **Sizeguard** in allen 10 Sprachen (`app_name`, Teilen-Label). Umkehrbar. Begründung und
  Prüfstand: [STRATEGIE-INTERNATIONAL.md](STRATEGIE-INTERNATIONAL.md#name), [recherche/NAMEN.md](recherche/NAMEN.md).
- [x] **Markenrecherche** (14.12.2026): [recherche/MARKE-SIZEGUARD.md](recherche/MARKE-SIZEGUARD.md). EUIPO und
  DPMAregister: keine gleiche oder fast gleiche Marke „SIZEGUARD“, in keiner Klasse. Nächster Treffer: Wortmarke
  „Size“ (Unionsmarke 019334804, Kl. 9/35/42). Google Play und App Store: keine App „Sizeguard“. **Keine
  Rechtsberatung.**
- [ ] **Lücke schließen:** UK, US, BR, ID, TR und Polen national waren nicht abfragbar (TMview nicht erreichbar, WIPO
  und UKIPO mit Bot-Schranke). Die Shopify-App „SizeGuard“ war nicht überprüfbar. **[recht]**
  - **Erster Schritt, ohne Kosten (Inhaberin bzw. Inhaber im Browser, etwa 15 Minuten):** Die Ämter sperren nur
    automatische Abfragen. Gesucht wird nach „sizeguard“ und „size guard“:
    - USA: tmsearch.uspto.gov
    - UK: trademarks.ipo.gov.uk
    - viele Länder auf einmal: branddb.wipo.int und www.tmdn.org/tmview
    - die Shopify-App: apps.shopify.com, Suche „SizeGuard“
  - **Relevant ist ein Treffer nur, wenn alles drei zutrifft:**
    - Der Name ist gleich oder fast gleich, etwa „Sizeguard“, „Size Guard“ oder „Sizegard“.
    - Die Marke ist eingetragen oder angemeldet, nicht erloschen.
    - Sie gilt für Klasse 9 oder 42, also Software oder Apps.
  - Gibt es einen relevanten Treffer, wird vor dem Start bewertet oder auf Slimpage umgestellt.
  - Gibt es keinen, kann der Start unter „Sizeguard“ erfolgen. Dann das Datum der ersten Veröffentlichung im Store
    mit Screenshots belegen.
  - Eine eigene Marke ist für die Nutzung des Namens nicht nötig. Sie schützt nur gegen Nachahmer. Vorschlag der
    Recherche: Unionsmarke, Klassen 9 und 42.
  - Für die Anmeldung lohnt sich eine Anwältin oder ein Anwalt, weil der Inhaber der Unionsmarke „Size“
    (019334804) Widerspruch einlegen könnte. Die Recherche schätzt das Risiko dafür als gering bis mittel ein.
- [ ] Ausweichname, falls „Sizeguard“ doch blockiert ist: Slimpage. Dann `app_name`, Teilen-Label,
  `marketing/brand/brand.json`, Videos (`BRAND` in `marketing/promo/film.js`, `marketing/promo-intl/film.js` und `marketing/promo-store/film.js`) und
  Store-Texte ändern.
- [x] **`applicationId` = `media.butterweich.sizeguard`** (umgekehrte Domain der Firma butterweich.media, dort liegen
  Website und E-Mail). Vom Inhaber bestätigt am 14.12.2026. Nach dem ersten Upload nicht mehr änderbar.
- [ ] **Datenschutzerklärung im Netz veröffentlichen.** Vorbereitet als Entwurf „Sizeguard Datenschutz (App)“ im
  Lovable-Projekt „Butterweich Media Studio“: `/sizeguard/datenschutz` (DE) und `/sizeguard/privacy` (EN), Text wie in
  der App. Vorher Straße und Hausnummer eintragen und die Hinweise in eckigen Klammern klären **[recht]**, dann Entwurf
  übernehmen und veröffentlichen. Die URL `https://butterweich.media/sizeguard/datenschutz` in der Play Console
  eintragen.
- [ ] Die Website verlinkt im Footer „Impressum“ und „Datenschutz“ ins Leere (`#`). Das betrifft die Website, nicht
  die App, fällt aber bei der Prüfung der Store-Angaben auf. **[recht]**

## D. Build und Signatur

- [ ] **Upload-Schlüssel erzeugen** (lokal, **nie ins Repo**; `*.jks`, `*.keystore` und `keystore.properties` sind in
  `.gitignore`):
  ```
  keytool -genkeypair -v -keystore ~/sicher/sizeguard-upload.jks -alias upload \
          -keyalg RSA -keysize 4096 -validity 10000
  ```
  - Schlüssel und Passwort getrennt sichern, z. B. Passwortmanager plus verschlüsselter USB-Stick.
  - Bei Verlust ist ein Zurücksetzen über Google möglich, weil die App-Signatur bei Google liegt.
- [ ] `keystore.properties.example` nach `keystore.properties` kopieren und ausfüllen (Pfad, Passwörter, Alias). Die
  Datei bleibt lokal. Alternativ die Umgebungsvariablen `PIP_KEYSTORE_FILE`, `PIP_KEYSTORE_PASSWORD`,
  `PIP_KEY_ALIAS`, `PIP_KEY_PASSWORD`.
- [ ] **Release bauen mit `tools/release.sh`**. Das Skript:
  - bricht ab, wenn kein Schlüssel eingerichtet ist;
  - lässt Lint und alle Tests laufen und baut das AAB;
  - bricht ab, wenn das AAB mit dem Debug-Schlüssel signiert ist;
  - legt AAB, `mapping.txt` und `SHA256SUMS` in `dist/release-<Version>/` ab. Der Ordner ist in `.gitignore`.
  - Probelauf mit einem Wegwerf-Schlüssel am 14.12.2026 bestanden, siehe Testbericht, Runde 7.
  Ohne Schlüssel baut `./gradlew :app:bundleRelease` ein **unsigniertes** AAB. So liegt es in `dist/` als
  `Sizeguard-1.0.0-release-unsigned.aab`: zum Prüfen, **nicht zum Hochladen**.
- [x] Version **1.0.0**, `versionCode` **3**. Bei jedem weiteren Upload `versionCode` erhöhen
  (`app/build.gradle.kts`).
- [ ] R8-Build vor dem Upload **auf Geräten testen**:
  - Die QA-Variante (`assembleQa`, `Sizeguard-1.0.0-test.apk`) entspricht dem Release, ist aber mit dem
    Debug-Schlüssel signiert und läuft neben der Store-Version (`media.butterweich.sizeguard.test`).
  - Sie ist gebaut, aber **nie auf einem Gerät ausgeführt** worden.
- [ ] Zuordnungsdatei (`mapping.txt`):
  - Das AAB enthält sie bereits (`BUNDLE-METADATA/com.android.tools.build.obfuscation/proguard.map`, im Probelauf
    gesehen).
  - Ob Play sie von dort automatisch übernimmt, im App-Bundle-Explorer nachsehen **[prüfen]**. Sonst
    `mapping-<Version>.txt` aus `dist/release-<Version>/` dort als Deobfuscation-Datei hochladen.
  - Fehlerberichte, die per „Problem melden“ kommen, macht `tools/retrace.sh <mapping.txt> <bericht.txt>` lesbar.
  - Die `mapping.txt` jeder veröffentlichten Version aufheben.

## E. Store-Eintrag

- [x] Texte (Entwurf): [STORE-TEXTE.md](STORE-TEXTE.md)
- [x] 5 Telefon-Screenshots 1080 × 1920 in `docs/bilder/store_*.png`: Ergebnis, Seiten, Ziehen, Limit,
  „Meine PDFs“. Google verlangt mindestens 2.
- [x] Motiv 1 zeigt jetzt den echten Messwert 4,7 MB (4.731.531 Bytes) statt des Beispielwerts 4,6 MB, ebenso
  „Meine PDFs“, Werbebilder und Video. Einheitlich überall.
- [x] Hi-Res-Icon 512 × 512, 32-Bit-PNG (RGBA): `marketing/brand/play-icon-512.png`, nach dem Logo der
  Auftraggeberin bzw. des Auftraggebers. Alternative Prompts für Nano Banana: [STORE-GRAFIK-PROMPTS.md](STORE-GRAFIK-PROMPTS.md).
- [x] Feature-Grafik 1024 × 500, 24-Bit-PNG: `marketing/store/feature-graphic-de.png` (deutscher Eintrag) und
  `feature-graphic-en.png` (alle anderen Sprachen). Sie ist zugleich das Titelbild des Store-Videos, deshalb bleibt
  die Bildmitte frei. Details: [STORE-TEXTE.md](STORE-TEXTE.md#icon-und-feature-grafik).
- [x] **Store-Video, eins für alle Sprachen:** `marketing/video/Sizeguard-Store-Video-16x9.mp4`.
  - Technik: 1920 × 1080, 35,5 s, 60 fps, H.264/AAC, −14 LUFS.
  - Inhalt: die App in Benutzung auf echten Bildschirmen, dazu Anwendungsfälle und Vorteile. Die kurzen Zeilen sind
    Englisch, die Oberfläche ist Englisch, ein Preis wird nicht gezeigt.
  - Ton: Song „Fresh Start“ (epshy) und 13 Soundeffekte, alle aus dem Artlist-Katalog. Die Liste steht in
    `marketing/README.md`.
  - Kurze Fassung ohne Sätze (22 s): `marketing/video/Sizeguard-Store-Video-INTL-16x9.mp4`.
  - Beide MP4 liegen mit der Artlist-Musik im öffentlichen Repository, auf Wunsch der Inhaberin bzw. des Inhabers.
    Die Artlist-Rohdateien und Tonspuren liegen nicht darin.
  - Das Video gehört nicht ins AAB. Im Store-Eintrag steht nur ein YouTube-Link.
- [ ] **Artlist-Lizenz prüfen, bevor das Video online geht** **[prüfen]**:
  - Deckt das Abo, über das die Dateien geladen wurden, YouTube und Werbung für eine verkaufte App ab?
  - Den YouTube-Kanal bei Artlist freigeben, damit Content-ID keinen Anspruch auf das Video erhebt.
- [ ] **Video auf YouTube hochladen (Freigabe der Inhaberin bzw. des Inhabers nötig, noch nicht geschehen):**
  - Sichtbarkeit „Öffentlich“ oder „Nicht gelistet“, nicht „Privat“;
  - Monetarisierung bzw. Werbung aus, Einbetten erlaubt;
  - als normales Video im Querformat, nicht als Short.
- [ ] Die URL in der Play Console im Store-Eintrag der **Standardsprache** eintragen. Übersetzte Einträge ohne eigenes
  Video übernehmen es. Deshalb bei den Übersetzungen nichts eintragen.
- Herkunft der Video-Anforderungen: Sie stammen aus Drittquellen. Die offizielle Hilfeseite von Google war von hier aus
  nicht erreichbar. Vor dem Upload in der Play Console gegenprüfen. **[prüfen]**
- [ ] Kontakt-E-Mail für den Store-Eintrag. Sie ist öffentlich und Pflicht. **Nicht** die Support-Adresse aus der
  App nehmen, sonst landet sie bei Adress-Sammlern. Vorschlag: eine eigene Adresse oder ein Alias nur für den
  Store, mit Spamfilter. Siehe [Fahrplan](FAHRPLAN.md), Phase 2.

## F. Pflicht-Testrunde vor der Produktion

- [ ] **Geschlossener Test mit mindestens 12 Testern, die 14 Tage am Stück dabei sind.**
  - Gilt für persönliche Konten, die nach dem 13.11.2023 erstellt wurden.
  - Erst danach kann man den Zugang zur Produktion beantragen. **[prüfen]**
  - Ob Organisationskonten ausgenommen sind, ist **unbestätigt**.
- [ ] Gerätematrix für diese Runde. Mindestens die Punkte aus [TESTBERICHT.md](TESTBERICHT.md#6-nicht-gelaufen-offene-prüfungen):
  - ein günstiges Gerät mit Android 8–10 und 2–3 GB RAM (ohne bzw. mit nachgerüsteter Fotoauswahl);
  - ein aktuelles Pixel- oder Samsung-Gerät mit Android 15/16, Gestennavigation und dunklem Design;
  - ein Tablet oder Faltgerät;
  - Flugmodus-Durchlauf: importieren, erstellen, lokal speichern;
  - echte Handyfotos, auch HEIC (ab Android 9) und WebP. HEIC erst nach diesem Test in den Store-Texten nennen;
  - **neu in 0.2.0:**
    - „Foto aufnehmen“ mit der Kamera-App des Geräts, auch wenn Android die App währenddessen beendet; Gerät ohne
      Kamera (Knopf fehlt);
    - „PDF verkleinern“ mit echten PDFs (Behörde, Bank, Scanner-App), einer passwortgeschützten PDF und einer PDF mit
      100 Seiten; PDF per „Teilen“ aus Mail und Dateien;
    - „Zwei Seiten auf ein Blatt“ mit Vorder- und Rückseite einer eigenen Karte, auch mit zwei Seiten, die nicht
      nebeneinander liegen; Auswahlmodus mit TalkBack;
    - Farbmodus „Dokument“ mit Schatten und farbigem Papier;
    - in „Meine PDFs“ mehrere auswählen und zusammen teilen bzw. speichern;
  - **neu in 1.0.0, „Problem melden“:**
    - aus „Datenschutz & Info“ und aus einem Fehlerbildschirm, mit Gmail und einer zweiten Mail-App (Outlook,
      Samsung E-Mail oder K-9/Thunderbird): Stehen Empfänger, Betreff und Text in der E-Mail?
    - Haken „Technische Angaben anhängen“ abwählen: Ist der Text dann ohne Angaben?
    - Gerät ohne Mail-App bzw. Mail-App deaktiviert: Dialog mit Adresse und „Kopieren“;
    - echten Absturz auslösen (nur im Debug-Build, z. B. mit `adb shell am crash media.butterweich.sizeguard.debug`)
      und neu starten: Frage „Sizeguard wurde unerwartet beendet“, dann „Ansehen“ bzw. „Nicht senden“. **[prüfen]**,
      ob `am crash` den Handler der App auslöst;
    - im Fehlerbericht nachsehen: keine Dateinamen, keine Pfade;
  - Teilen an Mail und Messenger, Speichern in „Dateien“ und auf Google Drive;
  - TalkBack-Durchlauf und 200 % Schrift. `LaengenTest` deckt seit 1.0.0 auch Auswahlmodus, Mehrfachauswahl und
    „Problem melden“ ab, aber nur als Robolectric-Messung. Auf dem Gerät besonders Türkisch und Französisch ansehen;
  - 10 bildlastige Fotos auf dem schwächsten Gerät: Dauer, Abbruch, Hintergrund.
- [ ] Nutzertest mit 5 Personen: [NUTZERTEST.md](NUTZERTEST.md). Erkenntnisse vor dem Release einarbeiten.

## G. Technische Restpunkte vor Version 1.0

- [x] „Datenschutz & Info“ in der App: Datenschutzerklärung, Version, Open-Source-Bibliotheken und Apache-2.0-Lizenztext
  (siehe [BIBLIOTHEKEN.md](BIBLIOTHEKEN.md)).
- [x] Fertige PDFs bleiben in „Meine PDFs“, bis die Person sie löscht. Der 24-Stunden-Cache entfällt.
- [x] Umsortieren per Ziehen: am Griff sofort, auf der Karte nach langem Druck, mit Auto-Scroll am Rand. Die Pfeile
  und TalkBack-Aktionen bleiben.
- [ ] Auf Geräten prüfen:
  - Ziehen mit Finger: Gefühl, Vibration, Auto-Scroll, Konflikt mit Scrollen;
  - Teilen aus Galerie, Google Fotos und Dateien-App in die App: ein und mehrere Bilder, auch während die App offen
    ist;
  - „Meine PDFs“ nach Neustart und App-Update.
- [x] Lint: 0 Fehler, 0 Warnungen (14.12.2026). Drei bewusste Ausnahmen stehen mit Begründung in `app/lint.xml`
  (targetSdk 36, Ordner `mipmap-anydpi-v26`, Indonesisch `id`/`in`).
- [ ] Auf Android 13+ prüfen: Erscheint Indonesisch unter Einstellungen → Apps → Sizeguard → Sprache?
- [x] Sprach-Aufteilung im Bundle abgeschaltet (`bundle { language { enableSplit = false } }`), damit eine pro App
  gewählte Sprache auch dann vollständig da ist, wenn sie nicht die Gerätesprache ist (Testbericht, Runde 8).
- [ ] Im geschlossenen Test (Play-Build) auf einem Handy mit anderer Systemsprache Sizeguard auf eine andere
  Sprache stellen: Sind alle Texte übersetzt?
- [ ] Dort auf Deutsch einen Entwurf anfangen, dann die Sprache der App auf Englisch stellen: Steht im Feld
  „File name“ jetzt „Documents“? Ein selbst eingetippter Name muss stehen bleiben (Testbericht, Runde 8).
- [x] „Problem melden“ (1.0.0): freiwillige E-Mail an den Support über die Mail-App, mit Vorschau und Abwahl der
  technischen Angaben. Fehlerbericht nach Absturz lokal, höchstens 30 Tage. Keine `INTERNET`-Berechtigung.
  10 Robolectric-Tests (`SupportTest`). Details: [DATENSCHUTZ-TECHNIK.md](DATENSCHUTZ-TECHNIK.md#2a-problem-melden-support-per-mail-app-ab-100).
- [ ] Support-Postfach einrichten, bevor die App veröffentlicht wird. Die Adresse ist im Code fest eingetragen
  (`SupportContact` in `app/src/main/kotlin/de/passtinsportal/app/support/Support.kt`).
