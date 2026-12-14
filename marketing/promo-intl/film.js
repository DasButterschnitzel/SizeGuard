// Sizeguard – Store-Video, internationale Fassung (eine Fassung für alle Sprachen, 16:9).
// Ohne Sätze: nur Zahlen, Einheiten, Symbole, nummerierte Schritte, Piktogramme, der Markenname und die englische
// App-Oberfläche (Englisch ist die Standardsprache des Store-Eintrags). Kein Preis (Play zeigt ihn je Land selbst).
// Reine Funktion der Zeit: window.seek(t) malt Bild t (lib/motion.js). Zeit in Beats (u) auf dem gemessenen Raster
// (beats.json: Artlist-Song „Fresh Start“ von epshy, 125 BPM, 1 Beat = 0,48 s; Schnitt in audio/edit.py). Nur echte
// App-Bildschirme (assets/screens, englische Oberfläche) und echte Messwerte aus dem Exporttest (15.6 MB -> 4.7 MB).
// Plan: docs/shotlist.md.
import * as M from './lib/motion.js';

const { W, H, E, prog, lerp, clamp, springU, springKeys, SPRING, wobble, bump, font, layout, text, fill, rrect, shake, mix } = M;

// ---------------------------------------------------------------- Marke und Inhalt (eine Stelle zum Anpassen)
const BRAND = { name: 'Sizeguard' };
const C = { blue: '#1C5BBC', blueDeep: '#123F86', white: '#FFFFFF', pale: '#DCE4F6', green: '#23933F', bezel: '#101318', paper: '#F8F9FB' };
const DISPLAY = 'Display', UI = 'UI';
// Zeilen aus Bausteinen: Text (Ziffern/Symbole), { icon }, { badge: Schritt }, { pill }. beat = eigener Einsatz-Beat.
const PHOTOS = { icon: 'photos' };
const T = {
  pill: '5 MB',
  photos: [['7', '×', PHOTOS]],
  inS: [[{ badge: 1 }, PHOTOS]],
  sort: [[{ badge: 2 }, { icon: 'reorder' }, { icon: 'rotate', beat: 13.9 }]],
  limit: [[{ badge: 3 }, { pill: '5 MB' }]],
  create: [[{ badge: 4 }, { icon: 'pdf' }]],
  fits: [[{ icon: 'check' }]],
  local: [[{ icon: 'phoneLock' }]],
  chips: ['wifi', 'cloud', 'person', 'ad'],   // kein Internet, keine Cloud, kein Konto, keine Werbung (alle durchgestrichen)
};
const fmtMB = (v) => `${(Math.floor(v * 10 + 1e-6) / 10).toFixed(1)} MB`;   // abgerundet wie in der App, Punkt wie in der englischen Oberfläche
const MB_IN = 15.6, MB_OUT = 4.7, MB_MAX = 16, MB_LIMIT = 5;
const MARK = 56;   // Schriftgröße der 5-MB-Marke am Balken

// ---------------------------------------------------------------- Klänge: [beat, label, sfx, opts]
const HITS = [
  // Fertige Artlist-Klänge (audio/sfx_artlist.py), keine Synthese. Musik: Artlist, epshy – Fresh Start (audio/edit.py).
  // Beat 0–8 = Aufbau des Songs, 8 = Drop (Handy), 40 = Schlussakzent des Songs (Endkarte).
  [0, 'Hook: Upload-Fenster', 'al:downer', { gain: 0.5 }],
  [0.5, 'Pfeil hoch', 'al:pop', { semi: -1.5 }],
  [1, '≤', 'al:pop', { semi: 2.5 }],
  [1.5, '5-MB-Pille', 'al:pop', { semi: 5.5 }],
  [3.75, 'Karten steigen', 'al:wh_fabric'],
  [6.5, 'über der Grenze', 'al:err', { gain: 0.5 }],
  [7.5, 'Karten ins Handy (Auftakt zum Drop)', 'al:wh_graphical', { gain: 1.6 }],
  [8, 'Drop: Handy', null],
  [9, '„7 pages“ hebt sich', 'al:paper', { gain: 1.6 }],
  [12, 'Bildschirm Sortieren', 'al:click', { gain: 1.4 }],
  [12.4, 'Seite angehoben', 'al:paper', { gain: 1.8 }],
  [14, 'Drehen', 'al:confirm', { gain: 1.4 }],
  [15.45, 'Seite legt sich zurück', 'al:click', { semi: -7, gain: 1.4 }],
  [16, 'Schieben: Limit', 'al:wh_swipe', { pan: 0.3 }],
  [17.6, 'Optionen heben sich', 'al:paper', { gain: 1.4, semi: 2 }],
  [18, 'Ring 5 MB', 'al:confirm', { gain: 1.6 }],
  [22, 'Schieben: Erstellen', 'al:wh_swipe', { pan: 0.3 }],
  [24, 'Ergebnis-Stempel', 'al:stamp+al:downer', { gain: 0.8 }],
  [26, 'Balken schrumpft', 'al:wh_fabric', { semi: -3, gain: 1.4 }],
  [28, 'unter der Grenze', 'al:chime', { semi: 3 }],
  [32, 'Schieben: Meine PDFs', 'al:wh_swipe', { pan: 0.3 }],
  [33, 'Merkmal 1', 'al:pop', { semi: -1.5, gain: 1.8 }],
  [34, 'Merkmal 2', 'al:pop', { semi: 0.5, gain: 1.8 }],
  [35, 'Merkmal 3', 'al:pop', { semi: 2.5, gain: 1.8 }],
  [36, 'Merkmal 4', 'al:pop', { semi: 5.5, gain: 1.8 }],
  [40, 'Endkarte (Schlussakzent des Songs)', 'al:wh_elastic', { gain: 1.1 }],
  [41, 'Haken', 'al:achieve', { gain: 0.27 }],
];

// ---------------------------------------------------------------- Layout (nur 16:9)
const L = {
  hx: 110, hTop: 140, hSize: 150, gap: 0.3, panOut: 1150,
  hook: { cy: 470, icon: 170, sym: 250, pill: 196, gap: 40 },
  phoneCx: 1440, phoneH: 1160, phoneKeys: [[0, 80]],
  cards: { cx: 1350, cy: 560, h: 400, dx: 92 }, cardsHook: { cx: 1450, cy: 830, h: 250, dx: 84 },
  meter: { x: 110, y: 560, w: 800, num: 112 },
  meter2: { x: 140, y: 752, w: 760, num: 96 },
  lift: { x: 110, w: 820 }, liftY: { pages: 420, ziehen: 400, limit: 360, result: 380 },
  chips: { x: 110, y: 470, d: 190, gap: 40 },
  end: { lx: 590, ly: 540, lw: 660, tx: 1020, ty: 470, maxW: 860, row: 150 },
};

