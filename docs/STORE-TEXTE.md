# Store-Texte (Google Play, Deutsch) – Entwurf

Leitlinien für alle Texte:

- Keine Zusage, dass ein bestimmtes Portal oder eine Behörde die Datei annimmt.
- Keine Portal- oder Behördennamen und keine Marken.
- Nur Funktionen nennen, die im Build 0.1.0 vorhanden und getestet sind.
- Unterstützte Formate: JPEG und PNG.

Zeichenlimits bei Google Play: Titel 30, Kurzbeschreibung 80, Beschreibung 4000 Zeichen. Die Zählungen unten sind
per Skript nachgezählt.

## App-Name (30)

- **Passt ins Portal** (16 Zeichen) – empfohlen
- Alternative: **Passt ins Portal: Fotos zu PDF** (30 Zeichen)

## Kurzbeschreibung (80)

- **Mehrere Fotos → eine lesbare PDF unter deiner Dateigrenze. Ohne Konto, offline.** (79 Zeichen) – empfohlen
- Alternative: **Fotos zu einer lesbaren PDF – passend unter deine Dateigrenze, z. B. 5 MB.** (74 Zeichen)

## Beschreibung

```
Du sollst Unterlagen hochladen – aber das Portal nimmt nur eine PDF bis 5 MB? Passt ins Portal macht aus mehreren Handyfotos eine sortierte, lesbare PDF, die unter deine Dateigrenze passt.

SO GEHT'S
1. Fotos auswählen – über die Fotoauswahl deines Handys. Die App sieht nur die Bilder, die du auswählst.
2. Seiten prüfen – Reihenfolge ändern, drehen, entfernen, Fotos ergänzen. Nichts wird abgeschnitten oder verzerrt.
3. Grenze wählen – 2, 5 oder 10 MB oder ein eigener Wert. Dann „PDF erstellen“.
4. Ergebnis prüfen – z. B. „4,6 MB · unter 5 MB · 7 Seiten“. Mit vergrößerbarer Vorschau, damit du auch Kleingedrucktes kontrollieren kannst. Danach speichern oder teilen.

WARUM DIE GRÖSSE STIMMT
Die App misst die fertige Datei Byte für Byte, nicht eine geschätzte oder gerundete Zahl. Sie bleibt mit Sicherheitsabstand unter deiner Grenze (1 MB = 1.000.000 Bytes). Zuerst wird stärker komprimiert, erst danach die Auflösung verringert – nur so weit wie nötig.

LIEBER EHRLICH ALS UNLESERLICH
Die App verkleinert nie so weit, dass kleine Schrift unlesbar wird. Passen deine Fotos nicht ohne Leseverlust unter die Grenze, sagt sie dir das klar – mit einem Vorschlag, z. B. eine höhere Grenze oder die Seiten auf zwei Dateien aufzuteilen.

PRIVAT
• Alles passiert auf deinem Handy. Die App hat keine Internet-Berechtigung.
• Kein Konto, keine Werbung, kein Abo, keine In-App-Käufe.
• Ort und Kameradaten aus deinen Fotos landen nicht in der PDF.
• Deine Originalfotos bleiben unverändert.
• Entwürfe werden nicht in Backups übertragen.

GUT ZU WISSEN
• Unterstützt: Fotos im Format JPEG und PNG.
• Ob ein Portal die Datei annimmt, hängt von seinen eigenen Vorgaben ab (z. B. Dateiname, Seitenzahl, Format). Die App sorgt für Dateigröße und Lesbarkeit – prüfe die übrigen Vorgaben des Portals selbst.
• Keine Texterkennung (OCR), keine Unterschrift, kein Passwortschutz.
```

Länge: 1.868 Zeichen (Grenze 4.000).

Nicht verwenden:

- „garantiert“, „behördentauglich“, „wird immer angenommen“ oder „für alle Portale“;
- Portal- oder Behördennamen;
- Formate außer JPEG und PNG, etwa „HEIC-Unterstützung“: nicht getestet;
- „kein Qualitätsverlust“. Komprimierung verändert Bilder, die App schützt nur die Lesbarkeit.

**Preisangabe:** In der Play Console einmalig **4,99 €** (Bruttopreis inkl. MwSt., Google führt die Umsatzsteuer ab
**[prüfen]**). Im Beschreibungstext keinen Preis nennen, denn der Preis kann sich ändern.

## Screenshot-Motive

Format 1080 × 1920 (9:16), PNG. Erzeugt durch `StoreScreenshotsTest`, also echte Compose-Oberfläche mit
Beispieldaten. Liegt unter `docs/bilder/`.

| Nr. | Datei | Überschrift | Unterzeile | Inhalt |
|---|---|---|---|---|
| 1 | `store_1_ergebnis.png` | **7 Fotos → 1 PDF · 4,6 MB** | Unter 5 MB – in der fertigen Datei gemessen | Ergebnis-Bildschirm mit grünem Häkchen, „4,6 MB · unter 5 MB · 7 Seiten“, Vorschau der 1. Seite, Teilen/Speichern |
| 2 | `store_2_seiten.png` | **Reihenfolge und Drehung prüfen** | Nichts wird abgeschnitten – jedes Foto bleibt ganz sichtbar | Seitenliste mit echten Miniaturen der Testfotos (Hoch- und Querformat), Knöpfe zum Verschieben, Drehen, Entfernen |
| 3 | `store_3_limit.png` | **Dateigrenze wählen** | 2, 5 oder 10 MB – oder dein eigenes Limit | Limit-Bildschirm, 5 MB ausgewählt, Dateiname „Unterlagen“ |

Alle Inhalte sind synthetisch: Musterdokumente mit dem Aufdruck „MUSTER“, erfundene Namen und Beträge.

**Offenlegung zu Motiv 1:**

- Die Werte „4,6 MB“ und „7 Seiten“ sind die Vorgabe aus dem Auftrag.
- Der echte Export derselben 7 Testfotos ergab **4,7 MB** (4.731.531 Bytes, Stufen [1, 0, 0, 1, 1, 1, 1]).
- Die Vorschau zeigt die echte erste Seite dieses Exports, nur die Zahl ist ein Beispielwert.
- Wer im Store nur echte Messwerte zeigen will, ändert in `StoreScreenshotsTest` den Wert `sizeBytes = 4_612_345`
  auf den gemessenen Wert und die Überschrift auf „4,7 MB“. Dann `./gradlew :app:testDebugUnitTest --tests
  '*StoreScreenshotsTest*'` ausführen.
- Die Beschreibung nennt 4,6 MB nur als Beispiel („z. B.“).

**Noch nicht erstellt** (für die Store-Seite nötig, siehe Release-Checkliste):

- Hi-Res-Icon 512 × 512;
- Feature-Grafik 1024 × 500;
- ab April 2027 laut Google-Blog Tablet- bzw. Faltgerät-Screenshots **[prüfen]**.
