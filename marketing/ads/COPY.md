# Copy-Deck: Launch-Kampagne

Creative Direction und Text, Deutsch und Englisch. Stand 13.12.2026.

Quellen, aus denen jeder Satz hier belegt ist:

- `marketing/screens/de/roh_*.png` und `marketing/screens/en/roh_*.png`: je 7 echte App-Bildschirme (deutsche bzw.
  englische Oberfläche, gleiche Musterdaten);
- `docs/STORE-TEXTE.md`: freigegebene Formulierungen und Verbotsliste;
- `docs/GROESSENLOGIK.md`, `docs/TESTBERICHT.md`, `docs/DATENSCHUTZ-TECHNIK.md`;
- `app/src/main/res/values/strings.xml`: echter App-Text, z. B. die Absage „Datei ist zu groß“.

## Platzhalter: Name und Preis nie fest einbauen

| Im Deck | In der HTML-Vorlage | Heute (aus `brand/brand.json`) |
|---|---|---|
| `{name}` | `<span data-brand="name"></span>` | Sizeguard (Markenprüfung vorläufig; Arbeitstitel war „Passt ins Portal“) |
| `{price}` | `<span data-brand="price"></span>` | 2,99 € / $2.99 |

Ändert sich Name oder Preis, wird `brand.json` geändert und alles neu gerendert. Keine Werbezeile in diesem
Deck enthält den Namen oder den Preis wörtlich. Sie stehen nur in den Belegen und Hinweisen.

---

## 1. Die Big Idea: „Die Zahl vor dem Upload“

**DE:** Jeder kennt den Moment am Upload-Feld: „Datei zu groß.“ Dann wird geraten. Noch mal verkleinern,
noch mal hochladen, und am Ende ist das Kleingedruckte Matsch. {name} beendet das Raten. Die App misst die
fertige PDF Byte für Byte und zeigt dir die Zahl, bevor du überhaupt ins Portal gehst:
**4,7 MB · unter 5 MB · 7 Seiten**, mit grünem Haken. Wenn deine Seiten nicht lesbar unter das Limit passen,
sagt sie dir das ehrlich, statt dir Pixelbrei zu geben.

**EN:** Everyone knows the moment at the upload field: “File too large.” Then the guessing starts. Shrink it
again, upload it again, and in the end the small print is mush. {name} ends the guessing. The app measures the
finished PDF byte by byte and shows you the number before you go anywhere near the portal:
**4.7 MB · under 5 MB · 7 pages**, with a green check. If your pages can't fit under the limit and stay
readable, it tells you so honestly instead of handing you a blurry mess.

**Warum genau diese Idee:**

- **Wahr:** Die Messung ist der Kern des Produkts. Laut GROESSENLOGIK §3 entscheidet allein die gemessene
  Dateilänge.
- **Spezifisch:** Eine gewöhnliche Scan-App hat keine Zahl mit grünem Haken und keine Lesbarkeitsuntergrenze.
- **Sichtbar:** Der grüne Haken steht im Logo und auf dem echten Ergebnis-Bildschirm. Das ist das
  Kampagnenzeichen, und wir müssen es nicht erfinden.
- **Gegen Stress:** Gewissheit ersetzt Raten.

Die Gewissheit betrifft **Größe und Lesbarkeit, nie die Annahme durch ein Portal.**

### Tagline

- **DE:** Gemessen, bevor du hochlädst.
- **EN:** Measured before you upload.

Das Schlüsselwort der Kampagne ist **gemessen / measured**. Es taucht in Tagline, Botschaft 2 und Videozeile 5 auf.

---

## 2. Ton und Regeln für alle Motive

- **Ton:** ruhig, klar, warm, präzise. Wir sprechen Leute an, die gerade gestresst sind. Kein Alarm, keine
  Ausrufezeichen, keine Anglizismen-Show. Deutsch in der Du-Form, wie in der App. „Die PDF“ ist feminin, wie in
  der App.
- **Zahlen sind die Helden.** Die gemessene Zahl ist das größte Element auf dem Motiv, gesetzt in
  Inter Display Bold. Sie steht immer zusammen mit „unter X MB“.
