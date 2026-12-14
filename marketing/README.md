# Marketing-Material

Quellen und Ergebnisse für Werbebilder und das Promo-Video.

- `brand/` – Logo (Vektor, nachgezeichnet nach der Vorlage in `docs/marketing/brand/logo_vorlage.jpg`), Farben, Schriften (`brand.json`).
- `screens/<sprache>/roh_*.png` – echte App-Bildschirme ohne Rahmen, erzeugt von `StoreScreenshotsTest` („Werbung - Rohbildschirm …“).
  Keine erfundenen Oberflächen: Werbung zeigt nur, was die App wirklich anzeigt.
- `ads/` – Werbebilder (HTML-Vorlagen → PNG per Playwright). Der App-Name kommt immer aus `brand/brand.json`.
- `store/` – **Feature-Grafik für Google Play** (1024 × 500, 24-Bit-PNG), DE und EN. Gerendert aus
  `ads/src/landscape/feature-graphic-a.html`; die Bildmitte bleibt frei für den Startknopf des Videos.
- `promo/` – Promo-Video (Canvas-Film, Bild für Bild gerendert). Die Musik und die Geräusche sind im Code erzeugt,
  es gibt also keine fremden Tonaufnahmen. Shotlist: `promo/docs/shotlist.md`, Prüfrunden: `promo/docs/critique.md`.
- `promo-store/` – **Store-Marketing-Video** (eine Fassung für alle Sprachen, 35,5 s).
  - Es zeigt die App in Benutzung: Ein Fingerpunkt tippt und zieht auf echten Bildschirmen (Fotos hinzufügen,
    Sortieren, Zuschneiden, Limit, Erstellen, Ergebnis).
  - Danach kommen eine echte PDF-Seite unter der Lupe, „zu groß“ mit Aufteilen, fünf Anwendungsfälle und sechs Vorteile.
  - Die kurzen Zeilen sind Englisch, weil Englisch die Standardsprache des Store-Eintrags ist. Einen Preis zeigt das
    Video nicht.
  - Die Bildschirme liegen in `promo-store/assets/screens/` und sind echte Compose-Bildschirme aus
    `WerbeRohbildschirmeEnTest`. „Zu groß“, „aufgeteilt“ und die PDF-Seite stammen aus echten Exporten im Test.
  - Musik und Geräusche sind dieselben Artlist-Aufnahmen wie in `promo-intl`.
  - Shotlist: `promo-store/docs/shotlist.md`. Prüfrunden: `promo-store/docs/critique.md`.
- `promo-intl/` – **kurze Store-Fassung** (22 s, eine für alle Sprachen). Es enthält keine Sätze, nur
  Zahlen, Einheiten, Symbole, nummerierte Schritte, Piktogramme und den Markennamen. Die App-Bildschirme zeigen die
  englische Oberfläche, weil Englisch die Standardsprache des Store-Eintrags ist. Das Video zeigt keinen Preis.
  Musik und Geräusche sind fertige Aufnahmen aus dem Artlist-Katalog (siehe „Musik und Klang im Store-Video“ unten).
  Shotlist: `promo-intl/docs/shotlist.md`, Prüfrunden: `promo-intl/docs/critique.md`.
- `video/` – fertige Videos, 60 fps, H.264/AAC, −14 LUFS:
  - `Sizeguard-Store-Video-16x9.mp4` (1920×1080, 35,5 s) – **das Video für den Play-Store-Eintrag**, für alle
    Sprachen. Mit Artlist-Musik, liegt im Repository;
  - `Sizeguard-Store-Video-INTL-16x9.mp4` (1920×1080, 22 s) – kurze Fassung ohne Sätze, für alle
    Sprachen. Mit Artlist-Musik, liegt im Repository;
  - `Sizeguard-Promo-DE-9x16.mp4` (1080×1920, 20 s), deutsche Fassung für Reels, Shorts und TikTok;
  - `Sizeguard-Promo-DE-16x9.mp4` (1920×1080, 20 s), deutsche Fassung für YouTube-Werbung (mit Preis und deutschem Claim);
  - dazu je ein Vorschaubild (`…-Poster.png`).

Nichts davon ist veröffentlicht oder hochgeladen.

Der Name „Sizeguard“ ist nur vorläufig geprüft. Ändert er sich, sind zwei Schritte nötig:
1. In `brand/brand.json` den Namen ändern und die Werbebilder neu rendern (`node ads/render.cjs de` und `en`).
2. In den Videos `BRAND.name` in `promo/film.js`, `promo-intl/film.js` und `promo-store/film.js` ändern und neu rendern (Abschnitt „Video neu rendern“ unten).

## Video neu rendern

Das Video wird mit dem Skill „motion-reel“ gerendert. `$S` ist dessen Ordner. Aufruf aus `marketing/`:

```
node $S/scripts/render.mjs --film promo --format 9x16 --video-only
node $S/scripts/render.mjs --film promo --format 16x9 --video-only
node $S/scripts/sfx.mjs promo && node $S/scripts/mix.mjs promo
node $S/scripts/render.mjs --film promo --format 9x16 --poster && node $S/scripts/render.mjs --film promo --format 16x9 --poster
```

