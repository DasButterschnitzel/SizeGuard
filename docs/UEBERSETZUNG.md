# Übersetzung und Lektorat

Stand: 14.12.2026. Die App ist jetzt in **10 Sprachen** übersetzt (neu: Indonesisch). Englisch ist der Standard (`values/`), Deutsch liegt in `values-de/`. Auf einem Gerät mit einer Sprache ohne Übersetzung (z. B. Russisch) erscheint die App deshalb auf Englisch, nicht mehr auf Deutsch.

> **Vorgabe:** Es gibt nur **KI-Übersetzung und KI-Lektorat**, kein Budget für menschliche Übersetzer. Jede Sprache lief durch mindestens zwei getrennte KI-Durchgänge (Übersetzung, dann ein unabhängiges Lektorat). Sprachliche Fragen entscheidet das KI-Lektorat, die Entscheidungen stehen unten. Dazu kommen zwei automatische Prüfungen: `check_strings.py` (Schlüssel, Platzhalter, Mehrzahl) und `LaengenTest` (alle Bildschirme in allen Sprachen bei 200 % Schrift).
>
> **[recht]** Rechtlich ist nichts geprüft, auch nicht auf Deutsch. Das betrifft den Datenschutztext und seine Fachbegriffe (z. B. „Verantwortlicher“, „Aufsichtsbehörde“) in allen Sprachen. Diese Punkte bleiben markiert, weil die App ohne Prüfung keine Rechtsversprechen machen soll. Name, Ort und E-Mail des Verantwortlichen sind in allen Sprachen eingetragen. Straße, Hausnummer und PLZ sowie die Hinweise zu den Kaufdaten bei Google und zu den Rechten stehen noch als Platzhalter in eckigen Klammern.

## Sprachen

| Ordner | Sprache | Anrede | Urteil Lektorat |
|---|---|---|---|
| `values/` | Englisch (US-Schreibung) | you, Kurzformen wie *can't* | bereit, mit Hinweisen |
| `values-de/` | Deutsch (Original) | du | – |
| `values-es/` | Spanisch (Spanien und Lateinamerika) | tú | bereit, mit Hinweisen |
| `values-fr/` | Französisch | vous | bereit, mit Hinweisen |
| `values-in/` | Indonesisch (Gerät meldet `id`, Android-Ordner heißt `in`) | Anda | bereit; Datenschutzbegriffe **[recht]** |
| `values-it/` | Italienisch | tu | bereit, mit Hinweisen |
| `values-nl/` | Niederländisch | je | bereit (Runde 3: ganze Datei neu lektoriert) |
| `values-pl/` | Polnisch | ty, Twoje groß geschrieben | bereit, mit Hinweisen |
| `values-pt-rBR/` | Portugiesisch (Brasilien) | você | bereit, mit Hinweisen |
| `values-tr/` | Türkisch | siz | bereit, mit Hinweisen |

Die Anrede richtet sich nach den Android- und Google-Apps der jeweiligen Sprache.

## Ablauf

1. **Briefing und Glossar** (Begriffe wie Limit, Entwurf, „Meine PDFs“, Vorschau, Verantwortlicher) für alle Übersetzer gleich. Der App-Name „Sizeguard“ (Arbeitstitel „Passt ins Portal“) bleibt in allen Sprachen unübersetzt.
2. **Übersetzung**: eine KI-Instanz pro Sprache. Sie hat die Bildschirmfotos und den Code gesehen, damit sie weiß, wo jeder Text steht (Knopf, Titel, Vorlesetext).
3. **Lektorat**: eine *zweite, unabhängige* KI-Instanz pro Sprache hat alle 146 Texte gegen das Deutsche geprüft und Fehler direkt korrigiert (en 3, es 7, fr 7, it 3, nl 8, pl 2, pt-BR 1, tr 7 Änderungen). Dabei hat sie die Länge für 200 % Schriftgröße geschätzt.
4. **Maschinelle Prüfung** (`check_strings.py`): gleiche Schlüssel und Platzhalter wie im Deutschen, Mehrzahlformen nach CLDR (Polnisch: one/few/many/other), Apostrophe maskiert, geschütztes Leerzeichen zwischen Zahl und Einheit. Ergebnis: **0 Fehler in allen 8 Sprachen.** Hinweise gab es nur zur Länge (nl 1, es 1, fr 2). Sie sind in Runde 3 entschieden.
5. **Test in der App**: `LocalizationTest` prüft echte Werte (4.731.531 Bytes, 7 Seiten, Limit 5 MB):
   - en „4.7 MB · under 5 MB · 7 pages“;
   - fr „4,7 Mo · moins de 5 Mo · 7 pages“;
   - pl „2 strony / 5 stron / 22 strony“;
   - Rückfall auf Englisch;
   - jede Sprache lädt ihre eigenen Texte.
