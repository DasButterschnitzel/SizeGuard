# Konkurrenz auf iOS und im Web

> Teil der Recherche vom 13.12.2026 (agentischer Workflow, nur GET-Abfragen und Websuche). Verdichtet in [`../STRATEGIE-INTERNATIONAL.md`](../STRATEGIE-INTERNATIONAL.md). Aussagen ohne „belegt“ sind nicht selbst nachgeprüft. Keine Rechtsberatung.

**Methode:** Ich habe die iTunes Search API für DE, US, GB, FR und ES abgefragt: 7 Suchbegriffe pro Land, dazu 15 gezielte Begriffe für die Zielgröße und 13 Namensbegriffe (US/DE). Das ergab 716 verschiedene iOS-Apps. Die Rohdaten liegen in (Rohdaten der Recherche, nicht im Repo) und (Rohdaten der Recherche, nicht im Repo). Web-Tools und Pain Points kommen aus WebSearch, Belege sind verlinkt.

**Was gesperrt war:**
- apps.apple.com ist per curl gesperrt (Proxy 403). Deshalb sind **In-App-Kaufpreise nicht sichtbar**, denn die Search API liefert keine IAP-Preise.
- WebFetch scheiterte an www.ilovepdf.com, smallpdf.com, www.pdf24.org, helpx.adobe.com, discussions.apple.com und cyprus-mail.com.
- WebSearch lehnt reddit.com ab. **Reddit-Zitate fehlen deshalb.** Ich habe stattdessen Foren, Beschwerdeseiten und Behördenseiten genommen.

---

## 1) iOS App Store: die 10 relevantesten Apps

Alle 10 Apps sind **kostenlos zum Download**. Bewertungen stehen als Schnitt/Anzahl.

