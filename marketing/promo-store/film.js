// Sizeguard – Store-Marketing-Video (16:9, 35,52 s). Eine Fassung für alle Sprachen mit kurzen englischen Zeilen
// (Englisch ist die Standardsprache des Store-Eintrags). Zeigt die App in Benutzung: Finger tippt und zieht auf echten
// Bildschirmen, dazu Anwendungsfälle und Vorteile. Kein Preis (Play zeigt ihn je Land selbst).
// Reine Funktion der Zeit: window.seek(t) malt Bild t (lib/motion.js). Zeit in Beats (u) auf dem gemessenen Raster
// (beats.json: Artlist-Song „Fresh Start“ von epshy, 125 BPM, 1 Beat = 0,48 s; Schnitt in audio/edit.py).
// Nur echte App-Bildschirme (assets/screens, aus WerbeRohbildschirmeEnTest) und echte Messwerte:
// 7 Fotos 15.6 MB -> 4.7 MB (4.731.531 Bytes); 10 Fotos bei 1 MB -> „zu groß“, aufgeteilt in 946 KB + 945 KB.
// Plan: docs/shotlist.md.
import * as M from './lib/motion.js';

const { W, H, E, prog, lerp, clamp, springU, springKeys, SPRING, wobble, bump, font, layout, text, fill, rrect, shake, mix } = M;

// ---------------------------------------------------------------- Marke und Inhalt (eine Stelle zum Anpassen)
const BRAND = { name: 'Sizeguard', tagline: 'Turn photos into a PDF that fits the portal.' };   // Satz vom Startbildschirm der App
const C = { blue: '#1C5BBC', blueDeep: '#123F86', white: '#FFFFFF', pale: '#DCE4F6', soft: '#B9CBF0', green: '#23933F', bezel: '#101318', paper: '#F8F9FB', ink: '#1B2433' };
const DISPLAY = 'Display', UI = 'UI';
const CAPS = [
  // [ein, aus, Schritt, Titel, Unterzeile, Ausgang]
  [-0.35, 3.5, 0, 'Upload limit', '', 'left'],
  [3.9, 7.45, 0, 'Your photos', '', 'up'],
  [11.9, 15.6, 1, 'Sort your pages', 'Drag, rotate, delete', 'left'],
  [15.9, 19.6, 2, 'Crop & straighten', 'Paper edges found for you', 'left'],
  [19.9, 23.6, 3, 'Set the limit', '2, 5, 10 MB – or your own', 'left'],
  [23.9, 25.5, 4, 'Create the PDF', 'Right on your phone', 'up'],
  [25.9, 31.5, 0, 'It fits.', 'Size checked in the finished file', 'left'],
  [31.9, 39.5, 0, 'Small print stays sharp', 'A real page from that 4.7 MB PDF', 'left'],
  [39.9, 43.5, 0, 'Too big to stay sharp?', 'Sizeguard tells you. No blurry PDFs.', 'left'],
  [43.9, 47.5, 0, 'Then split it.', 'Every part under the limit', 'up'],
  [47.9, 55.5, 0, 'Made for upload portals', '', 'up'],
  [55.9, 67.4, 0, 'Private by design', '', 'left'],
];
const USES = [['jobs', 'Job applications'], ['home', 'Renting'], ['uni', 'University'], ['shield', 'Insurance'], ['office', 'Visas & offices']];
const USPS = [['wifi', 'Works offline'], ['cloud', 'No cloud'], ['person', 'No account'], ['ad', 'No ads'], ['sub', 'No subscription'], ['ok', 'One-time purchase']];
const fmtMB = (v) => `${(Math.floor(v * 10 + 1e-6) / 10).toFixed(1)} MB`;   // abgerundet wie in der App, Punkt wie in der englischen Oberfläche
const MB_IN = 15.6, MB_OUT = 4.7, MB_MAX = 16, MB_LIMIT = 5;
const MARK = 56;   // Schriftgröße der 5-MB-Marke am Balken
const PILL = '5 MB';

// ---------------------------------------------------------------- Klänge: [beat, label, sfx, opts]
// Fertige Artlist-Klänge (audio/sfx_artlist.py), keine Synthese. Pops auf die Tonart gestimmt (Es F G B C).
const POP = [-1.5, 0.5, 2.5, 5.5, 7.5, 9.5];
const HITS = [
  [0, 'Hook: Upload-Fenster', 'al:downer', { gain: 0.5 }],
  [0.5, 'Pfeil hoch', 'al:pop', { semi: POP[0] }],
  [1, '≤', 'al:pop', { semi: POP[2] }],
  [1.5, '5-MB-Pille', 'al:pop', { semi: POP[3] }],
  [3.75, 'Karten steigen', 'al:wh_fabric'],
  [6.5, 'über der Grenze', 'al:err', { gain: 0.5 }],
  [7.5, 'Karten parken, Auftakt zum Drop', 'al:wh_graphical', { gain: 1.6 }],
  [8, 'Drop: Marke und Handy', null],
  [9.0, 'Logo-Haken', 'al:confirm', { gain: 2.0 }],
  [10.5, 'Tipp: Add photos', 'al:click', { gain: 2.0 }],
  [10.8, 'Fotos fliegen ins Handy', 'al:wh_fabric', { gain: 1.3 }],
  [12.5, 'Tipp: Ziehgriff', 'al:click', { gain: 1.4 }],
  [12.9, 'Seite angehoben', 'al:paper', { gain: 1.8 }],
  [15.3, 'Seite legt sich ab', 'al:click', { semi: -7, gain: 1.4 }],
  [15.75, 'Tipp: Zuschneiden', 'al:click', { gain: 1.9 }],
  [16, 'Schieben: Zuschnitt', 'al:wh_swipe', { pan: 0.3 }],
  [16.4, 'Blatt hebt sich', 'al:paper', { gain: 1.4 }],
  [16.75, 'Ecke 1', 'al:pop', { semi: POP[0], gain: 2.2 }],
  [17.0, 'Ecke 2', 'al:pop', { semi: POP[1], gain: 2.2 }],
  [17.25, 'Ecke 3', 'al:pop', { semi: POP[2], gain: 2.2 }],
  [17.5, 'Ecke 4', 'al:pop', { semi: POP[3], gain: 2.2 }],
  [19.4, 'Tipp: Apply', 'al:click', { gain: 2.0 }],
  [20, 'Schieben: Limit', 'al:wh_swipe', { pan: 0.3 }],
  [20.75, 'Tipp: 5 MB', 'al:click', { gain: 1.9 }],
  [21.0, 'Optionen heben sich', 'al:paper', { gain: 1.4, semi: 2 }],
  [21.4, 'Ring 5 MB', 'al:confirm', { gain: 1.6 }],
  [23.5, 'Tipp: Create PDF', 'al:click', { gain: 1.9 }],
  [24, 'Schieben: Erstellen', 'al:wh_swipe', { pan: 0.3 }],
  [26, 'Ergebnis-Stempel', 'al:stamp+al:downer', { gain: 0.8 }],
  [28, 'Balken schrumpft', 'al:wh_fabric', { semi: -3, gain: 1.4 }],
  [30, 'unter der Grenze', 'al:chime', { semi: 3 }],
  [32, 'Seite fährt ein', 'al:wh_graphical', { gain: 1.2 }],
  [33, 'Lupe', 'al:paper', { gain: 1.6, semi: 3 }],
  [39.7, 'Handy kommt zurück', 'al:wh_swipe', { pan: 0.6 }],
  [40, 'Atempause: zu groß', 'al:downer', { gain: 0.45 }],
  [40.75, 'Satz hebt sich', 'al:paper', { gain: 0.7 }],
  [43.4, 'Tipp: Aufteilen', 'al:click', { gain: 1.7 }],
  [44, 'Schieben: Aufgeteilt', 'al:wh_swipe', { pan: 0.3 }],
  [44.6, 'zwei Teile, jeder unter 1 MB', 'al:confirm', { gain: 2.2 }],
  [47.4, 'Handy fährt weg', 'al:wh_swipe', { pan: 0.5, gain: 1.3 }],
  ...USES.map((_, i) => [48 + i * 0.5, `Anwendungsfall ${i + 1}`, 'al:pop', { semi: POP[i], gain: 2.3 }]),
  [55.5, 'Karten fahren weg', 'al:wh_fabric', { gain: 1.2 }],
  [56, 'Handy kommt zurück', 'al:wh_swipe', { pan: 0.5 }],
  ...USPS.slice(0, 5).map((_, i) => [57 + i * 0.75, `Vorteil ${i + 1}`, 'al:pop', { semi: POP[i], gain: 2.4 }]),
  [61, 'Einmal kaufen', 'al:chime', { semi: 3, gain: 1.4 }],
  [62.6, 'Handy zoomt: nur auf diesem Gerät', 'al:wh_graphical', { gain: 1.6 }],
  [68, 'Endkarte (Schlussakzent des Songs)', 'al:wh_elastic', { gain: 1.1 }],
  [69, 'Haken', 'al:achieve', { gain: 0.27 }],
];

