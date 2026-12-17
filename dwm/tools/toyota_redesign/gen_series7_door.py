"""Series 7 interior police box doors: model JSON + texture (no classic geometry reused).

Model space matches TardisInteriorDoorShapes: x -16..32, y 0..32 (down), z -8 (room face) .. 1.2.
Run from dwm/: python3 tools/toyota_redesign/gen_series7_door.py
"""
import json
from pathlib import Path
from PIL import Image

ASSETS = Path("src/client/resources/assets/dwm")
ATLAS = 128

CREAM = (228, 233, 224)
CREAM_D = (205, 212, 202)
CREAM_L = (243, 246, 240)
MINT = (190, 216, 204)
MINT_D = (150, 184, 170)
GLASS = (56, 94, 110)
GLASS_L = (112, 152, 168)
RIB_D = (30, 64, 58)
RIB_L = (54, 108, 94)

img = Image.new("RGBA", (ATLAS, ATLAS), (0, 0, 0, 0))
px = img.load()
alloc = {}
cursor = {"x": 0, "y": 0, "row": 0}


def fill(x, y, w, h, c):
    for i in range(x, x + w):
        for j in range(y, y + h):
            px[i, j] = c + (255,)


def place(key, w, h, d):
    """Atlas origin for a box footprint; identical keys share one region."""
    if key in alloc:
        return alloc[key], False
    fw, fh = 2 * (w + d), d + h
    if cursor["x"] + fw > ATLAS:
        cursor["x"] = 0
        cursor["y"] += cursor["row"]
        cursor["row"] = 0
    pos = (cursor["x"], cursor["y"])
    assert pos[1] + fh <= ATLAS, key
    cursor["x"] += fw
    cursor["row"] = max(cursor["row"], fh)
    alloc[key] = pos
    return pos, True


def faces(u, v, w, h, d):
    return {
        "top": (u + d, v, w, d),
        "bottom": (u + d + w, v, w, d),
        "left": (u, v + d, d, h),
        "front": (u + d, v + d, w, h),
        "right": (u + d + w, v + d, d, h),
        "back": (u + 2 * d + w, v + d, w, h),
    }


def cube(origin, size, key, base, painter=None):
    w, h, d = size
    pos, fresh = place(key, w, h, d)
    if fresh:
        fr = faces(pos[0], pos[1], w, h, d)
        for f in fr.values():
            fill(*f, base)
        if painter:
            painter(fr)
    return {"uv": list(pos), "origin": list(origin), "size": list(size)}


def window_painter(fr):
    x, y, w, h = fr["front"]
    # leaf front: 16 wide x 29 tall (y 3..32). Glass cells above the sill rail (y 5..13).
    for (u0, u1) in ((2, 7), (9, 14)):
        fill(x + u0, y + 2, u1 - u0, 8, GLASS)
        for k in range(min(u1 - u0, 8)):  # soft diagonal reflection
            for j in (0, 1):
                if 0 <= k + j < 8 and u0 + k < u1:
                    px[x + u0 + k, y + 2 + (7 - k) + 0 if (7 - k) < 8 else y + 2] = GLASS_L + (255,)
    # recessed lower panels
    for (u0, u1) in ((2, 7), (9, 14)):
        fill(x + u0, y + 12, u1 - u0, 7, CREAM_D)
        fill(x + u0, y + 21, u1 - u0, 6, CREAM_D)


def rib_painter(fr):
    for name in ("left", "right"):
        x, y, w, h = fr[name]
        for i in range(w):
            fill(x + i, y, 1, h, RIB_D if i % 2 == 0 else RIB_L)
    x, y, w, h = fr["bottom"]
    for i in range(w):
        fill(x + i, y, 1, h, RIB_D if i % 2 == 0 else RIB_L)


def surround_painter(fr):
    for name, (x, y, w, h) in fr.items():
        fill(x, y, w, 1, MINT_D)
        fill(x, y + h - 1, w, 1, MINT_D)


def soffit_painter(fr):
    x, y, w, h = fr["bottom"]
    for i in range(w):
        fill(x + i, y, 1, h, RIB_D if i % 2 == 0 else RIB_L)


