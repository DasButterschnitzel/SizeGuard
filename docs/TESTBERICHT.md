# Testbericht „Sizeguard“ (Arbeitstitel „Passt ins Portal“) 0.1.0

Stand: 14.12.2026. Alle Zahlen stammen aus tatsächlich gelaufenen Tests. Was **nicht** gelaufen ist, steht
ausdrücklich in Abschnitt 6.

## 1. Testumgebung: was wirklich getestet wurde

| | |
|---|---|
| Rechner | Linux-Container (x86_64), JDK 21, Gradle 9.9.4, Android-Gradle-Plugin 9.5.3 |
| Android-Emulator | **nicht verfügbar** (kein KVM im Container) |
| Echtes Gerät | **nicht verfügbar** |
| Android-Tests | **Robolectric 4.18.1**, Android-SDK 36, `GraphicsMode.NATIVE` |
| UI-Tests | Compose UI Test unter Robolectric (echte `MainActivity`, simulierte Systemdialoge) |
| PDF-Gegenprüfung in Tests | Apache PDFBox 3.0.8 (unabhängig vom eigenen PDF-Schreiber) |
| Lesbarkeit | Tesseract-OCR (deutsch) plus Sichtprüfung eines Kontaktbogens |

`GraphicsMode.NATIVE` nutzt Androids echte Grafikbibliothek (Skia mit libjpeg-turbo) als Host-Build.
`BitmapFactory` und `Bitmap.compress` liefen also mit echtem Android-Code, allerdings auf einem PC-Prozessor und nicht
auf einem Handy.

**Ergebnis aller automatischen Tests:** 129 von 129 bestanden. Davon laufen 50 im Kern (JVM) und 79 in der App
(Robolectric). Die Zahlen stammen aus den JUnit-Ergebnisdateien: 0 Fehler, 0 übersprungen.

- Letzter Lauf: 14.12.2026, 12:39 UTC, Befehl `./gradlew --offline :core:test --rerun :app:testDebugUnitTest --rerun`,
  Dauer 3:26 min, Exit-Code 0. In diesem Lauf liefen nur die Tests, kein Lint und kein Build der APKs.
- Gegenüber dem Lauf davor (125 Tests) kamen 4 Tests in `WerbeRohbildschirmeEnTest` dazu. Sie erzeugen echte
  Bildschirme für das Store-Video: Zuschneiden mit gefundenen Ecken, „zu groß“ und „aufgeteilt“ aus einem echten
  Export bei 1 MB sowie eine PDF-Seite in hoher Auflösung.
- Am App-Code selbst hat sich seit dem Bau der APKs nichts geändert, nur diese Testdatei.
- Der Lauf davor (125 Tests) lief zusammen mit Lint, Debug-APK, Test-APK und Release-Bundle in einem Durchgang,
  Exit-Code 0.

- Runde 5 (14.12.2026) brachte 2 neue App-Tests: `LaengenTest` (200 % Schrift in allen 10 Sprachen) und die
  Beispielzahlen im Fehlertext nach Region. Im ersten Durchgang schlug 1 Test fehl: `AppFlowTest` suchte
  „Datenschutzerklärung“, der Text enthält jetzt eine weiche Trennstelle („Datenschutz\u00ADerklärung“). Die Erwartung
  im Test wurde angepasst.
- Der erste Durchgang von Runde 4 hatte 1 Fehler von 73 App-Tests. `ScreensTest` erwartete die neue TalkBack-Aktion
  „Seite n zuschneiden“ noch nicht (siehe Abschnitt 5). Nach der Anpassung lief alles grün.
- Davor waren es 123 Tests, dann 98, 77 und 63.
- Die 25 Tests aus Runde 4 decken ab: Zuschneiden mit Kantensuche und Entzerrung, automatisches Aufteilen,
  Seitenformat A4 / US Letter / wie das Foto und Indonesisch. 12 davon laufen im Kern, 13 in der App, darunter 2
  Abläufe über die echte `MainActivity`.
- Die 14 Tests aus Runde 2 decken ab: Umsortieren per Ziehen, „Meine PDFs“, Teilen an die App, „Datenschutz & Info“,
  Ort- und Kameradaten in der PDF und Store-Motive.
- Die 21 Tests aus Runde 3 decken ab: Mehrsprachigkeit (5 in der App: Englisch als Standard, Deutsch unverändert,
  Französisch mit eigenen Einheiten, Polnisch mit vier Mehrzahlformen, jede Sprache lädt eigene Texte; 2 im Kern:
  sprachneutrale Größenangaben und Dateinamen mit fremden Schriftzeichen) sowie je 7 deutsche und englische
  Rohbildschirme für die Werbung.

## 2. Testdaten: nur synthetisch

Alle Eingaben werden per Programm erzeugt (`core/src/testFixtures/.../TestDataSet.kt`). Es gibt **keine echten
Ausweise, Bescheide oder Bewerbungsunterlagen**. Jede Seite trägt den Aufdruck „MUSTER – synthetisches Testdokument“.