Store-Video (international, nur 16:9). Vorher die Artlist-Dateien aus der Tabelle unten nach
`promo-intl/audio/artlist/` laden (Dateinamen wie in der Tabelle):

```
MOTION_REEL_SKILL=$S uv run promo-intl/audio/edit.py      # Song-Schnitt -> audio/music.wav, beats.json
node $S/scripts/render.mjs --film promo-intl --format 16x9 --video-only
node $S/scripts/render.mjs --film promo-intl --hits       # Klangpunkte aus film.js -> out/promo-intl/hits.json
uv run promo-intl/audio/sfx_artlist.py                    # Artlist-Geräusche -> audio/sfx.wav
node $S/scripts/mix.mjs promo-intl
node $S/scripts/render.mjs --film promo-intl --poster 20.6
```

Store-Marketing-Video (`promo-store`, nur 16:9). Es nutzt dieselben Artlist-Dateien wie `promo-intl`. Der Ordner
wird verknüpft, nicht kopiert:

```
ln -s ../../promo-intl/audio/artlist promo-store/audio/artlist
MOTION_REEL_SKILL=$S uv run promo-store/audio/edit.py     # Song-Schnitt (74 Beats) -> audio/music.wav, beats.json
node $S/scripts/render.mjs --film promo-store --format 16x9 --video-only
node $S/scripts/render.mjs --film promo-store --hits
uv run promo-store/audio/sfx_artlist.py
node $S/scripts/mix.mjs promo-store
node $S/scripts/render.mjs --film promo-store --poster 34
```

Neue Rohbildschirme für `promo-store` (aus dem Wurzelordner des Repositorys):

```
./gradlew --offline -q :app:testDebugUnitTest --tests 'de.passtinsportal.app.WerbeRohbildschirmeEnTest'
```

Die Bildschirme landen in `app/build/reports/screenshots/en/`.

Die Ergebnisse landen in `out/promo/`, `out/promo-intl/` bzw. `out/promo-store/` (nicht im Repo). Danach werden
sie nach `video/` kopiert:
- `out/promo-store/final.mp4` → `video/Sizeguard-Store-Video-16x9.mp4`
- `out/promo-intl/final.mp4` → `video/Sizeguard-Store-Video-INTL-16x9.mp4`

## Musik und Klang im Store-Video

Alle Aufnahmen stammen aus dem Artlist-Katalog und sind fertige Werke. Nichts davon ist generiert.

Die fertigen Store-Videos mit dieser Musik liegen auf Wunsch der Inhaberin bzw. des Inhabers im öffentlichen
Repository.

Die Rohdateien und alle daraus erzeugten Tonspuren liegen dagegen **nicht** im Repository: `audio/artlist/`,
`audio/music.wav`, `sfx.wav` und `mix.wav`. Ein öffentliches Repository würde die Einzelaufnahmen an alle
weitergeben, und Stock-Lizenzen erlauben das für Rohdateien in der Regel nicht.

Die genauen Artlist-Bedingungen sind ungeprüft, siehe unten.

| Datei in `promo-intl/audio/artlist/` (von `promo-store` mitgenutzt) | Titel | Urheber |
|---|---|---|
| `fresh_start.wav` | Fresh Start (Song, 125 BPM) | epshy |
| `sfx_downer.wav` | Deep Impact – Impactful Downer | Artlist Original |
| `sfx_pop.wav` | Clear UI – Simple Modern Pop | Ni Sound |
| `sfx_click.wav` | Clear UI – Simple Modern Click | Ni Sound |
| `sfx_err.wav` | Modern UI – Buzzy Botton | Ni Sound |
| `sfx_chime.wav` | Modern UI – Classic Positive Chime | Ni Sound |
| `sfx_confirm.wav` | Bright UI – Select Confirmation | SoundCrib |
| `sfx_achieve.wav` | Bright UI – Chimes Achievement 01 | SoundCrib |
| `sfx_stamp.wav` | Office Stationary – Rubber Stamp Stamping | Bjorn Lynne |
| `sfx_paper.wav` | Crumples – Sliding Off Stack Thick Piece of Paper | SpillAudio |
| `sfx_wh_fabric.wav` | Petite Transitions – Fabric Whoosh Swift | Cinemear |
| `sfx_wh_swipe.wav` | Prime Transitions – Airy Whoosh Fast Swipe Low Pitch | Selkor Studio |
| `sfx_wh_graphical.wav` | Graphical Essence – Fast Whoosh | DeanKR |
| `sfx_wh_elastic.wav` | Whooshes and Transitions – Whoosh Fast Elastic | Adam Pietruszko |

Lizenz **[prüfen]**: Es muss geprüft werden, ob das Artlist-Abo, über das die Dateien geladen wurden, die
Veröffentlichung auf YouTube und die Verwendung als Store-Video für eine verkaufte App abdeckt. Vor dem Upload sollte
der Kanal bei Artlist freigegeben werden (Kanal-Freigabe gegen Content-ID-Ansprüche).
