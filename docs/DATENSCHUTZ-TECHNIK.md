# Datenschutz – technischer Stand des Builds 1.0.0

Dieses Dokument beschreibt, was der Code **tatsächlich** tut. Grundlage sind Quelltext, Manifest und die gebauten APKs.

- Es ist **keine** Rechtsberatung.
- Datenschutzerklärung und Data-Safety-Angaben unten sind **Entwürfe**. Vor der Veröffentlichung müssen sie geprüft
  werden, möglichst von einer fachkundigen Person.
- Die Punkte mit **[prüfen]** beruhen auf Google-Hilfeseiten, die ich nur auszugsweise lesen konnte.

## 1. Berechtigungen und Netzwerk

Geprüft am zusammengeführten Release-Manifest und mit `aapt2 dump permissions` an Debug- und Test-APK.

| Berechtigung | Status |
|---|---|
| `INTERNET`, `ACCESS_NETWORK_STATE` | **nicht vorhanden**. Explizit entfernt (`tools:node="remove"`), falls eine Bibliothek sie mitbringt |
| `READ_MEDIA_IMAGES`, `READ_MEDIA_VISUAL_USER_SELECTED`, `READ/WRITE_EXTERNAL_STORAGE` | **nicht vorhanden**. Kein pauschaler Galerie- oder Speicherzugriff |
| `CAMERA` | **nicht vorhanden**, explizit entfernt. Fotos nimmt die Kamera-App des Systems auf (siehe unten). Dazu steht im Manifest `uses-feature android.hardware.camera` mit `required="false"`: Eine Kamera ist keine Voraussetzung |
| `…DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` | vorhanden. Interne Signatur-Berechtigung von AndroidX, kein Zugriff auf Nutzerdaten |

Ein automatischer Test (`AppFlowTest`) bricht ab, sobald eine der verbotenen Berechtigungen im Manifest auftaucht.

- **Keine Telemetrie, keine Analyse- oder Werbe-SDKs, kein automatischer Versand von Absturzberichten.** Einen
  Fehlerbericht schickt nur die Person selbst, mit ihrer eigenen Mail-App (siehe Abschnitt 2a).
- Die App kann ohne `INTERNET`-Berechtigung keine Netzwerkverbindung öffnen.

Systemdienste außerhalb der App:

- **Fotoauswahl:**
  - Ab Android 13 nutzt die App die Fotoauswahl des Systems (`ACTION_PICK_IMAGES`).
  - Auf Android 8–12 kann Google Play über die Play-Dienste eine nachgerüstete Fotoauswahl bereitstellen. Dafür steht
    `com.google.android.gms.metadata.ModuleDependencies` im Manifest.
  - Ohne diese Nachrüstung öffnet sich die Dokumentauswahl des Systems.
  - Die App bekommt nur die ausgewählten Bilder.
- **Foto aufnehmen (ab 0.2.0):**
  - Die App startet die Kamera-App des Systems (`ACTION_IMAGE_CAPTURE`) und gibt ihr **genau eine** Zieldatei über den
    eigenen FileProvider frei (`cacheDir/kamera/IMG_<Zeit>.jpg`, nur Schreibzugriff für diesen Aufruf).
  - Nach der Aufnahme kopiert die App das Foto wie jedes andere in den Entwurf und löscht die Datei im Kameraordner.
    Bricht die Person ab, wird die leere Datei gelöscht.
  - Was die Kamera-App selbst speichert, etwa eine zusätzliche Kopie in der Galerie oder den Aufnahmeort im Foto,
    liegt außerhalb der App. **Auf Geräten nicht geprüft.**
- **PDF auswählen (ab 0.2.0):** über die Dokumentauswahl des Systems (`ACTION_OPEN_DOCUMENT`, nur
  `application/pdf`). Die App bekommt nur die ausgewählte Datei.
- **Teilen an die App:**
  - Die App steht im Teilen-Menü anderer Apps als „Zu PDF (Sizeguard)“ (auf Englisch „Create PDF (Sizeguard)“), für
    Bilder und PDFs (`ACTION_SEND` und `ACTION_SEND_MULTIPLE` mit `image/*` bzw. `application/pdf`).
  - Sie bekommt dabei nur die geteilten Dateien, mit einer vorübergehenden Leseberechtigung der teilenden App.
  - Die Dateien werden wie bei der Fotoauswahl sofort in den Entwurf übernommen. Defekte Dateien werden einzeln
    gemeldet.