6. **Längentest** (`LaengenTest`, seit Runde 3): alle wichtigen Bildschirme in allen 10 Sprachen bei 200 % Schrift, automatisch ausgewertet. Ergebnis: 0 Befunde.

## Runde 2 (14.12.2026): neue Funktionen und Indonesisch

Drei neue Funktionen brachten 36 neue oder geänderte Texte: Zuschneiden, Aufteilen und Seitenformat. Darunter sind 4 Mehrzahl-Texte und 2 umformulierte, `too_large_option_split` und `too_large_single`. Indonesisch kam komplett neu dazu (182 Einträge). Der Ablauf war derselbe wie in Runde 1: zuerst eine KI-Übersetzung, dann ein unabhängiges KI-Lektorat. Das Lektorat lief in 4 Gruppen: es+pt-BR, fr+it, nl+pl+tr und in.

| Sprache | Änderungen im Lektorat | Urteil |
|---|---|---|
| es | 1 („No se recorta nada“ → „No se corta nada“, weil „recortar“ jetzt Zuschneiden heißt) | bereit, mit Hinweisen |
| pt-BR | 1 (Wortstellung in `split_result_line`) | bereit, mit Hinweisen |
| fr | 4 (u. a. „Identique à la photo“, „respectant chacun la limite“) | bereit, mit Hinweisen |
| it | 1 (Konjunktiv in `crop_invalid`) | bereit, mit Hinweisen |
| nl | 0 | bereit, mit Hinweisen (die ganze Datei ist in Runde 3 neu lektoriert) |
| pl | 2 (Plural „kartek“, weil alle Seiten gemeint sind) | bereit, mit Hinweisen |
| tr | 0 | bereit, mit Hinweisen |
| in | 2 („muat“ statt „dimuat“, Satz zum Kauf bei Google) | bereit, mit Hinweisen |

`check_strings.py` meldet danach in allen 9 übersetzten Ordnern 0 Fehler (174 Texte, 8 Mehrzahl-Texte). `LocalizationTest` prüft Indonesisch mit echten Werten: „4,7 MB · di bawah 5 MB · 7 halaman“ und „4.731.531 byte“. Weil Indonesisch keine Mehrzahl kennt, gilt außerdem „1 halaman“ wie „7 halaman“.

**Offene Fragen aus Runde 2** (in Runde 3 entschieden, siehe unten):
- Wie heißt das US-Papierformat Letter in den einzelnen Sprachen? Zur Auswahl stehen „Carta (EE. UU.)“, „Carta (EUA)“, „Lettre US“ und „Lettera US“, oder einfach „Letter“.
- Kurze Knöpfe auf halber Breite: „Kanten finden“ heißt z. B. „Buscar bordes“, „Détection auto“ oder „Wykryj kartkę“. Ob sie bei 200 % Schrift sauber umbrechen, muss ein Gerät zeigen.
- Ab wie vielen Seiten passt „1 von 5 Seiten zugeschnitten“? fr und it umgehen die Angleichung des Partizips mit „Pages recadrées : 1 sur 5“.
- tr: „kâğıt“ mit Zirkumflex (TDK) oder „kağıt“ wie meist bei Android?
- in **[recht]**: Stimmen „Pengendali data“ und die Beschwerde bei der „otoritas pengawas“ nach dem Gesetz UU 27/2022 (PDP)? Die Aufsichtsbehörde dort ist vermutlich noch nicht vollständig eingerichtet.
- in: „Pangkas“ (wie Google Fotos) oder „Potong“ für Zuschneiden?

