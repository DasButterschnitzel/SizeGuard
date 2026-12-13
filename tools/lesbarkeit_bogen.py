#!/usr/bin/env python3
"""Sichtprüfungs-Bogen: schneidet denselben Kleingedruckt-Ausschnitt aus jeder Stufe aus und
stellt ihn in gleicher Anzeigegröße untereinander (wie beim Hineinzoomen in der Vorschau).

Aufruf: python3 tools/lesbarkeit_bogen.py core/build/reports/export/stufen ausgabe.png
"""
import os, subprocess, sys
from PIL import Image, ImageDraw, ImageFont

def find_region(path):
    tsv = subprocess.run(["tesseract", path, "-", "-l", "deu", "tsv"], capture_output=True, text=True).stdout
    rows = [r.split("\t") for r in tsv.splitlines()[1:]]
    boxes = [r for r in rows if len(r) == 12 and r[11].strip() in ("Hinweis", "Kontrastarm")]
    xs = [int(b[6]) for b in boxes]; ys = [int(b[7]) for b in boxes]
    im = Image.open(path)
    x0, y0, y1 = min(xs), min(ys), max(ys) + int(boxes[-1][9]) * 3
    return x0 / im.width, (y0 - 10) / im.height, min(1, (x0 + im.width * 0.42) / im.width), y1 / im.height

def main(d, out):
    orig = os.path.join(d, "foto1_original.jpg")
    rx0, ry0, rx1, ry1 = find_region(orig)
    picks = [("Original (Foto, 3024×4032)", "foto1_original.jpg"),
             ("Stufe 0: 3000 px, Q85 – Start", "foto1_stufe0.jpg"),
             ("Stufe 3: 2600 px, Q65", "foto1_stufe3.jpg"),
             ("Stufe 7: 2000 px, Q50 – Untergrenze", "foto1_stufe7.jpg"),
             ("NICHT verwendet: 1400 px, Q40", "foto1_unter_1400_q40.jpg"),
             ("NICHT verwendet: 1000 px, Q30", "foto1_unter_1000_q30.jpg")]
    W = 1500
    tiles = []
    font = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 26)
    for label, fn in picks:
        im = Image.open(os.path.join(d, fn)).convert("RGB")
        box = (int(rx0 * im.width), int(ry0 * im.height), int(rx1 * im.width), int(ry1 * im.height))
        crop = im.crop(box)
        h = int(crop.height * W / crop.width)
        crop = crop.resize((W, h), Image.BICUBIC)
        tile = Image.new("RGB", (W, h + 40), "white")
        ImageDraw.Draw(tile).text((8, 6), label, fill=(180, 0, 0) if "NICHT" in label else (0, 0, 0), font=font)
        tile.paste(crop, (0, 40))
        tiles.append(tile)
    sheet = Image.new("RGB", (W, sum(t.height + 12 for t in tiles)), (200, 200, 200))
    y = 0
    for t in tiles:
        sheet.paste(t, (0, y)); y += t.height + 12
    sheet.save(out)
    print(out, sheet.size)

if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
