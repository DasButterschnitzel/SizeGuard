# Nutzertest: 15 Minuten (+5 Minuten Zusatzaufgaben), 5 Personen

**Ziel:** Herausfinden, ob Menschen ohne Erklärung aus Fotos eine lesbare PDF unter 5 MB machen und speichern können.
Woran scheitern sie? Erst danach: Würden sie 2,99 € zahlen?

**Aufgabe (wörtlich vorlesen, nichts ergänzen):**

> „Mach aus diesen Fotos eine lesbare PDF unter 5 MB und speichere sie.“

## 1. Teilnehmende

- 5 Personen, die schon einmal Unterlagen in ein Online-Portal hochladen mussten (Antrag, Bewerbung, Versicherung,
  Vermieter …).
- Gemischt nach Alter (mindestens eine Person über 60) und Technikerfahrung.
- Mindestens eine Person nutzt eine größere Systemschrift.
- Niemand aus dem Projekt. Niemand, der die App schon kennt.
- Mit ihrem eigenen Android-Handy, oder mit dem Testhandy, wenn sie kein Android haben. Notieren, welches.

## 2. Vorbereitung (vor jeder Sitzung)

**Nur synthetisches Material. Keine echten Ausweise, Bescheide oder Bewerbungsunterlagen, auch nicht die der
Teilnehmenden.**

1. Die 5 Musterseiten aus `testmaterial/druckvorlagen/` drucken (`muster_seite_1.png` … `_5.png`):
   - Musterseiten mit Kleingedrucktem und Aufdruck „MUSTER“;
   - Seite 2 ist Querformat.
   - Für die Zusatzaufgabe C4 zusätzlich `muster_karte_vorne.png` und `muster_karte_hinten.png` in Originalgröße
     drucken (300 dpi, also 85,6 × 54 mm wie eine Bankkarte) und ausschneiden. Das ist eine erfundene Karte mit
     „MUSTER“, **kein Ausweis**.
2. Mit dem Testhandy fotografieren, wie es Menschen tun: auf dem Tisch, leicht schräg, normales Raumlicht.
   - Eine Seite seitlich gedreht fotografieren, damit die Seite in der App gedreht werden muss.
   - Eine Seite zweimal fotografieren (Dublette).
   - Ergebnis: 6 Fotos in der Galerie, in **gemischter** Reihenfolge aufgenommen.
   - Alternative ohne Drucker: 7 synthetische Fotos erzeugen und aufs Handy kopieren:
     ```
     ./gradlew :core:writeTestImages -Pout=/pfad/testbilder
     adb push /pfad/testbilder/foto*.jpg /sdcard/Pictures/Nutzertest/
     ```
3. Die Test-APK installieren, frisch, ohne Entwurf:
   ```
   adb install dist/Sizeguard-0.2.0-test.apk
   ```
   Vor jeder Sitzung: App-Daten löschen (Einstellungen → Apps → Sizeguard (Paket `media.butterweich.sizeguard.test`) → Speicher → Daten löschen).
   Eine ältere Test-APK mit dem Paket `de.passtinsportal.app.test` vorher deinstallieren. Sonst sind zwei
   „Sizeguard“ auf dem Handy.
4. Die App **nicht** öffnen. Startbildschirm des Handys zeigen, das App-Icon ist sichtbar.
5. Beobachtungsbogen (Abschnitt 5) und Stoppuhr bereitlegen. Bildschirmaufnahme nur mit ausdrücklicher Einwilligung.

## 3. Ablauf (15 Minuten)

