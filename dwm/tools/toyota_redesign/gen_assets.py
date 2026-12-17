#!/usr/bin/env python3
"""Writes the Toyota redesign block textures, models, blockstates and item definitions.

Offline helper (needs Pillow). Run from the repo root: python3 dwm/tools/toyota_redesign/gen_assets.py
Textures are 16x16 and drawn from colours sampled by eye from the Series 7 set stills; swap them for
palette-tool samples when that pass happens.
"""
import json
import math
from pathlib import Path

from PIL import Image

ASSETS = Path("dwm/src/client/resources/assets/dwm")
TEX = ASSETS / "textures/block"
MODELS = ASSETS / "models/block"
STATES = ASSETS / "blockstates"
ITEMS = ASSETS / "items"


def img(fill):
    return Image.new("RGBA", (16, 16), fill + (255,))


def save(name, im):
    TEX.mkdir(parents=True, exist_ok=True)
    im.save(TEX / f"{name}.png")


def hexcell(x, y, size=5.0):
    """Axial hex coordinates for pixel (x, y); returns (cell id, distance to edge in pixels)."""
    px, py = (x + 0.5) / size, (y + 0.5) / size
    q = (math.sqrt(3) / 3 * px - 1.0 / 3 * py)
    r = 2.0 / 3 * py
    cx, cy, cz = q, -q - r, r
    rx, ry, rz = round(cx), round(cy), round(cz)
    dx, dy, dz = abs(rx - cx), abs(ry - cy), abs(rz - cz)
    if dx > dy and dx > dz:
        rx = -ry - rz
    elif dy > dz:
        ry = -rx - rz
    else:
        rz = -rx - ry
    fx, fy, fz = abs(rx - cx), abs(ry - cy), abs(rz - cz)
    return (rx, rz), 0.5 - max(fx, fy, fz)


def hex_panel(base, edge, glow):
    im = img(base)
    for y in range(16):
        for x in range(16):
            _, d = hexcell(x, y)
            if d < 0.075:
                im.putpixel((x, y), edge + (255,))
            elif d < 0.15:
                im.putpixel((x, y), glow + (255,))
    return im


def pale_panel():
    im = img((150, 158, 136))
    for i in range(16):
        im.putpixel((i, 0), (112, 120, 104, 255))
        im.putpixel((i, 15), (176, 184, 162, 255))
        im.putpixel((0, i), (112, 120, 104, 255))
        im.putpixel((15, i), (176, 184, 162, 255))
    for x in range(3, 13):  # etched circuit trace
        im.putpixel((x, 11), (98, 108, 92, 255))
    for y in range(11, 14):
        im.putpixel((12, y), (98, 108, 92, 255))
    return im


def pale_roundel():
    im = pale_panel()
    cx = cy = 7.5
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - cx, y - cy)
            if d < 1.8:
                im.putpixel((x, y), (255, 210, 120, 255))
            elif d < 3.3:
                im.putpixel((x, y), (240, 136, 28, 255))
            elif d < 4.1:
                im.putpixel((x, y), (46, 56, 80, 255))
            elif d < 5.2:
                im.putpixel((x, y), (74, 140, 240, 255))
            elif d < 6.0:
                im.putpixel((x, y), (46, 56, 80, 255))
    return im


def dais_rim():
    im = img((54, 62, 74))
    for i in range(16):
        for y in (6, 7, 8, 9):
            im.putpixel((i, y), (96, 232, 220, 255) if y in (7, 8) else (50, 150, 150, 255))
    return im


def ceiling_ring():
    im = img((152, 154, 150))
    for x in range(16):
        im.putpixel((x, 0), (110, 112, 110, 255))
        im.putpixel((x, 15), (110, 112, 110, 255))
    for x in (2, 6, 10, 14):  # lamp studs, top and bottom
        for y in (1, 14):
            im.putpixel((x, y), (255, 248, 220, 255))
    cx = cy = 7.5  # carved glyph roundel
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - cx, y - cy)
            if 3.4 < d < 4.4 or 1.2 < d < 1.9:
                im.putpixel((x, y), (46, 48, 52, 255))
    return im


def light_row():
    im = img((34, 40, 52))
    for x in range(1, 16, 5):
        for y in range(4, 12):
            for dx in range(3):
                im.putpixel((x + dx, y), (255, 255, 244, 255))
    return im


def arch_rib():
    im = img((36, 44, 68))
    for y in range(16):
        im.putpixel((4, y), (92, 112, 156, 255))
        im.putpixel((5, y), (62, 76, 112, 255))
        im.putpixel((11, y), (22, 28, 46, 255))
    return im


def door_frame():
    im = img((196, 200, 194))
    for i in range(16):
        im.putpixel((i, 0), (150, 156, 150, 255))
        im.putpixel((0, i), (150, 156, 150, 255))
    for x in range(3, 13):
        im.putpixel((x, 4), (120, 126, 120, 255))
        im.putpixel((x, 11), (120, 126, 120, 255))
    for y in range(4, 12):
        im.putpixel((3, y), (120, 126, 120, 255))
        im.putpixel((12, y), (120, 126, 120, 255))
    return im


def bench():
    im = img((44, 50, 66))
    for x in range(16):
        im.putpixel((x, 0), (170, 178, 190, 255))
        im.putpixel((x, 15), (170, 178, 190, 255))
    for y in range(2, 14, 3):
        for x in range(16):
            im.putpixel((x, y), (60, 68, 88, 255))
    return im