// ---------------------------------------------------------------- Layout (nur 16:9)
const L = {
  hx: 110, panOut: 1150,
  cap: { top: 118, size: 116, sub: 56, badge: 104, maxW: 1060 },
  hook: { cy: 500, icon: 170, sym: 250, pill: 196, gap: 40 },
  phoneCx: 1440, phoneTop: 40, phoneH: 1000,
  cards: { cx: 1350, cy: 600, h: 380, dx: 88 }, cardsHook: { cx: 1450, cy: 850, h: 240, dx: 80 }, cardsPark: { cx: 540, cy: 840, h: 200, dx: 62 },
  meter: { x: 110, y: 560, w: 800, num: 112 },
  meter2: { x: 140, y: 760, w: 760, num: 96 },
  lift: { x: 110, w: 820 }, liftY: { ziehen: 420, limit: 380, result: 400, tooLarge: 470, split: 440 },
  brand: { lx: 270, ly: 470, lw: 360, tx: 490, ty: 500, size: 130, tagY: 588, tag: 50 },
  page: { cx: 1520, cy: 575, h: 880 },
  crop: { x: 330, y: 345, w: 500 },
  uses: { y: 440, w: 318, h: 380, gap: 36 },
  usps: { y: 330, row: 112, d: 84 },
  end: { lx: 590, ly: 500, lw: 660, tx: 1020, ty: 430, maxW: 860, row: 150, tagY: 870, tag: 56 },
};

// Bildschirm-Koordinaten (Pixel in den 1080×2340-Bildschirmen)
const SCR = { w: 1080, h: 2340 };
const THUMBS = [[82, 482, 292, 412], [82, 1112, 292, 206], [82, 1538, 292, 410]];   // Miniaturen in der Seitenliste
const CROPS = {
  ziehen: { img: 'ziehen', r: [40, 1006, 1000, 500] },          // angehobene „Page 2"
  limit: { img: 'limit', r: [36, 372, 610, 470] },              // Optionen 2 / 5 / 10 MB
  result: { img: 'ergebnis', r: [44, 208, 880, 214] },          // Haken + „4.7 MB · under 5 MB · 7 pages"
  crop: { img: 'zuschnitt', r: [150, 460, 790, 1080] },          // Blatt mit den vier gefundenen Ecken
  tooLarge: { img: 'zu_gross', r: [44, 1082, 1000, 136] },      // „The app deliberately doesn't make the images any smaller …"
  split: { img: 'aufgeteilt', r: [44, 212, 990, 196] },         // Haken + „Each under 1 MB · 1.8 MB in total"
};
const RINGS = { limit: [60, 552, 260, 96] };
const TAPS = {   // Fingertipps auf echte Bedienelemente (Bildschirm-Pixel)
  addPhotos: [540, 1138], handle: [929, 1114], cropIcon: [321, 840], apply: [540, 2205], fiveMb: [150, 598],
  create: [540, 2205], split: [540, 1336],
};
const CORNERS = [[203, 503], [897, 518], [878, 1495], [181, 1483]];   // gefundene Papierecken im Zuschnitt

// Bildschirmfolge im Handy: [beat, bild, übergang]
const SCREENS = [
  [7, 'start', 'cut'], [11.55, 'seiten', 'cut'], [12.55, 'ziehen', 'cut'], [15.3, 'seiten', 'cut'], [16, 'zuschnitt', 'push'],
  [20, 'limit', 'push'], [24, 'erstellen', 'push'], [26, 'ergebnis', 'push'], [39.4, 'zu_gross', 'cut'], [44, 'aufgeteilt', 'push'],
  [55, 'meine', 'cut'],
];
const LEAD = 0.25;   // Schiebe-Übergänge starten so viele Beats vor dem Schlag