| Datei | Inhalt | Größe |
|---|---|---|
| `foto1_entgelt_exif6.jpg` | Hochformat-Abrechnung, Sensor quer gespeichert, EXIF 6, GPS + Kameradaten | 12 MP |
| `foto2_kontoauszug_quer.jpg` | Querformat-Tabelle, EXIF 1, leicht schief | 12 MP |
| `foto3_miete_exif3.jpg` | Hochformat, kopfüber gespeichert, EXIF 3 | 12 MP |
| `foto4`–`foto7` | weitere Dokumentfotos (EXIF 8, 6, 1, 6) | je 12 MP |
| `bildlastig_01`–`10.jpg` | detailreiche Farbfotos 4032 × 3024, Qualität 95 | je ≈ 7,4 MB |
| `riesig_50mp.jpg` | Dokumentfoto 6120 × 8160 | 50 MP |
| `screenshot_transparent.png` | PNG 1080 × 2400 mit transparentem Hintergrund | |
| `kaputt_abgeschnitten.jpg` | JPEG nach 60 % abgeschnitten | |
| `kaputt_kein_bild.jpg` | Textdatei mit `.jpg`-Endung | |

Jede Musterseite enthält feste Kleingedruckt-Zeilen in 6, 7, 8 und 10 pt, eine kontrastarme graue Zeile, eine blaue
Zeile und feine Tabellen.

Die Fotos sind „abfotografiert“ simuliert: Schreibtisch, Neigung, Schatten, Licht, Rauschen, leichte Unschärfe.

Erzeugen: `./gradlew :core:writeTestImages -Pout=<Ordner>`. Das schreibt auch die Druckvorlagen für den Nutzertest.

## 3. Eingangs- und Exportgrößen (gemessen)

Alle Exportgrößen sind die gemessene Länge der fertigen Datei. Bei jedem Erfolg wurde die Seitenzahl unabhängig mit
PDFBox geprüft.

### 3a. Android-Bildpipeline (Robolectric, echte Android-Dekodierung und -Kodierung)

| Fall | Eingang | Ergebnis | Dauer* |
|---|---|---|---|
| 3 gemischte Handyfotos → 5 MB | 6.617.935 B | 2,5 MB · unter 5 MB · 3 Seiten (**2.531.219 B**), Stufen [0, 0, 0] | 0,5 s |
| 7 Dokumentfotos → 5 MB | 15.695.232 B | 4,7 MB · unter 5 MB · 7 Seiten (**4.731.531 B**), Stufen [1, 0, 0, 1, 1, 1, 1] | – |
| 10 bildlastige Seiten → 5 MB | 74.170.465 B | 4,8 MB · unter 5 MB · 10 Seiten (**4.802.079 B**), Stufen [3, 2, 3, 3, 3, 3, 3, 1, 3, 3] | 4,7 s |
| 10 bildlastige Seiten → 2 MB | 74.170.465 B | 1,9 MB · unter 2 MB · 10 Seiten (**1.952.774 B**), Stufen [6, 6, 5, 6, 6, 5, 6, 5, 6, 6] | 4,5 s |
| 10 bildlastige Seiten → 1 MB | 74.170.465 B | **zu groß**, mindestens 1.572.733 B. Vorschlag: 2 MB oder Seiten 1–6 + 7–10 (Lauf vom 13.12., vor dem Ausgleich der Teile; siehe 3c) | 4,5 s |

### 3b. Kern (JVM, Java-eigener JPEG-Kodierer, gleiche Logik)

| Fall | Eingang | Ergebnis | Dauer* |
|---|---|---|---|
| 3 gemischte Handyfotos → 5 MB | 6.617.935 B | 2,6 MB · unter 5 MB · 3 Seiten (**2.686.022 B**), Stufen [0, 0, 0] | 0,9 s |
| 10 bildlastige Seiten → 10 MB | 74.170.465 B | 9,6 MB · unter 10 MB · 10 Seiten (**9.630.245 B**), überwiegend Stufe 1 | 11,9 s |
| 10 bildlastige Seiten → 5 MB | 74.170.465 B | 4,8 MB · unter 5 MB · 10 Seiten (**4.816.953 B**), Stufen 3–4, 2600 × 1950 px | 12,0 s |
| 10 bildlastige Seiten → 2 MB | 74.170.465 B | 1,9 MB · unter 2 MB · 10 Seiten (**1.945.526 B**), Stufen 5–6, überwiegend 2000 × 1500 px | 11,9 s |
| 3 Fotos → 0,1 MB (extrem klein) | 6.617.935 B | **zu groß**, mindestens 615.329 B, Seite 1 allein zu groß. Keine PDF, keine Reste | 3,3 s |

### 3c. Aufteilen (Kern, JVM, Lauf vom 14.12.2026)

| Fall | Eingang | Ergebnis | Dauer* |
|---|---|---|---|
| 10 bildlastige Seiten → 1 MB, automatisch aufgeteilt | 74.170.465 B | 2 PDFs: **890.901 B** (5 Seiten) + **888.709 B** (5 Seiten), beide unter 1 MB | 15,1 s |

Ohne Aufteilen ergibt derselbe Fall „zu groß“ (siehe 3a). Die Aufteilung gleicht die Teile aus: 5 + 5 Seiten statt
6 + 4, damit die größte Datei möglichst klein bleibt. Über die echte Oberfläche (`ZuschnittAufteilenFlowTest`,
Android-Kodierung) prüft der Test dieselben Bedingungen: jede Datei ≤ Ziel, Seitenzahl je Teil, Dateinamen. Die Bytes
dieses Laufs hat der Test nicht protokolliert.

