# Datenschutz – technischer Stand des Builds 0.1.0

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
- **Speichern und Teilen:**
  - Speichern läuft über den Systemdialog „Speichern unter“ (Storage Access Framework).
  - Teilen läuft über das Teilen-Menü des Systems.
  - Wohin die PDF geht, entscheidet die Person. Was die Ziel-App damit tut, liegt außerhalb der App.

## 2. Wo Daten liegen und wann sie gelöscht werden

| Was | Ort | Backup | Gelöscht |
|---|---|---|---|
| Kopien der ausgewählten Fotos (unverändert, mit allen Metadaten des Originals) und Seitenliste `entwurf.json` | `noBackupFilesDir/entwurf` | nie | bei „Neu beginnen“ sofort. Einzelne Fotos, die zu keiner Seite mehr gehören (z. B. entfernt), beim nächsten App-Start, wenn sie älter als 10 Minuten sind |
| Arbeitsdateien während des Exports | `cacheDir/arbeit` | nie | vom Export selbst, auch bei Abbruch und Fehler. Reste nach einem Absturz beim nächsten App-Start |
| Fertige PDFs | `cacheDir/export/<Zeit>-<Zufall>/<Name>.pdf` | nie | beim App-Start, wenn älter als 24 Stunden. Nach jedem Export die älteren als 24 Stunden, außer dem gerade angezeigten Ergebnis |
| Miniaturen | nur im Arbeitsspeicher (max. 24 MB) | – | mit dem App-Prozess |
| Originalfotos | wo sie liegen (Galerie, Cloud-Anbieter …) | – | **werden nie verändert oder gelöscht** |

Warum die PDFs 24 Stunden bleiben und je Export einen eigenen Ordner haben:

- Beim Teilen liest die Ziel-App die Datei oft erst später, etwa eine Mail-App beim Senden.
- Ein neuer Export mit gleichem Namen überschreibt deshalb nie eine Datei, die gerade geteilt wird.
- Kein laufender Export wird gelöscht. Beim App-Start läuft noch keiner, und nach einem Export wird nur Älteres
  gelöscht.

Wichtig für die Datenschutzerklärung:

- Die Entwurfskopien enthalten die **Metadaten der Originale**, etwa GPS-Ort und Kameramodell, so wie das System sie
  liefert.
  - Sie bleiben im privaten App-Speicher und landen **nicht** in der PDF.
  - Die PDF enthält nur neu kodierte Bilddaten. Tests bestätigen: kein EXIF, keine Kameradaten, kein PDF-Info-Eintrag,
    kein XMP.
- „Neu beginnen“ löscht den Entwurf sofort, **nicht aber** die letzte PDF im Cache.
  - Diese wird erst nach 24 Stunden beim nächsten App-Start gelöscht.
  - Android kann den Cache bei Speichermangel jederzeit leeren.
  - Wird die App nicht mehr geöffnet, bleibt die PDF im privaten Cache, bis das System ihn leert oder die App
    deinstalliert wird.
  - Mögliche Verbesserung: „Neu beginnen“ löscht auch alte PDFs, außer einer gerade geteilten.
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

> **Datenschutzerklärung „Passt ins Portal“**
>
> Verantwortlich: [Name, Anschrift, E-Mail – ausfüllen]
>
> **Kurz:** Die App verarbeitet deine Fotos ausschließlich auf deinem Gerät. Sie hat keine Internet-Berechtigung,
> überträgt nichts an uns oder Dritte, nutzt keine Analyse- oder Werbedienste und legt kein Konto an.
>
> **Welche Daten:** Die Fotos, die du in der Fotoauswahl deines Geräts auswählst. Die App kopiert sie in ihren
> privaten Speicher, damit dein Entwurf erhalten bleibt. Daraus erstellt sie auf dem Gerät eine PDF. Ort- und
> Kameradaten aus den Fotos übernimmt sie nicht in die PDF.
>
> **Speicherdauer:** Den Entwurf löscht „Neu beginnen“. Erstellte PDFs löscht die App nach spätestens 24 Stunden beim
> nächsten Start aus ihrem Zwischenspeicher. Beim Deinstallieren entfernt Android alle Daten der App. Deine
> Originalfotos verändert oder löscht die App nicht.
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

Google verlangt die Erklärung als **öffentlich erreichbare Webseite**, nicht als PDF, und zusätzlich einen Link in
der App **[prüfen]**.

- Derzeit gibt es in der App keinen solchen Link.
- Er würde als Text-URL ohne Netzwerkzugriff funktionieren und den Browser öffnen.
- Das ist vor der Veröffentlichung nachzurüsten.