- **Zahlenformat:**
  - DE: 4,7 MB · 4.731.531 Bytes;
  - EN: 4.7 MB · 4,731,531 bytes.
- **Keine erfundenen Zahlen.** Jede Zahl in einer Headline muss auf einem echten Screen stehen (4,7 / 5 / 7 /
  4.731.531 / 2, 5, 10 MB) oder im Testbericht.
- **Grüner Haken** nur neben einem gemessenen Ergebnis. Nie neben „Portal“, „angenommen“, „akzeptiert“,
  „erledigt“.
- **Problem-Szenen nur mit Typografie.** Keine nachgebaute Portal- oder Behörden-Oberfläche, keine Logos, keine
  Namen, kein fremdes Fehler-Popup. „Datei zu groß“ steht als Satz da, nicht als gefälschter Screenshot.
- **Screens:** zuschneiden, skalieren, rahmen, maskieren und kippen ist erlaubt. Neu zeichnen, retuschieren oder
  Werte ändern ist verboten.
- **Logo:** nur skalieren und platzieren. Auf hellem Grund `logo_transparent.svg`, auf eigenem Grund `logo.svg`.
- **Schriften:** nur Inter Display (Headlines) und Inter (Sublines, Kleingedrucktes).

### Pflicht-Kleingedrucktes

Auf jedem Motiv, das einen Screen oder die Zahl zeigt:

- **DE:** Beispielansicht mit Musterdokumenten. Die App prüft Größe und Seitenzahl der fertigen PDF. Ob ein
  Portal die Datei annimmt, entscheidet das Portal.
- **EN:** Example screen with sample documents. The app checks the size and page count of the finished PDF.
  Whether a portal accepts the file is up to the portal.

Beleg: `strings.xml` → `about_no_guarantee` und `result_disclaimer`.

### Abbinder

- **DE:** {name} · Für Android · Einmal {price}
- **EN:** {name} · For Android · {price}, once

Das Google-Play-Badge nur nach den offiziellen Badge-Richtlinien verwenden, sonst „Für Android“ als Text.

---

## 3. Botschaften (8 Hauptbotschaften + 1 Reserve)

### M1 · beweis

| | Headline | Subline |
|---|---|---|
| DE | **7 Fotos. 1 PDF. 4,7 MB.** | Unter 5 MB – gemessen in der fertigen Datei. |
| EN | **7 photos. 1 PDF. 4.7 MB.** | Under 5 MB – measured in the finished file. |

- **Beleg:**
  - `roh_ergebnis.png`: „4,7 MB · unter 5 MB · 7 Seiten“ mit grünem Haken (EN: „4.7 MB · under 5 MB · 7 pages“);
  - STORE-TEXTE, Motiv 1 (gleiche Aussage, freigegeben).
- **Einsatz:** Hero-Motiv, Feature-Grafik, erstes Store- und Social-Motiv.
- **Achtung:** 4,7 MB ist der echte Messwert für die 7 Testfotos (Musterdokumente). Eigene PDFs werden je nach
  Fotos anders groß. Darum bleibt das Kleingedruckte „Beispielansicht mit Musterdokumenten“ Pflicht.

### M2 · gemessen (Kern der Big Idea)

| | Headline | Subline |
|---|---|---|
| DE | **Gemessen, nicht geschätzt.** | Die App misst die fertige PDF Byte für Byte – und bleibt mit Sicherheitsabstand unter deinem Limit. |
| EN | **Measured, not guessed.** | The app measures the finished PDF byte by byte – and stays under your limit with a safety margin. |

- **Beleg:**
  - `roh_ergebnis.png`: Zeile „Genau 4.731.531 Bytes“ (EN: „Exactly 4,731,531 bytes“);
  - STORE-TEXTE, „WARUM DIE GRÖSSE STIMMT“;
  - GROESSENLOGIK §2–3: Puffer 2 %, 1 MB = 1.000.000 Bytes, Entscheidung nach `File.length()`.
- **Einsatz:** Typo-Motiv. Die Byte-Zeile wird als Ausschnitt des echten Screens riesig gezeigt.