- **Speichern und Teilen:**
  - Speichern läuft über den Systemdialog „Speichern unter“ (Storage Access Framework).
  - Teilen läuft über das Teilen-Menü des Systems.
  - Wohin die PDF geht, entscheidet die Person. Was die Ziel-App damit tut, liegt außerhalb der App.
- **Problem melden (ab 1.0.0):** öffnet die Mail-App der Person mit einer vorbereiteten E-Mail an den Support
  (`ACTION_SEND` mit Empfänger, Betreff und Text). Die App selbst sendet nichts. Einzelheiten in Abschnitt 2a.

## 2. Wo Daten liegen und wann sie gelöscht werden

| Was | Ort | Backup | Gelöscht |
|---|---|---|---|
| Kopien der ausgewählten Fotos (unverändert, mit allen Metadaten des Originals) und Seitenliste `entwurf.json` | `noBackupFilesDir/entwurf` | nie | bei „Neu beginnen“ sofort. Einzelne Fotos, die zu keiner Seite mehr gehören (z. B. entfernt), beim nächsten App-Start, wenn sie älter als 10 Minuten sind |
| Arbeitsdateien während des Exports | `cacheDir/arbeit` | nie | vom Export selbst, auch bei Abbruch und Fehler. Reste nach einem Absturz beim nächsten App-Start |
| Arbeitskopie einer PDF beim Übernehmen (`import-<Zufall>.pdf`, höchstens 200 MB) | `cacheDir/arbeit` | nie | sofort nach dem Übernehmen, auch bei Fehler oder Passwortschutz. Die Seiten liegen danach als JPEG-Bilder im Entwurf |
| Foto der Kamera-App, bis es übernommen ist | `cacheDir/kamera` | nie | sofort nach dem Übernehmen bzw. Abbruch. Reste (etwa wenn Android die App während der Aufnahme beendet hat) beim App-Start, wenn älter als 30 Minuten |
| Fertige PDFs („Meine PDFs“) | `filesDir/ablage/<Zeit>-<Zufall>/<Name>.pdf` plus `info.json` (Seitenzahl, geprüftes Limit, Zeitpunkt) | nie | **nur durch die Person:** „Löschen“ bzw. „Alle löschen“ in „Meine PDFs“, oder Deinstallation. Halbfertige Exporte ohne `info.json` (Absturz) beim nächsten App-Start, wenn älter als 10 Minuten |
| PDFs aus früheren Testbuilds (vor „Meine PDFs“) | `cacheDir/export` | nie | beim App-Start vollständig |
| Miniaturen | nur im Arbeitsspeicher (Seiten max. 24 MB, „Meine PDFs“ max. 8 MB) | – | mit dem App-Prozess |
| Schritte in dieser Sitzung für „Problem melden“ (höchstens 40 kurze Einträge wie „export ok: 3 pages, 1.8 MB“, ohne Dateinamen und Pfade) | nur im Arbeitsspeicher | – | mit dem App-Prozess |
| Fehlerbericht nach einem Absturz (`absturz.txt`) und Merker „schon gefragt“ (`absturz.gefragt`) | `noBackupFilesDir/support` | nie | sobald die Person den Bericht an die Mail-App übergibt oder „Nicht senden“ wählt. Sonst beim ersten App-Start nach 30 Tagen. Ein neuer Absturz ersetzt den alten Bericht |
| Originalfotos | wo sie liegen (Galerie, Cloud-Anbieter …) | – | **werden nie verändert oder gelöscht** |

Warum fertige PDFs bleiben („Meine PDFs“) und je Export einen eigenen Ordner haben:

- Portale verlangen oft dieselben Unterlagen mehrmals, oder ein Upload schlägt fehl. Die geprüfte PDF soll ohne neuen
  Export wieder teilbar sein. Das war der Wunsch nach einer „lokalen Wallet“.
- `filesDir` statt `cacheDir`, weil Android den Cache bei Speichermangel ohne Rückfrage leeren darf.
- Beim Teilen liest die Ziel-App die Datei oft erst später, etwa eine Mail-App beim Senden. Ein neuer Export mit
  gleichem Namen überschreibt nie eine vorhandene Datei.
