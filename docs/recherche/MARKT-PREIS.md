# Markt, Preis und Sprachen

> Teil der Recherche vom 13.12.2026 (agentischer Workflow, nur GET-Abfragen und Websuche). Verdichtet in [`../STRATEGIE-INTERNATIONAL.md`](../STRATEGIE-INTERNATIONAL.md). Aussagen ohne „belegt“ sind nicht selbst nachgeprüft. Keine Rechtsberatung.

**Kurzfazit**
1. **Geschäftsmodell:** Bezahl-App ohne kostenlose Version passt zu allen Vorgaben. Das Modell „kostenlos + einmalige Freischaltung“ passt **nicht**. Die Play Billing Library bringt seit Version 6 über ihre Abhängigkeit `transport-backend-cct` die Berechtigungen `INTERNET` und `ACCESS_NETWORK_STATE` in das zusammengeführte Manifest. Laut Google schickt sie außerdem zusätzliche Protokolldaten an Google. Das habe ich direkt in den Google-Maven-Artefakten geprüft.
2. **Preis:** Google wandelt 2,99 USD automatisch in etwa 3,19 bis 3,69 € um (Stichprobe). Wer überall genau 2,99 € und 2,99 $ will, muss die Länderpreise von Hand setzen. In der EU ist die Mehrwertsteuer im Preis enthalten, in den USA kommt die Steuer erst an der Kasse dazu. Gebühr für eine neue App in USA, Großbritannien und EWR: 10 % Servicegebühr auf die erste Mio. USD pro Jahr plus 5 % Abrechnungsgebühr. 2,99 € in Deutschland ergeben so etwa 2,14 € netto.
3. **Sprachen, Welle 1 (9 Sprachen):** en (wird neue Standardsprache), de, es, pt-BR, fr, it, id, ja, ko. **Welle 2:** ar (RTL), tr, pl, nl, hi, vi, th, zh-Hant, he (RTL) u. a. Russisch fällt weg, weil dort keine Bezahl-Apps über Google Play verkauft werden.

---
## 1) Sprachen und Märkte

