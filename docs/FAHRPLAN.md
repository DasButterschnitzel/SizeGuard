# Fahrplan bis zum Release im Play Store (Sizeguard 1.0.0)

Stand: 14.12.2026. Die Phasen kommen in der Reihenfolge, in der sie sich am besten abarbeiten lassen. Einzelheiten
und Begründungen stehen in der [Release-Checkliste](RELEASE-CHECKLISTE.md). Dieser Fahrplan sagt, **was wann
dran ist und wer es macht**.

- **Du**: die Inhaberin bzw. der Inhaber. Konten, Schlüssel, Unterschriften, Rechtsfragen, Freigaben.
- **Ich**: Claude, in einer neuen Sitzung auf Zuruf. Code, Texte in 10 Sprachen, Builds, Tests, Doku.
- **[recht]**: Rechtsfrage, von mir nicht geprüft, fachkundig klären lassen. **[prüfen]**: aus Google-Hilfeseiten,
  die ich nur auszugsweise lesen konnte. Vor dem Handeln auf der Originalseite bestätigen.

> **App Store oder Play Store?** Sizeguard ist eine **Android-App**. Dieser Fahrplan führt in den **Google Play
> Store**. Für Apples App Store (iPhone) bräuchte es eine eigene iOS-App, also eine Neuentwicklung. Dazu kämen
> ein Mac mit Xcode und eine Mitgliedschaft im Apple Developer Program mit Jahresgebühr **[prüfen]**. Das lohnt sich
> erst, wenn die Android-Version läuft und verkauft (siehe Phase 12).

## Überblick

| # | Phase | Wer | Aufwand | Wartezeit danach |
|---|---|---|---|---|
| 0 | Test-APK auf dem eigenen Handy ausprobieren | Du | 1–2 h | – |
| 1 | Support-Postfach und Store-Adresse einrichten | Du | 30 min | – |
| 2 | Rechtliches klären, Platzhalter füllen | Du (+ Fachperson), Ich setze ein | 1–3 h + Termin | Antwort der Fachperson |
| 3 | Google-Play-Entwicklerkonto | Du | 1 h | **bis ca. 4 Wochen** Identitätsprüfung **[prüfen]** |
| 4 | Upload-Schlüssel anlegen | Du | 15 min | – |
| 5 | Datenschutzseite veröffentlichen | Ich, nach deinem OK | 15 min | – |
| 6 | App in der Play Console anlegen und Formulare ausfüllen | Du | 2–3 h | – |
| 7 | Store-Video auf YouTube | Du | 20 min | – |
| 8 | Signiertes Bundle bauen und hochladen | Du | 30 min | Prüfung durch Google |
| 9 | Geschlossener Test | Du + 12 Testpersonen | 30 min + Betreuung | **14 Tage am Stück** **[prüfen]** |
| 10 | Produktion beantragen und veröffentlichen | Du | 30 min | einige Tage Prüfung **[prüfen]** |
| 11 | Nach dem Start | Du + Ich | laufend | – |

**Kritischer Pfad:** Die Identitätsprüfung (Phase 3) und der 14-Tage-Test (Phase 9) dauern am längsten. Starte
Phase 3 deshalb **sofort**, parallel zu Phase 0–2. Realistisch sind 4 bis 6 Wochen bis zum Start, wenn nichts
hakt.

## Was schon fertig ist (Ich)

- [x] App 1.0.0, `versionCode` 3, Paket `media.butterweich.sizeguard`, 10 Sprachen.
- [x] Funktionen:
  - Fotos holen per Fotoauswahl, Kamera-App und Teilen; PDF verkleinern;
  - sortieren, drehen, zuschneiden mit Entzerrung, zwei Seiten auf ein Blatt;
  - Seitenformat und Farbmodus; Größenlimit in Bytes, automatisch auf mehrere PDFs aufteilen;
  - „Meine PDFs“; Datenschutz und Lizenzen in der App;
  - **neu: „Problem melden“** per Mail-App, mit Fehlerbericht nach einem Absturz.
- [x] Keine Internet-, Kamera- oder Galerie-Berechtigung. Kein Konto, keine Werbung, keine Telemetrie.
- [x] Lint ohne Befund, alle automatischen Tests grün. Zahlen und Grenzen: [TESTBERICHT.md](TESTBERICHT.md).
- [x] Google-Vorgaben im Build: Ziel-API 36, App Bundle, 16-KB-Speicherseiten.
- [x] Store-Material:
  - Texte für alle Sprachen ([STORE-TEXTE.md](STORE-TEXTE.md));
  - 5 Screenshots, Icon 512 px, Feature-Grafik;
  - Store-Video 35 s mit Artlist-Musik.
