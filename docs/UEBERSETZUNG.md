# Übersetzung und Lektorat

Stand: 14.12.2026. Die App ist jetzt in **10 Sprachen** übersetzt (neu: Indonesisch). Englisch ist der Standard (`values/`), Deutsch liegt in `values-de/`. Auf einem Gerät mit einer Sprache ohne Übersetzung (z. B. Russisch) erscheint die App deshalb auf Englisch, nicht mehr auf Deutsch.

> **Wichtig:** Übersetzung und Lektorat hat eine KI gemacht (zwei getrennte Durchgänge pro Sprache, siehe unten). **Kein Muttersprachler und kein Jurist hat die Texte geprüft.** Vor einer Veröffentlichung im jeweiligen Land braucht es mindestens einen Muttersprachler pro Sprache. Für den Datenschutztext braucht es zusätzlich eine rechtliche Prüfung im Zielland. Im Datenschutztext sind Name, Ort und E-Mail des Verantwortlichen jetzt in allen Sprachen eingetragen. Nur Straße, Hausnummer und PLZ stehen noch als Platzhalter in eckigen Klammern. Die Platzhalter zu den Kaufdaten bei Google und zu den Rechten stehen ebenfalls noch drin.

## Sprachen

| Ordner | Sprache | Anrede | Urteil Lektorat |
|---|---|---|---|
| `values/` | Englisch (US-Schreibung) | you, Kurzformen wie *can't* | bereit, mit Hinweisen |
| `values-de/` | Deutsch (Original) | du | – |
| `values-es/` | Spanisch (Spanien und Lateinamerika) | tú | bereit, mit Hinweisen |
| `values-fr/` | Französisch | vous | bereit, mit Hinweisen |
| `values-in/` | Indonesisch (Gerät meldet `id`, Android-Ordner heißt `in`) | Anda | bereit, mit Hinweisen; Datenschutzbegriffe muss ein Jurist prüfen |
| `values-it/` | Italienisch | tu | bereit, mit Hinweisen |
| `values-nl/` | Niederländisch | je | **muss ein Mensch prüfen** (siehe unten) |
| `values-pl/` | Polnisch | ty, Twoje groß geschrieben | bereit, mit Hinweisen |
| `values-pt-rBR/` | Portugiesisch (Brasilien) | você | bereit, mit Hinweisen |
| `values-tr/` | Türkisch | siz | bereit, mit Hinweisen |

Die Anrede richtet sich nach den Android- und Google-Apps der jeweiligen Sprache.

## Ablauf

1. **Briefing und Glossar** (Begriffe wie Limit, Entwurf, „Meine PDFs“, Vorschau, Verantwortlicher) für alle Übersetzer gleich. Der App-Name „Sizeguard“ (Arbeitstitel „Passt ins Portal“) bleibt in allen Sprachen unübersetzt.
2. **Übersetzung**: eine KI-Instanz pro Sprache. Sie hat die Bildschirmfotos und den Code gesehen, damit sie weiß, wo jeder Text steht (Knopf, Titel, Vorlesetext).
3. **Lektorat**: eine *zweite, unabhängige* KI-Instanz pro Sprache hat alle 146 Texte gegen das Deutsche geprüft und Fehler direkt korrigiert (en 3, es 7, fr 7, it 3, nl 8, pl 2, pt-BR 1, tr 7 Änderungen). Dabei hat sie die Länge für 200 % Schriftgröße geschätzt.
4. **Maschinelle Prüfung** (`check_strings.py`): gleiche Schlüssel und Platzhalter wie im Deutschen, Mehrzahlformen nach CLDR (Polnisch: one/few/many/other), Apostrophe maskiert, geschütztes Leerzeichen zwischen Zahl und Einheit. Ergebnis: **0 Fehler in allen 8 Sprachen.** Hinweise gab es nur zur Länge (nl 1, es 1, fr 2), siehe offene Fragen.
5. **Test in der App**: `LocalizationTest` prüft echte Werte (4.731.531 Bytes, 7 Seiten, Limit 5 MB):
   - en „4.7 MB · under 5 MB · 7 pages“;
   - fr „4,7 Mo · moins de 5 Mo · 7 pages“;
   - pl „2 strony / 5 stron / 22 strony“;
   - Rückfall auf Englisch;
   - jede Sprache lädt ihre eigenen Texte.

## Runde 2 (14.12.2026): neue Funktionen und Indonesisch

Drei neue Funktionen brachten 36 neue oder geänderte Texte: Zuschneiden, Aufteilen und Seitenformat. Darunter sind 4 Mehrzahl-Texte und 2 umformulierte, `too_large_option_split` und `too_large_single`. Indonesisch kam komplett neu dazu (182 Einträge). Der Ablauf war derselbe wie in Runde 1: zuerst eine KI-Übersetzung, dann ein unabhängiges KI-Lektorat. Das Lektorat lief in 4 Gruppen: es+pt-BR, fr+it, nl+pl+tr und in.

| Sprache | Änderungen im Lektorat | Urteil |
|---|---|---|
| es | 1 („No se recorta nada“ → „No se corta nada“, weil „recortar“ jetzt Zuschneiden heißt) | bereit, mit Hinweisen |
| pt-BR | 1 (Wortstellung in `split_result_line`) | bereit, mit Hinweisen |
| fr | 4 (u. a. „Identique à la photo“, „respectant chacun la limite“) | bereit, mit Hinweisen |
| it | 1 (Konjunktiv in `crop_invalid`) | bereit, mit Hinweisen |
| nl | 0 | neue Texte bereit, mit Hinweisen; ganze Datei weiter „muss ein Mensch prüfen“ |
| pl | 2 (Plural „kartek“, weil alle Seiten gemeint sind) | bereit, mit Hinweisen |
| tr | 0 | bereit, mit Hinweisen |
| in | 2 („muat“ statt „dimuat“, Satz zum Kauf bei Google) | bereit, mit Hinweisen |