- Erst wenn der Export erfolgreich geprüft ist, schreibt die App `info.json`. Ohne diese Datei taucht nichts in der
  Liste auf.

Wichtig für die Datenschutzerklärung:

- Die Entwurfskopien enthalten die **Metadaten der Originale**, etwa GPS-Ort und Kameramodell, so wie das System sie
  liefert.
  - Sie bleiben im privaten App-Speicher und landen **nicht** in der PDF.
  - Die PDF enthält nur neu kodierte Bilddaten. Tests bestätigen: kein EXIF, keine Kameradaten, kein PDF-Info-Eintrag,
    kein XMP.
  - Ein Robolectric-Test schreibt GPS-Ort, Kamerahersteller, Modell und Aufnahmezeit in ein Testfoto, exportiert
    es mit der Android-Kodierung und findet danach weder diese Werte noch ein APP1-Segment (EXIF/XMP) in der PDF.
    Auf einem echten Gerät ist das nicht geprüft. Dort kodiert dieselbe Funktion (`Bitmap.compress`).
- „Neu beginnen“ löscht den Entwurf sofort, **nicht** die fertigen PDFs. Diese bleiben in „Meine PDFs“, bis die
  Person sie löscht.
  - Der Hinweis steht in der App an drei Stellen: im Ergebnis („liegt jetzt auch in ‚Meine PDFs‘ – nur auf diesem
    Gerät“), oben in „Meine PDFs“ und in der Datenschutzerklärung.
  - Löschen in der App entfernt den ganzen Ordner des Eintrags sofort. Ob Teile physisch auf dem Speicherchip
    überschreibbar bleiben, entscheidet Android bzw. das Dateisystem. Dazu macht die App keine Zusage.
- Beim Deinstallieren löscht Android alle genannten Ordner.

**Backups:**

- `android:allowBackup="false"` und `fullBackupContent="false"`.
- `dataExtractionRules` schließt für Cloud-Backup **und** Geräteübertragung alle Bereiche aus.
- Ein Test prüft `FLAG_ALLOW_BACKUP = 0`.

**Nicht auf Geräten geprüft:**

- ob Hersteller-Backup-Apps (Samsung, Xiaomi …) sich an diese Regeln halten;
- ob der Flugmodus den Ablauf wirklich nicht stört. Die fehlende `INTERNET`-Berechtigung spricht dafür.

## 2a. Problem melden (Support per Mail-App, ab 1.0.0)

**Wo:** „Datenschutz & Info“ → „Problem melden“, auf jedem Fehlerbildschirm und einmalig nach einem Absturz beim
nächsten Start („Sizeguard wurde unerwartet beendet“ → „Ansehen“ / „Nicht senden“).

**Was die App vorbereitet:** eine E-Mail an die Support-Adresse mit Betreff „Sizeguard <Version>: Problem“ bzw.
„…: Absturz“. Darin steht oben Platz für eigene Worte. Darunter folgen, wenn die Person sie nicht abwählt,
technische Angaben:

- App-Version, Versionscode und Build-Art (debug/test/release);
- Android-Version und API-Stufe, Hersteller und Modell, App-Sprache;
- freier Speicher und Speicherklasse in MB;
- die letzten Schritte seit dem App-Start (siehe Tabelle oben);
- nach einem Absturz der Fehlerbericht: Thread, Schritte vor dem Absturz und Stacktrace (höchstens 12 000 Zeichen).

**Was nie dabei ist:** Fotos, PDFs, deren Inhalte, Anhänge jeder Art. Vor dem Speichern bzw. Anzeigen entfernt die
App aus allen Einträgen und aus dem Stacktrace:

- `content://`- und `file://`-Adressen;
- Pfade unter `/storage`, `/sdcard`, `/data` usw.;
- E-Mail-Adressen;
- Dateinamen von Bildern und PDFs (`.jpg`, `.png`, `.heic`, `.pdf` …).

`SupportTest` prüft das mit Beispielen. Andere Dateinamen oder freie Texte, die eine Fehlermeldung des Systems
enthält, kann der Filter nicht kennen. Deshalb zeigt die App alles vorher an, und die Person kann es abwählen
oder in der Mail-App ändern.

**Ablauf und Kontrolle:**