\* Dauer auf dem Build-Rechner, **nicht** auf einem Handy. Gerätezeiten wurden nicht gemessen (siehe Abschnitt 6).
Der Lauf vom 14.12.2026 ergab in allen Fällen aus 3b wieder dieselben Bytes. Nur die Dauer lag diesmal höher: 14,7–15,9 s statt rund
12 s. Der Grund wurde nicht untersucht.

Ein zweiter, vollständiger Testlauf am 13.12.2026 ergab dieselben Bytes und Stufen in allen Fällen. Die Ausgabe ist
also reproduzierbar. Nur die Dauer schwankte um bis zu ±7 %.

Geprüft wurde in jedem Erfolgsfall:

- gemessene Bytes = vorhergesagte Bytes, und beide liegen ≤ Ziel;
- Seitenzahl stimmt;
- Reihenfolge stimmt: Farbmarker je Seite, im Bild der gerenderten PDF gefunden;
- Drehung stimmt: Der Marker liegt oben links;
- Hochformat liegt auf A4 hoch, Querformat auf A4 quer;
- weder `Exif` noch die Kamera-Kennung („PIPTestkamera“, „Modell-GEHEIM-42“) kommen in der PDF vor;
- kein Info-Dictionary und kein XMP;
- die Originale haben nach dem Export dieselbe Dateigröße (Längenvergleich, kein Byte-für-Byte-Vergleich). Der Export liest
  nur; die App arbeitet auf Kopien im Entwurfsordner.

## 4. Beobachtete Qualität und Lesbarkeitsprüfung

Größe je Qualitätsstufe für ein Dokumentfoto (`foto1`) und ein bildlastiges Foto, gemessen in Bytes:

| Stufe | Einstellung | Dokumentfoto | Bildlastig |
|---|---|---|---|
| 0 | 3000 px / Q85 | 932.388 | 1.586.659 |
| 1 | 3000 px / Q75 | 656.069 | 986.150 |
| 2 | 3000 px / Q65 | 526.679 | 738.747 |
| 3 | 2600 px / Q65 | 421.846 | 550.525 |
| 4 | 2600 px / Q55 | 360.329 | 434.226 |
| 5 | 2300 px / Q55 | 303.647 | 343.339 |
| 6 | 2000 px / Q55 | 226.883 | 177.196 |
| 7 (Untergrenze) | 2000 px / Q50 | 216.689 | 159.680 |

**Sichtprüfung** (Kontaktbogen `docs/bilder/lesbarkeit_stufen.jpg`, Ausschnitt mit dem Kleingedruckten, vergrößert):

- Bis zur Untergrenze (2000 px / Q50) sind 6-, 7-, 8- und 10-pt-Zeilen lesbar.
- Bei 1400 px / Q40 ist 6 pt verwaschen.
- Bei 1000 px / Q30 ist 6–8 pt unlesbar.
- Deshalb geht die App nie unter 2000 px / Q50.

![Kontaktbogen der Qualitätsstufen](bilder/lesbarkeit_stufen.jpg)

**OCR als Hilfsmaß** (Tesseract `deu`, Anteil erkannter Wörter je Zeile; Werkzeug `tools/lesbarkeit.py`):

| Stufe | 6 pt | 7 pt | 8 pt | 10 pt | Fußzeile 7 pt |
|---|---|---|---|---|---|
| Original | 100 % | 100 % | 95 % | 100 % | 100 % |
| Stufe 3 (2600 / Q65) | 92 % | 100 % | 95 % | 100 % | 100 % |
| Stufe 7 (2000 / Q50) | 92 % | 73 % | 100 % | 100 % | 89 % |
| 1400 / Q40 (nicht verwendet) | 31 % | 80 % | 79 % | 92 % | 78 % |
| 1000 / Q30 (nicht verwendet) | 15 % | 27 % | 42 % | 77 % | 33 % |

Die OCR schwankt stark. Selbst im Original erkennt sie die graue Zeile nur zu 25 % (über alle Stufen 17–33 %) und die blaue zu 0 %. Für Stufe 0
liefert sie bei 6 pt nur 38 %. Sie dient deshalb nur als Plausibilitätsprüfung. Entscheidend war die Sichtprüfung.

**Einschränkung:** Die synthetischen „bildlastigen“ Fotos bestehen aus Rauschen und Formen. Sie werden bei niedriger
Auflösung ungewöhnlich klein. Echte Fotos mit viel Struktur, etwa Stoff, Laub oder Kies, werden vermutlich größer.

- Bei 10 solchen Seiten und 2 MB rechne ich eher mit der Meldung „zu groß“ als mit einem Erfolg.
- Das ist gewolltes Verhalten (keine unleserliche PDF).
- Die genaue Grenze muss mit echten Handyfotos auf Geräten gemessen werden.

## 5. Abnahmetests aus dem Auftrag

