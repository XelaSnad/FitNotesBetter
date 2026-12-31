"""Writes every animal and habitat as an Android vector drawable, and the Kotlin table that names them.

Run from this folder: python3 export.py
"""
import math
import re
import xml.etree.ElementTree as ET
from pathlib import Path

import first_set, dogs_cats_bears, hoofed, small_mammals, birds, sea
from habitats import H, habitat

APP = Path(__file__).resolve().parents[2] / 'app/src/main'
FLOAT = {'reef', 'icewater', 'ocean'}
NO_SHADOW = {'Toucan', 'Parrot', 'Umbrella cockatoo', 'Sloth', 'Chameleon'}

animals = [(n, f, h) for n, _, f, h in first_set.A]
for m, k in ((dogs_cats_bears, 'B1'), (hoofed, 'B2'), (small_mammals, 'B3'), (birds, 'B4'), (sea, 'B5')):
    animals += getattr(m, k)


def slug(n): return re.sub(r'[^a-z0-9]+', '_', n.lower()).strip('_')


def num(v): return f'{float(v):.2f}'.rstrip('0').rstrip('.') or '0'


def colour(c):
    c = c.lstrip('#')
    if len(c) == 3: c = ''.join(x * 2 for x in c)
    return '#' + ((c[6:] + c[:6]) if len(c) == 8 else c).upper()


def ellipse(cx, cy, rx, ry):
    k = 0.5523
    x, y = rx * k, ry * k
    return (f'M{cx-rx} {cy} C{cx-rx} {cy-y} {cx-x} {cy-ry} {cx} {cy-ry} C{cx+x} {cy-ry} {cx+rx} {cy-y} {cx+rx} {cy} '
            f'C{cx+rx} {cy+y} {cx+x} {cy+ry} {cx} {cy+ry} C{cx-x} {cy+ry} {cx-rx} {cy+y} {cx-rx} {cy}Z')


def rect(x, y, w, h, r):
    if not r: return f'M{x} {y} H{x+w} V{y+h} H{x}Z'
    return (f'M{x+r} {y} H{x+w-r} Q{x+w} {y} {x+w} {y+r} V{y+h-r} Q{x+w} {y+h} {x+w-r} {y+h} H{x+r} Q{x} {y+h} {x} {y+h-r} V{y+r} Q{x} {y} {x+r} {y}Z')


# Transforms are (a, b, c, d, e, f) as in SVG's matrix().
def times(m, n):
    a, b, c, d, e, f = m
    p, q, r, s, t, u = n
    return (a*p + c*q, b*p + d*q, a*r + c*s, b*r + d*s, a*t + c*u + e, b*t + d*u + f)


def parse(t):
    m = (1, 0, 0, 1, 0, 0)
    for name, args in re.findall(r'(\w+)\(([^)]*)\)', t or ''):
        a = [float(x) for x in re.split(r'[ ,]+', args.strip())]
        if name == 'translate': n = (1, 0, 0, 1, a[0], a[1])
        elif name == 'scale': n = (a[0], 0, 0, a[0], 0, 0)
        elif name == 'matrix': n = tuple(a)
        elif name == 'rotate':
            c, s = math.cos(math.radians(a[0])), math.sin(math.radians(a[0]))
            n = (c, s, -s, c, 0, 0)
            if len(a) == 3: n = times(times((1, 0, 0, 1, a[1], a[2]), n), (1, 0, 0, 1, -a[1], -a[2]))
        else: raise ValueError(name)
        m = times(m, n)
    return m


ARGS = {'M': 2, 'L': 2, 'H': 1, 'V': 1, 'C': 6, 'Q': 4, 'T': 2, 'A': 7, 'Z': 0}


def bake(d, m):
    """The path with the transform applied, in absolute commands."""
    tokens = re.findall(r'[A-Za-z]|-?\d*\.?\d+(?:e-?\d+)?', d)
    out, i, cmd, x, y, sx, sy = [], 0, None, 0., 0., 0., 0.
    scale = math.sqrt(abs(m[0]*m[3] - m[1]*m[2]))
    at = lambda px, py: f'{num(m[0]*px + m[2]*py + m[4])},{num(m[1]*px + m[3]*py + m[5])}'
    while i < len(tokens):
        if tokens[i].isalpha():
            cmd = tokens[i]; i += 1
        elif cmd in 'Mm': cmd = 'L' if cmd == 'M' else 'l'
        up, rel = cmd.upper(), cmd.islower()
        v = [float(t) for t in tokens[i:i + ARGS[up]]]; i += ARGS[up]
        ox, oy = (x, y) if rel else (0, 0)
        if up == 'Z':
            out.append('Z'); x, y = sx, sy
            continue
        if up == 'H': x += v[0] if rel else v[0] - x; out.append('L' + at(x, y))
        elif up == 'V': y += v[0] if rel else v[0] - y; out.append('L' + at(x, y))
        elif up == 'A':
            assert abs(m[1]) + abs(m[2]) < 1e-9 and m[0] == m[3] and v[0] == v[1]
            x, y = v[5] + ox, v[6] + oy
            out.append(f'A{num(v[0]*scale)},{num(v[1]*scale)} 0 {num(v[3])},{num(v[4])} {at(x, y)}')
        else:
            pts = [(v[j] + ox, v[j+1] + oy) for j in range(0, len(v), 2)]
            if up == 'T': pts, up = [(2*x - qx, 2*y - qy), *pts], 'Q'  # smooth curve: mirror the last control point
            if up == 'Q': qx, qy = pts[0]
            x, y = pts[-1]
            if up == 'M': sx, sy = x, y
            out.append(up + ' '.join(at(*p) for p in pts))
    return ''.join(out)