- Die Person sieht die Angaben vollständig in der App, bevor die Mail-App aufgeht. Ein Haken („Technische Angaben
  anhängen“) ist vorausgewählt und lässt sich abwählen.
- Die Mail-App bekommt Empfänger, Betreff und Text. Erst „Senden“ in der Mail-App verschickt die E-Mail. Die App
  erfährt nicht, ob gesendet wurde.
- Übergibt die Person einen Fehlerbericht an die Mail-App, löscht die App ihn sofort aus ihrem Speicher.
- Ohne Mail-App zeigt die App die Adresse und bietet „Kopieren“ an. Dann liegen Adresse, Betreff und Text in der
  Zwischenablage des Systems, bis etwas anderes kopiert wird.

**Technik:**

- Keine `INTERNET`-Berechtigung, kein eigener Server, kein SDK. Versand und Transportverschlüsselung hängen von der
  Mail-App und dem Mail-Anbieter der Person ab.
- Der Absturz-Handler schreibt den Bericht in den privaten, vom Backup ausgeschlossenen Speicher und gibt dann an
  den Standard-Handler von Android weiter. Er ruft nichts im Netz auf.
- Der Absturzbericht von Android selbst (Android Vitals in der Play Console, falls die Person „Nutzungs- und
  Diagnosedaten“ an Google freigegeben hat) ist davon unabhängig und läuft über Google, nicht über die App
  **[prüfen]**.

**Spam-Schutz der Adresse:** Die Adresse steht nur in der App und wird im Code aus Teilen zusammengesetzt, damit sie
im öffentlichen Repository nicht als Klartext auftaucht. Wer die APK entpackt, findet sie trotzdem. Das ist ein
Schutz gegen einfache Adress-Sammler, kein vollständiger.

**Was wir dabei erhalten:** die E-Mail mit Absenderadresse und dem, was die Person stehen lässt. Wie lange solche
E-Mails aufbewahrt werden, muss vor der Veröffentlichung festgelegt werden **[recht]**.

**Nicht geprüft:** auf echten Geräten mit echten Mail-Apps (Gmail, Outlook, Samsung E-Mail …). Ob jede Mail-App
Empfänger, Betreff und Text übernimmt, zeigt erst der Gerätetest.

## 3. Entwurf: Data-Safety-Angaben (Play Console)

Grundlage ist der echte Build: keine Netzwerkberechtigung, keine SDKs, die Daten senden, Verarbeitung nur auf dem
Gerät. Neu seit 1.0.0 ist „Problem melden“. Damit kann die Person uns freiwillig eine E-Mail mit technischen
Angaben schicken, über ihre eigene Mail-App.

**Was Google dazu schreibt** (nur Suchauszüge gelesen, die Hilfeseite selbst war aus dieser Umgebung nicht
erreichbar **[prüfen]**):

- „Erheben“ heißt, Daten von der App **vom Gerät weg** zu übertragen.
- Gibt die App Daten direkt an eine andere App auf dem Gerät, gilt das grundsätzlich als „Teilen“, auch ohne
  Übertragung durch die App selbst.
- Ausgenommen sind Übertragungen auf eine **bestimmte, von der Person ausgelöste Aktion**, bei der sie das Teilen
  vernünftigerweise erwartet.
- Absturzberichte fallen unter „App-Informationen und -Leistung“ → „Absturzprotokolle“ und „Diagnosedaten“. Beim
  Erheben fragt das Formular, ob die Angabe **optional** ist und ob die Übertragung **verschlüsselt** ist.

Unklar bleibt, ob eine E-Mail, die die Person mit ihrer Mail-App an **uns** schickt, als „Erheben“ zählt. Die
Ausnahme ist für das Teilen mit **Dritten** formuliert, hier sind wir selbst die Empfänger.

**Zwei mögliche Antworten:**