- [x] Werkzeuge:
  - `tools/release.sh` baut das signierte Bundle;
  - `tools/retrace.sh` macht Fehlerberichte lesbar;
  - `keystore.properties.example` ist die Vorlage für den Schlüssel.

## Phase 0: Test-APK auf dem eigenen Handy (Du, 1–2 h)

Die Datei `Sizeguard-1.0.0-test.apk` aus `dist/` entspricht dem späteren Store-Build. Sie läuft **neben** anderen
Versionen, weil ihr Paketname auf `.test` endet. Auf einem echten Gerät lief bisher **keine** Version, das hier
ist der erste echte Test.

- [ ] Installieren. Android fragt einmal nach „Unbekannte Apps installieren“ für die App, mit der du die Datei
  öffnest.
- [ ] Ein echter Durchlauf mit **eigenen, unkritischen** Fotos, etwa Rechnungen oder Rezepte. Keine Ausweise,
  keine Bewerbungsunterlagen:
  - Fotos aus der Galerie, ein Foto mit der Kamera, eine PDF per „Teilen“ aus der Mail;
  - sortieren, drehen, zuschneiden, zwei Seiten auf ein Blatt;
  - Limit 2 MB, PDF erstellen, Vorschau vergrößern, speichern und teilen;
  - „Meine PDFs“: nach einem Neustart noch da?
- [ ] „Problem melden“ (unter „Datenschutz & Info“) bis zur fertigen E-Mail in Gmail öffnen. Stehen Empfänger,
  Betreff und Angaben drin? **Abschicken erst nach Phase 1**, sonst kommt die E-Mail als unzustellbar zurück.
- [ ] Sprache prüfen (Android 13+: Einstellungen → Apps → Sizeguard → Sprache → English): Steht unter „File
  name“ jetzt „Documents“ statt „Unterlagen“? Danach wieder Deutsch einstellen.
- [ ] Im Flugmodus wiederholen.
- [ ] Alles, was hakt oder komisch aussieht, notieren (Screenshot reicht) und mir schicken. **Ich** behebe es und
  baue eine neue Test-APK.
- Die vollständige Gerätematrix für später steht in der Release-Checkliste, Abschnitt F.

## Phase 1: Support-Postfach und Store-Adresse (Du, 30 min)

Die App schickt Meldungen an das Postfach „sizeguard“ bei butterweich.media. Die Adresse ist im Code fest
eingetragen und muss **vor** dem ersten Test mit anderen Personen existieren.

- [ ] Beim Mail-Anbieter von butterweich.media einen **Alias** „sizeguard“ anlegen, der in dein Postfach
  weiterleitet. Ein Alias genügt, ein eigenes Postfach ist nicht nötig.
- [ ] Filterregel: E-Mails an diesen Alias in einen eigenen Ordner bzw. ein Label. Alle Meldungen aus der App haben
  einen Betreff, der mit „Sizeguard “ beginnt, in jeder Sprache, z. B. „Sizeguard 1.0.0: Problem“.
- [ ] Testmail aus der App (Phase 0) an dich selbst schicken und prüfen, dass sie ankommt.
- [ ] **Spam-Schutz:**
  - Die Adresse nirgends veröffentlichen: nicht auf der Website, nicht im Store-Eintrag, nicht in Social Media. Im
    öffentlichen Repository steht sie nicht im Klartext.
  - Wer die APK entpackt, findet sie trotzdem. Das ist ein Schutz gegen einfache Adress-Sammler, kein
    vollständiger.
  - Wenn doch Spam kommt: Alias löschen, neuen anlegen. **Ich** trage die neue Adresse ein (eine Zeile in
    `SupportContact`), dann folgt ein Update.
- [ ] **Öffentliche Kontaktadresse für den Store** festlegen. Google verlangt eine öffentliche E-Mail im
  Store-Eintrag, und als Händler werden Name, Anschrift, Telefon und E-Mail angezeigt **[prüfen]**. Dafür einen
  **zweiten** Alias nehmen, nicht den Support-Alias. Ein Spamfilter ist dort Pflicht.
- [ ] Optional: In der Datenschutzerklärung steht deine persönliche Adresse (Vorname.Nachname@). Wenn du dort
  lieber einen Alias willst, z. B. für Datenschutz: sag Bescheid. **Ich** ändere sie in allen 10 Sprachen.

## Phase 2: Rechtliches klären, Platzhalter füllen (Du + Fachperson, Ich setze ein)

