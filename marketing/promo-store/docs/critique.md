# Kritik – Store-Marketing-Video

Bewertet wird nach sechs Kriterien: Hook, Lesbarkeit am Handy, Bewegung, Abwechslung, Marke und Ton. Die Skala
reicht von 1 bis 10. Grundlage jeder Runde sind:
- ein Kontaktabzug mit einem Bild je Beat,
- ein Handy-Abzug in halber Größe,
- Streifen über die Übergänge,
- die Tonprüfung mit `sync.py` und eine Pegelmessung je Treffer.

## Runde 1 (Kontaktabzug, Handy-Abzug, erste Mischung)

**Wertung:** Hook 8 · Lesbarkeit 6 · Bewegung 7 · Abwechslung 8 · Marke 6 · Ton 6

**Was trägt**
- Der Hook „Upload limit ≤ 5 MB“ steht ab Beat 1,5.
- Die Fingertipps sitzen auf echten Bedienelementen.
- Die Lupe zeigt lesbare Kleinschrift der echten Seite.

**Die drei schlimmsten Fehler**
1. Im Drop lief „Sizeguard“ unter das Handy („Sizegua…“), und die Unterzeile wurde abgeschnitten.
   - Fix: Logo, Name und Unterzeile kleiner und weiter links (Name 130 px ab x 490).
2. Die Unterzeilen waren mit 46 px auf dem Handy-Abzug nicht lesbar.
   - Fix: Titel 116 px, Unterzeilen 56 px.
   - Zu lange Zeilen werden auf 1060 px Breite eingepasst.
   - Die Karten der Anwendungsfälle haben jetzt 48-px-Beschriftungen.
3. Die Geräusche gingen im vollen Teil unter:
   - Pegel 8–12 dB unter der Musik, gemessen als 50-ms-Spitze gegen den Musikpegel.
   - Fix: Klicks, Pops, Bestätigungen und Glocke je Treffer angehoben.
   - Der Papierklang in der Atempause wurde um 7 dB gesenkt.
   - Jetzt liegen sie im vollen Teil bei −9,8 bis −4,1 dB, wie im kurzen Video `promo-intl`.

**Außerdem**
- „Private by design“ stand nach Beat 61 sechs Beats lang still.
  - Neu: Das Handy zoomt an den echten Satz „Stored only on this device, not backed up.“ (Beat 62,6).
- Die Endkarte hatte eine kleine, tief sitzende Zeile.
  - Neu: Der Satz vom Startbildschirm steht mit 56 px bei y 870.

## Runde 2 (Kontaktabzug, Streifen Drop 3,3–5,6 s, Sortieren 5,9–7,6 s, Privat 29,6–32,4 s)

**Wertung:** Hook 8 · Lesbarkeit 8 · Bewegung 7 · Abwechslung 8 · Marke 8 · Ton 8

**Was trägt**
- Der Drop sitzt: Auf dem Schlag steht das Handy mit dem Startbildschirm im Bild.
- Der Name steht frei.
- Der Zoom auf „Stored only on this device“ ist lesbar.

**Die drei schlimmsten Fehler**
1. Die vergrößerten Handys überdeckten die größeren Titel:
   - „Crop & straighten“ (Zoom 1,22)
   - „Create the PDF“ (Zoom 1,32, nach links versetzt)
   - „Private by design“ (Zoom 2,1)

   Fixes:
   - Im Zuschnitt zoomt das Handy nicht mehr.
   - Beim Erstellen rückt das Handy nach rechts statt nach links.
   - Bei „Private by design“ ist der Zoom auf 2,0 gesenkt, das Handy rückt 90 px nach rechts und unten. So steht auch
     die Kopfzeile „My PDFs“ ganz im Bild.