def desk():
    im = img((132, 138, 148))
    colours = [(240, 90, 60), (90, 220, 120), (90, 160, 250), (250, 210, 80)]
    for i, (x, y) in enumerate([(2, 3), (5, 3), (8, 3), (11, 3), (2, 7), (6, 7), (10, 7), (13, 7), (3, 11), (9, 11)]):
        im.putpixel((x, y), colours[i % 4] + (255,))
        im.putpixel((x + 1, y), colours[i % 4] + (255,))
    for x in range(16):
        im.putpixel((x, 0), (80, 86, 96, 255))
        im.putpixel((x, 15), (80, 86, 96, 255))
    return im


def desk_side():
    return img((70, 76, 88))


def solid(rgb):
    return img(rgb)


def model(name, textures, elements, gui=True):
    data = {"parent": "minecraft:block/block", "textures": textures, "elements": elements}
    if gui:
        data["display"] = {"gui": {"rotation": [30, 135, 0], "translation": [0, 0, 0], "scale": [0.625, 0.625, 0.625]}}
    MODELS.mkdir(parents=True, exist_ok=True)
    (MODELS / f"{name}.json").write_text(json.dumps(data, indent=2) + "\n")


def faces(front, other, back=None):
    f = {d: {"texture": other} for d in ("east", "west", "up", "down")}
    f["north"] = {"texture": front}
    f["south"] = {"texture": back or other}
    return f


def box(x0, y0, z0, x1, y1, z1, front, other, back=None):
    return {"from": [x0, y0, z0], "to": [x1, y1, z1], "faces": faces(front, other, back)}


def facing_state(name):
    variants = {"facing=south": {"model": f"dwm:block/{name}"},
                "facing=west": {"model": f"dwm:block/{name}", "y": 90},
                "facing=north": {"model": f"dwm:block/{name}", "y": 180},
                "facing=east": {"model": f"dwm:block/{name}", "y": 270}}
    STATES.mkdir(parents=True, exist_ok=True)
    (STATES / f"{name}.json").write_text(json.dumps({"variants": variants}, indent=2) + "\n")
    ITEMS.mkdir(parents=True, exist_ok=True)
    (ITEMS / f"{name}.json").write_text(json.dumps(
        {"model": {"type": "minecraft:model", "model": f"dwm:block/{name}"}}, indent=2) + "\n")


def main():
    # Plain cubes: textures only; models/blockstates come from datagen.
    save("toyota_hex_panel", hex_panel((36, 104, 100), (18, 58, 62), (52, 140, 134)))
    save("toyota_hex_panel_lit", hex_panel((60, 170, 164), (24, 96, 100), (120, 240, 226)))
    save("toyota_pale_panel", pale_panel())
    save("toyota_dais_rim", dais_rim())
    save("toyota_ceiling_ring", ceiling_ring())

    # Facing decor. Model front = north, wall plane = south (z = 16); blockstates rotate it.
    save("toyota_pale_roundel", pale_roundel())
    model("toyota_pale_roundel", {"front": "dwm:block/toyota_pale_roundel", "side": "dwm:block/toyota_pale_panel",
                                  "particle": "dwm:block/toyota_pale_panel"},
          [box(0, 0, 0, 16, 16, 16, "#front", "#side")])
    facing_state("toyota_pale_roundel")

    save("toyota_light_row", light_row())
    model("toyota_light_row", {"front": "dwm:block/toyota_light_row", "back": "dwm:block/toyota_wall_panel",
                               "particle": "dwm:block/toyota_wall_panel"},
          [box(0, 0, 0, 16, 16, 16, "#front", "#back")])
    facing_state("toyota_light_row")

    save("toyota_arch_rib", arch_rib())
    ribtex = {"rib": "dwm:block/toyota_arch_rib", "particle": "dwm:block/toyota_arch_rib"}
    model("toyota_arch_rib", ribtex, [box(6, 0, 12, 10, 16, 16, "#rib", "#rib")])
    facing_state("toyota_arch_rib")
    model("toyota_arch_rib_top", ribtex, [box(6, 0, 12, 10, 12, 16, "#rib", "#rib"),
                                          box(6, 12, 4, 10, 16, 16, "#rib", "#rib")])
    facing_state("toyota_arch_rib_top")

    save("toyota_door_frame", door_frame())
    model("toyota_door_frame", {"f": "dwm:block/toyota_door_frame", "particle": "dwm:block/toyota_door_frame"},
          [box(0, 0, 8, 16, 16, 16, "#f", "#f")])
    facing_state("toyota_door_frame")

    save("toyota_bench", bench())
    bt = {"b": "dwm:block/toyota_bench", "particle": "dwm:block/toyota_bench"}
    model("toyota_bench", bt, [box(1, 0, 3, 15, 5, 13, "#b", "#b"),
                               box(0, 5, 2, 16, 8, 14, "#b", "#b"),
                               box(0, 8, 11, 16, 16, 14, "#b", "#b")])
    facing_state("toyota_bench")

    save("toyota_desk", desk())
    save("toyota_desk_side", desk_side())
    dt = {"top": "dwm:block/toyota_desk", "side": "dwm:block/toyota_desk_side", "particle": "dwm:block/toyota_desk_side"}
    top = box(0, 8, 2, 16, 10, 14, "#side", "#side")
    top["faces"]["up"] = {"texture": "#top"}
    model("toyota_desk", dt, [box(2, 0, 4, 14, 8, 12, "#side", "#side"), top,
                              box(3, 10, 9, 13, 15, 11, "#side", "#side")])
    facing_state("toyota_desk")


if __name__ == "__main__":
    main()
