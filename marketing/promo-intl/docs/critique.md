# Prüfrunden – Store-Video international

## Fassung 2: Artlist-Song und Artlist-Geräusche (aktuell)

Die erste Fassung (unten) hatte eine im Code erzeugte Musik und synthetische Geräusche. Das klang generisch.
Fassung 2 nutzt den fertigen Artlist-Song „Fresh Start“ (epshy, 125 BPM) und 13 Artlist-Soundeffekte. Das Bild ist
neu auf den Song getaktet: 46 Beats à 0,48 s = 22,08 s. Geprüft wurde jede Runde mit diesen Abzügen:
- Kontaktabzug je Beat (`out/promo-intl/contact_p*.png`),
- dem halb so großen Handy-Abzug (`phone_p*.png`),
- Übergangsstreifen,
- `sync.py`.

### Runde 1 (Kontaktabzug, 47 Bilder)
- Der Ablauf stimmt mit dem Song überein:
  - Drop und Handy liegen auf Beat 8.
  - Das Ergebnis steht von Beat 24 bis 31,5.
  - Die Merkmale kommen auf den Beats 33–36.
  - Die Endkarte liegt auf dem Schlussakzent (Beat 40), der Haken auf Beat 41.
- Die linke Bildhälfte war nach dem Drop leer (Beats 8–12). Neu: „7 pages“ hebt sich aus der Seitenliste (Beats
  9–11,2). Dazu gleitet ein Blatt Papier. So zeigt das Bild, dass aus 7 Fotos 7 Seiten werden.
- Der Hintergrund war flach. Neu: zwei Lichtflecken, die im Aufbau zusammenlaufen und ab dem Drop auf jedem
  Taktanfang pulsieren. Dazu fährt die Kamera im Aufbau heran, löst sich auf dem Drop und stößt leicht auf jedem
  Taktanfang.
- Die Geräusche waren im Drop 15–18 dB leiser als die Musik und gingen unter. Fehler-Summer und Glockenspiel lagen
  dagegen 6–7 dB darüber. Alle Pegel wurden je Treffer neu gesetzt. Jetzt liegen alle zwischen −11 und 0 dB relativ zur
  Musik an derselben Stelle.

### Runde 2 (Kontaktabzug, Handy-Abzug, Streifen Drop 3,4–4,4 s und Stempel 11,2–12,0 s)
- Drop: Auf dem Schlag steht das Handy schon im Bild. Der Stempel fällt mit Bewegungsunschärfe genau auf Beat 24.
- Lesbarkeit am Handy bestanden: „≤ 5 MB“, „15.6 MB ✕“, „7 pages“, „4.7 MB · under 5 MB · 7 pages“, „4.7 MB ✓“.
- Drei Halte waren völlig starr, jeweils 1,4–1,5 s lang:
  - die Limit-Karte (Beats 18,3–21,2),
  - „7 pages“ (9,5–11,2),
  - die Merkmal-Reihe (36,3–39,3).

  Neu: Alle drei steigen langsam und gleichmäßig (14–18 px). Der Halt lebt dadurch, ohne zu wackeln.
- Synchronität: 24 von 27 Klängen liegen innerhalb 20 ms, Median 7,8 ms. Die Ausreißer haben einen weichen Einsatz:
  - der Stoff-Whoosh (−40 ms),
  - der Stempel, der auf seine Spitze ausgerichtet ist (−27 ms),
  - der Einschlag auf Beat 0 (+21 ms).

### Runde 3 (Kontaktabzug, Streifen Endkarte 19,0–19,4 s)
- Auf Beat 39,93 war nur das fallende Blatt zu sehen. Der Name kam erst nach dem Schlussakzent.
  - Neu: Der Name steigt ab Beat 39,9, die Formel ab Beat 40.
  - Auf dem Schlag steht jetzt die Endkarte.
- Endmessung: siehe Abschnitt „Abnahme“ unten.

| Kriterium | Punkte |
|---|---|
| Einstieg (Hook) | 8 – Upload-Fenster ≤ 5 MB ist ohne Worte klar. Der Einschlag auf Beat 0 und der Aufbau des Songs ziehen bis zum Drop. |
| Lesbarkeit am Handy | 9 – alle Ziffern, Symbole und Piktogramme bestehen den Handy-Abzug. |
| Bewegung | 8 – Federn, Kamerafahrt im Log-Raum, keine starren Halte mehr. |
| Abwechslung | 8 – alle 1–4 Beats ein neues Element. |
| Marke | 9 – Blau, Weiß, Grün als einziger Akzent, Inter Display/Inter, echtes Logo. |
| Ton-Synchronität | 9 – Song und Bild teilen dasselbe Raster, Schnitt schlaggenau, Geräusche auf die Tonart gestimmt. |