2. Im Zuschnitt und bei der Lupe blieb die linke Bildhälfte zwei Sekunden lang leer.
   - Zuschnitt neu: Das echte Blatt mit den vier gefundenen Ecken hebt sich nach links. Vier Ringe ziehen sich nacheinander
     auf die Eckpunkte, mit gestimmten Pops.
   - Lupe neu: Das Handy macht rechts Platz. Die echte PDF-Seite steht groß rechts (880 px hoch). Die Lupe (Radius 300,
     1,5 Bildpunkte je Quellpixel) fährt links daneben über die Kleinschrift.
   - Das Handy kommt zur Atempause mit „File is too large“ von rechts zurück.
3. Die Anwendungsfall-Karten standen nach Beat 50 still.
   - Neu: Eine Welle läuft auf den Taktanfängen 52 und 54 durch die Reihe.

## Runde 3 (Kontaktabzug, Handy-Abzug, Streifen Zuschnitt, Seite, Hook, Ende, Anwendungsfälle)

**Wertung:** Hook 8 · Lesbarkeit 8 · Bewegung 8 · Abwechslung 9 · Marke 9 · Ton 8

**Prüfungen bestanden**
- **Hook:** Schon das erste Bild zeigt „Upload limit“, das Upload-Fenster und die einfliegenden Fotos.
- **Lesbarkeit am Handy:**
  - alle Titel
  - „15.6 MB ✕“
  - „4.7 MB · under 5 MB · 7 pages“
  - „4.7 MB ✓“
  - „Each under 1 MB · 1.8 MB in total“
  - die fünf Anwendungsfälle
  - die sechs Vorteile
  - „Stored only on this device, not backed up.“
- **Überdeckung:** Keine Überdeckung mehr zwischen Titeln und Handy oder Seite. Geprüft im Kontaktabzug Beat 16–20,
  24–26 und 32–40 und im Streifen 29,6–32,4 s.
- **Ton:**
  - 40 von 56 Treffern liegen auf 20 ms genau auf einem hörbaren Einsatz (Median 9,3 ms).
  - Die übrigen sind fast alle Whooshes. Sie setzen absichtlich vor dem Bildtreffer ein und erreichen ihren Höhepunkt
    auf dem Schlag.
  - Das Schluss-Glockenspiel (Beat 69) misst +478 ms, weil es leise ausläuft und `sync.py` dort keinen Einsatz findet.
- **Mischung:** −14,0 LUFS integriert, True Peak −1,8 dBTP.

**Was ich als Nächstes verbessern würde**
1. Beim Sortieren bleibt der Bildschirm im Handy während des Ziehens stehen. Nur die angehobene Karte bewegt sich. Eine
   echte Folge von Bildschirmen mit der Karte zwischen zwei Positionen wäre stärker. Dafür bräuchte es mehr
   Rohbildschirme aus dem Test.
2. Unter der Lupe steht deutsche Kleinschrift, weil die Testdokumente deutsch sind. Für ein internationales Video wäre
   ein englisches Muster-Dokument besser. Es müsste dafür neu als Testdatensatz angelegt werden.
3. Der Satz in der Atempause („The app deliberately doesn't make the images any smaller …“) ist auf kleinen Handys
   knapp lesbar. Größer ginge nur mit einem eigenen Ausschnitt in zwei Zeilen.

## Abnahme der fertigen Datei (`video/Sizeguard-Store-Video-16x9.mp4`)

| Prüfung | Ergebnis |
|---|---|
| ffprobe | 1920 × 1080, 60 fps, yuv420p, H.264, AAC 48 kHz Stereo, 35,52 s |
| ebur128 | −14,0 LUFS integriert, True Peak −1,9 dBFS |
| Einzelbilder aus der kodierten Datei | bei 8,2 s (Zuschnitt mit Eckringen) und 17,2 s (Lupe über der echten Seite) sauber |
| Vorschaubild (34 s) | Endkarte, liegt als `video/Sizeguard-Store-Video-16x9-Poster.png` im Repository |

Das MP4 liegt mit der Artlist-Musik im Repository (auf Wunsch der Inhaberin bzw. des Inhabers). Die Artlist-Rohdateien
und Tonspuren liegen nicht darin.
