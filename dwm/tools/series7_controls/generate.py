#!/usr/bin/env python3
"""Generates the Series 7 console control models and texture atlas. See README.md."""
import json
import math
import random
import sys
from pathlib import Path

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
ASSETS = HERE.parent.parent / "src" / "client" / "resources" / "assets" / "dwm"
MODEL_DIR = ASSETS / "models" / "entity" / "series_7_controls"
TEXTURE = ASSETS / "textures" / "entity" / "series_7_controls.png"
TEXTURE_ID = "dwm:textures/entity/series_7_controls.png"

TEXELS = 2          # texels per model pixel
ATLAS_W, ATLAS_H = 128, 128   # texels; the model declares 64 x 64
SWATCH_SCALE = 64.0  # uv_scale of flat-colour cubes: the whole unfolded cube lands inside one swatch

NAMED = {
    "silver": "#b8bfc7", "silver_d": "#9aa2ac", "chrome": "#d6dbe1", "gun": "#5a6573", "black": "#171c23",
    "rubber": "#1c1f22", "brass": "#c9a24a", "brass_l": "#e6c36a", "brass_d": "#8f6f26", "cream": "#e8e0cc",
    "orange_red": "#e5532d", "red_grip": "#b3261e", "maroon": "#6e1f2a", "blue_lit": "#5aa0ff", "glow": "#ffd9a0",
    "green": "#3ccf7a", "white": "#f2f4f8", "tray": "#14181d", "red": "#d8392f", "orange": "#f2913a",
    "yellow": "#e8c63a", "panel_alt": "#6a7688", "blue_glass": "#6a86e0", "glass_clear": "#cfe0f0", "bone": "#d8d2c0", "blue": "#3b6fe0", "blue_sleeve": "#2f56b8",
}
CUBES = json.load(open(HERE / "cubes.json"))


def hex_rgb(h):
    h = h.lstrip("#")
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))


# Control meshes are drawn at this fraction of the design board's sizes (about each control's mount): at full
# size the levers, dial and grids looked far too big against the 26 px deck. Panes, navigation dish and monitor
# keep board size. Keep Series7ConsoleControls.CONTROL_SCALE in step.
CONTROL_SCALE = 0.45
S = CONTROL_SCALE


class Atlas:
    """Swatches in the top rows, textured regions packed below with shelf packing."""

    def __init__(self):
        self.img = Image.new("RGBA", (ATLAS_W, ATLAS_H), (0, 0, 0, 0))
        self.swatches = {}
        self.regions = []
        self.shelf_y = 0
        self.shelf_x = 0
        self.shelf_h = 0
        self.swatch_rows = 0

    def swatch(self, colour):
        rgb = hex_rgb(NAMED.get(colour, colour))
        if rgb in self.swatches:
            return self.swatches[rgb]
        n = len(self.swatches)
        col, row = n % 32, n // 32
        tx, ty = col * 2, row * 2
        for dx in range(2):
            for dy in range(2):
                self.img.putpixel((tx + dx, ty + dy), rgb + (255,))
        self.swatches[rgb] = (tx, ty)
        self.swatch_rows = max(self.swatch_rows, row + 1)
        return tx, ty

    def region(self, w_px, h_px):
        """Reserves a w x h px (integer, model px) rectangle below the swatches; returns its px origin."""
        if self.shelf_y == 0:
            self.shelf_y = 4   # px; room for 4 swatch rows of 2 texels
        wpx, hpx = int(math.ceil(w_px)) + 1, int(math.ceil(h_px)) + 1
        if self.shelf_x + wpx > ATLAS_W // TEXELS:
            self.shelf_y += self.shelf_h
            self.shelf_x, self.shelf_h = 0, 0
        if self.shelf_y + hpx > ATLAS_H // TEXELS:
            raise SystemExit("atlas full")
        x, y = self.shelf_x, self.shelf_y
        self.shelf_x += wpx
        self.shelf_h = max(self.shelf_h, hpx)
        return x, y


ATLAS = Atlas()


