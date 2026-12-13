# Namensfindung und Namensprüfung

> Teil der Recherche vom 13.12.2026 (agentischer Workflow, nur GET-Abfragen und Websuche). Verdichtet in [`../STRATEGIE-INTERNATIONAL.md`](../STRATEGIE-INTERNATIONAL.md). Aussagen ohne „belegt“ sind nicht selbst nachgeprüft. Keine Rechtsberatung.

## Vorgehen

## Vorgehen (Recherche am 13.12.2026, nur GET-Abfragen und Suchen)

**1. Brainstorming (56 Namen, verschiedene Stile):** beschreibende Komposita (FitPDF, PageFit, SizeFit, UploadFit, LimitPDF, UnderLimit, Fitlimit, Limitfit, Sizecap, Sizelock, Sizeguard), Metaphern für „schlank/leicht“ (SlimPDF, Slimpage, Slimdoc/Docslim, Slimfolio, Slimstack, Slimscan, Slimsend, Snapslim, Byteslim, Slimbyte, Pixslim, Picslim, Pagelite, Pagelight, Leanpage, Featherdoc, Featherpage, Plumedoc, Doclite, Packlite, Uplite), Metaphern für „passt eng“ (SnugPDF, Snugdoc, Docsnug, Tuckit, Rightsize), „Gewicht“ (Kilodoc, KiloPDF, Kilopage, PDFdiet), Erfundenes und Sonstiges (Pdfit, Fitly, Upfit, Bytefit, Sizely, Sizewise, Fitpage, Paperfit, Pagepack, Docupack, Pixpack, Pixfit, Fitshot, Fitfolio, Undersize, Uploadable, Readypage, Tinypage, Pagecap, Pagefitter, Plico).

**2. Schnelles Screening per Skript, für jeden Namen:** Google Play (`https://play.google.com/store/search?q=NAME&c=apps`, hl=en&gl=US und hl=de&gl=DE), iTunes Search API (country=us und de), RDAP .com (`https://rdap.verisign.com/com/v1/domain/NAME.com`) und .app (`https://pubapi.registry.google/rdap/domain/NAME.app`). Rohdaten: (Rohdaten der Recherche, nicht im Repo) bis screen6.jsonl.

