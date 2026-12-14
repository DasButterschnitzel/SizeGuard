# Strategie: Sizeguard (Arbeitstitel „Passt ins Portal“) als internationale 2,99-App

> **Stand der Umsetzung (14.12.2026):**
> - Der Anzeigename ist in allen 10 Sprachen **Sizeguard** (`app_name`, Teilen-Label). Das ist umkehrbar. Indonesisch (`values-in`) ist dazugekommen.
> - Markenrecherche: [`recherche/MARKE-SIZEGUARD.md`](recherche/MARKE-SIZEGUARD.md). EU und DE ohne gleiche oder fast gleiche Marke; UK, US, BR, ID, TR nicht abfragbar. Keine Rechtsberatung.
> - `applicationId` = **`media.butterweich.sizeguard`** (Entscheidung des Auftraggebers: eigene Domain butterweich.media). Keine eigene App-Domain nötig; die Datenschutzerklärung kommt auf butterweich.media (`/sizeguard/datenschutz`, Entwurf, noch nicht veröffentlicht).
> - Die drei fehlenden Funktionen aus der Konkurrenzanalyse sind gebaut: Zuschneiden mit Entzerrung (mit automatischer Kantensuche), automatisches Aufteilen auf mehrere PDFs, Seitenformat A4 / US Letter / wie das Foto.
> - Die Einzelberichte liegen in [`recherche/`](recherche/).


Stand: 13.12.2026.

**Grundlage:** vier Rechercheberichte (Android, iOS/Web, Markt/Preis, Namen) und die zwei Gegenprüfungen dazu, außerdem der Funktionsstand laut `README.md`, `docs/GROESSENLOGIK.md`, `docs/DATENSCHUTZ-TECHNIK.md`, `docs/STORE-TEXTE.md` und `docs/UEBERSETZUNG.md`.

**Kennzeichnung der Aussagen:**
- **belegt:** Quelle selbst geöffnet.
- **wahrscheinlich:** nur Suchauszug oder Stichprobe.
- **unklar / nicht prüfbar:** Quelle gesperrt oder widersprüchlich.
- **widerlegt:** von der Gegenprüfung widerlegt.
- **Einschätzung:** meine Bewertung, ohne Beleg.

---

## Kurzfazit