// Bildschirm-Koordinaten (Pixel in den 1080×2340-Bildschirmen; englische Fassung liegt deckungsgleich)
const SCR = { w: 1080, h: 2340 };
const THUMBS = [[82, 482, 292, 412], [82, 1112, 292, 206], [82, 1538, 292, 410]];
const CROPS = {
  pages: { img: 'seiten', r: [36, 40, 400, 112] },               // „7 pages“ (Kopfzeile der Seitenliste)
  ziehen: { img: 'ziehen', r: [40, 1006, 1000, 508] },         // angehobene „Page 2"
  limit: { img: 'limit', r: [36, 372, 610, 470] },              // Optionen 2 / 5 / 10 MB
  result: { img: 'ergebnis', r: [44, 208, 880, 214] },          // Haken + „4.7 MB · under 5 MB · 7 pages"
};
const RINGS = { limit: [60, 552, 260, 96], turn: [736, 1364, 76, 76] };

// Bildschirmfolge im Handy: [beat, bild, übergang]
const SCREENS = [[7, 'seiten', 'cut'], [12, 'ziehen', 'cut'], [16, 'limit', 'push'], [22, 'erstellen', 'push'], [24, 'ergebnis', 'push'], [32, 'meine', 'push']];
const LEAD = 0.25;                // Schiebe-Übergänge starten so viele Beats vor dem Schlag
const ZOOM_CREATE = [540, 960];   // Bildschirmpunkt, auf den die Kamera in Szene 6 fährt (Fortschrittskarte)

// ---------------------------------------------------------------- Bausteine
function shadow(ctx, blur, dy, a = 0.28) { ctx.shadowColor = `rgba(8,20,48,${a})`; ctx.shadowBlur = blur; ctx.shadowOffsetY = dy; }
function noShadow(ctx) { ctx.shadowColor = 'transparent'; ctx.shadowBlur = 0; ctx.shadowOffsetY = 0; }
function line(ctx, pts) { ctx.beginPath(); pts.forEach(([x, y], i) => (i ? ctx.lineTo(x, y) : ctx.moveTo(x, y))); ctx.stroke(); }
function pen(ctx, color, lw) { ctx.strokeStyle = color; ctx.lineWidth = lw; ctx.lineCap = 'round'; ctx.lineJoin = 'round'; }
// Pfeilspitze (Winkel) an der Spitze (x, y), Richtung a
function head(ctx, x, y, a, len) { line(ctx, [[x - len * Math.cos(a - 0.7), y - len * Math.sin(a - 0.7)], [x, y], [x - len * Math.cos(a + 0.7), y - len * Math.sin(a + 0.7)]]); }

// Steigt von unten in seine Maske (Richtung + Gewicht statt Einblenden). Ursprung danach: linke Grundlinie.
function rise(ctx, k, x, base, w, size, paint, ext = 1.1) {
  if (k <= 0) return;
  ctx.save();
  ctx.beginPath(); ctx.rect(x - 40, base - size * ext - 24, w + 80, size * (ext + 0.42) + 24); ctx.clip();
  ctx.translate(x, base + (1 - k) * size * (ext + 0.1));
  ctx.rotate((1 - Math.min(1, k)) * 0.12);
  paint(ctx);
  ctx.restore();
}

// Pille: weiß, blaue Schrift. (cx, cy) Mitte, size = Schriftgröße.
function pill(ctx, str, cx, cy, size, k = 1) {
  if (k <= 0) return;
  const pf = font(size, 800, DISPLAY);
  const pw = pillWidth(ctx, str, size), ph = size * 1.12;
  ctx.save();
  ctx.translate(cx, cy); ctx.scale(k, k);
  rrect(ctx, -pw / 2, -ph / 2, pw, ph, ph / 2); ctx.fillStyle = C.white; ctx.fill();
  text(ctx, str, 0, size * 0.36, pf, C.blue, 'center', -0.02 * size);
  ctx.restore();
}
function pillWidth(ctx, str, size) { return layout(ctx, str, font(size, 800, DISPLAY), -0.02 * size).width + size * 0.56; }

function check(ctx, x, y, r) {
  ctx.beginPath(); ctx.arc(x, y, r, 0, M.TAU); ctx.fillStyle = C.green; ctx.fill();
  pen(ctx, C.white, r * 0.3);
  line(ctx, [[x - r * 0.45, y + r * 0.02], [x - r * 0.1, y + r * 0.36], [x + r * 0.48, y - r * 0.3]]);
}
function cross(ctx, x, y, r) {
  ctx.beginPath(); ctx.arc(x, y, r, 0, M.TAU); ctx.fillStyle = C.white; ctx.fill();
  pen(ctx, C.blue, r * 0.28);
  const a = r * 0.36;
  line(ctx, [[x - a, y - a], [x + a, y + a]]); line(ctx, [[x + a, y - a], [x - a, y + a]]);
}

