# Sizeguard – Store-Video international (16:9, 22,08 s, 125 BPM, 1 Beat = 0,48 s)

Es gibt eine Fassung für alle Sprachen. Sie enthält keine Sätze. Zu sehen sind nur:
- Zahlen und Einheiten („MB“, „PDF“),
- Symbole (≤ × → ✓) und nummerierte Schritte,
- Piktogramme und der Markenname,
- echte Bildschirme der App mit englischer Oberfläche, weil Englisch die Standardsprache des Store-Eintrags ist.

Einen Preis zeigt das Video nicht, weil Play den Preis je Land selbst anzeigt.

## Musik und Klänge

Alles kommt aus dem Artlist-Katalog. Es sind fertige Aufnahmen, nichts davon ist generiert.

- **Song:** „Fresh Start“ von epshy. Instrumental, 125 BPM, Es-Dur.
  - Film-Beat 0 liegt auf Song-Sekunde 34,908. Das sind zwei Takte Aufbau vor dem ersten Drop.
  - Der Drop fällt auf Film-Beat 8.
  - Der Schlussakzent des Songs (Song-Sekunde 151,547) ist schlaggenau auf Film-Beat 40 geschnitten. Danach
    folgen 6 Beats Ausklang.
  - Der Schnitt entsteht mit `audio/edit.py`.
- **Geräusche:** 13 Artlist-Soundeffekte, platziert mit `audio/sfx_artlist.py`. Die Namen und Urheber stehen in
  `marketing/README.md`.
- **Tonhöhe:** Die Pop-Klänge sind auf die Tonart gestimmt (Es, F, G, B). Der Glockenton ist um 3 Halbtöne nach
  Es-Dur verschoben.

## Ablauf

| Beats | Bild | Bewegung | Klang |
|---|---|---|---|
| 0–3,75 | Upload-Fenster (Portal) ≤ Pille „5 MB“, rechts unten 7 Fotokarten | Fenster steigt auf, Pfeil fährt in die Ablage, ≤ und Pille springen nacheinander | dunkler Einschlag, Pop ×3 (aufsteigend gestimmt) |
| 3,75–7,5 | „7 × [Fotos]“, Balken zählt auf 15.6 MB über die 5-MB-Marke, Kreuz (6,5) | Einstieg schwenkt nach links weg, Pille wandert zur Marke | Stoff-Whoosh, Fehler-Summer |
| 7,5–8 | Karten fliegen ins Handy | Auftakt zum Drop | schneller Whoosh |
| 8–12 | **Drop:** Handy mit Seitenliste, Schritt ① [Fotos], „7 pages“ hebt sich aus der Liste (9–11,2) | Kamera löst den Aufbau-Zoom, Karte steigt langsam | (Drop trägt), Papier gleitet |
| 12–16 | Schritt ② ⇅ ↻, „Page 2“ hebt sich, Ring auf Drehen (14), Seite legt sich zurück (15,45) | Heben, Ziehen, Ablegen | Klick, Papier, Bestätigung, tiefer Klick |
| 16–22 | Schritt ③ [5 MB], Optionen 2/5/10 MB heben sich (17,6), Ring auf 5 MB (18) | Schieben, Heben, langsames Steigen | Swipe, Papier, Bestätigung |
| 22–24 | Schritt ④ [PDF], Kamera fährt an „Creating PDF“ | Zoom im Log-Raum | Swipe |
| 24–32 | großer Haken, Ergebniszeile „4.7 MB · under 5 MB · 7 pages“ als Stempel (24), Balken schrumpft 15.5 → 4.7 MB (26–28), wird grün (28) | Stempel fällt, Balken schrumpft | Stempel + Einschlag, tiefer Whoosh, Glocke |
| 32–40 | Handy mit Schloss, vier durchgestrichene Merkmale auf den Beats 33–36: Internet, Cloud, Konto, Werbung („AD“). Im Handy „My PDFs – Stored only on this device“ | Kreise springen nacheinander, Reihe steigt langsam | Swipe, Pop ×4 (gestimmt) |
| 40–46 | Endkarte: Logo baut sich auf, „Sizeguard“, Formel [Fotos] → [PDF] ✓ | Blatt fällt, Karten fächern auf, Haken ploppt (41), langsame Fahrt | Schlussakzent des Songs, elastischer Whoosh, Erfolgs-Glockenspiel (41) |

## Hintergrund und Kamera

- Der Hintergrund ist blau mit zwei weichen Lichtflecken. Im Aufbau (Beats 0–8) wandern sie zusammen und werden
  heller. Ab dem Drop pulsieren sie auf jedem Taktanfang.
- Die Kamera fährt im Aufbau langsam um 4,5 % heran. Auf dem Drop federt sie zurück. Von Beat 12 bis 40 gibt sie auf
  jedem Taktanfang einen kleinen Stoß (0,9 %).

## Belege für die Merkmale

- Die App fordert keine Internetberechtigung an (geprüft mit aapt2).
- Sie hat kein Konto, keine Werbung und kein Abo.
- „Ohne Abo“ lässt sich ohne Worte nicht eindeutig zeigen. Es fehlt deshalb im Video und steht in den Store-Texten
  jeder Sprache.
