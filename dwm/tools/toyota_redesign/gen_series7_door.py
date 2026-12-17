"""Series 7 interior police box doors, taken from the Series 7 exterior door model (tardis_2010.json).

The exterior LeftDoor/rightDoor cubes are scaled to the two-block bank (S ~ 1.36), turned 180 degrees about
their hinge so the exterior's back faces the room, and the back faces are painted as the interior side. A
ribbed recessed frame and a mint surround complete the 3x2 bank.
Model space matches TardisInteriorDoorShapes: x -16..32, y 0..32 (down), z -8 (room face) .. 1.2.
Run from dwm/: python3 tools/toyota_redesign/gen_series7_door.py
"""
import json
import math
from pathlib import Path
from PIL import Image

ASSETS = Path("src/client/resources/assets/dwm")
ATLAS = 128
S = 1.36           # exterior px -> bank px
BOTTOM_H = 1.0     # leaf bottom above the floor, as in the exterior model

CREAM = (230, 234, 226)
CREAM_L = (244, 247, 241)
CREAM_D = (208, 214, 204)
GLASS = (56, 94, 110)
GLASS_L = (118, 158, 174)
BRASS = (176, 146, 72)
EXT_BLUE = (30, 66, 118)
MINT = (190, 216, 204)
MINT_D = (150, 184, 170)
RIB_D = (30, 64, 58)
RIB_L = (54, 108, 94)

img = Image.new("RGBA", (ATLAS, ATLAS), (0, 0, 0, 0))
px = img.load()
alloc = {}
cur = {"x": 0, "y": 0, "row": 0}


def fill(x, y, w, h, c):
    for i in range(int(x), int(x + w)):
        for j in range(int(y), int(y + h)):
            if 0 <= i < ATLAS and 0 <= j < ATLAS:
                px[i, j] = c + (255,)


def place(key, fw, fh):
    if key in alloc:
        return alloc[key], False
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


def box_faces(u, v, w, h, d):
    w, h, d = math.ceil(w), math.ceil(h), math.ceil(d)
    return {
        "top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d),
        "left": (u, v + d, d, h), "front": (u + d, v + d, w, h),
        "right": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h),
    }


def cube(origin, size, key, painter):
    w, h, d = size
    fw, fh = 2 * (math.ceil(w) + math.ceil(d)) + 1, math.ceil(d) + math.ceil(h) + 1
    pos, fresh = place(key, fw, fh)
    if fresh:
        painter(box_faces(pos[0], pos[1], w, h, d))
    return {"uv": list(pos), "origin": [round(o, 3) for o in origin], "size": [round(s, 3) for s in size]}


def paint_with(base, back, front=EXT_BLUE, back_detail=None):
    def p(fr):
        for name, rect in fr.items():
            fill(*rect, base)
        fill(*fr["back"], back)
        fill(*fr["front"], front)
        if back_detail:
            back_detail(fr["back"])
    return p


def glass_detail(rect):
    x, y, w, h = rect
    fill(x, y, w, h, GLASS)
    for k in range(min(w, h)):
        if 0 <= y + h - 1 - k < ATLAS:
            px[x + k, y + h - 1 - k] = GLASS_L + (255,)


def panel_detail(rect):
    x, y, w, h = rect
    fill(x, y, w, h, CREAM_D)
    fill(x, y, w, 1, CREAM_L)
    fill(x, y, 1, h, CREAM_L)


ROLE = {
    (17, 0): ("stile", CREAM, CREAM, None), (21, 0): ("stile", CREAM, CREAM, None), (25, 0): ("stile", CREAM, CREAM, None),
    (85, 52): ("rail", CREAM_L, CREAM_L, None), (36, 52): ("rail", CREAM_L, CREAM_L, None),
    (101, 52): ("rail", CREAM_L, CREAM_L, None), (35, 52): ("rail", CREAM_L, CREAM_L, None),
    (112, 52): ("rail", CREAM_L, CREAM_L, None), (125, 41): ("rail", CREAM_L, CREAM_L, None),
    (100, 41): ("panel", CREAM, CREAM, panel_detail), (109, 41): ("panel", CREAM, CREAM, panel_detail),
    (29, 52): ("panel", CREAM, CREAM, panel_detail),
    (118, 41): ("glass", CREAM, CREAM, glass_detail),
    (98, 52): ("handle", BRASS, BRASS, None), (110, 52): ("handle", BRASS, BRASS, None),
}