| Abnahmetest | Status | Wo / wie |
|---|---|---|
| 3 gemischte Fotos → richtige Reihenfolge und Drehung, PDF < 5 MB | ✅ automatisiert | `PdfExporterTest`, `AndroidPipelineTest`, `AppFlowTest` (über die echte Oberfläche) |
| 10 bildlastige Seiten → strikt unter Limit oder verständlicher Fehler | ✅ automatisiert | 5/10/2 MB Erfolg, 1 MB verständliche Absage mit Vorschlägen |
| Extrem kleines Limit | ✅ automatisiert | 0,1 MB → Absage, keine Datei, kein grüner Haken (`PdfExporterTest`, `AppFlowTest`) |
| Beschädigte Eingabe | ✅ automatisiert | Import meldet die Datei einzeln mit Grund, Rest wird übernommen. Beim Export: Fehler mit Seitennummer |
| Doppelter Dateiname | ✅ automatisiert | `PdfExporterTest`. In der App liegt zusätzlich jede PDF in einem eigenen Ordner |
| Abbruch | ✅ automatisiert | Kern und Oberfläche: keine Reste, neuer Versuch klappt |
| Wenig Speicher | ✅ simuliert | Freier Speicher wird im Test vorgegeben (`StorageInfo`). **Nicht** auf einem vollen Gerät getestet |
| Erneuter Versuch | ✅ automatisiert | nach Abbruch, nach Speicherfehler, nach „zu groß“ mit höherem Limit |
| Flugmodus: Import, Erstellen, lokal speichern | ❌ **nicht gelaufen** | Kein Gerät. Belegt ist nur: Die App fordert **keine** Internet-Berechtigung an (Manifest-Test und `aapt2` an der APK). Netzwerk kann sie also gar nicht nutzen |
| Vorschau, Größenanzeige, Teilen, Speichern auf Emulator/Gerät | ❌ **nicht gelaufen** | Unter Robolectric getestet (siehe unten). Auf Emulator und Gerät nicht |
| Automatische Tests: Größenentscheidung, Exportgrenzen, Metadaten, Seitenerhalt | ✅ | `SizeLimitTest`, `SizeFormatTest`, `ExportPlannerTest`, `PdfWriterTest`, `PdfExporterTest` |
| Visuelle Lesbarkeitsprüfung | ✅ | Kontaktbogen plus OCR (Abschnitt 4) |

Was die Oberflächentests unter Robolectric konkret prüfen (`AppFlowTest`, `ScreensTest`):

- **Fotoauswahl:** Die App startet die Systemauswahl `MediaStore.ACTION_PICK_IMAGES`. Kein Galeriezugriff.
- **Seitenliste:**
  - Seiten hoch und runter verschieben, drehen, entfernen;
  - **Ziehen am Griff:** Seite 1 auf Seite 2 ziehen ergibt genau einen Tausch, Nummern und TalkBack-Texte stimmen
    danach;
  - **Langes Drücken auf die Karte:** Seite 3 ganz nach oben ziehen tauscht schrittweise zu [3, 1, 2];
  - **Kurzes Wischen** auf der Karte ohne langes Drücken verschiebt nichts (Scrollen bleibt möglich);
  - **Auto-Scroll:** 7 Seiten, Seite 1 am unteren Rand 3 s halten, danach steht sie auf Position 5 oder tiefer;
  - „Rückgängig“ in der Snackbar;
  - TalkBack-Aktionen auf jeder Seitenkarte;
  - Berührungsflächen ≥ 48 dp.
- **Limit:**
  - 5 MB ist vorausgewählt, 2 und 10 MB sowie ein eigenes Limit sind wählbar;
  - „1.000“ wird abgelehnt, ohne Export;
  - Dateiname vorbelegt mit „Unterlagen“.
- **Ergebnis:**
  - Ergebniszeile, exakte Bytes und Hinweistext;
  - „Teilen“ und „Speichern“ **nur** bei Erfolg;
  - bei „zu groß“ und bei Fehlern gibt es keinen Teilen-Knopf.
- **Teilen:**
  - `ACTION_SEND` über das Sharesheet, Typ `application/pdf`;
  - `content://<Paket>.dateien/pdf/…` mit **nur Lesezugriff**;
  - Die über den FileProvider gelesenen Bytes sind identisch mit der Datei.
- **„Meine PDFs“:**
  - Nach dem Export liegt die PDF in der Ablage. „Neu beginnen“ und ein neuer ViewModel (≙ Neustart) ändern daran
    nichts.
  - Aus der Ablage teilen: genau diese Bytes.
  - Umbenennen direkt in der Karte. „Zurück“ bricht ab, ohne etwas zu ändern. Danach heißt die Datei
    „Lohn Juni.pdf“.
  - Ansehen öffnet die Vorschau der umbenannten Datei.
  - Löschen mit Rückfrage: Datei weg, Hinweis „Gelöscht: …“, Startbildschirm ohne „Meine PDFs“.
  - Defekte Einträge (ohne `info.json`, ohne PDF, kaputtes JSON) werden übersprungen.
  - Halbfertige Exporte werden beim Start erst nach 10 Minuten aufgeräumt.
- **Teilen an die App:**
  - Das Manifest meldet die App für `SEND` und `SEND_MULTIPLE` mit Bildern an.
  - Zwei geteilte Bilder ergeben 2 Seiten, ein weiteres 3.
  - Eine defekte Datei wird einzeln gemeldet.
  - Ein `VIEW`-Intent wird ignoriert.
- **Datenschutz & Info:** erreichbar vom Startbildschirm. Datenschutzerklärung, Version 0.1.0 und
  Apache-2.0-Lizenztext lassen sich aufklappen, alles ohne Internet.
- **Ort- und Kameradaten:**
  - Ein Testfoto bekommt GPS, Hersteller, Modell und Aufnahmezeit.
  - Nach dem Export (Android-Kodierung) steht keiner dieser Werte in der PDF, und es gibt kein APP1-Segment.