## Was nach dem Lektorat dazukam

- Im Code stand noch das deutsche Wort „unbekannt“ für unbekannte Bildformate (`ImageFormat.UNKNOWN`). Auf Englisch wäre daraus „unbekannt format“ geworden. Jetzt gibt es zwei eigene Texte, `format_untested_unknown` und `import_reason_unknown_format`. **Diese beiden Texte habe ich in Runde 1 selbst übersetzt, sie sind nicht lektoriert.** Für Indonesisch hat sie in Runde 2 das Lektorat mitgeprüft.
- Die Zeilen zum Verantwortlichen (`privacy_controller`) habe ich nach dem Lektorat in allen Sprachen selbst eingesetzt: Name, Ort, E-Mail, Ländername und der Platzhalter für die Anschrift.

## Runde 3 (14.12.2026): Hinweise umgesetzt, Längentest

In Runde 3 wurden alle offenen Hinweise aus Runde 1 und 2 entschieden, insgesamt rund 60. Entschieden hat das KI-Lektorat. Danach hat ein weiteres, unabhängiges KI-Lektorat alle Änderungen geprüft und die niederländische Datei komplett neu gelesen. Ergebnis: **alle 10 Sprachen bereit**. Es korrigierte noch 2 Stellen im Türkischen („kâğıdın“ → „kağıdın“). `check_strings.py` meldet danach 0 Fehler in allen Ordnern.

**Längentest bei 200 % Schrift (`LaengenTest`).** Er zeigt 13 Bildschirme in allen 10 Sprachen auf einem 360 dp breiten Handy und meldet abgeschnittene Texte und Wörter, die mitten im Wort umbrechen. Der erste Lauf fand 34 Befunde, jetzt sind es 0. Einzelheiten stehen im [Testbericht](TESTBERICHT.md), Abschnitt „Mehrsprachigkeit“.

**Geändert:**

| Sprache | Text | Vorher → nachher | Grund |
|---|---|---|---|
| es, pt-BR, fr, it | Menüpunkt „Alle Seiten automatisch zuschneiden“ | z. B. „Recortar todas las páginas automáticamente“ → „Recorte automático de todas las páginas“ | „automáticamente“ passte bei 200 % nicht in die Menübreite (Längentest) |
| de, nl | lange Fachwörter im Datenschutztext | weiche Trennstelle an der Wortfuge, z. B. „Datenschutz-erklärung“, „Verwerkings-verantwoordelijke“, „Opensource-licenties“ | brachen bei 200 % mitten im Wort um (Längentest). Damit entfällt der Grund für das frühere nl-Urteil „muss geprüft werden“ |
| nl | Dialog „Neu beginnen“ | „Alle pagina's weggooien?“ / „Weggooien“ → „Paginalijst leegmaken?“ / „Leegmaken“ | „Weggooien“ klang nach Löschen der Fotos. Jetzt passt es zum Dialogtext „Alleen de paginalijst wordt leeggemaakt“ |
| nl | `privacy_short` | „geen toestemming voor …“ → „geen rechten voor internettoegang“ | Android nennt Berechtigungen auf Niederländisch „rechten“ |
| nl | `save_all` | „Alles opslaan in een map“ → „Alles in een map opslaan“ | gleiche Satzstellung wie die übrigen Knöpfe |
| es, pt-BR | Titel „Datei ist zu groß“ | „Tamaño excesivo“ / „Grande demais“ → „Archivo demasiado grande“ / „Arquivo grande demais“ | wörtlich wie in den anderen Sprachen. Die Titelzeile wird bei 200 % zweizeilig und wächst mit, nichts wird verdeckt (Längentest) |
| alle | Fehlertext „eigenes Limit“ | Beispielzahlen fest im Text → Platzhalter, zur Laufzeit im Zahlenformat der Region | Lateinamerika schreibt „3.5“, Spanien „3,5“, beide nutzen `values-es`. Für `id` gilt dasselbe. Die Eingabe akzeptiert Komma und Punkt |
| tr | TalkBack-Aktionen | „3. sayfayı yukarı taşı“ → „3 numaralı sayfayı yukarı taşı“ (7 Texte) | Die Ordnungszahl „3.“ liest nicht jede Sprachausgabe gleich. „3 numaralı“ ist eindeutig und braucht keine Endung an der Zahl. Damit muss das nicht auf einem Gerät geprüft werden |
| tr | „kâğıt“ (6 Texte) | → „kağıt“ | Schreibung wie in Android („Kağıt boyutu“). „hâlâ“ und „şikâyet“ behalten den Zirkumflex, weil er dort die Bedeutung unterscheidet |
| tr | Dialog „Neu beginnen“ | „Tüm sayfalar kaldırılsın mı?“ / „Kaldır“ → „Sayfa listesi temizlensin mi?“ / „Temizle“ | „Kaldır“ heißt auch „deinstallieren“ |
| tr | Knopf „mit 10 MB erstellen“ | „%1$s ile oluştur“ → „%1$s sınırıyla oluştur“ | klarer: „mit dem Limit 10 MB“ |
| pl | Ausrichtung | „Pionowo/Poziomo“ → „Pionowa/Pozioma“ | Adjektiv passt zu „strona“ und zu „Przycięta“ („Pionowa · Przycięta“, „Strona 1 z 7, pionowa“) |
| pl | Zusammenfassung | „maks. 5 MB“ → „do 5 MB“ | natürlicher und kürzer |
| fr | Überschrift Rechte | „Vos droits et nous contacter“ → „Vos droits et contact“ | wie das Deutsche „Deine Rechte und Kontakt“, kein Mix aus Substantiv und Infinitiv |
| fr | keine Kanten gefunden | „Aucun bord de feuille net détecté.“ → „Impossible de détecter clairement les bords de la feuille.“ | passt zu den übrigen „Impossible de …“-Texten |
| it | Suche läuft | „dei bordi del foglio“ → „dei bordi dei fogli“ | läuft über mehrere Seiten |
| pt-BR | Knopf „Kanten finden“ | „Buscar bordas“ → „Detectar bordas“ | üblicher. Längere Beschriftungen sind kein Problem mehr, die Knöpfe stellen sich bei Platzmangel untereinander |

