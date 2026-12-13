"""Erzeugt aus der Logo-Geometrie (1024er Raster, nachgezeichnet) SVG-Vorschauen und Android-VectorDrawables.

Alle Formen werden als absolute Pfade mit eingerechneter Transformation ausgegeben (keine Gruppen nötig).
"""
import math, sys

BLUE, PALE, MID, FOLD, OUTL, GREEN, WHITE = "#1C5BBC", "#DCE4F6", "#91B0DE", "#C4D4EE", "#C9D6EF", "#23933F", "#FFFFFF"
CARD_W, CARD_H, R = 233, 297, 13
PH_X, PH_Y, PH_W, PH_H = 20, 22, 193, 200
CARDS = [((102, 440), -18.6), ((228, 370), -5.3), ((400, 337), 12.5)]


class T:
    def __init__(self, tx=0, ty=0, deg=0, s=1.0, pre=None):
        self.tx, self.ty, self.a, self.s, self.pre = tx, ty, math.radians(deg), s, pre

    def __call__(self, x, y):
        c, sn = math.cos(self.a), math.sin(self.a)
        x, y = x * c - y * sn + self.tx, x * sn + y * c + self.ty
        return self.pre(x, y) if self.pre else (x, y)

    @property
    def scale(self):
        return self.s * (self.pre.scale if self.pre else 1)


class G:  # globale Abbildung 1024er Logo → Zielraster
    def __init__(self, s, ox, oy):
        self.s, self.ox, self.oy = s, ox, oy
        self.pre = None

    def __call__(self, x, y):
        return (x * self.s + self.ox, y * self.s + self.oy)

    @property
    def scale(self):
        return self.s


def f(v):
    return ("%.2f" % v).rstrip("0").rstrip(".")


def rrect(t, x, y, w, h, r, ccw=False):
    """Abgerundetes Rechteck als Pfad (im Uhrzeigersinn, oder gegenläufig für Löcher)."""
    pts = [  # (Punkt, Bogen danach zu Punkt)
        ((x + r, y), (x + w - r, y), (x + w, y + r)),
        ((x + w, y + r), (x + w, y + h - r), (x + w - r, y + h)),
        ((x + w - r, y + h), (x + r, y + h), (x, y + h - r)),
        ((x, y + h - r), (x, y + r), (x + r, y)),
    ]
    sr = f(r * t.scale)
    if not ccw:
        d = "M%s,%s " % tuple(map(f, t(*pts[0][0])))
        for start, lineto, arcto in pts:
            d += "L%s,%s A%s,%s 0 0 1 %s,%s " % (*map(f, t(*lineto)), sr, sr, *map(f, t(*arcto)))
        return d + "Z"
    # gegenläufig
    seq = []
    for start, lineto, arcto in reversed(pts):
        seq.append((arcto, lineto, start))
    d = "M%s,%s " % tuple(map(f, t(*seq[0][0])))
    for a0, line_end_rev, s0 in seq:
        d += "A%s,%s 0 0 0 %s,%s L%s,%s " % (sr, sr, *map(f, t(*line_end_rev)), *map(f, t(*s0)))
    return d + "Z"


def poly(t, pts, ccw=False):
    if ccw:
        pts = list(reversed(pts))
    return "M" + " L".join("%s,%s" % tuple(map(f, t(*p))) for p in pts) + " Z"


def circle(t, cx, cy, r, ccw=False):
    x, y = t(cx, cy)
    rr = r * t.scale
    sweep = 0 if ccw else 1
    return "M%s,%s A%s,%s 0 1 %d %s,%s A%s,%s 0 1 %d %s,%s Z" % (
        f(x - rr), f(y), f(rr), f(rr), sweep, f(x + rr), f(y), f(rr), f(rr), sweep, f(x - rr), f(y))


def mountain(t):
    return poly(t, [(PH_X + x, PH_Y + y) for x, y in [(0, 150), (72, 70), (124, 130), (160, 100), (193, 150), (193, 200), (0, 200)]])