- **Wir sind nicht die einzige App mit einer gemessenen Größengarantie.** Die Gegenprüfung hat diese Annahme **widerlegt**.
  - Auf Android gibt es „Compress PDF to KB: PDF Ready“. Die App misst die fertige Datei nach, zeigt die Bytes und sagt ehrlich ab, wenn das Ergebnis unlesbar würde. Sie hat 9 Sprachen, auch Deutsch, aber erst 100+ Installationen ([Play](https://play.google.com/store/apps/details?id=com.dreamatronics.pdfready&hl=en&gl=US)).
  - Auf iOS verkauft PDFyes fast dasselbe Konzept für einmalig 2,99 $ ([Lookup](https://itunes.apple.com/lookup?id=6833131521&country=us)).
  - Unter den Apps mit 1 Mio.+ Installationen sagt weiterhin keine eine Zielgröße für eine PDF aus Fotos zu. Das gilt für die Stichprobe von 93 Apps ([Gegenprüfung, Beispiel](https://play.google.com/store/apps/details?id=com.psoffritti.compress.image&hl=en&gl=US)).
  - Wir gewinnen also nicht als Erste, sondern über Umsetzung, Vertrauen, Sprachen und Sichtbarkeit.
- **Unser stärkstes Merkmal lässt sich prüfen:** keine INTERNET-Berechtigung, kein Konto, keine Werbung, kein Abo, einmal zahlen.
  - Mehrere „Offline“-Konkurrenten teilen laut ihren Datensicherheitsangaben trotzdem Geräte-IDs oder den Standort, zum Beispiel Convenient & Easy ([DS](https://play.google.com/store/apps/datasafety?id=pdf.converter.imagetopdf.jpgtopdf&hl=en&gl=US)).
- **Modell: Kauf-App für 2,99 € / 2,99 $ ohne Gratisversion.** Nur so kommen wir ohne INTERNET-Berechtigung und ohne Google-Telemetrie aus.
  - Die Play Billing Library bringt ab Version 6.0.0 die Berechtigungen INTERNET und ACCESS_NETWORK_STATE mit und protokolliert zusätzlich ([POM 9.2.1](https://dl.google.com/android/maven2/com/android/billingclient/billing/9.2.1/billing-9.2.1.pom), [Release Notes](https://developer.android.com/google/play/billing/release-notes)).
  - Preisanker: TAPUNIVERSE verkauft eine Bild-zu-PDF-App für 2,99 $ / 3,49 € mit 4,7 Sternen und 100.000+ Installationen ([Play](https://play.google.com/store/apps/details?id=com.tapuniverse.phototopdf&hl=de&gl=DE)).
- **Für 2,99 fehlen vor dem Start drei Dinge** (Einschätzung, gestützt auf die Funktionen der Konkurrenz):
  - Zuschneiden mit Entzerren;
  - automatisches Aufteilen auf mehrere PDFs;
  - US-Letter und „an Foto anpassen“ als Seitenformat.
- **Danach:** vorhandene PDFs verkleinern, Graustufenfilter und KB-Ziele für Formularportale.
- **Name:** **Sizeguard**, Store-Titel „Sizeguard: Photos to Small PDF“. Ausweichname: **Slimpage**.
  - Die Markenprüfung ist nur vorläufig.
  - Die `applicationId` muss vor der ersten Veröffentlichung feststehen.
- **Sprachen:**
  - Welle 1: en (wird Standard), de, es, pt-BR, fr, it, id.
  - Welle 2: nl, pl, tr (schon übersetzt und KI-lektoriert), ja, ko, hi, ar, zh-Hant, vi, th, he.
  - Russisch nicht: Bezahl-Apps sind dort gesperrt.
- **Größte Risiken:**
  - Die Nische ist voll und wird schnell kopiert.
  - Nutzer müssen bezahlen, bevor sie testen können.
  - Die App lief **noch nie auf einem echten Gerät oder Emulator** (README).
  - Alle Übersetzungen hat bisher nur eine KI lektoriert.

---

## Konkurrenz

Werte vom 13.12.2026. „DS“ = Angaben zur Datensicherheit bei Google Play (Selbstauskunft der Anbieter).

| App (Plattform, Installationen) | Modell / Preis | Zielgröße garantiert? | Offline? | Konto? | Schwächen | Quelle |
|---|---|---|---|---|---|---|
| **PDF Ready – Compress PDF to KB** (Android, 100+) | 1. PDF gratis (bis 20 Seiten), dann Monats-/Jahresabo oder Lifetime-Kauf, In-App 0,99–12,99 $, keine Werbung | **Ja**: misst nach, zeigt Bytes, ehrliche Absage | ja, auf dem Gerät | nicht angegeben | Abo im Angebot; ihr Scanner aus den Play-Diensten „sends Google diagnostic information“; kaum Reichweite | [Play](https://play.google.com/store/apps/details?id=com.dreamatronics.pdfready&hl=en&gl=US) |
| PDF Scanner: Size Limit (Android + iOS, 100+) | nicht erhoben | Maximalgröße vor dem Scan wählen | nicht erhoben | nicht erhoben | sehr klein | [Play](https://play.google.com/store/apps/details?id=com.appsdevacademy.pdfsizelimit) · [iOS](https://itunes.apple.com/lookup?id=6794429090&country=us) |
| Image to PDF Converter in KB – EveryBit (Android, 500+) | gratis, weder Werbung noch In-App | Zielgröße eintippbar („exactly as small as you need“), Messung nicht beschrieben | ja | kein Login | kaum Reichweite, KB-Fokus | [Play](https://play.google.com/store/apps/details?id=com.premium.image2pdf&hl=en&gl=US) |
| PDF Compressor – Reduce to 1MB, Mansu Tech (Android, 10.000+) | Werbung, Pro 1,19 € / 0,99 $ | nur in Pro | ja | – | nur vorhandene PDFs, keine Fotos; Werbung | [Play](https://play.google.com/store/apps/details?id=com.mansutech.pdf_compressor&hl=en&gl=US) |
| **Image to PDF – TAPUNIVERSE** (Android, 100.000+, 4,7) | **Kauf-App 3,49 € / 2,99 $**, kein In-App, keine Werbung | nein, Kompression von Hand | ja | nicht gefunden | keine Zielgröße; Nutzer wünschen Ausweis-Layout und bessere Dateinamen | [Play DE](https://play.google.com/store/apps/details?id=com.tapuniverse.phototopdf&hl=de&gl=DE) · [Play US](https://play.google.com/store/apps/details?id=com.tapuniverse.phototopdf&hl=en&gl=US) |
| Bild-zu-PDF-Konverter – Convenient & Easy (Android, 1 Mio.+) | Werbung + In-App 3,39 € / 2,99 $ | nein, Qualitätsstufen | ja („No internet connection is required“) | nicht gefunden | **teilt** Geräte-IDs, ungefähren Standort und App-Aktivität | [Play](https://play.google.com/store/apps/details?id=pdf.converter.imagetopdf.jpgtopdf&hl=en&gl=US) · [DS](https://play.google.com/store/apps/datasafety?id=pdf.converter.imagetopdf.jpgtopdf&hl=en&gl=US) |
| Image to PDF – Simple Design (Android, 100 Mio.+) | Werbung + In-App 2,29 € / 1,99 $ | nein (low/medium/high/original) | ja | nicht gefunden | Werbung, Bewertungsbitte zu früh, nur ein PDF auf einmal teilbar, keine Seiten nachträglich ergänzbar | [Play US](https://play.google.com/store/apps/details?id=imagetopdf.pdfconverter.jpgtopdf.pdfeditor&hl=en&gl=US) · [Play DE](https://play.google.com/store/apps/details?id=imagetopdf.pdfconverter.jpgtopdf.pdfeditor&hl=de&gl=DE) |
| Genius Scan (Android 10 Mio.+, iOS) | gratis ohne Werbung, Plus/Ultra 1,19–54,99 €; Enterprise als Kauf-App 29,99 € / 24,99 $ | nein, Auflösungsstufen beim Export | ja; Cloud nur im Abo Ultra | nur für die Cloud | Cloud-Speicher nur im Abo | [Play](https://play.google.com/store/apps/details?id=com.thegrizzlylabs.geniusscan.free&hl=de&gl=DE) · [Hilfe](https://help.thegrizzlylabs.com/article/26-reduce-the-file-size) · [Enterprise](https://play.google.com/store/apps/details?id=com.thegrizzlylabs.geniusscan&hl=de&gl=DE) |
| Adobe Scan (Android 100 Mio.+) | gratis + In-App/Abo 2,19–74,99 € | nein; Komprimieren laut Forum nur mit Premium (**nicht prüfbar**) | Scans werden automatisch in der Adobe Document Cloud gespeichert | für Online-Funktionen | Cloud, Abo | [Play](https://play.google.com/store/apps/details?id=com.adobe.scan.android&hl=en&gl=US) · [Forum](https://community.adobe.com/questions-517/how-can-i-reduce-the-file-size-of-scanned-pdfs-in-adobe-scan-1651188) |
| CamScanner (Android 500 Mio.+) | Werbung + Abo wöchentlich bis jährlich, In-App bis 349,99 € | nicht gefunden | Sync per Registrierung | optional | Werbeflut, Paywall beim Speichern, Beschwerden über Probe-Abos, Wasserzeichen (**unsicher**), 2019 Malware in einem Werbe-SDK | [Play](https://play.google.com/store/apps/details?id=com.intsig.camscanner&hl=en&gl=US) · [Kaspersky](https://www.kaspersky.com/blog/camscanner-malicious-android-app/28156/) |
| Google Drive „Scannen“ / Files by Google | gratis | Drive: nein; Files: nicht gefunden | Drive speichert in der Cloud | Drive: Google-Konto | keine Zielgröße; dafür auf Milliarden Geräten | [Drive-Hilfe](https://support.google.com/drive/answer/3145835?hl=en) · [Files-Hilfe](https://support.google.com/files/answer/15598575?hl=en) |
| Microsoft Lens → OneDrive | Lens **eingestellt** (Scannen bis 09.03.2026); OneDrive mit Speicher-Abo | nein | OneDrive lädt in die Cloud und kann Scans nicht lokal speichern | Microsoft-Konto | ehemalige Lens-Nutzer suchen Ersatz | [ghacks](https://www.ghacks.net/2026/01/13/microsoft-is-ending-support-for-office-lens-on-ios-and-android/) · [Windows Central](https://www.windowscentral.com/software-apps/microsoft-lens-is-dead-microsoft-wants-you-on-onedrive-but-it-doesnt-let-you-save-scans-locally) |
| iLovePDF (App + Web) | Abo, In-App 8,99–59,99 €; Web 9 $/Monat bzw. 60 $/Jahr (**nur Suchauszug**) | nein, 3 Stufen | Server, Löschung nach 2 Stunden | für das Abo | 3 Nutzungen pro Tag gratis (Rezension), Verarbeitung auf dem Server | [Play](https://play.google.com/store/apps/details?id=com.ilovepdf.www&hl=en&gl=US) · [Löschung](https://www.ilovepdf.com/de/blog/delete-file-from-ilovepdf) · [Pricing](https://www.ilovepdf.com/pricing) |
| Smallpdf (App + Web) | Abo 7,99 $/Monat laut Beschreibung, 7 Tage Probe | nein; laut eigenem Blog keine exakte Zielgröße (**nicht selbst geöffnet**) | Cloud, Löschung nach 1 Stunde | Zahlungsmethode für die Probezeit (Rezension) | Tageslimit; **teilt** u. a. E-Mail, Zahlungsdaten und Standort | [Play](https://play.google.com/store/apps/details?id=com.smallpdf.app.android&hl=en&gl=US) · [Blog](https://smallpdf.com/blog/compress-pdf-to-chosen-size) · [DS](https://play.google.com/store/apps/datasafety?id=com.smallpdf.app.android&hl=en&gl=US) |
| PDF24 (Web) | gratis, werbefinanziert, „without any restrictions“ | nein: nur DPI, Qualität, Graustufen | Server in der EU, Löschung nach 1 Stunde | – | Upload nötig; Fotos → PDF und Komprimieren sind getrennte Schritte | [FAQ](https://tools.pdf24.org/en/faq) |
| **PDFyes: Auto-Fit PDF Size** (iOS, 0 Bewertungen) | Vorschau gratis, 0,99 $ pro PDF oder **2,99 $ einmalig** | **ja**: misst, teilt auf, warnt bei Unlesbarkeit | ja | – | nur iOS, nur Englisch | [Lookup](https://itunes.apple.com/lookup?id=6833131521&country=us) |
| Photos to PDF: SizeProof (iOS) | 3 Exporte gratis, danach Lifetime-Kauf (Preis unbekannt) | **ja**: Byte-Messung, Lesbarkeits-Untergrenze | ja | – | nur iOS, nur Englisch | [Lookup](https://itunes.apple.com/lookup?id=6813904441&country=us) |
| PDF-Datei komprimieren – SmartApps38 (Android, 10 Mio.+) | gratis, Werbung | nein, Qualität wählen | laut Beschreibung lokal, eine Rezension spricht von verstecktem Onlinedienst (**widersprüchlich**) | unklar | Fake-Buttons (Rezension); **teilt** Geräte-IDs und Standort | [Play](https://play.google.com/store/apps/details?id=smartapps38.pdf.compressor.compress.file.pdf&hl=en&gl=US) · [DS](https://play.google.com/store/apps/datasafety?id=smartapps38.pdf.compressor.compress.file.pdf&hl=en&gl=US) |

**Was daraus folgt**

- **Widerlegt** ist der Satz „keine App garantiert gemessen mit Lesbarkeits-Untergrenze“ ([PDF Ready](https://play.google.com/store/apps/details?id=com.dreamatronics.pdfready&hl=en&gl=US)).
  - Auch com.arzdrz.compress_pdf und com.univerum.pdftomb versprechen ehrliche Absagen bzw. eine Garantie ([arzdrz](https://play.google.com/store/apps/details?id=com.arzdrz.compress_pdf&hl=en&gl=US), [univerum](https://play.google.com/store/apps/details?id=com.univerum.pdftomb&hl=en&gl=US)).
  - In der Stichprobe der Gegenprüfung werben über 30 Android-Apps mit einer Zielgröße.
  - Store-Texte dürfen deshalb **nie** „die einzige App“ behaupten.
- **Bestätigt (Stichprobe):** Unter den Apps mit 1 Mio.+ Installationen sagt keine eine Zielgröße für eine PDF aus Fotos zu. Die größten echten Zielgrößen-Apps haben 10.000+ Installationen.
- **Auf iOS ist die Nische voll** (Stichprobe, wahrscheinlich, [Beispielabfrage](https://itunes.apple.com/search?term=pdf%20target%20size&entity=software&country=de&limit=50)):
  - 116 von 716 untersuchten Apps werben mit Zielgröße oder Limit, 98 davon sind 2026 erschienen.
  - Nur 10 kosten etwas beim Download, und keine davon hat mehr als 4 Bewertungen.
- **Web-Tools** garantieren keine gemessene Zielgröße und verarbeiten alles auf ihren Servern ([PDF24](https://tools.pdf24.org/en/faq), [iLovePDF](https://www.ilovepdf.com/de/blog/delete-file-from-ilovepdf)).
- **Preisspanne:** Einmalig bezahlte Werkzeug-Apps kosten im US-Play-Store meist 1,99–5,99 $. Beispiele: MDScan 4,99 $ ([Play](https://play.google.com/store/apps/details?id=com.stoik.mdscan)), TurboScan Pro 5,99 $ ([Play](https://play.google.com/store/apps/details?id=com.piksoft.turboscan)), Image Shrink 1,99 $ ([Play](https://play.google.com/store/apps/details?id=com.gmail.anolivetree)).

---

## Was Nutzer stört / unsere Chance

**Grenzen der Belege:**
- Je App und Land sind nur die 3 sichtbaren Rezensionen ausgewertet.
- Reddit war gesperrt.
- Die Zitate sind deshalb Einzelstimmen und keine Statistik.

| Ärger | Beleg | Unsere Antwort |
|---|---|---|
| Abo statt Kauf | „Kauf ist ok, Abo is no Go!“ ([iLovePDF DE](https://play.google.com/store/apps/details?id=com.ilovepdf.www&hl=de&gl=DE)); „verlangt einfach 2-3eu für die app und gut ist.“ ([TapScanner DE](https://play.google.com/store/apps/details?id=pdf.tap.scanner&hl=de&gl=DE)) | **heute:** einmal 2,99, kein Abo |
| Abofallen | Beschwerde „CamScanner Free Trial Charged €54.99 Without Warning“ ([Sikayetvar](https://www.sikayetvar.com/en/camscanner-us/camscanner-free-trial-charged-5499-without-warning)). Avast fand 2021 204 Fleeceware-Apps mit über 400 Mio. USD Umsatz ([Gen Digital](https://newsroom.gendigital.com/2021-03-24-Free-trial-for-Only-3,432-per-Year-Avast-Discovers-new-Fleeceware-Apps-on-the-Google-Play-and-Apple-App-Stores)) | **heute:** keine Probe-Abos, keine In-App-Käufe |
| Tages- und Seitenlimits | 3 Nutzungen pro Tag ([iLovePDF US](https://play.google.com/store/apps/details?id=com.ilovepdf.www&hl=en&gl=US)); „nur eine einzige PDF pro Tag“ ([Smallpdf DE](https://play.google.com/store/apps/details?id=com.smallpdf.app.android&hl=de&gl=DE)); Teilen nur bis 5 Seiten ([TapScanner US](https://play.google.com/store/apps/details?id=pdf.tap.scanner&hl=en&gl=US)) | **heute:** keine Limits |
| Werbeflut, Fake-Buttons | „min. drei Werbespots“ ([CamScanner DE](https://play.google.com/store/apps/details?id=com.intsig.camscanner&hl=de&gl=DE)); „fake buttons“ ([SmartApps38 US](https://play.google.com/store/apps/details?id=smartapps38.pdf.compressor.compress.file.pdf&hl=en&gl=US)) | **heute:** keine Werbung |
| Dateien landen auf Servern | „Verarbeitung erfolgt über deren Server..“ ([iLovePDF DE](https://play.google.com/store/apps/details?id=com.ilovepdf.www&hl=de&gl=DE)). PDF Pro und Help PDF haben 89.062 Dateien offengelegt, darunter Pässe ([TechRadar](https://techradar.com/pro/security/two-top-pdf-tools-have-been-found-leaking-user-documents-and-data-online)). Das FBI warnt vor gefälschten Konverter-Seiten ([Malwarebytes](https://www.malwarebytes.com/blog/news/2025/03/warning-over-free-online-file-converters-that-actually-install-malware)) | **heute:** keine INTERNET-Berechtigung, im Manifest prüfbar |
| Kompression wirkungslos oder Pixelbrei | 195 MB → 194,5 MB ([pdfcompressor DE](https://play.google.com/store/apps/details?id=com.pdfconverter.pdfcompressor&hl=de&gl=DE)); „lauter Pixel“ ([Smallpdf DE](https://play.google.com/store/apps/details?id=com.smallpdf.app.android&hl=de&gl=DE)); 9,9 → 9,1 MB bei Adobe ([Thread](https://community.adobe.com/t5/adobe-scan-discussions/reduce-file-size-in-adobe-scan/m-p/13716223/highlight/true)) | **heute:** Bytes werden gemessen, Untergrenze für Lesbarkeit, ehrliche Absage |
| Bewertung erzwungen oder zu früh | ohne 5 Sterne kein Komprimieren ([pdfcompressor DE](https://play.google.com/store/apps/details?id=com.pdfconverter.pdfcompressor&hl=de&gl=DE)); „bevor man einmal durch den Prozess ist“ ([Simple Design DE](https://play.google.com/store/apps/details?id=imagetopdf.pdfconverter.jpgtopdf.pdfeditor&hl=de&gl=DE)) | **heute:** keine Bewertungsbitte; das soll so bleiben |
| Reihenfolge geht verloren | Die App ändert die Bildreihenfolge selbst ([SoulApps US](https://play.google.com/store/apps/details?id=com.convertly.imagetopdf&hl=en&gl=US)) | **heute:** stabile Reihenfolge, Ziehen, Pfeile, TalkBack, Rückgängig |
| Seiten später ergänzen, nur ein PDF teilbar | ([Simple Design US](https://play.google.com/store/apps/details?id=imagetopdf.pdfconverter.jpgtopdf.pdfeditor&hl=en&gl=US)) | **heute (0.2.0):** „Seiten ergänzen“ öffnet eine fertige PDF wieder als Entwurf; mehrere PDFs zusammen teilen oder speichern |
| Wasserzeichen | „PDF is created with watermark“ ([Photos PDF](https://itunes.apple.com/lookup?id=1210034113&country=us)); bei CamScanner trotz Premium ([Sikayetvar](https://www.sikayetvar.com/en/camscanner-us/camscanner-added-the-scanned-by-camscanner-watermark-to-my-documents-even-though-i-paid-for-the-premium-version-can-it-be-removed-q-34003)) | **heute:** kein Wasserzeichen |
| Ausweis-Layout, Dateinamen | Ausweis vorn und hinten auf einer Seite; keine automatischen Namen wie „(1) (2)“ ([TAPUNIVERSE US](https://play.google.com/store/apps/details?id=com.tapuniverse.phototopdf&hl=en&gl=US)) | **heute:** Dateiname frei wählbar; seit 0.2.0 „Zwei Fotos auf ein Blatt“ für Vorder- und Rückseite |
| Bordmittel liefern riesige Scans | „Apple Notes on IOS 18 – HUGE scan file sizes“ ([Apple Community](https://discussions.apple.com/thread/255913646)) | Kernfunktion |
| Strenge Portal-Limits, oft nur eine Datei pro Feld | IRCC (Kanada): 4 bzw. 5 MB, bei mehreren Dateien im selben Feld bleibt nur die letzte ([IRCC](https://ircc.canada.ca/english/helpcentre/answer.asp?qnum=1123)). UCF 3 MB ([UCF](https://www.ucf.edu/question/what-should-i-do-if-my-document-is-larger-than-the-maximum-size-limit-60-mb/)). Jobcenter Rottal-Inn 7,5 MB ([PDF](https://www.rottal-inn.de/fileadmin/rottal-inn/Dateien/Jobcenter/Klickanleitung_Unterlagen_nachreichen_-_Erstantrag.pdf)). BA 9 MB ([PDF](https://www.arbeitsagentur.de/datei/anleitung-zum-hochladen-von-umfangreichen-dokumenten_ba036005.pdf)). StepStone 3 MB ([StepStone](https://www.stepstone.de/magazin/artikel/bewerbungsunterlagen-pdf)) | Kernfunktion. Ein-Datei-Portale sind der Grund, warum wir **eine** sortierte PDF liefern |

**Unsere Chance in vier Sätzen** (Einschätzung, gestützt auf die Belege oben):
1. Wer mal eben einen Ausweis oder Unterlagen hochladen muss, findet heute Abos, Tageslimits, Werbung und Server-Uploads. Kleine Konkurrenten mit Zielgröße haben kaum Reichweite.
2. Microsoft Lens ist eingestellt, und der Ersatz lädt Scans in die Cloud ([Windows Central](https://www.windowscentral.com/software-apps/microsoft-lens-is-dead-microsoft-wants-you-on-onedrive-but-it-doesnt-let-you-save-scans-locally)).
3. „Keine Internet-Berechtigung“ und „keine Daten erhoben“ sind auf der Store-Seite sichtbar und prüfbar, die „offline“-Werbung vieler Konkurrenten ist es nicht.
4. Lokalisiert gewinnen wir dort, wo die direkten Konkurrenten nur Englisch anbieten: PDFyes, SizeProof und 62 der 116 iOS-Zielgrößen-Apps in der Stichprobe.

---

## Was wir besser machen

### Was wir heute schon besser machen und betonen sollten (laut Repo)

- **Gemessen statt geschätzt:**
  - Entscheidend sind die Bytes der fertigen Datei, mit 1 MB = 1.000.000 Bytes und einem Puffer von max(2 %, 4.096 B).
  - Ein unabhängiger PDF-Leser prüft die Datei.
  - Die Anzeige rundet ab, die exakte Bytezahl steht darunter (`docs/GROESSENLOGIK.md`).
- **Erst Kompression, dann Auflösung, nie unter die Lesbarkeits-Untergrenze** (2000 px / Q50, ≈ 171 dpi auf A4).
  - Passt es nicht, sagt die App ehrlich ab: mit kleinstmöglicher Größe, nächstem ganzen MB-Limit und einem Vorschlag zum Aufteilen.
- **Privat und prüfbar:**
  - keine INTERNET- und keine Galerie-Berechtigung, ein Test bricht ab, wenn eine auftaucht;
  - keine SDKs, keine Backups;
  - EXIF und GPS werden aus der PDF entfernt. Getestet nur in Robolectric, **nicht auf einem Gerät** (`docs/DATENSCHUTZ-TECHNIK.md`).
- **Bedienung:** stabile Reihenfolge per Ziehen, Pfeilen und TalkBack, Rückgängig, Teilen an die App, große Schrift, zoombare Vorschau.
- **„Meine PDFs“** ist eine lokale Ablage zum erneuten Teilen. Das hilft bei Portalen, die dieselben Unterlagen mehrfach verlangen.
- **Ohne Gängelung:** keine Limits, kein Wasserzeichen, keine Bewertungsbitte.

### Warum 2,99 sein Geld wert ist (Wertversprechen für den Store)

1. **Einmal zahlen statt Abo.** Zum Vergleich: iLovePDF 9 $ im Monat (Suchauszug, [Pricing](https://www.ilovepdf.com/pricing)), Smallpdf 7,99 $ im Monat ([Play](https://play.google.com/store/apps/details?id=com.smallpdf.app.android&hl=en&gl=US)), CamScanner mit Wochenabo ([Lookup](https://itunes.apple.com/lookup?id=388627783&country=us)).
2. **Ein Schritt statt zwei:** Fotos werden direkt zu einer sortierten PDF unter dem Limit. Web-Tools brauchen dafür zwei Schritte und haben Tageslimits.
3. **Ausweise verlassen das Handy nie,** und das ist prüfbar.
4. **Ehrlich:** lieber eine klare Absage mit Ausweg als eine unlesbare Abgabe.
5. **Keine Limits:** beliebig viele Seiten und PDFs.

### Was heute fehlt, priorisiert

Die Reihenfolge ist eine Einschätzung. Welche Konkurrenten eine Funktion haben, ist belegt.

**Stand 0.2.0 (14.12.2026):** Spalte „Stand“. „In 0.2.0“ heißt: eingebaut und automatisch getestet, aber nicht auf
einem Gerät (Prio 0 bleibt offen). Messwerte und Grenzen stehen im Testbericht, Abschnitt „Neue Funktionen“.

| Prio | Was | Warum | Aufwand | Offline | Stand |
|---|---|---|---|---|---|
| 0 (Blocker) | **Test auf echten Geräten und im Emulator**: ganzer Ablauf, EXIF-Entfernung, Flugmodus, 200 % Schrift, TalkBack in allen Sprachen von Welle 1 | Laut README nur JVM- und Robolectric-Tests. Ohne Gerätetest kein Verkauf | M | ja | offen |
| 1 | **Zuschneiden pro Seite mit 4-Ecken-Entzerrung** (von Hand) | EveryBit, Simple Design und PDFyes haben es ([EveryBit](https://play.google.com/store/apps/details?id=com.premium.image2pdf&hl=en&gl=US), [PDFyes](https://itunes.apple.com/lookup?id=6833131521&country=us)). Weniger Rand ergibt weniger Bytes. Voraussetzung für KB-Ziele | M | ja | in 0.1.0 |
| 1 | **Automatisch auf mehrere PDFs aufteilen** („Teil 1 von 2“, jeder Teil geprüft) | PDFyes kann es. Der Planer berechnet die Gruppen heute schon, die App schlägt sie aber nur vor | M | ja | in 0.1.0 |
| 1 | **Seitenformat A4 / US Letter / an Foto anpassen**, Standard je nach Region | Heute nur A4 (GROESSENLOGIK §8). Englisch-Märkte USA/Kanada sind Welle 1. Konkurrenten haben Seitenformate ([Convenient & Easy](https://play.google.com/store/apps/details?id=pdf.converter.imagetopdf.jpgtopdf&hl=en&gl=US)) | S | ja | in 0.1.0 |
| 1 | **Foto aufnehmen** über die System-Kamera (ohne eigene Kamera-Berechtigung, zu prüfen) | Alle Scanner bieten eine Kamera. Der schnellste Weg ohne neue Berechtigung (Einschätzung) | S | ja | in 0.2.0. Ohne Kamera-Berechtigung, über `ACTION_IMAGE_CAPTURE` |
| 2 | **Vorhandene PDF unter das Limit bringen** (gescannte PDFs neu rastern) | große Nachfrage: SmartApps38 10 Mio.+, pdfcompressor 5 Mio.+ ([Play](https://play.google.com/store/apps/details?id=smartapps38.pdf.compressor.compress.file.pdf&hl=en&gl=US)); gleiche Kernlogik | L | ja | in 0.2.0. Reine Text-PDFs werden dabei größer (gemessen); die App sagt beim Übernehmen, dass der Text danach Bild ist |
| 2 | **Graustufen- und Dokumentfilter** | Clear Scan, EveryBit und CamScanner haben ihn. Kleinere Dateien bei gleicher Lesbarkeit sind eine **Hypothese, ungetestet** | M | ja | in 0.2.0. **Hypothese widerlegt** für das Testfoto: Graustufen −2 %, „Dokument“ +13 %. Der Filter dient der Lesbarkeit |
| 2 | **KB-Ziele und Ausweis-Modus** (100/200/500 KB, Untergrenze relativ zur Dokumentgröße nach dem Zuschnitt) | Formularportale: SSCASN PDF ≤ 1000 KB, KTP ≤ 200 KB ([pajakku](https://pajakku.com/artikel/dokumen-pdf-cpns-gagal-diunggah-di-sscasn-ini-solusinya)); Passport Seva 1 MB ([FAQ](https://www.passportindia.gov.in/AppOnlineProject/online/faqAppeal)). Mit fester 2000-px-Grenze kommt bei mehreren Seiten oft eine Absage (Einschätzung) | M | ja | teilweise: KB-Ziele gehen schon als eigenes Limit (0,2 MB = 200 KB). Die Untergrenze relativ zur Dokumentgröße bleibt **bewusst offen**: Die App kennt die echte Papiergröße nicht, und die feste Untergrenze ist die Ehrlichkeitsregel |
| 2 | Mehrere PDFs zusammen teilen; Seiten zu einer fertigen PDF ergänzen | Beschwerde bei Simple Design | M | ja | in 0.2.0 |
| 2 | HEIC/HEIF und WebP importieren | **nicht recherchiert.** Heute nur JPEG/PNG, andere Formate werden abgelehnt (Einschätzung: Handykameras speichern teils HEIF) | S | ja | in 0.2.0. WebP getestet, HEIC nur Dateistruktur (Dekodieren erst ab Android 9, nicht getestet) |
| 3 | Ausweis vorn und hinten auf einer Seite | EveryBit hat es, Nutzer wünschen es bei TAPUNIVERSE | M | ja | in 0.2.0 als „Zwei Fotos auf ein Blatt“ |
| 3 | PDF mit Passwort | Convenient & Easy, EveryBit, CamScanner | M | ja | bewusst nicht: Ob Portale verschlüsselte PDFs annehmen, ist ungewiss; Aufwand im eigenen PDF-Schreiber |
| 3 | Automatische Kantenerkennung, eigene Implementierung | Standard bei Scannern, aber viel Aufwand | L | ja | in 0.1.0 (Vorschlag beim Zuschneiden) |
| 3 | OCR / durchsuchbare PDF | Adobe, Drive, PDFyes. Für den Zweck „hochladen“ nachrangig | L | ja | offen |

### Nicht machen

- **ML Kit Document Scanner im normalen Build.** Er läuft über die Google Play-Dienste. PDF Ready schreibt selbst, dass er „diagnostic information“ an Google sendet ([PDF Ready](https://play.google.com/store/apps/details?id=com.dreamatronics.pdfready&hl=en&gl=US)). Ob unser Manifest ohne INTERNET auskommt, ist **unklar** ([ML Kit](https://developers.google.com/ml-kit/vision/doc-scanner)).
- **Play Billing, Probe-Abos, Tageslimits, Wasserzeichen.**
- **Bewertung erzwingen oder früh danach fragen.** Höchstens ein einfacher Link zur Store-Seite nach mehreren erfolgreichen Exporten (Einschätzung). Ob die In-App-Review-Bibliothek Berechtigungen mitbringt, ist nicht geprüft.

---

## Name

### Empfehlung: **Sizeguard**

- **Store-Titel (en):** „Sizeguard: Photos to Small PDF“ (30 Zeichen, nachgezählt).
- **Deutscher Claim:** „Passt ins Portal“ lebt als Claim in der deutschen Kurzbeschreibung weiter.

**Warum Sizeguard statt Slimpage** (Einschätzung, die Namensrecherche hatte Slimpage leicht vorn: 6,5 gegen 6):

- Das Ziel ist **Wiedererkennung**. Bei „Slim“ gibt es in der Kategorie schon Slim PDF, PDF Slim, SlimPDF, SlimFile, SlimPix, SlimPic, SlimPhoto, DocSlim und SlimScan. Die iTunes-Suche nach „slimpage“ liefert fast nur Schlankmach-Foto-Apps, und auf Japanisch und Koreanisch heißt „slim“ vor allem „schlanke Figur“ (Gegenprüfung).
- „Sizeguard“ hat in keinem der geprüften Stores eine App gleichen Namens. Der Name trifft das Versprechen „wacht über die Größe“ und passt auch zur Privatsphäre.
- Kehrseite: Eine Shopify-App „SizeGuard“ (Kipline, Bestandsüberwachung nach Kleidergrößen, 49 $ im Monat, laut PickYourApp gestartet am 02.10.2026) nutzt denselben Namen für Software. sizeguard.com wurde am 25.10.2026 frisch registriert ([Shopify](https://apps.shopify.com/kipline-sizeguard-app), [PickYourApp](https://pickyourapp.com/products/kipline-sizeguard-app), [RDAP](https://rdap.verisign.com/com/v1/domain/sizeguard.com)).

**Entscheidungsregel:**
- Findet die professionelle Markenrecherche eine angemeldete oder ältere benutzte Marke „SizeGuard“ in Klasse 9/42, nehmen wir **Slimpage**.
- Ist beides blockiert, nehmen wir einen neuen Kandidaten. **Byteslim ist verworfen.**

### Prüfstand je Kandidat

| Name | Store-Titel (Zeichen) | Google Play | App Store (iTunes-API) | Domains | Marken DPMAregister (DE, EM, IR) | Sonstiges | Urteil |
|---|---|---|---|---|---|---|---|
| **Sizeguard** | Sizeguard: Photos to Small PDF (30) | keine App, 14 Länder/Sprachen ([Suche](https://play.google.com/store/search?q=size%20guard&c=apps&hl=en&gl=US)) | keine App in us, de, fr, es, it, br, jp, kr, tr, pl, nl, in, id; **gb ungeprüft** (Rate-Limit) | .com vergeben seit 25.10.2026 ([RDAP](https://rdap.verisign.com/com/v1/domain/sizeguard.com)); .app frei ([RDAP](https://pubapi.registry.google/rdap/domain/sizeguard.app)) | 0 Treffer für alle Varianten in Kl. 9/42 ([DPMA](https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22size%3Fguard%3F%22%29%20ODER%20%28marke%3D%22size%3Fgard%3F%22%29%20ODER%20%28marke%3D%22sizeguardian%3F%22%29&lang=de)); „…guard“ ist in Kl. 9/42 sehr häufig (2.446 Treffer) | Shopify-App „SizeGuard“; Entwickler-Tools „PR Size Guard“, „bundle-size-guardian“; tr: „size“ heißt „Ihnen“ (harmlos) | **empfohlen** (unter Vorbehalt) |
| Slimpage | Slimpage: Photos to Small PDF (29) | keine App, 14 Länder; viele Slim*-Kompressoren ([Slim PDF](https://play.google.com/store/apps/details?id=com.slimpdf), [SlimFile](https://play.google.com/store/apps/details?id=com.slimfile.app)) | keine App; jp ungeprüft; Suche liefert Schlankmach-Apps ([Suche](https://itunes.apple.com/search?term=slimpage&entity=software&country=us&limit=50)) | .com seit 2010 bei NameBright, evtl. käuflich (ungeprüft); slimpages.com seit 2025 vergeben; .app frei ([RDAP](https://pubapi.registry.google/rdap/domain/slimpage.app)) | 0 Treffer ([DPMA](https://register.dpma.de/DPMAregister/marke/experte?queryString=%28marke%3D%22%3Fslim%3Fpage%3F%22%29&lang=de)); ähnlich, aber nicht gleich: SLIMPAD, SLIMPORT, Slimpay | Diät-Anmutung (ja/ko); nl „slim“ = klug | **Ausweichname** |
| Slimfolio | Slimfolio: Photos to Small PDF (30) | keine App; „Folio“ ist in der PDF-Kategorie stark besetzt | keine App | .com seit 2011, Nameserver Squadhelp (vermutlich zu verkaufen); .app frei | 0 Treffer | „Slim Folio“ ist ein gängiger Name für Tablet-Hüllen (Logitech, Griffin, Belkin) ([Logitech](https://logitech.com/en-us/shop/p/slim-folio-ipad-keyboard-case.920-009473)); US-Marke SLIMFOLIO laut Drittquelle gelöscht | möglich, schlecht auffindbar |
| LimitPDF | LimitPDF: Photos to Small PDF (29) | keine App, aber „PDF Scanner: Size Limit“ mit gleicher Funktion ([Play](https://play.google.com/store/apps/details?id=com.appsdevacademy.pdfsizelimit)) | keine App gleichen Namens | .com und .app frei; pdflimit.com im Juli 2026 frisch registriert | 0 Treffer; „limit“ schwach (103 Treffer) | rein beschreibend, vermutlich schwer schützbar | möglich, schwach |
| Byteslim | – | – | „SlimByte: Phone Storage Saver“ (iOS, seit 17.08.2025, gleiche Bestandteile umgedreht) ([Lookup](https://itunes.apple.com/lookup?id=6742334573&country=us)) | – | 0 Treffer | – | **verworfen** |

**Nicht geprüft** (nicht geprüft heißt nicht frei):
- TMview, EUIPO eSearch, UKIPO und WIPO Global Brand Database waren nicht erreichbar.
- USPTO lag außerhalb der Freigabe. US-Marken sind nur indirekt über Justia und Markinton betrachtet.
- Nationale Register von ES, FR, IT, PL, TR, Benelux, PT, BR, IN, JP und KR wurden nicht abgefragt.
- Die Sprachprüfung der Namen lief über Wörterbuch- und Webquellen (eigene Einschätzung, siehe `recherche/NAMEN.md`).

> **Die Markenprüfung ist ausdrücklich vorläufig und keine Rechtsberatung.** Vor der Festlegung braucht es eine professionelle Markenrecherche: Klassen 9 und 42, EU, UK, US sowie die Startländer von Welle 1 (mindestens BR und ID) und TR/PL, falls diese Sprachen kommen. Danach entscheidet eine Anwältin oder ein Anwalt, ob angemeldet wird.

### Paketname (applicationId): entschieden

> **14.12.2026:** `media.butterweich.sizeguard`. Der Abschnitt unten ist der Stand vom 13.12.2026 und bleibt zur Nachvollziehbarkeit stehen. Die Domain-Empfehlung (sizeguard.app) ist hinfällig: Eine eigene App-Website ist nicht gewünscht.

- Damals stand in `app/build.gradle.kts`: `applicationId = "de.passtinsportal.app"`. Die Datei warnt selbst, dass er nach der ersten Play-Veröffentlichung **nicht mehr änderbar** ist.
- Er steht dauerhaft in der Play-URL. Wird die App unter Sizeguard veröffentlicht, bliebe sonst der alte deutsche Name für immer im Paket.
- **Empfehlung** (Einschätzung): Die `applicationId` vor dem ersten Upload auf eine **markenneutrale** ID unter einer eigenen Entwickler-Domain setzen, zum Beispiel `<entwickler-domain>.pdflimit`.
  - Dann übersteht der Paketname auch eine spätere Umbenennung, falls die Markenprüfung scheitert.
  - Wird die Marke vorher sicher geklärt, geht auch `app.sizeguard`. Voraussetzung ist die Domain sizeguard.app; sie war am 13.12.2026 frei.
- Die Suffixe `.debug` und `.test` bleiben. Der Kotlin-`namespace` darf bleiben.
- Mit umbenennen: `app_name` und das Teilen-Label „Zu PDF (Passt ins Portal)“.
- **Domains:** sizeguard.app und slimpage.app jetzt günstig sichern (Einschätzung). Die Play Console verlangt ohnehin eine öffentliche URL für die Datenschutzerklärung (`docs/DATENSCHUTZ-TECHNIK.md`).

---

## Sprachen

**Ausgangslage:**
- Laut `docs/UEBERSETZUNG.md` ist die App inzwischen in 10 Sprachen übersetzt: en (Standard in `values/`), de, es, fr, id (Ordner `values-in`), it, nl, pl, pt-BR, tr.
- Übersetzt und lektoriert hat jeweils eine **KI** (Vorgabe: nur KI-Übersetzung und KI-Lektorat, kein Budget für menschliche Übersetzer). Sprachliche Fragen entscheidet das KI-Lektorat. Rechtliche Begriffe im Datenschutztext sind als **[recht]** markiert und nicht geprüft.
- Store-Texte sind noch nicht übersetzt.
- Dass Englisch Standard sein muss, deckt sich mit Google: Fehlt eine Zeichenkette in der Standarddatei, stürzt die App bei nicht unterstützten Sprachen ab ([Android](https://developer.android.com/guide/topics/resources/localization)).

### Welle 1: zum Start, jeweils mit KI-Lektorat und Längentest

| Sprache | Android-Ordner | Store-Codes | Begründung |
|---|---|---|---|
| Englisch | `values/` | en-US (+ en-GB, en-IN, en-CA, en-AU) | größter Umsatz; Google rät, Englisch zu priorisieren ([L10n-Hilfe](https://support.google.com/l10n/answer/6360015?hl=en)); Einwanderungsportale mit 4–12 MB ([IRCC](https://ircc.canada.ca/english/helpcentre/answer.asp?qnum=1123), [USCIS](https://www.uscis.gov/online-filing-options), [ImmiAccount](https://immi.homeaffairs.gov.au/help-text/eplus/Pages/elp-h2526.aspx)) |
| Deutsch | `values-de` | de-DE | Heimatmarkt; uni-assist 10 MB ([FAQ](https://www.uni-assist.de/faq/online-bewerben/)), BA 9 MB. Android-Anteil laut Statcounter 55–72 % je nach Monat, die 72 % sind ein Monatshöchstwert ([Statcounter](https://gs.statcounter.com/os-market-share/mobile/germany), nicht selbst geöffnet) |
| Spanisch | `values-es` (Wortwahl ggf. `values-b+es+419`) | es-ES, es-419, es-US | viele Grenzen von 2–10 MB: REG-AGE ([Sede](https://sede.administracion.gob.es/PAG_Sede/ServiciosElectronicos/RegistroElectronicoGeneral.html)), Interior 2 MB, Mexiko COFEPRIS 5 MB ([gob.mx](https://www.gob.mx/cofepris/acciones-y-programas/preguntas-frecuentes-tramites-electronicos?state=published)) |
| Portugiesisch (BR) | `values-pt-rBR` | pt-BR | Platz 2 bei Play-Downloads 2025 (wahrscheinlich, [AppTweak](https://www.apptweak.com/en/reports/app-downloads-by-country)); Grenze von 1,5 MB ([gov.br](https://www.gov.br/saude/pt-br/composicao/sgtes/residencias-em-saude/sig-residencias/faq/como-os-documentos-devem-ser)) |
| Französisch | `values-fr` | fr-FR, fr-CA | IRCC ist zweisprachig ([IRCC FR](https://ircc.canada.ca/francais/centre-aide/reponse.asp?qnum=1123)); Grenzen von 2 Mo ([Univ. Bordeaux](https://sante.u-bordeaux.fr/download_file/view/298bca89-fabf-4ad3-b9da-a02504183957/397)) |
| Italienisch | `values-it` | it-IT | schon übersetzt, FIGS als üblicher Start; **Bedarf geringer**, weil inPA-Beispiele 20–30 MB erlauben ([Unicas](https://www.unicas.it/media/r0dianog/indicazioni-utili-per-presentare-domanda.pdf)) |
| Indonesisch | `values-in` oder `values-b+id` (**per Build-Test klären**) | id | **stärkster Anwendungsfall:** SSCASN PDF ≤ 1000 KB, KTP ≤ 200 KB (Sekundärquelle, [pajakku](https://pajakku.com/artikel/dokumen-pdf-cpns-gagal-diunggah-di-sscasn-ini-solusinya)); Platz 4 bei Downloads. **Braucht KB-Ziele und Zuschnitt**, sonst kommen viele Absagen |

### Welle 2: nach den ersten Verkaufsdaten

| Sprache | Android-Ordner | Begründung |
|---|---|---|
| Niederländisch, Polnisch, Türkisch | `values-nl`, `values-pl`, `values-tr` | schon übersetzt, kostet also nur das Lektorat. Portal-Belege fehlen. Türkei: KVKK-Datenschutzrecht vorher klären; die Preise in der Stichprobe schwanken stark (62,99–129,99 ₺) |
| Japanisch | `values-ja` | hoher Umsatz (Platz 3 im Q3 2026, iOS und Play zusammen, [gamedevreports](https://gamedevreports.substack.com/p/sensor-tower-the-mobile-market-in)), aber Android-Anteil nur 35–41 %, Portal-Bedarf **nicht belegt** |
| Koreanisch | `values-ko` | Android-Anteil ≈ 61 % ([Statcounter KR](https://gs.statcounter.com/os-market-share/mobile/south-korea)), Portal-Bedarf **nicht belegt** |
| Hindi | `values-hi` | Indien hat 22,1 % der Play-Downloads und Grenzen von 1 MB ([Passport Seva](https://www.passportindia.gov.in/AppOnlineProject/online/faqAppeal)). Englisch deckt viel ab (Store en-IN zuerst) |
| Arabisch, Hebräisch | `values-ar`, `values-iw` bzw. `values-b+he` (per Build-Test klären) | RTL-Aufwand, siehe unten. Nur nach Größe ausgewählt, ohne Portal-Belege |
| Chinesisch traditionell | `values-b+zh+Hant` | **niemals** `values-zh` ohne Schrift-Angabe ([Android](https://developer.android.com/guide/topics/resources/multilingual-support)). Vereinfachtes Chinesisch nachrangig, weil die Play-Verfügbarkeit in China unklar ist |
| Vietnamesisch, Thai | `values-vi`, `values-th` | nur nach Größe ausgewählt |
| Russisch | – | **entfällt**: Play-Abrechnung seit 10.03.2022 pausiert, Bezahl-Apps seit 05.05.2022 gesperrt ([Play-Hilfe](https://support.google.com/googleplay/android-developer/answer/11950272?hl=en), [Gigazine](https://gigazine.net/gsc_news/en/20220509-google-play-block-paid-apps-in-russia)) |

### Technik und Lektorat

- **Lektorat durch Menschen:** über die Play Console bestellbar, ab etwa 0,07 USD pro Wort (Suchauszug, [Übersetzungsdienste](https://play.google.com/console/about/translationservices/)).
  - Umfang laut Zählung im Repo: rund 1.030 Wörter App-Texte plus etwa 360 Wörter Store-Beschreibung.
  - Daraus ergeben sich grob 100 USD pro Sprache (eigene Rechnung). Das sind rund 50 Verkäufe pro Sprache.
- **Maschinelle Übersetzung** gibt es in der Play Console gratis (Gemini für App-Texte, Store-Eintrag in 29 Sprachen). Sie ist ungeprüft, deshalb nur als Entwurf nutzen und danach durch das eigene KI-Lektorat schicken ([Play-Hilfe](https://support.google.com/googleplay/android-developer/answer/9844778?hl=en), [Android-Blog](https://developer.android.com/blog/posts/notes-from-google-play-a-look-back-at-the-tools-that-powered-your-growth-in-2025)).
- **Datenschutztext:** je Land rechtlich prüfen lassen (DSGVO, LGPD in Brasilien, KVKK in der Türkei). Die Platzhalter `[Vor Veröffentlichung …]` stehen noch in allen Sprachen.
- **Sprachwahl in der App:** `generateLocaleConfig = true`. Sprachen aus Bibliotheken über `androidResources.localeFilters` filtern. `resourceConfigurations` ist laut Gegenprüfung ab AGP 8.8 veraltet.
- **Zahlen:**
  - Dezimaltrennzeichen nicht fest in Texte schreiben (Beispiel „3,5“), sondern nach Locale formatieren. Die Eingabe akzeptiert schon Komma und Punkt.
  - `Formatter.formatFileSize` rechnet ab Android O im SI-System und setzt bei RTL Bidi-Zeichen ([Formatter](https://developer.android.com/reference/android/text/format/Formatter)).
- **RTL (ar, he):**
  - `supportsRtl`, start/end statt left/right.
  - `autoMirrored` nur für Richtungspfeile, **nicht** für „Drehen“.
  - Dateinamen mit `BidiFormatter.unicodeWrap` einbetten ([Android](https://developer.android.com/training/basics/supporting-devices/languages)).
- **Pluralformen:** Arabisch braucht zero/two/few/many, Polnisch und Tschechisch few/many ([String-Ressourcen](https://developer.android.com/guide/topics/resources/string-resource)).
- **Lesbarkeits-Untergrenze für andere Schriften prüfen** (Einschätzung): Die Untergrenze wurde mit einem deutschen Testdokument und Tesseract `deu` festgelegt. Bevor ja/ko/zh/th/ar/hi starten, mit Testseiten in diesen Schriften messen. Kanji und Hangul haben viele Striche.

---

## Preis und Modell

### Preis

- **2,99 € inkl. MwSt.** für Deutschland und die Eurozone.
  - In der EU und in UK enthalten Play-Preise alle Steuern, Google führt die MwSt. ab ([Steuern](https://support.google.com/googleplay/android-developer/answer/138000?hl=en), wahrscheinlich).
- **2,99 $ ohne Steuer** für die USA; dort kommt die Steuer an der Kasse dazu ([Steuern für Käufer](https://support.google.com/googleplay/answer/2850368?hl=en)).
- **Länderpreise von Hand setzen.** Play rechnet sonst um und nutzt landesübliche Preismuster. Seit 27.10.2025 gibt es keine produktübergreifenden Preisvorlagen mehr ([Preise](https://support.google.com/googleplay/android-developer/answer/6334373?hl=en), wahrscheinlich).
- **Stichprobe** (5 Apps mit US-Preis 2,99 $, 13.12.2026, [Beispiel](https://play.google.com/store/apps/details?id=com.tapuniverse.phototopdf)) und Vorschläge für Landespreise:
  - Die Vorschläge sind eine Einschätzung.
  - Die Stichprobe zeigt nur, was Apps verlangen. Ob das Googles automatische Umrechnung ist, ist unbelegt.
  - Mindest- und Höchstpreise je Land sind nicht gefunden. Vor dem Start in der Console gegenprüfen.

| Markt | Stichprobe | Vorschlag |
|---|---|---|
| Eurozone | 2,59–3,69 € | **2,99 €** |
| USA | – | **2,99 $** |
| UK | 2,19–3,09 £ | 2,49 £ |
| Schweiz | 2,50–3,00 CHF | 3,00 CHF |
| Kanada / Australien | 3,79–4,19 C$ / 4,29–4,99 A$ | 3,99 C$ / 4,49 A$ |
| Brasilien | 13,99–16,99 R$ | 14,99 R$ |
| Mexiko | 49–69 MXN | 49 MXN |
| Indonesien | 43.000–48.000 Rp | 45.000 Rp |
| Indien | 240–300 ₹ | 249 ₹ |
| Polen | 11,99–17,99 zł | 12,99 zł |
| Japan / Korea | 410–440 ¥ / 3.700–4.700 ₩ | ~420 ¥ / 3.900 ₩ |
| Türkei | 62,99–129,99 ₺ | in der Mitte ansetzen und regelmäßig prüfen |

- **Einordnung:** 2,99 liegt im unteren Mittelfeld der Kauf-Werkzeuge (1,99–5,99 $). Es entspricht genau PDFyes (iOS, einmalig) und TAPUNIVERSE (2,99 $). Es ist auch der Betrag, den Nutzer selbst nennen („2-3eu“).

### Gebühren und Netto

| Region | neues Modell ab | Gebühr auf die erste Mio. USD pro Jahr | Quelle |
|---|---|---|---|
| USA, UK, EWR | 30.06.2026 | **10 % + 5 % Abrechnungsgebühr**; darüber 20 % (neue Installationen) bzw. 25 % | [Android-Blog](https://developer.android.com/blog/posts/expanded-billing-choice-and-lower-fees-on-google-play) (belegt) |
| Australien | 30.09.2026 | 10 % + Abrechnungsgebühr (Höhe für AU nicht recherchiert) | ebd. |
| Japan, Korea | 31.12.2026 | wie oben | ebd. |
| übrige Länder | 30.09.2027 | bis dahin 15 % auf die erste Mio. USD | [Servicegebühren](https://support.google.com/googleplay/android-developer/answer/112622?hl=en) (wahrscheinlich) |

**Netto pro Verkauf** (eigene Rechnung):
- **Annahme, nicht belegt:** Die Gebühr wird auf den Preis ohne MwSt. berechnet.
- DE: 2,99 € → 2,51 € ohne MwSt. → **≈ 2,14 €**
- FR: ≈ 2,12 €
- ES: ≈ 2,10 €
- IT: ≈ 2,08 €
- USA: **≈ 2,54 $**

### Modell: Kauf-App ohne Gratisversion

| Modell | Netzwerk / Telemetrie | Bewertung |
|---|---|---|
| **Kauf-App (empfohlen)** | Braucht keine Bibliothek. Keine INTERNET-Berechtigung nötig ([Lizenzierung](https://developer.android.com/google/play/licensing/client-side-verification), wahrscheinlich) | einziges Modell, das alle Vorgaben erfüllt |
| Gratis + Freischaltung per In-App-Kauf | Billing ab 6.0.0 bringt `transport-backend-cct` mit, darüber INTERNET und ACCESS_NETWORK_STATE; zusätzliche Protokolldaten an Google; ab 6.2.x auch `play-services-location` (Gegenprüfung, [POM 6.0.0](https://dl.google.com/android/maven2/com/android/billingclient/billing/6.0.0/billing-6.0.0.pom)). Google empfiehlt dringend eine Kaufprüfung auf einem Server; Käufe müssen binnen 3 Tagen bestätigt werden ([Billing](https://developer.android.com/google/play/billing/integrate)) | **verstößt** gegen „keine INTERNET-Berechtigung“ und „keine Telemetrie“. Achtung: Unser Manifest entfernt INTERNET schon per `tools:node="remove"`. Billing würde also still ohne Netz laufen, und ob das funktioniert, ist offiziell **nicht dokumentiert** ([Issue](https://github.com/alexandre-machado/audio-blackbox/issues/441)) |
| Bezahlung pro PDF (wie PDFyes) | wie oben, Billing nötig | ausgeschlossen |
| Getrennte „Lite“-App ohne Billing | kein Netz | denkbar, aber die Play-Richtlinien dazu sind **nicht geprüft**. Wasserzeichen oder Limits widersprächen unserer Botschaft. Nicht für Version 1 |

**Nachteil „Bezahlen vor dem Test“ ausgleichen:**
- **Erstattung:** Google erstattet binnen 48 Stunden. Das im Store-Text sachlich erwähnen ([Erstattung](https://support.google.com/googleplay/answer/15574908?hl=en)).
- **Promo-Codes:** bis zu 500 pro Quartal für Tester, Rezensenten und Beratungsstellen ([Promo-Codes](https://support.google.com/googleplay/android-developer/answer/6321495?hl=en)).
- **Rabattaktionen** für Bezahl-Apps ([Rabatte](https://support.google.com/googleplay/android-developer/answer/7271135?hl=en)).
- **Testphasen gibt es nur für Spiele,** nicht für Apps ([Game Trials](https://developer.android.com/games/distribute/game-trials)).
- **Screenshots und Video,** die das Ergebnis und die ehrliche Absage zeigen. Wer vorher sieht, was er bekommt, kauft eher (Einschätzung).

**Lizenzschutz:**
- Heute gibt es keinen, Kopien lassen sich also weitergeben (`docs/DATENSCHUTZ-TECHNIK.md`). Das Dokument begründet das mit nötigem Netzwerkzugriff.
- Laut Marktrecherche läuft die Lizenzprüfung (LVL) aber über die Play-Store-App mit `CHECK_LICENSE`, und „automatischer Schutz“ arbeitet offline. Ob das unser Manifest verändert, ist **unklar**.
- Für Version 1 das Risiko bei 2,99 akzeptieren. Beides per Build-Test prüfen und erst dann entscheiden.

**Länder:**
- Russland ausschließen.
- China ist unklar ([Verfügbarkeit](https://support.google.com/googleplay/answer/143779?hl=en)).

---

## Store und ASO

**Rahmen:**
- Längen: Titel 30, Kurzbeschreibung 80, Beschreibung 4.000 Zeichen ([Play-Hilfe](https://support.google.com/googleplay/android-developer/answer/9859152?hl=en)).
- Ohne eigene Übersetzung zeigt Play eine maschinelle Übersetzung oder die Standardsprache. Ohne lokalisierte Grafiken erscheinen die Grafiken der Standardsprache ([Übersetzen](https://support.google.com/googleplay/android-developer/answer/9844778?hl=en)).
- Fallstudien zur Lokalisierung zeigen 0 bis über 30 % mehr Conversion. Eine unabhängige Play-Studie fehlt ([Smashing](https://www.smashingmagazine.com/2016/03/design-app-pages-for-better-conversion-case-study-of-paper-by-fiftythree/)).

### Titel und Kurzbeschreibung je Sprache

- Längen per Skript nachgezählt.
- Muster für den Titel: „Marke: Fotos → kleine PDF“.
- Muster für die Kurzbeschreibung: Fotos → eine lesbare PDF + unter deinem Upload-Limit + offline / ohne Konto oder Abo.
- **Alle nicht-deutschen Texte sind KI-Entwürfe.** Vor dem Start lektoriert sie ein unabhängiges KI-Lektorat wie die App-Texte.

| Sprache | Titel (Zeichen) | Kurzbeschreibung (Zeichen) |
|---|---|---|
| en | Sizeguard: Photos to Small PDF (30) | Photos to one sorted, legible PDF under your upload limit. Offline. No account. (79) |
| de | Sizeguard: Fotos zu PDF (23); Alternative: Sizeguard: PDF unter Limit (26) | Passt ins Portal: Fotos zu einer PDF unter 2, 5 oder 10 MB. Offline, ohne Abo. (78) |
| es | Sizeguard: Fotos a PDF pequeño (30) | Fotos en un PDF legible bajo el límite de subida. Sin conexión, sin cuenta. (75) |
| pt-BR | Sizeguard: Fotos para PDF leve (30) | Fotos em um PDF legível abaixo do limite de envio. Offline, sem conta. (70) |
| fr | Sizeguard : photos en PDF (25) | Vos photos en un PDF lisible sous la limite d'envoi. Hors ligne, sans compte. (77) |
| it | Sizeguard: foto in PDF leggero (30) | Foto in un PDF leggibile sotto il limite di caricamento. Offline, senza account. (80) |
| id | Sizeguard: Foto ke PDF Kecil (28) | Foto jadi satu PDF yang terbaca di bawah batas unggah. Offline, tanpa akun. (75) |
| ja / ko (Welle 2) | Sizeguard: 写真をPDFに 容量制限内 (24) / Sizeguard: 사진 PDF 변환 용량 줄이기 (27) | erst mit KI-Lektorat |

### Beschreibung

Den Aufbau des deutschen Entwurfs in `docs/STORE-TEXTE.md` übernehmen:
1. das Problem;
2. vier Schritte;
3. warum die Größe stimmt;
4. lieber ehrlich als unleserlich;
5. privat;
6. gut zu wissen.

**Neu dazu:**
- „Einmal kaufen, kein Abo, keine In-App-Käufe“ weit oben.
- Allgemeine Anwendungsfälle wie Bewerbung, Visum, Uni, Behörde, Versicherung, aber **ohne Portal- oder Behördennamen** (Regel im Repo).

**Weiter verboten:**
- „garantiert angenommen“, „für alle Portale“, „kein Qualitätsverlust“;
- neu: „die einzige App“ (widerlegt).

### Keywords

Nur Kandidaten, abgeleitet aus Titeln der Konkurrenz und den Anwendungsfällen. **Suchvolumen nicht recherchiert.**

- **en:** photos to pdf, image to pdf, jpg to pdf, compress pdf, reduce pdf size, pdf under 5 mb, pdf to 1 mb, pdf to 200 kb, offline, no subscription
- **de:** Fotos zu PDF, Bild zu PDF, PDF verkleinern, PDF komprimieren, Dateigröße, Upload, offline, ohne Abo
- **es:** fotos a pdf, comprimir pdf, reducir tamaño pdf
- **pt-BR:** foto para pdf, comprimir pdf, diminuir tamanho pdf
- **fr:** photo en pdf, compresser pdf, réduire taille pdf
- **it:** foto in pdf, comprimere pdf, ridurre pdf
- **id:** foto ke pdf, kompres pdf, perkecil pdf, pdf 200 kb, pdf 1 mb

### Screenshots, lokalisiert

Jede Sprache bekommt eigene Screenshots, weil Text auf den Bildern steht ([Best Practices](https://support.google.com/googleplay/android-developer/answer/13393723?hl=en)). `StoreScreenshotsTest` rendert die echte Oberfläche; zusätzlich je Locale laufen lassen.

**Reihenfolge:**
1. Ergebnis: „7 Fotos → 1 PDF · 4,7 MB · unter 5 MB“, **mit echtem Messwert**. Heute zeigt Motiv 1 noch das Beispiel 4,6 MB, gemessen wurden 4,7 MB.
2. „Keine Internet-Berechtigung · kein Abo · keine Werbung“.
3. Ziehen zum Sortieren.
4. Die ehrliche Absage mit Vorschlag. Sie zeigt den Unterschied am deutlichsten.
5. „Meine PDFs“.
6. Limit wählen.

**Weitere Regeln:**
- Zahlenformat je Sprache: en „4.7 MB“, fr „4,7 Mo“.
- Musterdokumente mit „SAMPLE“ bzw. landessprachlichem Aufdruck. Für en-US Seiten im Letter-Format, sobald es unterstützt wird.
- **Noch offen laut Repo:** Icon 512 × 512, Feature-Grafik 1024 × 500, eventuell Tablet-Screenshots ab April 2027 **[prüfen]**.

### Datensicherheit als Verkaufsargument

- Der Entwurf lautet „keine Daten erhoben, keine geteilt“ (`docs/DATENSCHUTZ-TECHNIK.md`).
- Viele Konkurrenten geben dort Erhebung oder Weitergabe an (siehe Tabelle „Konkurrenz“). Das ist auf der Store-Seite direkt vergleichbar.
- Vor dem Ausfüllen prüfen, ob Kauf und Android Vitals anzugeben sind.

---

## Risiken

| Risiko | Wie groß | Gegenmaßnahme |
|---|---|---|
| Die Nische ist voll und wird schnell kopiert (116 iOS-Apps in der Stichprobe, 98 davon aus 2026; über 30 Android-Apps mit Zielgröße) | hoch | sorgfältig umsetzen, lokalisieren (Konkurrenz oft nur Englisch), Datenschutz prüfbar machen, schnell die Prio-1-Funktionen bauen |
| Gratis reicht oft (PDF24 ohne Einschränkungen, Drive und Files auf Milliarden Geräten) | hoch | Vorteil im ersten Screenshot: ein Schritt, gemessen, ohne Upload |
| Bezahlen vor dem Test; vorab bezahlte Nischen-Apps haben auf iOS höchstens 4 Bewertungen | hoch | 48-h-Erstattung nennen, Promo-Codes, Video, klare Screenshots |
| Die App wird selten gebraucht (einmal für Visum oder Bewerbung) | mittel | „Meine PDFs“ und spätere Funktionen wie „vorhandene PDF verkleinern“ machen sie öfter nützlich |
| **Noch nie auf einem echten Gerät gelaufen** | hoch | Gerätetest als Blocker; geschlossener Test mit Lizenztestern |
| KB-Ziele scheitern an der festen 2000-px-Untergrenze (Indonesien, Indien) | mittel | Zuschnitt und eine Untergrenze relativ zur Dokumentgröße. Die Untergrenze nie stillschweigend senken |
| Marke: identischer Name „SizeGuard“ als Shopify-Software | mittel | professionelle Recherche vor `applicationId` und Listing; Slimpage als Plan B |
| Übersetzungen nur von der KI lektoriert; Datenschutztext ungeprüft | hoch | zwei getrennte KI-Durchgänge je Sprache, automatischer Längentest bei 200 % Schrift; Rechtsprüfung je Land **[recht]**; Platzhalter füllen |
| Raubkopien ohne Lizenzprüfung | gering bis mittel | bei 2,99 akzeptieren; LVL und automatischen Schutz testen |
| Gebühren- und Steuerannahmen (Netto ≈ 2,14 €) | gering | mit der ersten Auszahlung abgleichen |
| Unbekannte Marke mit 0 Bewertungen gegen Millionen (CamScanner US 2.013.093) | hoch | Nische statt Breite; Beratungsstellen und Communitys gezielt mit Promo-Codes ansprechen (Einschätzung) |

---

## Offene Prüfungen

Was niemand belegen konnte und vor bzw. nach dem Start zu klären ist:

| Punkt | Stand | Wie klären | Wann |
|---|---|---|---|
| Marken Sizeguard / Slimpage in TMview, EUIPO, UKIPO, WIPO, USPTO und den nationalen Registern (BR, ID, IN, JP, KR, TR, PL …) | nicht abfragbar | Markenanwalt, Klassen 9/42 | **vor** `applicationId` und Listing |
| Inhaber von sizeguard.com; Markenstatus der Shopify-App „SizeGuard“ | unbekannt | Recherche durch den Anwalt | vor dem Start |
| iTunes-Treffer Sizeguard in gb, Slimpage in jp | Rate-Limit | erneut abfragen | vor dem Start |
| Sprachliche Wirkung der Namen in ja, ko, id, hi, it, pl, tr | nur Wörterbuch- und Webquellen | KI-Lektorat je Sprache | vor dem Start |
| Funktioniert LVL bzw. „automatischer Schutz“ ohne INTERNET, und ändert er das Manifest? | unklar | Build-Test, `aapt2 dump permissions` | nach Version 1 |
| ML Kit Document Scanner: Manifest und Telemetrie | unklar (PDF Ready nennt Diagnosedaten) | nicht im Normal-Build einsetzen | – |
| Billing ohne INTERNET; ob Google ältere Billing-Versionen (5.2.1) noch zulässt | nicht dokumentiert bzw. nicht recherchiert | nicht nötig, solange wir Kauf-App bleiben | – |
| Wird die Play-Gebühr auf den Preis ohne MwSt. berechnet? | unbelegt | erste Auszahlung prüfen | nach dem Start |
| Mindest- und Höchstpreise je Land; ist 3,19–3,69 € Googles automatische Umrechnung? | nicht gefunden bzw. Vermutung | Play Console | beim Einrichten |
| Bezahl-Apps in Russland wirklich nicht kaufbar (die Webseite zeigt Rubelpreise) | nicht prüfbar | Russland ausschließen | beim Einrichten |
| Play-Verfügbarkeit in China | unklar | weglassen | – |
| Zahlungsbereitschaft je Land; Play-Umsatz nur nach Ländern | nicht gefunden | eigene Verkaufsdaten | nach dem Start |
| Upload-Grenzen in Japan, Korea und bei Parcoursup (FR) | nicht gefunden | gezielte Recherche vor Welle 2 | vor Welle 2 |
| Ordnernamen `values-in` / `values-b+id` und `values-iw` / `values-b+he` | ungeklärt | Build-Test | vor Welle 1 (id) |
| Statcounter-Anteile (DE schwankt 55–72 %), AppTweak-Downloads | nur Suchauszüge | – | informativ |
| Adobe „Komprimieren nur Premium“, Smallpdf „keine exakte Zielgröße“, iLovePDF- und Smallpdf-Preise | nicht prüfbar (Hosts gesperrt) | nicht als Vergleich im Store nennen | – |
| Wasserzeichen bei CamScanner (gratis) und TapScanner | unsicher | nicht behaupten | – |
| Verstecktes Online-Verhalten bei SmartApps38 | widersprüchlich | nicht behaupten | – |
| Graustufen verkleinern die Datei bei gleicher Lesbarkeit | Hypothese | Messung mit `tools/lesbarkeit.py` | vor dem Bau des Filters |
| Lesbarkeits-Untergrenze bei CJK, Thai, Arabisch, Devanagari | nicht getestet | Testseiten plus OCR bzw. Sichtprüfung | vor Welle 2 |
| Play-Richtlinien für eine getrennte „Lite“-App | nicht geprüft | Richtlinien lesen | nur falls gewünscht |
| Muss die Datensicherheit Kauf und Android Vitals nennen? | **[prüfen]** im Repo | Play Console | vor dem Start |
| Suchvolumen der Keywords | nicht recherchiert | Play Console / ASO-Werkzeug | vor dem Listing |
| Wirkung der Lokalisierung auf die Conversion bei Google Play | keine unabhängige Studie | eigene Store-Daten | nach dem Start |
| Halten sich Hersteller-Backups an die Ausschlussregeln? Läuft der Ablauf im Flugmodus? | nicht auf Geräten geprüft | Gerätetest | vor dem Start |


---

## Anhang: Glossar für Übersetzung und Lektorat

| Deutsch | Englisch | Hinweis |
|---|---|---|
| Limit / Dateigrenze | limit (file size limit) | In der UI kurz „limit“; „file size limit“ nur, wo der Zusammenhang fehlt. Nicht „quota“ oder „cap“. Immer die Obergrenze des Portals, nicht die Dateigröße selbst. In allen Texten einer Sprache derselbe Begriff. |
| unter 5 MB | under 5 MB | Ergebniszeile „4.7 MB · under 5 MB · 7 pages“. Geschütztes Leerzeichen zwischen Zahl und Einheit; Dezimaltrennzeichen nach Locale; fr „Mo“. Nie „about“ oder „approx.“, die Größe ist gemessen. MB ist dezimal (1.000.000 Bytes). |
| Eigenes Limit | Custom limit | Freie Eingabe 0,1–100 MB. Das Beispiel in der Fehlermeldung (3,5) im Zahlenformat der Sprache schreiben. |
| Meine PDFs | My PDFs | Name des lokalen Ablage-Bildschirms. Nicht als „Documents“ oder „Files“ übersetzen, keine Cloud andeuten: liegt nur auf diesem Gerät. „PDF“ bleibt großgeschrieben, Plural nach Sprachregel. |
| Seite | page | Eine Seite = ein Foto in der PDF. Plural nach CLDR (pl few/many, ar zero/two/few/many). „Seite 3“ ist eine Nummer, keine Menge. |
| Fotos hinzufügen | Add photos | Öffnet die Fotoauswahl des Systems. „Photos“, nicht „images“ oder „files“, weil Nutzer an Handyfotos denken. |
| PDF erstellen | Create PDF | Hauptaktion (Knopf und Bildschirmtitel). Kurz halten, bricht bei 200 % Schrift um. |
| PDF ist fertig | Your PDF is ready | Erscheint nur nach bestandener Prüfung (grüner Haken). Keinen Erfolg versprechen, der das Portal einschließt. |
| Teilen | Share | Öffnet das Teilen-Menü des Systems. Das Standardwort von Android in der jeweiligen Sprache verwenden. |
| Speichern | Save | Systemdialog „Speichern unter“. Nicht „Download“ oder „Export“. Android-Standardwort verwenden. |
| Vorschau | Preview | Zoombare Ansicht der fertigen PDF zum Prüfen von Kleingedrucktem. „Vorschau öffnen“ = „Open preview“. |
| Neu beginnen | Start over | Leert nur die Seitenliste (den Entwurf). Fotos in der Galerie und „Meine PDFs“ bleiben. Nicht „Reset“ oder „Delete“, das klingt nach Datenverlust. |
| Entwurf | draft | Die aktuelle Seitenliste in Arbeit, im Datenschutztext. Nicht „project“. |
| Verwerfen | Discard | Bezieht sich nur auf die Seitenliste. Muss klar machen, dass die Originalfotos bleiben (Hinweis aus nl: „weggooien“ klingt nach Löschen der Fotos). |
| Entfernen | Remove | Seite aus der Liste nehmen, mit Rückgängig. Streng von „Löschen/Delete“ trennen: Entfernen löscht keine Datei. |
| Löschen | Delete | Entfernt eine fertige PDF endgültig aus „Meine PDFs“. Schon geteilte oder gespeicherte Kopien bleiben. Nur hier „Delete“. |
| Rückgängig | Undo | Snackbar-Aktion nach Entfernen. Android-Standardwort. |
| Drehen | Rotate | Dreht die Seite um 90°. Bei RTL-Sprachen Symbol und Richtung nicht spiegeln. |
| Umbenennen | Rename | Dateiname der PDF in „Meine PDFs“. Standardwort verwenden. |
| Datei ist zu groß | File is too large | Titel der ehrlichen Absage. Sachlich, nicht vorwurfsvoll, nicht „Error“. Es folgen konkrete Auswege (höheres Limit, aufteilen). |
| lesbar / Lesbarkeit | legible / legibility | Untergrenze der Bildqualität. Nie „kein Qualitätsverlust“ versprechen: Kompression verändert Bilder, geschützt wird nur die Lesbarkeit. |
| komprimieren | compress | Im Hinweis „Bilder wurden stärker komprimiert“. Fachwort, in vielen Sprachen als Lehnwort üblich. |
| Portal | portal (upload website) | Allgemein für Upload-Seite oder Online-Formular. Wo „portal“ unnatürlich ist, „website“ oder „online form“ wählen. Nie konkrete Portal- oder Behördennamen. |
| Datenschutz & Info | Privacy & info | Menütitel. Sehr kurz halten, bricht schon auf Deutsch bei 200 % um (es/pt wurden deshalb gekürzt). |
| Verantwortlicher | Data controller | Rechtsbegriff im Datenschutztext (DSGVO). In BR nach LGPD („Controlador“), in TR nach KVKK. Von Juristen im Zielland prüfen lassen, nicht frei umschreiben. |

## Anhang: Funktionsprioritäten (Liste)

Ursprüngliche Liste aus der Recherche. Was davon in 0.1.0 und 0.2.0 eingebaut ist, steht in der Spalte „Stand“ der
Tabelle „Was heute fehlt, priorisiert“ weiter oben.

| Prio | Funktion | Warum | Aufwand | offline |
|---|---|---|---|---|
| 1 | Gerätetest des ganzen Ablaufs auf echten Geräten und im Emulator (Android 8–15, EXIF-Entfernung, Flugmodus, 200 % Schrift, TalkBack in allen Sprachen von Welle 1) | Laut README lief die App nur in JVM- und Robolectric-Tests, nie auf einem Gerät. Eine Kauf-App mit dem Versprechen „gemessen, privat, lesbar“ darf nicht ungetestet verkauft werden. | M | ja |
| 2 | Zuschneiden pro Seite mit manueller 4-Ecken-Entzerrung | EveryBit, Simple Design und PDFyes haben es. Weniger Rand ergibt weniger Bytes bei gleicher Lesbarkeit. Voraussetzung für KB-Ziele und den Ausweis-Modus. | M | ja |
| 3 | Automatisch auf mehrere PDFs aufteilen („Teil 1 von 2“, jeder Teil gemessen) | PDFyes (iOS, 2,99 $) kann es. Der Planer berechnet die Gruppen heute schon, die App schlägt sie aber nur vor. Aus der ehrlichen Absage wird so eine Lösung mit einem Tipp. | M | ja |
| 4 | Seitenformat A4 / US Letter / an Foto anpassen, Standard nach Region | Heute nur A4. USA und Kanada sind Englisch-Märkte in Welle 1; Konkurrenten wie Convenient & Easy, Lufick und EveryBit bieten Seitenformate. | S | ja |
| 5 | Foto direkt aufnehmen über die System-Kamera (ohne eigene Kamera-Berechtigung) | Alle Scanner bieten eine Kamera. Der schnellste Weg ohne neue Berechtigung und ohne Play-Dienste. Einschätzung, das Verhalten ohne CAMERA-Berechtigung per Test prüfen. | S | ja |
| 6 | Lokalisierung für Welle 1 fertigstellen: KI-Lektorat mit Längentest, Indonesisch neu, In-App-Sprachwahl (generateLocaleConfig), Zahlen nach Locale, lokalisierte Store-Screenshots | Die 9 bestehenden Sprachen hat nur eine KI lektoriert. Direkte Konkurrenten wie PDFyes und SizeProof gibt es oft nur auf Englisch. Ohne lokalisierte Grafiken zeigt Play die Bilder der Standardsprache. | M | ja |
| 7 | KB-Ziele (100/200/500 KB) und Ausweis-/Karten-Modus mit Lesbarkeits-Untergrenze relativ zur Dokumentgröße nach dem Zuschnitt | Formularportale in Indonesien (≤ 1000 KB, KTP ≤ 200 KB) und Indien (1 MB). Mit der festen 2000-px-Untergrenze kommt bei mehreren Seiten oft eine Absage. Hypothese, vor dem Bau mit OCR messen. | M | ja |
| 8 | Graustufen- und Dokumentfilter (Graustufen-JPEG in der PDF) | Clear Scan, EveryBit und CamScanner haben ihn. Möglicherweise kleinere Dateien bei gleicher Lesbarkeit, das ist eine ungetestete Hypothese. Vorher mit tools/lesbarkeit.py messen. | M | ja |
| 9 | Vorhandene PDF unter das Limit bringen (gescannte PDFs per PdfRenderer neu rastern, gleiche Qualitätsleiter) | Große Nachfrage: SmartApps38 10 Mio.+, pdfcompressor 5 Mio.+, Mansu Tech mit Zielgröße. Gleiche Kernlogik. Bei Text-PDFs ehrlich warnen, dass sie gerastert werden. | L | ja |
| 10 | Mehrere PDFs aus „Meine PDFs“ zusammen teilen und Seiten zu einer fertigen PDF ergänzen (Entwurf wieder öffnen) | Beschwerde bei Simple Design (100 Mio.+): nur ein PDF auf einmal teilbar, neue Seiten nur mit Neuanfang. | M | ja |
| 11 | HEIC/HEIF- und WebP-Import (ImageDecoder ab Android 9) | Heute nur JPEG/PNG, andere Formate werden abgelehnt. Nicht recherchiert; Einschätzung: Handykameras speichern teils HEIF. | S | ja |
| 12 | Lesbarkeits-Untergrenze für nicht-lateinische Schriften validieren (CJK, Thai, Arabisch, Devanagari) | Die Untergrenze 2000 px / Q50 wurde nur mit deutschem Testdokument und Tesseract deu bestimmt. Voraussetzung für ja, ko, zh, th, ar und hi in Welle 2. | S | ja |
| 13 | RTL-Unterstützung (supportsRtl, start/end, BidiFormatter für Dateinamen, „Drehen“ nicht spiegeln) | Voraussetzung für Arabisch und Hebräisch in Welle 2. | M | ja |
| 14 | Ausweis vorn und hinten auf einer Seite | EveryBit hat es; Nutzer wünschen es bei TAPUNIVERSE. Häufiger Fall bei Behörden-Uploads. | M | ja |
| 15 | PDF mit Passwort | Convenient & Easy, EveryBit und CamScanner bieten es. Nachrangig; manche Portale lehnen verschlüsselte PDFs eventuell ab (Einschätzung). | M | ja |
| 16 | Automatische Kantenerkennung, eigene Implementierung ohne Play-Dienste | Standard bei Scannern, aber viel Aufwand. Die manuelle Entzerrung deckt den Kern vorher ab. | L | ja |
| 17 | OCR / durchsuchbare PDF | Adobe, Drive und PDFyes haben es; Wunsch bei Clear Scan. Für den Zweck „hochladen“ nachrangig. | L | ja |
| 18 | ML Kit Document Scanner (NICHT für den Normal-Build empfohlen) | Läuft über die Google Play-Dienste. PDF Ready schreibt, dass er Diagnosedaten an Google sendet; ob unser Manifest ohne INTERNET bleibt, ist unklar. Widerspricht „keine Telemetrie“. | M | **nein** |
