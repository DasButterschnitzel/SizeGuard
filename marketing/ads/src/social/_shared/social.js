// Gemeinsame Texte, Zahlen und Pfade der Social-Motive.
// - Sprache aus window.LANG ('de' | 'en'), gesetzt von ads/render.cjs; ohne Renderer gilt 'de'.
// - Name und Preis nie fest einbauen: {name} und {price} werden zu <span data-brand="…">,
//   render.cjs füllt sie aus brand/brand.json.
// - Zahlen stehen NUR hier. Sie müssen mit dem echten Screen screens/<lang>/roh_ergebnis.png übereinstimmen.
//   Stand 13.12.2026: Der Screen zeigt den echten Messwert des Exports (4,7 MB · 4.731.531 Bytes),
//   nicht mehr den früheren Beispielwert 4,6 MB aus COPY.md (siehe COPY.md §6, Punkt 1).
(function () {
  const lang = window.LANG === 'en' ? 'en' : 'de';

  const FACTS = {
    de: { size: '4<span class="dec">,</span>7', bytes: '4.731.531', limit: '5', pages: '7', photos: '7' },
    en: { size: '4<span class="dec">.</span>7', bytes: '4,731,531', limit: '5', pages: '7', photos: '7' },
  };

  // Sprachen, für die es echte Screens gibt. EN-Screens existieren noch nicht (COPY.md §6, Punkt 2):
  // bis dahin zeigen auch EN-Motive die deutsche Oberfläche. Kommt screens/en/, hier 'en' ergänzen.
  const SCREEN_LANGS = ['de'];
  const screenLang = SCREEN_LANGS.includes(lang) ? lang : 'de';

  const COMMON = {
    de: {
      fine: 'Beispielansicht mit Musterdokumenten. Die App prüft Größe und Seitenzahl der fertigen PDF. Ob ein Portal die Datei annimmt, entscheidet das Portal.',
      abb: 'Für Android · Einmal&nbsp;{price}',
      tag: 'Gemessen, bevor du hochlädst.',
    },
    en: {
      fine: 'Example screen with sample documents. The app checks the size and page count of the finished PDF. Whether a portal accepts the file is up to the portal.',
      abb: 'For Android · {price}, once',
      tag: 'Measured before you upload.',
    },
  };

  const CHECK_SVG =
    '<svg viewBox="762 613 172 172" aria-hidden="true">' +
    '<circle cx="848" cy="699" r="86" fill="#23933F"/>' +
    '<path d="M806,698 L832,724 L888,668" fill="none" stroke="#FFFFFF" stroke-width="18" stroke-linecap="square"/>' +
    '</svg>';

  function fill(s) {
    const f = FACTS[lang];
    return String(s)
      .replace(/\{price\}/g, '<span data-brand="price"></span>')
      .replace(/\{name\}/g, '<span data-brand="name"></span>')
      .replace(/\{size\}/g, f.size)
      .replace(/\{bytes\}/g, f.bytes)
      .replace(/\{limit\}/g, f.limit)
      .replace(/\{pages\}/g, f.pages)
      .replace(/\{photos\}/g, f.photos)
      .replace(/\{check\}/g, '<span class="check">' + CHECK_SVG + '</span>')
      // Gedankenstrich nie am Zeilenanfang: an das Wort davor binden.
      .replace(/ – /g, '&nbsp;– ');
  }

  // Muss synchron am Ende von <body> laufen (vor DOMContentLoaded), damit render.cjs die
  // eingefügten data-brand-Spans danach noch füllt und die Bilder vor dem load-Ereignis laden.
  function apply(T) {
    const t = Object.assign({}, COMMON[lang], (T && T[lang]) || {});
    document.querySelectorAll('[data-t]').forEach(el => {
      const v = t[el.dataset.t];
      if (v == null) { console.error('Text fehlt: ' + el.dataset.t + ' (' + lang + ')'); return; }
      el.innerHTML = fill(v);
    });
    document.querySelectorAll('img[data-screen]').forEach(img => {
      img.src = '../../../screens/' + screenLang + '/' + img.dataset.screen;
    });
    document.querySelectorAll('.check:empty').forEach(el => { el.innerHTML = CHECK_SVG; });
    document.documentElement.lang = lang;
    document.body.classList.add('lang-' + lang);
  }

  window.SOCIAL = { lang, facts: FACTS[lang], apply };
})();
