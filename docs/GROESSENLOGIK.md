# Größenlogik: Wie die App das Dateilimit einhält

Das Dateilimit ist der Kern des Produkts. Dieses Dokument beschreibt die Regeln, die im Code gelten. Die Quellen sind
`core/src/main/kotlin/de/passtinsportal/core/` (`SizeLimit.kt`, `SizeFormat.kt`, `QualityLadder.kt`,
`ExportPlanner.kt`, `PdfExporter.kt`, `PdfWriter.kt`).

## 1. Was „MB“ bedeutet

- **1 MB = 1.000.000 Bytes** (dezimal).
- Das ist strenger als 1 MiB = 1.048.576 Bytes. Meint ein Portal mit „5 MB“ eigentlich 5 MiB, ist die Datei erst
  recht klein genug.
- Ob ein Portal dezimal oder binär rechnet, wissen wir nicht. Deshalb gilt immer die strengere Auslegung.

## 2. Ziel statt Limit: der Puffer

Die App zielt nicht auf das Limit selbst, sondern auf ein **Ziel unterhalb des Limits**:

```
Puffer = max(2 % des Limits, 4.096 Bytes)
Ziel   = Limit − Puffer
Erfolg ⇔ 1 ≤ gemessene Bytes der fertigen Datei ≤ Ziel
```

| Limit | Puffer | Ziel (größte Datei, die als Erfolg gilt) |
|---|---|---|
| 0,1 MB (100.000 B) | 4.096 B (Mindestpuffer) | 95.904 B |
| 1 MB | 20.000 B | 980.000 B |
| 2 MB | 40.000 B | 1.960.000 B |
| 5 MB | 100.000 B | **4.900.000 B** |
| 10 MB | 200.000 B | 9.800.000 B |
| 100 MB (Maximum) | 2.000.000 B | 98.000.000 B |

Der Puffer wächst mit dem Limit. Er fängt ab:

- unterschiedliche Zählweisen („kleiner als“ gegenüber „kleiner gleich“);
- Rundungen in Portalen;
- kleine Zusätze, falls ein System die Datei beim Hochladen umverpackt.

Eine Garantie, dass ein bestimmtes Portal die Datei annimmt, gibt es nicht. Die App verspricht das auch nirgends.

## 3. Entschieden wird nur nach echten Bytes

- Die fertige Datei wird nach dem Schreiben **gemessen** (`File.length()`).
- Drei Werte müssen übereinstimmen: die gemessene Länge, die tatsächlich geschriebenen Bytes und die vorab berechnete
  Größe. Weicht einer ab, gilt das als Fehler, nicht als Erfolg.
- Danach öffnet ein **unabhängiger PDF-Leser** die Datei und zählt die Seiten. Auf dem Gerät ist das der
  `PdfRenderer` des Systems, er rendert dabei die erste und letzte Seite. In den Tests übernimmt das PDFBox.
- Nur wenn alles stimmt, zeigt die App „PDF ist fertig“ mit grünem Haken und bietet Teilen und Speichern an.

Die **Anzeige** ist nur Darstellung:

- **Größe:** wird auf eine Nachkommastelle **abgerundet**, „4.999.999 Bytes“ erscheint also als „4,9 MB“.
  - So entsteht nie der Widerspruch „5,0 MB · unter 5 MB“.
  - Darunter steht immer die exakte Bytezahl („Genau 4.612.345 Bytes“).
- **Kleine Dateien:** unter 1 MB zeigt die App KB an.

## 4. Eigenes Limit eingeben

- **Erlaubt:** 0,1 bis 100 MB, höchstens zwei Nachkommastellen.
- **Schreibweisen:** Komma oder Punkt, mit oder ohne „MB“. Beispiele: `3,5`, `3.5`, `3,5 MB`, `12`.
- **Abgelehnt:** `1.000` und `1,000`. Gemeint könnte 1 MB oder 1000 MB sein, die Eingabe ist also mehrdeutig. Die App
  zeigt dann „Bitte eine Zahl zwischen 0,1 und 100 eingeben, zum Beispiel 3,5.“
