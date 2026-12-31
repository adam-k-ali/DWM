"""Time rotor crown: stacked dodecagon tiers with Gallifreyan roundels, studded rims, fluted underside.

Block-origin space (px, y up): bottom centre of the crown block, 64 px (four blocks) tall.
The neck, dish and cap are fixed; ring_bottom, ring_middle and ring_top each turn about the vertical axis.
Each dodecagon is six rectangles at 30 degree steps (regular 12-gon from facets of width 2a*tan(15)).
Run from dwm/: python3 tools/toyota_redesign/gen_rotor_crown.py
"""
import json
import math
import random
from pathlib import Path
from PIL import Image

ASSETS = Path("src/client/resources/assets/dwm")
ATLAS = 256

BRONZE = (150, 130, 108)
BRONZE_L = (178, 158, 132)
BRONZE_D = (96, 82, 68)
DARK = (46, 38, 32)
STUD = (255, 220, 150)
CAP = (132, 114, 96)

img = Image.new("RGBA", (ATLAS, ATLAS), (0, 0, 0, 0))
px = img.load()
alloc = {}
cur = {"x": 0, "y": 0, "row": 0}


def fill(x, y, w, h, c):
    for i in range(x, x + w):
        for j in range(y, y + h):
            px[i, j] = c + (255,)


def place(key, w, h, d):
    if key in alloc:
        return alloc[key], False
    fw, fh = 2 * (w + d), d + h
    if cur["x"] + fw > ATLAS:
        cur["x"] = 0
        cur["y"] += cur["row"]
        cur["row"] = 0
    pos = (cur["x"], cur["y"])
    assert pos[1] + fh <= ATLAS, key
    cur["x"] += fw
    cur["row"] = max(cur["row"], fh)
    alloc[key] = pos
    return pos, True


def faces(u, v, w, h, d):
    return {
        "top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d),
        "left": (u, v + d, d, h), "front": (u + d, v + d, w, h),
        "right": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h),
    }


def glyph(x, y, w, h, seed):
    """A small Gallifreyan-style roundel: ring, inner ring, notches and dots."""
    rnd = random.Random(seed)
    fill(x, y, w, h, BRONZE_D)
    cx, cy = x + w / 2 - 0.5, y + h / 2 - 0.5
    r = min(w, h) / 2 - 0.5
    for i in range(x, x + w):
        for j in range(y, y + h):
            dd = math.hypot(i - cx, j - cy)
            if abs(dd - r) < 0.7 or abs(dd - r * 0.55) < 0.6:
                px[i, j] = DARK + (255,)
    for _ in range(max(3, int(r))):
        a = rnd.random() * math.tau
        rr = r * rnd.choice((0.55, 0.78, 1.0))
        i, j = int(round(cx + math.cos(a) * rr)), int(round(cy + math.sin(a) * rr))
        if x <= i < x + w and y <= j < y + h:
            px[i, j] = BRONZE_L + (255,)
            if x <= i + 1 < x + w:
                px[i + 1, j] = DARK + (255,)


def cube(origin, size, key, base, painter=None, emissive=False):
    w, h, d = size
    pos, fresh = place(key, int(w), int(h), int(d))
    if fresh:
        fr = faces(pos[0], pos[1], int(w), int(h), int(d))
        for f in fr.values():
            fill(*f, base)
        if painter:
            painter(fr)
    c = {"uv": list(pos), "origin": list(origin), "size": list(size)}
    if emissive:
        c["emissive"] = True
    return c


OFFSET = 0


def tier(parts_cubes, key, length, w, y0, h, roundel=False, seed=0):
    """One dodecagon tier: six rectangles (one per yaw step), `length` across flats, `w` facet width."""
    for k in range(6):
        def painter(fr, k=k):
            for side in ("left", "right"):
                x, y, fw, fh = fr[side]
                if roundel:
                    glyph(x, y, fw, fh, seed * 31 + k + (0 if side == "left" else 7))
                else:
                    fill(x, y, fw, fh, CAP)
            x, y, fw, fh = fr["top"]
            fill(x, y, fw, fh, BRONZE_L)
            x, y, fw, fh = fr["bottom"]
            fill(x, y, fw, fh, BRONZE_D)
            for name in ("front", "back"):
                x, y, fw, fh = fr[name]
                fill(x, y, fw, fh, BRONZE)
        parts_cubes[k].append(cube((-length / 2, y0 + OFFSET + k * 0.01, -w / 2), (length, h, w),
                                   f"tier_{key}", BRONZE, painter))