**Bewusst so gelassen (Entscheidung des KI-Lektorats):**
- en: Punkt nach zitierten Bezeichnungen außerhalb der Anführungszeichen („My PDFs“.), damit die Bezeichnung exakt bleibt. „Last updated“ für „Stand“. „checked: under 5 MB“ als Glossarbegriff.
- es: „Agregar“ (Lateinamerika ist der größere Markt), „Mis PDF“ (RAE), „Límite personalizado“ (wird bei 200 % zweizeilig, nichts abgeschnitten), „Privacidad e info“, „Carta (EE. UU.)“, „el asa“ für den Ziehgriff.
- pt-BR: „Retrato/Paisagem“ (wie im Android-Druckdialog), „prévia“, „abaixo de 5 MB“. CLDR zählt 0 zu „one“, die App zeigt aber nie 0 Seiten.
- fr/it: „Vie privée et infos“, „Autre limite“ / „Altro limite“, „Lettre US“ / „Lettera US“, „Détection auto“ (kurz genug für den halben Knopf bei normaler Schrift), „Pages recadrées : 1 sur 5“ (vermeidet die Angleichung des Partizips).
- nl: „PDF“ großgeschrieben (einheitlich in der Datei, wie bei Google), „Opensourcelicenties“ (Woordenlijst), „bepaalt het portaal zelf“, „Deel 1 delen“.
- pl: „KB“ wie im ganzen Projekt (auch im Deutschen), „Moje pliki PDF“, „Prywatność i informacje“ (zweizeilig bei 200 %, nichts verdeckt).
- tr: „PDF\'ye“, „60 MB\'tan“, „Son güncelleme“, „Kırpıldı“, „Tüm fotoğraf“.
- in: „Pangkas“ (wie Google Fotos), „meng-uninstal“ (wie Google), „Bahkan … saja“.