- **Speichern:**
  - Systemdialog `ACTION_CREATE_DOCUMENT` mit Vorschlag „Unterlagen.pdf“;
  - danach Kopie und Kontrolle durch Zurücklesen, Meldung „Gespeichert: Unterlagen.pdf“;
  - Der Dokumentanbieter wurde dabei simuliert.
- **Vorschau:** öffnen, vergrößern (100 % → 150 %), blättern, zurück.
- **Datenschutz und Entwurf:**
  - keine Berechtigungen für Internet, Netzwerkstatus, Speicher oder Medien;
  - Backup aus;
  - Der Entwurf liegt in `no_backup` und übersteht einen Neustart.
- **Große Systemschrift (200 %):** Die Hauptknöpfe bleiben erreichbar. Kontrollbilder:
  `docs/bilder/schrift200_*.png`.

### Fehler, die diese Tests gefunden haben (behoben)

1. **„Rückgängig“-Snackbar verschwand sofort.**
   - Ursache: Das Quittieren der Meldung beendete die laufende Anzeige.
   - Betraf auch die Meldung „Gespeichert“.
   - Behoben in `ui/App.kt`.
2. **ViewModel mit falscher Application.**
   - Der Standard-Factory-Zwischenspeicher kann eine veraltete Application liefern. Das zeigte sich unter Robolectric
     zwischen Tests.
   - Jetzt gibt es eine explizite Factory, die die Application aus den CreationExtras nimmt.
3. **Ergebniszeile brach ungünstig um** („… · 7 | Seiten“).
   - Jetzt bleiben Zahl und Einheit zusammen.
4. **Aktionsknöpfe der Seitenkarte brachen auf 360 dp in zwei Zeilen um.**
   - Die Miniatur ist jetzt 100 dp breit, die vier Knöpfe passen in eine Zeile.
5. **Auto-Scroll beim Ziehen lief jeden Frame,** auch wenn der Finger in der Mitte stillstand.
   - Aufgefallen, weil der Test nie zur Ruhe kam.
   - Jetzt läuft die Schleife nur, solange die Seite über den Rand ragt, und stoppt am Listenende.
6. **Umbenennen im Dialog hing unter Robolectric.**
   - Schon ein minimaler Material-Dialog mit Textfeld wurde nie „idle“.
   - Ob das auch auf Geräten Folgen hätte, ist offen.
   - Das Umbenennen läuft jetzt direkt in der Karte, ohne eigenes Fenster.
7. **Teilen schlug im zweiten Test fehl** („Failed to find configured root“).
   - Ursache: `FileProvider` merkt sich seine Pfade in einem statischen Zwischenspeicher.
   - Robolectric gibt jedem Test einen neuen Datenordner im selben Prozess, auf dem Gerät ändert er sich nie.
   - Der Test leert den Zwischenspeicher. An der App ändert sich nichts.

**Hinweis zu den Zieh-Tests:** Ein einzelner `performTouchInput`-Block stellt alle Bewegungen ohne Bildaufbau
dazwischen zu. Auf dem Gerät kommt zwischen zwei Touch-Ereignissen normalerweise ein Frame. Deshalb schicken die
Tests jede Bewegung einzeln. Wie sich das Ziehen mit einem echten Finger anfühlt, ist **nicht geprüft**.

### Zuschneiden, Aufteilen, Seitenformat (Runde 4, 14.12.2026)

| Geprüft | Wie | Ergebnis |
|---|---|---|
| Viereck-Logik: viermal drehen ergibt dasselbe Viereck; überkreuzte und winzige Vierecke sind ungültig; Ausgabegröße folgt den längeren Kanten | `ZuschnittTest` (Kern) | ✅ |
| Kantensuche findet das schräg fotografierte Blatt; kein Treffer bei Bildschirmfoto, Farbfoto oder formatfüllendem Papier | `ZuschnittTest` (Kern, synthetische Fotos), `ZuschnittAufteilenScreensTest` (Android-Bitmap, `foto6`) | ✅ |
| Entzerrung: ein schräges Viereck wird ein gerades Rechteck; der Zuschnitt lädt scharf, auch nach Drehen | `ZuschnittAufteilenScreensTest` (echte Android-Grafik, `setPolyToPoly`) | ✅ |
| Zuschneiden-Bildschirm: Vorschlag übernehmen, Ecke ziehen (mit Lupe), ungültiges Viereck sperrt „Übernehmen“, Foto nicht ladbar ergibt eine Meldung statt Absturz | `ZuschnittAufteilenScreensTest`, Kontrollbilder `docs/bilder/zuschnitt.jpg`, `docs/bilder/zuschnitt_lupe.jpg` | ✅, Sichtprüfung |
| Seitenliste: Tipp auf das Vorschaubild öffnet den Zuschnitt, auch per TalkBack-Aktion „Seite n zuschneiden“; „Zugeschnitten“ steht an der Karte | `ZuschnittAufteilenScreensTest`, `ScreensTest` | ✅ |
| Ganzer Ablauf über die echte `MainActivity`: Kantensuche, Übernehmen, viermal Drehen (Zuschnitt dreht mit), Format „Wie das Foto“, Entwurf übersteht Neustart, PDF-Seite hat das Seitenverhältnis des Zuschnitts (lange Kante 841,89 pt) | `ZuschnittAufteilenFlowTest` | ✅ |
| Seitenformat A4 / US Letter / wie das Foto: richtige Seitengröße, Vorhersage der Bytes exakt, Vorgabe nach Region | `PdfWriterTest`, `PdfExporterTest` | ✅ |
| Aufteilen im Kern: 10 bildlastige Seiten bei 1 MB ergeben mehrere PDFs, jede unter dem Limit, Reihenfolge über alle Teile erhalten, keine Reste bei Abbruch oder Fehler; Aufteilung gleicht die Teile aus | `PdfExporterTest`, `ExportPlannerTest` | ✅ (Bytes siehe Abschnitt 3c) |
| Aufteilen über die echte Oberfläche: „zu groß“ → „Auf n PDFs aufteilen, je unter 1 MB“ → jede Datei ≤ Ziel, Dateinamen „Unterlagen (Teil i von n).pdf“, alle in „Meine PDFs“, Arbeitsordner leer | `ZuschnittAufteilenFlowTest` | ✅ |
| Ergebnisseite „2 PDFs sind fertig“: je Teil Größe, Limit, Seitenzahl, Dateiname, Vorschau, Teilen, Speichern | `ZuschnittAufteilenScreensTest`, Kontrollbild `docs/bilder/aufgeteilt.png` (Vorschaubilder darin noch beim Laden) | ✅, Sichtprüfung |
| „Alle teilen“: `ACTION_SEND_MULTIPLE` mit allen Dateien, nur Lesezugriff, Bytes über den FileProvider identisch | `ZuschnittAufteilenFlowTest` | ✅ |
| „Alle in einen Ordner speichern“: startet die Ordnerauswahl `ACTION_OPEN_DOCUMENT_TREE` | `ZuschnittAufteilenFlowTest` | ✅ nur der Aufruf; das Schreiben in einen echten Ordner ist **nicht** getestet |