// ---------------------------------------------------------------- Bausteine
function shadow(ctx, blur, dy, a = 0.28) { ctx.shadowColor = `rgba(8,20,48,${a})`; ctx.shadowBlur = blur; ctx.shadowOffsetY = dy; }
function noShadow(ctx) { ctx.shadowColor = 'transparent'; ctx.shadowBlur = 0; ctx.shadowOffsetY = 0; }
function line(ctx, pts) { ctx.beginPath(); pts.forEach(([x, y], i) => (i ? ctx.lineTo(x, y) : ctx.moveTo(x, y))); ctx.stroke(); }
function pen(ctx, color, lw) { ctx.strokeStyle = color; ctx.lineWidth = lw; ctx.lineCap = 'round'; ctx.lineJoin = 'round'; }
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

// ---------------------------------------------------------------- Piktogramme (weiß, Ursprung linke Grundlinie)
const ICON_W = { photos: 1.08, pdf: 0.72 };
function icon(ctx, name, s) {
  const lw = s * 0.08;
  pen(ctx, C.white, lw);
  if (name === 'photos') {
    rrect(ctx, s * 0.26, -s * 0.86, s * 0.78, s * 0.58, s * 0.08); ctx.stroke();
    rrect(ctx, lw / 2, -s * 0.66, s * 0.82, s * 0.62, s * 0.08); ctx.fillStyle = C.white; ctx.fill();
    ctx.fillStyle = C.blue;
    ctx.beginPath(); ctx.moveTo(s * 0.1, -s * 0.12); ctx.lineTo(s * 0.32, -s * 0.4); ctx.lineTo(s * 0.48, -s * 0.24);
    ctx.lineTo(s * 0.58, -s * 0.34); ctx.lineTo(s * 0.74, -s * 0.12); ctx.closePath(); ctx.fill();
    ctx.beginPath(); ctx.arc(s * 0.62, -s * 0.5, s * 0.07, 0, M.TAU); ctx.fill();
  } else if (name === 'pdf') {
    const w = s * 0.68, h = s * 0.9, f = s * 0.2, t = -s * 0.86;
    ctx.fillStyle = C.white;
    ctx.beginPath(); ctx.moveTo(0, t); ctx.lineTo(w - f, t); ctx.lineTo(w, t + f); ctx.lineTo(w, t + h); ctx.lineTo(0, t + h); ctx.closePath(); ctx.fill();
    ctx.fillStyle = C.pale; ctx.beginPath(); ctx.moveTo(w - f, t); ctx.lineTo(w - f, t + f); ctx.lineTo(w, t + f); ctx.closePath(); ctx.fill();
    pen(ctx, C.pale, s * 0.045);
    line(ctx, [[s * 0.12, t + s * 0.2], [w - f - s * 0.08, t + s * 0.2]]); line(ctx, [[s * 0.12, t + s * 0.33], [w - s * 0.12, t + s * 0.33]]);
    text(ctx, 'PDF', w / 2, t + s * 0.66, font(s * 0.25, 800, DISPLAY), C.blue, 'center');
  }
}

// Upload-Fenster („Portal“): Browserfenster mit Ablage, der Pfeil steigt hinein (ka 0..1).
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