// ---------------------------------------------------------------- Piktogramme (weiß, Ursprung linke Grundlinie, Höhe ≈ 0,9 × size)
const ICON_W = { photos: 1.08, reorder: 0.8, rotate: 0.84, pdf: 0.72, check: 0.92, phoneLock: 0.56 };
function icon(ctx, name, s) {
  const lw = s * 0.08;
  pen(ctx, C.white, lw);
  if (name === 'photos') {                              // zwei Fotos, vorne mit Berg und Sonne
    rrect(ctx, s * 0.26, -s * 0.86, s * 0.78, s * 0.58, s * 0.08); ctx.stroke();
    rrect(ctx, lw / 2, -s * 0.66, s * 0.82, s * 0.62, s * 0.08); ctx.fillStyle = C.white; ctx.fill();
    ctx.fillStyle = C.blue;
    ctx.beginPath(); ctx.moveTo(s * 0.1, -s * 0.12); ctx.lineTo(s * 0.32, -s * 0.4); ctx.lineTo(s * 0.48, -s * 0.24);
    ctx.lineTo(s * 0.58, -s * 0.34); ctx.lineTo(s * 0.74, -s * 0.12); ctx.closePath(); ctx.fill();
    ctx.beginPath(); ctx.arc(s * 0.62, -s * 0.5, s * 0.07, 0, M.TAU); ctx.fill();
  } else if (name === 'reorder') {                      // ⇅
    line(ctx, [[s * 0.2, -s * 0.02], [s * 0.2, -s * 0.8]]); head(ctx, s * 0.2, -s * 0.8, -Math.PI / 2, s * 0.26);
    line(ctx, [[s * 0.58, -s * 0.8], [s * 0.58, -s * 0.02]]); head(ctx, s * 0.58, -s * 0.02, Math.PI / 2, s * 0.26);
  } else if (name === 'rotate') {                       // ↻ wie das Drehen-Symbol der App
    const cx = s * 0.42, cy = -s * 0.4, r = s * 0.32, a0 = -Math.PI / 2 + 0.55, a1 = -Math.PI / 2 - 0.25 + M.TAU;
    ctx.beginPath(); ctx.arc(cx, cy, r, a0, a1); ctx.stroke();
    const ex = cx + r * Math.cos(a1), ey = cy + r * Math.sin(a1);
    head(ctx, ex, ey, a1 + Math.PI / 2, s * 0.24);
  } else if (name === 'pdf') {                          // Blatt mit Eselsohr und „PDF“
    const w = s * 0.68, h = s * 0.9, f = s * 0.2, t = -s * 0.86;
    ctx.fillStyle = C.white;
    ctx.beginPath(); ctx.moveTo(0, t); ctx.lineTo(w - f, t); ctx.lineTo(w, t + f); ctx.lineTo(w, t + h); ctx.lineTo(0, t + h); ctx.closePath(); ctx.fill();
    ctx.fillStyle = C.pale; ctx.beginPath(); ctx.moveTo(w - f, t); ctx.lineTo(w - f, t + f); ctx.lineTo(w, t + f); ctx.closePath(); ctx.fill();
    pen(ctx, C.pale, s * 0.045);
    line(ctx, [[s * 0.12, t + s * 0.2], [w - f - s * 0.08, t + s * 0.2]]); line(ctx, [[s * 0.12, t + s * 0.33], [w - s * 0.12, t + s * 0.33]]);
    text(ctx, 'PDF', w / 2, t + s * 0.66, font(s * 0.25, 800, DISPLAY), C.blue, 'center');
  } else if (name === 'check') {
    check(ctx, s * 0.46, -s * 0.38, s * 0.46);
  } else if (name === 'phoneLock') {                    // Handy mit Schloss: bleibt auf dem Gerät
    rrect(ctx, lw / 2, -s * 0.92, s * 0.5, s * 0.96, s * 0.09); ctx.stroke();
    const cx = s * 0.25 + lw / 2, cy = -s * 0.36;
    ctx.fillStyle = C.white; rrect(ctx, cx - s * 0.13, cy - s * 0.04, s * 0.26, s * 0.2, s * 0.03); ctx.fill();
    pen(ctx, C.white, s * 0.05);
    ctx.beginPath(); ctx.arc(cx, cy - s * 0.04, s * 0.08, Math.PI, 0); ctx.stroke();
  }
}

// Upload-Fenster („Portal“): Browserfenster mit Ablage, der Pfeil steigt hinein (ka 0..1). Box 1,5 s × 1,1 s.
function portal(ctx, s, ka) {
  const lw = s * 0.095, w = s * 1.5, top = -s * 1.1, bar = top + s * 0.26;
  pen(ctx, C.white, lw);
  rrect(ctx, 0, top, w, s * 1.1, s * 0.13); ctx.stroke();
  line(ctx, [[0, bar], [w, bar]]);
  ctx.fillStyle = C.white;
  for (let i = 0; i < 3; i++) { ctx.beginPath(); ctx.arc(s * 0.17 + i * s * 0.14, top + s * 0.13, s * 0.042, 0, M.TAU); ctx.fill(); }
  const cx = w / 2;
  line(ctx, [[cx - s * 0.3, top + s * 0.7], [cx - s * 0.3, top + s * 0.9], [cx + s * 0.3, top + s * 0.9], [cx + s * 0.3, top + s * 0.7]]);
  if (ka > 0) {
    ctx.save();
    ctx.beginPath(); ctx.rect(lw, bar + lw / 2, w - 2 * lw, -top - s * 0.26 - lw); ctx.clip();
    const dy = (1 - ka) * s * 0.9;
    line(ctx, [[cx, top + s * 0.78 + dy], [cx, top + s * 0.4 + dy]]);
    head(ctx, cx, top + s * 0.4 + dy, -Math.PI / 2, s * 0.22);
    ctx.restore();
  }
}

// Durchgestrichenes Merkmal im weißen Kreis (d = Durchmesser)
function chipIcon(ctx, name, cx, cy, d) {
  ctx.fillStyle = C.blue;
  pen(ctx, C.blue, d * 0.055);
  if (name === 'wifi') {
    const by = cy + d * 0.2;
    for (const r of [0.13, 0.24, 0.35]) { ctx.beginPath(); ctx.arc(cx, by, d * r, -Math.PI * 0.75, -Math.PI * 0.25); ctx.stroke(); }
    ctx.beginPath(); ctx.arc(cx, by, d * 0.045, 0, M.TAU); ctx.fill();
  } else if (name === 'cloud') {
    ctx.beginPath();
    ctx.arc(cx - d * 0.13, cy + d * 0.04, d * 0.12, 0, M.TAU); ctx.arc(cx + d * 0.03, cy - d * 0.05, d * 0.16, 0, M.TAU); ctx.fill();
    ctx.beginPath(); ctx.arc(cx + d * 0.17, cy + d * 0.06, d * 0.1, 0, M.TAU); ctx.fill();
    rrect(ctx, cx - d * 0.13, cy + d * 0.02, d * 0.3, d * 0.14, d * 0.02); ctx.fill();
  } else if (name === 'person') {
    ctx.beginPath(); ctx.arc(cx, cy - d * 0.11, d * 0.11, 0, M.TAU); ctx.fill();
    ctx.beginPath(); ctx.ellipse(cx, cy + d * 0.25, d * 0.22, d * 0.2, 0, Math.PI, 0); ctx.closePath(); ctx.fill();
  } else if (name === 'ad') {
    rrect(ctx, cx - d * 0.3, cy - d * 0.19, d * 0.6, d * 0.38, d * 0.07); ctx.lineWidth = d * 0.045; ctx.stroke();
    text(ctx, 'AD', cx, cy + d * 0.105, font(d * 0.3, 800, DISPLAY), C.blue, 'center', 0.04 * d);
  }
  const a = d * 0.29;
  pen(ctx, C.white, d * 0.13); line(ctx, [[cx - a, cy - a], [cx + a, cy + a]]);
  pen(ctx, C.blue, d * 0.06); line(ctx, [[cx - a, cy - a], [cx + a, cy + a]]);
}
function chip(ctx, name, cx, cy, d, k) {
  if (k <= 0) return;
  const s = Math.min(k, 1.1);
  ctx.save();
  ctx.translate(cx, cy); ctx.scale(s, s); ctx.rotate((1 - Math.min(1, k)) * -0.4); ctx.translate(-cx, -cy);
  shadow(ctx, 24, 10, 0.25);
  ctx.beginPath(); ctx.arc(cx, cy, d / 2, 0, M.TAU); ctx.fillStyle = C.white; ctx.fill();
  noShadow(ctx);
  chipIcon(ctx, name, cx, cy, d);
  ctx.restore();
}

