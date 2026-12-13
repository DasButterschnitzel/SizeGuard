// Rendert Werbebilder: jede HTML-Datei unter ads/src/**/ wird in ihrer Zielgröße als PNG gespeichert.
//   node ads/render.cjs [sprache=de] [filter]
// Größe aus <meta name="size" content="1080x1080">. Markenwerte aus brand/brand.json werden vor dem Laden
// als window.BRAND bereitgestellt und in Elemente mit data-brand="name" / data-brand="price" geschrieben.
// Die Sprache steht als window.LANG bereit (Vorlagen dürfen Texte je Sprache wählen); Bildschirme liegen in screens/<sprache>/.
// Optional <meta name="langs" content="de">: Vorlage nur für diese Sprachen rendern (z. B. bis es screens/en gibt).
const { chromium } = require('playwright');
const fs = require('fs');
const path = require('path');

const root = path.resolve(__dirname, '..');
const lang = process.argv[2] || 'de';
const filter = process.argv[3] || '';
const brand = JSON.parse(fs.readFileSync(path.join(root, 'brand/brand.json'), 'utf8'));
// Bildschirme der Sprache, falls vorhanden (screens/<sprache>/), sonst die deutschen.
const screenLang = fs.existsSync(path.join(root, 'screens', lang)) ? lang : 'de';

function walk(dir) {
  return fs.readdirSync(dir, { withFileTypes: true }).flatMap(e => {
    const p = path.join(dir, e.name);
    return e.isDirectory() ? walk(p) : (p.endsWith('.html') ? [p] : []);
  });
}

(async () => {
  const files = walk(path.join(__dirname, 'src')).filter(f => f.includes(filter)).sort();
  const outDir = path.join(__dirname, 'out', lang);
  fs.mkdirSync(outDir, { recursive: true });
  const browser = await chromium.launch();
  console.log(`Sprache ${lang}, Bildschirme aus screens/${screenLang}/`);
  for (const file of files) {
    const html = fs.readFileSync(file, 'utf8');
    const m = html.match(/<meta\s+name="size"\s+content="(\d+)x(\d+)"/);
    if (!m) { console.log('übersprungen (keine size-Angabe):', path.relative(root, file)); continue; }
    // Optional <meta name="langs" content="de">: the template is on hold for every other language.
    // It is skipped there, and an older render of it is removed so no held version lingers in out/<lang>/.
    const only = html.match(/<meta\s+name="langs"\s+content="([^"]*)"/);
    if (only && !only[1].split(/[\s,]+/).includes(lang)) {
      const held = path.join(outDir, path.relative(path.join(__dirname, 'src'), file).replace(/\.html$/, '').replace(/[\\/]/g, '_') + '.png');
      if (fs.existsSync(held)) fs.rmSync(held);
      console.log(`übersprungen (nur ${only[1]}):`, path.relative(root, file));
      continue;
    }
    const [w, h] = [+m[1], +m[2]];
    const page = await browser.newPage({ viewport: { width: w, height: h }, deviceScaleFactor: 1 });
    await page.addInitScript(({ brand, lang, screenLang }) => {
      window.BRAND = brand; window.LANG = lang;
      document.addEventListener('DOMContentLoaded', () => {
        // Vorlagen verweisen auf screens/de/; hier auf die Bildschirme der Sprache umstellen.
        document.querySelectorAll('img[src*="/screens/de/"]').forEach(i => { i.src = i.getAttribute('src').replace('/screens/de/', '/screens/' + screenLang + '/'); });
        document.querySelectorAll('[data-brand="name"]').forEach(e => { e.textContent = brand.name; });
        document.querySelectorAll('[data-brand="price"]').forEach(e => { e.textContent = brand.price[lang] || brand.price.de; });
        document.documentElement.lang = lang;
      });
    }, { brand, lang, screenLang });
    page.on('console', msg => { if (msg.type() === 'error') console.log('  Konsole:', msg.text()); });
    page.on('requestfailed', r => console.log('  fehlt:', r.url()));
    await page.goto('file://' + file);
    await page.evaluate(() => document.fonts.ready);
    await page.evaluate(() => Promise.all([...document.images].map(i => i.complete ? 0 : new Promise(r => { i.onload = i.onerror = r; }))));
    await page.waitForTimeout(150);
    const name = path.relative(path.join(__dirname, 'src'), file).replace(/\.html$/, '').replace(/[\\/]/g, '_');
    const out = path.join(outDir, name + '.png');
    await page.screenshot({ path: out, clip: { x: 0, y: 0, width: w, height: h } });
    console.log(`${name}.png  ${w}×${h}`);
    await page.close();
  }
  await browser.close();
})();