// Merkmal-Piktogramm in Blau im weißen Kreis (d = Durchmesser); durchgestrichen außer 'ok'
function chipIcon(ctx, name, cx, cy, d) {
  ctx.fillStyle = C.blue;
  pen(ctx, C.blue, d * 0.055);
  if (name === 'ok') { check(ctx, cx, cy, d / 2); return; }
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
  } else if (name === 'sub') {                           // Kreislauf-Pfeile: wiederkehrende Zahlung
    const r = d * 0.24;
    ctx.lineWidth = d * 0.06;
    ctx.beginPath(); ctx.arc(cx, cy, r, -Math.PI * 0.95, -Math.PI * 0.15); ctx.stroke();
    head(ctx, cx + r * Math.cos(-Math.PI * 0.15), cy + r * Math.sin(-Math.PI * 0.15), -Math.PI * 0.15 + Math.PI / 2, d * 0.12);
    ctx.beginPath(); ctx.arc(cx, cy, r, Math.PI * 0.05, Math.PI * 0.85); ctx.stroke();
    head(ctx, cx + r * Math.cos(Math.PI * 0.85), cy + r * Math.sin(Math.PI * 0.85), Math.PI * 0.85 + Math.PI / 2, d * 0.12);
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

// Anwendungsfall-Piktogramme in Blau, Mitte (cx, cy), Größe s
function useIcon(ctx, name, cx, cy, s) {
  pen(ctx, C.blue, s * 0.07);
  ctx.fillStyle = C.blue;
  if (name === 'jobs') {                                 // Aktentasche
    rrect(ctx, cx - s * 0.46, cy - s * 0.22, s * 0.92, s * 0.6, s * 0.08); ctx.stroke();
    rrect(ctx, cx - s * 0.16, cy - s * 0.4, s * 0.32, s * 0.2, s * 0.06); ctx.stroke();
    line(ctx, [[cx - s * 0.46, cy + s * 0.02], [cx + s * 0.46, cy + s * 0.02]]);
    rrect(ctx, cx - s * 0.07, cy - s * 0.03, s * 0.14, s * 0.12, s * 0.02); ctx.fill();
  } else if (name === 'home') {                          // Haus mit Tür
    line(ctx, [[cx - s * 0.5, cy - s * 0.02], [cx, cy - s * 0.45], [cx + s * 0.5, cy - s * 0.02]]);
    line(ctx, [[cx - s * 0.36, cy - s * 0.12], [cx - s * 0.36, cy + s * 0.4], [cx + s * 0.36, cy + s * 0.4], [cx + s * 0.36, cy - s * 0.12]]);
    rrect(ctx, cx - s * 0.1, cy + s * 0.08, s * 0.2, s * 0.32, s * 0.03); ctx.fill();
  } else if (name === 'uni') {                           // Doktorhut
    ctx.beginPath(); ctx.moveTo(cx - s * 0.52, cy - s * 0.12); ctx.lineTo(cx, cy - s * 0.38); ctx.lineTo(cx + s * 0.52, cy - s * 0.12);
    ctx.lineTo(cx, cy + s * 0.14); ctx.closePath(); ctx.fill();
    ctx.beginPath(); ctx.moveTo(cx - s * 0.3, cy + s * 0.02); ctx.lineTo(cx - s * 0.3, cy + s * 0.26);
    ctx.quadraticCurveTo(cx, cy + s * 0.42, cx + s * 0.3, cy + s * 0.26); ctx.lineTo(cx + s * 0.3, cy + s * 0.02); ctx.stroke();
    line(ctx, [[cx + s * 0.44, cy - s * 0.08], [cx + s * 0.44, cy + s * 0.26]]);
  } else if (name === 'shield') {                        // Schild mit Haken
    ctx.beginPath(); ctx.moveTo(cx, cy - s * 0.46); ctx.lineTo(cx + s * 0.38, cy - s * 0.32); ctx.lineTo(cx + s * 0.38, cy + s * 0.02);
    ctx.quadraticCurveTo(cx + s * 0.34, cy + s * 0.34, cx, cy + s * 0.48); ctx.quadraticCurveTo(cx - s * 0.34, cy + s * 0.34, cx - s * 0.38, cy + s * 0.02);
    ctx.lineTo(cx - s * 0.38, cy - s * 0.32); ctx.closePath(); ctx.stroke();
    line(ctx, [[cx - s * 0.16, cy + s * 0.02], [cx - s * 0.03, cy + s * 0.15], [cx + s * 0.18, cy - s * 0.12]]);
  } else if (name === 'office') {                        // Amtsgebäude mit Säulen
    ctx.beginPath(); ctx.moveTo(cx - s * 0.5, cy - s * 0.16); ctx.lineTo(cx, cy - s * 0.46); ctx.lineTo(cx + s * 0.5, cy - s * 0.16); ctx.closePath(); ctx.fill();
    for (let i = 0; i < 4; i++) { const x = cx - s * 0.33 + i * s * 0.22; line(ctx, [[x, cy - s * 0.06], [x, cy + s * 0.3]]); }
    ctx.fillRect(cx - s * 0.5, cy + s * 0.36, s, s * 0.09);
  }
}

// Bildunterschrift: [Schritt] Titel, darunter die Unterzeile. Steigt ein, schwenkt nach links oder oben raus.
function caption(ctx, u, [uIn, uOut, step, title, sub, exit]) {
  if (u < uIn - 0.2 || u > uOut + 0.8) return;
  const c = L.cap;
  const out = E.inCubic(prog(u, uOut, uOut + 0.55));
  ctx.save();
  ctx.beginPath(); ctx.rect(0, c.top - 60, 1180, c.size + c.sub + 200); ctx.clip();
  if (exit === 'up') ctx.translate(0, -out * (c.size + c.sub + 280)); else ctx.translate(-out * L.panOut, 0);
  let x = L.hx;
  const base = c.top + c.size * 0.82;
  if (step) {
    const d = c.badge;
    rise(ctx, springU(u, uIn, SPRING.bouncy), x, base, d, c.size, (g) => {
      g.beginPath(); g.arc(d / 2, -c.size * 0.36, d / 2, 0, M.TAU); g.fillStyle = C.white; g.fill();
      text(g, String(step), d / 2, -c.size * 0.36 + d * 0.24, font(d * 0.66, 800, DISPLAY), C.blue, 'center');
    });
    x += d + 30;
  }
  const size = Math.min(c.size, M.fitSize(ctx, title, 800, DISPLAY, c.maxW - (x - L.hx), c.size, -0.02));
  const tw = layout(ctx, title, font(size, 800, DISPLAY), -0.02 * size).width;
  rise(ctx, springU(u, uIn + (step ? 0.12 : 0), SPRING.bouncy), x, base, tw, size, (g) => text(g, title, 0, 0, font(size, 800, DISPLAY), C.white, 'left', -0.02 * size));
  if (sub) {
    const sb = base + c.sub * 1.55;
    const ss = Math.min(c.sub, M.fitSize(ctx, sub, 500, UI, c.maxW, c.sub));
    const sw = layout(ctx, sub, font(ss, 500, UI)).width;
    rise(ctx, springU(u, uIn + 0.3, SPRING.snappy), L.hx, sb, sw, ss, (g) => text(g, sub, 0, 0, font(ss, 500, UI), C.pale));
  }
  ctx.restore();
}

// ---------------------------------------------------------------- Hook: [Upload-Fenster] ≤ [5 MB]
function hookLayout(ctx) {
  const { cy, icon: is, sym, pill: ps, gap } = L.hook;
  const iconX = L.hx, iconW = is * 1.5, iconBase = cy + is * 0.55;
  const symX = iconX + iconW + gap, symW = layout(ctx, '≤', font(sym, 800, DISPLAY)).width;
  const pw = pillWidth(ctx, PILL, ps);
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
    pill(ctx, PILL, H0.pillAt.cx, H0.pillAt.cy, ps * sq, Math.min(k, 1.12));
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

// Finger: Punkt nähert sich, drückt auf u0 (Welle), lässt nach hold Beats los. drag = [dx, dy, uEnd] in Bildschirm-Pixeln.
function touch(ctx, ph, u, u0, [px, py], { hold = 0.3, drag = null } = {}) {
  if (!ph || u < u0 - 0.45 || u > u0 + hold + (drag ? drag[2] - u0 : 0) + 0.5) return;
  const uUp = drag ? drag[2] : u0 + hold;
  let qx = px, qy = py;
  if (drag) { const k = E.inOutCubic(prog(u, u0 + 0.25, drag[2])); qx += drag[0] * k; qy += drag[1] * k; }
  const [x, y] = ph.map(qx, qy);
  const appear = E.outCubic(prog(u, u0 - 0.45, u0 - 0.05));
  const leave = E.inCubic(prog(u, uUp + 0.05, uUp + 0.45));
  const press = clamp(prog(u, u0 - 0.08, u0)) * (1 - clamp(prog(u, uUp, uUp + 0.1)));
  const a = appear * (1 - leave);
  if (a <= 0) return;
  const r = 34 * (1 + 0.35 * (1 - appear)) * (1 - 0.14 * press);
  ctx.save();
  const off = (1 - appear) * 40 + leave * 30;                    // kommt schräg von unten rechts, geht dorthin zurück
  ctx.translate(off, off);
  ctx.globalAlpha = a;
  shadow(ctx, 18, 6, 0.3);
  ctx.beginPath(); ctx.arc(x, y, r, 0, M.TAU); ctx.fillStyle = 'rgba(255,255,255,0.55)'; ctx.fill();
  noShadow(ctx);
  ctx.lineWidth = 4; ctx.strokeStyle = 'rgba(255,255,255,0.95)'; ctx.stroke();
  ctx.beginPath(); ctx.arc(x, y, r * 0.42, 0, M.TAU); ctx.fillStyle = 'rgba(28,91,188,0.55)'; ctx.fill();
  const rp = prog(u, u0, u0 + 0.6);                              // Welle beim Drücken
  if (rp > 0 && rp < 1) {
    ctx.globalAlpha = a * (1 - rp);
    ctx.beginPath(); ctx.arc(x, y, r * (1 + 1.6 * E.outCubic(rp)), 0, M.TAU); ctx.lineWidth = 5; ctx.strokeStyle = C.white; ctx.stroke();
  }
  ctx.restore();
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
  if (drawPill) pill(ctx, PILL, mx, py, MARK * (1 + 0.22 * pulse));
  ctx.restore();
}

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
// stamp: fällt stattdessen von nah an der Kamera auf seinen Platz.
function lift(ctx, IMG, key, ph, y1, k, { rot = 0, dy = 0, ring = null, ringK = 0, stamp = false, arc = 80, w: wTo = null, x: xTo = null, marks = null } = {}) {
  if (k <= 0.001 || !ph) return;
  const { img, r: [cx0, cy0, cw, ch] } = CROPS[key];
  const w1 = wTo || L.lift.w, x1 = xTo ?? L.lift.x;
  let x0, y0, w0;
  if (stamp) { w0 = w1 * 1.45; x0 = x1 - (w0 - w1) / 2; y0 = y1 - 300; }
  else { [x0, y0] = ph.map(cx0, cy0); w0 = cw * ph.s; }
  const kp = Math.min(k, 1.015), ks = Math.min(k, 1.04);
  const w = w0 * (w1 / w0) ** ks;
  const x = lerp(x0, x1, kp);
  const y = lerp(y0, y1, kp) - (stamp ? 0 : Math.sin(Math.PI * clamp(k)) * arc) + dy * clamp(k);
  const s = w / cw, h = ch * s;
  const kk = clamp(k), pad = 22 * kk;
  ctx.save();
  if (stamp) ctx.globalAlpha *= clamp(k * 4);
  ctx.translate(x + w / 2, y + h / 2); ctx.rotate(stamp ? (1 - Math.min(1, k)) * -0.08 : rot * kk);
  shadow(ctx, 60 * kk, 28 * kk, 0.38);
  rrect(ctx, -w / 2 - pad, -h / 2 - pad * 0.7, w + 2 * pad, h + 1.4 * pad, 18 + 14 * kk); ctx.fillStyle = C.paper; ctx.fill();
  noShadow(ctx);
  ctx.drawImage(IMG[img], cx0, cy0, cw, ch, -w / 2, -h / 2, w, h);
  if (marks) for (const [mx, my, mk] of marks) {               // Ring zieht sich auf den Eckpunkt zusammen
    if (mk <= 0) continue;
    const qx = (mx - cx0) * s - w / 2, qy = (my - cy0) * s - h / 2;
    const rr = 26 + 40 * (1 - Math.min(1, mk)) + 4 * bump(mk, 1.08, 0.1);
    ctx.save(); ctx.globalAlpha *= clamp(mk * 3);
    ctx.beginPath(); ctx.arc(qx, qy, rr + 5, 0, M.TAU); ctx.lineWidth = 10; ctx.strokeStyle = C.white; ctx.stroke();
    ctx.beginPath(); ctx.arc(qx, qy, rr, 0, M.TAU); ctx.lineWidth = 6; ctx.strokeStyle = C.blue; ctx.stroke();
    ctx.restore();
  }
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
    ctx.translate((1 - k) * 260, (1 - k) * 40);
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
// Fotokarten: im Hook rechts unten, dann neben dem Balken, im Drop parken sie unter der Marke,
// nach dem Tipp auf „Add photos“ fliegen sie in die Seitenliste.
function cardsScene(ctx, u, IMG, ph) {
  if (u > 11.7) return;
  const imgs = [IMG.doc1, IMG.doc2, IMG.doc3, IMG.doc1, IMG.doc3, IMG.doc2, IMG.doc1];
  const a = L.cardsHook, b = L.cards, c = L.cardsPark;
  const [cx, cy, h, dx] = springKeys(u, [[-1, [a.cx, a.cy, a.h, a.dx]], [3.5, [b.cx, b.cy, b.h, b.dx]], [7.45, [c.cx, c.cy, c.h, c.dx]]], SPRING.gentle);
  for (const i of [6, 0, 5, 1, 4, 2, 3]) {
    const k = springU(u, -0.3 + i * 0.07, SPRING.snappy);
    if (k <= 0) continue;
    const t = i - 3;
    const sh = i === 1 || i === 5 ? 0.62 : 1;
    let x = lerp(W + 500, cx + t * dx, k), y = cy + Math.abs(t) * 18 * (h / 400) + (1 - k) * -90, r = t * 0.12 + (1 - k) * 0.6, hh = h * sh;
    const kf = springU(u, 10.75 + Math.min(i, 3) * 0.06, SPRING.snappy);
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

// Marke im Drop: Logo baut sich auf, Name steigt, Satz vom Startbildschirm darunter.
function brandScene(ctx, u) {
  if (u < 7.7 || u > 12.4) return;
  const b = L.brand;
  const out = E.inCubic(prog(u, 11.45, 12.0));
  ctx.save();
  ctx.translate(0, -out * 900);
  logoBuild(ctx, u, 7.75, b.lx, b.ly, b.lw);
  const k1 = springU(u, 8.0, SPRING.snappy);
  if (k1 > 0) {
    ctx.save(); ctx.beginPath(); ctx.rect(b.tx - 20, b.ty - b.size * 1.1, 1000, b.size * 1.4); ctx.clip();
    text(ctx, BRAND.name, b.tx, b.ty + (1 - Math.min(1, k1)) * b.size * 1.2, font(b.size, 800, DISPLAY), C.white, 'left', -0.02 * b.size);
    ctx.restore();
  }
  const tag = 'Photos → one PDF that fits.';
  const tw = layout(ctx, tag, font(b.tag, 600, UI)).width;
  rise(ctx, springU(u, 8.5, SPRING.snappy), b.tx + 4, b.tagY, tw, b.tag, (g) => text(g, tag, 0, 0, font(b.tag, 600, UI), C.pale));
  ctx.restore();
}

// Lupe über der echten PDF-Seite: Kleinschrift (6–10 pt) bleibt lesbar. Das Handy macht dafür rechts Platz.
function pageScene(ctx, u, IMG) {
  if (u < 31.6 || u > 40.3) return;
  const p = L.page, img = IMG.pdf;
  const kin = springU(u, 31.85, SPRING.gentle);
  const out = E.inCubic(prog(u, 39.35, 39.95));
  const h = p.h, w = h * (img.width / img.height);
  const cx = lerp(W + w, p.cx, Math.min(kin, 1.02)) - out * (W + w), cy = p.cy + (1 - Math.min(1, kin)) * 60;
  const rot = (1 - Math.min(1, kin)) * 0.25 - 0.03 - 0.012 * prog(u, 33, 39.3);
  ctx.save();
  ctx.translate(cx, cy); ctx.rotate(rot);
  shadow(ctx, 60, 28, 0.38);
  ctx.fillStyle = C.white; ctx.fillRect(-w / 2, -h / 2, w, h);
  noShadow(ctx);
  ctx.drawImage(img, -w / 2, -h / 2, w, h);
  // Lupe: wandert langsam über die Hinweiszeilen (Quellpixel 345–1900 × 1590–1760)
  const kl = springU(u, 33, SPRING.bouncy) * (1 - out);
  if (kl > 0) {
    const pp = E.inOutSine(prog(u, 33.2, 39.2));
    const sx = lerp(640, 1420, pp), sy = lerp(1650, 1690, pp);
    const s = h / img.height;
    const lx = -w / 2 + sx * s, ly = -h / 2 + sy * s;            // Lupenmitte auf der Seite
    const R = 300 * Math.min(kl, 1.08), z = 1.5;                  // z = Bildpunkte je Quellpixel in der Lupe
    const ox = -470 + 60 * pp, oy = 30;                           // Lupe sitzt links daneben, Stiel zeigt auf die Stelle
    ctx.save();
    pen(ctx, C.white, 18); line(ctx, [[lx, ly], [lx + ox * 0.5, ly + oy * 0.5]]);
    ctx.beginPath(); ctx.arc(lx, ly, 12, 0, M.TAU); ctx.fillStyle = C.white; ctx.fill();
    shadow(ctx, 50, 22, 0.42);
    ctx.beginPath(); ctx.arc(lx + ox, ly + oy, R + 14, 0, M.TAU); ctx.fillStyle = C.white; ctx.fill();
    noShadow(ctx);
    ctx.beginPath(); ctx.arc(lx + ox, ly + oy, R, 0, M.TAU); ctx.clip();
    const sw = (2 * R) / z;
    ctx.drawImage(img, sx - sw / 2, sy - sw / 2, sw, sw, lx + ox - R, ly + oy - R, 2 * R, 2 * R);
    ctx.restore();
  }
  ctx.restore();
}

// Anwendungsfälle: fünf Karten nacheinander auf den halben Schlägen
function usesScene(ctx, u) {
  if (u < 47.8 || u > 56.3) return;
  const g = L.uses, n = USES.length;
  const total = n * g.w + (n - 1) * g.gap, x0 = (W - total) / 2;
  const out = E.inBack(prog(u, 55.4, 55.95), 1.3);
  USES.forEach(([ic, label], i) => {
    const k = springU(u, 48 + i * 0.5 - 0.1, SPRING.bouncy);
    if (k <= 0) return;
    const x = x0 + i * (g.w + g.gap), y = g.y + (1 - Math.min(k, 1)) * 160 + out * -(H + 200) * (1 + i * 0.06);
    const drift = -12 * prog(u, 50.5, 55.4) - 22 * bump(u, 52.1 + i * 0.14, 0.55) - 16 * bump(u, 54.1 + i * 0.14, 0.5);   // Welle auf den Taktanfängen
    ctx.save();
    ctx.translate(x + g.w / 2, y + g.h / 2 + drift); ctx.rotate((1 - Math.min(1, k)) * 0.25 * (i % 2 ? -1 : 1));
    const s = Math.min(k, 1.06); ctx.scale(s, s);
    shadow(ctx, 40, 18, 0.3);
    rrect(ctx, -g.w / 2, -g.h / 2, g.w, g.h, 34); ctx.fillStyle = C.white; ctx.fill();
    noShadow(ctx);
    ctx.beginPath(); ctx.arc(0, -g.h * 0.16, g.w * 0.27, 0, M.TAU); ctx.fillStyle = '#E8EEFA'; ctx.fill();
    useIcon(ctx, ic, 0, -g.h * 0.16, g.w * 0.32);
    const lines = label.length > 12 && label.includes(' ') ? [label.slice(0, label.lastIndexOf(' ')), label.slice(label.lastIndexOf(' ') + 1)] : [label];
    const fs = 48;
    lines.forEach((ln, j) => text(ctx, ln, 0, g.h * 0.2 + j * fs * 1.15 + (lines.length === 1 ? fs * 0.5 : 0), font(fs, 700, DISPLAY), C.ink, 'center', -0.01 * fs));
    ctx.restore();
  });
}

// Vorteile: Zeilen mit Merkmal-Kreis und Text
function uspScene(ctx, u) {
  if (u < 56.5 || u > 68.2) return;
  const g = L.usps;
  const out = E.inCubic(prog(u, 67.3, 67.85));
  ctx.save();
  ctx.translate(-out * L.panOut, 0);
  USPS.forEach(([ic, label], i) => {
    const u0 = i < 5 ? 57 + i * 0.75 : 61;
    const y = g.y + i * g.row + (i === 5 ? 24 : 0) - 14 * prog(u, 62, 67.3);
    chip(ctx, ic, L.hx + g.d / 2, y + g.d / 2, g.d, springU(u, u0 - 0.1, SPRING.bouncy));
    const fs = 62, base = y + g.d / 2 + fs * 0.36;
    const tw = layout(ctx, label, font(fs, 700, DISPLAY), -0.01 * fs).width;
    rise(ctx, springU(u, u0, SPRING.snappy), L.hx + g.d + 34, base, tw, fs, (c) => text(c, label, 0, 0, font(fs, 700, DISPLAY), i === 5 ? C.white : C.pale, 'left', -0.01 * fs));
  });
  ctx.restore();
}

// Endkarte: Logo baut sich auf, Name, Formel [Fotos] → [PDF] ✓ und der Satz vom Startbildschirm.
function tokW(ctx, tk, size) { return typeof tk === 'string' ? layout(ctx, tk, font(size, 800, DISPLAY), -0.02 * size).width : size * ICON_W[tk.icon]; }
function paintTok(ctx, tk, size) {
  if (typeof tk === 'string') text(ctx, tk, 0, 0, font(size, 800, DISPLAY), C.white, 'left', -0.02 * size);
  else icon(ctx, tk.icon, size);
}
function endCard(ctx, u) {
  const e = L.end;
  ctx.save();
  const z = (1 + 0.03 * prog(u, 68.5, 74)) * (1 + 0.018 * Math.exp(-Math.max(0, u - END) * 3));
  ctx.translate(W / 2, H / 2); ctx.scale(z, z); ctx.translate(-W / 2, -H / 2);
  logoBuild(ctx, u, 67.75, e.lx, e.ly, e.lw);
  const size = Math.min(150, M.fitSize(ctx, BRAND.name, 800, DISPLAY, e.maxW, 160, -0.02));
  const k1 = springU(u, 67.9, SPRING.snappy);
  if (k1 > 0) {
    ctx.save(); ctx.beginPath(); ctx.rect(0, e.ty - size * 1.1, W, size * 1.4); ctx.clip();
    text(ctx, BRAND.name, e.tx, e.ty + (1 - Math.min(1, k1)) * size * 1.2, font(size, 800, DISPLAY), C.white, 'left', -0.02 * size);
    ctx.restore();
  }
  const rs = e.row, base = e.ty + size * 0.42 + rs * 1.02;
  const row = [{ icon: 'photos' }, '→', { icon: 'pdf' }];
  let x = e.tx + 4;
  row.forEach((tk, i) => {
    const w = tokW(ctx, tk, rs);
    rise(ctx, springU(u, 68.0 + i * 0.12, SPRING.snappy), x, typeof tk === 'string' ? base - rs * 0.06 : base, w, rs, (c) => paintTok(c, tk, rs));
    if (i === 2) {
      const kc = springU(u, 69.0, SPRING.bouncy);
      if (kc > 0) {
        ctx.save(); ctx.translate(x + w * 1.02, base + rs * 0.02); ctx.scale(kc, kc); ctx.rotate((1 - Math.min(1, kc)) * -0.6);
        check(ctx, 0, 0, rs * 0.22);
        ctx.restore();
      }
    }
    x += w + rs * 0.3;
  });
  const tf = font(e.tag, 600, UI), tw = layout(ctx, BRAND.tagline, tf).width;
  rise(ctx, springU(u, 69.5, SPRING.snappy), (W - tw) / 2, e.tagY, tw, e.tag, (c) => text(c, BRAND.tagline, 0, 0, tf, C.pale));
  ctx.restore();
}

// ---------------------------------------------------------------- Hintergrund und Kamera
// Lichtflächen ziehen sich im Aufbau zusammen und atmen ab dem Drop mit den Taktanfängen; in der Atempause
// (Takt ohne Bass, Beat 40–44) werden sie ruhiger.
const DROP = 8, BREATH = 40, DROP2 = 44, END = 68;
function downbeatPulse(u, from, to, decay = 3.2) {
  if (u < from || u >= to + 2) return 0;
  const db = Math.max(from, Math.floor(u / 4) * 4);
  return Math.exp(-(u - db) * decay);
}
function backdrop(ctx, u) {
  fill(ctx, C.blue);
  const build = E.inQuad(prog(u, 0, DROP - 0.5)) * (1 - prog(u, DROP, DROP + 0.3));
  const calm = bump(u, BREATH + 2, 2.2);
  const pulse = (downbeatPulse(u, DROP, BREATH) + downbeatPulse(u, DROP2, END)) * 0.6 + bump(u, END, 1.2) + bump(u, DROP2, 1);
  const pools = [
    [0.22 + 0.06 * M.noise1(u * 0.05, 11) + 0.12 * build, 0.18 + 0.05 * M.noise1(u * 0.05, 12) + 0.1 * build, 0.55],
    [0.80 + 0.05 * M.noise1(u * 0.05, 13) - 0.1 * build, 0.88 + 0.05 * M.noise1(u * 0.05, 14) - 0.12 * build, 0.6],
  ];
  pools.forEach(([px, py, rr], i) => {
    const r = W * rr * (1 + 0.04 * pulse);
    const a = ((i ? 0.14 : 0.2) + 0.06 * build + 0.06 * pulse) * (1 - 0.45 * calm);
    const g = ctx.createRadialGradient(px * W, py * H, 0, px * W, py * H, r);
    g.addColorStop(0, `rgba(120,170,255,${a})`); g.addColorStop(0.55, `rgba(80,130,240,${a * 0.35})`); g.addColorStop(1, 'rgba(28,91,188,0)');
    ctx.fillStyle = g; ctx.fillRect(0, 0, W, H);
  });
  const gr = ctx.createLinearGradient(0, 0, 0, H); gr.addColorStop(0, 'rgba(0,0,0,0)'); gr.addColorStop(1, `rgba(6,24,64,${0.30 + 0.12 * calm})`);
  ctx.fillStyle = gr; ctx.fillRect(0, 0, W, H);
}
function camera(ctx, u) {
  const zin = Math.log(1.045) * E.inQuad(prog(u, 0, DROP - 0.5));
  const rel = springU(u, DROP, SPRING.snappy);
  const punch = 0.008 * (downbeatPulse(u, DROP + 4, BREATH, 4.5) + downbeatPulse(u, DROP2, END, 4.5));
  const z = Math.exp(zin * (1 - Math.min(1, rel))) * (1 + punch);
  ctx.translate(W / 2, H / 2); ctx.scale(z, z); ctx.translate(-W / 2, -H / 2);
}

// ---------------------------------------------------------------- Bild
function draw(ctx, u, t, IMG) {
  backdrop(ctx, u);

  ctx.save();
  camera(ctx, u);
  shake(ctx, u, 6.5, 14);
  shake(ctx, u, 8, 10, 5);
  shake(ctx, u, 26, 8, 7);

  // --- Hook: Upload-Fenster ≤ 5 MB, dann Fotos und Balken über der Grenze
  const pillAt = hookScene(ctx, u);
  if (u >= 3.6 && u < 8.2) {
    const g1 = meterGeom(L.meter);
    const k = springU(u, 3.6, SPRING.gentle);
    const a = 1 - prog(u, 7.4, 7.9);
    const size = L.hook.pill * (MARK / L.hook.pill) ** Math.min(1, k);
    ctx.save(); ctx.globalAlpha = a;
    pill(ctx, PILL, lerp(pillAt.cx, g1.mx, k), lerp(pillAt.cy, g1.py, k), size * (1 + 0.22 * bump(u, 6.6, 0.45)));
    ctx.restore();
  }
  if (u >= 4.2 && u < 8.2) {
    const v = MB_IN * E.outCubic(prog(u, 4.6, 6.5));
    const a = clamp(prog(u, 4.2, 4.6)) * (1 - prog(u, 7.4, 7.9));
    meter(ctx, L.meter, v, { a, drawPill: false, bad: springU(u, 6.5, SPRING.bouncy) });
  }

  CAPS.forEach((c) => caption(ctx, u, c));
  brandScene(ctx, u);

  // --- Handy: fährt im Drop ein, fährt vor den Anwendungsfällen weg und kommt für „Private by design“ zurück
  let ph = null;
  const away = E.inBack(prog(u, 47.4, 47.95), 1.4) - E.outCubic(prog(u, 55.7, 56.5));
  const side = E.inBack(prog(u, 31.45, 32.0), 1.3) - E.outCubic(prog(u, 39.5, 40.25));   // macht der PDF-Seite Platz
  if (u >= 7.2 && u < 68.1 && away < 0.999 && side < 0.999) {
    const kin = springU(u, 7.35, SPRING.gentle);
    const exit = E.inBack(prog(u, 67.3, 67.85), 1.4);
    const zk = springU(u, 24.1, SPRING.snappy) - springU(u, 25.6, SPRING.snappy);    // Erstellen: an die Fortschrittskarte
    const zp = springU(u, 62.6, SPRING.gentle);                                       // Meine PDFs: „Stored only on this device“
    const anchor = u > 23.9 && u < 26.2 ? [540, 960] : u > 62 ? [540, 330] : null;
    const zoom = Math.exp(Math.log(1.32) * zk + Math.log(2.0) * zp);
    const y = lerp(H + 80, L.phoneTop, kin) + (exit + away) * (H + 200) + 90 * zp;
    const x = L.phoneCx + 60 * zk + 90 * zp + side * 820;
    ph = phone(ctx, x, y, L.phoneH, zoom, (c, sx, sy, sw, sh) => drawScreens(c, u, IMG, sx, sy, sw, sh), anchor);
  }

  cardsScene(ctx, u, IMG, ph);

  // --- Bedienung: Fingertipps und Ringe auf echten Bedienelementen
  touch(ctx, ph, u, 10.5, TAPS.addPhotos);
  touch(ctx, ph, u, 12.5, TAPS.handle, { drag: [0, 40, 15.2] });
  touch(ctx, ph, u, 15.75, TAPS.cropIcon);
  touch(ctx, ph, u, 19.4, TAPS.apply);
  touch(ctx, ph, u, 20.75, TAPS.fiveMb);
  touch(ctx, ph, u, 23.5, TAPS.create);
  touch(ctx, ph, u, 43.4, TAPS.split);

  // --- Ausschnitte heben sich aus dem Handy
  if (u >= 12.7 && u < 15.6) {
    const k = springU(u, 12.9, SPRING.bouncy) - springU(u, 15.05, SPRING.snappy);
    lift(ctx, IMG, 'ziehen', ph, L.liftY.ziehen, k, { rot: -0.035, dy: Math.sin(prog(u, 13.1, 15.0) * Math.PI) * 30 });
  }
  if (u >= 16.2 && u < 19.6) {
    const k = springU(u, 16.4, SPRING.bouncy) - springU(u, 19.0, SPRING.snappy);
    const marks = CORNERS.map(([x, y], i) => [x, y, springU(u, 16.75 + i * 0.25, SPRING.bouncy)]);
    lift(ctx, IMG, 'crop', ph, L.crop.y, k, { x: L.crop.x, w: L.crop.w, rot: 0.025, dy: -14 * prog(u, 17.6, 19.0), marks });
  }
  if (u >= 20.8 && u < 23.8) {
    const k = springU(u, 21.0, SPRING.bouncy) - springU(u, 23.25, SPRING.snappy);
    lift(ctx, IMG, 'limit', ph, L.liftY.limit, k, { dy: -16 * prog(u, 21.6, 23.2), ring: CROPS.limit && RINGS.limit, ringK: springU(u, 21.4, SPRING.bouncy) * clamp(k) });
  }
  if (u >= 25.7 && u < 32.2) {
    const k = springU(u, 25.75, SPRING.bouncy);
    const out = E.inCubic(prog(u, 31.5, 32.1));
    ctx.save(); ctx.translate(-out * L.panOut * 1.1, 0);
    lift(ctx, IMG, 'result', ph || { map: () => [0, 0], s: 1 }, L.liftY.result, k, { stamp: true });
    if (u >= 27.5) {
      const v = lerp(MB_IN, MB_OUT, E.inOutCubic(prog(u, 28.0, 29.9)));
      const green = springU(u, 30, SPRING.bouncy);
      const a = clamp(prog(u, 27.5, 27.9));
      const m = L.meter2;
      ctx.save(); ctx.globalAlpha = a;
      ctx.translate(0, (1 - E.outCubic(prog(u, 27.5, 28.0))) * 40);
      shadow(ctx, 40, 18, 0.3);
      rrect(ctx, m.x - 30, m.y - m.num - 24, m.w + 60, m.num + 120 + MARK * 1.3, 34); ctx.fillStyle = C.blueDeep; ctx.fill();
      noShadow(ctx);
      meter(ctx, m, v, { green, pulse: bump(u, 30.1, 0.45) });
      ctx.restore();
    }
    ctx.restore();
  }
  pageScene(ctx, u, IMG);
  if (u >= 40.5 && u < 44.1) {
    const k = springU(u, 40.75, SPRING.bouncy) - springU(u, 43.55, SPRING.snappy);
    lift(ctx, IMG, 'tooLarge', ph, L.liftY.tooLarge, k, { w: 1060, rot: -0.02, dy: -14 * prog(u, 41.4, 43.4) });
  }
  if (u >= 44.3 && u < 48.2) {
    const k = springU(u, 44.6, SPRING.bouncy);
    const out = E.inCubic(prog(u, 47.4, 47.95));
    ctx.save(); ctx.translate(0, -out * 900);
    lift(ctx, IMG, 'split', ph, L.liftY.split, k, { w: 900, dy: -14 * prog(u, 45.2, 47.4) });
    ctx.restore();
  }
  usesScene(ctx, u);
  uspScene(ctx, u);
  ctx.restore();

  if (u >= 67.7) endCard(ctx, u);
}

M.film({
  fonts: [font(100, 800, DISPLAY), font(100, 700, DISPLAY), font(40, 600, UI), font(40, 500, UI)],
  images: {
    start: 'assets/screens/roh_start.png', seiten: 'assets/screens/roh_seiten.png', ziehen: 'assets/screens/roh_ziehen.png',
    zuschnitt: 'assets/screens/roh_zuschnitt.png', limit: 'assets/screens/roh_limit.png', erstellen: 'assets/screens/roh_erstellen.png',
    ergebnis: 'assets/screens/roh_ergebnis.png', zu_gross: 'assets/screens/roh_zu_gross.png', aufgeteilt: 'assets/screens/roh_aufgeteilt.png',
    meine: 'assets/screens/roh_meine_pdfs.png', pdf: 'assets/pdf_seite1.jpg',
    doc1: 'assets/doc1.png', doc2: 'assets/doc2.png', doc3: 'assets/doc3.png',
  },
  hits: HITS,
  init: loadLogo,
  draw,
});