def leaf(x0):
    """One door leaf, hinge pivot at its outer edge. x0 = absolute left edge (leaf is 16 wide)."""
    cubes = []
    z0 = -0.8
    # slab (leaf body): same key for both leaves
    cubes.append(cube((0, 3, z0), (16, 29, 2), "slab", CREAM, window_painter))
    # raised frame on the room side (z -1.8..-0.8), all share keys
    rz = z0 - 1.0
    for sx in (0, 7, 14):
        cubes.append(cube((sx, 3, rz), (2, 29, 1), "stile", CREAM_L))
    for ry in (3, 13, 22, 30):
        cubes.append(cube((0, ry, rz), (16, 2, 1), "rail", CREAM_L))
    cubes.append(cube((2, 8, rz), (5, 1, 1), "bar", CREAM_L))
    cubes.append(cube((9, 8, rz), (5, 1, 1), "bar", CREAM_L))
    return cubes


def main():
    jambs = []
    # room-face surround
    jambs.append(cube((-16, 0, -8), (7, 32, 2), "surround_side", MINT, surround_painter))
    jambs.append(cube((25, 0, -8), (7, 32, 2), "surround_side", MINT, surround_painter))
    jambs.append(cube((-9, 0, -8), (34, 3, 2), "lintel", MINT, surround_painter))
    # ribbed alcove: walls and soffit between the surround and the leaves
    jambs.append(cube((-9, 0, -6), (1, 32, 7), "rib_wall", RIB_D, rib_painter))
    jambs.append(cube((24, 0, -6), (1, 32, 7), "rib_wall", RIB_D, rib_painter))
    jambs.append(cube((-8, 0, -6), (32, 3, 7), "soffit", RIB_D, soffit_painter))

    def part(name, pivot, cubes, children=None):
        p = {"name": name, "pivot": pivot, "cubes": cubes}
        if children:
            p["children"] = children
        return p

    # leaves: hinge pivots at the outer edges, z through the slab centre
    leaf_a = leaf(-8)
    leaf_b = leaf(8)
    door_a = part("Door1", [-8.0, 0.0, 0.2], [dict(c, origin=[c["origin"][0], c["origin"][1], c["origin"][2] - 0.2]) for c in leaf_a])
    door_b = part("Door2", [8.0, 0.0, 0.2], [dict(c, origin=[c["origin"][0], c["origin"][1], c["origin"][2] - 0.2]) for c in leaf_b])
    # leaf cubes were authored at x 0..16 relative to the hinge for A; B hinges on its right edge
    door_b["pivot"] = [24.0, 0.0, 0.2]
    door_b["cubes"] = [dict(c, origin=[c["origin"][0] - 16, c["origin"][1], c["origin"][2] - 0.2]) for c in leaf_b]
    door_a["cubes"] = [dict(c, origin=[c["origin"][0], c["origin"][1], c["origin"][2] - 0.2]) for c in leaf_a]
    door_a["pivot"] = [-8.0, 0.0, 0.2]

    model = {
        "credit": "Series 7 police box doors, seen from inside (generated by gen_series7_door.py)",
        "texture_width": ATLAS,
        "texture_height": ATLAS,
        "texture": "dwm:textures/entity/series_7_doors.png",
        "parts": [
            {"name": "frame", "pivot": [0.0, 0.0, 0.0], "cubes": [], "children": [door_a]},
            {"name": "frame2", "pivot": [0.0, 0.0, 0.0], "cubes": [], "children": [door_b]},
            {"name": "jambs", "cubes": jambs},
        ],
        "animation": {
            "bindings": [
                {"part": "frame/Door1", "channel": "rot_y", "value": "door_progress * 90"},
                {"part": "frame2/Door2", "channel": "rot_y", "value": "-door_progress * 90"},
            ]
        },
    }
    (ASSETS / "models/entity/series_7_interior_door.json").write_text(json.dumps(model, indent=2) + "\n")
    img.save(ASSETS / "textures/entity/series_7_doors.png")


main()
