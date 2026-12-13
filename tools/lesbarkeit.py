#!/usr/bin/env python3
"""Lesbarkeitsprüfung der Qualitätsstufen per OCR (tesseract, deu).

Liest die von PdfExporterTest geschriebenen Stufenbilder (foto1_stufeN.jpg) und misst,
welcher Anteil der bekannten Kleingedruckt-Wörter (6/7/8/10 pt, kontrastarm, blau)
von tesseract wiedergefunden wird. OCR ist nur ein Hilfsmaß – die Sichtprüfung bleibt nötig.

Aufruf: python3 tools/lesbarkeit.py core/build/reports/export/stufen
"""
import csv, os, re, subprocess, sys, unicodedata

LINES = {
    "6 pt": "Hinweis 6 pt: Abschlag 1.482,17 EUR fällig am 15.03.2027, Vertragsnummer 48213-77, Zählernummer 5590412.",
    "7 pt": "Hinweis 7 pt: Steuer-ID 00 000 000 000 (Muster), Freibetrag 2.316,00 EUR, Bescheid vom 04.11.2026.",
    "8 pt": "Hinweis 8 pt: Miete 845,00 EUR zuzüglich Nebenkosten 212,50 EUR, Kaution 2.535,00 EUR, Wohnung 3. OG links.",
    "10 pt": "Hinweis 10 pt: Bitte reichen Sie alle Unterlagen vollständig bis zum 31.01.2027 ein.",
    "grau 8 pt": "Kontrastarm 8 pt: Seite gedruckt am 05.11.2026 um 14:32 Uhr, Vorgang 7731-AB-2026.",
    "blau 8 pt": "Blauer Vermerk: geprüft, Sachbearbeitung Team 4, Durchwahl 0000-123.",
    "Fuß 7 pt": "Fußzeile 7 pt – Musterfirma Beispiel GmbH – Amtsgericht Musterstadt HRB 00000",
}

def norm(t):
    t = unicodedata.normalize("NFC", t)
    return [w for w in re.split(r"[\s,;:()–]+", t) if len(w) >= 2]

def ocr(path):
    out = subprocess.run(["tesseract", path, "-", "-l", "deu", "--psm", "3"], capture_output=True, text=True)
    return out.stdout

def recall(truth, text):
    words = norm(truth)
    found = set(norm(text))
    hits = sum(1 for w in words if w in found)
    return hits / len(words)

def main(d):
    levels = {}
    with open(os.path.join(d, "stufen.csv")) as f:
        for row in csv.DictReader(f, delimiter=";"):
            levels[row["stufe"]] = row
    files = [("Original", "foto1_original.jpg", "")]
    for key, r in levels.items():
        desc = f"{r['lange_kante']} px / Q{r['qualitaet']} (~{r['dpi_a4']} dpi)"
        if key.startswith("u"):
            files.append(("unter Grenze", f"foto1_unter_{r['lange_kante']}_q{r['qualitaet']}.jpg", desc))
        else:
            files.append((f"Stufe {key}", f"foto1_stufe{key}.jpg", desc))
    header = ["Stufe", "Einstellung", "Bytes"] + list(LINES)
    print("| " + " | ".join(header) + " |")
    print("|" + "---|" * len(header))
    for name, fn, desc in files:
        path = os.path.join(d, fn)
        text = ocr(path)
        cells = [name, desc, f"{os.path.getsize(path):,}".replace(",", ".")]
        cells += [f"{recall(t, text) * 100:.0f} %" for t in LINES.values()]
        print("| " + " | ".join(cells) + " |")

if __name__ == "__main__":
    main(sys.argv[1])