**Der Markt ist bei „fit/slim/size“ stark besetzt.** Wegen gleichnamiger oder fast gleicher Apps in derselben Kategorie verworfen (Belege über die jeweilige Play-Suche oder iTunes-API):
- FitPDF („FitPDF: PDF Tools & Scanner“, https://play.google.com/store/apps/details?id=com.partnerrank.fitpdf)
- FileFit („FileFit: Compress Photo & PDF“, https://play.google.com/store/apps/details?id=com.nodvera.filefit)
- PageFit („Pagefit: PDF Scan & Compress“ auf Play, „JPG & Photos to PDF: Pagefit“ auf iOS) und damit auch Pagefitter
- SizeFit („SizeFit: Compress to Fit“, Play und iOS)
- UploadFit („UploadFit: Resize Photo & PDF“)
- UnderLimit („UnderLimit: PDF Compressor“, iOS)
- SlimPDF (https://play.google.com/store/apps/details?id=com.pmdeveloper.slimpdf)
- DocSlim/Slimdoc („DocSlim: Compress PDF to KB“, https://apps.apple.com/us/app/docslim-compress-pdf-to-kb/id6826828549)
- PDFdiet („PDF Diet - Document Optimizer“, https://apps.apple.com/us/app/pdf-diet-document-optimizer/id6763309217)
- Pdfit („PDFit - Image to PDF“)
- Paperfit („PaperFit: Photo Resize & PDF“)
- Pixpack („Photos to PDF - PixPack“, https://apps.apple.com/us/app/photos-to-pdf-pixpack/id6755439337)
- Slimscan („SlimScan: Scan or Shrink PDF“, https://apps.apple.com/us/app/slimscan-scan-or-shrink-pdf/id6815830299)
- Snapslim („SnapSlim - File Compressor“)
- Pixfit („PixFit: Photo Resizer in KB“)
- Bytefit („Photo Resizer - ByteFit“)
- Sizely, Sizelock, Sizecap, Undersize, Slimsend, Picslim, Pixslim, Limitfit, Fitlimit, Feather(doc/page), Doclite, Fitly, Upfit, Fitpage, Fitfolio, Sizewise, Rightsize, Tuckit, Fitshot (jeweils gleichnamige Apps)
- Plico: zusätzlich „Plico Telematico“ des italienischen Bildungsministeriums (https://apps.apple.com/us/app/plico-telematico/id1117308940), also Behördennähe.

**Nebenbefund zur Konkurrenz:** Größenbegrenzte Foto- und PDF-Kompressoren gibt es sehr viele. Ein direkter Mac-Konkurrent ist „PDF Size Limit“, Einmalkauf 20 $ (https://flaviocopes.com/apps/pdf-size-limit/).

**3. Ernsthafte Prüfung von 13 Kandidaten:**
- **Play:** zusätzlich gl=IN, ES, BR, FR sowie Zuordnung der Treffer zu Paket-URLs.
- **iTunes:** zusätzlich gb, in, br, jp, soweit das Rate-Limit es erlaubte.
- **RDAP:** Registrierungsdatum und Registrar.
- **Marken:** DPMAregister-Expertensuche per GET-Permalink (`https://register.dpma.de/DPMAregister/marke/experte?queryString=...`). Sie deckt die Datenbestände **DE (national), EM (Unionsmarken) und IR (internationale Registrierungen)** ab. Abgefragt wurden jeweils der exakte Name, die Schreibweise mit Leerzeichen und Platzhalter-Varianten (`?` = beliebig viele Zeichen), eingeschränkt auf die Klassen 9 und 42 (`kl=9 ODER kl=42`). Bei auffälligen Treffern wurde die Detailseite gelesen (Inhaber, Klassen, Waren). Rohdaten: (Rohdaten der Recherche, nicht im Repo)
- **Websuche:** pro Name, um Produkte außerhalb der Stores zu finden.

**4. Bewertung (0–10):**
- Verständlichkeit / sagt, was die App tut: max. 3
- Aussprache und Bedeutungen in 13 Sprachen: max. 2
- Store-Kollisionen: max. 2
- Markenlage: max. 2
- Domains: max. 1

Streng angewendet: Ein gleich- oder fast gleichnamiges Produkt in derselben Kategorie bedeutet „verworfen“.

**Wichtige Einschränkungen:**
- „Nicht geprüft“ heißt nicht „frei“: TMview, EUIPO eSearch, UKIPO, WIPO Global Brand Database und USPTO waren nicht abfragbar (Details unter blocked_or_failed). US-Marken sind komplett ungeprüft.
- Die Sprachprüfung ist teils eigene Einschätzung ohne Muttersprachler-Check. Wo eine Quelle existiert, ist sie angegeben.
- Vor jeder Entscheidung ist eine professionelle Markenrecherche (Kl. 9/42, EU, UK, US) nötig.

**Ergebnis:** Kein Name ist völlig risikofrei. Am tragfähigsten ist **Slimpage**, mit Store-Titel z. B. „Slimpage: Photos to Small PDF“ (29 Zeichen). Ausweichkandidat ist **Sizeguard** („Sizeguard: Photos to PDF“).

## Kandidaten

### Slimpage

- **store_title_example:** Slimpage: Photos to Small PDF (29 Zeichen); Alternative: Slimpage: PDF under Size Limit (30)
- **idea:** „slim“ (schlank) + „page“ (Seite): schlanke Seiten, also eine kleine Datei. Beide Wörter sind als Lehnwörter weit verbreitet. Die Größengrenze erklärt der beschreibende Store-Untertitel. Bester Kompromiss aus Verständlichkeit und Verfügbarkeit, aber das Präfix „Slim“ ist in der PDF-Kategorie bereits mehrfach belegt (siehe Play/App Store).
- **language_check:** en: klar („slim page“). de: „slim“ geläufig (Slim-Fit), problemlos aussprechbar. nl: „slim“ heißt „klug“, also positiv (https://www.learndutch.org/?p=5798); ostniederländischer Dialekt kennt zusätzlich „falsch/schlecht“ als Randbedeutung (https://kaikki.org/dictionary/Dutch/meaning/s/sl/slim.html). es/pt: Sprecher setzen vor s+Konsonant ein „e“ („eslim“) (https://pmc.ncbi.nlm.nih.gov/articles/PMC4870387), leicht holprig, aber verständlich. fr: „page“ ist ein französisches Wort (Seite), passt, wird aber französisch ausgesprochen. it/pl/tr: „page“ wird evtl. buchstabengetreu gelesen („pa-ge“), die Aussprache ist also uneinheitlich. ja/ko: als Lehnwörter スリムページ / 슬림페이지 natürlich. id/hi: keine negative Bedeutung bekannt. Keine obszönen Bedeutungen gefunden; ja/ko/id/hi und it/pl/tr sind eigene Einschätzung, nicht muttersprachlich geprüft.
- **play_store:** Keine App „Slimpage“/„Slim Page“: https://play.google.com/store/search?q=Slimpage&c=apps&hl=en&gl=US und &hl=de&gl=DE, auch gl=IN/ES/BR/FR ohne Treffer. Ähnlich in derselben Kategorie: „SlimPDF: PDF Compress & Merge“ (https://play.google.com/store/apps/details?id=com.pmdeveloper.slimpdf) und „Slim PDF“ (https://play.google.com/store/apps/details?id=com.slimpdf). Gleiches Präfix, anderer Wortteil: mittleres Verwechslungsrisiko.
- **app_store:** Keine App „Slimpage“ in us/de/gb/br/in (https://itunes.apple.com/search?term=Slimpage&entity=software&country=us&limit=50, analog country=de); jp wegen Rate-Limit nicht geprüft. Ähnlich: „DocSlim: Compress PDF to KB“ (https://apps.apple.com/us/app/docslim-compress-pdf-to-kb/id6826828549), „SlimScan: Scan or Shrink PDF“ (https://apps.apple.com/us/app/slimscan-scan-or-shrink-pdf/id6815830299), SlimPDF für Mac (https://apps.apple.com/us/app/slimpdf/id6448627098).
- **domains:** slimpage.com: registriert seit 16.02.2010, Registrar TurnCommerce/NameBright (https://rdap.verisign.com/com/v1/domain/slimpage.com). NameBright ist der Registrar des Domainhändlers HugeDomains (https://www.thedomains.com/2015/02/23/operators-of-namebright-com-hugedomains-com-launch-expire-com-domain-auction-service), die Domain ist also eventuell käuflich (nicht geprüft). slimpage.app: HTTP 404 = nicht registriert (https://pubapi.registry.google/rdap/domain/slimpage.app).
- **trademarks:** DPMAregister (DE+EM+IR): exakt „slimpage“ 0 Treffer (https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22slimpage%22%29&lang=de); „slim page“ 0; „?slim?page?“ in Kl. 9/42 0 (https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22%3Fslim%3Fpage%3F%22%29%20UND%20%28kl%3D9%20ODER%20kl%3D42%29&lang=de). Ähnliche eingetragene Marken in Kl. 9/42 (https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22slimp%3F%22%29%20UND%20%28kl%3D9%20ODER%20kl%3D42%29&lang=de): SLIMPAD (EM 001117514), SLIMPORT (EM 012395141), Slimpay (DE 3020090003602), SLIMPAL; keine identisch. „SLIM“ allein ist in Kl. 9/42 vielfach vertreten (175 Treffer), also ein schwacher Bestandteil. Websuche „slimpage“: kein Produkt gefunden. Nicht geprüft: TMview, EUIPO eSearch, UKIPO, WIPO GBD, USPTO.
- **score:** 6.5
- **verdict:** empfohlen

### Sizeguard

- **store_title_example:** Sizeguard: Photos to PDF (24 Zeichen); Alternative: Sizeguard: PDF under Limit (26)
- **idea:** „Size guard“ = Wächter über die Dateigröße. Trifft das Alleinstellungsmerkmal (Garantie, unter der Grenze zu bleiben, byte-genau gemessen). Erklärt Fotos/PDF nicht selbst, das übernimmt der Untertitel. „Size“ kann in en/de auch an Kleidergrößen denken lassen, „guard“ an Sicherheits-Apps.
- **language_check:** tr: „size“ heißt „Ihnen/euch“ (Dativ von siz), harmlos (https://turkishtextbook.com/?p=1449). es/it/pt/fr: „guard“ ist ungewohnt (gu-ard), aber verständlich; „size“ ist als IT-Lehnwort bekannt. de/nl/pl: problemlos. ja サイズガード / ko 사이즈가드: natürliche Lehnwörter. id/hi: keine negative Bedeutung bekannt. Wirkt nicht behördlich. Abgesehen von tr eigene Einschätzung, nicht muttersprachlich geprüft.
- **play_store:** Keine App „Sizeguard“/„Size Guard“: https://play.google.com/store/search?q=Sizeguard&c=apps&hl=en&gl=US und &hl=de&gl=DE, auch gl=IN/ES/BR/FR ohne Treffer.
- **app_store:** Keine App in us/de/gb/br/in/jp (https://itunes.apple.com/search?term=Sizeguard&entity=software&country=us&limit=50, analog de). Außerhalb der App-Stores: Shopify-App „SizeGuard“ von Kipline (Bestandsüberwachung nach Kleidergrößen, laut Listing Start 02.10.2026) (https://apps.shopify.com/kipline-sizeguard-app, https://pickyourapp.com/products/kipline-sizeguard-app). Gleicher Name im Softwarebereich, andere Kategorie.
- **domains:** sizeguard.com: registriert am 25.10.2026 bei Cloudflare (https://rdap.verisign.com/com/v1/domain/sizeguard.com). Sehr frisch; ein Zusammenhang mit der Shopify-App ist möglich, aber nicht belegt. sizeguard.app: 404 = nicht registriert (https://pubapi.registry.google/rdap/domain/sizeguard.app).
- **trademarks:** DPMAregister (DE+EM+IR): „sizeguard“ 0 Treffer (https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22sizeguard%22%29&lang=de); „size guard“ 0; „?size?guard?“ in Kl. 9/42 0. Nächstliegend: „SizeGERMANY“ (DE 307259250, IR 998857), nicht verwechselbar. Nicht geprüft: TMview, EUIPO, UKIPO, WIPO GBD, USPTO. Wichtig, weil die Shopify-App „SizeGuard“ ggf. in den USA Schutz beansprucht.
- **score:** 6
- **verdict:** möglich

### Slimfolio

- **store_title_example:** Slimfolio: Photos to Small PDF (30 Zeichen)
- **idea:** „slim“ + „folio“ (Blatt/Mappe, lateinischen Ursprungs): eine schlanke Dokumentenmappe. Klingt hochwertig und funktioniert in romanischen Sprachen gut, sagt aber weniger klar „PDF unter Grenze“ als Slimpage.
- **language_check:** nl: „slim“ = klug, positiv (https://www.learndutch.org/?p=5798). es/pt: Prothese-„e“ vor „sl“ („eslimfolio“) (https://pmc.ncbi.nlm.nih.gov/articles/PMC4870387). „folio“ ist in es/it/fr/pt als Papier-/Blattwort bekannt; pl „folia“ und tr „folyo“ heißen Folie, harmlos. de/en: verständlich. ja スリムフォリオ / ko 슬림폴리오: aussprechbar. id/hi: keine negative Bedeutung bekannt. Bis auf nl/es eigene Einschätzung, nicht muttersprachlich geprüft.
- **play_store:** Keine App „Slimfolio“ (https://play.google.com/store/search?q=Slimfolio&c=apps&hl=en&gl=US und &hl=de&gl=DE, auch gl=IN/ES/BR/FR). Der Bestandteil „Folio“ ist im PDF-/Scanner-Umfeld verbreitet: „Folio — Document Scanner & OCR“ (https://play.google.com/store/apps/details?id=com.mekk.folio), „Folio PDF Editor, Reader, Scan“ (https://play.google.com/store/apps/details?id=com.logicgategames.folio), „Folio: PDF Reader & Scanner“ (https://play.google.com/store/apps/details?id=com.mozdev.folio).
- **app_store:** Keine App in us/de/gb/in/br/jp (https://itunes.apple.com/search?term=Slimfolio&entity=software&country=us&limit=50, analog de).
- **domains:** slimfolio.com: registriert seit 10.02.2011 bei GoDaddy (https://rdap.verisign.com/com/v1/domain/slimfolio.com). slimfolio.app: 404 = nicht registriert (https://pubapi.registry.google/rdap/domain/slimfolio.app).
- **trademarks:** DPMAregister (DE+EM+IR): „slimfolio“ 0 (https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22slimfolio%22%29&lang=de); „slim folio“ 0; „?slim?folio?“ in Kl. 9/42 0. „?folio“ in Kl. 9/42: 362 Treffer, u. a. FOLIO (IR 1062771), Folio (IR 1688567) (https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22%3Ffolio%22%29%20UND%20%28kl%3D9%20ODER%20kl%3D42%29&lang=de), also ein schwacher, verbreiteter Bestandteil. Websuche: kein Produkt „Slimfolio“. Nicht geprüft: TMview, EUIPO, UKIPO, WIPO GBD, USPTO.
- **score:** 5.5
- **verdict:** möglich

### LimitPDF

- **store_title_example:** LimitPDF: Photos to Small PDF (29 Zeichen)
- **idea:** Sagt wörtlich, worum es geht (PDF unter einem Limit) und ist sofort verständlich. Aber rein beschreibend: vermutlich schwer als Marke zu schützen (eigene Einschätzung, nicht juristisch geprüft). Kann auch als „eingeschränkte PDF“ gelesen werden.
- **language_check:** „Limit“ bzw. „límite/limite“ ist in de, nl, pl, tr, es, it, fr und pt verständlich; „PDF“ ist überall bekannt. ja リミットPDF / ko 리밋PDF: aussprechbar. id/hi: verständlich. Keine negativen Bedeutungen bekannt. Eigene Einschätzung, nicht muttersprachlich geprüft.
- **play_store:** Keine App „LimitPDF“ (https://play.google.com/store/search?q=LimitPDF&c=apps&hl=en&gl=US, analog de/DE). Ähnliche Wörter: „PDF No Limit - PDF Editor“ (https://play.google.com/store/apps/details?id=com.pdfnolimit.app) und in DE „No Limit PDF Reader - AI Tools“, beide mit gegenteiliger Bedeutung.
- **app_store:** Keine App in us/de/gb (https://itunes.apple.com/search?term=LimitPDF&entity=software&country=us&limit=50, analog de). Außerhalb der Stores gibt es eine Mac-App mit gleicher Funktion: „PDF Size Limit“, Einmalkauf 20 $ (https://flaviocopes.com/apps/pdf-size-limit/). Konzeptnah, Verwechslungsgefahr.
- **domains:** limitpdf.com: 404 = nicht registriert (https://rdap.verisign.com/com/v1/domain/limitpdf.com). limitpdf.app: 404 = nicht registriert (https://pubapi.registry.google/rdap/domain/limitpdf.app). Beide frei.
- **trademarks:** DPMAregister (DE+EM+IR): „limitpdf“ 0 (https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22limitpdf%22%29&lang=de); „limit pdf“ 0; „?limit?pdf?“ in Kl. 9/42 0. Websuche: keine App „LimitPDF“. Nicht geprüft: TMview, EUIPO, UKIPO, WIPO GBD, USPTO.
- **score:** 5
- **verdict:** möglich

### Byteslim

- **store_title_example:** Byteslim: Photos to Small PDF (29 Zeichen)
- **idea:** „weniger Bytes“: technisch und kurz, sagt aber nichts über Fotos oder PDF und spricht eher Technikaffine an.
- **language_check:** ja: バイト bedeutet neben „Byte“ auch umgangssprachlich „Teilzeitjob“, harmlos (https://www.nihongomaster.com/japanese/dictionary/word/9160/baito-%E3%83%90%E3%82%A4%E3%83%88). nl: „slim“ = klug, positiv (https://www.learndutch.org/?p=5798). es/pt: Prothese-„e“ bei „slim“ (https://pmc.ncbi.nlm.nih.gov/articles/PMC4870387). „Byte“ ist in allen Zielsprachen ein bekannter IT-Begriff. Sonst eigene Einschätzung, keine negativen Bedeutungen bekannt.
- **play_store:** Keine App „Byteslim“ (https://play.google.com/store/search?q=Byteslim&c=apps&hl=en&gl=US, analog de/DE sowie gl=IN/ES/BR/FR).
- **app_store:** Keine App „Byteslim“ in us/de/gb/in/br/jp (https://itunes.apple.com/search?term=Byteslim&entity=software&country=us&limit=50). Aber „SlimByte: Phone Storage Saver“ (https://apps.apple.com/us/app/slimbyte-phone-storage-saver/id6742334573): gleiche Bestandteile in umgekehrter Reihenfolge, Utility-Bereich. Erhebliches Verwechslungsrisiko.
- **domains:** byteslim.com: registriert seit 19.02.2024 bei Cloudflare (https://rdap.verisign.com/com/v1/domain/byteslim.com). byteslim.app: 404 = nicht registriert (https://pubapi.registry.google/rdap/domain/byteslim.app).
- **trademarks:** DPMAregister (DE+EM+IR): „byteslim“ 0 (https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22byteslim%22%29&lang=de); „byte slim“ 0; „?byte?slim?“ in Kl. 9/42 0; „slimbyte“ 0. Websuche „byteslim“: kein Produkt. Nicht geprüft: TMview, EUIPO, UKIPO, WIPO GBD, USPTO.
- **score:** 4.5
- **verdict:** möglich

### Plumedoc

- **store_title_example:** Plumedoc: Photos to Light PDF (29 Zeichen)
- **idea:** „plume“ = Feder (frz.; vgl. pluma/piuma): federleichtes Dokument. Schöne Metapher in romanischen Sprachen, für en/de-Nutzer aber nicht selbsterklärend.
- **language_check:** fr: „plume“ = Feder, Schreibfeder, positiv (https://www.vocabulary.com/dictionary/fr/plume). es/pt „pluma“, it „piuma“: verwandt und verständlich. en: „plume“ = Feder, aber auch Rauchfahne. de/nl/pl/tr: Aussprache uneinheitlich (plüm/plume/pluːm). ja/ko/id/hi: keine negative Bedeutung bekannt. Bis auf fr eigene Einschätzung.
- **play_store:** Keine App „Plumedoc“ (https://play.google.com/store/search?q=Plumedoc&c=apps&hl=en&gl=US, analog de/DE sowie gl=IN/ES/BR/FR).
- **app_store:** Keine App in us/de/gb/in/br/jp (https://itunes.apple.com/search?term=Plumedoc&entity=software&country=us&limit=50).
- **domains:** plumedoc.com: registriert am 11.07.2026 bei NameCheap (https://rdap.verisign.com/com/v1/domain/plumedoc.com). plumedoc.app: 404 = nicht registriert (https://pubapi.registry.google/rdap/domain/plumedoc.app).
- **trademarks:** DPMAregister: „plumedoc“ und „plume doc“ 0 (https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22plumedoc%22%29&lang=de). Der prägende Bestandteil „PLUME“ ist in Kl. 9/42 mehrfach geschützt: Plume Design, Inc., IR 1378434 (Kl. 9 WLAN-Hardware, Kl. 42 Netzwerkdienste, EU-Schutz bewilligt) (https://register.dpma.de/DPMAregister/marke/registerir?AKZ=1378434), IR 1757980 PLUME (gleicher Inhaber), EM 008382467 „Plume“ (Dalton Maag Ltd, Kl. 9 Schriftarten) (https://register.dpma.de/DPMAregister/marke/registerhabm?AKZ=008382467). Erhebliches Markenrisiko. Nicht geprüft: TMview, EUIPO, UKIPO, WIPO GBD, USPTO.
- **score:** 3.5
- **verdict:** verworfen

### Packlite

- **store_title_example:** Packlite: Photos to Small PDF (29 Zeichen)
- **idea:** „pack light“ (leicht packen, Reisebild wie beim Handgepäck): Fotos leicht verpacken. Die Metapher passt, aber der Name ist schon vergeben und sagt nicht „PDF“.
- **language_check:** en: Redewendung „pack light“ verständlich. de/nl: „pack“ verständlich. es/it/pt/fr/pl/tr: „lite“ wird teils „li-te“ gelesen. ja パックライト / ko 팩라이트: aussprechbar. Keine negativen Bedeutungen bekannt. Eigene Einschätzung, nicht muttersprachlich geprüft.
- **play_store:** Keine App „Packlite“ (https://play.google.com/store/search?q=Packlite&c=apps&hl=en&gl=US, analog de/DE).
- **app_store:** Die iTunes-Suche us/de ohne Treffer (https://itunes.apple.com/search?term=Packlite&entity=software&country=us&limit=50), aber die Websuche findet die App „PackLite“ (SaboTech LLC, Business, KI-Packliste) (https://apps.apple.com/mm/app/packlite/id6514292682). Identischer App-Name, andere Kategorie.
- **domains:** packlite.com: registriert seit 15.02.2000, Spaceship (https://rdap.verisign.com/com/v1/domain/packlite.com). packlite.app: registriert seit 10.03.2023, Cloudflare (https://pubapi.registry.google/rdap/domain/packlite.app). Beide vergeben.
- **trademarks:** DPMAregister: „packlite“ 0 (https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22packlite%22%29&lang=de). „pack lite“ liefert EM 008953077 „V-PACK LITE“ (Cristobal Meseguer S.A., Kl. 16/17/22 Verpackung), andere Klassen. „packl?“ in Kl. 9/42: u. a. PACKLINK, PACKLEAP, keine identische Marke. Nicht geprüft: TMview, EUIPO, UKIPO, WIPO GBD, USPTO.
- **score:** 3
- **verdict:** verworfen

### Pagelite

- **store_title_example:** Pagelite: Photos to Small PDF (29 Zeichen)
- **idea:** „Page lite“: leichte Seiten. Klar und kurz, aber klanglich identisch mit einer existierenden Scanner-App.
- **language_check:** en: „lite“ = „light“ gesprochen. es/it/pt/pl/tr: „lite“ wird teils „li-te“ gelesen, „page“ uneinheitlich. ja ページライト / ko 페이지라이트: natürlich. Keine negativen Bedeutungen bekannt. Eigene Einschätzung.
- **play_store:** Keine App „Pagelite“ (https://play.google.com/store/search?q=Pagelite&c=apps&hl=en&gl=US). Aber „Pagelight: Scanner OCR“ auf Play (https://play.google.com/store/search?q=Pagelight&c=apps&hl=en&gl=US): gleiche Kategorie (Dokumente scannen), englisch gleich ausgesprochen.
- **app_store:** Keine App „Pagelite“ in us/de/gb/in/br/jp. Aber „Pagelight: Scanner OCR“ (BLOOMWISE SAS) (https://apps.apple.com/us/app/pagelight-scanner-ocr/id6773071689). Gleiche Kategorie, klanggleich.
- **domains:** pagelite.com: registriert seit 28.06.2005, TurnCommerce/NameBright (https://rdap.verisign.com/com/v1/domain/pagelite.com). pagelite.app: 404 = nicht registriert (https://pubapi.registry.google/rdap/domain/pagelite.app).
- **trademarks:** DPMAregister: „pagelite“ 0, „page lite“ 0 (https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22pagelite%22%29&lang=de). „pagel?“ in Kl. 9/42: u. a. PAGELY (EM 018652417, eingetragen), PAGELOOT (EM 018460609) (https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22pagel%3F%22%29%20UND%20%28kl%3D9%20ODER%20kl%3D42%29&lang=de). Pagely ist ein WordPress-Hoster und eine GoDaddy-Marke (https://pagely.com/). Nicht geprüft: TMview, EUIPO, UKIPO, WIPO GBD, USPTO.
- **score:** 3
- **verdict:** verworfen

### Docsnug

- **store_title_example:** Docsnug: Photos to Small PDF (28 Zeichen)
- **idea:** „snug“ = passt eng/genau: das Dokument sitzt knapp unter der Grenze. Inhaltlich die genaueste Metapher, aber außerhalb des Englischen kaum verstanden. Beide Domains sind frei.
- **language_check:** en: „snug fit“ klar. Sonst nicht verständlich: de/fr/it/pl/tr/id/hi kennen das Wort nicht (eigene Einschätzung). es/pt: Prothese-„e“ („esnug“) (https://pmc.ncbi.nlm.nih.gov/articles/PMC4870387). Der Vokal /ʌ/ wird uneinheitlich ausgesprochen (snug/snag/snüg). ja/ko: aussprechbar. Keine negativen Bedeutungen bekannt.
- **play_store:** Keine App „Docsnug“ (https://play.google.com/store/search?q=Docsnug&c=apps&hl=en&gl=US, analog de/DE).
- **app_store:** Keine App in us/de (https://itunes.apple.com/search?term=Docsnug&entity=software&country=us&limit=50).
- **domains:** docsnug.com: 404 = nicht registriert (https://rdap.verisign.com/com/v1/domain/docsnug.com). docsnug.app: 404 = nicht registriert (https://pubapi.registry.google/rdap/domain/docsnug.app). Beide frei.
- **trademarks:** DPMAregister: „docsnug“ 0 (https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22docsnug%22%29&lang=de). Der prägende Bestandteil SNUG ist in Kl. 9 geschützt, u. a. EM 015375041 „Snug“ (Inhaber G. M. Laporta, GB), Kl. 9: „herunterladbare Computersoftware für die Projekt-, Dokument- und Datenbankverwaltung“ (https://register.dpma.de/DPMAregister/marke/registerhabm?AKZ=015375041). Das ist direkt Dokument-Software, also hohes Kollisionsrisiko. Außerdem EM 015891252 SNUG (Texecom, Kl. 9 Software) und EM 018162938 SNUG (N-Cubator B.V., Kl. 9/35/38/41). Liste: https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22%3Fsnug%3F%22%29%20UND%20%28kl%3D9%20ODER%20kl%3D42%29&lang=de. In den USA gibt es zudem die Marke SNUG (Nachlassplanung) laut https://trademarks.justia.com/868/57/snug-86857028.html. Nicht geprüft: TMview, EUIPO, UKIPO, WIPO GBD, USPTO direkt.
- **score:** 3
- **verdict:** verworfen

### SnugPDF

- **store_title_example:** SnugPDF: Photos to Small PDF (28 Zeichen)
- **idea:** Wie Docsnug: eine PDF, die genau passt. „PDF“ macht den Namen verständlicher, der prägende Teil bleibt aber „SNUG“.
- **language_check:** Wie Docsnug: außerhalb des Englischen kaum verstanden; es/pt mit Prothese-„e“ (https://pmc.ncbi.nlm.nih.gov/articles/PMC4870387). Keine negativen Bedeutungen bekannt (eigene Einschätzung).
- **play_store:** Keine App „SnugPDF“ (https://play.google.com/store/search?q=SnugPDF&c=apps&hl=en&gl=US, analog de/DE).
- **app_store:** Keine App in us/de (https://itunes.apple.com/search?term=SnugPDF&entity=software&country=us&limit=50). Websuche: nur die PHP-Bibliothek „snugcomponents/pdf-generator“ (https://packagist.org/packages/snugcomponents/pdf-generator).
- **domains:** snugpdf.com: registriert am 23.05.2025 bei NameCheap (https://rdap.verisign.com/com/v1/domain/snugpdf.com). snugpdf.app: 404 = nicht registriert (https://pubapi.registry.google/rdap/domain/snugpdf.app).
- **trademarks:** DPMAregister: „snugpdf“ 0 (https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22snugpdf%22%29&lang=de). Gleiches SNUG-Problem wie bei Docsnug: EM 015375041 „Snug“, Kl. 9 Dokumentverwaltungs-Software (https://register.dpma.de/DPMAregister/marke/registerhabm?AKZ=015375041). Nicht geprüft: TMview, EUIPO, UKIPO, WIPO GBD, USPTO.
- **score:** 2.5
- **verdict:** verworfen

### Leanpage

- **store_title_example:** Leanpage: Photos to Small PDF (29 Zeichen)
- **idea:** „lean page“: schlanke Seite. Nur einen Buchstaben von der bekannten Landingpage-Marke „Leadpages“ entfernt.
- **language_check:** „lean“ ist außerhalb des Englischen wenig bekannt; es/pt lesen „le-an“. ja リーンページ / ko 린페이지: aussprechbar. Keine negativen Bedeutungen bekannt. Eigene Einschätzung.
- **play_store:** Keine App „Leanpage“ (https://play.google.com/store/search?q=Leanpage&c=apps&hl=en&gl=US, analog de/DE).
- **app_store:** Keine App in us/de (https://itunes.apple.com/search?term=Leanpage&entity=software&country=us&limit=50). Websuche liefert fast nur Leadpages, einen Landingpage-Builder aus Minneapolis, gegründet 2012 (https://www.leadpages.com/about, https://linkedin.com/company/leadpages). Hohe Verwechslungsgefahr mit einer etablierten Softwaremarke.
- **domains:** leanpage.com: registriert seit 07.11.2014, TurnCommerce/NameBright (https://rdap.verisign.com/com/v1/domain/leanpage.com). leanpage.app: 404 = nicht registriert (https://pubapi.registry.google/rdap/domain/leanpage.app).
- **trademarks:** DPMAregister: „leanpage“ 0, „?lean?page?“ in Kl. 9/42 0 (https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22leanpage%22%29&lang=de). „leadpages“ in DE/EM/IR ebenfalls 0 (https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22leadpages%22%29&lang=de). US-Marke „Leadpages“ nicht geprüft (USPTO nicht erreichbar); Verwechslung mit der Marke bleibt das Hauptrisiko.
- **score:** 2.5
- **verdict:** verworfen

### Kilodoc

- **store_title_example:** Kilodoc: Photos to Small PDF (28 Zeichen)
- **idea:** „Kilo“ (Gewicht, Kilobyte) + „doc“. Überall leicht aussprechbar, aber „Kilo-Doc“ liest sich auch als „Gewichts-Doktor“ (Diät-Assoziation). Außerdem gibt es eine PDF-Kompressions-App namens „Kilo“.
- **language_check:** tr: „kilo“ steht für Körpergewicht, „kilo vermek“ = abnehmen (https://kaikki.org/dictionary/Turkish/meaning/k/ki/kilo.html). Zusammen mit „doc“ (umgangssprachlich Doktor) ergibt sich in en/de/tr eine Diät-Arzt-Assoziation (eigene Einschätzung). Aussprache in allen 13 Sprachen problemlos (kilo ist international). Keine obszönen Bedeutungen bekannt.
- **play_store:** Keine App „Kilodoc“ (https://play.google.com/store/search?q=Kilodoc&c=apps&hl=en&gl=US). Aber „Kilo: Compress PDF to KB“ (https://play.google.com/store/apps/details?id=kas.kilo): gleiche Kategorie, gleicher prägender Bestandteil.
- **app_store:** Keine App „Kilodoc“ in us/de (https://itunes.apple.com/search?term=Kilodoc&entity=software&country=us&limit=50). Websuche: „Kilo Code“ (KI-Coding-Tool) mit Dokumentation „Kilo docs“ (https://github.com/kilo-org/docs).
- **domains:** kilodoc.com: registriert seit 24.07.2020 bei GoDaddy (https://rdap.verisign.com/com/v1/domain/kilodoc.com). kilodoc.app: 404 = nicht registriert (https://pubapi.registry.google/rdap/domain/kilodoc.app).
- **trademarks:** DPMAregister: „kilodoc“ und „kilo doc“ 0; „?kilo?doc?“ in Kl. 9/42 0. „kilo“ in Kl. 9/42: 16 Treffer, u. a. KILO EM 016262602 (Piaggio Fast Forward, Kl. 7/9) (https://register.dpma.de/DPMAregister/marke/registerhabm?AKZ=016262602), KILO EM 016636623 (A Thousand Grams B.V., Kl. 20/35/42), KILO HEALTH EM 018510993, KILO ENGINE EM 019177850 (https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22kilo%22%29%20UND%20%28kl%3D9%20ODER%20kl%3D42%29&lang=de). Nicht geprüft: TMview, EUIPO, UKIPO, WIPO GBD, USPTO.
- **score:** 2
- **verdict:** verworfen

### KiloPDF

- **store_title_example:** KiloPDF: Photos to Small PDF (28 Zeichen)
- **idea:** „Kilo“ + „PDF“: klingt nach „PDF in KB“. Kollidiert direkt mit der bestehenden App „Kilo: Compress PDF to KB“.
- **language_check:** Aussprache in allen 13 Sprachen problemlos. tr: „kilo“ = Körpergewicht (https://kaikki.org/dictionary/Turkish/meaning/k/ki/kilo.html), harmlos. Keine negativen Bedeutungen bekannt (eigene Einschätzung).
- **play_store:** Keine App „KiloPDF“, aber „Kilo: Compress PDF to KB“ (https://play.google.com/store/apps/details?id=kas.kilo), gefunden über https://play.google.com/store/search?q=KiloPDF&c=apps&hl=en&gl=US. Gleiche Kategorie, gleicher Markenkern: nach der strengen Regel verworfen.
- **app_store:** Keine App „KiloPDF“ in us/de (https://itunes.apple.com/search?term=KiloPDF&entity=software&country=us&limit=50).
- **domains:** kilopdf.com: registriert am 25.05.2026 bei Cloudflare (https://rdap.verisign.com/com/v1/domain/kilopdf.com). Websuche fand dazu kein Produkt. kilopdf.app: 404 = nicht registriert (https://pubapi.registry.google/rdap/domain/kilopdf.app).
- **trademarks:** DPMAregister: „kilopdf“ und „kilo pdf“ 0; „?kilo?pdf?“ in Kl. 9/42 0 (https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22kilopdf%22%29&lang=de). KILO-Marken in Kl. 9/42 wie bei Kilodoc. Nicht geprüft: TMview, EUIPO, UKIPO, WIPO GBD, USPTO.
- **score:** 1.5
- **verdict:** verworfen

## Gegenprüfung

## Ergebnis der Gegenprüfung (13.12.2026, nur GET-Abfragen und Suchen)

Geprüft wurden die fünf nicht verworfenen Kandidaten: Slimpage, Sizeguard, Slimfolio, LimitPDF und Byteslim.

- **Byteslim:** Sollte verworfen werden. Die iOS-App „SlimByte: Phone Storage Saver“ komprimiert ebenfalls Dateien, nutzt die gleichen Bestandteile in umgekehrter Reihenfolge und ist früher am Markt.
- **Slimpage und Sizeguard:** Weiterhin die tragfähigsten Namen. Beide haben aber Risiken, die der erste Agent nicht oder zu schwach bewertet hat:
  - Slimpage: Das Präfix „Slim“ ist bei Kompressions-Apps sehr voll (Slim PDF, PDF Slim, SlimFile, SlimPix, SlimPic, SlimPhoto …). Die Domain slimpages.com ist seit 2025 vergeben. „Slim“ ruft im App Store eine Diät- und Körper-Assoziation hervor.
  - Sizeguard: Seit Oktober 2026 nutzt eine Shopify-App den identischen Namen für Software, dazu passend wurde sizeguard.com frisch registriert.
- **Slimfolio:** Rechtlich kein Konflikt gefunden. „Slim Folio“ ist aber ein gängiger Produktname für Tablet-Hüllen (Logitech, Griffin, Belkin), und „Folio“ ist in der PDF-Kategorie massiv besetzt. Für die Auffindbarkeit ist der Name schlecht.
- **LimitPDF:** Rein beschreibend. Die Konkurrenz-App „PDF Scanner: Size Limit“ (Play und iOS) bietet genau dieselbe Funktion, und pdflimit.com wurde im Juli 2026 frisch registriert.

## Was abgefragt wurde
- **Google Play:** Suche mit Namensvarianten (Leerzeichen, Plural, Zusatz „PDF“, umgekehrte Reihenfolge, z. B. slimbyte und pdflimit) in en-US, de-DE und en-IN. Den exakten Namen zusätzlich in es-ES, pt-BR, fr-FR, it-IT, nl-NL, pl-PL, tr-TR, id-ID, ja-JP, ko-KR und en-GB. Detailseiten der relevanten Treffer gelesen.
  - Einschränkung: Für nl, pl und tr lieferte Play nur 1 bis 3 Ergebnisse pro Suche, die Abdeckung dort ist also eingeschränkt.
- **iTunes Search API:** Varianten in us/de, exakter Name in 12 weiteren Storefronts. Lookup per App-ID für SlimByte, PDF Slim und „PDF Scanner: Size Limit“.
  - HTTP 403 (Rate-Limit), also ungeprüft: „slim page“ in us, „pdf size limit“ in de, Slimpage in jp, Sizeguard in gb.
  - Außerhalb der USA scheint die Suche nur exakte Wörter zu finden; 0 Treffer heißt dort: keine App mit diesem Wort.
- **RDAP (.com über Verisign, .app über Google Registry):** Namen plus Varianten wie slimpages, pdflimit, slimbyte sowie get…/…app-Formen.
- **DPMAregister-Expertensuche (Datenbestände DE, EM, IR):** Viele Platzhalter- und Schreibvarianten.
  - Gegenprobe zur Platzhalter-Syntax: sizeg? findet SizeGERMANY, inh=logitech? findet SIGNATURE SLIM.
  - Wichtig: Bei genau einem Treffer zeigt das DPMA direkt die Detailseite statt einer Liste. Diese Fälle habe ich einzeln geprüft. Bei allen Kandidaten-Abfragen meldete das DPMA ausdrücklich „keine Treffer“.

## Nicht abfragbar (wichtig: nicht geprüft heißt nicht frei)
- **TMview (www.tmdn.org):** Der Proxy meldete „502 Bad Gateway“ beim Verbindungsaufbau. Nationale Register von ES, FR, IT, PL, TR, Benelux, PT usw. sind damit ungeprüft.
- **EUIPO eSearch:** Keine Antwort (Verbindung abgebrochen). EU-Marken wurden ersatzweise nur über den EM-Bestand im DPMAregister geprüft.
- **UKIPO:** HTTP 403. UK-Marken sind ungeprüft.
- **WIPO Global Brand Database:** Die Seite ist erreichbar, die Suche läuft aber über ein Captcha, das ich nicht umgangen habe. Nicht geprüft.
- **Erneuter Test von TMview/EUIPO/UKIPO/WIPO:** Ein zweiter Versuch mit anderen Adressen wurde von der Berechtigungsprüfung dieser Sitzung abgelehnt und nicht wiederholt.
- **USPTO:** Nicht in der Proxy-Freigabe. US-Marken sind nur indirekt über die Websuche (Justia, Markinton) betrachtet, also nicht verlässlich geprüft.
- **WebFetch war gesperrt** (Host nicht freigegeben) für: trademark.justia.com, apps.shopify.com, sizeguard.com, pdflimit.com, byteslim.com, slimfolio.com. Inhaber und Inhalt dieser Domains bleiben unbekannt. Was dort steht, stammt nur aus Auszügen der Websuche.
- **Nationale Register gar nicht abgefragt:** OEPM (ES), INPI (FR), UIBM (IT), UPRP (PL), TÜRKPATENT, BOIP (Benelux), INPI (PT), INPI (BR), IP India, J-PlatPat (JP), KIPRIS (KR).
- **Sprachprüfung:** Nur über Websuche und Wörterbuchquellen, keine Muttersprachler. Rückschlüsse auf Domain-Verkaufsportale (Squadhelp, Efty, HugeDomains) leiten sich nur aus den Nameservern bzw. dem Registrar ab und sind unbestätigt.

## Empfehlung
Vor der Entscheidung zwischen Slimpage und Sizeguard eine professionelle Markenrecherche beauftragen: Kl. 9 und 42, EU, UK, US sowie die Länder TR, PL und BR.

## Rohdaten
Alle Dateien liegen unter (Rohdaten der Recherche, nicht im Repo)
- Play-Suchen: play_a.json, play_b.json
- iTunes-Suchen: it_a.json, it_b.json
- DPMA-Abfragen und Ergebnisse: dpma/q1.txt bis q5.txt und dpma/r0.json bis r5.json
- RDAP-Antworten: rdap_com_*.json, rdap_app_*.json
- Play-Detailseiten: pd/*.html

### Slimpage — nicht widerlegt

Keinen ernsten Konflikt gefunden, aber mehr Gedränge, als der erste Agent gemeldet hat.

**Stores**
- Keine App „Slimpage“, „Slim Page“, „Slimpages“ oder „Slim Pages“, auch nicht mit dem Zusatz „PDF“.
- Google Play: geprüft in 14 Ländern/Sprachen (en-US, de-DE, en-IN, en-GB, es-ES, pt-BR, fr-FR, it-IT, nl-NL, pl-PL, tr-TR, id-ID, ja-JP, ko-KR).
- iTunes: Varianten in us/de, exakter Name in gb, fr, es, it, br, kr, tr, pl, nl, in, id. jp ergab HTTP 403 und ist ungeprüft.

**Vom ersten Agenten übersehen:** Das Präfix „Slim“ ist bei Kompressions-Apps noch dichter besetzt als gemeldet:
- „Slim PDF“ (com.slimpdf): komprimiert PDFs, 100+ Installationen, aktualisiert am 22.11.2026
- „PDF Slim - Reduce PDF Size“ (iOS, MBG Studio, veröffentlicht 07.07.2026)
- „SlimFile“ (com.slimfile.app, 10K+, komprimiert Bilder und PDFs; zweite App com.an5s.slimfile)
- „SlimPix - Compress & Cleanup“ (1K+), „SlimPic: Compress & Convert“, „SlimPhoto - Compress Rescale“

Dazu kommen die bereits bekannten SlimPDF, DocSlim und SlimScan. Eine identische Kollision gibt es nicht, aber der Name hat wenig Kennzeichnungskraft und verschwindet in der Store-Suche.

**Domains**
- Neu: slimpages.com (Plural) wurde am 21.05.2025 bei Hostinger registriert und ist geparkt.
- slimpage.com ist bestätigt seit 2010 bei NameBright registriert.
- slimpage.app ist frei (404).

**Marken (DPMAregister: DE, EM, IR)**
- 0 Treffer für: ?slim?page?, ?slimpag?, ?slim page?, ?slim-page?, slympage?
- 0 Treffer für slim?pdf? in Kl. 9/42.
- Logitech hat in DE/EM/IR nur SIGNATURE SLIM (IR 1861908, Kl. 9: Tastaturen).
- US: Die Websuche (Justia) fand keinen Eintrag SLIMPAGE oder SLIM PAGE. Das ist keine USPTO-Abfrage.

**Sprache**
- „Slim“ meint auf ja/ko vor allem die Körperfigur (Quelle: Websuche, siehe Belege).
- Die iTunes-Suche „slimpage“ (us) liefert fast nur Schlankmach-Foto-Apps. Das bringt eine Diät-Assoziation und erschwert die Store-Suche.
- Englischer Slang „slim“ = Kokain, laut Websuche-Auszug aus Wiktionary. Nicht selbst geprüft, randständig.

**Fazit:** Weiter tragbar, aber schwach.

**Belege**

**Play-Suche**
- https://play.google.com/store/search?q=slimpage&c=apps&hl=en&gl=US (analog „slim pages“, „slim page pdf“ in de/DE und en/IN)

**Play-Detailseiten**
- https://play.google.com/store/apps/details?id=com.slimpdf
- https://play.google.com/store/apps/details?id=com.slimfile.app
- https://play.google.com/store/apps/details?id=com.one4studio.slimpix
- https://play.google.com/store/apps/details?id=com.muxijinnian.slim_pic
- https://play.google.com/store/apps/details?id=com.vsinfotech.slimphoto

**iTunes**
- „PDF Slim“: https://itunes.apple.com/lookup?id=6787603119&country=us
- Suche: https://itunes.apple.com/search?term=slimpage&entity=software&country=us&limit=50 (Treffer: „Make Me Thin - Photo Slim…“, „Slim Body Photo Montage…“)

**RDAP**
- https://rdap.verisign.com/com/v1/domain/slimpages.com (registriert 2025-05-21, Hostinger, NS DNS-PARKING.COM)
- https://rdap.verisign.com/com/v1/domain/slimpage.com (2010-02-16, NameBright)
- https://pubapi.registry.google/rdap/domain/slimpage.app (404)

**DPMA**
- https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22%3Fslim%3Fpage%3F%22%29&lang=de
- https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22slim%3Fpdf%3F%22%29%20UND%20%28kl%3D9%20ODER%20kl%3D42%29&lang=de
- https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22%3Fslim%3F%22%29%20UND%20%28inh%3D%22logitech%3F%22%29&lang=de

**Sprache**
- https://dictionary.langeek.co/en-JA/word/170134
- https://en.wiktionary.org/wiki/slim (nur über die Websuche, Seite selbst nicht abrufbar)

### Sizeguard — nicht widerlegt

Keine Store-Kollision, aber mittleres Risiko durch eine gleichnamige Software, die ein Dritter bereits nutzt.

**Stores**
- Keine App „Sizeguard“, „Size Guard“, „Sizeguard PDF“, „Size Guard PDF“ oder „Size Guardian“ auf Google Play (14 Länder/Sprachen).
- iTunes: keine Treffer in us/de (Varianten) und in fr, es, it, br, jp, kr, tr, pl, nl, in, id (exakter Name). gb ergab HTTP 403 und ist ungeprüft.

**Gleiche Bezeichnung außerhalb der Stores**
- Shopify-App „SizeGuard“ (Kipline/Keepline): Bestandsüberwachung nach Größen, 49 $/Monat, Start laut PickYourApp am 02.10.2026.
- sizeguard.com wurde am 25.10.2026 bei Cloudflare registriert. Ein Zusammenhang mit der Shopify-App ist möglich, aber nicht belegt; die Seite war nicht abrufbar.
- Zusätzlich gefunden: Chrome-Erweiterung „PR Size Guard“ und npm-Paket „bundle-size-guardian“. „Size guard“ ist in Entwickler-Tools ein gängiger Begriff.

**Risiko (eigene, nicht juristische Einschätzung)**
- Der Shopify-Anbieter nutzt den identischen Namen für Software (SaaS, Nähe zu Kl. 42) früher als wir. Meldet er eine Marke an, können Kl. 9 (App) und Kl. 42 als ähnlich gelten.
- In den USA können aus der Benutzung Rechte entstehen (common law). Die Zielgruppe ist aber eine andere (Shop-Händler).

**Marken (DPMAregister: DE, EM, IR)**
- 0 Treffer für: ?size?guard?, ?sizeguard?, ?size guard?, sizegard?, ?size gard?, sise?guard?, size?guard?, size?gard?, sizeguardian?
- Wörter mit der Endung „guard“ gibt es in Kl. 9/42 sehr oft (2.446 Treffer). Der Bestandteil ist also schwach.
- US: Die Websuche (Justia) fand keinen Eintrag SIZEGUARD oder SIZE GUARD. Das ist keine USPTO-Abfrage.

**Sprache**
- tr: „size“ heißt „Ihnen/euch“, harmlos.
- Eigene Einschätzung: „Guard“ lässt an eine Sicherheits- oder Antiviren-App denken. Das ist eher ein Positionierungsproblem als ein Konflikt.

**Belege**

**Play / iTunes**
- https://play.google.com/store/search?q=size%20guard&c=apps&hl=en&gl=US
- https://itunes.apple.com/search?term=size%20guard&entity=software&country=us&limit=50 (nur „TradeGuard – Position Sizer“ u. Ä., Finanz-Apps)

**Shopify-App (nur über Websuche, apps.shopify.com war per WebFetch gesperrt)**
- https://apps.shopify.com/kipline-sizeguard-app
- https://pickyourapp.com/products/kipline-sizeguard-app

**Entwickler-Tools**
- https://chromewebstore.google.com/detail/aocgeehlmphdifgneamgebpjlgpakjio
- https://www.pkgstats.com/pkg:bundle-size-guardian

**RDAP**
- https://rdap.verisign.com/com/v1/domain/sizeguard.com (2026-10-25, Cloudflare)
- https://pubapi.registry.google/rdap/domain/sizeguard.app (404)

**DPMA**
- https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22size%3Fguard%3F%22%29%20ODER%20%28marke%3D%22size%3Fgard%3F%22%29%20ODER%20%28marke%3D%22sizeguardian%3F%22%29&lang=de
- https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22%3Fguard%22%29%20UND%20%28kl%3D9%20ODER%20kl%3D42%29&lang=de

### Slimfolio — nicht widerlegt

Kein Konflikt mit einer eingetragenen Marke gefunden. Für die Auffindbarkeit ist der Name aber schlecht.

**Vom ersten Agenten übersehen**
- „Slim Folio“ ist ein etablierter Produktname für Tablet-Tastaturhüllen, also Kl.-9-Waren: Logitech „Slim Folio“ und „Slim Folio Pro“, dazu Griffin und Belkin „Slim Folio“.
- Die Websuche nach „Slimfolio“ liefert fast nur Logitech. Ranking und Wiedererkennung sind damit praktisch aussichtslos.
- US-Marke SLIMFOLIO (Poetic Cases Inc., Serial 87248547, Reg. 5315093, Handyhüllen) ist laut der Drittquelle Markinton seit 10.05.2024 gelöscht. Bei der USPTO nicht verifiziert.
- Logitech hat in DE/EM/IR keine Marke „Slim Folio“ (DPMA: Inhaber logitech? mit „?slim?“ ergibt nur SIGNATURE SLIM).

**Stores**
- Keine App „Slimfolio“ oder „Slim Folio“.
- Die Play-Suche nach „Slimfolio“ liefert in allen 14 Ländern/Sprachen nur Apps namens „Folio“ aus dem PDF-Bereich: logicgategames, mekk, allient, app.folio.pdf, mozdev, pascusoftworks, Foliox.
- iOS: „Folio - PDF Two-Page Reader“, „FolioCue: PDF Studio“, „Foliofern: PDF Scanner“, „PDFToolFolio“.
- Der Bestandteil „Folio“ ist in der PDF-Kategorie also massiv besetzt.

**Domain**
- slimfolio.com (GoDaddy, seit 2011) nutzt die Nameserver NS1/NS2.SQUADHELP.COM. Vermutlich ist die Domain auf dem Namens-Marktplatz Atom/Squadhelp zum Verkauf gelistet. Das ist ein Rückschluss aus den Nameservern; einen Preis habe ich nicht gefunden.
- slimfolio.app ist frei.

**Marken (DPMAregister)**
- 0 Treffer für: ?slim?folio?, ?slim folio?, slimfoli?

**Sprache**
- Unauffällig. „folio“ heißt in es/pt Blatt, in id ist „folio“ ein Papierformat.

**Belege**

**Logitech und andere Hüllen**
- https://logitech.com/en-us/shop/p/slim-folio-ipad-keyboard-case.920-009473
- https://www.logitech.com/assets/65893/2/qsg-slim-folio-pro.pdf
- https://m.cdw.com/product/griffin-slim-folio-protective-cover-for-tablet/2976266
- https://www.mightyape.co.nz/product/10-belkin-slim-folio-stand-for-samsung-galaxy-tab/20861058

**US-Marke**
- https://markinton.com/trademark/slimfolio-87248547
- https://trademark.justia.com/872/48/slimfolio-87248547.html (nur über die Websuche, Justia war per WebFetch gesperrt)

**Stores**
- https://play.google.com/store/search?q=Slimfolio&c=apps&hl=en&gl=US
- https://itunes.apple.com/search?term=slim%20folio&entity=software&country=us&limit=50

**RDAP**
- https://rdap.verisign.com/com/v1/domain/slimfolio.com (NS1.SQUADHELP.COM)
- https://pubapi.registry.google/rdap/domain/slimfolio.app (404)

**DPMA**
- https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22%3Fslim%3Ffolio%3F%22%29&lang=de
- https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22%3Fslim%3F%22%29%20UND%20%28inh%3D%22logitech%3F%22%29&lang=de

### LimitPDF — nicht widerlegt

Kein identischer Konflikt. Der Name ist aber kaum von direkter Konkurrenz zu unterscheiden.

**Vom ersten Agenten übersehen**
- „PDF Scanner: Size Limit“ gibt es auf beiden Plattformen: Play com.appsdevacademy.pdfsizelimit (Racademyapp, 100+) und iOS id6794429090 (Rami Aayadah, veröffentlicht 07.09.2026, gleiche Bundle-ID). Die Kernfunktion ist identisch: Maximalgröße vor dem Scan wählen, das PDF bleibt unter dem Limit.
- Weitere Apps mit gleicher Funktion oder gleichen Wörtern: „FileMend: Fit File Size Limit“ (Play), „PDF Size Target Compressor“ (Play), „PDF No Limit - PDF Editor“ (OmniCraft Digital) und „No Limit PDF Reader - AI Tools“ (Niki Apps, 5K+).
- Die Play-Suche nach „LimitPDF“ zeigt genau diese Apps in de, es, pt, fr, it, nl, pl, id und gb.
- Bereits bekannt: Mac-App „PDF Size Limit“ (20 $).

**Domains**
- Neu: Die umgedrehte Domain pdflimit.com wurde am 18.07.2026 bei Cloudflare frisch registriert. Inhaber und Zweck unbekannt; die Seite war nicht abrufbar.
- limitpdf.com und limitpdf.app sind frei (beide 404, bestätigt).

**Marken (DPMAregister: DE, EM, IR)**
- 0 Treffer für: ?limit?pdf?, ?pdf?limit?, ?limit pdf?, ?pdf limit?, „pdf no limit“, „no limit pdf“, nolimitpdf, pdfnolimit
- „limit“ in Kl. 9/42: 103 Treffer, meist Slogans. Ein schwacher, verbreiteter Bestandteil.
- US: LIMIT (Luna AB, Serial 79262878, Kl. 9) laut Drittquelle Markinton aktiv. Waren nicht geprüft.

**Bewertung (eigene Einschätzung, nicht juristisch)**
- Der Name ist rein beschreibend und vermutlich schwer schützbar.
- Wir könnten Nachahmer nicht abwehren.
- Hohe Verwechslungsgefahr mit „PDF Scanner: Size Limit“ in der Store-Suche.

**Sprache**
- Unauffällig. „Limit“ wirkt eher einschränkend („Limited PDF“), die Konkurrenten werben dagegen mit „No Limit“.

**Belege**

**Play / iTunes**
- https://play.google.com/store/apps/details?id=com.appsdevacademy.pdfsizelimit
- https://itunes.apple.com/lookup?id=6794429090&country=us
- https://play.google.com/store/apps/details?id=com.hallel.filemendcompressconvert
- https://play.google.com/store/apps/details?id=com.moneyflow.pdftargetcompressor
- https://play.google.com/store/apps/details?id=com.pdfnolimit.app
- https://play.google.com/store/apps/details?id=com.pdfeditor.aipdfviewer
- https://play.google.com/store/search?q=LimitPDF&c=apps&hl=es&gl=ES
- https://flaviocopes.com/apps/pdf-size-limit/

**RDAP**
- https://rdap.verisign.com/com/v1/domain/pdflimit.com (2026-07-18, Cloudflare)
- https://rdap.verisign.com/com/v1/domain/limitpdf.com (404)
- https://pubapi.registry.google/rdap/domain/limitpdf.app (404)

**DPMA**
- https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22%3Flimit%3Fpdf%3F%22%29&lang=de
- https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22pdf%20no%20limit%22%29&lang=de
- https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22limit%22%29%20UND%20%28kl%3D9%20ODER%20kl%3D42%29&lang=de

**US**
- https://markinton.com/trademark/limit-79262878

### Byteslim — widerlegt

Ernster Konflikt: Es gibt schon eine App mit denselben zwei Wortbestandteilen in umgekehrter Reihenfolge, im selben Funktionsfeld.

**Die Konflikt-App: „SlimByte: Phone Storage Saver“**
- iOS, Entwickler Aleksandar Golubovic, Kategorie Utilities, veröffentlicht 17.08.2025, Bundle-ID app.slimbyte.
- Komprimiert Videos, um Speicher zu sparen, also wie unsere App Dateien verkleinern.
- Die iTunes-Suchen „byte slim“, „slimbyte“ und „slimbytes“ liefern sie in us und de als Treffer.
- slimbyte.app wurde am 20.02.2025 bei Cloudflare registriert; vermutlich die Produktseite. Die Websuche fand dort Links zu AGB und Datenschutz.
- slimbyte.com ist seit 2008 bei GoDaddy registriert, Nameserver eftydns.com. Vermutlich ist die Domain auf dem Verkaufsportal Efty gelistet (Rückschluss aus den Nameservern).
- Eine Umkehrung gleicher Bestandteile für gleichartige Software gilt typischerweise als verwechslungsfähig (eigene Einschätzung, nicht juristisch). Dazu kommt, dass SlimByte den Namen früher benutzt.

**Zusätzlich**
- Play: „Byte Camera: Compress to Size“ (com.bytecamera, 1K+) bietet dieselbe Funktion: Foto auf Ziel-KB für Upload-Limits.
- Dazu mehrere Slim*-Kompressoren (SlimFile, SlimPix, SlimPic, SlimPhoto).

**Domains**
- byteslim.com wurde am 19.02.2024 bei Cloudflare registriert. Inhaber und Zweck unbekannt; die Websuche fand kein Produkt.
- byteslim.app ist frei.

**Marken**
- DPMAregister: 0 Treffer für ?byte?slim?, ?bytes?slim?, ?slim?byte?, ?bite?slim?, ?byte slim?, ?slim byte?
- US: Die Websuche fand keinen Eintrag SLIMBYTE oder BYTESLIM. Keine USPTO-Abfrage.

**Sprache**
- ja: バイト heißt auch „Teilzeitjob“.
- en: „byte“ klingt wie „bite“; zusammen mit „slim“ ergibt sich eine Diät-Anmutung (eigene Einschätzung).
- nl: „slim“ heißt „klug“, positiv.

**Belege**

**iTunes**
- https://itunes.apple.com/lookup?id=6742334573&country=us (SlimByte: Phone Storage Saver, Utilities, 2025-08-17, app.slimbyte)
- https://itunes.apple.com/search?term=byte%20slim&entity=software&country=us&limit=50
- https://itunes.apple.com/search?term=slimbyte&entity=software&country=de&limit=50

**App Store / Websuche**
- https://apps.apple.com/us/app/slimbyte-phone-storage-saver/id6742334573
- https://appstore-discounts.com/app/6742334573

**RDAP**
- https://pubapi.registry.google/rdap/domain/slimbyte.app (2025-02-20, Cloudflare)
- https://rdap.verisign.com/com/v1/domain/slimbyte.com (2008-09-27, GoDaddy, NS1.EFTYDNS.COM)
- https://rdap.verisign.com/com/v1/domain/byteslim.com (2024-02-19, Cloudflare)
- https://pubapi.registry.google/rdap/domain/byteslim.app (404)

**Play**
- https://play.google.com/store/apps/details?id=com.bytecamera

**DPMA**
- https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22%3Fbyte%3Fslim%3F%22%29&lang=de
- https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22%3Fslim%3Fbyte%3F%22%29&lang=de

## Nicht abrufbar

- TMview (www.tmdn.org): Proxy meldet 'CONNECT tunnel failed, response 502' (zwei Versuche) – nicht geprüft.
- EUIPO eSearch (euipo.europa.eu/eSearch/): 'Empty reply from server' (zwei Versuche) – nicht geprüft; EU-Marken wurden ersatzweise über den EM-Datenbestand im DPMAregister abgefragt.
- UKIPO (trademarks.ipo.gov.uk/ipo-tmtext): HTTP 403 (zwei Versuche) – UK-Marken nicht geprüft.
- WIPO Global Brand Database (branddb.wipo.int): Seite erreichbar, die Suche läuft aber über ein ALTCHA-Captcha und den API-Host api.gbd.globaldb.prd.web1.wipo.int – das Captcha wurde nicht umgangen, nicht geprüft.
- USPTO: nicht in der Proxy-Allowlist, nicht versucht – US-Marken nicht geprüft (nur Websuche).
- apps.apple.com: vom Proxy blockiert (403); App-Store-Links stammen aus der iTunes Search API bzw. der Websuche.
- en.wiktionary.org: per WebFetch nicht auflösbar (nicht in der Allowlist); Wortbedeutungen stattdessen per WebSearch mit anderen Wörterbuchquellen belegt.
- iTunes Search API: zeitweise HTTP 403 (Rate-Limit); Abfragen wurden verlangsamt wiederholt. Ungeprüft blieb Slimpage im Storefront jp.
- DPMAregister: Die Basisrecherche per Formular lieferte nur die Trefferzahl, keine Zeilen. Umgestellt auf den GET-Permalink der Expertensuche, der funktioniert.
- Sprachprüfung ja/ko/id/hi und Teile von it/pl/tr: keine Muttersprachler-Prüfung möglich, als eigene Einschätzung markiert.