In der App stehen noch Hinweise in eckigen Klammern. Die App zeigt sie so an, bis sie ersetzt sind. **So darf sie
nicht in den Store.**

- [ ] **Anschrift** des Verantwortlichen (Straße, Hausnummer, PLZ). Schick sie mir, **Ich** trage sie in allen 10
  Sprachen ein.
- [ ] **[recht]** mit einer fachkundigen Person klären (z. B. IHK-Beratung, Anwältin oder Anwalt für IT-Recht).
  Mitnehmen: den Entwurf aus [DATENSCHUTZ-TECHNIK.md](DATENSCHUTZ-TECHNIK.md#4-entwurf-datenschutzerklärung-zum-prüfen-nicht-veröffentlichen)
  und die Liste:
  1. Welche Bestelldaten gibt Google beim Kauf an dich weiter, und was muss dazu in der Erklärung stehen?
  2. Betroffenenrechte (Auskunft, Löschung, Beschwerde) – Formulierung.
  3. Support-E-Mails: Rechtsgrundlage und wie lange du sie aufbewahrst.
  4. **Data-Safety-Angabe** für „Problem melden“: Variante A („keine Daten erhoben“) oder B (Absturzprotokolle,
     Diagnosedaten und E-Mail-Adresse als optional angeben). Meine Empfehlung ist B, Begründung in
     [DATENSCHUTZ-TECHNIK.md](DATENSCHUTZ-TECHNIK.md#3-entwurf-data-safety-angaben-play-console).
  5. Händlerstatus: Deine Anschrift und Telefonnummer werden im Store öffentlich. Ist eine Geschäftsanschrift
     möglich?
  6. Impressum: Die Website verlinkt „Impressum“ und „Datenschutz“ im Footer noch ins Leere.
  7. Widerrufsrecht bei digitalen Inhalten. Google erstattet in einem kurzen Zeitfenster selbst **[prüfen]**.
  8. Steuern: Kleinunternehmerregelung, Gewerbe, Einnahmen aus Google Play.
  9. Barrierefreiheit (BFSG): Gilt die Ausnahme für Kleinstunternehmen auch für eine verkaufte App?
- [ ] **Markenlücken** schließen (15 min im Browser): „sizeguard“ und „size guard“ bei USPTO, UKIPO, WIPO Brand DB,
  TMview und im Shopify App Store suchen. Wonach ein Treffer zählt, steht in der Release-Checkliste, Abschnitt C2.
- [ ] Ergebnisse an mich. **Ich** ersetze die Platzhalter in allen 10 Sprachen (KI-Übersetzung und KI-Lektorat),
  passe die Website-Fassung an und baue neu.

## Phase 3: Google-Play-Entwicklerkonto (Du, 1 h + Wartezeit)

**Sofort starten**, weil die Prüfung dauern kann.

- [ ] **Kontotyp wählen** **[prüfen]**:
  - **Persönlich:** geht ohne Firmennummer. Aber: Neue persönliche Konten (seit 13.11.2023) müssen vor der
    Produktion einen **geschlossenen Test mit mindestens 12 Personen über 14 Tage** machen (Phase 9).
  - **Organisation:** braucht eine **D-U-N-S-Nummer** (kostenlos, Beantragung kann Wochen dauern). Ob die
    Test-Pflicht hier entfällt, ist **unbestätigt**.
  - Für ein Kleingewerbe ohne D-U-N-S-Nummer ist das persönliche Konto meist der schnellere Weg.
- [ ] Konto anlegen, einmalige Gebühr zahlen **[prüfen]**, Identität mit amtlichem Ausweis bestätigen.
- [ ] **Zahlungsprofil (Händlerkonto)** einrichten: Pflicht für kostenpflichtige Apps.
- [ ] **Händler-Erklärung** ausfüllen (EU-Verbraucherrecht): Bei einer kostenpflichtigen App bist du Händler
  **[prüfen]**.
- [ ] Bankverbindung und Steuerangaben im Zahlungsprofil.

## Phase 4: Upload-Schlüssel anlegen (Du, 15 min)

Mit diesem Schlüssel signierst du jedes Update. Google verwaltet den eigentlichen App-Schlüssel (Play App
Signing). Geht der Upload-Schlüssel verloren, kann Google ihn zurücksetzen.

- [ ] Auf **deinem** Rechner (JDK 17 oder neuer):
  ```
  keytool -genkeypair -v -keystore ~/sicher/sizeguard-upload.jks -alias upload \
          -keyalg RSA -keysize 4096 -validity 10000
  ```
- [ ] Im Projektordner `keystore.properties.example` nach `keystore.properties` kopieren und Pfad und Passwörter
  eintragen. Diese Datei und die `.jks` bleiben **nur auf deinem Rechner**, sie sind in `.gitignore`.
- [ ] Sichern: `.jks` und Passwort an zwei getrennten Orten, z. B. im Passwortmanager und auf einem
  verschlüsselten USB-Stick.
- **Schick mir nie** Schlüssel oder Passwörter, auch nicht im Chat.

## Phase 5: Datenschutzseite veröffentlichen (Ich, nach deinem OK)

- Vorbereitet ist ein Entwurf im Lovable-Projekt „Butterweich Media Studio“: `/sizeguard/datenschutz` und
  `/sizeguard/privacy`.
- Dem Entwurf fehlen noch der Absatz „Problem melden“, die Absätze zu Kamera und PDF aus 0.2.0 und die
  Platzhalter aus Phase 2.
- [ ] Nach Phase 2 gleicht **Ich** den Entwurf an den App-Text an und zeige dir die Änderung.
- [ ] Du gibst frei. Dann übernehme **Ich** den Entwurf und veröffentliche. **Nichts davon geschieht ohne deine
  ausdrückliche Freigabe.**
- [ ] Die URL `https://butterweich.media/sizeguard/datenschutz` öffnen und prüfen, ob sie ohne Login erreichbar ist.

## Phase 6: App in der Play Console anlegen (Du, 2–3 h)

- [ ] App erstellen: Name **Sizeguard**, Standardsprache **Englisch (USA)**, **App** (kein Spiel), **kostenpflichtig**.
  - Achtung: Eine kostenlose App kann später **nicht** kostenpflichtig werden **[prüfen]**.
- [ ] **App-Inhalte** (Abschnitt „Richtlinien“):
  - Datenschutzerklärung: URL aus Phase 5;
  - App-Zugriff: „Alle Funktionen ohne besondere Zugangsdaten verfügbar“;
  - Werbung: Nein;
  - Einstufung des Inhalts (IARC-Fragebogen): keine Gewalt, keine Nutzerinhalte für andere, kein Teilen des
    Standorts;
  - Zielgruppe: Erwachsene, keine Kinder-App;
  - Datensicherheit: Variante A oder B aus Phase 2;
  - weitere Erklärungen (Behörden-App, Finanzfunktionen, Gesundheit): jeweils Nein. Sizeguard ist **keine**
    Behörden-App.
- [ ] **Store-Eintrag** (Englisch, dann Deutsch und die übrigen Sprachen als Übersetzung):
  - Titel, Kurzbeschreibung, Beschreibung: [STORE-TEXTE.md](STORE-TEXTE.md). Die nicht-deutschen Texte sind
    KI-Entwürfe.
  - Screenshots: `docs/bilder/store_*.png` (5 Stück, 1080 × 1920).
  - Icon: `marketing/brand/play-icon-512.png`.
  - Feature-Grafik: `marketing/store/feature-graphic-en.png`, im deutschen Eintrag `feature-graphic-de.png`.
  - Video: YouTube-URL aus Phase 7, nur im englischen Eintrag.
  - Kategorie: „Produktivität“ (oder „Tools“); Kontakt-E-Mail aus Phase 1, **nicht** die Support-Adresse.
- [ ] **Preis**: 2,99 € (Deutschland/Eurozone) und US$ 2.99. Die Vorschläge für andere Länder einzeln ansehen.
- [ ] **Länder**: nur Länder mit fertiger Übersetzung, siehe [STRATEGIE-INTERNATIONAL.md](STRATEGIE-INTERNATIONAL.md).

## Phase 7: Store-Video auf YouTube (Du, 20 min)

- [ ] **[prüfen]** Deckt dein Artlist-Abo YouTube und Werbung für eine verkaufte App ab? Den YouTube-Kanal bei
  Artlist freigeben, damit Content-ID keinen Anspruch erhebt.
- [ ] `marketing/video/Sizeguard-Store-Video-16x9.mp4` hochladen: „Öffentlich“ oder „Nicht gelistet“, Einbetten
  erlaubt, keine Monetarisierung, kein Short.
- [ ] URL im englischen Store-Eintrag eintragen.

## Phase 8: Signiertes Bundle bauen und hochladen (Du, 30 min)

- [ ] Auf deinem Rechner mit Android SDK und JDK 17+ im Projektordner: `tools/release.sh`. Das Skript macht
  Folgendes:
  - lässt Lint und alle Tests laufen;
  - baut das AAB und prüft, dass es mit **deinem** Schlüssel signiert ist;
  - legt AAB, `mapping-1.0.0.txt` und Prüfsummen in `dist/release-1.0.0/` ab;
  - lädt **nichts** hoch.
  - Alternative: Android Studio öffnen und dort im Terminal ausführen.
- [ ] Play Console → Testen → **Geschlossener Test** → neuen Release erstellen → AAB hochladen. „Play App Signing“
  bestätigen.
- [ ] Im App-Bundle-Explorer bei dieser Version nachsehen, ob die Deobfuscation-Datei schon da ist. Das AAB bringt
  sie mit. Falls nicht, `mapping-1.0.0.txt` hochladen **[prüfen]**.
- [ ] `dist/release-1.0.0/` sichern. Die `mapping`-Datei jeder veröffentlichten Version wird später zum Lesen von
  Fehlerberichten gebraucht.

## Phase 9: Geschlossener Test (Du + 12 Testpersonen, 14 Tage)

- [ ] 12 oder mehr Personen mit Google-Konto finden (Freundeskreis, Familie, Kundschaft). Ihre Adressen als
  Testliste oder Google-Gruppe eintragen.
- [ ] Dieselben Adressen als **Lizenztester** eintragen (Einstellungen → Lizenztests), damit sie die
  kostenpflichtige App ohne echte Belastung installieren können **[prüfen]**.
- [ ] Einladungslink verschicken. Wichtig: Alle müssen **14 Tage am Stück** angemeldet bleiben **[prüfen]**.
- [ ] Bitte an die Testpersonen:
  - mit unkritischen Unterlagen ausprobieren, nicht mit Ausweisen;
  - Fehler über „Problem melden“ schicken. Das testet gleich das Postfach.
- [ ] Optional parallel: der Nutzertest mit 5 Personen aus [NUTZERTEST.md](NUTZERTEST.md).
- [ ] Rückmeldungen an mich. **Ich** behebe, erhöhe `versionCode` und baue neu. Du lädst das neue AAB in denselben
  Test-Track. Der 14-Tage-Zeitraum läuft dabei weiter **[prüfen]**.

## Phase 10: Produktion beantragen und veröffentlichen (Du)

- [ ] Nach 14 Tagen in der Play Console den **Zugang zur Produktion beantragen**. Google fragt nach dem Test, also
  wie viele getestet haben, was es an Feedback gab und was geändert wurde **[prüfen]**.
- [ ] Nach der Freigabe: Release in **Produktion**, gestaffelt, z. B. erst 20 %, nach ein paar Tagen ohne Probleme
  100 %.
- [ ] Die erste Prüfung durch Google kann mehrere Tage dauern **[prüfen]**.
- [ ] Am Starttag: Store-Seite mit Screenshots sichern. Das belegt das Datum der ersten Nutzung des Namens
  „Sizeguard“.

## Phase 11: Nach dem Start (laufend)

- [ ] **Support-Mails** beantworten. Für einen Fehlerbericht aus einer E-Mail: den Text ab „Stack trace:“ in eine
  Datei kopieren, dann `tools/retrace.sh dist/release-1.0.0/mapping-1.0.0.txt bericht.txt` ausführen oder den
  Bericht an mich geben.
- [ ] **Android Vitals** in der Play Console ansehen: Abstürze und ANRs, von Google gesammelt, unabhängig von der
  App.
- [ ] Bewertungen beantworten.
- [ ] **Updates:** für jedes Update erhöht **Ich** `versionCode` und `versionName`. Du baust mit
  `tools/release.sh` und lädst hoch.
- [ ] **Fristen von Google:**
  - ab April 2027 neue Vorgaben für große Bildschirme, mit Screenshots für Tablets bzw. Faltgeräte;
  - ab August 2027 Ziel-API 37 für Updates.

## Phase 12: Später, optional

- **iPhone-Version (Apple App Store):** eigene App, z. B. mit SwiftUI. Die Größenlogik (`core`) ist reines Kotlin
  und ließe sich mit Kotlin Multiplatform teilweise weiterverwenden. Aufwand groß. Erst entscheiden, wenn die
  Android-Zahlen da sind.
- **Lizenzprüfung** gegen Weitergabe der APK: bewusst weggelassen, siehe Release-Checkliste, Abschnitt C.
- **Weitere Sprachen** und lokalisierte Screenshots: siehe [STRATEGIE-INTERNATIONAL.md](STRATEGIE-INTERNATIONAL.md).