### M3 · limit

| | Headline | Subline |
|---|---|---|
| DE | **„Datei zu groß“? Nenn dein Limit.** | 2, 5 oder 10 MB – oder dein eigener Wert. Die fertige PDF bleibt darunter. |
| EN | **“File too large”? Set your limit.** | 2, 5 or 10 MB – or your own value. The finished PDF stays under it. |

- **Beleg:**
  - `roh_limit.png`: 2 / 5 / 10 MB, „Eigenes Limit“, Hinweis „Die Grenze steht meist direkt beim Upload-Feld
    des Portals.“;
  - GROESSENLOGIK §4: eigenes Limit 0,1–100 MB;
  - GROESSENLOGIK §3 und §6: Einen grünen Haken und eine fertige PDF gibt es nur, wenn die Datei darunter liegt.
- **Einsatz:** Problem/Lösung-Motiv, Story-Format.

### M4 · lesbar

| | Headline | Subline |
|---|---|---|
| DE | **So klein wie nötig. So lesbar wie möglich.** | Erst wird stärker komprimiert, dann die Auflösung gesenkt – nur so weit wie nötig. |
| EN | **As small as it must be. As clear as it can be.** | Compression first, then resolution – only as far as needed. |

- **Beleg:**
  - STORE-TEXTE, „WARUM DIE GRÖSSE STIMMT“ (letzter Satz);
  - GROESSENLOGIK §5–6: Qualitätsleiter. Der Planer nimmt die beste Stufe, die passt, und verbessert danach
    einzelne Seiten, solange das Ziel hält;
  - `roh_erstellen.png`: „Größe wird angepasst: Seite 6 von 7 …“.
- **Achtung:** Nie „ohne Qualitätsverlust“ sagen. „So lesbar wie möglich“ heißt: die bestmögliche Stufe innerhalb
  des Limits.

### M5 · ehrlich

| | Headline | Subline |
|---|---|---|
| DE | **Lieber ehrlich als unleserlich.** | Passt es nicht lesbar unter dein Limit, sagt die App dir das – mit einem Vorschlag statt Pixelbrei. |
| EN | **Honest beats unreadable.** | If it can't stay readable under your limit, the app says so – with a suggestion, not a blurry mess. |

- **Beleg:**
  - STORE-TEXTE, Überschrift „LIEBER EHRLICH ALS UNLESERLICH“ (freigegeben);
  - `strings.xml` → `too_large_no_lower`: „Die App macht die Bilder absichtlich nicht noch kleiner, damit die
    Schrift lesbar bleibt.“;
  - GROESSENLOGIK §5–6: Untergrenze 2000 px / Q50. Die Absage nennt die kleinstmögliche Größe, ein höheres Limit
    und einen Vorschlag zum Aufteilen;
  - TESTBERICHT 3a: 10 Seiten → 1 MB ergibt „zu groß“ mit dem Vorschlag „2 MB oder Seiten 1–6 + 7–10“.
- **Achtung:** Für diese Absage gibt es **keinen echten Screen** in `screens/de/`. Das Motiv ist also nur Text.
  Keine „zu groß“-Oberfläche nachbauen.

### M6 · sortieren

| | Headline | Subline |
|---|---|---|
| DE | **Sortiert, wie du willst.** | Seiten ziehen, drehen, entfernen – nichts wird abgeschnitten. |
| EN | **In the order you want.** | Drag, rotate or remove pages – nothing gets cropped. |

- **Beleg:**
  - `roh_ziehen.png`: Seite 2 mitten im Ziehen;
  - `roh_seiten.png`: Hoch- und Querformat, Pfeile, Drehen, Löschen;
  - STORE-TEXTE, Schritt 2: „Nichts wird abgeschnitten oder verzerrt“;
  - GROESSENLOGIK §8: eingepasst, ohne Zuschnitt.

### M7 · privat

| | Headline | Subline |
|---|---|---|
| DE | **Alles passiert auf deinem Handy.** | Keine Internet-Berechtigung. Kein Konto. Keine Werbung. |
| EN | **Everything happens on your phone.** | No internet permission. No account. No ads. |