def doc_path(g):
    t = T(pre=g)
    # Blatt mit abgeschrägter Ecke, Ecken r=16
    pts = "M%s,%s L%s,%s L%s,%s L%s,%s A%s,%s 0 0 1 %s,%s L%s,%s A%s,%s 0 0 1 %s,%s L%s,%s A%s,%s 0 0 1 %s,%s Z"
    r = f(16 * g.scale)
    P = lambda x, y: tuple(map(f, t(x, y)))
    return pts % (*P(528, 266), *P(770, 266), *P(876, 372), *P(876, 730), r, r, *P(860, 746), *P(528, 746), r, r,
                  *P(512, 730), *P(512, 282), r, r, *P(528, 266))


def fold_path(g):
    t = T(pre=g)
    P = lambda x, y: tuple(map(f, t(x, y)))
    r = f(26 * g.scale)
    return "M%s,%s L%s,%s A%s,%s 0 0 0 %s,%s L%s,%s Z" % (*P(770, 266), *P(770, 346), r, r, *P(796, 372), *P(876, 372))


def check_mark(g):
    t = T(pre=g)
    P = lambda x, y: tuple(map(f, t(x, y)))
    return "M%s,%s L%s,%s L%s,%s" % (*P(806, 698), *P(832, 724), *P(888, 668))


def full_color(g):
    """Liste (pathData, fill, stroke, strokeWidth) in Zeichenreihenfolge, ohne Hintergrund."""
    out = [(doc_path(g), WHITE, None, 0), (fold_path(g), FOLD, None, 0)]
    for i, ((x, y), deg) in enumerate(CARDS):
        t = T(x, y, deg, pre=g)
        out.append((rrect(t, 0, 0, CARD_W, CARD_H, R), WHITE, None, 0))
        out.append((poly(t, [(PH_X, PH_Y), (PH_X + PH_W, PH_Y), (PH_X + PH_W, PH_Y + PH_H), (PH_X, PH_Y + PH_H)]), PALE, None, 0))
        out.append((circle(t, PH_X + 140, PH_Y + 46, 22), MID, None, 0))
        out.append((mountain(t), MID, None, 0))
        if i > 0:
            out.append((rrect(t, 0, 0, CARD_W, CARD_H, R), None, OUTL, 7 * g.scale))
    out.append((circle(T(pre=g), 848, 699, 86), GREEN, None, 0))
    out.append((check_mark(g), None, WHITE, 18 * g.scale))
    return out


def mono(g):
    """Einfarbige Fassung für Themen-Symbole: Blatt mit Ausschnitten, vordere Fotokarte, Haken-Kreis."""
    gap = 9
    tf = T(*CARDS[2][0], CARDS[2][1], pre=g)
    # Blatt, ausgespart um Fotokarte und Haken-Kreis (gegenläufige Teilpfade = Löcher, nonzero)
    doc = doc_path(g) + " " + rrect(T(*CARDS[2][0], CARDS[2][1], pre=g), -gap, -gap, CARD_W + 2 * gap, CARD_H + 2 * gap, R + gap, ccw=True) \
        + " " + circle(T(pre=g), 848, 699, 86 + gap, ccw=True)
    # Falz als Loch
    fold = fold_path(g)
    card = rrect(tf, 0, 0, CARD_W, CARD_H, R) + " " + poly(tf, [(PH_X, PH_Y), (PH_X + PH_W, PH_Y), (PH_X + PH_W, PH_Y + PH_H), (PH_X, PH_Y + PH_H)], ccw=True)
    inner = mountain(tf) + " " + circle(tf, PH_X + 140, PH_Y + 46, 22)
    chk = circle(T(pre=g), 848, 699, 86)
    return [(doc, WHITE, None, 0, "evenOdd_no"), (fold, None, None, 0, "hole"), (card, WHITE, None, 0, ""), (inner, WHITE, None, 0, ""),
            (chk, WHITE, None, 0, ""), (check_mark(g), None, "CUT", 18 * g.scale, "")]


