# /// script
# requires-python = ">=3.10"
# dependencies = ["librosa>=0.10", "numpy", "scipy", "soundfile"]
# ///
"""Musikschnitt für das Store-Marketing-Video (promo-store): fertiger Artlist-Song, kein generierter Ton.

    MOTION_REEL_SKILL=<skill> uv run promo-store/audio/edit.py       (aus marketing/)

Quelle: audio/artlist/fresh_start.wav = „Fresh Start“ von epshy (Artlist, 125 BPM), unter der Lizenz des
Artlist-Kontos geladen. Die Rohdateien liegen NICHT im Repository (öffentliches Repo, Lizenz), siehe README.

Schnitt (alles auf dem gemessenen Raster des Songs; Takt n = Song-Takt ab 0,375 s):
  Film-Beat 0–8   = Takte 18–19, Aufbau vor dem ersten Drop (Problem: Fotos zu groß fürs Portal)
  Film-Beat 8     = erster Drop des Songs, Takt 20 (Marke und Handy)
  Film-Beat 8–40  = Takte 20–27, Bedienung in der App
  Film-Beat 40–44 = Takt 28, der Song nimmt den Bass heraus (Atempause: „zu groß“, ehrliche Grenze)
  Film-Beat 44–68 = Takte 29–34, zweiter Teil des Drops (Aufteilen, Anwendungsfälle, Vorteile)
  Film-Beat 68    = harter Schnitt auf den Schlussakzent des Songs, dessen Ausklang trägt die Endkarte.
Schreibt audio/music.wav (48 kHz Stereo, Spitze −3 dBFS; mix.mjs mastert später) und beats.json.
"""

import json
import os
import sys
from pathlib import Path

import librosa
import numpy as np
import soundfile as sf

SKILL = os.environ.get("MOTION_REEL_SKILL")
if not SKILL:
    sys.exit("MOTION_REEL_SKILL=<pfad zum motion-reel-skill> setzen")
sys.path.insert(0, str(Path(SKILL) / "scripts"))
from dsp import measure_beats  # noqa: E402

FILM = Path(__file__).resolve().parent.parent
SRC = FILM / "audio" / "artlist" / "fresh_start.wav"
SR = 48000
DROP_NEAR = 38.80      # Sekunden: erster Drop (Takt 20), aus der Taktanalyse
STAB_NEAR = 151.58     # Sekunden: Schlussakzent des Songs (letzter Schlag vor dem Ausklang)
BEATS_TO_DROP = 8      # Film-Beat des Drops
END_BEAT = 68          # Film-Beat des Schlussakzents (Endkarte)
TAIL_BEATS = 6         # Ausklang nach dem Schlussakzent
XF = 0.012             # Überblendung am Schnitt (s)
PRE = 0.004            # Schnitt endet so viel vor dem Raster-Schlag (Transiente bleibt ganz)

y, sr0 = librosa.load(SRC, sr=None, mono=False)
y = librosa.resample(y, orig_sr=sr0, target_sr=SR, res_type="soxr_vhq") if sr0 != SR else y
mono = y.mean(axis=0)

full = measure_beats(mono, SR, 125)
p, off = full["period"], full["offset"]
k = lambda t: int(round((t - off) / p))          # noqa: E731  Schlagnummer im Song
T = lambda i: off + i * p                         # noqa: E731  Zeit eines Song-Schlags
k_drop, k_stab = k(DROP_NEAR), k(STAB_NEAR)
k0 = k_drop - BEATS_TO_DROP
print(f"Song: {full['bpm']} BPM, Raster-Rest {full['fit_residual_ms']} ms, {full['fit_inliers']} Schläge")
print(f"Film-Beat 0 = Song {T(k0):.3f} s, Drop = {T(k_drop):.3f} s, Schlussakzent = {T(k_stab):.3f} s (Schlag {k_stab})")

dur = (END_BEAT + TAIL_BEATS) * p
n = int(round(dur * SR))
out = np.zeros((2, n), dtype=np.float32)

# Teil A: Aufbau + Drop bis kurz vor Film-Beat END_BEAT
a0 = int(round(T(k0) * SR))
cut = int(round((END_BEAT * p - PRE) * SR))
xf = int(round(XF * SR))
out[:, :cut] = y[:, a0:a0 + cut]
# Teil B: ab dem Schlussakzent, so gelegt, dass dessen Rasterschlag genau auf Film-Beat END_BEAT fällt
b_shift = int(round(T(k_stab) * SR)) - int(round(END_BEAT * p * SR))   # Film-Sample i -> Song-Sample i + b_shift
seg_b = y[:, cut - xf + b_shift: n + b_shift]
fade = np.sin(np.linspace(0, np.pi / 2, xf)) ** 2
out[:, cut - xf:cut] *= (1 - fade)
out[:, cut - xf:cut] += seg_b[:, :xf] * fade
rest = seg_b[:, xf:]
out[:, cut:cut + rest.shape[1]] = rest
# Ein- und Ausblenden
fi, fo = int(0.004 * SR), int(0.4 * SR)
out[:, :fi] *= np.linspace(0, 1, fi)
out[:, -fo:] *= np.linspace(1, 0, fo) ** 2
out *= 10 ** (-3 / 20) / (np.abs(out).max() + 1e-9)
sf.write(FILM / "audio" / "music.wav", out.T, SR, subtype="PCM_24")

# Raster im Schnitt nachmessen (Teil A), nicht annehmen
chk = measure_beats(out.mean(axis=0)[:cut], SR, 125)
print(f"Nachgemessen im Schnitt: {chk['bpm']} BPM, Offset {chk['offset'] * 1000:.1f} ms, Rest {chk['fit_residual_ms']} ms")

beats = [round(i * p, 5) for i in range(int(dur / p) + 1)]
rms = librosa.feature.rms(y=out.mean(axis=0), hop_length=512)[0]
rt = librosa.times_like(rms, sr=SR, hop_length=512)
bar_energy = [round(float(rms[(rt >= b) & (rt < b + 4 * p)].mean()), 4) for b in beats[::4] if b + 4 * p <= dur + 1e-6]
grid = {
    "bpm": full["bpm"], "period": p, "offset": 0.0, "beats": beats,
    "downbeats": beats[::4], "detected": chk["detected"],
    "fit_inliers": chk["fit_inliers"], "fit_residual_ms": chk["fit_residual_ms"],
    "sections": [{"name": "aufbau", "beat": 0}, {"name": "drop", "beat": BEATS_TO_DROP}, {"name": "atempause", "beat": 40},
                 {"name": "drop2", "beat": 44}, {"name": "ende", "beat": END_BEAT}],
    "bar_energy": bar_energy, "duration": round(dur, 5),
    "source": (f"Artlist: epshy – Fresh Start (125 BPM). Song {T(k0):.3f}–{END_BEAT * p + T(k0):.3f} s, "
               f"Schnitt auf den Schlussakzent bei {T(k_stab):.3f} s (edit.py). Raster über den ganzen Song gemessen."),
}
(FILM / "beats.json").write_text(json.dumps(grid, indent=1))
cfg_path = FILM / "film.json"
cfg = json.loads(cfg_path.read_text())
cfg["duration"] = round(dur, 3)
cfg_path.write_text(json.dumps(cfg, indent=1, ensure_ascii=False) + "\n")
print(f"music.wav {dur:.3f} s, beats.json, film.json duration {cfg['duration']}")