| | A: „Keine Daten erhoben“ | B: vorsichtig angeben |
|---|---|---|
| Erhebt die App Nutzerdaten? | Nein | Ja, nur optional |
| Datentypen | – | App-Informationen und -Leistung: **Absturzprotokolle**, **Diagnosedaten**. Personenbezogene Daten: **E-Mail-Adresse** (Absender) |
| Zweck | – | App-Funktionen (Fehler beheben), Kommunikation mit Entwicklern (Antwort) **[prüfen]** |
| Optional? | – | Ja: nur bei „Problem melden“, mit Vorschau und Abwahl |
| Verschlüsselt übertragen? | entfällt | Nicht zusicherbar: Das hängt von Mail-App und Anbieter ab. Ehrlich wäre „Nein“ |
| Teilen mit Dritten | Nein | Nein |
| Löschung auf Anfrage | entfällt | Ja, per E-Mail an den Support |
| Begründung | Die App überträgt selbst nichts. Die Person verschickt die E-Mail bewusst mit ihrer eigenen App, wie beim Teilen einer PDF | Wir erhalten die Daten tatsächlich. Lieber mehr angeben als zu wenig |
| Folge im Store | Label „Keine Daten erhoben“ | Label nennt die Datentypen als „optional“. „Nicht verschlüsselt“ wirkt abschreckend |

**Empfehlung: B**, solange niemand Fachkundiges A ausdrücklich bestätigt **[recht]**:

- Eine zu knappe Angabe kann zur Ablehnung oder Entfernung führen.
- Eine vorsichtige Angabe kostet nur etwas Wirkung im Store.
- Alternative ohne Formular-Risiko: „Problem melden“ entfernen. Dann bleibt nur die Adresse in der
  Store-Beschreibung, und A gilt wie bis 0.2.0.

Die Entscheidung steht im [Fahrplan](FAHRPLAN.md) als eigener Punkt.

Quellen (nur Suchauszüge):