| Minute | Was | Moderation |
|---|---|---|
| 0–2 | Begrüßung | „Wir testen die App, nicht dich. Es gibt kein Falsch. Bitte sag laut, was du denkst und suchst. Ich darf dir während der Aufgabe nicht helfen.“ Einwilligung für Notizen und ggf. Aufnahme einholen. |
| 2–10 | **Aufgabe** | Aufgabe wörtlich vorlesen, dann schweigen. Zeit stoppen. |
| 10–13 | Nachfragen | Fragen aus Abschnitt 4a |
| 13–15 | Preisfrage, Abschluss | Abschnitt 4b; danach Danke |
| 15–20 | *optional:* Zusatzaufgaben | Abschnitt 4c, nur wenn die Person Zeit und Lust hat |

**Regeln während der Aufgabe:**

- Keine Hinweise, kein Zeigen, kein Nicken bei richtigen Schritten.
- Erlaubt sind nur: „Was denkst du gerade?“, „Was erwartest du, was jetzt passiert?“, „Was würdest du jetzt tun?“
- Rückfragen der Person mit „Was würdest du denn vermuten?“ beantworten.
- Nach 8 Minuten oder wenn die Person aufgibt: abbrechen, als „nicht geschafft“ notieren, freundlich auflösen.
- Bei 2 Minuten Stillstand an derselben Stelle: notieren, weiter beobachten, nicht helfen.

## 4. Fragen nach der Aufgabe

### a) Verständnis (Minute 10–13)

1. „Was hast du gerade erstellt? Wo ist die Datei jetzt?“ Kann die Person die Datei wiederfinden?
   Nachfrage: „Du musst sie morgen noch einmal hochladen. Zeig mir, wie.“ Findet die Person „Meine PDFs“ von selbst?
   „Würdest du erwarten, dass die App alte PDFs irgendwann von selbst löscht?“
2. „Woran erkennst du, dass die Datei unter 5 MB ist? Wie sicher bist du?“ (1–5)
3. „Ist die PDF lesbar?“ Gemeinsam die gespeicherte Datei in einer PDF-App öffnen. Kann die Person die
   6-pt-Kleingedruckt-Zeile lesen, wenn sie hineinzoomt?
4. „Stimmen Reihenfolge und Drehung?“ Kontrolle: Seiten 1–5 in richtiger Reihenfolge, nichts auf der Seite, Dublette
   entfernt?
5. „Was war unklar oder hat dich gestört?“ und „Was hast du erwartet, das nicht da war?“

### b) Preis (erst jetzt, Minute 13–15)

Erst nach allen anderen Fragen stellen, damit der Preis die Bewertung nicht beeinflusst:

6. „Die App würde einmalig 2,99 € kosten. Kein Abo, keine Werbung, kein Konto. Würdest du sie für so eine Aufgabe
   kaufen?“
   → ja / vielleicht / nein, und **warum**.
7. „Was würdest du stattdessen tun, wenn es die App nicht gäbe?“ (z. B. andere App, PC, Copyshop, jemanden fragen)
8. „Ab welchem Preis wäre sie dir zu teuer?“ und „Ab welchem Preis wäre sie so billig, dass du ihr nicht trauen
   würdest?“

### c) Zusatzaufgaben (optional, Minute 15–20)

Erst nach der Preisfrage stellen, damit sie die Hauptaufgabe nicht beeinflussen. Jede Aufgabe wörtlich vorlesen und dann
wieder schweigen. Höchstens 2 Minuten je Aufgabe.

**C1 Zuschneiden:**

> „Auf Seite 3 ist zu viel Tisch zu sehen. Sorg dafür, dass in der PDF nur das Blatt ist.“

- Beobachten: Findet die Person das Zuschneiden? Es öffnet sich mit einem Tipp auf das Vorschaubild. Hält sie den
  Vorschlag „Papierkanten gefunden“ für richtig? Zieht sie eine Ecke, und hilft die Lupe dabei? Findet sie „Ganzes
  Foto“, um es rückgängig zu machen?
- Nachfrage: „Woran siehst du in der Liste, dass die Seite zugeschnitten ist?“

**C2 Aufteilen:**

> „Das Portal nimmt nur Dateien bis 1 MB. Mach daraus, was du hochladen kannst.“