// ---------------------------------------------------------------- Zeilen aus Bausteinen
function tokW(ctx, tk, size) {
  if (typeof tk === 'string') return layout(ctx, tk, font(size, 800, DISPLAY), -0.02 * size).width;
  if (tk.badge) return size * 0.92;
  if (tk.pill) return pillWidth(ctx, tk.pill, size * 0.8);
  return size * ICON_W[tk.icon];
}
function paintTok(ctx, tk, size) {
  if (typeof tk === 'string') { text(ctx, tk, 0, 0, font(size, 800, DISPLAY), C.white, 'left', -0.02 * size); return; }
  const w = tokW(ctx, tk, size);
  if (tk.badge) {
    ctx.beginPath(); ctx.arc(w / 2, -size * 0.37, w / 2, 0, M.TAU); ctx.fillStyle = C.white; ctx.fill();
    text(ctx, String(tk.badge), w / 2, -size * 0.37 + size * 0.23, font(size * 0.64, 800, DISPLAY), C.blue, 'center');
  } else if (tk.pill) pill(ctx, tk.pill, w / 2, -size * 0.37, size * 0.8);
  else icon(ctx, tk.icon, size);
}
function rowWidth(ctx, ln, size) { return ln.reduce((a, tk, i) => a + tokW(ctx, tk, size) + (i ? size * L.gap : 0), 0); }

// Überschrift mit Schwenk-Wechsel: raus nach links oder oben (Bewegung, kein Ausblenden).
function headline(ctx, u, uIn, uOut, lines, opts = {}) {
  if (u < uIn - 0.2 || u > uOut + 0.7) return;
  const size = opts.size || L.hSize, lh = size * 1.1, top = opts.top || L.hTop;
  const out = E.inCubic(prog(u, uOut, uOut + (opts.outLen ?? 0.6)));
  ctx.save();
  ctx.beginPath(); ctx.rect(0, top - 80, 1060, lines.length * lh + 160); ctx.clip();
  if (opts.exit === 'up') ctx.translate(0, -out * (lines.length * lh + 260));
  else ctx.translate(-out * L.panOut, 0);
  lines.forEach((ln, i) => {
    const base = top + size * 0.82 + i * lh;
    let x = L.hx;
    ln.forEach((tk, j) => {
      const w = tokW(ctx, tk, size);
      const u0 = (typeof tk === 'object' && tk.beat != null) ? tk.beat : uIn + i * 0.25 + j * (opts.step ?? 0.12);
      rise(ctx, springU(u, u0, SPRING.bouncy), x, base, w, size, (c) => paintTok(c, tk, size));
      x += w + size * L.gap;
    });
  });
  ctx.restore();
}

// ---------------------------------------------------------------- Hook: [Upload-Fenster] ≤ [5 MB]
function hookLayout(ctx) {
  const { cy, icon: is, sym, pill: ps, gap } = L.hook;
  const iconX = L.hx, iconW = is * 1.5, iconBase = cy + is * 0.55;
  const symX = iconX + iconW + gap, symW = layout(ctx, '≤', font(sym, 800, DISPLAY)).width;
  const pw = pillWidth(ctx, T.pill, ps);
  const pillAt = { cx: symX + symW + gap + pw / 2, cy, w: pw, u0: 1.5 };
  return { iconX, iconW, iconBase, symX, symW, pillAt };
}

function hookScene(ctx, u) {
  const H0 = hookLayout(ctx);
  if (u > 4.6) return H0.pillAt;
  const { cy, icon: is, sym, pill: ps } = L.hook;
  const out = E.inCubic(prog(u, 3.5, 4.1));
  ctx.save();
  ctx.translate(-out * L.panOut, 0);
  const ka = springU(u, 0.42, SPRING.bouncy);
  rise(ctx, springU(u, -0.3, SPRING.bouncy), H0.iconX, H0.iconBase, H0.iconW, is, (c) => portal(c, is, ka));
  const symBase = cy + sym * 0.3;
  rise(ctx, springU(u, 0.95, SPRING.bouncy), H0.symX, symBase, H0.symW, sym, (c) => text(c, '≤', 0, 0, font(sym, 800, DISPLAY), C.white), 0.9);
  ctx.restore();
  if (u < 3.6) {
    const k = springU(u, H0.pillAt.u0, SPRING.bouncy);
    const sq = 1 + 0.08 * wobble(u - H0.pillAt.u0 - 0.3, 2.6, 6);
    pill(ctx, T.pill, H0.pillAt.cx, H0.pillAt.cy, ps * sq, Math.min(k, 1.12));
  }
  return H0.pillAt;
}