- [Data-safety-Abschnitt ausfüllen](https://support.google.com/googleplay/android-developer/answer/10787469)
- [Nutzerdaten-Richtlinie](https://support.google.com/googleplay/android-developer/answer/10144311)
- Beispiele, wie SDK-Anbieter „Absturzprotokolle“ und „Diagnosedaten“ einordnen:
  [Unity Cloud Diagnostics](https://docs.unity.com/en-us/cloud-diagnostics/privacy-and-consent/google-data-safety),
  [AppMetrica](https://appmetrica.yandex.com/docs/en/data-security/google-data-safety)

**Vor dem Ausfüllen erneut prüfen:**

- ob neue Bibliotheken Daten senden; den gleichen Manifest-Test erneut laufen lassen;
- ob Google Play selbst (Kauf, Lizenzprüfung, Android Vitals) im Formular angegeben werden muss;
- die aktuellen Formularfragen in der Play Console.

**Lizenzprüfung:** Die App enthält **keine** Lizenzprüfung (Play Licensing / Integrity API). Dafür bräuchte sie
Netzwerkzugriff. Kopien lassen sich also technisch weitergeben. Das ist bewusst so, siehe Release-Checkliste.

## 4. Entwurf: Datenschutzerklärung (zum Prüfen, nicht veröffentlichen)

> **Datenschutzerklärung „Sizeguard“**
>
> Verantwortlich: Sascha Becker, Butterweich.Media, [Straße, Hausnummer und PLZ ergänzen], Dreieich, Deutschland,
> sascha.becker@butterweich.media
>
> **Kurz:** Die App verarbeitet deine Fotos ausschließlich auf deinem Gerät. Sie hat keine Internet-Berechtigung,
> überträgt selbst nichts an uns oder Dritte, nutzt keine Analyse- oder Werbedienste und legt kein Konto an. Nur wenn
> du über „Problem melden“ schreibst, schickst du uns mit deiner Mail-App eine E-Mail.
>
> **Welche Daten:** Nur die Fotos und PDFs, die du selbst auswählst oder mit „Teilen“ an die App schickst, und Fotos,
> die du mit der Kamera-App deines Handys aufnimmst. Die App kopiert sie in ihren privaten Speicher, damit dein
> Entwurf erhalten bleibt. Daraus erstellt sie auf dem Gerät eine PDF. Die Seiten einer PDF speichert sie dabei als
> Bilder. Ort und Kameradaten aus den Fotos übernimmt sie nicht in die PDF. Auf deine übrige Galerie hat die App keinen
> Zugriff, und sie hat keine Kamera-Berechtigung.
>
> *(Absatz in 0.2.0 an Kamera und PDF angepasst, in der App in allen 10 Sprachen. Der Entwurf auf der Website im
> Lovable-Projekt hat noch den alten Absatz und muss vor dem Veröffentlichen angeglichen werden.)*
>
> **Speicherdauer:** Entwurf: bis du „Neu beginnen“ wählst. Fertige PDFs: in „Meine PDFs“, bis du sie dort löschst.
> Alles liegt im privaten Speicher der App, ist von Android-Backups und der Übertragung auf ein neues Gerät
> ausgeschlossen und wird beim Deinstallieren gelöscht. Deine Originalfotos verändert oder löscht die App nicht.
>
> **Weitergabe:** Nur wenn du selbst „Teilen“ oder „Speichern“ wählst, und nur an das Ziel, das du auswählst. Für die
> weitere Verarbeitung dort ist der jeweilige Anbieter verantwortlich.
>
> **Problem melden:** Nur wenn du „Problem melden“ nutzt: Die App öffnet deine Mail-App mit einer vorbereiteten
> E-Mail an uns. Darin steht, was du schreibst, und – wenn du es nicht abwählst – technische Angaben, die du vorher in
> der App siehst: App- und Android-Version, Gerätemodell, Sprache, freier Speicher, die letzten Schritte in der App
> seit ihrem Start und nach einem Absturz der Fehlerbericht. Fotos, PDFs und ihre Inhalte sind nie dabei,
> Dateinamen entfernt die App. Die E-Mail geht erst raus, wenn du in deiner Mail-App auf „Senden“ tippst. Wir
> erhalten sie dann mit deiner Absenderadresse und nutzen sie nur, um dir zu antworten und den Fehler zu beheben.
> Den Fehlerbericht nach einem Absturz legt die App in ihrem privaten Speicher ab. Sie löscht ihn, sobald du ihn an
> die Mail-App übergibst oder verwirfst, spätestens nach 30 Tagen. [Speicherdauer der E-Mails und Rechtsgrundlage
> vor der Veröffentlichung rechtlich prüfen.]
>
> *(Neu in 1.0.0, in der App in allen 10 Sprachen. Fehlt noch auf der Website-Seite im Lovable-Projekt.)*
>
> **Kauf:** Der Kauf läuft über Google Play. Dafür gelten die Datenschutzbestimmungen von Google. [Prüfen, welche
> Bestelldaten in der Play Console sichtbar sind, und hier benennen.]
>
> **Backups:** Die App schließt ihre Daten von Android-Backups und der Geräteübertragung aus.
>
> **Deine Rechte:** [Auskunft, Berichtigung, Löschung, Beschwerde bei einer Aufsichtsbehörde – rechtlich prüfen lassen
> und ergänzen.]
>
> Stand: [Datum]

### In der App oder als Link?

Beides wird gebraucht, aber an verschiedenen Stellen **[prüfen]**:

- **In der App:** Google verlangt einen Link **oder den Text** der Datenschutzerklärung in der App. Die App zeigt den
  vollständigen Text unter „Datenschutz & Info“ (Startbildschirm und Menü der Seitenliste), ohne Internet. Ein
  Link ist nicht nötig.
- **In der Play Console:** Dort ist zusätzlich eine **öffentlich erreichbare URL** Pflicht (keine PDF).
  Vorbereitet ist `https://butterweich.media/sizeguard/datenschutz` (Englisch: `/sizeguard/privacy`) im
  Lovable-Projekt „Butterweich Media Studio“. **Stand 14.12.2026: nur Entwurf, nicht veröffentlicht.** Die Seite
  zeigt denselben Text wie die App. Vor dem Veröffentlichen fehlen noch Straße, Hausnummer und PLZ (auch auf der Lovable-Seite).
- Quellen: [Nutzerdaten-Richtlinie](https://support.google.com/googleplay/android-developer/answer/10144311),
  [Datenschutzerklärung angeben](https://support.google.com/googleplay/android-developer/answer/9859455).
  Gelesen wurden nur Suchauszüge.

Der Text in der App (`res/values/strings.xml`, `privacy_*`) entspricht diesem Entwurf. Vor der Veröffentlichung sind
dort **vier Platzhalter** zu füllen bzw. rechtlich zu prüfen:

- Verantwortlicher: Name, Ort und E-Mail sind eingetragen, **Straße, Hausnummer und PLZ fehlen noch**;
- welche Bestelldaten Google beim Kauf weitergibt;
- Rechte der betroffenen Person;
- Speicherdauer der Support-E-Mails und Rechtsgrundlage (ab 1.0.0).

Sonst zeigt die App die eckigen Klammern.
