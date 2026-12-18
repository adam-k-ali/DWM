"""Series 7 interior police box doors: a narrow mint frame, a deep dark corrugated tunnel, and mint-white doors.

Door proportions come from the Series 7 exterior (tall narrow leaves, 2 x 7 px by ~30 px in a 2 block bank);
the panes and panels are rebuilt larger for the interior side.
Model space matches TardisInteriorDoorShapes: x -16..32, y 0..48 (down), 3 blocks, z -8 (room face) .. 1.2.
Run from dwm/: python3 tools/toyota_redesign/gen_series7_door.py
"""
import json
import math
from pathlib import Path
from PIL import Image

ASSETS = Path("src/client/resources/assets/dwm")
ATLAS = 256
LEAF_W = 10.0      # leaf width: the exterior leaf (5 px) rendered at its 2x block scale
LEAF_TOP = 4.0     # leaf top, just under the arch
H = 48.0           # bank height in px: 3 blocks (Series 7 is a taller block than the classic 2-block door)
LEAF_H = 43.5      # leaf height (exterior leaf 22 px at 2x = 44; bottom at 47.5)
CX = 8.0           # bank centre

MINT = (206, 226, 216)
MINT_D = (160, 192, 178)
MINT_L = (230, 242, 235)
DOOR = (222, 236, 228)
DOOR_L = (240, 248, 243)
DOOR_D = (196, 214, 204)
GLASS = (70, 112, 126)
GLASS_L = (138, 178, 190)
DARK = (50, 54, 58)
DARK_L = (72, 76, 80)
STEP = (176, 182, 180)
WALL = (218, 220, 208)
WALL_L = (186, 190, 176)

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


def faces(u, v, w, h, d):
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
        painter(faces(pos[0], pos[1], w, h, d))
    return {"uv": list(pos), "origin": [round(o, 3) for o in origin], "size": [round(s, 3) for s in size]}


def solid(base, front=None):
    def p(fr):
        for rect in fr.values():
            fill(*rect, base)
        if front:
            fill(*fr["front"], front)
    return p


def swirl(fr):
    """Mint moulding with a faint swirl, on the room-facing face."""
    for rect in fr.values():
        fill(*rect, MINT)
    x, y, w, h = fr["front"]
    for i in range(w):
        for j in range(h):
            v = math.sin((i * 0.9 + j * 0.35)) + math.sin(j * 0.8 - i * 0.2)
            if v > 1.2:
                px[x + i, y + j] = MINT_D + (255,)
            elif v < -1.4:
                px[x + i, y + j] = MINT_L + (255,)


def wall_panel(fr):
    for rect in fr.values():
        fill(*rect, WALL)
    x, y, w, h = fr["front"]
    fill(x, y, w, 1, WALL_L)
    fill(x, y + h - 1, w, 1, WALL_L)
    fill(x, y, 1, h, WALL_L)
    fill(x + w - 1, y, 1, h, WALL_L)


GLASS_ALPHA = 120


def fill_a(x, y, w, h, c, a):
    for i in range(int(x), int(x + w)):
        for j in range(int(y), int(y + h)):
            if 0 <= i < ATLAS and 0 <= j < ATLAS:
                px[i, j] = c + (a,)


def tunnel(fr):
    """Dark grey with fine horizontal corrugation on every side face."""
    for name, rect in fr.items():
        fill(*rect, DARK)
        if name in ("left", "front", "right", "back"):
            x, y, w, h = rect
            for j in range(0, h, 2):
                fill(x, y + j, w, 1, DARK_L)


def glass(fr):
    """Translucent pane: every face see-through, a brighter diagonal glint on the room-facing face."""
    for rect in fr.values():
        fill_a(*rect, GLASS, GLASS_ALPHA)
    x, y, w, h = fr["front"]
    for k in range(min(w, h)):
        px[x + k, y + h - 1 - k] = GLASS_L + (170,)


def panel(fr):
    for rect in fr.values():
        fill(*rect, DOOR_D)
    x, y, w, h = fr["front"]
    fill(x, y, w, h, DOOR)
    fill(x, y, w, 1, DOOR_L)
    fill(x, y, 1, h, DOOR_L)