- **Beleg:**
  - `roh_start.png`: „Alles bleibt auf diesem Gerät. Die App hat keinen Internetzugriff.“;
  - `roh_erstellen.png`: „Die Fotos werden nur auf diesem Gerät verarbeitet.“;
  - DATENSCHUTZ-TECHNIK §1: INTERNET-Berechtigung entfernt, Test bricht ab, falls sie auftaucht;
  - STORE-TEXTE, PRIVAT.
- **Warum „passiert“ und nicht „bleibt“:** Wenn du die PDF teilst oder hochlädst, verlässt sie das Handy, weil
  du es so willst. „Passiert“ beschreibt die Verarbeitung und stimmt immer.

### M8 · preis

| | Headline | Subline |
|---|---|---|
| DE | **Einmal {price}. Fertig.** | Kein Abo, keine In-App-Käufe, keine Werbung. |
| EN | **{price}, once. That's it.** | No subscription, no in-app purchases, no ads. |

- **Beleg:**
  - `brand.json` → `price`;
  - STORE-TEXTE, Preisangabe: einmalig 2,99 € / US$ 2.99;
  - STORE-TEXTE, PRIVAT: „Kein Konto, keine Werbung, kein Abo, keine In-App-Käufe.“
- „Fertig.“ greift das „PDF ist fertig“ vom Ergebnis-Screen auf.
- **Achtung:** Der Preis kommt immer aus `data-brand="price"`. Dass der EU-Preis brutto inklusive MwSt. ist, ist
  noch **[prüfen]**.

### R1 · meine_pdfs (Reserve, für Story- und Karussell-Formate)

| | Headline | Subline |
|---|---|---|
| DE | **Nochmal hochladen? Ein Tipp.** | Fertige PDFs bleiben in „Meine PDFs“ – nur auf deinem Handy, bis du sie löschst. |
| EN | **Need to upload it again? One tap.** | Finished PDFs stay in “My PDFs” – only on your phone, until you delete them. |

- **Beleg:**
  - `roh_meine_pdfs.png`: „unter 5 MB geprüft“, Teilen;
  - STORE-TEXTE, MEINE PDFS: „teilst du sie mit einem Tipp erneut“.
- **Achtung:** Die Werte im Screen sind Beispielwerte (STORE-TEXTE, Offenlegung Motiv 4). Der englische Name
  „My PDFs“ ist vorläufig, bis es englische App-Texte gibt.

---

## 4. Promo-Video (20 s): Bildschirmzeilen

Pro Zeile höchstens 5 Wörter. Das Zeichen „·“ zählt nicht als Wort.

| # | Zeit | Beat | Bild (nur echte Screens oder Typografie) | DE | EN |
|---|---|---|---|---|---|
| 1 | 0,0–2,4 s | Problem | nur Typografie auf `ink`, keine Portal-Oberfläche | Datei zu groß. Upload abgelehnt. | File too large. Upload rejected. |
| 2 | 2,4–4,8 s | Setup | `roh_limit.png`, 5 MB ausgewählt, Fußzeile „7 Seiten · höchstens 5 MB“ | Sieben Fotos. Limit: 5 MB. | Seven photos. Limit: 5 MB. |
| 3 | 4,8–7,2 s | Lösung | `roh_ziehen.png` → `roh_erstellen.png` („Größe wird angepasst“) | Eine PDF. Sortiert. Lesbar. | One PDF. Sorted. Readable. |
| 4 | 7,2–10,0 s | Beweis | `roh_ergebnis.png`, Zoom auf Haken und Ergebniszeile | 4,7 MB · unter 5 MB | 4.7 MB · under 5 MB |
| 5 | 10,0–12,6 s | Beweis | `roh_ergebnis.png`, Ausschnitt „Genau 4.731.531 Bytes“ | 7 Seiten. Gemessen, nicht geschätzt. | 7 pages. Measured, not guessed. |
| 6 | 12,6–15,0 s | Vertrauen | `roh_start.png`, Ausschnitt mit dem Datenschutz-Satz | Offline. Kein Konto. Keine Werbung. | Offline. No account. No ads. |
| 7 | 15,0–17,2 s | Vertrauen | `roh_erstellen.png` („nur auf diesem Gerät“) oder Kopf von `roh_meine_pdfs.png` | Alles passiert auf deinem Handy. | Everything happens on your phone. |
| 8 | 17,2–20,0 s | Abschluss | `logo.svg` groß, darunter `{name}` und die Tagline, Kleingedrucktes | Einmal {price}. Kein Abo. | {price}, once. No subscription. |

