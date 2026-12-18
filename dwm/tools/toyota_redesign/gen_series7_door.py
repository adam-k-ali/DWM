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


EXT_MODEL = ASSETS / "models/entity/tardis_2014.json"
EXT_TEXTURE = ASSETS / "textures/entity/tardis_2014.png"
HI = 4             # texels per model unit in the saved PNG (the exterior texture is 4x too)
EXT_TOP = 1.0      # exterior leaf top, absolute model y (y down, ground at 24)
SCALE = 2.0        # the exterior box renders at 2x: interior x/y = 2 x exterior
LEAF_JOBS = []     # (cube uv, size, kind, exterior cube) painted at HI resolution after the 1x atlas

# Depth per exterior part kind, interior z (0 = room face of the leaf, 1.25 = exterior face).
# The exterior panels and panes are sunk only from the front; inside they would stand proud.
# Here they are recessed from both faces so the leaf reads right from the room and from outside.
FRAME_UV = {(17, 0), (21, 0), (85, 52), (36, 52), (125, 41), (101, 52), (35, 52), (112, 52)}
PANEL_UV = {(100, 41), (109, 41)}
GLASS_UV = {(118, 41)}
DEPTH = {"frame": (0.0, 1.25), "panel": (0.375, 0.5), "glass": (0.5, 0.25), "outer": (1.25, 0.25)}


def ext_doors():
    m = json.loads(EXT_MODEL.read_text())
    return {p["name"]: p for p in m["parts"] if p["name"] in ("LeftDoor", "rightDoor")}


def kind_of(c):
    uv = tuple(c["uv"])
    if uv in FRAME_UV:
        return "frame"
    if uv in PANEL_UV:
        return "panel"
    if uv in GLASS_UV:
        return "glass"
    return "outer"   # handle, keyhole, notice, astragal: on the exterior face only


def leaf(mirror):
    """One leaf from the exterior model's door: Door1 <- LeftDoor, Door2 <- rightDoor, rotated 180 degrees about y
    (its exterior face now faces out of the TARDIS) and scaled 2x in x/y; cubes hinge-relative."""
    part = ext_doors()["rightDoor" if mirror else "LeftDoor"]
    px_, py_, pz_ = part["pivot"]
    hinge = CX + LEAF_W if mirror else CX - LEAF_W
    L = []
    for c in part["cubes"]:
        (ox, oy, oz), (sw, sh, sd) = c["origin"], c["size"]
        k = kind_of(c)
        ax0, ax1 = px_ + ox, px_ + ox + sw
        x0 = CX - SCALE * ax1                      # 180 degree yaw mirrors x about the bank centre
        y0 = LEAF_TOP + SCALE * (py_ + oy - EXT_TOP)
        z0, d = DEPTH[k]
        size = (SCALE * sw, SCALE * sh, d)
        key = f"leaf_{c['uv'][0]}_{c['uv'][1]}_{size}"
        pos, fresh = place(key, 2 * (math.ceil(size[0]) + math.ceil(d)) + 1, math.ceil(d) + math.ceil(size[1]) + 1)
        if fresh:
            LEAF_JOBS.append((pos, size, k, c))
        L.append({"uv": list(pos), "origin": [round(x0 - hinge, 3), round(y0, 3), z0], "size": [round(v, 3) for v in size]})
    return L


def float_faces(u, v, w, h, d):
    """Vanilla box UV with float sizes (ModelPart.Cube): west, north (-z, room), east, south (+z, exterior), down, up."""
    return {
        "west": (u, v + d, d, h), "north": (u + d, v + d, w, h), "east": (u + d + w, v + d, d, h),
        "south": (u + 2 * d + w, v + d, w, h), "down": (u + d, v, w, d), "up": (u + d + w, v, w, d),
    }


def paint_leaves(hi):
    """Paint the leaf cubes at HI texels per unit: exterior face from the 2014 exterior texture, room face pale."""
    ext = Image.open(EXT_TEXTURE).convert("RGBA")
    es = ext.size[0] // 128

    def put(rect, src_rect=None, colour=None, alpha=None, bevel=None):
        x, y, w, h = (round(v * HI) for v in rect)
        if w <= 0 or h <= 0:
            return
        if src_rect is not None:
            sx, sy, sw, sh = (round(v * es) for v in src_rect)
            tile = ext.crop((sx, sy, sx + max(sw, 1), sy + max(sh, 1))).resize((w, h), Image.NEAREST)
            if alpha is not None:
                tile.putalpha(alpha)
            hi.paste(tile, (x, y))
            return
        tile = Image.new("RGBA", (w, h), colour + ((255 if alpha is None else alpha),))
        if bevel:
            light, dark = bevel
            for i in range(w):
                tile.putpixel((i, 0), light + (255,))
                tile.putpixel((i, h - 1), dark + (255,))
            for j in range(h):
                tile.putpixel((0, j), light + (255,))
                tile.putpixel((w - 1, j), dark + (255,))
        hi.paste(tile, (x, y))

    for (u, v), (w, h, d), k, c in LEAF_JOBS:
        mine = float_faces(u, v, w, h, d)
        (eu, ev), (ew, eh, ed) = c["uv"], c["size"]
        src = float_faces(eu, ev, ew, eh, ed)
        glass_a = 150 if k == "glass" else None
        # the exterior face: the exterior's own front (north) face, unchanged
        put(mine["south"], src_rect=src["north"], alpha=glass_a)
        if k == "outer":
            for name in ("west", "north", "east", "down", "up"):
                put(mine[name], src_rect=src[name])
            continue
        if k == "glass":
            for name in ("west", "north", "east", "down", "up"):
                put(mine[name], colour=GLASS, alpha=GLASS_ALPHA)
            continue
        room = DOOR if k == "panel" else DOOR_L
        put(mine["north"], colour=room, bevel=(DOOR_L, DOOR_D) if k == "panel" else None)
        for name in ("west", "east", "down", "up"):
            put(mine[name], colour=DOOR_D)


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
    hi = img.resize((ATLAS * HI, ATLAS * HI), Image.NEAREST)
    paint_leaves(hi)
    hi.save(ASSETS / "textures/entity/series_7_doors.png")


main()
