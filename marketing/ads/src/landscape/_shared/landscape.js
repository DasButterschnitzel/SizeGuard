// Landscape set: language, measured numbers, brand placeholders, text fitting.
// Load at the end of <body> (not deferred), so it runs before DOMContentLoaded.
(function () {
  var lang = window.LANG === 'en' ? 'en' : 'de';
  document.documentElement.lang = lang;

  // The numbers shown in headlines. They MUST match the real result screen
  // screens/de/roh_ergebnis.png ("4,7 MB · unter 5 MB · 7 Seiten", "Genau 4.731.531 Bytes").
  // That screen now shows the measured export (StoreScreenshotsTest: "Echte Messwerte des Exports"),
  // so COPY.md section 6.1 applies: 4,6 -> 4,7 and 4.612.345 -> 4.731.531.
  // If the screen is regenerated with other values, change them here and re-render.
  var FACTS = {
    size:  { de: '4,7 MB',          en: '4.7 MB' },
    limit: { de: 'unter 5 MB',      en: 'under 5 MB' },
    Limit: { de: 'Unter 5 MB',      en: 'Under 5 MB' },
    pages: { de: '7 Seiten',        en: '7 pages' },
    bytes: { de: '4.731.531 Bytes', en: '4,731,531 bytes' }
  };

  function fill() {
    document.querySelectorAll('[data-fact]').forEach(function (e) {
      var f = FACTS[e.getAttribute('data-fact')];
      if (f) e.textContent = f[lang];
    });
    // render.cjs fills these too; doing it here as well means the order of scripts never matters.
    var b = window.BRAND;
    if (b) {
      document.querySelectorAll('[data-brand="name"]').forEach(function (e) { e.textContent = b.name; });
      document.querySelectorAll('[data-brand="price"]').forEach(function (e) { e.textContent = b.price[lang] || b.price.de; });
    }
  }

  // data-fit="MIN": shrink the font size until the element no longer overflows its own width.
  // Use on nowrap lines (line breaks set by hand with <br>). Protects layouts against a longer
  // name or translation. Width only: tight display line-heights make scrollHeight unreliable.
  function fit() {
    document.querySelectorAll('[data-fit]').forEach(function (el) {
      if (el.offsetParent === null) return;          // hidden language
      var min = parseFloat(el.getAttribute('data-fit')) || 10;
      el.style.fontSize = '';
      var size = parseFloat(getComputedStyle(el).fontSize);
      var guard = 200;
      while (guard-- > 0 && size > min && el.scrollWidth > el.clientWidth + 0.5) {
        size -= 0.5;
        el.style.fontSize = size + 'px';
      }
    });
  }

  fill();
  fit();
  document.addEventListener('DOMContentLoaded', function () { fill(); fit(); });
  if (document.fonts && document.fonts.ready) document.fonts.ready.then(fit);
})();
