# Sizeguard – Store-Marketing-Video (16:9, 35,52 s, 125 BPM, 1 Beat = 0,48 s)

Dies ist das Video für den Play-Store-Eintrag. Es zeigt die App in Benutzung: Ein Fingerpunkt tippt und zieht auf
echten Bildschirmen. Danach folgen Anwendungsfälle und Vorteile. Es gibt eine Fassung für alle Sprachen.

**Text im Bild**
- Kurze englische Zeilen, weil Englisch die Standardsprache des Store-Eintrags ist.
- Die App-Oberfläche ist ebenfalls Englisch.
- Einen Preis zeigt das Video nicht, weil Play den Preis je Land selbst anzeigt.

**Herkunft der Bilder**
- Alle Bildschirme sind echte Compose-Bildschirme der App, erzeugt von `WerbeRohbildschirmeEnTest`. Nichts ist
  nachgebaut.
- Diese Bildschirme stammen aus echten Exporten im Test:
  - „zu groß“ und „aufgeteilt“: 10 Fotos bei 1 MB. Die Teile sind 946 KB und 945 KB groß.
  - Die PDF-Seite unter der Lupe: Seite 1 des 4,7-MB-PDFs aus 7 Fotos.

Der 22-Sekunden-Film `promo-intl` bleibt als kurze Fassung erhalten.

## Musik und Klänge

Alles kommt aus dem Artlist-Katalog. Es sind fertige Aufnahmen, nichts davon ist generiert.

**Song:** „Fresh Start“ von epshy (125 BPM, Es-Dur). Der Schnitt entsteht mit `audio/edit.py`.

| Film-Beats | Song-Teil |
|---|---|
| 0–8 | Aufbau |
| 8–40 | voller Teil (Drop auf Beat 8) |
| 40–44 | Takt ohne Bass (Atempause) |
| 44–68 | voller Teil |
| 68 | Schlussakzent des Songs, schlaggenau gesetzt; danach 6 Beats Ausklang |

**Geräusche:** dieselben 13 Artlist-Klänge wie in `promo-intl`, platziert mit `audio/sfx_artlist.py`.
- Die Pop-Klänge sind auf die Tonart gestimmt (Es, F, G, B, C).
- Die Pegel sind je Treffer gesetzt. Gemessen wird der 50-ms-Spitzenpegel des Klangs gegen den Musikpegel an
  derselben Stelle:

  | Abschnitt | Pegel relativ zur Musik |
  |---|---|
  | voller Teil | −9,8 bis −4,1 dB |
  | Aufbau, wo die Musik leise ist | −2,7 bis +6,2 dB |
  | Atempause | −1,0 bis +2,0 dB |
  | Schluss-Glockenspiel | +1,7 dB |

## Ablauf

| Beats | Bild | Bewegung | Klang |
|---|---|---|---|
| 0–3,75 | „Upload limit“, Upload-Fenster ≤ Pille „5 MB“, Fotokarten unten rechts | Fenster steigt, Pfeil fährt hinein, ≤ und Pille springen | dunkler Einschlag, Pop ×3 |
| 3,75–7,5 | „Your photos“, Balken zählt auf 15.6 MB über die 5-MB-Marke, Kreuz (6,5) | Pille wandert zur Marke, Karten neben den Balken | Stoff-Whoosh, Fehler-Summer |
| 7,5–11,6 | **Drop:** Logo baut sich auf, „Sizeguard / Photos → one PDF that fits.“, Handy mit Startbildschirm | Handy steigt; Tipp auf „Add photos“ (10,5), Karten fliegen in die Seitenliste | Whoosh, Haken-Bestätigung, Klick, Stoff-Whoosh |
| 12–16 | ① „Sort your pages / Drag, rotate, delete“: Tipp auf den Ziehgriff, „Page 2“ hebt sich, legt sich ab, Tipp auf Zuschneiden (15,75) | Heben, Ziehen, Ablegen | Klick, Papier, tiefer Klick, Klick |
| 16–20 | ② „Crop & straighten / Paper edges found for you“: Blatt mit den gefundenen Ecken hebt sich nach links, vier Ringe ziehen sich auf die Ecken (16,75–17,5), Tipp auf „Apply“ (19,4) | Schieben, Heben, Ringe | Swipe, Papier, Pop ×4 (gestimmt), Klick |
| 20–24 | ③ „Set the limit / 2, 5, 10 MB – or your own“: Tipp auf 5 MB, Optionen heben sich, Ring, Tipp auf „Create PDF“ (23,5) | Schieben, Heben | Swipe, Klick, Papier, Bestätigung, Klick |
| 24–26 | ④ „Create the PDF / Right on your phone“: Kamera fährt an „Creating PDF“ | Zoom im Log-Raum | Swipe |
| 26–32 | „It fits. / Size checked in the finished file“: Ergebniszeile als Stempel, Balken 15.6 → 4.7 MB, grün (30) | Stempel fällt, Balken schrumpft | Stempel + Einschlag, tiefer Whoosh, Glocke |
| 32–40 | „Small print stays sharp / A real page from that 4.7 MB PDF“: echte PDF-Seite groß, Lupe fährt über die 6–10-pt-Hinweise | Handy macht rechts Platz, Seite fährt ein, Lupe wandert | Whoosh, Papier |
| 40–44 | Atempause: „Too big to stay sharp? / Sizeguard tells you. No blurry PDFs.“, Bildschirm „File is too large“, Satz „The app deliberately doesn't make the images any smaller…“ hebt sich, Tipp auf „Split into 2 PDFs“ (43,4) | Handy kommt von rechts zurück | Whoosh, leiser Einschlag, Papier, Klick |
| 44–48 | „Then split it. / Every part under the limit“: „Each under 1 MB · 1.8 MB in total“ hebt sich | Schieben, Heben, Handy fährt nach unten weg | Swipe, Bestätigung, Swipe |
| 48–56 | „Made for upload portals“: fünf Karten auf den halben Schlägen (Job applications, Renting, University, Insurance, Visas & offices) | Karten springen nacheinander, Welle auf den Taktanfängen | Pop ×5 (gestimmt), Stoff-Whoosh |
| 56–68 | „Private by design“: Works offline, No cloud, No account, No ads, No subscription, ✓ One-time purchase; Handy „My PDFs“ zoomt an „Stored only on this device, not backed up.“ (62,6) | Kreise springen nacheinander, Zoom | Swipe, Pop ×5, Glocke, Whoosh |
| 68–74 | Endkarte: Logo, „Sizeguard“, [Fotos] → [PDF] ✓, „Turn photos into a PDF that fits the portal.“ (Satz vom Startbildschirm der App) | Blatt fällt, Karten fächern auf, Haken ploppt (69) | Schlussakzent, elastischer Whoosh, Erfolgs-Glockenspiel |
