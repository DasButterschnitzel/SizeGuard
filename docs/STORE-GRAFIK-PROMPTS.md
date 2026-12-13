# Store-Grafiken mit Nano Banana – Prompts

Stand: 13.12.2026. Für Google Play fehlen noch **App-Symbol (512 × 512)** und
**Funktionsgrafik (1024 × 500)**. Die Screenshots gibt es schon als echte App-Renderings
(`docs/bilder/store_*.png`). Sie sollten **nicht** per KI nachgebaut werden: Bildmodelle
verfälschen Bedienoberflächen und Zahlen.

Die Prompts sind auf Englisch geschrieben, die deutsche Schrift steht wörtlich in
Anführungszeichen. So empfiehlt es Googles Prompt-Leitfaden für Text in anderen Sprachen.
Eigenheiten der Version „Nano Banana 3“ (Seitenverhältnisse, Wasserzeichen, Auflösung) konnte
ich nicht verifizieren. Die Prompts folgen den allgemeinen Nano-Banana-Regeln und sind deshalb
nicht an eine Version gebunden. **[prüfen]**

## Vorgaben von Google Play (Help Center, Stand der Recherche)

| Grafik | Format | Wichtig |
|---|---|---|
| App-Symbol | 512 × 512 px, 32-Bit-PNG mit Alpha, höchstens 1024 KB | Volles Quadrat abgeben. Google Play setzt Rundung und Schatten selbst **[prüfen]**. Keine Ranking-, Preis- oder Kategorie-Abzeichen. Soll eine höher aufgelöste Fassung des Launcher-Symbols sein. |
| Funktionsgrafik | 1024 × 500 px, JPEG oder 24-Bit-PNG **ohne Alpha** | Keine feinen Details. Wichtiges nicht an den Rand (kann beschnitten oder überlagert werden). Kein reines Weiß, Schwarz oder Dunkelgrau als Fläche (verschwimmt mit dem Play-Hintergrund). |