**Fehler, den diese Tests gefunden haben (behoben):** Das Ziehen einer Ecke griff die Ecke erst nach der
Berührungsschwelle („touch slop“). Bei einer schnellen ersten Bewegung verfehlte der Finger so die Ecke, und nichts
bewegte sich. Jetzt wird die Ecke beim Aufsetzen gegriffen, und der Abstand zwischen Finger und Ecke bleibt erhalten.

**Angepasster Test:** `ScreensTest` erwartete vier TalkBack-Aktionen auf der Seitenkarte. Jetzt sind es fünf, neu ist
„Seite n zuschneiden“. Die Erwartung im Test wurde entsprechend ergänzt.

### Mehrsprachigkeit (10 Sprachen)

| Geprüft | Wie | Ergebnis |
|---|---|---|
| Alle 10 Sprachen laden ihre eigenen Texte | `LocalizationTest`: Dateiname je Sprache, Rückfall auf Englisch (z. B. Russisch) | ✅ |
| Indonesisch: Das Gerät meldet `id`, Android sucht im Ordner `values-in` | `LocalizationTest`: „4,7 MB · di bawah 5 MB · 7 halaman“, „4.731.531 byte“, „1 halaman“ wie „7 halaman“ | ✅ |
| Zahlen-, Listen- und Pluralformate | `LocalizationTest`: en „4.7 MB · under 5 MB · 7 pages“, de „4,7 MB · unter 5 MB · 7 Seiten“, fr „4,7 Mo · moins de 5 Mo“, pl 1 strona / 2 strony / 5 stron / 22 strony | ✅ |
| Englische Oberfläche als Bild | `WerbeRohbildschirmeEnTest`: 7 Bildschirme mit englischen Texten; prüft „Sizeguard“ und „4.7 MB“ (Punkt als Dezimaltrenner) | ✅, Sichtprüfung der Bilder |
| Vollständigkeit der Übersetzungen | `tools/check_strings.py` (Schlüssel, Platzhalter, Plurale nach CLDR, Apostrophe, Leerzeichen vor Einheiten) über alle 9 Übersetzungen | 0 Fehler (Runde 1: 4 Längenhinweise) |
| Lint `MissingQuantity` | Form „many“ für es, fr, it, pt-BR ergänzt (greift bei genau 1 000 000) | behoben |

| Beispielzahlen im Fehlertext „eigenes Limit“ | `LocalizationTest`: en „0.1 … 100 … 3.5“, de „0,1 … 3,5“, es-ES „3,5“, es-MX „3.5“ aus demselben Ordner `values-es` | ✅ |
| **Länge bei 200 % Schrift, alle 10 Sprachen** | `LaengenTest` (neu, siehe unten): 13 Bildschirme × 10 Sprachen auf einem kleinen Handy (360 dp breit), automatisch ausgewertet, dazu 130 Kontrollbilder | **0 Befunde** (erster Lauf: 34) |

**Längentest bei 200 % Schrift (`LaengenTest`, 14.12.2026).** Der Test zeigt jeden wichtigen Bildschirm in allen
10 Sprachen bei doppelter Schriftgröße: Start, Seitenliste mit geöffnetem Menü, Zuschneiden (mit und ohne gefundene
Kanten), Limit mit Fehlertext, Export, „Datei ist zu groß“ (zwei Varianten), Ergebnis, Aufteilen, „Meine PDFs“ und
„Datenschutz & Info“. Er wertet jeden Text über Androids eigenes Text-Layout aus und meldet drei Fehlerarten:
- **abgeschnitten**: Eine Zeile ist breiter als ihr Platz, oder der Text passt nicht in seine Zeilenzahl.
- **verdeckt**: Ein Text in der Titelzeile wird vom umgebenden Element unten beschnitten.
- **Wortumbruch**: Ein Wort bricht mitten im Wort um, ohne Trennstrich. Umbrüche an einer Silbe mit Trennstrich und
  an weichen Trennstellen gelten als richtig. In E-Mail-Adressen ist der Umbruch an jeder Stelle erlaubt.