def svg(items, size, bg=None, view=1024):
    body = []
    if bg:
        body.append('<rect width="%s" height="%s" fill="%s"/>' % (view, view, bg))
    for it in items:
        d, fill, stroke, sw = it[:4]
        if stroke:
            body.append('<path d="%s" fill="none" stroke="%s" stroke-width="%s" stroke-linecap="square"/>' % (d, stroke, f(sw)))
        else:
            body.append('<path d="%s" fill="%s"/>' % (d, fill))
    return '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 %s %s" width="%s" height="%s">%s</svg>' % (view, view, size, size, "".join(body))


def vector(items, comment):
    lines = ['<?xml version="1.0" encoding="utf-8"?>', '<!-- %s -->' % comment,
             '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
             '    android:width="108dp" android:height="108dp"',
             '    android:viewportWidth="108" android:viewportHeight="108">']
    for it in items:
        d, fill, stroke, sw = it[:4]
        hexa = lambda c: "#FF" + c[1:]
        if stroke:
            lines.append('    <path android:strokeColor="%s" android:strokeWidth="%s" android:strokeLineCap="square" android:pathData="%s" />' % (hexa(stroke), f(sw), d))
        else:
            lines.append('    <path android:fillColor="%s" android:pathData="%s" />' % (hexa(fill), d))
    lines.append('</vector>')
    return "\n".join(lines) + "\n"


if __name__ == "__main__":
    out = sys.argv[1]
    # Vollbild-Logo 1024 (wie Vorlage)
    g1 = G(1, 0, 0)
    open(out + "/logo_full.svg", "w").write(svg(full_color(g1), 1024, BLUE))
    open(out + "/logo_transparent.svg", "w").write(svg(full_color(g1), 1024, None))
    # Adaptive Icon: Motiv in die 66-dp-Schutzzone (Radius 33 dp um die Mitte) einpassen
    cx, cy, reach = 518, 525, 445
    s = 33.0 / reach
    g108 = G(s, 54 - cx * s, 54 - cy * s)
    open(out + "/ic_launcher_foreground.xml", "w").write(vector(full_color(g108), "Logo (Fotos → Blatt mit Haken), aus docs/marketing/brand/logo.svg erzeugt; liegt in der 66-dp-Schutzzone"))
    gp = G(s * 1024 / 108, (54 - cx * s) * 1024 / 108, (54 - cy * s) * 1024 / 108)
    open(out + "/adaptive_preview.svg", "w").write(svg(full_color(gp), 1024, BLUE))
    print("scale", s)


def stroke_polygon(t, pts, w):
    """Umriss einer dicken Linie (eckige Enden, Gehrung) als geschlossenes Polygon im 1024er Raster."""
    h = w / 2
    def unit(a, b):
        dx, dy = b[0] - a[0], b[1] - a[1]; L = math.hypot(dx, dy); return dx / L, dy / L
    def inter(p, d, q, e):
        den = d[0] * e[1] - d[1] * e[0]
        s = ((q[0] - p[0]) * e[1] - (q[1] - p[1]) * e[0]) / den
        return (p[0] + s * d[0], p[1] + s * d[1])
    left, right = [], []
    segs = [(pts[i], pts[i + 1], unit(pts[i], pts[i + 1])) for i in range(len(pts) - 1)]
    for side, acc in ((1, left), (-1, right)):
        a, b, d = segs[0]
        n = (-d[1] * side, d[0] * side)
        acc.append((a[0] - d[0] * h + n[0] * h, a[1] - d[1] * h + n[1] * h))
        for i in range(len(segs) - 1):
            a1, b1, d1 = segs[i]; a2, b2, d2 = segs[i + 1]
            n1 = (-d1[1] * side, d1[0] * side); n2 = (-d2[1] * side, d2[0] * side)
            p = (a1[0] + n1[0] * h, a1[1] + n1[1] * h); q = (a2[0] + n2[0] * h, a2[1] + n2[1] * h)
            acc.append(inter(p, d1, q, d2))
        a, b, d = segs[-1]
        n = (-d[1] * side, d[0] * side)
        acc.append((b[0] + d[0] * h + n[0] * h, b[1] + d[1] * h + n[1] * h))
    return left + list(reversed(right))