**[recht], bleibt offen** (alle Sprachen): Übersetzung von „Verantwortlicher“ und „Aufsichtsbehörde“ (DSGVO, in Brasilien LGPD, in der Türkei KVKK mit „Aydınlatma metni“, in Indonesien UU 27/2022), die Frage, ob „verantwortlich“ bei Drittanbietern im Rechtssinn gemeint ist, sowie die Platzhalter in eckigen Klammern. Die niederländische Formulierung „rechten voor internettoegang“ steht im Datenschutztext und gehört deshalb mit in diese Prüfung.

## Runde 4 (14.12.2026, Version 0.2.0): Kamera, PDF, Farbmodus, zwei Seiten auf ein Blatt

Die neuen Funktionen in 0.2.0 brachten **32 neue Texte**, davon 3 Mehrzahl-Texte (`pdf_imported`,
`library_selected`, `combine_picked`). Dazu kommen 2 geänderte Texte:
- `privacy_data` nennt jetzt auch PDFs, Fotos aus der Kamera-App, PDF-Seiten als Bilder und „keine Kamera-Berechtigung“.
- `color_mode_hint` verspricht keine kleinere Datei mehr. Gemessen wurde „Dokument“ größer als „Farbe“, siehe Testbericht.

Der unbenutzte Text `crop_action` ist aus allen 10 Sprachen entfernt. Der Ablauf war wie bisher: erst eine
KI-Übersetzung, dann ein unabhängiges KI-Lektorat. Das Lektorat prüfte in zwei Durchgängen, zuerst alle neuen
Texte und danach die vier Texte zum Auswahlmodus „Zwei Seiten auf ein Blatt“.

**Geändert nach dem Lektorat:**

| Sprache | Text | Änderung | Grund |
|---|---|---|---|
| tr | PDF-Texte | „PDF\'de“ / „PDF\'den“ | richtige Endung nach „PDF“ (gesprochen „pe-de-fe“) |
| nl | `privacy_data` | „geen rechten voor de camera“ | Android nennt Berechtigungen „rechten“, wie in Runde 3 |
| nl | `pdf_imported` | „maakt nu deel uit van“ | natürlicher |
| de | `combining` | „Seiten werden auf ein Blatt gelegt …“ | gleiche Wortwahl wie die übrigen Texte |
| en | HEIC-Hinweis, `color_mode_color`, `color_mode_hint`, `pdf_imported` | u. a. „In color, like the photo“, „can no longer be selected“ | klarer, und der Hinweis nennt den Modus beim Namen |
| es, it, pt-BR, in | `color_mode_hint` | nennt den Modus „Dokument“ beim Namen | sonst unklar, welcher Modus gemeint ist |
| es, in, pl | HEIC-Hinweis | Wortlaut | genauer |
| pt-BR | `combine_failed` | „Tente novamente.“ | übliche Formulierung |
| in | `selection_end` | „Akhiri pemilihan“ | übliche Formulierung |
| pl | `pdf_imported` | „już“ ergänzt | „nicht mehr markierbar“ |
| **pt-BR** | `combine_picked` (one) | „escolhida“ → „escolhidas“ | **Fehler:** CLDR zählt in pt-BR auch 0 zu „one“. Der Titel beginnt bei 0 und hätte „0 de 2 páginas escolhida“ gezeigt |
| es | `combine_picked` (one) | „elegida“ → „elegidas“ | ein einzelnes Wort nach „páginas“ wirkt wie ein Tippfehler |
| pl | `combine_pick_confirm` | „Połącz …“ → „Umieść na jednym arkuszu“ | gleiches Verb wie die übrigen Texte zum Blatt |
| in | `combine_pick_start`, `combine_pick_hint`, `combine_pick_confirm` | „pada satu lembar“, „Tempatkan …“ | gleiche Wortwahl wie die übrigen Texte zum Blatt |

**Bewusst so gelassen:** tr „2 sayfadan %d tanesi seçildi“ (bei 0 etwas ungewohnt, aber richtig; „%d / 2“ würde
TalkBack als „bölü“, also „geteilt durch“, vorlesen). de „gewählt“ im Titel neben „ausgewählt“ in „Meine PDFs“ (kürzer
für die Titelzeile). Das Wort für „Blatt“ ist in jeder Sprache in allen vier Texten gleich: sheet, hoja, folha,
feuille, foglio, vel, arkusz, tek sayfada, lembar.

