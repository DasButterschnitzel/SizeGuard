# Datenschutz – technischer Stand des Builds 0.2.0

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

- **Keine Telemetrie, keine Analyse- oder Werbe-SDKs, keine Absturzberichte.**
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

## 3. Entwurf: Data-Safety-Angaben (Play Console)

Grundlage ist der echte Build: keine Netzwerkberechtigung, keine SDKs, die Daten senden, Verarbeitung nur auf dem
Gerät.

| Frage im Formular | Entwurf | Begründung |
|---|---|---|
| Erhebt die App Nutzerdaten? | **Nein** | Verarbeitung nur auf dem Gerät gilt laut Google nicht als „Erhebung“ **[prüfen]** |
| Teilt die App Nutzerdaten mit Dritten? | **Nein** | Teilen geschieht nur auf ausdrückliche Aktion der Person über das System-Teilen-Menü. Nutzerinitiierte Übertragungen sind laut Google kein „Teilen“ **[prüfen]** |
| Verschlüsselung bei Übertragung | entfällt | keine Übertragung durch die App |
| Löschung auf Anfrage | entfällt bzw. „Daten werden nicht erhoben“ | lokale Daten: „Neu beginnen“ oder Deinstallation |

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
> überträgt nichts an uns oder Dritte, nutzt keine Analyse- oder Werbedienste und legt kein Konto an.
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
dort **drei Platzhalter** zu füllen bzw. rechtlich zu prüfen:

- Verantwortlicher: Name, Ort und E-Mail sind eingetragen, **Straße, Hausnummer und PLZ fehlen noch**;
- welche Bestelldaten Google beim Kauf weitergibt;
- Rechte der betroffenen Person.

Sonst zeigt die App die eckigen Klammern.