- **Ungültige Eingabe:** startet keinen Export.

## 5. Qualitätsleiter: erst Kompression, dann Auflösung

Jede Seite wird als JPEG in die PDF gelegt. Stufe 0 ist die beste Qualität.

| Stufe | Lange Kante | JPEG-Qualität | ≈ dpi auf A4 |
|---|---|---|---|
| 0 | 3000 px | 85 | 257 |
| 1 | 3000 px | 75 | 257 |
| 2 | 3000 px | 65 | 257 |
| 3 | 2600 px | 65 | 222 |
| 4 | 2600 px | 55 | 222 |
| 5 | 2300 px | 55 | 197 |
| 6 | 2000 px | 55 | 171 |
| 7 | 2000 px | 50 | 171 |

- **Reihenfolge:** Zuerst sinkt nur die JPEG-Qualität (Stufen 0–2). Erst danach sinkt die Auflösung.
- **Keine Vergrößerung:** Kleinere Originale behalten ihre Pixelzahl.
- **Keine pauschale Verkleinerung:** Passt alles mit Stufe 0, bleibt jede Seite bei Stufe 0.
- **Prüfhinweis:** Ab Stufe 3 (`NOTICE_FROM_LEVEL`) zeigt das Ergebnis den Hinweis, kleine Schrift in der Vorschau zu
  prüfen.
- **Untergrenze:** Stufe 7 (2000 px / Q50 ≈ 171 dpi). Tiefer geht die App nie.
  - Begründung: Lesbarkeitsprüfung in [TESTBERICHT.md](TESTBERICHT.md), Abschnitt 4.
  - Bei 2000 px / Q50 bleibt 6-pt-Schrift im Testdokument lesbar.
  - Bei 1400 px / Q40 ist sie unscharf, bei 1000 px / Q30 unlesbar.
- **Sicherheitsabstand:** Die Untergrenze ist bewusst vorsichtig gewählt. Unter Kleingedrucktem sind die Fotos echter
  Nutzer oft schlechter als die Testfotos.

## 6. Wie die Stufen verteilt werden (ExportPlanner)

1. **Stufe 0 für alle Seiten**, wenn das ins Ziel passt. Fertig.
2. Sonst die **beste einheitliche Stufe**, die passt. Ist eine schlechtere Stufe ausnahmsweise größer als eine bessere,
   nimmt der Planer die bessere. Gemessen wird pro Seite.
3. Danach werden einzelne Seiten **schrittweise verbessert**, jeweils die mit dem günstigsten Byte-Aufpreis, solange
   das Ziel hält. Keine Seite wird schlechter als die einheitliche Stufe.
4. **Passt nicht einmal die Untergrenze**, folgt eine Absage mit konkreten Werten:
   - die kleinstmögliche Größe (gemessen);
   - das kleinste ganze MB-Limit, mit dem es passen würde;
   - ein Vorschlag, die Seiten auf mehrere Dateien aufzuteilen (zusammenhängende Gruppen);
   - oder der Hinweis, welche Seite allein schon zu groß ist.

Die App **teilt nie automatisch** auf und senkt die Qualität nie unter die Untergrenze. Ein grüner Haken erscheint nur
bei echtem Erfolg.

Die Größe der PDF ist **exakt vorhersagbar**. Der eigene PDF-Schreiber berechnet sie mit derselben Serialisierung, mit
der er schreibt (`PdfWriter.predictSize`). Der Planer rechnet also mit der Größe der fertigen Datei samt PDF-Overhead,
nicht mit einer Schätzung.

## 7. Messen statt raten, aber sparsam

Der Export läuft in zwei Durchgängen:

- **Durchgang 1:** Jede Seite wird einzeln geladen, mit Zielgröße dekodiert und in Stufe 0 kodiert. Es ist immer nur
  eine Seite im Speicher.
- **Alle Stufen messen:** sobald die Hochrechnung 90 % des Ziels überschreitet. Ab dieser Seite misst die App gleich
  alle Stufen mit. Das spart erneutes Dekodieren.
