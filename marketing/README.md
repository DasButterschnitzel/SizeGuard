# Marketing-Material

Quellen und Ergebnisse für Werbebilder und das Promo-Video.

- `brand/` – Logo (Vektor, nachgezeichnet nach der Vorlage in `docs/marketing/brand/logo_vorlage.jpg`), Farben, Schriften (`brand.json`).
- `screens/<sprache>/roh_*.png` – echte App-Bildschirme ohne Rahmen, erzeugt von `StoreScreenshotsTest` („Werbung - Rohbildschirm …“).
  Keine erfundenen Oberflächen: Werbung zeigt nur, was die App wirklich anzeigt.
- `ads/` – Werbebilder (HTML-Vorlagen → PNG per Playwright). Der App-Name kommt immer aus `brand/brand.json`.
- `promo/` – Promo-Video (Canvas-Film, Bild für Bild gerendert). Die Musik und die Geräusche sind im Code erzeugt,
  es gibt also keine fremden Tonaufnahmen. Shotlist: `promo/docs/shotlist.md`, Prüfrunden: `promo/docs/critique.md`.
- `video/` – fertige Promo-Videos, deutsche Fassung, je 20 s, 60 fps, H.264/AAC, −14 LUFS:
  - `Sizeguard-Promo-DE-9x16.mp4` (1080×1920) für Reels, Shorts und TikTok;
  - `Sizeguard-Promo-DE-16x9.mp4` (1920×1080) für YouTube und das Play-Store-Video;
  - dazu je ein Vorschaubild (`…-Poster.png`).

Nichts davon ist veröffentlicht oder hochgeladen.

Der Name „Sizeguard“ ist nur vorläufig geprüft. Ändert er sich, sind zwei Schritte nötig:
1. In `brand/brand.json` den Namen ändern und die Werbebilder neu rendern (`node ads/render.cjs de` und `en`).
2. Im Video `BRAND.name` in `promo/film.js` ändern und neu rendern (Abschnitt „Video neu rendern“ unten).

## Video neu rendern

Das Video wird mit dem Skill „motion-reel“ gerendert. `$S` ist dessen Ordner. Aufruf aus `marketing/`:

```
node $S/scripts/render.mjs --film promo --format 9x16 --video-only
node $S/scripts/render.mjs --film promo --format 16x9 --video-only
node $S/scripts/sfx.mjs promo && node $S/scripts/mix.mjs promo
node $S/scripts/render.mjs --film promo --format 9x16 --poster && node $S/scripts/render.mjs --film promo --format 16x9 --poster
```

Die Ergebnisse landen in `out/promo/` (nicht im Repo) und werden dann nach `video/` kopiert.