def vector(svg, w, h, dx=0, dy=0):
    """Every transform is baked into the paths. Compose's vector parser closes a clip as soon as any group inside it
    closes, so the only groups written are clips, and they never contain another group. A clip inside a clip lists both paths."""
    root = ET.fromstring(f'<svg>{svg}</svg>')
    clips = {c.get('id'): c[0].get('d') for c in root.iter('clipPath')}
    grads = {g.get('id'): [s.get('stop-color') for s in g] for g in root.iter('linearGradient')}
    out, open_clips = [], []

    def use(stack):
        if stack == open_clips: return
        if open_clips: out.append('</group>')
        if stack: out.append('<group>' + ''.join(f'<clip-path android:pathData="{d}" />' for d in stack))
        open_clips[:] = stack

    def walk(e, m, stack=()):
        if e.tag in ('clipPath', 'linearGradient'): return
        m = times(m, parse(e.get('transform')))
        if e.tag in ('svg', 'g'):
            clip = re.match(r'url\(#(.*)\)', e.get('clip-path') or '')
            if clip: stack = (*stack, bake(clips[clip[1]], m))
            for c in e: walk(c, m, stack)
            return
        g = lambda k: float(e.get(k, 0))
        if e.tag == 'path': d = e.get('d')
        elif e.tag == 'ellipse': d = ellipse(g('cx'), g('cy'), g('rx'), g('ry'))
        elif e.tag == 'rect': d = rect(g('x'), g('y'), g('width'), g('height'), g('rx'))
        else: raise ValueError(e.tag)
        fill, stroke = e.get('fill'), e.get('stroke')
        if fill == 'none' and not stroke: return
        use(list(stack))
        attr = f'android:pathData="{bake(d, m)}"'
        if stroke:
            width = g('stroke-width') * math.sqrt(abs(m[0]*m[3] - m[1]*m[2]))
            attr += f' android:strokeColor="{colour(stroke)}" android:strokeWidth="{num(width)}" android:strokeLineCap="round" android:strokeLineJoin="round"'
        if fill.startswith('url'):
            a, b = grads[fill[5:-1]]
            out.append(f'<path {attr}><aapt:attr name="android:fillColor"><gradient android:type="linear" android:startX="0" android:startY="0" android:endX="0" android:endY="{h}" android:startColor="{colour(a)}" android:endColor="{colour(b)}" /></aapt:attr></path>')
        else:
            out.append(f'<path {attr}' + (f' android:fillColor="{colour(fill)}"' if fill != 'none' else '') + ' />')

    walk(root, (1, 0, 0, 1, dx, dy))
    use([])
    body = '\n'.join(out)
    return f'''<?xml version="1.0" encoding="utf-8"?>
<!-- Generated by tools/animal-art/export.py. Edit the drawing there. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="{w}dp" android:height="{h}dp" android:viewportWidth="{w}" android:viewportHeight="{h}">
{body}
</vector>
'''


if __name__ == '__main__':
    res = APP / 'res/drawable'
    for old in [*res.glob('animal_*.xml'), *res.glob('habitat_*.xml')]: old.unlink()
    for n, f, h in animals: (res / f'animal_{slug(n)}.xml').write_text(vector(f(), 300, 270, 30, 30))
    for h in H: (res / f'habitat_{h}.xml').write_text(vector(habitat(h), 360, 260))
    rows = ''.join(f'    "{n.lower()}" to AnimalArt(R.drawable.animal_{slug(n)}, R.drawable.habitat_{h}' + (', shadow = false' if h in FLOAT or n in NO_SHADOW else '') + '),\n' for n, f, h in animals)
    (APP / 'kotlin/com/fitnotesbetter/app/ui/AnimalArt.kt').write_text(f'''package com.fitnotesbetter.app.ui

import androidx.annotation.DrawableRes
import com.fitnotesbetter.app.R

/** The drawing of one animal and the habitat it stands in. All art is original vector drawing. */
data class AnimalArt(@DrawableRes val figure: Int, @DrawableRes val habitat: Int, val shadow: Boolean = true)

/** The art for an animal by its name in the core animal list, or null if it has none. */
fun animalArtFor(name: String): AnimalArt? = animalArt[name.trim().lowercase()]

// Generated by tools/animal-art/export.py.
private val animalArt: Map<String, AnimalArt> = mapOf(
{rows})
''')
    print(len(animals), 'animals,', len(H), 'habitats')