def leaf(mirror):
    """One leaf, hinge at its pivot; cubes hinge-relative. mirror=True extends towards -x."""
    L = []

    fx, fy = LEAF_W / 7.0, LEAF_H / 29.9

    def add(x, y, z, w, h, d, key, painter):
        x, w = x * fx, w * fx
        y, h = LEAF_TOP + (y - 1.1) * fy, h * fy
        ox = -(x + w) if mirror else x
        L.append(cube((ox, y, z), (w, h, d), key, painter))

    top, hgt = 1.1, 29.9
    add(0, top, 0.0, 7, hgt, 1.2, "slab", solid(DOOR))
    # raised frame towards the room
    add(0, top, -0.8, 1, hgt, 0.8, "stile", solid(DOOR_L))
    add(6, top, -0.8, 1, hgt, 0.8, "stile", solid(DOOR_L))
    for ry in (top, 12.0, 22.0, 29.5):
        add(1, ry, -0.8, 5, 1.4 if ry != 29.5 else 1.5, 0.8, "rail", solid(DOOR_L))
    # four panes with glazing bars
    for (px_, py_) in ((1.0, 2.6), (3.9, 2.6), (1.0, 7.5), (3.9, 7.5)):
        add(px_, py_, -0.2, 2.1, 4.0, 0.4, "pane", glass)
    add(3.1, 2.5, -0.6, 0.8, 9.8, 0.6, "mullion_v", solid(DOOR_L))
    add(1, 6.7, -0.6, 5, 0.8, 0.6, "mullion_h", solid(DOOR_L))
    # two large raised lower panels
    add(1.5, 14.0, -0.6, 4, 7.0, 0.6, "panel", panel)
    add(1.5, 23.5, -0.6, 4, 5.4, 0.6, "panel_b", panel)
    return L


def main():
    jambs = []
    ARCH = (0.62, 0.86, 1.0)      # arch row half widths as a fraction of the opening (rows y 2..5)
    HW = (14.0, 13.0, 12.0, 11.0)     # tunnel half width per segment, front to back
    ZS = (-7.0, -5.25, -3.5, -1.75, 0.0)

    def row_cubes(zlo, zhi, hw, key):
        out = []
        for r, frac in enumerate(ARCH):
            aw = hw * frac
            for sign in (-1, 1):
                w = hw + 1 - aw
                x0 = CX - hw - 1 if sign < 0 else CX + aw
                out.append(cube((x0, 2 + r, zlo), (w, 1, zhi - zlo), f"{key}_arch{r}_{hw}", tunnel))
        return out

    F = 17.0   # frame outer half width
    # mint moulded frame at the room face, arched
    for r, frac in enumerate(ARCH):
        aw = HW[0] * frac
        for sign in (-1, 1):
            x0 = CX - F if sign < 0 else CX + aw
            jambs.append(cube((x0, 2 + r, -8), (F - aw, 1, 1), f"frame_arch{r}", swirl))
    jambs.append(cube((CX - F, 0, -8), (2 * F, 2, 1), "frame_top", swirl))
    for sign in (-1, 1):
        x0 = CX - F if sign < 0 else CX + HW[0]
        jambs.append(cube((x0, 5, -8), (F - HW[0], H - 5, 1), "frame_side", swirl))
    # plain wall either side so the 3 wide bank reads as a doorway in a wall
    jambs.append(cube((-16, 0, -8), (CX - F + 16, H, 8), "wall_fill_a", wall_panel))
    jambs.append(cube((CX + F, 0, -8), (32 - CX - F, H, 8), "wall_fill_a", wall_panel))
    jambs.append(cube((CX - F, 0, -7), (2, H, 7), "wall_fill_b", wall_panel))
    jambs.append(cube((CX + F - 2, 0, -7), (2, H, 7), "wall_fill_b", wall_panel))
    # dark corrugated tunnel, narrowing towards the doors in four steps
    for k, hw in enumerate(HW):
        zlo, zhi = ZS[k], ZS[k + 1]
        for sign in (-1, 1):
            x0 = CX - hw - 1 if sign < 0 else CX + hw
            jambs.append(cube((x0, 5, zlo), (1, H - 6, zhi - zlo), f"tunnel_wall_{k}", tunnel))
        jambs.extend(row_cubes(zlo, zhi, hw, f"seg{k}"))
        jambs.append(cube((CX - hw, H - 1, zlo), (2 * hw, 1, zhi - zlo), f"threshold_{k}", solid(STEP)))
    def door(name, pivot_x, cubes):
        return {"name": name, "pivot": [pivot_x, 0.0, 0.0], "cubes": cubes}

    model = {
        "credit": "Series 7 interior doors (gen_series7_door.py)",
        "texture_width": ATLAS, "texture_height": ATLAS,
        "texture": "dwm:textures/entity/series_7_doors.png",
        "parts": [
            {"name": "frame", "pivot": [0.0, 0.0, 0.0], "cubes": [], "children": [door("Door1", CX - LEAF_W, leaf(False))]},
            {"name": "frame2", "pivot": [0.0, 0.0, 0.0], "cubes": [], "children": [door("Door2", CX + LEAF_W, leaf(True))]},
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
