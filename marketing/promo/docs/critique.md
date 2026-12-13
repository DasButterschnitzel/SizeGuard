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

## Round 3 (unabhängige Prüfung)
| hook | read | motion | variety | brand | sync | min |
|  6   |  6   |   6    |    6    |   7   |  8   |  6  |

Belege:
- Hook: In Beat 0 (9x16) springt nur „Das Portal“ auf leerem Blau herein, etwa drei Viertel des Bildes bleiben leer. Bis Beat 3,5 ist nur Schrift zu sehen, die Dokumentfotos kommen nach 1,75 s, der Balken-Crash über die 5-MB-Marke erst bei Beat 6,5.
- Lesbarkeit: Überschriften und herausgehobene Ausschnitte sind auf den Handy-Bögen lesbar. Im 9x16 ragt aber Text über die sichere Kante x 930 hinaus: „deinem“ bis x 960 (Beat 30–35), der Schlusspunkt der Ergebniszeile bis x 958 (Beat 25–29), „Seite 6 von 7 …“ bis x 960 (Beat 23). Der Endkarten-Preis mit 40 px ist auf dem Handy-Bogen kaum zu entziffern, und `CROPS.erstellen` schneidet die Unterlängen von „Größe wird angepasst“ ab (Beat 23).
- Bewegung: Die Federn haben Überschwingen und Gewicht. Die Bilder genau auf den Schnitten 16, 22, 24 und 30 zeigen aber noch das alte Bild. Auf Beat 24 (Glocke) stehen „PDF erstellen.“, die zurückfahrende Fortschrittskarte doppelt über ihrer Kopie im Handy und ein fahrendes Handy. Die Ausschnitte fliegen auf geraden `lerp`-Linien ohne Bogen und schießen im Überschwingen an den Bildrand (Beat 18, 9x16: Karte x 38–1079). Im 16x9 verdeckt die Pille in Beat 2 das „s“ von „höchstens“.
- Abwechslung: Alle 2–3 s passiert etwas. Derselbe Trick „Ausschnitt hebt sich nach links aus dem Handy“ kommt aber viermal (Beat 12,4 / 17,6 / 22,25 / 24,25), jedes Mal mit gleicher Feder, gleichem Schatten und gleichem Ziel. Das Handy steht von Beat 8 bis 35,4 (13,7 s) gleich groß in der Mitte, und alle acht Überschriftenwechsel sind derselbe Linksschwenk.
- Marke: Es gibt nur echte Bildschirme, Inter Display und Inter sowie korrektes Blau und Weiß. Der Balken füllt sich in Beat 27–29 aber mit #3DBE5C (`meter()`: `mix(C.white, '#3DBE5C', …)`), direkt neben dem Haken in #23933F. Damit stehen zwei Grüntöne im Bild.
- Sync: 27 von 31 Treffern liegen innerhalb von 20 ms, der Median beträgt 2 ms. Die Ausreißer sind erklärt (Anlauf der Whooshes, Thud bei 15,6). −14,0 LUFS und −1,2 dBTP liegen im Ziel, das Ende ist bis 20,0 s klickfrei ausgeblendet.