// Handy mit echtem Bildschirm. Liefert die Abbildung Bildschirm-Pixel -> Bildpunkte.
function phone(ctx, cx, top, h, zoom, paint, anchor = null) {
  const bz = h * 0.013, w = (h - 2 * bz) * (SCR.w / SCR.h) + 2 * bz;
  const x = cx - w / 2;
  const s0 = (w - 2 * bz) / SCR.w;
  const [ax, ay] = anchor ? [x + bz + anchor[0] * s0, top + bz + anchor[1] * s0] : [cx, top + h / 2];
  ctx.save();
  ctx.translate(ax, ay); ctx.scale(zoom, zoom); ctx.translate(-ax, -ay);
  shadow(ctx, 70, 34, 0.38);
  rrect(ctx, x, top, w, h, h * 0.055); ctx.fillStyle = C.bezel; ctx.fill();
  noShadow(ctx);
  const sx = x + bz, sy = top + bz, sw = w - 2 * bz, sh = h - 2 * bz;
  rrect(ctx, sx, sy, sw, sh, h * 0.047); ctx.clip();
  ctx.fillStyle = C.paper; ctx.fillRect(sx, sy, sw, sh);
  paint(ctx, sx, sy, sw, sh);
  ctx.restore();
  const s = sw / SCR.w;
  const map = (px, py) => [ax + (sx + px * s - ax) * zoom, ay + (sy + py * s - ay) * zoom];
  return { map, s: s * zoom };
}

const screenStart = ([u0, , kind]) => (kind === 'push' ? u0 - LEAD : u0);
function screenIndex(u) { let i = 0; for (let k = 0; k < SCREENS.length; k++) if (u >= screenStart(SCREENS[k])) i = k; return i; }
function drawScreens(ctx, u, IMG, sx, sy, sw, sh) {
  const i = screenIndex(u);
  const [, name, kind] = SCREENS[i];
  const k = kind === 'push' && i > 0 ? springU(u, screenStart(SCREENS[i]), SPRING.snappy) : 1;
  if (k < 0.999) {
    ctx.drawImage(IMG[SCREENS[i - 1][1]], sx - k * sw * 0.3, sy, sw, sh);
    ctx.fillStyle = `rgba(0,0,0,${0.18 * k})`; ctx.fillRect(sx, sy, sw, sh);
    ctx.save(); shadow(ctx, 30, 0, 0.25);
    ctx.drawImage(IMG[name], sx + (1 - k) * sw, sy, sw, sh);
    ctx.restore();
  } else ctx.drawImage(IMG[name], sx, sy, sw, sh);
}

// Größenbalken: Zahl groß, Spur, Marke bei 5 MB (die Pille sitzt unter der Marke).
function meterGeom(m) {
  const ty = m.y + 42, th = 30;
  return { ty, th, mx: m.x + (MB_LIMIT / MB_MAX) * m.w, py: ty + th + 18 + MARK * 0.66 };
}
function meter(ctx, m, v, { a = 1, green = 0, bad = 0, drawPill = true, pulse = 0 } = {}) {
  if (a <= 0) return;
  const { ty, th, mx, py } = meterGeom(m);
  const nf = font(m.num, 800, DISPLAY);
  ctx.save();
  ctx.globalAlpha *= a;
  text(ctx, fmtMB(v), m.x, m.y, nf, C.white, 'left', -0.02 * m.num);
  const nx = m.x + layout(ctx, fmtMB(v), nf, -0.02 * m.num).width + m.num * 0.42;
  if (green > 0) check(ctx, nx, m.y - m.num * 0.36, m.num * 0.3 * green);
  else if (bad > 0) cross(ctx, nx, m.y - m.num * 0.36, m.num * 0.3 * bad);
  rrect(ctx, m.x, ty, m.w, th, th / 2); ctx.fillStyle = 'rgba(255,255,255,0.24)'; ctx.fill();
  const fw = clamp(v / MB_MAX) * m.w;
  if (fw > 0) { rrect(ctx, m.x, ty, Math.max(fw, th), th, th / 2); ctx.fillStyle = mix(C.white, C.green, clamp(green)); ctx.fill(); }
  ctx.fillStyle = C.white;
  ctx.fillRect(mx - 3, ty - 20, 6, th + 40);
  if (drawPill) pill(ctx, T.pill, mx, py, MARK * (1 + 0.22 * pulse));
  ctx.restore();
}

// Fotokarte: echtes Dokumentfoto mit weißem Rand.
function photoCard(ctx, img, cx, cy, h, rot) {
  const w = h * (img.width / img.height);
  ctx.save();
  ctx.translate(cx, cy); ctx.rotate(rot);
  shadow(ctx, 30, 14, 0.3);
  rrect(ctx, -w / 2 - 10, -h / 2 - 10, w + 20, h + 20, 14); ctx.fillStyle = C.white; ctx.fill();
  noShadow(ctx);
  ctx.drawImage(img, -w / 2, -h / 2, w, h);
  ctx.restore();
}

// Ausschnitt eines echten Bildschirms hebt sich aus dem Handy (k: 0 = im Handy, 1 = vorn).
// stamp: fällt stattdessen von nah an der Kamera auf seinen Platz (für die Auflösung).
function lift(ctx, IMG, key, ph, y1, k, { rot = 0, dy = 0, ring = null, ringK = 0, stamp = false, arc = 80, w: wTo = null } = {}) {
  if (k <= 0.001 || !ph) return;
  const { img, r: [cx0, cy0, cw, ch] } = CROPS[key];
  const w1 = wTo || L.lift.w, x1 = L.lift.x;
  let x0, y0, w0;
  if (stamp) { w0 = w1 * 1.45; x0 = x1 - (w0 - w1) / 2; y0 = y1 - 300; }
  else { [x0, y0] = ph.map(cx0, cy0); w0 = cw * ph.s; }
  const kp = Math.min(k, 1.015), ks = Math.min(k, 1.04);   // Lage kaum, Größe etwas überschwingen
  const w = w0 * (w1 / w0) ** ks;                     // Größe im Log-Raum
  const x = lerp(x0, x1, kp);
  const y = lerp(y0, y1, kp) - (stamp ? 0 : Math.sin(Math.PI * clamp(k)) * arc) + dy * clamp(k);   // Bogen nach oben
  const s = w / cw, h = ch * s;
  const kk = clamp(k), pad = 22 * kk;
  ctx.save();
  if (stamp) ctx.globalAlpha *= clamp(k * 4);
  ctx.translate(x + w / 2, y + h / 2); ctx.rotate(stamp ? (1 - Math.min(1, k)) * -0.08 : rot * kk);
  shadow(ctx, 60 * kk, 28 * kk, 0.38);
  rrect(ctx, -w / 2 - pad, -h / 2 - pad * 0.7, w + 2 * pad, h + 1.4 * pad, 18 + 14 * kk); ctx.fillStyle = C.paper; ctx.fill();
  noShadow(ctx);
  ctx.drawImage(IMG[img], cx0, cy0, cw, ch, -w / 2, -h / 2, w, h);
  if (ring && ringK > 0) {
    const [rx, ry, rw, rh] = ring;
    const px = (rx - cx0) * s - w / 2, py = (ry - cy0) * s - h / 2;
    const g = 10 + 14 * (1 - Math.min(1, ringK));
    ctx.lineWidth = 7; ctx.strokeStyle = C.blue; ctx.globalAlpha *= clamp(ringK * 2);
    rrect(ctx, px - g, py - g, rw * s + 2 * g, rh * s + 2 * g, Math.min(26, (rh * s) / 2 + g)); ctx.stroke();
  }
  ctx.restore();
}