def box_uv_regions(u, v, w, h, d):
    """Box-UV rectangles in model px, as vanilla unfolds them: name -> (u0, v0, u1, v1)."""
    return {
        "down": (u + d, v, u + d + w, v + d),
        "up": (u + d + w, v, u + d + 2 * w, v + d),
        "west": (u, v + d, u + d, v + d + h),
        "north": (u + d, v + d, u + d + w, v + d + h),
        "east": (u + d + w, v + d, u + 2 * d + w, v + d + h),
        "south": (u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h),
    }


def paint_cube(w, h, d, top_img, side, face="up", bottom=None):
    """Allocates a box-UV footprint, paints the top face with top_img (a PIL image) and the rest with flat colours."""
    fw, fh = 2 * (w + d), d + h
    u, v = ATLAS.region(fw, fh)
    side_rgb = hex_rgb(NAMED.get(side, side))
    bottom_rgb = hex_rgb(NAMED.get(bottom or side, bottom or side))
    for fname, (u0, v0, u1, v1) in box_uv_regions(u, v, w, h, d).items():
        x0, y0 = int(round((u0) * TEXELS)), int(round((v0) * TEXELS))
        x1, y1 = max(x0 + 1, int(round(u1 * TEXELS))), max(y0 + 1, int(round(v1 * TEXELS)))
        if fname == face and top_img is not None:
            ATLAS.img.paste(top_img.resize((x1 - x0, y1 - y0), Image.NEAREST), (x0, y0))
        else:
            rgb = bottom_rgb if fname == "down" else side_rgb
            ATLAS.img.paste(rgb + (255,), (x0, y0, x1, y1))
    return int(u), int(v)


# ------------------------------------------------------------------ top-face art (drawn at 2 texels / px)
def new(w, h, fill=(0, 0, 0, 0)):
    return Image.new("RGBA", (w, h), fill)


def disc(img, rgb, inset=0):
    w, h = img.size
    px = img.load()
    cx, cy = (w - 1) / 2, (h - 1) / 2
    rx, ry = w / 2 - inset, h / 2 - inset
    for y in range(h):
        for x in range(w):
            if ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1.0:
                px[x, y] = rgb + (255,)


def art_dial_plate():
    img = new(18, 18)
    disc(img, hex_rgb(NAMED["black"]))
    return img


def art_dial_brass():
    img = new(12, 12)
    disc(img, hex_rgb(NAMED["brass"]))
    disc(img, hex_rgb(NAMED["brass_d"]), inset=2.4)
    disc(img, hex_rgb(NAMED["brass"]), inset=2.9)
    d = ImageDraw.Draw(img)
    d.rectangle((5, 1, 6, 10), fill=hex_rgb(NAMED["brass_d"]) + (255,))   # the slot
    return img


def art_nav_liquid():
    rnd = random.Random(7)
    img = new(26, 16)
    px = img.load()
    for y in range(16):
        for x in range(26):
            corner = (x < 3 and y < 3 - x) or (x > 22 and y < x - 22) or (x < 3 and y > 12 + x) or (x > 22 and y > 38 - x)
            if corner:
                continue
            t = (x * 0.4 + y * 0.9 + rnd.random() * 2.2) % 6
            base = [(70, 96, 210), (96, 120, 232), (130, 110, 224), (86, 150, 236), (112, 98, 214), (150, 170, 244)][int(t)]
            px[x, y] = base + (255,)
    d = ImageDraw.Draw(img)
    for r in (3, 6):                                    # etched olive rings
        d.ellipse((13 - r * 1.6, 8 - r, 13 + r * 1.6, 8 + r), outline=(124, 126, 62, 255))
    return img


def art_marble():
    rnd = random.Random(11)
    img = new(28, 14)
    px = img.load()
    for y in range(14):
        for x in range(28):
            if (x < 2 and y < 2 - x) or (x > 25 and y < x - 25) or (x < 2 and y > 11 + x) or (x > 25 and y > 39 - x):
                continue
            t = (math.sin(x * 0.45 + y * 0.8) + math.sin(x * 0.2 - y * 0.5) + rnd.random() * 0.8)
            c = [(92, 112, 200), (150, 120, 220), (232, 196, 120), (118, 160, 230), (206, 150, 210)][int((t + 2.5) / 5.3 * 5) % 5]
            px[x, y] = c + (255,)
    return img