def leaf_cubes(ext_part):
    """Scale the exterior leaf's cubes into the bank (hinge-relative, before the 180 degree flip)."""
    out = []
    for c in ext_part["cubes"]:
        ox, oy, oz = c["origin"]
        sx, sy, sz = c["size"]
        role, base, back, detail = ROLE[tuple(c["uv"])]
        h_lo, h_hi = -(oy + sy), -oy
        height = lambda h: BOTTOM_H + (h - 1.0) * S
        new_oy = 32.0 - height(h_hi)
        size = (sx * S, sy * S, sz * S)
        origin = (ox * S, new_oy, oz * S)
        key = f"{role}_{tuple(c['uv'])}_{size}"
        out.append(cube(origin, size, key, paint_with(base, back, EXT_BLUE if role != "handle" else BRASS, detail)))
    return out


def main():
    ext = json.load(open(ASSETS / "models/entity/tardis_2010.json"))
    parts = {p["name"]: p for p in ext["parts"]}
    left = leaf_cubes(parts["LeftDoor"])
    right = leaf_cubes(parts["rightDoor"])

    def surround(fr):
        for name, rect in fr.items():
            fill(*rect, MINT)
        x, y, w, h = fr["front"]
        fill(x, y, w, 1, MINT_D)
        fill(x, y + h - 1, w, 1, MINT_D)
        fill(x, y, 1, h, MINT_D)
        fill(x + w - 1, y, 1, h, MINT_D)

    def ribs(fr):
        for name, rect in fr.items():
            fill(*rect, RIB_D)
        for name in ("left", "right"):
            x, y, w, h = fr[name]
            for i in range(w):
                fill(x + i, y, 1, h, RIB_D if i % 2 == 0 else RIB_L)
        x, y, w, h = fr["bottom"]
        for i in range(w):
            fill(x + i, y, 1, h, RIB_D if i % 2 == 0 else RIB_L)

    jambs = [
        cube((-16, 0, -8), (16, 32, 2), "surround", surround),
        cube((16, 0, -8), (16, 32, 2), "surround", surround),
        cube((0, 0, -8), (16, 1, 2), "lintel", surround),
        cube((0, 0, -6), (1, 32, 7), "rib_wall", ribs),
        cube((15, 0, -6), (1, 32, 7), "rib_wall", ribs),
        cube((1, 0, -6), (14, 1, 7), "soffit", ribs),
    ]

    def door(name, pivot_x, cubes, angle_sign):
        return {"name": name, "pivot": [pivot_x, 0.0, 0.0],
                "children": [{"name": name + "_flip", "pivot": [0.0, 0.0, 0.0], "rotation": [0.0, 180.0, 0.0], "cubes": cubes}]}

    door_a = door("Door1", 1.0, left, 1)    # exterior LeftDoor -> interior left leaf
    door_b = door("Door2", 15.0, right, -1)  # exterior rightDoor -> interior right leaf
    model = {
        "credit": "Series 7 interior doors from the Series 7 exterior door model (gen_series7_door.py)",
        "texture_width": ATLAS, "texture_height": ATLAS,
        "texture": "dwm:textures/entity/series_7_doors.png",
        "parts": [
            {"name": "frame", "pivot": [0.0, 0.0, 0.0], "cubes": [], "children": [door_a]},
            {"name": "frame2", "pivot": [0.0, 0.0, 0.0], "cubes": [], "children": [door_b]},
            {"name": "jambs", "cubes": jambs},
        ],
        "animation": {"bindings": [
            {"part": "frame/Door1", "channel": "rot_y", "value": "door_progress * 90"},
            {"part": "frame2/Door2", "channel": "rot_y", "value": "-door_progress * 90"},
        ]},
    }
    (ASSETS / "models/entity/series_7_interior_door.json").write_text(json.dumps(model, indent=2) + "\n")
    img.save(ASSETS / "textures/entity/series_7_doors.png")


main()
