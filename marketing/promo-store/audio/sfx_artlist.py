# /// script
# requires-python = ">=3.10"
# dependencies = ["librosa>=0.10", "numpy", "scipy", "soundfile"]
# ///
"""Klangpunkte aus fertigen Artlist-Soundeffekten statt synthetischer Klänge (ersetzt sfx.mjs für diesen Film).

    node <skill>/scripts/render.mjs --film promo-intl --hits      (schreibt out/promo-intl/hits.json)
    uv run promo-intl/audio/sfx_artlist.py                         (aus marketing/; schreibt audio/sfx.wav)

Die Klangliste steht wie immer in film.js (HITS): [beat, label, 'al:<name>', opts]. Mehrere Klänge mit '+'.
opts: gain (linear), semi (Tonhöhe in Halbtönen, per Umsampeln), anchor ('onset' | 'peak'), pan (-1..1).
'onset' legt den Einschwingpunkt des Klangs auf den Schlag, 'peak' das Lautheitsmaximum (Whooshes).
Die Rohdateien liegen in audio/artlist/ (nicht im Repository: Artlist-Lizenz, öffentliches Repo).
"""

import json
from pathlib import Path

import librosa
import numpy as np
import soundfile as sf

FILM = Path(__file__).resolve().parent.parent
ROOT = FILM.parent
SR = 48000
STEM = 0.5   # Grundpegel der Klangspur; mix.mjs mastert die Summe

# name: (datei, anchor, gain). Titel und Anbieter stehen in README.md (Abschnitt Musik und Klang).
PALETTE = {
    "downer": ("sfx_downer.wav", "onset", 0.9),          # Artlist Original – Deep Impact – Impactful Downer
    "pop": ("sfx_pop.wav", "onset", 0.8),                # Ni Sound – Clear UI – Simple Modern Pop
    "click": ("sfx_click.wav", "onset", 0.8),            # Ni Sound – Clear UI – Simple Modern Click
    "confirm": ("sfx_confirm.wav", "onset", 0.7),        # SoundCrib – Bright UI – Select Confirmation
    "err": ("sfx_err.wav", "onset", 0.75),               # Ni Sound – Modern UI – Buzzy Botton (so im Katalog)
    "chime": ("sfx_chime.wav", "onset", 0.8),            # Ni Sound – Modern UI – Classic Positive Chime
    "achieve": ("sfx_achieve.wav", "onset", 0.7),        # SoundCrib – Bright UI – Chimes Achievement 01
    "stamp": ("sfx_stamp.wav", "peak", 1.0),             # Bjorn Lynne – Office Stationary – Rubber Stamp
    "paper": ("sfx_paper.wav", "peak", 0.8),             # SpillAudio – Crumples – Sliding Off Stack
    "wh_fabric": ("sfx_wh_fabric.wav", "peak", 0.7),     # Cinemear – Petite Transitions – Fabric Whoosh Swift
    "wh_swipe": ("sfx_wh_swipe.wav", "peak", 0.7),       # Selkor Studio – Prime Transitions – Airy Whoosh
    "wh_graphical": ("sfx_wh_graphical.wav", "peak", 0.6),  # DeanKR – Graphical Essence – Fast Whoosh
    "wh_elastic": ("sfx_wh_elastic.wav", "peak", 0.6),   # Adam Pietruszko – Whooshes – Fast Elastic
}

_cache = {}


def sample(name, semi):
    key = (name, semi)
    if key not in _cache:
        y, sr0 = librosa.load(FILM / "audio" / "artlist" / PALETTE[name][0], sr=None, mono=False)
        if y.ndim == 1:
            y = np.stack([y, y])
        # Tonhöhe per Umsampeln (wie ein Sampler: höher = kürzer)
        y = librosa.resample(y, orig_sr=sr0 * 2 ** (semi / 12), target_sr=SR, res_type="soxr_vhq")
        _cache[key] = y.astype(np.float32)
    return _cache[key]


def sync_point(y, anchor):
    m = np.abs(y).max(axis=0)
    win = int(0.01 * SR)
    env = np.convolve(m ** 2, np.ones(win) / win, mode="same") ** 0.5
    if anchor == "peak":
        return int(np.argmax(env))
    thr = env.max() * 10 ** (-24 / 20)
    return max(0, int(np.argmax(env > thr)) - int(0.002 * SR))


cfg = json.loads((FILM / "film.json").read_text())
dur = float(cfg["duration"])
out = np.zeros((2, int(round(dur * SR)) + SR), dtype=np.float32)
hits = json.loads((ROOT / "out" / FILM.name / "hits.json").read_text())
placed, silent = 0, []
for h in hits:
    names = [s for s in (h.get("sfx") or "").split("+") if s]
    if not names:
        silent.append(f"{h['beat']} {h['label']}")
        continue
    o = h.get("opts") or {}
    for s in names:
        if not s.startswith("al:"):
            raise SystemExit(f"Beat {h['beat']}: '{s}' ist kein Artlist-Klang (al:<name>)")
        name = s[3:]
        _, anchor, gain = PALETTE[name]
        y = sample(name, float(o.get("semi", 0)))
        lead = sync_point(y, o.get("anchor", anchor))
        pan = float(o.get("pan", 0))
        g = STEM * gain * float(o.get("gain", 1))
        lr = np.array([np.cos((pan + 1) * np.pi / 4), np.sin((pan + 1) * np.pi / 4)]) * np.sqrt(2)
        start = int(round(h["t"] * SR)) - lead
        a, b = max(0, start), min(out.shape[1], start + y.shape[1])
        if b > a:
            out[:, a:b] += y[:, a - start:b - start] * (g * lr)[:, None]
            placed += 1
out = out[:, :int(round(dur * SR))]
fo = int(0.3 * SR)
out[:, -fo:] *= np.linspace(1, 0, fo)
sf.write(FILM / "audio" / "sfx.wav", out.T, SR, subtype="FLOAT")
pk = 20 * np.log10(np.abs(out).max() + 1e-9)
print(f"{placed} Artlist-Klänge auf {len(hits) - len(silent)} Treffern -> audio/sfx.wav (Spitze {pk:.1f} dBFS)")
if silent:
    print("ohne Klang (Musik trägt):", "; ".join(silent))