def art_monitor(on=True):
    rnd = random.Random(5)
    img = new(24, 13, (12, 14, 20, 255))
    if not on:
        return img
    px = img.load()
    for y in range(13):
        for x in range(24):
            n = math.sin(x * 0.5 + y * 0.3) * math.cos(y * 0.7 - x * 0.1) + rnd.random() * 0.5
            c = (int(40 + 60 * max(n, 0)), int(36 + 40 * max(n, 0)), int(90 + 90 * max(n, 0)))
            px[x, y] = c + (255,)
    d = ImageDraw.Draw(img)
    d.ellipse((3, 1, 20, 11), outline=(238, 232, 214, 255))
    for x in range(1, 24, 3):
        px[x, 0] = (242, 150, 58, 255)
        px[x, 12] = (242, 150, 58, 255)
    px[14, 2] = (255, 255, 255, 255)
    return img


def art_buttons(second):
    img = new(14, 10, (14, 16, 20, 255))
    px = img.load()
    cols = [(216, 57, 47), (242, 145, 58)] if not second else [(216, 57, 47), (232, 198, 58), (240, 240, 240)]
    for by in range(5):
        for bx in range(7):
            c = cols[(bx * 3 + by * 2) % len(cols)]
            for dx in range(2):
                for dy in range(2):
                    shade = 1.15 if (dx, dy) == (0, 0) else 0.7 if (dx, dy) == (1, 1) else 1.0
                    px[bx * 2 + dx, by * 2 + dy] = tuple(min(255, int(k * shade)) for k in c) + (255,)
    return img


def art_keys():
    rnd = random.Random(3)
    img = new(16, 10, (14, 16, 20, 255))
    px = img.load()
    pal = [(242, 145, 58), (232, 198, 58), (216, 57, 47), (216, 57, 47), (242, 145, 58), (59, 111, 224), (154, 162, 172)]
    for by in range(5):
        for bx in range(8):
            c = pal[rnd.randrange(len(pal))]
            for dx in range(2):
                for dy in range(2):
                    shade = 1.15 if (dx, dy) == (0, 0) else 0.7 if (dx, dy) == (1, 1) else 1.0
                    px[bx * 2 + dx, by * 2 + dy] = tuple(min(255, int(k * shade)) for k in c) + (255,)
    return img


def art_gauge():
    img = new(8, 8)
    disc(img, hex_rgb(NAMED["chrome"]))
    disc(img, hex_rgb(NAMED["cream"]), inset=1)
    d = ImageDraw.Draw(img)
    cx, cy = 3.5, 3.5
    for k in range(-5, 6):
        a = math.radians(k * 24)
        x, y = cx + math.sin(a) * 2.7, cy - math.cos(a) * 2.7
        d.point((int(round(x)), int(round(y))), fill=(23, 28, 35, 255) if k < 4 else (200, 40, 34, 255))
    return img