- Vorher „Neu beginnen“ und die 10 bildlastigen Testfotos `bildlastig_01.jpg` … `bildlastig_10.jpg` in die App
  laden. Sie entstehen mit `writeTestImages` (siehe oben) und kommen mit
  `adb push /pfad/testbilder/bildlastig_*.jpg /sdcard/Pictures/Nutzertest/` aufs Handy. Das Limit stellt die Person selbst ein.
- Beobachten: Versteht die Person die Meldung „Datei ist zu groß“? Wählt sie „Auf n PDFs aufteilen“ oder ein höheres
  Limit? Versteht sie danach, dass es mehrere Dateien sind? Speichert oder teilt sie alle?
- Nachfrage: „Wie würdest du die Dateien hochladen? In welcher Reihenfolge?“

**C3 Seitenformat (nur fragen, nicht ausführen):** „Auf welchem Papierformat landen deine Fotos in der PDF? Kannst
du das ändern?“

**C4 Karte vorn und hinten (neu in 0.2.0):**

> „Das Portal will die Vorder- und Rückseite dieser Karte auf einer Seite. Fotografiere sie mit der App.“

- Vorher „Neu beginnen“. Die ausgeschnittene Musterkarte (siehe Vorbereitung) auf den Tisch legen.
- Beobachten: Findet die Person „Foto aufnehmen“? Öffnet sich die Kamera-App, und kommt das Foto nach dem Auslösen
  zurück in die App? Findet die Person „Zwei Seiten auf ein Blatt“ (Knopf unter der Seitenliste
  und im Menü oben rechts), oder sucht sie an der Seitenkarte? Versteht sie, dass sie danach die zwei Seiten antippen
  und „Auf ein Blatt legen“ drücken muss? Versteht sie, dass „Rückgängig“ die beiden Seiten zurückbringt?
- Nachfrage: „Ist das Kleingedruckte auf der Rückseite in der PDF lesbar?“ (Prüfziffern vorlesen lassen.)

**C5 PDF verkleinern (neu in 0.2.0):**

> „Diese PDF ist für das Portal zu groß. Erlaubt sind 2 MB. Mach sie passend.“

- Vorher eine große PDF aufs Handy legen. Zum Beispiel mit der App selbst aus den 10 bildlastigen Testfotos eine
  PDF bei 10 MB erstellen und unter „Downloads“ speichern. Danach „Neu beginnen“.
- Beobachten: Findet die Person „PDF verkleinern“ auf dem Startbildschirm (oder teilt sie die PDF aus der Dateien-App
  an Sizeguard)? Liest sie den Hinweis, dass der Text danach Teil der Bilder ist? Was tut sie, wenn 2 MB nicht reicht?
- Nachfrage: „Was ist mit der ursprünglichen PDF passiert?“ (Richtig: nichts, sie bleibt unverändert.)

**C6 Problem melden (neu in 1.0.0):**

> „Angenommen, die App hat gerade nicht getan, was du wolltest. Sag den Leuten, die sie gemacht haben, Bescheid.“

- Beobachten:
  - Findet die Person „Problem melden“ unter „Datenschutz & Info“, oder sucht sie woanders, etwa im Menü oder im
    Store?
  - Liest sie die technischen Angaben, bevor sie auf „E-Mail schreiben“ tippt? Wählt sie den Haken ab?
  - Wenn die Mail-App aufgeht: Nicht absenden lassen. Den Entwurf gemeinsam verwerfen.
- Nachfrage:
  - „Was hätte die App jetzt geschickt, und wann?“ Richtig ist: noch nichts. Erst „Senden“ in der Mail-App
    verschickt.
  - „Wäre es für dich in Ordnung, diese Angaben mitzuschicken?“

Hinweis für die Auswertung: Gesagte Zahlungsbereitschaft ist kein Kauf. Nur als Tendenz werten. Begründungen sind
wichtiger als das Ja.