### Abnahme
Gemessen an `out/promo-intl/final.mp4`, kopiert nach `video/Sizeguard-Store-Video-INTL-16x9.mp4`:
- ffprobe: 1920 × 1080, 60 fps, yuv420p, H.264, AAC 48 kHz, 22,08 s.
- ebur128: −14,0 LUFS integriert, Spitze −1,7 dBFS.
- `sync.py`: 24 von 27 Klängen innerhalb 20 ms, Median 7,8 ms.
- Ein Bild aus der fertigen Datei (12,5 s) zeigt das Ergebnis sauber kodiert.

### Offen, falls jemand nachbessern will
- Ohne Worte fehlt „ohne Abo“. Jedes getestete Piktogramm dafür war mehrdeutig.
- Die vier durchgestrichenen Piktogramme haben keine Beschriftung. Kein Internet, keine Cloud und kein Konto sind
  gut zu erkennen. „AD“ ist im Kreis klein.
- Die Endkarte steht nach dem Haken knapp 2,4 s mit langsamer Fahrt. Für eine Endkarte im Store ist das gewollt.

## Fassung 1: synthetische Musik (ersetzt)

Grundlage ist die deutsche Fassung (`promo/`, eigene Prüfrunden in `promo/docs/critique.md`). Zeitraster,
Bewegungen und Klänge sind gleich. Neu sind die textfreien Bausteine und die englischen Bildschirme. Geprüft wurde
jede Runde mit dem Kontaktabzug je Beat (`out/promo-intl/contact_p*.png`) und dem halb so großen Handy-Abzug.

### Runde 1
- „7 ×“ fehlte in Szene 2. Ursache: Die Eigenschaft `at` an Text-Bausteinen traf die eingebaute String-Methode
  `String.prototype.at`, der Einsatz-Beat war dadurch ungültig. Behoben durch Umbenennen in `beat`.
- Die Schritt-Symbole waren zu klein (Größe 118). Neu: 150.
- Der Haken klebte an der Ergebniskarte. Haken höher, Karte und Balken tiefer.
- Die Merkmal-Kreise waren klein (156 px). Neu: 190 px.
- Der Haken der Endkarte verdeckte „PDF“ im Symbol. „PDF“ steht jetzt in der Blattmitte, der Haken an der Ecke.

### Runde 2 (Standbilder in voller Größe)
- Das „≤“ im Einstieg war neben der großen Pille zu schwach. Neu: Größe 250, das Fenster hat dickere Linien.
- „AD“ im Werbung-Symbol war kaum lesbar. Rahmen und Schrift sind jetzt größer. Der Strich kreuzt die Buchstaben
  weiterhin, so wie bei üblichen Werbeblocker-Piktogrammen.
- Das Handy mit Schloss war zu klein. Neu: Größe 1,55-fach.

### Runde 3 (Kontaktabzug, Handy-Abzug, Übergangsstreifen)
- Streifen: Einstieg → Balken (1,6–2,2 s), Karten → Handy (3,6–4,2 s), Stempel (11,6–12,2 s), Merkmale → Endkarte
  (17,6–18,2 s). Jeder Schnitt zeigt auf dem Schlag schon das neue Bild, Bilder ohne Inhalt gibt es nicht.
- Synchronität (`sync.py`): 26 von 29 Klängen liegen innerhalb 20 ms, Median 1,8 ms. Die drei Ausreißer sind
  anschwellende Whoosh-Klänge mit weichem Einsatz. Die deutsche Fassung hat dieselben Werte.
- Mischung: −14,0 LUFS, True Peak −1,2 dBTP.

| Kriterium | Punkte |
|---|---|
| Einstieg (Hook) | 8 – Upload-Fenster ≤ 5 MB ist ohne Worte klar, die Pille trägt die Zahl |
| Lesbarkeit am Handy | 8 – alle Ziffern, Symbole und Piktogramme bestehen den Handy-Abzug, die App-Texte im Handy sind Beiwerk |
| Bewegung | 8 – unverändert aus der geprüften deutschen Fassung |
| Abwechslung | 8 – alle 2–4 Beats ein neues Element |
| Marke | 9 – Blau, Weiß, Grün als einziger Akzent, Inter Display/Inter, echtes Logo |
| Ton-Synchronität | 8 – siehe oben |

### Offen, falls jemand nachbessern will
- Ohne Worte fehlt „ohne Abo“. Möglich wäre ein eigenes Piktogramm, aber jedes getestete war mehrdeutig.
- Das Handy mit Schloss steht in Szene 8 allein über den Kreisen. Es wirkt etwas luftig, ist aber klar lesbar.