def art_pane(rgb, seed, size):
    rnd = random.Random(seed)
    w, h = size
    img = new(w, h)
    px = img.load()
    cells = [(rnd.random() * w, rnd.random() * h, rnd.random()) for _ in range(max(4, w * h // 8))]
    for y in range(h):
        for x in range(w):
            k = min(range(len(cells)), key=lambda i: (cells[i][0] - x) ** 2 + (cells[i][1] - y) ** 2)
            f = 0.78 + 0.34 * cells[k][2]
            px[x, y] = tuple(min(255, int(c * f)) for c in rgb) + (255,)
    return img


def art_switch_plate():
    img = new(9, 7, hex_rgb("#3a5fb0") + (255,))
    d = ImageDraw.Draw(img)
    for x in (1, 3, 5, 7):
        d.point((x, 0), fill=(240, 244, 250, 255))
    d.rectangle((4, 4, 4, 5), fill=(90, 58, 32, 255))
    return img


# ------------------------------------------------------------------ model building
class Builder:
    def __init__(self):
        self.parts = []
        self.bindings = []
        self.names = set()

    def unique(self, base):
        n, i = base, 1
        while n in self.names:
            i += 1
            n = f"{base}_{i}"
        self.names.add(n)
        return n

    def cube_json(self, size, colour=None, tex=None, emissive=False):
        w, h, d = size
        cube = {"origin": [round(-w / 2, 4), round(-h / 2, 4), round(-d / 2, 4)],
                "size": [w, h, d]}
        if tex is not None:
            u, v = paint_cube(w, h, d, *tex)
            cube["uv"] = [u, v]
        else:
            tx, ty = ATLAS.swatch(colour)
            cube["uv"] = [int(round((tx / TEXELS + 0.25) * SWATCH_SCALE)), int(round((ty / TEXELS + 0.25) * SWATCH_SCALE))]
            cube["uv_scale"] = SWATCH_SCALE
        if emissive:
            cube["emissive"] = True
        return cube

    def add(self, c, shift=(0, 0, 0), group=None, recolour=None, tex=None, skip=False, dz=0.0, dy=0.0):
        """Adds a table cube. Position is the cube centre in x/z and its bottom in y."""
        role = c["role"].split(" · ")
        colour = role[0]
        emissive = "emissive" in role
        if recolour and c["name"] in recolour:
            colour = recolour[c["name"]]
        w, h, d = (k * S for k in c["size"])
        x, y, z = (k * S for k in c["pos"])
        pivot = [x + shift[0], y + h / 2 + shift[1] + dy * S, z + shift[2] + dz * S]
        if group is not None:
            pivot = [pivot[i] - group["pivot"][i] for i in range(3)]
        part = {"name": self.unique(c["name"]), "pivot": [round(p, 4) for p in pivot]}
        if c["rx"] or c["ry"]:
            part["rotation"] = [c["rx"], c["ry"], 0]
        part["cubes"] = [self.cube_json((w, h, d), colour=colour, tex=tex, emissive=emissive)]
        (group["part"]["children"] if group is not None else self.parts).append(part)
        return part

    def group(self, name, pivot, shift=(0, 0, 0), bindings=()):
        pv = [pivot[i] * S + shift[i] for i in range(3)]
        g = {"name": name, "pivot": [round(p, 4) for p in pv], "children": []}
        self.parts.append(g)
        for ch, expr in bindings:
            self.bindings.append({"part": name, "channel": ch, "value": expr})
        return {"part": g, "pivot": pv}

    def write(self, name):
        data = {"texture_width": 64, "texture_height": 64, "texture": TEXTURE_ID, "parts": self.parts}
        if self.bindings:
            data["animation"] = {"bindings": self.bindings}
        MODEL_DIR.mkdir(parents=True, exist_ok=True)
        (MODEL_DIR / f"{name}.json").write_text(json.dumps(data, indent=1) + "\n")


def table(fam):
    return {c["name"]: c for c in CUBES[fam]}


def box(name, size, pos, colour, rx=0.0, ry=0.0, emissive=False):
    return {"name": name, "size": list(size), "pos": list(pos), "rx": rx, "ry": ry,
            "role": colour + (" · emissive" if emissive else "")}


def add_all(b, fam, shift=(0, 0, 0), recolour=None, tex=None, skip=(), only=None):
    for c in CUBES[fam]:
        if c["name"] in skip or (only and c["name"] not in only):
            continue
        b.add(c, shift=shift, recolour=recolour, tex=(tex or {}).get(c["name"]))


# ------------------------------------------------------------------ families
FADER_CAPS = {"oxygen": "#5a8cff", "pressure": "white", "temperature": "orange", "radiation": "yellow",
              "decor": "orange_red"}


def build_fader(cap, shift=(0, 0, 0), animated=True, b=None):
    b = b or Builder()
    t = table("series_7_fader")
    b.add(t["track"], shift=shift)
    cap_z = -0.75   # table has the low reading at z -0.95; shifted so the cap travels 3.4 px along the 5 px track
    if animated:
        g = b.group("cap", [0, 0, 0], shift, [("pos_z", f"needle * {round(3.4 * S, 3)}")])
        for n in ("stem", "cap"):
            b.add(t[n], shift=(0, 0, 0), group=g, recolour={"cap": cap}, dz=cap_z)
    else:
        for n in ("stem", "cap"):
            b.add(t[n], shift=shift, recolour={"cap": cap}, dz=cap_z + 1.7)
    return b


def build_grip(shift=(0, 0, 0), b=None, animated=True):
    b = b or Builder()
    t = table("series_7_grip")
    b.add(t["plate"], shift=shift)
    pv = t["body"]["pos"]
    if animated:
        g = b.group("twist", [pv[0], t["body"]["pos"][1] + 0.7, pv[2]], shift, [("rot_y", "s7_twist * 35")])
    for n in ("body", "lip", "knuckle"):
        if animated:
            b.add(t[n], group=g)
        else:
            b.add(t[n], shift=shift)
    for n in ("stud_l", "stud_r"):
        b.add(t[n], shift=shift)
    return b


def build_dome(shift=(0, 0, 0), b=None, lit_var=None, colour=None):
    b = b or Builder()
    t = table("series_7_dome")
    rc = {"dome": colour, "dome_45": colour} if colour else None
    for n in ("ring", "ring_45", "dome", "dome_45"):
        b.add(t[n], shift=shift, recolour=rc)
    if lit_var:
        g = b.group("lit", [0, 0, 0], shift, [("pos_y", f"({lit_var} - 1) * {round(4 * S, 3)}")])
        for n, rot in (("lit", 0), ("lit_45", 45)):
            b.add(box(n, (2.5, 1.1, 2.5), (0, 0.65, 0), "blue_lit", ry=rot, emissive=True), group=g)
        b.add(t["glint"], shift=shift)
    else:
        b.add(t["glint"], shift=shift)
    return b


def build_gauge():
    b = Builder()
    t = table("series_7_gauge")
    b.add(t["gauge"], tex=(art_gauge(), "chrome"))
    g = b.group("needle", [0, 0.5, 0], bindings=[("rot_y", "needle * 120")])
    b.add(t["needle"], group=g)
    return b


def build_lever(fam, pivot, rest, thrown, var, tilted, fixed, shift=(0, 0, 0), recolour=None, b=None, animated=True):
    b = b or Builder()
    t = table(fam)
    for n in fixed:
        b.add(t[n], shift=shift)
    if animated:
        g = b.group("lever", pivot, shift, [("rot_x", f"{var} * {thrown - rest}")])
        for n in tilted:
            b.add(t[n], group=g, recolour=recolour)
    else:
        for n in tilted:
            b.add(t[n], shift=shift, recolour=recolour)
    return b


def build_navdish(b=None, shift=(0, 0, 0)):
    global S
    S = 1.0
    b = b or Builder()
    t = table("series_7_navdish")
    for c in CUBES["series_7_navdish"]:
        n = c["name"]
        if n == "cover":
            continue
        tex = (art_nav_liquid(), "black") if n == "liquid" else None
        b.add(c, shift=shift, tex=tex)
    return b


def build_dial():
    b = Builder()
    t = table("series_7_dial")
    b.add(t["plate"], tex=(art_dial_plate(), "black"))
    for i in range(6):
        b.add(t[f"stud_{i}"])
    b.add(t["disc"], tex=(art_dial_brass(), "brass_d"))
    for n in ("spindle", "spindle_45"):
        b.add(t[n])
    g = b.group("arm", [-1.3, 1.7, -0.75], bindings=[("rot_y", "s7_dial * 24")])
    for n in ("hub", "hub_45", "arm", "cam", "cam_45", "pin", "ferrule", "grip"):
        b.add(t[n], group=g)
    return b


def build_heavy():
    b = Builder()
    t = table("series_7_heavy")
    b.add(t["well"])
    d = b.group("drum", [0, 3.2, 0], bindings=[("rot_x", "s7_mat * 90")])
    for c in CUBES["series_7_heavy"]:
        if c["name"].startswith("disc"):
            b.add(c, group=d)
    for n in ("hub_l", "hub_r"):
        b.add(t[n])
    a = b.group("arms", [0, 3.2, 0], bindings=[("rot_x", "s7_mat * 68")])
    for c in CUBES["series_7_heavy"]:
        if c["name"].startswith(("arm", "roller", "band")):
            b.add(c, group=a)
    return b


def build_switch(b=None, shift=(0, 0, 0)):
    b = b or Builder()
    t = table("series_7_switch")
    b.add(t["back"], shift=shift)
    b.add(t["plate"], shift=shift, tex=(art_switch_plate(), "#3a5fb0"))
    for n in ("switch_l_slot", "switch_l", "switch_r_slot", "knob", "knob_45", "led"):
        b.add(t[n], shift=shift)
    g = b.group("flick", [1.3, 0.5, 0], shift, [("rot_x", "s7_flick * 36")])
    b.add(t["switch_r"], group=g)
    return b


def build_gate(shift=(0, 0, 0), sleeve="brass", b=None, var="s7_stab_off", animated=True):
    return build_lever("series_7_gate", [0, 0.45, 0], -14, 18, var, ("sleeve", "shaft", "tip"), ("gate", "slot"),
                       shift, recolour={"sleeve": sleeve}, b=b, animated=animated)


def build_tap(var):
    b = Builder()
    t = table("series_7_tap")
    for n in ("base", "base_45", "cup", "cup_45", "rim", "spout", "stem"):
        b.add(t[n])
    g = b.group("handle", [0, 2.6, 0], bindings=[("rot_y", f"{var} * 90")])
    b.add(t["handle"], group=g)
    return b


def knob(b, shift, colour="black"):
    t = table("series_7_knob")
    for n in ("plinth", "plinth_45", "knob", "knob_45", "pointer"):
        b.add(t[n], shift=shift, recolour={"knob": colour, "knob_45": colour} if colour != "black" else None)


def lamp(b, shift, colour):
    t = table("series_7_lamp")
    b.add(t["seat"], shift=shift)
    b.add(t["bead"], shift=shift, recolour={"bead": colour, "bead_45": colour})
    b.add(t["bead_45"], shift=shift, recolour={"bead": colour, "bead_45": colour})


def keys_and_buttons(b, shift, fam, art):
    t = table(fam)
    names = list(t)
    b.add(t[names[0]], shift=shift)
    b.add(t[names[1]], shift=shift, tex=(art, "black"))


def joystick(b, shift):
    for n in ("disc", "disc_45", "shaft", "ball"):
        b.add(table("series_7_joystick")[n], shift=shift)


def toggle(b, shift):
    for c in CUBES["series_7_toggle"]:
        b.add(c, shift=shift)


def build_panes():
    global S
    S = 1.0
    b = Builder()
    t = table("series_7_pane")
    tints = {"big_green": ((130, 214, 178), (10, 4)), "big_blue": ((140, 170, 240), (10, 4)),
             "pink": ((236, 160, 206), (6, 4)), "violet": ((176, 150, 236), (6, 4)), "small": ((220, 226, 250), (2, 2))}
    layout = [("big_green", -6, -7.5), ("big_blue", 6, -7.5), ("pink", -6.5, -2.5), ("violet", 6.5, -2.5),
              ("small", -2.7, 3), ("small", 0, 3), ("small", 2.7, 3)]
    for i, (kind, x, z) in enumerate(layout):
        rgb, (pw, pd) = tints[kind]
        groove = dict(t["groove"], size=[pw + 0.6, 0.3, pd + 0.6], pos=[x, 0, z], name=f"groove_{i}")
        pane = dict(t["pane"], size=[pw, 0.2, pd], pos=[x, 0.3, z], name=f"pane_{i}")
        b.add(groove)
        art = art_pane(rgb, i + 1, (pw * 2, pd * 2))
        b.add(pane, tex=(art, "#" + "%02x%02x%02x" % tuple(int(c * 0.6) for c in rgb)))
    return b


def build_monitor():
    global S
    S = 1.0
    b = Builder()
    t = table("series_7_monitor")
    # origin: console centre at the rail top (y 24); the monitor hangs from the rail at radius 9 (-z outwards)
    sh = (0, 0, -9)
    for c in CUBES["series_7_monitor"]:
        tex = (art_monitor(True), "silver_d", "north") if c["name"] == "screen" else None
        b.add(c, shift=sh, tex=tex)
    for k in range(6):   # the rail: one strip along each side of the collar's top edge
        b.add(box(f"rail_{k}", (10.8, 0.7, 0.9), (0, -0.7, 0), "chrome", ry=0), shift=(0, 0, 0))
    return b, t


# ------------------------------------------------------------------ decor per panel
def decor_panel(n):
    b = Builder()
    S = lambda x, z: (x, 0, z)
    if n == 1:
        for x, cap in ((-5, "orange_red"), (5, "orange_red")):
            build_fader(cap, S(x, -2.5), animated=False, b=b)
        keys_and_buttons(b, S(-8.6, -7.5), "series_7_buttons", art_buttons(False))
        keys_and_buttons(b, S(0, -7.5), "series_7_keys", art_keys())
        knob(b, S(7.4, -7.5))
        knob(b, S(10.7, -7.5), "red_grip")
        knob(b, S(-3, 3), "red_grip")
        knob(b, S(3, 3), "yellow")
    elif n == 3:
        for x in (-4.5, 4.5):
            t = table("series_7_tap")
            for nm in ("base", "base_45", "cup", "cup_45", "rim", "spout", "stem", "handle"):
                b.add(t[nm], shift=S(x, 3))
        joystick(b, S(10, -7.5))
    elif n == 4:
        knob(b, S(-5, 3))
        knob(b, S(5, 3))
        for x, col in ((-1.8, "red"), (0, "green"), (1.8, "blue")):
            lamp(b, S(x, 3), col)
        globals()["S"] = 1.0
        b.add(box("secdish_rim", (14, 0.5, 7), (0, 0, -2.5), "silver_d"))
        b.add(box("secdish", (12.4, 0.3, 5.4), (0, 0.5, -2.5), "blue", emissive=True), tex=(art_marble(), "silver_d"))
        globals()["S"] = CONTROL_SCALE
        knob(b, S(-4.6, -7.5))
        knob(b, S(4.6, -7.5))
        build_dome(S(0, -7.5), b=b, colour="#1e3680")
    elif n == 5:
        for x in (-2.6, 0, 2.6):
            build_gate(S(x, -2.5), sleeve="black", b=b, animated=False)
        build_lever("series_7_redlever", [0, 1.3, 0], -10, 22, "", ("shaft", "grip", "cap"),
                    ("plate", "slot", "boss"), S(8.4, -2.5), b=b, animated=False)
        for x in (-8, -4, 0, 4, 8):
            knob(b, S(x, -7.5))
        for k in range(3):
            lamp(b, S(-9.3, -4.2 + 1.8 * k), "green")
    elif n == 6:
        for x, col in ((-5.2, "orange_red"), (-2.6, "maroon"), (0, "black"), (5.2, "blue_sleeve")):
            build_gate(S(x, 3), sleeve=col, b=b, animated=False)
        for k, col in enumerate(("green", "orange", "red")):
            lamp(b, S(5.4 + 1.8 * k, -8), col)
        toggle(b, S(11.3, -8))
    else:
        return None
    return b


def main():
    global S
    models = {}
    S = CONTROL_SCALE
    for key, cap in FADER_CAPS.items():
        if key != "decor":
            models[f"fader_{key}"] = build_fader(cap)
    models["grip"] = build_grip()
    models["dome"] = build_dome(lit_var="s7_lit")
    models["gauge"] = build_gauge()
    models["redlever"] = build_lever("series_7_redlever", [0, 1.3, 0], -10, 22, "s7_ars", ("shaft", "grip", "cap"),
                                     ("plate", "slot", "boss"))
    models["heavy"] = build_heavy()
    models["switch"] = build_switch()
    models["gate"] = build_gate()
    models["dial"] = build_dial()
    for ax in "xyz":
        models[f"tap_{ax}"] = build_tap(f"s7_lock_{ax}")
    models["navdish"] = build_navdish()
    models["panes"] = build_panes()
    models["monitor"], _ = build_monitor()
    S = CONTROL_SCALE
    for n in range(1, 7):
        d = decor_panel(n)
        if d is not None:
            models[f"decor_{n}"] = d
    for name, b in models.items():
        b.write(name)
    ATLAS.img.save(TEXTURE)
    print(f"wrote {len(models)} models and {TEXTURE.name}; swatches {len(ATLAS.swatches)}; "
          f"packed to y={ATLAS.shelf_y + ATLAS.shelf_h}px of {ATLAS_H // TEXELS}")


if __name__ == "__main__":
    main()