| # | App (Anbieter) | Bewertung DE · US · GB · FR · ES | Monetarisierung laut Beschreibung | Aussagen zu Dateigröße, Offline, Datenschutz | Quelle |
|---|---|---|---|---|---|
| 1 | Adobe Scan (Adobe) | 4,78/333.215 · 4,87/1.616.691 · 4,83/197.912 · 4,78/237.222 · 4,81/114.322 | Abo („Subscribe for even more scanning power“) | „Scans are automatically saved to Adobe Document Cloud“. Komprimieren ist laut Adobe-Forum eine Premium-Funktion ([Adobe Community](https://community.adobe.com/questions-517/how-can-i-reduce-the-file-size-of-scanned-pdfs-in-adobe-scan-1651188)) | [lookup](https://itunes.apple.com/lookup?id=1199564834&country=us) |
| 2 | CamScanner (INTSIG) | 4,67/96.090 · 4,84/2.013.093 · 4,79/139.274 · 4,74/209.675 · 4,79/165.440 | Abo „weekly, monthly, quarterly, or annually“, mit Testphase | Upload in Cloud-Dienste. Keine Aussage zu einer Zielgröße | [lookup](https://itunes.apple.com/lookup?id=388627783&country=us) |
| 3 | Genius Scan (The Grizzly Labs) | 4,79/121.367 · 4,90/1.385.063 · 4,83/101.715 · 4,79/177.713 · 4,80/30.200 | Plus-Plan und Genius Cloud, beides als Abo | „On-device document processing“. Keine Aussage zu einer Zielgröße | [lookup](https://itunes.apple.com/lookup?id=377672876&country=us) |
| 4 | iLovePDF (ILOVEPDF S.L.) | 4,76/7.663 · 4,76/53.021 · 4,83/7.275 · 4,79/30.448 · 4,82/26.218 | Premium als Monats- oder Jahresabo | Anbindung an die Cloud (Drive, Dropbox) | [lookup](https://itunes.apple.com/lookup?id=1207332399&country=us) |
| 5 | Smallpdf (Smallpdf GmbH) | 4,83/2.195 · 4,84/6.906 · 4,82/884 · 4,85/1.719 · 4,84/767 | „free within a daily task limit“, Pro mit 7 Tagen Test | „All uploaded files deleted 1 hour after processing“, verarbeitet also auf dem Server | [lookup](https://itunes.apple.com/lookup?id=1485259500&country=us) |
| 6 | Photos PDF: Scanner Converter (DIGISET) | 4,83/2.715 · 4,89/68.178 · 4,86/13.680 · 4,82/21.509 · 4,84/4.438 | PRO-Version | „*PDF is created with watermark. To disable watermark, please upgrade to PRO version*“ | [lookup](https://itunes.apple.com/lookup?id=1210034113&country=us) |
| 7 | Compress It! PDF Compressor (DIGISET) | 4,75/60 · 4,84/482 · 4,81/67 · 4,79/154 · 4,84/38 | Pro als Monats- oder Jahresabo | „compresses every PDF right on your iPhone … IDs never leave your device, and it works offline“ | [lookup](https://itunes.apple.com/lookup?id=1661806464&country=us) |
| 8 | PDF Compressor: Compress PDF (V. Vaghasiya) | 4,54/187 · 4,62/899 · 4,47/175 · 4,48/314 · 4,57/37 | „free“. Kein IAP in der Beschreibung | „compress your PDF files right on your device“. Man wählt eine Qualitätsstufe, keine Zielgröße. Nur Englisch | [lookup](https://itunes.apple.com/lookup?id=1637213307&country=us) |
| 9 | **PDFyes: Auto-Fit PDF Size** (erschienen 12.11.2026) | DE 0 · US 0 (nur in diesen Stores gefunden) | **Vorschau gratis, 0,99 USD pro PDF oder einmalig 2,99 USD für unbegrenzt, „No subscription“** | Bis zu 30 Fotos werden zu einer PDF, Limit 1/2/5/10 MB oder eigenes. „measures the real file“, teilt in mehrere PDFs, warnt ehrlich bei Unlesbarkeit, „Location data … isn't copied“, nichts wird hochgeladen. Dazu Kamera-Scan mit Zuschnitt, S/W, OCR und Passwort. Nur Englisch | [lookup](https://itunes.apple.com/lookup?id=6833131521&country=us) |
| 10 | **Photos to PDF: SizeProof** (erschienen 29.09.2026) | DE 0 (nur dort gefunden) | 3 erfolgreiche Exporte gratis, danach „one-time lifetime unlock“ (Preis nicht sichtbar) | „built for application portals“, „Exact final byte measurement“, „readability floor“, „honest next steps“, verarbeitet auf dem Gerät. Nur Englisch | [lookup](https://itunes.apple.com/lookup?id=6813904441&country=de) |

**Wichtigster Befund:** PDFyes und SizeProof sind auf iOS **fast deckungsgleich mit unserem Konzept**. Beide nutzen „Try before buy“, PDFyes sogar zu genau 2,99 USD einmalig.

### Weitere Nischen-Apps mit Zielgröße (iOS, 2026)

| App | Preis | Kernaussage | Quelle |
|---|---|---|---|
| PDF Target | gratis, „one lifetime purchase“ | „minimum quality floor“, „no analytics SDK, no advertising SDK“ | [lookup](https://itunes.apple.com/lookup?id=6801915845&country=us) |
| FitSize – Shrink PDF & Photos | 5,99 € | „checks the real size“, 1 MB = 1.000.000 Bytes, „tells you plainly“, „No subscription“ | [lookup](https://itunes.apple.com/lookup?id=6839394033&country=de) |
| UnderLimit | gratis, Tageslimit, Einmalkauf „Unlimited“ | Zielgröße in KB oder MB, auf dem Gerät | [lookup](https://itunes.apple.com/lookup?id=6813135044&country=de) |
| VisaPDF | gratis, Pro als Einmalkauf | für Visa-Unterlagen, Limits 2/4/5 MB, „No uploads“ | [lookup](https://itunes.apple.com/lookup?id=6758858312&country=de) |
| CompressMate | 2,29 € | Regler für die Zielgröße, lokal | [lookup](https://itunes.apple.com/lookup?id=6778339313&country=de) |
| PDF Minimizer | 4,99 € (15 Sprachen) | „knapp unter Ihrem Limit“, auf dem Gerät | [lookup](https://itunes.apple.com/lookup?id=6820062477&country=de) |
| Smart PDF Compressor | gratis | „Target Size Mode“ (25/10/5/2 MB oder eigenes), offline. DE: 4,57 bei 7 Bewertungen | [lookup](https://itunes.apple.com/lookup?id=6757997785&country=us) |
| NoUpload PDF | gratis mit Werbung, 3-Tage-Pass, Jahresabo oder Einmalkauf | Zielgröße. Nutzt das Internet für „anonyme Nutzungszahlen, Werbung“ | [lookup](https://itunes.apple.com/lookup?id=6831622981&country=de) |
| PacketCheck / Packet Press | 9,99 € / 8,99 € | prüft Upload-Pakete gegen Limits, „no … subscription“ | [lookup](https://itunes.apple.com/lookup?id=6839736813&country=de) |
| PDF JustFit | 9,99 € (44 Sprachen) | „exakte Zielgröße“ plus KI auf dem Gerät | [lookup](https://itunes.apple.com/lookup?id=6809696123&country=de) |

**Marktsignal aus der Stichprobe (keine Vollerhebung):**
- 116 PDF-Apps werben mit Zielgröße oder Limit. **98 davon sind 2026 erschienen.**
- Nur 10 kosten etwas beim Download. Keine davon hat mehr als 4 Bewertungen.
- 62 der 116 sind nur auf Englisch oder haben keine Sprachangabe.
- Quelle: eigene Auswertung der iTunes-API-Daten, siehe [Beispielabfrage](https://itunes.apple.com/search?term=pdf%20target%20size&entity=software&country=de&limit=50).

### Namen, die auf iOS schon vergeben sind (Auswahl)

SizeFit (3 Apps), FitSize, FileFit (2), DateiFit, PDF Fit, PDF Mail Fit, PaperFit, PageFit (2), DocFit (3), PDFyes: Auto-Fit, PDF Target, UnderLimit, SizeProof, DocuLimit, PDF Under, ExactPress, ExactSize, Upload Ready, UploadReady, PDFReady (2), Fit to Send, Packet Press, PacketCheck, Attachable, VisaPDF, NoUpload PDF, HonestPDF, TinyPDF, PDF Slim, Slimleaf, SlimFile, CompressMate, PDF Minimizer, PDF JustFit.

„Passt ins Portal“ ergab in DE **keinen Treffer**.

Quellen: [sizefit](https://itunes.apple.com/search?term=sizefit&entity=software&country=us), [upload ready pdf](https://itunes.apple.com/search?term=upload%20ready%20pdf&entity=software&country=de), [fit pdf](https://itunes.apple.com/search?term=fit%20pdf&entity=software&country=de), [docfit](https://itunes.apple.com/search?term=docfit&entity=software&country=de), [passt ins portal](https://itunes.apple.com/search?term=passt%20ins%20portal&entity=software&country=de)

---

## 2) Web-Tools als Ersatz

| Tool | Preis | Limits gratis | Datenschutz | Exakte Zielgröße? | Quelle |
|---|---|---|---|---|---|
| iLovePDF | Premium 9 USD/Monat oder 60 USD/Jahr (Suchauszug der offiziellen Seite, nicht selbst abgerufen) | Komprimieren: 2 Dateien bis 200 MB (nur Drittquelle, unbestätigt) | Upload auf Server, „automatically deleted after 2 hours“ | **Nein**, drei Stufen (Extreme/Recommended/Less) | [Pricing](https://www.ilovepdf.com/pricing), [Droid Guy](https://thedroidguy.com/ilovepdf-limit-reached-1290845), [Löschung](https://www.ilovepdf.com/de/blog/delete-file-from-ilovepdf), [Zielgröße](https://www.ilovepdf.com/id/blog/compress-pdf-to-specific-size) |
| Smallpdf | Pro etwa 12–15 USD/Monat (Drittquellen, widersprüchlich) | Tageslimit (Zahl nicht gefunden) | Löschung nach 1 Stunde | **Nein**, laut eigenem Blog lässt sich keine exakte Zielgröße eintippen | [Capterra](https://www.capterra.com/p/172606/Smallpdf/pricing/), [TrustRadius](https://www.trustradius.com/products/smallpdf/pricing), [Blog](https://smallpdf.com/blog/compress-pdf-to-chosen-size) |
| Adobe Acrobat online | gratis mit Limits, mehr nur im Abo | bis 2 GB. Ohne Anmeldung 1 Vorgang, mit Adobe-ID begrenzte Vorgänge (regional verschieden) | Server. Ohne Anmeldung wird die Datei „soon“ gelöscht | **Nein**, nur Stufen. Laut Adobe hängt das Ergebnis vom Inhalt ab | [FAQ](https://helpx.adobe.com/document-cloud/faq/free-online-pdf.html), [200KB-Seite](https://www.adobe.com/in/acrobat/online/compress-pdf-200kb.html) |
| PDF24 | gratis, „without any restrictions“, über Werbung finanziert | keine genannt | Server in der EU/DE, Löschung nach 1 Stunde | **Nein**, nur DPI, Bildqualität und Grau | [FAQ](https://tools.pdf24.org/en/faq), [Compress](https://tools.pdf24.org/en/compress-pdf) |
| Sejda | Free und Pro (Preis nicht gefunden) | 3 Aufgaben pro Tag (Desktop, offiziell) bzw. pro Stunde (Web, Drittquellen), 50 MB, 200 Seiten | Server | nicht gefunden | [Sejda Desktop](https://www14.sejda.com/desktop) |
| PDFelement online / Odoo-Tool | gratis | – | Server | „Custom Size“, aber nur „as close … as possible“. Das Odoo-Tool hat ein Feld „Strict Limit“ (unbestätigt) | [Wondershare](https://pdf.wondershare.com/online-pdf/compress-pdf-to-200kb.html), [Odoo](https://freetool.odoo.com/compress-pdf) |

**Fazit Web:** Keines der großen Tools garantiert eine **gemessene** Zielgröße. Fotos → PDF → komprimieren sind bei ihnen getrennte Schritte, und alle verarbeiten die Dateien auf dem Server.

---

## 3) Pain Points mit Belegen

| Thema | Beleg (kurz zitiert) | Quelle |
|---|---|---|
| Strenge Portal-Limits, ein PDF pro Feld | IRCC (Kanada): 4 MB bzw. 5 MB je nach Konto. Bei mehreren Dateien im selben Feld „only 1 (the last one you upload) will be saved“ | [IRCC](https://ircc.canada.ca/english/helpcentre/answer.asp?qnum=1123) |
| Uni-Bewerbungen | UCF: „maximum PDF file size … is 3MB“. HKUST: „6.00 MB of upload quota“ | [UCF](https://www.ucf.edu/question/what-should-i-do-if-my-document-is-larger-than-the-maximum-size-limit-60-mb/), [HKUST](https://join.hkust.edu.hk/oas/minimizefile.pdf) |
| Jobcenter / BA | Jobcenter Rottal-Inn: max. 7,5 MB pro Datei. BA-eServices: „höchstens 9 MB“ | [Rottal-Inn](https://www.rottal-inn.de/fileadmin/rottal-inn/Dateien/Jobcenter/Klickanleitung_Unterlagen_nachreichen_-_Erstantrag.pdf), [BA](https://www.arbeitsagentur.de/datei/anleitung-zum-hochladen-von-umfangreichen-dokumenten_ba036005.pdf) |
| Bewerbungen | StepStone nennt 3 MB als Obergrenze. Uni Greifswald: 300–500 KB pro A4-Seite | [StepStone](https://www.stepstone.de/magazin/artikel/bewerbungsunterlagen-pdf), [Greifswald](https://www.uni-greifswald.de/fileadmin/uni-greifswald/1_Universitaet/1.2_Organisation/1.2.6_Verwaltung/Stabstellen/Technische_Hinweise_zum_Anhaengen_eingescannter_Bewerbungsunterlagen.pdf) |
| Bordmittel liefern riesige Scans | Apple-Community-Threads: „Apple Notes on IOS 18 – HUGE scan file sizes“, „Why are my document scans so large After iOS 18 update?“ | [Thread 1](https://discussions.apple.com/thread/255913646), [Thread 2](https://origin-discussions2-us-dr-prz.apple.com/en/thread/255814046) |
| Komprimieren hinter Paywall oder wirkungslos | Adobe Scan: Komprimieren nur mit Premium. Ein Nutzer berichtet von 9,9 MB → 9,1 MB | [Adobe Community](https://community.adobe.com/questions-517/how-can-i-reduce-the-file-size-of-scanned-pdfs-in-adobe-scan-1651188), [Thread](https://community.adobe.com/t5/adobe-scan-discussions/reduce-file-size-in-adobe-scan/m-p/13716223/highlight/true) |
| Abofallen | Beschwerden wie „CamScanner Free Trial Charged €54.99 Without Warning“. Avast fand 2021 204 „Fleeceware“-Apps mit über 400 Mio. USD Umsatz und meist 4–12 USD pro Woche; PDF-Reader gehören zu den anfälligen Kategorien | [Sikayetvar](https://www.sikayetvar.com/en/camscanner-us/camscanner-free-trial-charged-5499-without-warning), [Gen Digital](https://newsroom.gendigital.com/2021-03-24-Free-trial-for-Only-3,432-per-Year-Avast-Discovers-new-Fleeceware-Apps-on-the-Google-Play-and-Apple-App-Stores) |
| Wasserzeichen | Photos PDF: „PDF is created with watermark“. Bei CamScanner blieb das Wasserzeichen trotz Premium | [lookup](https://itunes.apple.com/lookup?id=1210034113&country=us), [Sikayetvar](https://www.sikayetvar.com/en/camscanner-us/camscanner-added-the-scanned-by-camscanner-watermark-to-my-documents-even-though-i-paid-for-the-premium-version-can-it-be-removed-q-34003) |
| Ausweise in Online-Tools | Die Dienste PDF Pro und Help PDF haben 89.062 Dateien offengelegt, darunter Pässe (2024) | [TechRadar](https://techradar.com/pro/security/two-top-pdf-tools-have-been-found-leaking-user-documents-and-data-online), [BGR](https://bgr.com/tech/online-pdf-converters-leaked-thousands-of-user-uploaded-documents/) |
| Falsche Konverter | FBI Denver (03/2025) warnt vor Konverter-Seiten, die Malware verteilen und Daten abgreifen | [Malwarebytes](https://www.malwarebytes.com/blog/news/2025/03/warning-over-free-online-file-converters-that-actually-install-malware) |
| Vertrauen in Scanner-Apps | CamScanner hatte 2019 Malware in einem Werbe-SDK und wurde aus Google Play entfernt | [Kaspersky](https://www.kaspersky.com/blog/camscanner-malicious-android-app/28156/) |
| Gratis-Alternative fällt weg | Microsoft Lens wurde 2026 eingestellt. Der Ersatz OneDrive „can't save scans locally“ | [Microsoft](https://support.microsoft.com/en-gb/topic/retirement-of-microsoft-lens-fc965de7-499d-4d38-aeae-f6e48271652d), [Windows Central](https://www.windowscentral.com/software-apps/microsoft-lens-is-dead-microsoft-wants-you-on-onedrive-but-it-doesnt-let-you-save-scans-locally) |

---

## 5 stärkste Argumente für einmalig 2,99

1. **Die Zielgröße ist garantiert und gemessen.** Smallpdf, iLovePDF, Adobe und PDF24 bieten nur Stufen, und Smallpdf schreibt selbst, dass man keine exakte Größe eintippen kann. Für Portale mit 3, 4 oder 5 MB ist genau das der Knackpunkt ([Smallpdf](https://smallpdf.com/blog/compress-pdf-to-chosen-size), [IRCC](https://ircc.canada.ca/english/helpcentre/answer.asp?qnum=1123)).
2. **Ausweise verlassen nie das Handy.** Ohne Internet-Berechtigung ist das im Store prüfbar. Dagegen stehen Server-Speicherung für 1–2 Stunden, das Leck bei PDF Pro mit Pässen und die FBI-Warnung ([iLovePDF](https://www.ilovepdf.com/de/blog/delete-file-from-ilovepdf), [TechRadar](https://techradar.com/pro/security/two-top-pdf-tools-have-been-found-leaking-user-documents-and-data-online)).
3. **Kein Abo, keine Testfalle, kein Wasserzeichen.** Die Alternativen kosten 9 USD/Monat (iLovePDF) oder rechnen wöchentlich ab (CamScanner), dazu kommen Fleeceware-Muster ([Gen Digital](https://newsroom.gendigital.com/2021-03-24-Free-trial-for-Only-3,432-per-Year-Avast-Discovers-new-Fleeceware-Apps-on-the-Google-Play-and-Apple-App-Stores)).
4. **Ein einziger Ablauf von Fotos zu einer sortierten PDF.** Viele Portale nehmen nur ein PDF pro Feld an. Web-Tools brauchen dafür zwei Schritte und haben Tageslimits ([IRCC](https://ircc.canada.ca/english/helpcentre/answer.asp?qnum=1123), [Sejda](https://www14.sejda.com/desktop)).
5. **Ehrliche Verweigerung statt unlesbarer Abgabe.** Dazu kommen das Entfernen von EXIF/GPS, Offline-Betrieb und eine lokale Ablage. Bordmittel liefern dagegen riesige Scans, und Komprimieren ist oft Premium ([Apple Community](https://discussions.apple.com/thread/255913646), [Adobe](https://community.adobe.com/questions-517/how-can-i-reduce-the-file-size-of-scanned-pdfs-in-adobe-scan-1651188)).

## 5 stärkste Einwände

1. **Gratis reicht oft.** PDF24 ist „without any restrictions“ kostenlos, iLovePDF und Smallpdf haben Gratis-Stufen ([PDF24](https://tools.pdf24.org/en/faq)).
2. **Die Nische ist voll und wird schnell kopiert.** In der Stichprobe gibt es 116 iOS-Apps mit Zielgröße, 98 davon aus 2026. PDFyes ist fast identisch und kostet ebenfalls einmalig 2,99 USD ([lookup](https://itunes.apple.com/lookup?id=6833131521&country=us)).
3. **Bezahlen vor dem Test.** Die Konkurrenz lässt vorher testen: PDFyes mit Vorschau, SizeProof mit 3 Exporten, UnderLimit mit Tageslimit. Die vorab bezahlten Nischen-Apps haben in der Stichprobe höchstens 4 Bewertungen ([SizeProof](https://itunes.apple.com/lookup?id=6813904441&country=de)).
4. **Funktionslücke gegenüber PDFyes.** PDFyes bietet Kamera-Scan mit Zuschnitt, S/W, OCR, Aufteilen in mehrere PDFs und Passwort. Unsere App teilt nicht auf, sondern schlägt das Aufteilen nur vor. Außerdem braucht man so eine App selten, etwa einmal für Visum oder Bewerbung ([lookup](https://itunes.apple.com/lookup?id=6833131521&country=us)).
5. **Sichtbarkeit und Vertrauen.** Wir sind ein unbekannter Anbieter mit 0 Bewertungen, der Name ist nur auf Deutsch. Gegenüber stehen Marken mit Millionen Bewertungen (CamScanner US 2.013.093, Adobe Scan US 1.616.691) ([lookup](https://itunes.apple.com/lookup?id=388627783&country=us)).

## Nicht abrufbar oder gescheitert

- apps.apple.com per curl gesperrt (Proxy 403): In-App-Kaufpreise sind nicht sichtbar, weil die iTunes Search API keine IAP-Preise liefert.
- WebFetch scheiterte an DNS/Allowlist für www.ilovepdf.com, smallpdf.com, www.pdf24.org, helpx.adobe.com, discussions.apple.com und cyprus-mail.com. Diese Angaben stammen nur aus WebSearch-Auszügen.
- WebSearch lehnt reddit.com ab, deshalb gibt es keine Reddit-Zitate.
- Die offizielle Upload-Grenze für Visa im UK und im deutschen Auslandsportal: nicht gefunden.
- Free-Limits und Pro-Preis von Smallpdf sind nicht offiziell bestätigt, die Drittquellen widersprechen sich.
- Der Preis für den Lifetime-Unlock bei SizeProof, PDF Target und UnderLimit: nicht gefunden (steht nicht in der Beschreibung).