def mono_groups(g):
    """Einfarbige Fassung (Themen-Symbol, Android 13+): Blatt, vordere Fotokarte und Haken-Kreis,
    durch schmale Lücken getrennt. Rückgabe: Liste von (clipPathOderNone, [(pathData, fill)])."""
    gap = 10
    tf = T(*CARDS[2][0], CARDS[2][1], pre=g)
    tg = T(pre=g)
    canvas = "M-20,-20 L1044,-20 L1044,1044 L-20,1044 Z" if g.scale == 1 else None
    big = poly(tg, [(-20, -20), (1044, -20), (1044, 1044), (-20, 1044)])
    clip_doc = big + " " + rrect(tf, -gap, -gap, CARD_W + 2 * gap, CARD_H + 2 * gap, R + gap, ccw=True) \
        + " " + circle(tg, 848, 699, 86 + gap, ccw=True)
    fold_gap = poly(tg, [(770 - gap, 266 - gap), (770 - gap, 372 + gap), (876 + gap, 372 + gap)], ccw=True)
    doc = [(doc_path(g), WHITE)]
    fold = [(poly(tg, [(770 + gap * 0.0, 266 + gap * 1.4), (770, 372), (876 - gap * 1.4, 372)]), WHITE)]
    card = [(rrect(tf, 0, 0, CARD_W, CARD_H, R) + " " + poly(tf, [(PH_X, PH_Y), (PH_X + PH_W, PH_Y), (PH_X + PH_W, PH_Y + PH_H), (PH_X, PH_Y + PH_H)], ccw=True), WHITE),
            (mountain(tf), WHITE), (circle(tf, PH_X + 140, PH_Y + 46, 22), WHITE)]
    chk_poly = stroke_polygon(tg, [(806, 698), (832, 724), (888, 668)], 18)
    area = sum(a[0] * b[1] - b[0] * a[1] for a, b in zip(chk_poly, chk_poly[1:] + chk_poly[:1]))
    if area > 0:  # im Bildschirmraster (y nach unten) positiv = im Uhrzeigersinn → für ein Loch umdrehen
        chk_poly = list(reversed(chk_poly))
    check = [(circle(tg, 848, 699, 86) + " " + poly(tg, chk_poly), WHITE)]
    return [(clip_doc, doc), (None, card), (None, check)]


def svg_groups(groups, size, bg=None, view=1024):
    body, defs = [], []
    if bg:
        body.append('<rect width="%s" height="%s" fill="%s"/>' % (view, view, bg))
    for i, (clip, paths) in enumerate(groups):
        attr = ""
        if clip:
            defs.append('<clipPath id="c%d"><path d="%s"/></clipPath>' % (i, clip)); attr = ' clip-path="url(#c%d)"' % i
        body.append('<g%s>' % attr + "".join('<path d="%s" fill="%s"/>' % (d, fl) for d, fl in paths) + '</g>')
    return '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 %s %s" width="%s" height="%s"><defs>%s</defs>%s</svg>' % (view, view, size, size, "".join(defs), "".join(body))


def vector_groups(groups, comment):
    lines = ['<?xml version="1.0" encoding="utf-8"?>', '<!-- %s -->' % comment,
             '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
             '    android:width="108dp" android:height="108dp"',
             '    android:viewportWidth="108" android:viewportHeight="108">']
    for clip, paths in groups:
        lines.append('    <group>')
        if clip:
            lines.append('        <clip-path android:pathData="%s" />' % clip)
        for d, fl in paths:
            lines.append('        <path android:fillColor="#FF%s" android:pathData="%s" />' % (fl[1:], d))
        lines.append('    </group>')
    lines.append('</vector>')
    return "\n".join(lines) + "\n"


def main_mono(out):
    cx, cy, reach = 518, 525, 445
    s = 33.0 / reach
    g108 = G(s, 54 - cx * s, 54 - cy * s)
    open(out + "/ic_launcher_monochrome.xml", "w").write(vector_groups(mono_groups(g108), "Einfarbige Fassung des Logos für Themen-Symbole (Android 13+)"))
    open(out + "/mono_preview.svg", "w").write(svg_groups(mono_groups(G(1, 0, 0)), 1024, "#3B4A5E"))