Die drei schlimmsten Probleme (das schädlichste zuerst):
1. [Beat 36–40, beide Formate] Name (Beat 38 = 19,0 s), Claim (38,35) und Preis-Pille (38,7 = 19,35 s) kommen erst ganz am Schluss. Vollständig und ruhig steht die Endkarte nur etwa 0,3 s (der Preis kommt erst ab ca. Beat 39,45 zur Ruhe). Der Preis ist mit 40 px (9x16) bzw. 42 px (16x9) die kleinste Schrift des Films. -> Name und Preis stehen sonst nirgends im Film. Wer 19 s zugeschaut hat, kann sie nicht lesen, bevor das Video endet oder neu startet. Die Shotlist verspricht 2 s Halt. -> LÖSUNG: In `endCard()` kommt der Name mit dem Impact, `k1 = springU(u, 36.0, SPRING.snappy)`, dann der Claim mit `k2 = springU(u, 36.15, SPRING.snappy)` und der Preis mit `k3 = springU(u, 36.25, SPRING.bouncy)`. In `logoBuild()` wird der Kartenfächer von `u0 + 0.5 + i * 0.22` auf `u0 + 0.3 + i * 0.15` gezogen und der Haken von `springU(u, 37.5, …)` auf `springU(u, 36.5, …)`. In `HITS` wandert 'Haken' von 37.5 auf 36.5 und 'Name' von 38 auf 36.25. Größen: `ts` von 54/56 auf 64/60. `T.priceLine` wird geteilt: „einmalig 2,99 €“ als Pille mit `ps` 64 (9x16) bzw. 56 (16x9), darunter „Für Android“ in Inter 600 mit 46 px. Damit alles im sicheren Bereich bleibt, rückt 9x16 `end.ty` von 1170 auf 1100 und `end.ly` von 740 auf 700. Auf dem Bildschirm stehen dann ab Beat 37 Logo, Name, Claim und Preis 1,5 s ruhig und auf Handygröße lesbar.
2. [Beat 16, 22, 24, 30 (zur Hälfte auch 12), beide Formate] Jeder Übergang beginnt erst AUF dem Beat. `drawScreens()` schiebt mit `springU(u, u0, SPRING.snappy)`, das auf dem Beat 0 ist. Die Überschriften schwenken ab x,85 raus und haben sich auf dem Beat erst um 1,6 % bewegt, die neuen kommen bei 16,2 / 22,05 / 24,0 / 30,2, die Ergebniszeile bei 24,25. Das Bild genau auf jedem Schnitt zeigt also noch das alte Bild. Auf Beat 24 (Glocke und Sub, die Auflösung) stehen „PDF erstellen.“, die Fortschrittskarte doppelt und das fahrende Handy (`phoneKeys` 23,7). -> Whoosh und Glocke laufen in ein stehendes Bild, das Neue kommt 0,1–0,25 s zu spät. Der Film wirkt, als hinke er der Musik hinterher, und ausgerechnet die Auflösung verpufft. -> LÖSUNG: Eine Konstante `const LEAD = 0.25` (Beats) einführen. Für Übergänge vom Typ `push` gilt in `screenIndex()` `u >= SCREENS[k][0] - LEAD` und in `drawScreens()` `springU(u, u0 - LEAD, SPRING.snappy)`, auf dem Beat ist das neue Bild damit zu 81 % drin. Die Überschriften schwenken bei Beat −0,5 raus (11.85/15.85/21.85/23.85/29.85 → 11.5/15.5/21.5/23.5/29.5) und springen bei Beat −0,2 herein (12.0/16.2/22.05/24.0/30.2 → 11.8/15.8/21.8/23.8/29.8). Die bouncy-Feder steht auf dem Beat dann bei 72 % und erreicht ihre Spitze direkt danach. Weitere Werte: Ergebniszeile `springU(u, 24.25, …)` → `23.85`, Rückzug der Fortschrittskarte `23.72` → `23.4`, `phoneKeys` `[23.7, 1040]` → `[23.2, 1040]`, Ergebnis-Abgang `prog(u, 29.85, 30.45)` → `prog(u, 29.5, 30.1)`, Chips `31 + i * 0.75` → `30.8 + i * 0.75`. Auf jedem Schnittbild ist dann das neue Bild schon da, und die Glocke auf 24 trifft „Passt.“ und die Ergebniszeile im Überschwingen.
3. [Beat 0–4, 9x16 (ebenso 16x9)] Bild 0 ist „Das Portal“ auf leerem Blau, etwa 75 % der Fläche bleiben leer, und zwei Sekunden lang ist nur Schrift zu sehen. Die echten Dokumentfotos kommen erst bei Beat 3,5, der stärkste Moment (der Balken schießt mit Wackler über die 5-MB-Marke) bei Beat 6,5 = 3,25 s. -> Reine Schrift auf Markenblau wirkt im Feed sofort wie Werbung, und das Auge findet kein Objekt. Die Entscheidung zum Weiterwischen fällt vor dem ersten Bild. -> LÖSUNG: Die Fotokarten ab Bild 0 in den Hook holen. In `cardsScene()` wird die Grenze `u < 3.4` zu `u < -0.3` und der Einflug zu `springU(u, -0.3 + i * 0.07, SPRING.snappy)`. Während des Hooks liegen die Karten in einer unteren Pose (9x16: cy 1330, h 300; 16x9: cx 1450, cy 860, h 280). Ab Beat 3,5 steigen sie per `springKeys(u, [[0, hookPose], [3.5, L.cards]], SPRING.gentle)` in die heutige Pose, während der Hook nach links rausschwenkt. Dafür rückt 9x16 `L.hook.top` von 470 auf 330. Bild 0 zeigt dann groß „Das Portal“ und sieben echte Dokumentfotos, die von rechts hereinfliegen: Problem und Gegenstand sind in der ersten Sekunde da.

Fehlgeschlagene Prüfungen: Endkarte ≥ 1,5 s ruhig (vollständig erst ab ca. Beat 39,45, das sind etwa 0,3 s). Shotlist (Shot 9 verspricht „Halt 2 s“; dass Handy und Chips in Shot 8 nach unten und links statt nach oben abgehen, ist vertretbar). Bestanden: keine Standard-Klischees (keine Ecklabels, Rahmen, Glow oder Partikel, eingeblendet werden nur Balken und Claim), keine Lücke über 4 s (die längste dauert etwa 1,9 s, Beat 18–21,7), kein Schnitt auf ein leeres Bild (einzige strukturelle Ausnahme ist Beat 36), eine Akzentfarbe (Grün, aber in zwei Tönen, unter Marke abgezogen), eigenes Layout je Format, deutsche Texte ohne Tippfehler. Ein Zahlenwiderspruch kommt hinzu: „Unterlagen Wohnung.pdf“ zeigt in Beat 24–29 „4,7 MB“ (4.731.531 Bytes), in Beat 30–35 aber „4,6 MB · 7 Seiten“ (`roh_meine_pdfs.png`). Diesen Screenshot aus demselben Robolectric-Lauf neu aufnehmen.
Urteil: ANOTHER ROUND
