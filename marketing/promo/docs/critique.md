# Kritik-Runden – Promo „Passt ins Portal“

Ablauf pro Runde: Kontaktbogen für jedes Format (ein Bild pro Beat), Handy-Bögen in halber Größe, Streifen über den Schnitten, danach SFX, Mischung und Sync-Prüfung. Bewertet wird nach `prompts/critique-pass.txt` des Skills.

## Round 1 (erster Rohschnitt, nur Bild)
| hook | read | motion | variety | brand | sync | min |
|  4   |  4   |   6    |    6    |   8   |  –   |  4  |

Belege:
- Hook: Beat 0 zeigt nur leeres Blau. „Das Portal nimmt höchstens 5 MB“ steht klein oben links, darunter ist alles leer.
- Lesbarkeit: Das Handy ist nur 1150 px hoch, dadurch erscheinen die App-Bildschirme in halber Größe. Auf dem Handy-Bogen lässt sich in den Szenen 3, 4 und 6 kein Text in der App lesen.
- Bewegung: Federn und Schwenks funktionieren. Bei Beat 36 fliegt das Handy noch hinaus, während schon das Logo-Blatt hereinfällt, und das sieht unruhig aus.
- Abwechslung: In den Szenen 3 und 4 (Beats 8–16) steht 4 s lang dasselbe Handy, nur die Überschrift wechselt.
- Marke: Farben aus `brand.json`, Inter Display und Inter, ausschließlich echte Bildschirme.

Die drei schlimmsten Probleme:
1. [Beat 0–4, beide Formate] Der Hook ist zu klein und startet leer, deshalb wischt man in der ersten Sekunde weiter. Lösung: eigene Funktion `hookScene` mit 150 px Schrift, mittig im sicheren Bereich, die „5 MB“ als große weiße Pille (196 px). Die ersten Wörter starten bei Beat −0,3, damit Bild 0 schon Bewegung zeigt. Danach wandert die Pille als Grenzmarke an den Größenbalken (Anschluss von Szene 1 zu Szene 2).
2. [Beat 8–36, 9x16] Die App-Inhalte sind nicht lesbar, der Beweis fehlt. Lösung: Handy auf 1500 px vergrößern (es darf unten aus dem Bild ragen). Dazu kommt das Motiv „UI hebt sich aus dem Handy“ (`lift`): angehobene Seite 2 mit Ring auf Drehen, Limit-Optionen mit Ring auf 5 MB, Fortschrittskarte, Ergebniszeile. Jedes Element wächst im Log-Raum aus seiner echten Position im Handy heraus.
3. [Beat 35–36 und 30–36, 9x16] Das Ende ist unruhig, die Chips liegen über dem Handyrand. Lösung: Handy und Chips verlassen das Bild bis Beat 35,95, das Logo-Blatt fällt ab 35,75 und landet auf dem Impact bei 36. Die Chips stehen als 2×2-Raster zwischen Überschrift und Handy, das Handy rutscht dafür nach unten (`phoneKeys`).

Fehlgeschlagene Prüfungen: Bild 0 leer. Sound noch nicht gemischt.
Urteil: ANOTHER ROUND

## Round 2 (neuer Hook, großes Handy, „UI hebt sich heraus“, erste Mischung)
| hook | read | motion | variety | brand | sync | min |
|  8   |  7   |   8    |    8    |   9   |  8   |  7  |

Belege:
- Hook: Bild 0 zeigt „Das Portal“ schon im Sprung. Die weiße 5-MB-Pille ist 196 px groß und wandert danach als Grenzmarke an den Balken.
- Lesbarkeit: Die herausgehobenen Ausschnitte sind auf dem Handy-Bogen lesbar (Seite 2 / Querformat, 2 / 5 / 10 MB, „4,7 MB · unter 5 MB · 7 Seiten“). Die Grenzmarke „5 MB“ am Balken ist mit 46 px auf dem 16x9-Handy-Bogen grenzwertig. Die Fortschrittskarte (Beat 22–24) steht kaum einen Beat lang.
- Bewegung: Federn mit Überschwingen, Größen im Log-Raum, Schwenks mit beiden Bildern im Bild. Bei Beat 29,7–30 rutscht die Ergebniszeile zurück ins Handy, während der Balken ausblendet, und es entsteht ein Matschbild.
- Abwechslung: Alle 2–3 s passiert etwas Neues (Karten, Balken, Handy, Herausheben, Ring, Schrumpfen, Chips, Logo).
- Sync: 27 von 31 Treffern liegen innerhalb von 20 ms, Median 2 ms. Die Ausreißer sind Whooshes, die auf den Treffer zulaufen (Rauschanstieg statt harter Anschlag), und ein tiefer Thud bei 15,6. −14,0 LUFS, −1,2 dBTP.

Die drei schlimmsten Probleme:
1. [Beat 22–24, beide Formate] Die Fortschrittskarte flackert nur kurz auf, „PDF wird erstellt“ ist nicht lesbar. Lösung: Sie hebt sich ab 22,25 heraus und bleibt bis 23,72 stehen, das gibt 1,2 Beats volle Größe.
2. [Beat 4–8 und 26–30, beide Formate] Die Grenzmarke „5 MB“ ist zu klein für den Handy-Bogen. Lösung: Konstante `MARK = 56` für Marke und Pillen-Ziel, die Box von Balken 2 wächst mit.
3. [Beat 29,7–30,1, beide Formate] Ergebniszeile und Balken überlagern sich beim Abgang zu Matsch. Lösung: Ergebniszeile und Balken bleiben stehen und schwenken ab 29,85 zusammen mit „Passt.“ nach links hinaus (dieselbe Bewegung wie jeder Überschriftenwechsel). Kein Ausblenden mehr.

Fehlgeschlagene Prüfungen: keine harten. Die Lesbarkeit liegt mit 7 unter 8.
Urteil: ANOTHER ROUND
