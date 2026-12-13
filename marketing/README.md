# Marketing-Material

Quellen und Ergebnisse für Werbebilder und das Promo-Video.

- `brand/` – Logo (Vektor, nachgezeichnet nach der Vorlage in `docs/marketing/brand/logo_vorlage.jpg`), Farben, Schriften (`brand.json`).
- `screens/<sprache>/roh_*.png` – echte App-Bildschirme ohne Rahmen, erzeugt von `StoreScreenshotsTest` („Werbung - Rohbildschirm …“).
  Keine erfundenen Oberflächen: Werbung zeigt nur, was die App wirklich anzeigt.
- `ads/` – Werbebilder (HTML-Vorlagen → PNG per Playwright). Der App-Name kommt immer aus `brand/brand.json`.
- `promo/` – Promo-Video (Canvas-Film, Bild für Bild gerendert).

Der App-Name ist ein Arbeitstitel. Nach der Namensentscheidung `brand.json` ändern und alles neu rendern.