`check_strings.py` meldet danach in allen 9 übersetzten Ordnern 0 Fehler (174 Texte, 8 Mehrzahl-Texte). `LocalizationTest` prüft Indonesisch mit echten Werten: „4,7 MB · di bawah 5 MB · 7 halaman“ und „4.731.531 byte“. Weil Indonesisch keine Mehrzahl kennt, gilt außerdem „1 halaman“ wie „7 halaman“.

**Neue offene Fragen (Auswahl):**
- Wie heißt das US-Papierformat Letter in den einzelnen Sprachen? Zur Auswahl stehen „Carta (EE. UU.)“, „Carta (EUA)“, „Lettre US“ und „Lettera US“, oder einfach „Letter“.
- Kurze Knöpfe auf halber Breite: „Kanten finden“ heißt z. B. „Buscar bordes“, „Détection auto“ oder „Wykryj kartkę“. Ob sie bei 200 % Schrift sauber umbrechen, muss ein Gerät zeigen.
- Ab wie vielen Seiten passt „1 von 5 Seiten zugeschnitten“? fr und it umgehen die Angleichung des Partizips mit „Pages recadrées : 1 sur 5“.
- tr: „kâğıt“ mit Zirkumflex (TDK) oder „kağıt“ wie meist bei Android?
- in: Stimmen „Pengendali data“ und die Beschwerde bei der „otoritas pengawas“ nach dem Gesetz UU 27/2022 (PDP)? Die Aufsichtsbehörde dort ist vermutlich noch nicht vollständig eingerichtet. **Das muss ein Jurist in Indonesien prüfen.**
- in: „Pangkas“ (wie Google Fotos) oder „Potong“ für Zuschneiden?

## Was nach dem Lektorat dazukam

- Im Code stand noch das deutsche Wort „unbekannt“ für unbekannte Bildformate (`ImageFormat.UNKNOWN`). Auf Englisch wäre daraus „unbekannt format“ geworden. Jetzt gibt es zwei eigene Texte, `format_untested_unknown` und `import_reason_unknown_format`. **Diese beiden Texte habe ich in Runde 1 selbst übersetzt, sie sind nicht lektoriert.** Für Indonesisch hat sie in Runde 2 das Lektorat mitgeprüft.
- Die Zeilen zum Verantwortlichen (`privacy_controller`) habe ich nach dem Lektorat in allen Sprachen selbst eingesetzt: Name, Ort, E-Mail, Ländername und der Platzhalter für die Anschrift.

## Offene Fragen für Muttersprachler und Juristen (Auswahl)

**Recht (alle Sprachen):**
- Soll „Verantwortlicher“ im Datenschutztext als DSGVO-Begriff übersetzt werden (en *Data controller*, es *Responsable del tratamiento*, nl *Verwerkingsverantwoordelijke*, pt-BR *Controlador dos dados* nach LGPD)?
- Ist das deutsche „ist … verantwortlich“ bei Drittanbietern im Rechtssinn gemeint? Die Übersetzungen sind hier bewusst neutral gehalten.
- Für Türkei (KVKK) und Brasilien (LGPD) gelten andere Gesetze als die DSGVO. Das muss vor dem Start dort geklärt sein.

**Länge bei 200 % Schrift (auf einem Gerät prüfen):**
- Titelzeile „Datenschutz & Info“: Sie bricht schon auf Deutsch um. In es/pt-BR wurde sie deshalb auf „Privacidad e info“ bzw. „Privacidade e info“ gekürzt, in pl ist sie vermutlich zu lang.
- Niederländisch „Verwerkingsverantwoordelijke“ (28 Zeichen) bricht vermutlich mitten im Wort um. **Deshalb lautet das Urteil für nl „muss ein Mensch prüfen“.**
- Der Knopf „Wenn das Portal mehr erlaubt: mit 10 MB erstellen“ wird in mehreren Sprachen zweizeilig (auf Deutsch auch).

**Sprache:**
- es: „Agregar“ (Lateinamerika) oder „Añadir“ (Spanien)? Lateinamerika schreibt Dezimalzahlen mit Punkt, das Beispiel „0,1 … 3,5“ passt dort nicht. Möglich wäre ein eigener Ordner `values-b+es+419`.
- pl: „KB“ oder „kB“? Das gilt für das ganze Projekt, auch das Deutsche schreibt „KB“.
- pt-BR: CLDR zählt 0 zu „one“ („0 página“). Die Seitenliste zeigt nie 0 Seiten, deshalb ist das zurzeit kein Fehler.
- tr: Mit TalkBack prüfen, ob „3. sayfayı“ als Ordnungszahl vorgelesen wird.
- nl: „PDF“ oder „pdf“? „Weggooien“ für „verwerfen“, klingt das nach Löschen der Fotos?

Die vollständigen Fragen und Begründungen der Lektoren liegen in der Ausgabe des Workflows. Die wichtigsten stehen oben.

## Was nicht geprüft ist

- Kein Muttersprachler hat die Texte gelesen.
- Keine Prüfung auf einem echten Gerät, keine 200-%-Schrift, kein TalkBack in den neuen Sprachen. Es gibt nur Robolectric-Tests.
- Keine rechtliche Prüfung des Datenschutztexts in irgendeiner Sprache, auch nicht auf Deutsch.
- Store-Texte: Für einen Teil der Sprachen gibt es Entwürfe für Titel und Kurzbeschreibung (siehe `STORE-TEXTE.md`), darunter Indonesisch. Für nl, pl und tr fehlen sie noch. Die lange Beschreibung gibt es nur auf Deutsch.