- **Zeilen 4 und 5** bilden zusammen die echte Ergebniszeile „4,7 MB · unter 5 MB · 7 Seiten“. Sie ist aufgeteilt,
  damit keine Zeile mehr als 5 Wörter hat.
- **Abschluss:** Der Name erscheint als Logo-Lockup (`data-brand="name"`), nicht als Bildschirmzeile.
- **Ersatzzeile für eine 25-s-Fassung**, nach Zeile 5:
  - DE: „Zu knapp? Sie sagt's ehrlich.“
  - EN: „Too tight? It tells you.“
- **Rhythmus:** Zeile 1 ist hart und kalt (ink). Ab Zeile 3 hellt das Bild in Brand-Blau auf. Zeile 4 ist der
  Höhepunkt: Der grüne Haken poppt, die Zahl zählt hoch auf 4,7. Zeile 8 endet mit dem Haken aus dem Logo, so
  wird der Kreis geschlossen.
- **Video-Kleingedrucktes** in den letzten 3 s: der Pflichttext aus Abschnitt 2.

---

## 5. Verworfene Aussagen (und warum)

| Aussage (DE / EN) | Warum verworfen |
|---|---|
| „Garantiert angenommen“, „passt in jedes Portal“, „für alle Portale“, „behördentauglich“ / “guaranteed accepted”, “works with every portal” | Steht auf der Verbotsliste (STORE-TEXTE). Ob ein Portal die Datei annimmt, hängt von seinen eigenen Vorgaben ab. |
| Namen oder Logos von Portalen, Ämtern, Jobbörsen oder Hochschulportalen | Verboten (STORE-TEXTE). Auch keine nachgebauten Portal-Oberflächen. |
| „Ohne Qualitätsverlust“, „verlustfrei“, „Originalqualität“ / “no quality loss”, “lossless” | Verboten. Komprimierung verändert Bilder, die App schützt nur die Lesbarkeit. |
| „Immer gestochen scharf“, „garantiert lesbar“ / “always crystal clear” | Die Lesbarkeit hängt auch vom Foto ab. Die Untergrenze ist nur an Musterdokumenten geprüft (TESTBERICHT §4). Ein unscharfes Foto bleibt unscharf. |
| „Scan-App“, „scannen“, „Kantenerkennung“, „Fotografieren in der App“ | Die App importiert vorhandene Fotos über die Fotoauswahl oder „Teilen“. Eine Kamerafunktion oder Scanner gibt es nicht. |
| „Texterkennung/OCR“, „durchsuchbare PDF“, „Unterschrift“, „Passwortschutz“ | Gibt es nicht (STORE-TEXTE, „GUT ZU WISSEN“). |
| „HEIC“, „alle Bildformate“ / “any image format” | Getestet sind nur JPEG und PNG. |
| „In Sekunden“, „blitzschnell“ / “in seconds” | Auf Handys sind keine Zeiten gemessen worden. Die Zeiten im Testbericht stammen vom Build-Rechner. |
| „Die kleinste PDF“, „bessere Kompression als …“, „Testsieger“ | Es gibt keinen Vergleichstest und keine Auszeichnung. Vergleichende Werbung wäre ohne Beleg riskant. |
| „Nutzt dein Limit exakt aus“, „genau 5 MB“ | Falsch. Die App zielt mit 2 % Puffer unter das Limit (GROESSENLOGIK §2). |
| „Passt immer unter dein Limit“ | Falsch. Ist die Lesbarkeit in Gefahr, sagt die App ab (M5). |
| „Teilt große PDFs automatisch auf“ | Falsch. Die App teilt nie selbst auf, sie schlägt nur vor (GROESSENLOGIK §6). |
| „Deine Daten verlassen nie dein Handy“ | Zu absolut. Teilt man die PDF, geht sie dorthin, wohin man sie schickt. Freigegeben sind „Alles passiert auf deinem Handy“ und „keine Internet-Berechtigung“. |
| „DSGVO-konform“, „100 % sicher“, „zertifizierter Datenschutz“ | Keine Rechtsprüfung. DATENSCHUTZ-TECHNIK ist ausdrücklich ein Entwurf und keine Rechtsberatung. |
| „Entfernt GPS und Metadaten“ als Headline | Nur in Robolectric geprüft, auf echten Geräten nicht (DATENSCHUTZ-TECHNIK §2). Entwurfskopien behalten Metadaten im privaten Speicher. Im Store-Text bleibt die freigegebene Form „landen nicht in der PDF“, in der Werbung nicht als Headline. |
| „Kostenlos“, „gratis testen“, „Lifetime-Updates“ | Die App kostet einmal {price}. Es gibt keine Testversion, Updates sind nicht zugesagt. |
| „Nie wieder Ärger mit dem Amt“, „deine Bewerbung kommt durch“ | Zusage über ein Ergebnis, das die App nicht beeinflusst. |
| „Für jedes Android-Handy“, „auch fürs iPhone“ | Nicht belegt bzw. falsch, die App gibt es nur für Android. |
| „Deine PDF: 4,7 MB“ als allgemeine Zusage | 4,7 MB gilt nur für die 7 Testfotos. Eigene PDFs werden je nach Fotos anders groß. |
| „Millionen Nutzer“, Sternebewertungen, Testimonials | Es gibt noch keine. Erfundene Stimmen und KI-Personen sind verboten. |