## 5. Beobachtungsbogen (je Person ein Bogen)

| Feld | Eintrag |
|---|---|
| Person (Kürzel, kein Name), Alter grob, Technikerfahrung (1–5) | |
| Gerät, Android-Version, Systemschrift normal/groß | |
| Zeit bis zur Fotoauswahl (mm:ss) | |
| Zeit bis „PDF erstellen“ | |
| Zeit bis „Gespeichert“ | |
| Ergebnis | geschafft ohne Hilfe / mit Stillstand > 2 min / nicht geschafft |
| Reihenfolge geprüft oder geändert? Drehung korrigiert? Dublette entfernt? | |
| Wie umsortiert: am Griff gezogen / lange gedrückt und gezogen / Pfeile / gar nicht? Fehlversuche beim Ziehen? | |
| „Meine PDFs“ gefunden (Frage 1)? Erwartung zum automatischen Löschen? | |
| Limit bewusst angesehen/geändert? (5 MB ist vorausgewählt) | |
| Vorschau geöffnet? Hineingezoomt? | |
| Speichern oder Teilen gewählt? Wohin gespeichert? | |
| Stellen mit Zögern oder Fehlklicks (Bildschirm + was passiert ist) | |
| Wörtliche Zitate | |
| Antworten 4a (1–5) | |
| Preis: ja / vielleicht / nein + Begründung, Alternativen, Preisgrenzen | |
| C1 Zuschneiden: gefunden? Vorschlag übernommen / Ecke gezogen / aufgegeben? Zeit | |
| C2 Aufteilen: Meldung verstanden? Aufteilen / Limit erhöht / aufgegeben? Alle Teile gespeichert oder geteilt? | |
| C3 Seitenformat gefunden? | |
| C4 Karte vorn und hinten: „Foto aufnehmen“ und „Zwei Seiten auf ein Blatt“ gefunden? Rückseite lesbar? | |
| C5 PDF verkleinern: gefunden? Hinweis gelesen? | |
| C6 Problem melden: gefunden? Angaben gelesen oder abgewählt? Verstanden, dass erst „Senden“ verschickt? | |

## 6. Auswertung

- Erfolgsquote ohne Hilfe (x von 5) und Median der Zeiten.
- Die 3 häufigsten Stolperstellen, mit Bildschirm und Anzahl Personen.
- Haben die Personen die Ergebniszeile („… · unter 5 MB · … Seiten“) verstanden und ihr vertraut?
- Wurde die Vorschau genutzt, um die Lesbarkeit zu prüfen?
- Preis: Verteilung ja / vielleicht / nein und die Begründungen.
- Zusatzaufgaben: Wie viele Personen fanden das Zuschneiden ohne Hilfe, und wie viele verstanden das Aufteilen?
  Die Zusatzaufgaben zählen nicht zur Erfolgsquote der Hauptaufgabe.

**Vorab festgelegte Schwellen** (vor dem Test, damit nichts schöngeredet wird):

- Mindestens 4 von 5 schaffen die Aufgabe ohne Hilfe in höchstens 5 Minuten.
- Höchstens 1 Person hält die Datei fälschlich für zu groß oder für unlesbar.
- Wenn weniger als 2 von 5 „ja“ zum Preis sagen und die Gründe den Preis betreffen (nicht die Bedienung): Preis und
  Positionierung überdenken, bevor der Store-Eintrag fertig wird.

## 7. Datenschutz im Test

- Nur synthetische Musterdokumente.
- Notizen nur mit Kürzeln, ohne Namen und Kontaktdaten.
- Aufnahmen nur mit Einwilligung und nach der Auswertung löschen.
- Nach jeder Sitzung: App-Daten auf dem Testhandy löschen und gespeicherte PDFs entfernen.
- Eigenes Handy der Person: mit ihr gemeinsam die Testfotos, die PDF und die App wieder löschen.