def studs(parts_cubes, a, y_top):
    for k in range(6):
        for sign in (1, -1):
            parts_cubes[k].append(cube((sign * (a - 2.5) - 1, y_top + OFFSET, -1), (2, 1, 2), "stud", STUD, emissive=True))


def flutes(parts_cubes, a0, y0, h):
    for k in range(6):
        for sign in (1, -1):
            x = a0 if sign > 0 else -a0 - 4
            parts_cubes[k].append(cube((x, y0 + OFFSET, -1.5), (4, h, 3), "flute", BRONZE_D))


def yaw_steps(cubes):
    """The six 30 degree steps r0..r5 that make dodecagons of `cubes` (one list per step)."""
    parts = []
    for k in range(6):
        p = {"name": f"r{k}", "pivot": [0.0, 0.0, 0.0], "cubes": cubes[k]}
        if k:
            p["rotation"] = [0.0, 30.0 * k, 0.0]
        parts.append(p)
    return parts


def main():
    pc, bottom, middle, top = ([[] for _ in range(6)] for _ in range(4))
    # OFFSET is 0 here: the model is authored bottom-up, 64 px (four blocks) tall.
    # neck down to the console rotor: stepped steel column
    tier(pc, "neck_base", 20, 6, 0, 2)
    tier(pc, "neck", 16, 4, 2, 6)
    tier(pc, "neck_ring", 22, 6, 8, 2)
    tier(pc, "collar", 14, 4, 10, 3)
    # fluted dish widening upwards, ribs hanging under the first tier
    tier(pc, "dish1", 18, 5, 13, 2)
    tier(pc, "dish2", 28, 8, 15, 2)
    tier(pc, "dish3", 40, 11, 17, 2)
    tier(pc, "dish4", 48, 13, 19, 2)
    flutes(pc, 10, 13, 8)
    # three roundel rings, each wider than the one below, studded rims
    tier(bottom, "a", 52, 14, 21, 10, roundel=True, seed=1)
    tier(bottom, "a_rim", 56, 15, 31, 2)
    studs(bottom, 28, 33)
    tier(middle, "b", 68, 18, 33, 10, roundel=True, seed=2)
    tier(middle, "b_rim", 72, 19, 43, 2)
    studs(middle, 36, 45)
    tier(top, "c", 84, 22, 45, 10, roundel=True, seed=3)
    tier(top, "c_rim", 88, 24, 55, 2)
    studs(top, 44, 57)
    tier(pc, "cap", 68, 18, 57, 7)
    parts = yaw_steps(pc)
    # A positive turn about y is anticlockwise seen from above.
    bindings = []
    for name, cubes, turn in (("ring_bottom", bottom, "-rotor_spin * deg"),
                              ("ring_middle", middle, "rotor_spin * deg"),
                              ("ring_top", top, "-rotor_spin * deg")):
        parts.append({"name": name, "pivot": [0.0, 0.0, 0.0], "children": yaw_steps(cubes)})
        bindings.append({"part": name, "channel": "rot_y", "value": turn})
    model = {
        "credit": "Time rotor crown: generated by gen_rotor_crown.py",
        "texture_width": ATLAS, "texture_height": ATLAS,
        "texture": "dwm:textures/entity/time_rotor_crown.png",
        "parts": parts,
        "animation": {"bindings": bindings},
    }
    (ASSETS / "models/entity/time_rotor_crown.json").write_text(json.dumps(model, indent=1) + "\n")
    img.save(ASSETS / "textures/entity/time_rotor_crown.png")


main()