---

## 6. Offene Punkte für Produkt und Team

1. **Erledigt: Messwert statt Beispielwert.** `StoreScreenshotsTest` zeigt jetzt den echten Export der 7 Testfotos:
   4,7 MB (4.731.531 Bytes). Deck, Vorlagen (`landscape.js`, `social.js`), Store-Motive und Video nutzen diesen Wert.
   Die Zahlen stehen weiterhin an zwei Stellen (`src/landscape/_shared/landscape.js`, `src/social/_shared/social.js`);
   ändert sich der Screen, beide anpassen.
2. **Erledigt: Englische Motive mit englischer Oberfläche.** `WerbeRohbildschirmeEnTest` erzeugt `screens/en/`
   (englische App-Texte, englische Dateinamen wie „Lease documents.pdf“; die Musterdokumente auf den Fotos bleiben
   deutsch). `render.cjs` setzt die Bildschirme der Sprache automatisch ein, Landschafts-Anzeige B gibt es jetzt auch
   auf Englisch (eigener Ausschnitt, weil die Datenschutzzeile dort einzeilig ist). Die englischen App-Texte sind
   **nur KI-lektoriert**, siehe `docs/UEBERSETZUNG.md`.
3. **Kein echter „zu groß“-Screen.**
   - M5 und die Ersatzzeile im Video sind darum nur Text.
   - Wenn wir die Absage zeigen wollen: in `StoreScreenshotsTest` einen „Werbung - Rohbildschirm zu groß“
     ergänzen.
4. **Name.**
   - Gewählt ist **Sizeguard** (`brand/brand.json`), siehe `docs/STRATEGIE-INTERNATIONAL.md`. Die Markenprüfung ist
     **vorläufig**; Ausweichname Slimpage. Die Vorlagen ziehen den Namen automatisch.
   - „Passt ins Portal.“ bleibt der deutsche Claim (Video-Endkarte, deutsche Kurzbeschreibung). Er kann als
     Versprechen gelesen werden, dass die Datei angenommen wird. Darum nie mit „garantiert“, „immer“ oder „jedes“
     kombinieren.
5. **Preis.** EU-Bruttopreis inklusive MwSt. ist **[prüfen]** (STORE-TEXTE).
