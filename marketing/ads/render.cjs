// Rendert Werbebilder: jede HTML-Datei unter ads/src/**/ wird in ihrer Zielgröße als PNG gespeichert.
//   node ads/render.cjs [sprache=de] [filter]
// Größe aus <meta name="size" content="1080x1080">. Markenwerte aus brand/brand.json werden vor dem Laden
// als window.BRAND bereitgestellt und in Elemente mit data-brand="name" / data-brand="price" geschrieben.
// Die Sprache steht als window.LANG bereit (Vorlagen dürfen Texte je Sprache wählen); Bildschirme liegen in screens/<sprache>/.
const { chromium } = require('playwright');
const fs = require('fs');
const path = require('path');

const root = path.resolve(__dirname, '..');
const lang = process.argv[2] || 'de';
const filter = process.argv[3] || '';
const brand = JSON.parse(fs.readFileSync(path.join(root, 'brand/brand.json'), 'utf8'));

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
  for (const file of files) {
    const html = fs.readFileSync(file, 'utf8');
    const m = html.match(/<meta\s+name="size"\s+content="(\d+)x(\d+)"/);
    if (!m) { console.log('übersprungen (keine size-Angabe):', path.relative(root, file)); continue; }
    const [w, h] = [+m[1], +m[2]];
    const page = await browser.newPage({ viewport: { width: w, height: h }, deviceScaleFactor: 1 });
    await page.addInitScript(({ brand, lang }) => {
      window.BRAND = brand; window.LANG = lang;
      document.addEventListener('DOMContentLoaded', () => {
        document.querySelectorAll('[data-brand="name"]').forEach(e => { e.textContent = brand.name; });
        document.querySelectorAll('[data-brand="price"]').forEach(e => { e.textContent = brand.price[lang] || brand.price.de; });
        document.documentElement.lang = lang;
      });
    }, { brand, lang });
    page.on('console', msg => { if (msg.type() === 'error') console.log('  Konsole:', msg.text()); });
    page.on('requestfailed', r => console.log('  fehlt:', r.url()));
    await page.goto('file://' + file);
    await page.evaluate(() => document.fonts.ready);
    await page.waitForTimeout(150);
    const name = path.relative(path.join(__dirname, 'src'), file).replace(/\.html$/, '').replace(/[\\/]/g, '_');
    const out = path.join(outDir, name + '.png');
    await page.screenshot({ path: out, clip: { x: 0, y: 0, width: w, height: h } });
    console.log(`${name}.png  ${w}×${h}`);
    await page.close();
  }
  await browser.close();
})();