// ---------------------------------------------------------------- Logo aus dem Vektor (Teile einzeln animierbar)
const LOGO = { parts: [] };
const CARD_POSE = [[[102, 440], -18.6], [[228, 370], -5.3], [[400, 337], 12.5]];
function cardCenter([[x, y], deg]) {
  const a = (deg * Math.PI) / 180;
  return [x + 116.5 * Math.cos(a) - 148.5 * Math.sin(a), y + 116.5 * Math.sin(a) + 148.5 * Math.cos(a)];
}
async function loadLogo() {
  const svg = await fetch('assets/logo.svg').then((r) => r.text());
  const doc = new DOMParser().parseFromString(svg, 'image/svg+xml');
  LOGO.parts = [...doc.querySelectorAll('path')].map((p) => ({
    path: new Path2D(p.getAttribute('d')), fill: p.getAttribute('fill'), stroke: p.getAttribute('stroke'), sw: +p.getAttribute('stroke-width') || 0,
  }));
}
function drawParts(ctx, idx) {
  for (const i of idx) {
    const p = LOGO.parts[i];
    if (!p) continue;
    if (p.stroke && p.fill === 'none') { ctx.strokeStyle = p.stroke; ctx.lineWidth = p.sw; ctx.lineCap = 'square'; ctx.stroke(p.path); }
    else { ctx.fillStyle = p.fill; ctx.fill(p.path); }
  }
}
// Logo-Aufbau: Blatt fällt ein, Karten fächern auf, Haken ploppt. (cx, cy) = Mitte des Motivs, wpx = Motivbreite.
function logoBuild(ctx, u, u0, cx, cy, wpx) {
  const s = wpx / 832;
  ctx.save();
  ctx.translate(cx, cy); ctx.scale(s, s); ctx.translate(-518, -525);
  const kd = springU(u, u0, SPRING.bouncy);
  if (kd > 0) {
    ctx.save();
    ctx.translate(0, (1 - kd) * -900);
    const sq = 0.06 * wobble(u - u0 - 0.26, 2.4, 6);
    ctx.translate(694, 746); ctx.scale(1 + sq, 1 - sq); ctx.translate(-694, -746);
    drawParts(ctx, [0, 1]);
    ctx.restore();
  }
  const groups = [[2, 3, 4, 5], [6, 7, 8, 9, 10], [11, 12, 13, 14, 15]];
  groups.forEach((g, i) => {
    const k = springU(u, u0 + 0.3 + i * 0.15, SPRING.bouncy);
    if (k <= 0) return;
    const [ccx, ccy] = cardCenter(CARD_POSE[i]);
    const sc = lerp(0.6, 1, Math.min(1, k));
    ctx.save();
    ctx.translate(ccx, ccy);
    ctx.translate((1 - k) * 260, (1 - k) * 40);       // fächern aus dem Blatt nach links auf
    ctx.rotate((1 - k) * 0.5);
    ctx.scale(sc, sc);
    ctx.translate(-ccx, -ccy);
    drawParts(ctx, g);
    ctx.restore();
  });
  const kc = springU(u, u0 + 1.25, SPRING.bouncy);
  if (kc > 0) {
    ctx.save(); ctx.translate(848, 699); ctx.scale(kc, kc); ctx.rotate((1 - Math.min(1, kc)) * -0.6); ctx.translate(-848, -699);
    drawParts(ctx, [16, 17]);
    ctx.restore();
  }
  ctx.restore();
}

// ---------------------------------------------------------------- Szenen
function cardsScene(ctx, u, IMG, ph) {
  if (u > 8.6) return;
  const imgs = [IMG.doc1, IMG.doc2, IMG.doc3, IMG.doc1, IMG.doc3, IMG.doc2, IMG.doc1];
  const a = L.cardsHook, b = L.cards;
  const [cx, cy, h, dx] = springKeys(u, [[-1, [a.cx, a.cy, a.h, a.dx]], [3.5, [b.cx, b.cy, b.h, b.dx]]], SPRING.gentle);
  for (const i of [6, 0, 5, 1, 4, 2, 3]) {           // mittlere zuletzt = oben
    const k = springU(u, -0.3 + i * 0.07, SPRING.snappy);
    if (k <= 0) continue;
    const t = i - 3;
    const sh = i === 1 || i === 5 ? 0.62 : 1;         // Querformat-Fotos sind niedriger
    let x = lerp(W + 500, cx + t * dx, k), y = cy + Math.abs(t) * 18 + (1 - k) * -90, r = t * 0.12 + (1 - k) * 0.6, hh = h * sh;
    const kf = springU(u, 7.5 + Math.min(i, 3) * 0.05, SPRING.snappy);
    if (kf > 0 && ph) {
      if (kf > 0.97) continue;
      const tg = THUMBS[Math.min(i, 2)];
      const tgy = i < 3 ? tg[1] : SCR.h + 300 * (i - 2);
      const [tx, ty] = ph.map(tg[0] + tg[2] / 2, tgy + tg[3] / 2);
      x = lerp(x, tx, kf); y = lerp(y, ty, kf); r = lerp(r, 0, kf); hh = lerp(hh, tg[3] * ph.s, kf);
    }
    photoCard(ctx, imgs[i], x, y, hh, r);
  }
}