Der erste Lauf fand 34 Befunde. Echte Fehler waren Wörter, die mitten im Wort umbrachen: in den zwei halben Knöpfen
beim Zuschneiden (fr „Détectio|n auto“, tr „Kenarlar|ı bul“, es „Foto complet|a“), in den Knöpfen der Karten in
„Meine PDFs“ (es „Guard|ar“, fr „Enregist|rer“, pl „Zapis|z“, pt „Sal|var“), im längsten Menüpunkt
(„…automáticament|e“ in es, fr, it, pt-BR) und in langen Fachwörtern im Datenschutztext (de
„Datenschutzerkläru|ng“, „Aufsichts|behörde“, nl „Verwerkingsverantwoo|rdelijke“). Die übrigen Befunde waren
Fehlalarme der ersten Testfassung: Text hinter der unteren Leiste, der beim Scrollen voll lesbar ist.

Behoben durch:
- Knöpfe beim Zuschneiden stehen jetzt untereinander, sobald die Beschriftungen nebeneinander nicht in eine Zeile
  passen (`ButtonsSideBySideOrStacked`). Bei normaler Schrift bleiben sie nebeneinander.
- Die Knöpfe der Karten in „Meine PDFs“ rutschen bei Platzmangel in eine zweite Zeile (`FlowRow`).
- Kürzerer Menüpunkt in es, fr, it, pt-BR (z. B. „Recorte automático de todas las páginas“).
- Weiche Trennstellen (U+00AD) in langen deutschen und niederländischen Fachwörtern, dazu Silbentrennung nur auf
  dem Bildschirm „Datenschutz & Info“. Ohne eingeschaltete Silbentrennung beachtet Android weiche Trennstellen nicht,
  das hat der Test gezeigt.
- Ein Versuch mit Silbentrennung für die ganze App wurde verworfen: Android trennt dann auch kurze Wörter wie
  „Fo-tos“ oder „Hala-man 1“, das liest sich schlechter.

Der Test stellt für jede Sprache die Systemsprache um, damit die Silbentrennung die Regeln der jeweiligen Sprache
nutzt, wie auf dem Gerät. Grenzen: Robolectric nutzt Androids echte Textbibliothek (Minikin) und Schrift (Roboto),
aber kein echtes Handy. Systemleisten, Herstellerschriften und Anzeigegröße („Display size“) fehlen.

**Nicht geprüft:** TalkBack mit echter Sprachausgabe in den übersetzten Sprachen, Herstellerschriften (z. B. Samsung
One UI) und die Kombination aus 200 % Schrift und vergrößerter Anzeige. Siehe [UEBERSETZUNG.md](UEBERSETZUNG.md).

## 6. Nicht gelaufen: offene Prüfungen

Diese Punkte sind **nicht getestet** und müssen vor einer Veröffentlichung auf echten Geräten geprüft werden:

1. **Kein Emulator, kein Gerät.** Die App wurde nie auf Android-Hardware gestartet. Die APKs sind gebaut und signiert,
   aber nicht installiert.
2. **System-PDF-Prüfung (`PdfRendererVerifier`) und Vorschau-Rendering mit `PdfRenderer`.** Robolectric kann sie nicht
   ausführen. In allen Tests prüfte und renderte PDFBox.
3. **Flugmodus-Test** (Import, Erstellen, lokal speichern).
4. **Echte Systemdialoge:**
   - Fotoauswahl auf Android 13+;
   - Teilen **an** die App aus Galerie, Google Fotos und Dateien, auch während die App schon offen ist (`singleTask`);
   - Backport über Google-Play-Dienste auf Android 8–12;
   - Speichern in „Dateien“, Google Drive und SD-Karte;
   - Teilen an Mail- und Messenger-Apps.
5. **Tempo und Speicher auf günstigen Geräten,** etwa 2–3 GB RAM: 10 bildlastige Seiten, 50-MP-Fotos, Abbruch mitten
   im Export, App im Hintergrund während des Exports.
6. **HEIC- und WebP-Fotos.**
   - Nur JPEG und PNG gelten als unterstützt und wurden getestet.
   - Andere Formate werden importiert, wenn das System sie dekodieren kann. Die App kennzeichnet sie dann mit „bitte in
     der Vorschau prüfen“ und bewirbt sie nirgends.
   - Viele Handys liefern HEIC. Das muss auf Geräten geprüft werden.
7. **Darstellung auf echten Geräten:** Edge-to-Edge mit echter Statusleiste und Gestennavigation (Robolectric hat keine
   Systemleisten), dunkles Design, Tablets und Faltgeräte, Tastatur über dem Limit-Feld.