`check_strings.py` meldet danach in allen 10 Ordnern 0 Fehler (202 Texte, 11 Mehrzahl-Texte). **Nicht geprüft:** `LaengenTest`
zeigt die Seitenliste und die Limit-Seite nur im Anfangszustand. Ob die neuen Texte bei 200 % Schrift passen, prüft
er nicht eigens: den Farbmodus weiter unten auf der Limit-Seite, den Auswahlmodus „Zwei Seiten auf ein Blatt“ und
die Mehrfachauswahl in „Meine PDFs“. Die Knopfleiste im Auswahlmodus nutzt dieselbe Bauweise wie die übrigen Knopfleisten: Bei
Platzmangel stehen die Knöpfe untereinander. Das ist für diese Leiste nicht eigens getestet.

*Nachtrag Runde 5:* Der Farbmodus war doch geprüft. Die Limit-Seite ist eine scrollbare Spalte, deshalb stehen alle
ihre Texte im Baum, und `LaengenTest` prüft alle Texte im Baum, auch die unterhalb des sichtbaren Bereichs.
Auswahlmodus und Mehrfachauswahl prüft der Test seit Runde 5, siehe dort.

## Runde 5 (14.12.2026, Version 1.0.0): „Problem melden“

**24 neue Texte** für „Problem melden“: Hilfe-Bereich, Support-Bildschirm, E-Mail-Betreff und -Einleitung, Dialog
ohne Mail-App, Frage nach einem Absturz und ein neuer Absatz der Datenschutzerklärung (`privacy_support`).

`privacy_short` ist geändert. Die App „überträgt selbst nichts“, und ein Satz ist neu: Nur wenn man über „Problem
melden“ schreibt, schickt man mit der eigenen Mail-App eine E-Mail. Der Absatz `privacy_support` endet in allen
Sprachen mit dem sichtbaren Hinweis in eckigen Klammern **[recht]**.

Ablauf wie bisher: Ein KI-Durchgang übersetzte die 8 Sprachen. Ein getrennter KI-Durchgang lektorierte danach
unabhängig und änderte selbst nichts.

Geprüft wurden:

- die Bedeutung gegen das Deutsche, besonders in den Datenschutztexten;
- Grammatik und Anrede;
- gleiche Begriffe innerhalb jeder Datei („Mail-App“, „technische Angaben“, „Fehlerbericht“);
- dass der zitierte Titel „Problem melden“ genau dem Knopf entspricht;
- Platzhalter und Escaping.

**Geändert nach dem Lektorat:**

| Sprache | Text | Änderung | Grund |
|---|---|---|---|
| fr | `privacy_support` | „dès que vous le transmettez …“ statt „… l'avez transmis …“ | Zeitform: beide Verben nach „dès que“ im Präsens, wie im Deutschen |
| nl | `privacy_short` | „Alleen als je via “Probleem melden” schrijft …“ statt „… gebruikt …“ | „gebruikt“ klang, als ginge schon beim Öffnen eine E-Mail raus |

Davor hatte der Übersetzungsdurchgang selbst eine Zeitform in `crash_prompt_text` korrigiert (es „lo enviarás“, it
„lo invierai“).

**Bewusst so gelassen** (vom Lektorat geprüft):

- it „Assistenza“ als Überschrift für „Hilfe“, weil „Aiuto“ wie ein Hilferuf klingt;
- tr „Gönderme“ für „Nicht senden“;
- fr „infos techniques“ im Bildschirm neben „informations techniques“ in der Datenschutzerklärung. Die Kurzform
  steht schon in „Vie privée et infos“.

**Die Wörter je Sprache:**

| | Problem melden | Mail-App | Absturz | Anrede |
|---|---|---|---|---|
| es | Informar de un problema | app de correo | cierre inesperado | tú |
| fr | Signaler un problème | application e-mail | arrêt inattendu | vous |
| it | Segnala un problema | app di posta | arresto anomalo | tu |
| nl | Probleem melden | e-mailapp | crash | je |
| pl | Zgłoś problem | aplikacja pocztowa | awaria | Ty |
| pt-BR | Informar um problema | app de e-mail | falha | você |
| tr | Sorun bildir | e-posta uygulaması | çökme | siz |
| in | Laporkan masalah | aplikasi email | berhenti tiba-tiba | Anda |