// Hintergrund: Markenblau mit zwei weichen Lichtflächen, die langsam wandern. Im Aufbau ziehen sie sich zusammen
// (Spannung), ab dem Drop atmen sie mit den Taktanfängen der Musik.
const DROP = 8, END = 40;
function downbeatPulse(u, from, to, decay = 3.2) {
  if (u < from || u >= to + 2) return 0;
  const db = Math.max(from, Math.floor(u / 4) * 4);
  return Math.exp(-(u - db) * decay);
}
function backdrop(ctx, u) {
  fill(ctx, C.blue);
  const build = E.inQuad(prog(u, 0, DROP - 0.5)) * (1 - prog(u, DROP, DROP + 0.3));
  const pulse = downbeatPulse(u, DROP, END) * 0.6 + bump(u, END, 1.2);
  const pools = [
    [0.22 + 0.06 * M.noise1(u * 0.05, 11) + 0.12 * build, 0.18 + 0.05 * M.noise1(u * 0.05, 12) + 0.1 * build, 0.55],
    [0.80 + 0.05 * M.noise1(u * 0.05, 13) - 0.1 * build, 0.88 + 0.05 * M.noise1(u * 0.05, 14) - 0.12 * build, 0.6],
  ];
  pools.forEach(([px, py, rr], i) => {
    const r = W * rr * (1 + 0.04 * pulse);
    const a = (i ? 0.14 : 0.2) + 0.06 * build + 0.06 * pulse;
    const g = ctx.createRadialGradient(px * W, py * H, 0, px * W, py * H, r);
    g.addColorStop(0, `rgba(120,170,255,${a})`); g.addColorStop(0.55, `rgba(80,130,240,${a * 0.35})`); g.addColorStop(1, 'rgba(28,91,188,0)');
    ctx.fillStyle = g; ctx.fillRect(0, 0, W, H);
  });
  const gr = ctx.createLinearGradient(0, 0, 0, H); gr.addColorStop(0, 'rgba(0,0,0,0)'); gr.addColorStop(1, 'rgba(6,24,64,0.30)');
  ctx.fillStyle = gr; ctx.fillRect(0, 0, W, H);
}
// Kamera: im Aufbau fährt sie langsam heran (log-Raum), auf dem Drop federt sie zurück, danach ein kleiner Stoß
// auf jedem Taktanfang. Auf dem Schlussakzent (Endkarte) ein etwas größerer.
function camera(ctx, u) {
  const zin = Math.log(1.045) * E.inQuad(prog(u, 0, DROP - 0.5));
  const rel = springU(u, DROP, SPRING.snappy);
  const punch = 0.009 * downbeatPulse(u, DROP + 4, END, 4.5);
  const z = Math.exp(zin * (1 - Math.min(1, rel))) * (1 + punch);
  ctx.translate(W / 2, H / 2); ctx.scale(z, z); ctx.translate(-W / 2, -H / 2);
}

function draw(ctx, u, t, IMG) {
  backdrop(ctx, u);

  ctx.save();
  camera(ctx, u);
  shake(ctx, u, 6.5, 14);
  shake(ctx, u, 8, 10, 5);

  // --- Szene 1: Hook. Die Pille wandert danach zur 5-MB-Marke des Balkens.
  const pillAt = hookScene(ctx, u);
  if (u >= 3.6 && u < 8.2) {
    const g1 = meterGeom(L.meter);
    const k = springU(u, 3.6, SPRING.gentle);
    const a = 1 - prog(u, 7.5, 8.0);
    const size = L.hook.pill * (MARK / L.hook.pill) ** Math.min(1, k);
    const pulse = bump(u, 6.6, 0.45);
    ctx.save(); ctx.globalAlpha = a;
    pill(ctx, T.pill, lerp(pillAt.cx, g1.mx, k), lerp(pillAt.cy, g1.py, k), size * (1 + 0.22 * pulse));
    ctx.restore();
  }

  // --- Überschriften (Schritte 1–4, dann Haken und „bleibt auf dem Handy“)
  headline(ctx, u, 3.9, 7.5, T.photos);
  headline(ctx, u, 7.9, 11.5, T.inS, { exit: 'up' });
  headline(ctx, u, 11.8, 15.5, T.sort);
  headline(ctx, u, 15.8, 21.5, T.limit, { exit: 'up' });
  headline(ctx, u, 21.8, 23.5, T.create, { outLen: 0.3 });   // weg, bevor der Haken auf 23,8 kommt
  headline(ctx, u, 23.8, 31.5, T.fits, { size: L.hSize * 1.25, top: 110 });
  headline(ctx, u, 31.8, 39.4, T.local, { exit: 'up', size: L.hSize * 1.55, top: 96 });

  // --- Szene 2: Größenbalken zählt über die Grenze, Kreuz auf dem Schlag
  if (u >= 4.2 && u < 8.2) {
    const v = MB_IN * E.outCubic(prog(u, 4.6, 6.5));
    const a = clamp(prog(u, 4.2, 4.6)) * (1 - prog(u, 7.5, 8.0));
    meter(ctx, L.meter, v, { a, drawPill: false, bad: springU(u, 6.5, SPRING.bouncy) });
  }

  // --- Handy
  let ph = null;
  if (u >= 7.2 && u < 40.1) {
    const kin = springU(u, 7.35, SPRING.gentle);
    const top = springKeys(u, L.phoneKeys, SPRING.gentle);
    const exit = E.inBack(prog(u, 39.4, 39.95), 1.4);
    const z3 = Math.log(1.05) * (prog(u, 8, 12) - prog(u, 12, 12.6));
    const zk = springU(u, 21.75, SPRING.snappy) - springU(u, 23.35, SPRING.snappy);   // steht ab ca. 22,2 ruhig
    const z6 = Math.log(1.32) * zk;                                                   // Kamera fährt an die Fortschrittskarte
    const anchor = u > 21.5 && u < 24.2 ? ZOOM_CREATE : null;
    const y = lerp(H + 80, top, kin) + exit * (H + 300);
    ph = phone(ctx, L.phoneCx - 120 * zk, y, L.phoneH, Math.exp(z3 + z6), (c, sx, sy, sw, sh) => drawScreens(c, u, IMG, sx, sy, sw, sh), anchor);
  }

  // --- Fotokarten (Szene 2) – über dem Handy, damit sie hineinfliegen
  cardsScene(ctx, u, IMG, ph);

  // --- Szene 3: „7 pages“ hebt sich aus der Seitenliste (7 Fotos = 7 Seiten)
  if (u >= 8.8 && u < 12) {
    const k = springU(u, 9, SPRING.bouncy) - springU(u, 11.2, SPRING.snappy);
    lift(ctx, IMG, 'pages', ph, L.liftY.pages, k, { w: 640, rot: -0.02, dy: -14 * prog(u, 9.5, 11.2) });   // langsames Steigen, damit der Halt lebt
  }
  // --- Szene 4: Seite 2 hebt sich zum Ziehen, Ring auf „Drehen"
  if (u >= 12.2 && u < 16.1) {
    const k = springU(u, 12.4, SPRING.bouncy) - springU(u, 15.25, SPRING.snappy);
    const drag = Math.sin(prog(u, 12.6, 15.4) * Math.PI) * 30;
    lift(ctx, IMG, 'ziehen', ph, L.liftY.ziehen, k, { rot: -0.035, dy: drag, ring: RINGS.turn, ringK: springU(u, 14, SPRING.bouncy) * clamp(k) });
  }
  // --- Szene 5: Limit-Optionen heben sich, Ring auf 5 MB
  if (u >= 17.4 && u < 22.4) {
    const k = springU(u, 17.6, SPRING.bouncy) - springU(u, 21.25, SPRING.snappy);
    lift(ctx, IMG, 'limit', ph, L.liftY.limit, k, { dy: -18 * prog(u, 18.3, 21.25), ring: RINGS.limit, ringK: springU(u, 18, SPRING.bouncy) * clamp(k) });
  }
  // --- Szene 7: Ergebniszeile und Balken, der unter die Grenze schrumpft
  if (u >= 23.7 && u < 32.2) {
    const k = springU(u, 23.75, SPRING.bouncy);        // landet als Stempel auf der Glocke (Beat 24)
    const out = E.inCubic(prog(u, 31.5, 32.1));
    ctx.save(); ctx.translate(-out * L.panOut * 1.1, 0);
    lift(ctx, IMG, 'result', ph || { map: () => [0, 0], s: 1 }, L.liftY.result, k, { stamp: true });
    if (u >= 25.5) {
      const v = lerp(MB_IN, MB_OUT, E.inOutCubic(prog(u, 26.0, 27.9)));
      const green = springU(u, 28, SPRING.bouncy);
      const a = clamp(prog(u, 25.5, 25.9));
      const m = L.meter2;
      ctx.save(); ctx.globalAlpha = a;
      ctx.translate(0, (1 - E.outCubic(prog(u, 25.5, 26.0))) * 40);
      shadow(ctx, 40, 18, 0.3);
      rrect(ctx, m.x - 30, m.y - m.num - 24, m.w + 60, m.num + 120 + MARK * 1.3, 34); ctx.fillStyle = C.blueDeep; ctx.fill();
      noShadow(ctx);
      meter(ctx, m, v, { green, pulse: bump(u, 28.1, 0.45) });
      ctx.restore();
    }
    ctx.restore();
  }

  // --- Szene 8: durchgestrichene Merkmale (kein Internet, keine Cloud, kein Konto, keine Werbung)
  if (u >= 32.8 && u < 40) {
    const { x, y, d, gap } = L.chips;
    const exit = E.inBack(prog(u, 39.3, 39.85), 1.3);
    T.chips.forEach((c, i) => {
      chip(ctx, c, x + d / 2 + i * (d + gap) - exit * 1200, y + d / 2 - 16 * prog(u, 36.3, 39.3), d, springU(u, 33 + i - 0.12, SPRING.bouncy));
    });
  }
  ctx.restore();

  // --- Endkarte
  if (u >= 39.7) endCard(ctx, u);
}