Quellen: [Vorschau-Assets hinzufügen](https://support.google.com/googleplay/android-developer/answer/9866151),
[Grafik-Assets](https://support.google.com/googleplay/android-developer/answer/1078870).

## Eigene Regeln für alle Motive

Sie folgen aus dem Bauauftrag und der Store-Richtlinie:

- **Keine echten Dokumente:** keine Ausweise, Pässe, Bewerbungen, Zeugnisse und keine lesbaren
  Namen, IBANs oder Adressen. Papier nur mit abstrakten Linien.
- **Keine fremden Marken:** keine Behörden- oder Portal-Logos (kein Bundesadler, keine
  Portalnamen) und keine fremden App-Oberflächen.
- **Keine Versprechen, die die App nicht hält:** nur „offline“, „ohne Konto“ und „unter 2, 5
  oder 10 MB“ (die App prüft die fertige Datei und lehnt ab, statt zu überschreiten). Kein
  „Nr. 1“, kein „kostenlos“, keine Sterne, kein „garantiert angenommen“. Ob ein Portal die
  Datei annimmt, entscheidet das Portal.
- **Farben der App:**
  - Akzentblau `#1D5BBF`;
  - helles Blau `#DCE6FA`;
  - Linienblau `#8FAEE0`;
  - Erfolgsgrün `#1E8E3E`;
  - Papierweiß `#FFFFFF`;
  - Schrift dunkel `#15181D`.

---

## 1. App-Symbol (512 × 512)

Das heutige Launcher-Symbol (`app/src/main/res/drawable/ic_launcher_foreground.xml`) zeigt auf
Akzentblau ein weißes Blatt mit Eselsohr, drei hellblaue Textzeilen und unten rechts einen
grünen Kreis mit weißem Haken. **Variante A** setzt genau dieses Symbol hochwertig um. Damit
passen Store-Symbol und Launcher-Symbol zusammen, ohne dass sich an der App etwas ändert.

### Variante A – das bestehende Symbol, ausgearbeitet (empfohlen)

```text
Create a square app icon, 1:1, for an Android app that turns several phone photos into one PDF
that fits under an upload size limit.

Composition: a single sheet of white paper, slightly taller than wide, centered, with a folded
dog-ear corner at the top right (the fold in light blue #BFD3F2). On the sheet, three horizontal
rounded text lines in soft blue #8FAEE0 (the third line shorter). Overlapping the lower right
corner of the sheet: a solid green circle #1E8E3E with a bold white check mark.

Background: flat solid blue #1D5BBF filling the entire square edge to edge.

Style: clean, modern flat vector illustration, Material Design 3 look, very subtle soft depth on
the sheet only (no hard shadows), crisp edges, geometric shapes, high contrast, instantly
readable at 48 pixels. Keep all elements inside the central 70 percent of the square.

Do not add: rounded corners or a mask on the outer square, drop shadow around the icon, borders,
text, letters, numbers, the word PDF, logos, gradients on the background, photos, people,
3D render look.
```

### Variante B – viele Fotos werden zu einem Blatt

```text
Create a square app icon, 1:1, flat vector style, Material Design 3.

Composition: on the left, three small tilted photo cards fanned out (white frames with a tiny
abstract document inside), flowing into one larger clean white paper sheet on the right with a
folded corner. A small solid green circle #1E8E3E with a white check mark sits on the lower right
corner of the sheet. The movement reads clearly from left (many) to right (one).

Background: flat solid blue #1D5BBF, full bleed to all four edges. Accent colors only: white,
light blue #DCE6FA, soft blue #8FAEE0, green #1E8E3E.

Readable at 48 pixels: few, large shapes, generous spacing, everything inside the central
70 percent.

Do not add: text, letters, numbers, logos, rounded outer corners, outer drop shadow, borders,
gradients, people, real documents, ID cards.
```

### Variante C – das Blatt passt durch die Öffnung

```text
Create a square app icon, 1:1, flat vector style, Material Design 3.

Composition: a white paper sheet with a folded corner gliding into a wide rounded slot / doorway
shape drawn in light blue #DCE6FA, fitting perfectly with a small even gap on both sides, as if
it was sized exactly to fit. A small green circle #1E8E3E with a white check mark next to the
slot signals "fits".

Background: flat solid blue #1D5BBF, edge to edge. Simple, bold, geometric, readable at 48 pixels,
all elements inside the central 70 percent.

Do not add: text, letters, numbers, logos, arrows with labels, rounded outer corners, outer
drop shadow, borders, people, real documents.
```

**Nach dem Erzeugen:**

1. Auf 512 × 512 px bringen und prüfen, ob die Datei höchstens 1024 KB groß ist:
   `magick icon.png -resize 512x512 -strip PNG32:icon-512.png`.
2. Verkleinert prüfen (48 px und 96 px): Sind Haken und Blatt noch klar zu erkennen?
3. Für **B oder C** muss das Launcher-Symbol der App nachgezogen werden. Nano Banana liefert
   Pixel; das adaptive Symbol der App ist ein Vektor. Also nachzeichnen (z. B. in Figma) und
   `ic_launcher_foreground.xml` sowie `ic_launcher_monochrome.xml` ersetzen.
   Store-Symbol und Symbol auf dem Startbildschirm sollen gleich aussehen.

---

## 2. Funktionsgrafik (1024 × 500)

Das Format ist ungefähr 2 : 1. Am besten im breitesten verfügbaren Seitenverhältnis erzeugen
(21:9, sonst 16:9) und danach mittig auf 1024 × 500 zuschneiden. Deshalb alles Wichtige in die
Mitte legen.

### Variante A – mit Schrift (Schrift prüfen!)

```text
Create a wide promotional banner, 21:9, for a German Android app called "Passt ins Portal".

Left half: the headline in large bold white sans-serif letters, German language, exactly:
"Fotos rein. PDF passt."
Below it, smaller, in light blue #DCE6FA, exactly:
"Unter 2, 5 oder 10 MB · offline · ohne Konto"
Left-aligned text block, vertically centered, with generous margin to the left edge.

Right half: a fan of four phone photos of plain paper documents (only abstract grey lines and
small table blocks, nothing readable), slightly tilted, flowing via a soft curved motion trail
into one clean white PDF page standing upright. On the PDF page a green pill badge #1E8E3E with
white text, exactly: "4,6 MB · unter 5 MB". A small white check mark circle next to it.

Background: rich solid blue #1D5BBF with a very subtle lighter radial glow behind the PDF page.
Style: clean flat illustration with light depth, Material Design 3, crisp, high contrast,
no fine details. Keep all text and the PDF page inside the central 80 percent of the width and
the central 80 percent of the height.

Do not add: any other text, logos, government emblems, website or portal names, people, hands,
real ID cards, passports, CVs, readable names or numbers on the documents, star ratings,
price tags, "free", "#1", pure white or black background.
```

**Prüfen:** Umlaute, Leerzeichen um den Mittelpunkt, Komma in „4,6 MB“. Wenn die Schrift
fehlerhaft ist: Variante B nehmen und die Schrift selbst setzen.

### Variante B – ohne Schrift (Schrift selbst setzen)

```text
Create a wide banner illustration, 21:9, with NO text at all.

Right 55 percent: a fan of four phone photos of plain paper documents (abstract lines only),
slightly tilted, flowing via a soft curved motion trail into one clean upright white PDF page with
a folded corner. A green circle #1E8E3E with a white check mark on the page's lower right corner.

Left 45 percent: calm, empty area of the same blue for a headline to be added later.

Background: solid blue #1D5BBF with a subtle lighter glow behind the page. Flat illustration with
light depth, Material Design 3, crisp shapes, no fine details, everything important within the
central 80 percent of the height.

Do not add: text, letters, numbers, logos, emblems, people, hands, real documents, ID cards,
borders, pure white or black areas.
```

Schrift danach in Figma, Canva oder Adobe Express setzen:

- Überschrift „Fotos rein. PDF passt.“, fett, weiß, ca. 64 px hoch bei 1024 px Breite;
- Unterzeile „Unter 2, 5 oder 10 MB · offline · ohne Konto“, `#DCE6FA`, ca. 28 px.

### Variante C – Handy mit leerem Bildschirm (echten Screenshot einsetzen)

```text
Create a wide banner, 21:9, with NO text.

Center-right: a modern Android phone, front view, slightly rotated (about 8 degrees), with a
completely plain flat light-grey screen (#F8F9FB) — the screen must be empty, no interface, no
icons — so a real screenshot can be placed on it later. Behind the phone, three paper photo cards
drift in from the left and a single white PDF page with a green check badge #1E8E3E peeks out
from behind the phone on the right.

Background: solid blue #1D5BBF with a soft lighter glow. Flat, clean, Material Design 3 look,
no fine details, all important elements inside the central 80 percent.

Do not add: text, logos, brand names, real phone brand marks, people, hands, real documents.
```

Danach `docs/bilder/store_1_ergebnis.png` (nur den App-Ausschnitt) perspektivisch auf den
leeren Bildschirm setzen.

**Zuschnitt und Format (ohne Alpha):**
`magick banner.png -resize 1024x500^ -gravity center -extent 1024x500 -alpha off feature-1024x500.png`.

---

## 3. Was nach dem Erzeugen zu prüfen ist

- [ ] **Wasserzeichen:** Hat das Bild ein sichtbares Wasserzeichen des Generators? Store-Grafiken
  ohne sichtbares Wasserzeichen verwenden. Unsichtbare Kennzeichnungen wie SynthID bleiben
  erhalten. **[prüfen]**
- [ ] **Nutzungsrechte:** Dürfen die erzeugten Bilder für eine kommerzielle App genutzt werden?
  Das regeln die Bedingungen deines Nano-Banana-Zugangs. **[recht]**
- [ ] **Fremde Inhalte:** keine erkennbaren fremden Marken, Logos, Gesichter oder Dokumente.
- [ ] **Text:** jede Schrift buchstabengenau mit dem Prompt vergleichen.
- [ ] **Kleine Größen:** Symbol in 48 px, Funktionsgrafik in 50 % Größe ansehen.
- [ ] **Format:**
  - Symbol: 512 × 512 PNG mit Alpha, höchstens 1024 KB.
  - Funktionsgrafik: 1024 × 500, ohne Alpha.
- [ ] **Neues Symbol (B oder C):** Launcher-Symbol in der App angepasst und APK neu gebaut.

Quellen zum Prompten:

- [Nano Banana Prompt-Leitfaden (Google DeepMind)](https://deepmind.google/models/nano-banana/prompt-guide/);
- [7 Tipps für Nano Banana Pro (Google)](https://blog.google/products/gemini/prompting-tips-nano-banana-pro/);
- [Prompting-Leitfaden (Google Cloud)](https://cloud.google.com/blog/products/ai-machine-learning/ultimate-prompting-guide-for-nano-banana).