Der E-Mail-Betreff beginnt in jeder Sprache mit „Sizeguard “. Darauf kann ein Mailfilter prüfen.

**Prüfungen:**

- `check_strings.py`: 0 Fehler in allen 10 Ordnern (226 Texte, 11 Mehrzahl-Texte).
- `LaengenTest` deckt jetzt 4 Bildschirme mehr ab:
  - Auswahlmodus der Seitenliste;
  - Mehrfachauswahl in „Meine PDFs“;
  - „Datenschutz & Info“ mit Hilfe-Bereich;
  - „Problem melden“.
- Der erste Lauf fand 42 Befunde, alle in der Mehrfachauswahl von „Meine PDFs“. Ursache war das Layout, nicht die
  Übersetzung, siehe Testbericht, Runde 7. Nach dem Umbau: 0 Befunde.
- Lange Titel wie „Informar de un problema“ stehen bei 200 % Schrift auf zwei Zeilen, aber vollständig.

## Nachtrag (14.12.2026): Vorgeschlagener Dateiname je Sprache

Der vorgeschlagene Dateiname war schon in allen 10 Sprachen übersetzt (`default_file_name`, z. B. „Documents“,
„Documentos“, „Dokumenty“, „Belgeler“, „Dokumen“). Trotzdem stand an zwei Stellen „Unterlagen“:

1. **In der App:** Ein Entwurf merkt sich seinen Namen. Wer auf Deutsch begann und danach die Sprache umstellte (die
   Sprache der App unter Android → Apps → Sizeguard → Sprache, oder die Systemsprache), behielt „Unterlagen.pdf“.
   Jetzt folgt ein Vorgabename der aktuellen Sprache. Ein selbst gewählter Name bleibt, wie er ist.
   „Neu beginnen“ nimmt immer den Vorschlag der aktuellen Sprache.
2. **Im `LaengenTest`:** Die Testdaten für „Meine PDFs“, Ergebnis, Aufteilen und das Limit-Formular hießen in allen
   Sprachen „Unterlagen“. Jetzt entstehen sie wie in der App aus `default_file_name` und `part_file_name`
   („Documents (partie 1 sur 2).pdf“, „Dokumen (Bagian 1 dari 2).pdf“ …).

Mit den echten Namen fand der Längentest 4 neue Befunde in fr und id: In „Meine PDFs“ war der Dateiname bei 200 %
Schrift auf 2 Zeilen begrenzt, sodass ausgerechnet „sur 2).pdf“ bzw. „dari 2).pdf“ wegfiel. Der Name steht jetzt
ganz da. Danach: 0 Befunde. Kein Text in `strings.xml` wurde geändert.

Dabei fiel auch auf: Das Release-Bundle wurde von Play bisher nach Sprachen aufgeteilt. Wer Sizeguard auf eine
andere Sprache als die des Handys stellt, hätte dann unvollständige Texte gesehen. Die Aufteilung ist jetzt aus,
alle 10 Sprachen kommen immer mit (Testbericht, Runde 8).

Ein Grenzfall bleibt: Wer „Unterlagen“ von Hand als eigenen Namen eintippt, bekommt nach einem Sprachwechsel
trotzdem den Vorschlag der neuen Sprache. Die App kann einen eingetippten Vorgabenamen nicht vom Vorschlag
unterscheiden.

## Was nicht geprüft ist

- Keine Prüfung auf einem echten Gerät und kein TalkBack mit echter Sprachausgabe in den übersetzten Sprachen. Die 200-%-Schrift prüft `LaengenTest` in Robolectric mit Androids echter Textbibliothek, aber ohne Herstellerschriften und ohne vergrößerte Anzeige.
- **[recht]** Keine rechtliche Prüfung des Datenschutztexts in irgendeiner Sprache, auch nicht auf Deutsch.
- Store-Texte: Für einen Teil der Sprachen gibt es Entwürfe für Titel und Kurzbeschreibung (siehe `STORE-TEXTE.md`), darunter Indonesisch. Für nl, pl und tr fehlen sie noch. Die lange Beschreibung gibt es nur auf Deutsch.