- **Durchgang 2:** Reicht Stufe 0 insgesamt nicht, werden die fehlenden Stufen der früheren Seiten nachgemessen.
  Danach plant der Planer.

Weitere Regeln:

- **Arbeitsdateien:** Die kodierten Stufen liegen als Arbeitsdateien im Cache. Die App löscht sie in jedem Fall
  (`finally`), auch bei Abbruch und Fehlern.
- **Ausführung:** Alles läuft außerhalb des UI-Threads, mit Fortschrittsanzeige und „Abbrechen“.
- **Speicher:** Vor dem Start müssen mindestens 30 MB frei sein. Sonst kommt „zu wenig Speicher“, nicht ein halber
  Export.
- **Speichermangel (OOM) beim Dekodieren:** ein zweiter Versuch mit einem Viertel des Bildbudgets. Scheitert auch der,
  meldet die App die Seitennummer.

## 8. Was in der PDF steht und was nicht

- **Format:** PDF 1.4, je Seite ein JPEG (DCTDecode), ohne Neukodierung durch einen Renderer. Der eigene Schreiber legt
  die JPEG-Bytes unverändert ab. Kompression und Auflösung bestimmt also allein die Qualitätsleiter.
- **Seitenformat:** A4 hoch (595,28 × 841,89 pt) oder A4 quer, je nach Bildausrichtung.
  - Das Bild wird eingepasst und zentriert, ohne Verzerrung und ohne Zuschnitt.
  - Weißer Rand entsteht nur, wenn das Seitenverhältnis von A4 abweicht.
- **Keine Metadaten:**
  - kein Info-Dictionary, kein XMP;
  - keine EXIF-, GPS- und Kameradaten: Die App entfernt APP1–APP15 außer APP14 (Adobe-Farbinfo) sowie Kommentare;
  - Datum, Kamera und Ort landen nicht in der Datei.
- **Bildaufbereitung:**
  - EXIF-Ausrichtung: alle 8 Werte, auch gespiegelte.
  - Transparenz (PNG) wird auf Weiß gelegt.
- **Originalfotos** werden nur gelesen, nie verändert.

## 9. Randfälle und ihr Verhalten

| Fall | Verhalten | Abgedeckt durch Test |
|---|---|---|
| Limit kleiner als eine einzelne Seite | Absage „zu groß“, nennt die Seite und die Mindestgröße | `PdfExporterTest`: extrem kleines Limit |
| Mehrere Seiten zu viel für das Limit | Absage mit Mindestgröße, MB-Vorschlag und Aufteilungsvorschlag | `AndroidPipelineTest`: 10 Seiten → 1 MB |
| Datei beschädigt oder abgeschnitten | Import meldet die Datei einzeln, Rest wird übernommen | `AndroidPipelineTest`, `AppFlowTest` |
| Seite wird beim Export unlesbar | Fehler mit Seitennummer, keine PDF | `PdfExporterTest` |
| Wenig Speicherplatz | Fehlermeldung, nichts bleibt liegen, erneuter Versuch klappt | `PdfExporterTest` |
| Speichermangel beim Dekodieren | ein zweiter Versuch mit kleinerem Budget, sonst Fehler mit Seitennummer | `PdfExporterTest` |
| Abbruch während des Exports | Arbeits- und Ausgabedateien werden gelöscht, neuer Versuch klappt | `PdfExporterTest`, `AppFlowTest` |
| Gleicher Dateiname zweimal | jede PDF in eigenem Ordner, keine überschreibt eine geteilte | `PdfExporterTest` |
| 50-MP-Foto | Dekodieren mit Zielgröße (`inSampleSize`), keine volle Auflösung im Speicher | `AndroidPipelineTest` |
| Ungültige eigene Limit-Eingabe | verständliche Meldung, kein Export | `ScreensTest`, `AppFlowTest` |
| Anzeige 4.999.999 Bytes | „4,9 MB“, Entscheidung trotzdem nach Bytes | `SizeFormatTest` |