8. **TalkBack** mit echter Sprachausgabe. Getestet sind nur die Semantik-Einträge.
9. **Die optimierte Testversion (`qa`, mit R8)** lief in keinem Test. Alle Tests nutzen die Debug-Variante.
10. **Echte Handyfotos.** Alle Messungen nutzen synthetische Fotos (siehe Einschränkung in Abschnitt 4).
11. **Ob Portale die Dateien annehmen.** Nicht geprüft und nicht Ziel der App.
12. **Ziehen mit dem Finger:**
    - Gefühl, Vibration (`LongPress`, `SegmentTick`) und Auto-Scroll-Tempo auf echten Geräten;
    - ob Scrollen und langes Drücken sich in die Quere kommen.
13. **„Meine PDFs“ über ein App-Update hinweg** und bei vollem Speicher.
14. **Andere Sprachen als Deutsch und Englisch auf einem echten Gerät:** TalkBack-Ansagen mit echter Sprachausgabe,
    Herstellerschriften und vergrößerte Anzeige. Länge und Umbrüche bei 200 % Schrift prüft jetzt `LaengenTest` für
    alle 10 Sprachen (0 Befunde). Die Sprache hat ein unabhängiges KI-Lektorat geprüft (Vorgabe: nur KI, siehe
    [UEBERSETZUNG.md](UEBERSETZUNG.md)).
15. **Zuschneiden auf dem Gerät:**
    - Kantensuche mit echten Handyfotos: Tischmaserung, Schatten, Blitz, weißes Papier auf weißem Tisch. Getestet
      sind nur synthetische Fotos.
    - Ecken mit dem Finger ziehen: Ob die Lupe hilft und ob der Greifradius von 48 dp um jede Ecke reicht, ist offen.
    - Speicherbedarf beim Entzerren großer Fotos (Vorschau max. 1600 px, Export bis zur Stufen-Obergrenze) auf
      günstigen Geräten.
16. **Aufteilen auf dem Gerät:**
    - „Alle in einen Ordner speichern“ schreibt in einen echten Ordner (Dateien-App, Google Drive, SD-Karte).
      Robolectric kann die Ordnerauswahl nicht ausführen, geprüft ist nur der Aufruf.
    - „Alle teilen“ mit echten Mail- und Messenger-Apps. Manche Apps nehmen nur eine Datei an.
    - Dauer bei vielen Seiten: Jeder Teil wird einzeln exportiert.
17. **Seitenformat „Wie das Foto“** in verschiedenen PDF-Apps und Portalen. Manche Portale erwarten vielleicht A4.

## 7. Weitere offene Punkte

- **„Meine PDFs“ wächst, bis die Person löscht.** Die App zeigt die Gesamtgröße oben in der Liste, löscht aber
  nichts selbst. Ob eine Erinnerung bei viel Speicher nötig ist, soll der Nutzertest zeigen.
- **Store-Motiv 1 zeigt den echten Messwert.** Der Lauf mit den 7 Testfotos ergab 4,7 MB (4.731.531 B). Diesen Wert
  zeigen jetzt Motiv 1, „Meine PDFs“ (erster Eintrag), die Werbebilder und das Promo-Video. Der frühere Beispielwert
  4,6 MB aus dem Auftrag kommt nicht mehr vor.
- **Lint (14.12.2026):** 0 Fehler, 10 Warnungen.
  - `OldTargetApi`: targetSdk 36 ist bewusst gewählt. Play verlangt 36, und Android 17 ist hier nicht testbar.
  - `UseKtx` (6×): reine Stilfrage.
  - `ObsoleteSdkInt`: Ordner `mipmap-anydpi-v26`. Ohne `-v26` schlug der Ressourcen-Build fehl.
  - `UnusedTranslation`: Lint findet den Ordner `values-in`, aber in `locales_config.xml` steht der heutige Code `id`.
    Android setzt `id` und `in` gleich. Deshalb bleibt `id` stehen. **Auf einem Gerät mit Android 13+ prüfen:**
    Erscheint Indonesisch in Einstellungen → Apps → Sizeguard → Sprache?
  - `UnusedResources`: Der Text `crop_action` („Zuschneiden“) wird nicht verwendet. Er schadet nicht und kann beim
    nächsten Aufräumen aus allen 10 Sprachen raus.
  - Runde 5: Der erste Lint-Lauf meldete 1 Fehler im neuen `LaengenTest` (`LocalContextConfigurationRead`, die
    Konfiguration wurde über `LocalContext` gelesen statt über `LocalConfiguration`). Behoben. Dazu kamen 4 Hinweise
    `Typos` zu tr „kağıt“: Lints Wörterbuch kennt nur die TDK-Schreibung „kâğıt“. Die App schreibt bewusst „kağıt“
    wie Android, deshalb ist der Hinweis für diese 4 Texte abgeschaltet (`tools:ignore="Typos"`, mit Kommentar).
- **Paket und Builds geprüft (`aapt2 dump badging`, 14.12.2026):**
  - Test-APK `media.butterweich.sizeguard.test`, Debug-APK `media.butterweich.sizeguard.debug`, Release-Bundle
    `media.butterweich.sizeguard`;
  - Name „Sizeguard“, Sprachen u. a. `in`;
  - keine Internet-Berechtigung. Die einzige Berechtigung ist die interne `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`
    von AndroidX.
  - Die Test-APK ist mit dem Debug-Schlüssel signiert, das Bundle ist unsigniert.
- **Compose-Test-API:** `createComposeRule` ist als veraltet markiert (Nachfolger „v2“). Die Tests laufen. Die
  Umstellung ist offen.