### 1a) Marktdaten (Android/Google Play)
| Kennzahl | Wert | Bewertung | Quelle |
|---|---|---|---|
| Google-Play-Umsatz nur nach Ländern | **nicht gefunden** (belastbar); nur kombinierte iOS+Play-Zahlen | – | [Sensor Tower Prognose 2026](https://sensortower.com/blog/sensor-tower-app-market-forecast-2026) (Host blockiert, nur Suchtreffer) |
| USA größter Markt nach Umsatz | knapp 60 Mrd. USD 2025 (iOS+Play) | wahrscheinlich | [Sensor Tower State of Mobile 2026 (PDF)](https://investgame.net/wp-content/uploads/2026/01/2026-01-22-SensorTower_State_of_Mobile_2026_97_pgs.pdf) |
| Q3 2026: USA 14,63 Mrd., Japan 4,25 Mrd. (Platz 3), Korea > 2 Mrd. USD (iOS+Play) | Sekundärquelle | wahrscheinlich | [gamedevreports Q3'26](https://gamedevreports.substack.com/p/sensor-tower-the-mobile-market-in) |
| Google-Play-Downloads 2025: Indien 18 Mrd. (22,1 %), Brasilien 7,7 Mrd. (9,4 %), USA 5,8 Mrd. (7,1 %), Indonesien 5,7 Mrd. (7 %) | nur Suchtreffer | wahrscheinlich | [AppTweak Downloads nach Land](https://www.apptweak.com/en/reports/app-downloads-by-country) |
| Android-Anteil mobil (Seitenaufrufe): DE ≈ 72 %, BR ≈ 74–79 %, FR ≈ 64 %, KR ≈ 61 %, US ≈ 43 %, JP ≈ 40 %, Europa 62,6 %, weltweit ≈ 72 % | Statcounter | belegt (Suchtreffer) | [DE](https://gs.statcounter.com/os-market-share/mobile/germany), [BR](https://gs.statcounter.com/os-market-share/mobile/brazil), [FR](https://gs.statcounter.com/os-market-share/mobile/france), [KR](https://gs.statcounter.com/os-market-share/mobile/south-korea), [US](https://gs.statcounter.com/os-market-share/mobile/united-states-of-america), [JP](https://gs.statcounter.com/os-market-share/mobile/japan), [Welt](https://gs.statcounter.com/os-market-share/mobile/worldwide) |
| Zahlungsbereitschaft für Bezahl-Apps nach Land | **nicht gefunden** (nur alte oder spielebezogene Umfragen) | – | [AdMob Market Insights](https://www.google.at/admob/pdf/bizkit/chapter-7-market-insights.pdf) |
| Nur ≈ 3 % der Android-Apps kosten Geld | Statista/42matters | wahrscheinlich | [Statista](https://www.statista.com/statistics/266211/distribution-of-free-and-paid-android-apps) |
| Google rät: Englisch hat hohe Priorität; in der Play Console zeigt die Sprachauswahl die Installationen der eigenen Kategorie nach Sprache | Google | belegt (Suchtreffer) | [Google L10n-Hilfe](https://support.google.com/l10n/answer/6360015?hl=en) |
| Russland: Play-Abrechnung seit 10.03.2022 pausiert, Bezahl-Apps seit 05.05.2022 gesperrt | Google und Presse | belegt | [Play Console Hilfe](https://support.google.com/googleplay/android-developer/answer/11950272?hl=en), [Gigazine](https://gigazine.net/gsc_news/en/20220509-google-play-block-paid-apps-in-russia) |
| Google Play in Festlandchina | Verfügbarkeit **nicht offiziell belegt** | unklar | [Bezahl-App-Verfügbarkeit](https://support.google.com/googleplay/answer/143779?hl=en) |

### 1b) Wo strenge Upload-Grenzen vorkommen (Bedarf nach der App)
| Land / Sprache | Portal und Grenze | Quelle |
|---|---|---|
| Kanada (en/fr) | IRCC: 4 MB pro Datei (Secure Account, PR-Portal), 5 MB (IRCC Portal), teils 2 MB; IRCC empfiehlt ≤ 150 DPI | [IRCC 1123](https://ircc.canada.ca/english/helpcentre/answer.asp?qnum=1123), [IRCC 1213](https://ircc.canada.ca/english/helpcentre/answer.asp?qnum=1213) |
| USA (en) | USCIS-Onlineantrag: 12 MB pro Datei; ältere Formulare 6 MB; SAVE 5 MB | [USCIS Online Filing](https://www.uscis.gov/online-filing-options), [SAVE-Tutorial](https://www.uscis.gov/sites/default/files/document/guides/SAVETutorial.pdf) |
| Australien (en) | ImmiAccount: 5 MB pro Datei; Einbürgerung nach Antragstellung 500 KB (nur JPG) | [Home Affairs](https://immi.homeaffairs.gov.au/help-text/eplus/Pages/elp-h2526.aspx), [Einbürgerung (PDF)](https://immi.homeaffairs.gov.au/help-text/online-account/Documents/attach_documents_citizenship.pdf) |
| Indien (en/hi) | Passport Seva (Widerspruch): 1 MB; Portal der Auslandsvertretungen: alle Dokumente zusammen ≤ 1 MB | [Passport Seva FAQ](https://www.passportindia.gov.in/AppOnlineProject/online/faqAppeal), [Botschaft Prag SOP](https://www.eoiprague.gov.in/content/SOP_applicant_portal.docx.pdf) |
| Deutschland (de) | uni-assist: nur PDF, 10 MB pro Datei; Uni Bielefeld 5 MB; Arbeitsagentur-Anleitung 9 MB | [uni-assist FAQ](https://www.uni-assist.de/faq/online-bewerben/), [Uni Bielefeld](https://www.uni-bielefeld.de/studium/studieninteressierte/bewerbung/einschreibung/einschreibungsverfahren), [BA (PDF)](https://www.arbeitsagentur.de/datei/anleitung-zum-hochladen-von-umfangreichen-dokumenten_ba146460.pdf) |
| Spanien (es) | Allgemeines Register REG-AGE: 10 MB pro Dokument, 15 MB gesamt, höchstens 5 Dateien; Innenministerium 2 MB pro Datei | [REG-AGE](https://sede.administracion.gob.es/PAG_Sede/ServiciosElectronicos/RegistroElectronicoGeneral.html), [Interior](https://sede.interior.gob.es/portal/sede/informacion-general/requisitos-tecnicos) |
| Mexiko (es) | COFEPRIS 5 MB, Prepa Abierta 2 MB gesamt, SCT 2 MB, Marca en Línea 10 MB | [COFEPRIS](https://www.gob.mx/cofepris/acciones-y-programas/preguntas-frecuentes-tramites-electronicos?state=published), [Prepa Abierta](https://prepaabierta.sep.gob.mx/inscribete), [Marca en Línea (PDF)](https://www.gob.mx/cms/uploads/attachment/file/745083/Guia_de_usuario_MARCA_EN_LI_NEA_04052022.pdf) |
| Brasilien (pt-BR) | Gesundheitsministerium (Facharztausbildung): PDF bis 1,5 MB; ICMBio-SEI 10 MB; Receita Federal 15 MB | [Saúde](https://www.gov.br/saude/pt-br/composicao/sgtes/residencias-em-saude/sig-residencias/faq/como-os-documentos-devem-ser), [ICMBio (PDF)](https://www.gov.br/icmbio/pt-br/servicos/sistemas/sei-sistema-eletronico-de-informacoes/peticionamento-eletronico/ManualPeticionamentoEletrnicoUsurioExterno.pdf) |
| Frankreich (fr) | Univ. Bordeaux (Gesundheit): 2 Mo pro Dokument; Grenze bei Parcoursup selbst **nicht gefunden** | [Univ. Bordeaux](https://sante.u-bordeaux.fr/download_file/view/298bca89-fabf-4ad3-b9da-a02504183957/397) |
| Indonesien (id) | SSCASN (Staatsdienst): PDF meist ≤ 1000 KB, KTP-Scan ≤ 200 KB (Sekundärquellen) | [pajakku 1](https://pajakku.com/artikel/dokumen-pdf-cpns-gagal-diunggah-di-sscasn-ini-solusinya), [pajakku 2](https://pajakku.com/artikel/ketentuan-ukuran-dan-format-file-scan-ktp-untuk-daftar-cpns) |
| Italien (it) | inPA: Grenze je nach Ausschreibung, Beispiele 20–30 MB pro Datei → eher geringer Bedarf | [Unicas (PDF)](https://www.unicas.it/media/r0dianog/indicazioni-utili-per-presentare-domanda.pdf), [inPA FAQ](https://www.inpa.gov.it/faq-domande-e-risposte) |
| Japan / Korea | **nicht gefunden** (e-Gov: Grenze je Verfahren; Korea nur Beispiel von 2015: 5 MB) | [e-Gov Yayoi](https://support.yayoi-kk.co.jp/subcontents.html?page_id=30041), [110.go.kr](https://110.go.kr/data/storyView.do?curPage=7&num=3328) |

### 1c) Empfehlung Welle 1 (9 Sprachen)
Zur Ordnerbenennung: Google rät, Texte in der häufigsten **Eltern-Variante** abzulegen, also `values-fr` statt `fr_FR`, `values-b+es+419` für Lateinamerika und `values-b+zh+Hant`/`values-b+zh+Hans` statt `values-zh`. Ab Android 7 greift das System auf eine passende Untervariante derselben Sprache zurück ([Android: mehrsprachige Ressourcen](https://developer.android.com/guide/topics/resources/multilingual-support)). Die Syntax steht unter [Alternative Ressourcen](https://developer.android.com/guide/topics/resources/providing-resources); `en-rUS` und `b+es+419` sind beide gültig.

**Wichtig vor allem anderen:** `res/values/` muss **Englisch** werden, Deutsch zieht nach `values-de` um. Fehlt in der Standarddatei eine Zeichenkette, stürzt die App bei nicht unterstützten Sprachen ab ([Android: App lokalisieren](https://developer.android.com/guide/topics/resources/localization)).

| # | Sprache | Android-Ordner | Store-Code | Hauptmärkte | Begründung | Quelle |
|---|---|---|---|---|---|---|
| 1 | Englisch | `values/` (Standard) | en-US (+ en-GB/en-IN/en-AU/en-CA optional) | US, UK, CA, AU, IN | größter Umsatz; viele Einwanderungsportale mit 1–12 MB | [L10n-Hilfe](https://support.google.com/l10n/answer/6360015?hl=en), [IRCC](https://ircc.canada.ca/english/helpcentre/answer.asp?qnum=1123) |
| 2 | Deutsch | `values-de` | de-DE | DE, AT, CH | Heimatmarkt, Android ≈ 72 % | [Statcounter DE](https://gs.statcounter.com/os-market-share/mobile/germany) |
| 3 | Spanisch | `values-es` (neutral) und ggf. `values-b+es+419` | es-ES, es-419, es-US | ES, MX, Lateinamerika | viele 2–10-MB-Grenzen | [Mehrsprachigkeit](https://developer.android.com/guide/topics/resources/multilingual-support), [REG-AGE](https://sede.administracion.gob.es/PAG_Sede/ServiciosElectronicos/RegistroElectronicoGeneral.html) |
| 4 | Portugiesisch (BR) | `values-pt-rBR` | pt-BR (+ pt-PT) | BR (PT) | Platz 2 bei Downloads; 1,5-MB-Grenzen | [AppTweak](https://www.apptweak.com/en/reports/app-downloads-by-country), [gov.br](https://www.gov.br/saude/pt-br/composicao/sgtes/residencias-em-saude/sig-residencias/faq/como-os-documentos-devem-ser) |
| 5 | Französisch | `values-fr` | fr-FR, fr-CA | FR, BE, CH, CA, Afrika | IRCC ist zweisprachig; 2-Mo-Grenzen | [IRCC FR](https://ircc.canada.ca/francais/centre-aide/reponse.asp?qnum=1123) |
| 6 | Italienisch | `values-it` | it-IT | IT | FIGS als üblicher Start; **Bedarf geringer** (20–30 MB) | [AppTweak FIGS](https://www.apptweak.com/en/aso-blog/how-to-decide-which-languages-to-localize-your-game-into), [Unicas](https://www.unicas.it/media/r0dianog/indicazioni-utili-per-presentare-domanda.pdf) |
| 7 | Indonesisch | `values-in` bzw. `values-b+id` (**per Build-Test prüfen**: Android bildet alte Codes in/iw um) | id | ID | stärkster Anwendungsfall (≤ 1000 KB/200 KB); niedriger Preispunkt (≈ 43–48 Tsd. IDR) | [Android Locale](https://developer.android.com/reference/java/util/Locale), [pajakku](https://pajakku.com/artikel/dokumen-pdf-cpns-gagal-diunggah-di-sscasn-ini-solusinya) |
| 8 | Japanisch | `values-ja` | ja-JP | JP | hoher Umsatz, aber Android nur ≈ 40 %; Portal-Bedarf **nicht belegt** → Wette | [gamedevreports](https://gamedevreports.substack.com/p/sensor-tower-the-mobile-market-in), [Statcounter JP](https://gs.statcounter.com/os-market-share/mobile/japan) |
| 9 | Koreanisch | `values-ko` | ko-KR | KR | Android ≈ 61 %, Umsatz > 2 Mrd. USD pro Quartal (iOS+Play); Portal-Bedarf **nicht belegt** | [Statcounter KR](https://gs.statcounter.com/os-market-share/mobile/south-korea) |

**Welle 2:** Arabisch `values-ar` (RTL), Türkisch `values-tr`, Polnisch `values-pl`, Niederländisch `values-nl`, Hindi `values-hi`, Vietnamesisch `values-vi`, Thai `values-th`, Chinesisch traditionell `values-b+zh+Hant` (Store zh-TW/zh-HK), Hebräisch `values-iw`/`b+he` (RTL, Store iw-IL), Ukrainisch, Rumänisch, Tschechisch, Schwedisch. Diese Sprachen sind nur nach Größe bzw. Android-Verbreitung ausgewählt; Portal-Belege habe ich für sie **nicht einzeln recherchiert**. Chinesisch vereinfacht hat niedrige Priorität, weil die Play-Verfügbarkeit in China unklar ist. **Russisch fällt weg** ([Google](https://support.google.com/googleplay/android-developer/answer/11950272?hl=en)). Store-Codes: [Play-Sprachliste](https://support.google.com/googleplay/android-developer/answer/9844778?hl=en).

### 1d) Aufwand für RTL und CJK
| Thema | Was zu tun ist | Quelle |
|---|---|---|
| RTL allgemein | `android:supportsRtl="true"`, start/end statt left/right; Test mit `@Preview(locale="ar")` und „RTL erzwingen“ | [Sprachen unterstützen](https://developer.android.com/training/basics/supporting-devices/languages), [Lokalisierung](https://developer.android.com/guide/topics/resources/localization) |
| RTL: Symbole und Bidi | `autoMirrored` nur für Richtungspfeile, **nicht** für „links/rechts drehen“ (eigene Überlegung); Dateinamen in Sätzen mit `BidiFormatter.unicodeWrap` | [Sprachen unterstützen](https://developer.android.com/training/basics/supporting-devices/languages) |
| RTL: Zahlen und Größen | `String.format` kann landesübliche Ziffern liefern; `Formatter.formatFileSize` rechnet ab Android O im SI-System (1 MB = 1.000.000 Bytes, passt zu minSdk 26) und setzt Bidi-Zeichen bei RTL | [Formatter](https://developer.android.com/reference/android/text/format/Formatter), [Sprachen unterstützen](https://developer.android.com/training/basics/supporting-devices/languages) |
| Pluralformen | Arabisch braucht zero/two/few/many, Polnisch und Tschechisch few/many; Japanisch, Koreanisch und Chinesisch nur „other“ | [String-Ressourcen](https://developer.android.com/guide/topics/resources/string-resource) |
| CJK | kein `values-zh` ohne Schrift-Angabe: Geräte mit Traditionell-Chinesisch fallen sonst auf Englisch zurück; Screenshots und Lektorat pro Schrift | [Mehrsprachigkeit](https://developer.android.com/guide/topics/resources/multilingual-support) |
| Sprachwahl pro App | `generateLocaleConfig = true` bzw. `android:localeConfig` setzen; Sprachen von Bibliotheken über `resourceConfigurations` filtern | [Mehrsprachigkeit](https://developer.android.com/guide/topics/resources/multilingual-support), [Sprachen unterstützen](https://developer.android.com/training/basics/supporting-devices/languages) |

---
## 2) Preis 2,99 € / 2,99 $

### 2a) Regeln bei Google Play
| Punkt | Ergebnis | Bewertung | Quelle |
|---|---|---|---|
| Umrechnung | Google rechnet den Basispreis in Landeswährung um, schlägt in ausgewählten Ländern die Steuer auf, nutzt landesübliche Preismuster; Länderpreise lassen sich einzeln ändern | wahrscheinlich (nur Suchtreffer, Host blockiert) | [Preise einrichten](https://support.google.com/googleplay/android-developer/answer/6334373?hl=en) |
| Preisvorlagen | seit 27.10.2025 keine produktübergreifende Preisverwaltung mehr über Vorlagen | wahrscheinlich | [Preise einrichten](https://support.google.com/googleplay/android-developer/answer/6334373?hl=en) |
| MwSt. | EU und UK: Preis enthält alle Steuern, Google führt die MwSt. ab. USA: Steuer kommt an der Kasse dazu | belegt (Suchtreffer) | [Steuersätze und MwSt.](https://support.google.com/googleplay/android-developer/answer/138000?hl=en), [Steuern für Käufer](https://support.google.com/googleplay/answer/2850368?hl=en) |
| MwSt.-Sätze | DE 19 %, FR 20 %, ES 21 %, IT 22 % | belegt | [EPRS 2026](https://www.europarl.europa.eu/RegData/etudes/BRIE/2026/782613/EPRS_BRI(2026)782613_EN.pdf) |
| Neue Gebühren (USA, UK, EWR ab 30.06.2026; AU 30.09.2026; JP und KR 31.12.2026; übrige Welt 30.09.2027) | erste Mio. USD pro Jahr: **10 %** + Abrechnungsgebühr (USA/UK/EWR **5 %**); darüber 20 % (neue Installationen) bzw. 25 % (bestehende) | belegt (Tabelle im Google-Blog) | [Android-Blog 24.06.2026](https://developer.android.com/blog/posts/expanded-billing-choice-and-lower-fees-on-google-play), [Lower fees](https://support.google.com/googleplay/android-developer/answer/16954621?hl=en) |
| Bezahl-Apps fallen unter dieses Modell | Erstkauf einer Bezahl-App: 10 % auf die erste Mio. plus Abrechnungsgebühr | wahrscheinlich | [Lower fees](https://support.google.com/googleplay/android-developer/answer/16954621?hl=en) |
| Übrige Länder bis zur Umstellung | 15 % auf die erste Mio. USD, danach 30 % | belegt (Suchtreffer) | [Servicegebühren](https://support.google.com/googleplay/android-developer/answer/112622?hl=en), [Änderung 2021](https://support.google.com/googleplay/android-developer/answer/10632485?hl=en) |
| Mindest- und Höchstpreise | Tabelle pro Land vorhanden, **genaue Werte nicht gefunden**; erweiterte Höchstgrenze 10.000 USD auf Antrag (KR 600.000 KRW, BR 8.000 USD). 2,99 liegt laut Stichprobe überall im erlaubten Bereich | teils belegt | [Höhere Preisgrenze](https://support.google.com/googleplay/android-developer/answer/16247119?hl=en), [Vertriebsländer](https://support.google.com/googleplay/android-developer/answer/138294) |

**Netto-Rechnung (eigene Rechnung, Annahme: Gebühr wird auf den Preis ohne Steuer berechnet):** DE 2,99 € → 2,51 € ohne MwSt. → **≈ 2,14 €**. FR → **≈ 2,12 €**. USA 2,99 $ → **≈ 2,54 $**.

### 2b) Stichprobe: was Google aus 2,99 USD macht (Play-Webseiten, 13.12.2026)
Fünf Apps mit US-Preis 2,99 $ in 19 Ländern. Die Werte schwanken je nach App, weil Entwickler eigene Preise setzen oder zu anderen Zeitpunkten umgerechnet haben. Eurozone 2,59–3,69 €, GB 2,19–3,09 £, CH 2,50–3,00 CHF, PL 11,99–17,99 zł, JP 410–440 ¥, KR 3.700–4.700 ₩, BR 13,99–16,99 R$, MX 49–69 MXN, IN 240–300 ₹, ID 43.000–48.000 Rp, TR 62,99–129,99 ₺, CA 3,79–4,19 C$, AU 4,29–4,99 A$. Quellen: [Image to PDF (TAPUNIVERSE)](https://play.google.com/store/apps/details?id=com.tapuniverse.phototopdf), [Image Resizer](https://play.google.com/store/apps/details?id=com.swiperylab.resizephotos), [Image Converter Pro](https://play.google.com/store/apps/details?id=com.csdeveloper.imgconverterpro), [Camera To PDF Scanner Pro](https://play.google.com/store/apps/details?id=com.kaikaisoft.pdfscannerpro), [Compress Video](https://play.google.com/store/apps/details?id=com.tapuniverse.videocompressor) (jeweils mit `&gl=XX`).
→ **Folgerung:** Basispreis 2,99 € mit MwSt. setzen, USA von Hand auf 2,99 $ stellen, die übrigen Länder prüfen und an die Kaufkraft anpassen.

### 2c) Was vergleichbare Apps kosten (US-Store, 13.12.2026)
| App | Modell und Preis | Downloads / Bewertung | Quelle |
|---|---|---|---|
| MDScan + OCR | Bezahl-App 4,99 $ | 1 Mio.+ / 4,48 (22.231) | [Play](https://play.google.com/store/apps/details?id=com.stoik.mdscan) |
| TurboScan Pro | Bezahl-App 5,99 $ (iOS 12,99 $) | 100 Tsd.+ / 4,79 | [Play](https://play.google.com/store/apps/details?id=com.piksoft.turboscan), [iOS](https://apps.apple.com/us/app/turboscan-pro-pdf-scanner/id342548956) |
| Image to PDF – PNG to PDF | Bezahl-App 2,99 $ | 100 Tsd.+ / 4,70 | [Play](https://play.google.com/store/apps/details?id=com.tapuniverse.phototopdf) |
| Fast Scanner | Bezahl-App 4,99 $ | 50 Tsd.+ / 4,63 | [Play](https://play.google.com/store/apps/details?id=com.coolmobilesolution) |
| Image Shrink (Batch-Verkleinerung) | Bezahl-App 1,99 $ | 50 Tsd.+ / 4,44 | [Play](https://play.google.com/store/apps/details?id=com.gmail.anolivetree) |
| ScanWritr Pro | Bezahl-App 3,99 $ | 1 Tsd.+ / 3,83 | [Play](https://play.google.com/store/apps/details?id=com.vanaia.scanwritrneo.pro) |
| Genius Scan Enterprise | Bezahl-App 24,99 $ (iOS 49,99 $) | 100 Tsd.+ / 4,85 | [Play](https://play.google.com/store/apps/details?id=com.thegrizzlylabs.geniusscan) |
| JotNot Scanner Pro (iOS) | Bezahl-App 6,99 $ | 30.455 Bewertungen | [iOS](https://apps.apple.com/us/app/jotnot-scanner-app-pro/id307868751) |
| CamScanner / Adobe Scan / Genius Scan / Tiny Scanner (kostenlos) | In-App-Käufe 0,49–399,99 / 1,99–69,99 / 0,99–49,99 / 1,99–199,99 $ pro Artikel | 500 Mio.+ / 100 Mio.+ / 10 Mio.+ / 10 Mio.+ | [CamScanner](https://play.google.com/store/apps/details?id=com.intsig.camscanner), [Adobe Scan](https://play.google.com/store/apps/details?id=com.adobe.scan.android), [Genius Scan](https://play.google.com/store/apps/details?id=com.thegrizzlylabs.geniusscan.free), [Tiny Scanner](https://play.google.com/store/apps/details?id=com.appxy.tinyscanner) |

→ Einmalig bezahlte Werkzeug-Apps liegen meist bei **1,99–5,99 $**. Mit 2,99 liegt die App im unteren Mittelfeld.

---
## 3) Geschäftsmodell unter den Vorgaben
| Befund | Details | Bewertung | Quelle |
|---|---|---|---|
| Billing Library bringt INTERNET mit | Seit `billing:6.0.1` bis `9.2.1` (aktuell) hängt die Bibliothek von `com.google.android.datatransport:transport-backend-cct:3.1.8` ab. Deren Manifest enthält `INTERNET` und `ACCESS_NETWORK_STATE`; `transport-runtime` zusätzlich `ACCESS_NETWORK_STATE`. Version 5.2.1 hatte diese Abhängigkeit noch nicht | **belegt** (Artefakte geprüft) | [POM 9.2.1](https://dl.google.com/android/maven2/com/android/billingclient/billing/9.2.1/billing-9.2.1.pom), [AAR transport-backend-cct](https://dl.google.com/android/maven2/com/google/android/datatransport/transport-backend-cct/3.1.8/transport-backend-cct-3.1.8.aar) |
| Zusätzliche Protokolldaten | „The Play Billing Library 6 release includes additional logging … This information will be used to improve the performance …“ – widerspricht der Vorgabe „keine Telemetrie“ | belegt | [Billing-Versionshinweise](https://developer.android.com/google/play/billing/release-notes) |
| Berechtigungen per `tools:node="remove"` entfernen | Entwickler berichten, dass es geht; ein offizieller Google-Hinweis dazu **fehlt**, ob es dabei Abstürze gibt, ist ungeklärt | unklar | [GitHub-Issue](https://github.com/alexandre-machado/audio-blackbox/issues/441), [DEV-Artikel](https://dev.to/techiejester/shipping-a-flutter-app-with-no-internet-permission-the-plugins-that-tried-to-add-it-back-n4b) |
| Pflichten bei In-App-Käufen | Google empfiehlt dringend, Käufe auf einem Server zu prüfen; Käufe müssen binnen 3 Tagen bestätigt werden, sonst automatische Erstattung | belegt | [Billing integrieren](https://developer.android.com/google/play/billing/integrate) |
| Bezahl-App | braucht keine Bibliothek; Lizenzprüfung (LVL) läuft über die Play-Store-App mit `CHECK_LICENSE`; „automatischer Schutz“ arbeitet offline (ob er das Manifest ändert: **unklar**) | wahrscheinlich | [Lizenzierung](https://developer.android.com/google/play/licensing/client-side-verification), [Automatischer Schutz](https://support.google.com/googleplay/android-developer/answer/10183279) |
| Nachteile der Bezahl-App ausgleichen | Erstattung binnen 48 h über Play; bis 500 Promo-Codes pro Quartal; Rabattaktionen für Bezahl-Apps; Testphasen nur für **Spiele** | belegt | [Erstattung](https://support.google.com/googleplay/answer/15574908?hl=en), [Promo-Codes](https://support.google.com/googleplay/android-developer/answer/6321495?hl=en), [Rabattaktionen](https://support.google.com/googleplay/android-developer/answer/7271135?hl=en), [Game Trials](https://developer.android.com/games/distribute/game-trials) |

**Empfehlung:** **Bezahl-App ohne kostenlose Version, 2,99 €/2,99 $.** Das ist das einzige Modell, das ohne INTERNET-Berechtigung und ohne Google-Telemetrie auskommt. Eine kostenlose Version mit Freischaltung ginge nur, wenn man Berechtigungen und Abhängigkeiten aus dem Manifest entfernt. Das ist nicht offiziell abgesichert und müsste in Datenschutz und Data-Safety-Angaben offengelegt werden. Denkbar wäre auch eine getrennte „Lite“-App ohne Billing; das ist eine eigene Überlegung, die Play-Richtlinien dafür habe ich nicht geprüft.

---
## 4) Store-Eintrag lokalisieren
| Punkt | Ergebnis | Quelle |
|---|---|---|
| Längen | Titel 30, Kurzbeschreibung 80, Beschreibung 4.000 Zeichen; volle und halbe Zeichenbreite zählen gleich | [App einrichten](https://support.google.com/googleplay/android-developer/answer/9859152?hl=en) |
| Übersetzte Einträge | Ohne eigene Übersetzung zeigt Play eine Google-Translate-Version mit Hinweis oder die Standardsprache; benutzerdefinierte Store-Einträge werden nicht automatisch übersetzt | [Übersetzen und lokalisieren](https://support.google.com/googleplay/android-developer/answer/9844778?hl=en) |
| Screenshots | Ohne eigene Grafiken pro Sprache erscheinen die Grafiken der Standardsprache; Google empfiehlt eigene Screenshots je Sprache, wenn Text darauf steht | [Übersetzen](https://support.google.com/googleplay/android-developer/answer/9844778?hl=en), [Best Practices](https://support.google.com/googleplay/android-developer/answer/13393723?hl=en), [Vorschau-Grafiken](https://support.google.com/googleplay/android-developer/answer/9866151?hl=en) |
| Maschinelle Übersetzung | kostenlos für Store-Eintrag und In-App-Produkte (laut Google 29 Sprachen, von keinem Menschen geprüft); App-Texte per Gemini kostenlos, bearbeitbar, Vorschau im Emulator | [Übersetzen](https://support.google.com/googleplay/android-developer/answer/9844778?hl=en), [Android-Blog 2025](https://developer.android.com/blog/posts/notes-from-google-play-a-look-back-at-the-tools-that-powered-your-growth-in-2025), [Übersetzungsdienste](https://play.google.com/console/about/translationservices/) |
| Menschliche Übersetzung | über die Play Console bestellbar (ab ca. 0,07 USD pro Wort, Suchtreffer) → wird nicht genutzt: Vorgabe ist nur KI-Übersetzung und KI-Lektorat (kein Budget) | [Übersetzungsdienste](https://play.google.com/console/about/translationservices/) |
| Wirkung | Fallstudien zeigen 0 bis über 30 % mehr Conversion; eine unabhängige Studie speziell zu Google Play habe ich **nicht gefunden** | [Smashing Magazine](https://www.smashingmagazine.com/2016/03/design-app-pages-for-better-conversion-case-study-of-paper-by-fiftythree/) |

**Gesperrte Hosts:** support.google.com, google.play, android-developers.googleblog.com, investgame.net, www.apptweak.com und sensortower.com waren nicht erreichbar. Inhalte von dort stammen nur aus Suchtreffern. Rohdaten liegen in (Rohdaten der Recherche, nicht im Repo) und (Rohdaten der Recherche, nicht im Repo)

## Nicht abrufbar oder gescheitert

- support.google.com: per curl (Proxy 403) und WebFetch (DNS) blockiert; alle Play-Console-Hilfeseiten nur über Suchtreffer ausgewertet
- google.play: blockiert (Weiterleitungsziel von play.google.com/console/about/translationservices)
- android-developers.googleblog.com: WebFetch DNS-Fehler; stattdessen die Spiegelung auf developer.android.com/blog genutzt
- investgame.net (Sensor-Tower-PDFs), www.apptweak.com und sensortower.com: WebFetch blockiert, nur Suchtreffer
- Nicht gefunden: Umsatz nur für Google Play nach Ländern, Zahlungsbereitschaft für Bezahl-Apps nach Land, genaue Mindest- und Höchstpreise pro Land, Upload-Grenzen für Japan und Korea
- Ordnername für Indonesisch (values-in oder values-b+id) und Hebräisch (values-iw oder b+he) ist ungeklärt und muss per Build-Test geprüft werden
- Hinweis: Im gemeinsamen Scratch-Ordner habe ich details.py mit cat > geschrieben, ohne vorher zu prüfen, ob die Datei schon existierte. Hatte ein anderer Agent eine gleichnamige Datei, ist sie überschrieben.