// Endkarte: Logo baut sich auf, Name, darunter die Formel [Fotos] → [PDF] mit Haken.
function endCard(ctx, u) {
  const e = L.end;
  ctx.save();
  const z = (1 + 0.03 * prog(u, 40.5, 46)) * (1 + 0.018 * Math.exp(-Math.max(0, u - END) * 3));   // Stoß auf dem Schlussakzent, dann ganz langsame Fahrt          // ganz langsame Fahrt, damit das Standbild lebt
  ctx.translate(W / 2, H / 2); ctx.scale(z, z); ctx.translate(-W / 2, -H / 2);
  logoBuild(ctx, u, 39.75, e.lx, e.ly, e.lw);
  const size = Math.min(150, M.fitSize(ctx, BRAND.name, 800, DISPLAY, e.maxW, 160, -0.02));
  const k1 = springU(u, 39.9, SPRING.snappy);
  if (k1 > 0) {
    ctx.save(); ctx.beginPath(); ctx.rect(0, e.ty - size * 1.1, W, size * 1.4); ctx.clip();
    text(ctx, BRAND.name, e.tx, e.ty + (1 - Math.min(1, k1)) * size * 1.2, font(size, 800, DISPLAY), C.white, 'left', -0.02 * size);
    ctx.restore();
  }
  const rs = e.row, base = e.ty + size * 0.42 + rs * 1.02;
  const row = [PHOTOS, '→', { icon: 'pdf' }];
  let x = e.tx + 4;
  row.forEach((tk, i) => {
    const w = tokW(ctx, tk, rs);
    rise(ctx, springU(u, 40.0 + i * 0.12, SPRING.snappy), x, typeof tk === 'string' ? base - rs * 0.06 : base, w, rs, (c) => paintTok(c, tk, rs));
    if (i === 2) {
      const kc = springU(u, 41.0, SPRING.bouncy);
      if (kc > 0) {
        ctx.save(); ctx.translate(x + w * 1.02, base + rs * 0.02); ctx.scale(kc, kc); ctx.rotate((1 - Math.min(1, kc)) * -0.6);
        check(ctx, 0, 0, rs * 0.22);
        ctx.restore();
      }
    }
    x += w + rs * L.gap;
  });
  ctx.restore();
}

M.film({
  fonts: [font(100, 800, DISPLAY), font(100, 700, DISPLAY), font(40, 600, UI), font(40, 500, UI)],
  images: {
    seiten: 'assets/screens/roh_seiten.png', ziehen: 'assets/screens/roh_ziehen.png', limit: 'assets/screens/roh_limit.png',
    erstellen: 'assets/screens/roh_erstellen.png', ergebnis: 'assets/screens/roh_ergebnis.png', meine: 'assets/screens/roh_meine_pdfs.png',
    doc1: 'assets/doc1.png', doc2: 'assets/doc2.png', doc3: 'assets/doc3.png',
  },
  hits: HITS,
  init: loadLogo,
  draw,
});
