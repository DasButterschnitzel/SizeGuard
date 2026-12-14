# Prüfrunden – Store-Video international

Grundlage ist die deutsche Fassung (`promo/`, eigene Prüfrunden in `promo/docs/critique.md`). Zeitraster,
Bewegungen und Klänge sind gleich. Neu sind die textfreien Bausteine und die englischen Bildschirme. Geprüft wurde
jede Runde mit dem Kontaktabzug je Beat (`out/promo-intl/contact_p*.png`) und dem halb so großen Handy-Abzug.

## Runde 1
- „7 ×“ fehlte in Szene 2. Ursache: Die Eigenschaft `at` an Text-Bausteinen traf die eingebaute String-Methode
  `String.prototype.at`, der Einsatz-Beat war dadurch ungültig. Behoben durch Umbenennen in `beat`.
- Die Schritt-Symbole waren zu klein (Größe 118). Neu: 150.
- Der Haken klebte an der Ergebniskarte. Haken höher, Karte und Balken tiefer.
- Die Merkmal-Kreise waren klein (156 px). Neu: 190 px.
- Der Haken der Endkarte verdeckte „PDF“ im Symbol. „PDF“ steht jetzt in der Blattmitte, der Haken an der Ecke.

## Runde 2 (Standbilder in voller Größe)
- Das „≤“ im Einstieg war neben der großen Pille zu schwach. Neu: Größe 250, das Fenster hat dickere Linien.
- „AD“ im Werbung-Symbol war kaum lesbar. Rahmen und Schrift sind jetzt größer. Der Strich kreuzt die Buchstaben
  weiterhin, so wie bei üblichen Werbeblocker-Piktogrammen.
- Das Handy mit Schloss war zu klein. Neu: Größe 1,55-fach.

## Runde 3 (Kontaktabzug, Handy-Abzug, Übergangsstreifen)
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

## Offen, falls jemand nachbessern will
- Ohne Worte fehlt „ohne Abo“. Möglich wäre ein eigenes Piktogramm, aber jedes getestete war mehrdeutig.
- Das Handy mit Schloss steht in Szene 8 allein über den Kreisen. Es wirkt etwas luftig, ist aber klar lesbar.
