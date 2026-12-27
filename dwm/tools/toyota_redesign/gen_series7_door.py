"""Series 7 interior police box doors, in neutral white.

- A wide white portal frame, 1 px proud of the wall, with thin grey Gallifreyan circles and arcs and darker
  grey returns. Its top band sits above the bank, in front of the wall block over the doors. The opening is square.
- A dark glossy tunnel: one angled wall per side (part rotation), narrowing towards the doors, with bold rounded
  horizontal ribs over a plain base with low light strips (emissive); a flat ribbed ceiling; a dark floor.
  About 11 px deep, so the open leaves tuck inside it.
- The lit POLICE PUBLIC CALL BOX sign over the doors, back to front as seen from inside (emissive).
- Leaves from the 2014 exterior door model (windows over three panels), scaled 2x and turned to face out; the
  exterior face keeps the exterior texture. The room face is white with frosted panes, thin grey
  glazing bars, a rim latch at the top of the centre join and the back of the phone cabinet.
- Dark wall panel either side of the frame, matching the room's wall panel block.

Model space matches TardisInteriorDoorShapes: x -16..32, y 0..48 (down), 3 blocks; z -8 is the room face.
Run from dwm/: python3 tools/toyota_redesign/gen_series7_door.py
"""
import json
import math
from pathlib import Path
from PIL import Image

ASSETS = Path("src/client/resources/assets/dwm")
ATLAS = 256        # model units of texture space
HI = 4             # texels per model unit in the saved PNG (the exterior texture is 4x too)
H = 48.0           # bank height in px: 3 blocks
CX = 8.0           # bank centre
LEAF_W = 10.0      # leaf width: the exterior leaf (5 px) at its 2x block scale
LEAF_TOP = 4.0     # leaf top, under the sign
DOOR_Z = 3.0       # room face of the closed leaves
CEIL = 0.25        # tunnel ceiling (y down): a flat ceiling just inside the bank
FLOOR = 47.5       # tunnel floor surface
MOUTH_HW = 14.5    # tunnel half width at the room face
BACK_HW = 12.0     # tunnel half width at the doors (open leaves sit at 10 .. 11.25)
FRAME_W = 5.0      # portal frame face width
FRAME_TOP = -5.0   # portal frame top band reaches above the bank
ROOM_Z = -8.0

# neutral whites and greys for the frame and leaves
WHITE = (240, 241, 243)
WHITE_EDGE = (196, 199, 204)
LINE_GREY = (122, 127, 135)
RETURN_GREY = (142, 147, 155)
DOOR = (222, 224, 227)
DOOR_L = (236, 237, 239)
DOOR_D = (186, 189, 194)
FROST = (255, 255, 255)
FROST_ALPHA = 240
GLASS = (70, 112, 126)
GLASS_ALPHA = 120
PLINTH = 2.25      # plain base under the ribs, so 15 whole ribs fit
STRIP = (255, 255, 255)
JOIN = (108, 112, 119)
RIB = ((156, 162, 164), (112, 118, 122), (78, 83, 88), (52, 56, 60), (32, 34, 38))
FLOOR_C = (58, 61, 66)
FLOOR_L = (70, 73, 78)
SIGN_BG = (16, 17, 21)
SIGN_EDGE = (30, 48, 88)
SIGN_TEXT = (246, 246, 240)

alloc = {}
cur = {"x": 0, "y": 0, "row": 0}
JOBS = []          # (uv, size, painter) painted at HI resolution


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


def float_faces(u, v, w, h, d):
    """Vanilla box UV with float sizes (ModelPart.Cube): west, north (-z, room), east, south (+z), down, up."""
    return {
        "west": (u, v + d, d, h), "north": (u + d, v + d, w, h), "east": (u + d + w, v + d, d, h),
        "south": (u + 2 * d + w, v + d, w, h), "down": (u + d, v, w, d), "up": (u + d + w, v, w, d),
    }


def cube(origin, size, key, painter, emissive=False, share=True):
    """A cube with its own texture block; painter(hi, faces, origin, size) paints it at HI resolution."""
    w, h, d = size
    fw, fh = 2 * (math.ceil(w) + math.ceil(d)) + 1, math.ceil(d) + math.ceil(h) + 1
    pos, fresh = place(key if share else f"{key}_{origin}_{size}", fw, fh)
    if fresh:
        JOBS.append((pos, size, origin, painter))
    out = {"uv": list(pos), "origin": [round(o, 3) for o in origin], "size": [round(s, 3) for s in size]}
    if emissive:
        out["emissive"] = True
    return out


def rect_px(rect):
    return tuple(round(v * HI) for v in rect)


def fill(hi, rect, colour, alpha=255):
    x, y, w, h = rect_px(rect)
    if w > 0 and h > 0:
        hi.paste(Image.new("RGBA", (w, h), colour + (alpha,)), (x, y))


def mix(a, b, t):
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))


# ---------------------------------------------------------------- painters

def solid(colour):
    def p(hi, fr, origin, size):
        for rect in fr.values():
            fill(hi, rect, colour)
    return p


# Gallifreyan line art in frame-face coordinates (model x, y): (cx, cy, radius) rings, drawn 1 texel wide.
RINGS = []
for side, x in ((-1, CX - MOUTH_HW - FRAME_W / 2), (1, CX + MOUTH_HW + FRAME_W / 2)):
    for k, y in enumerate((6.0, 17.0, 29.0, 40.0)):
        yy = y + (3.0 if side > 0 else 0.0)
        r = 1.7 if k % 2 == 0 else 1.25
        RINGS += [(x, yy, r), (x, yy, r * 0.55)]
        RINGS.append((x + side * 1.4, yy + 2.6, 0.45))
    # long arcs from circles centred off the face
    RINGS += [(x + side * 9.0, 22.0, 9.6), (x - side * 7.0, 36.0, 8.2), (x + side * 6.0, 4.0, 6.9)]
for x in (CX - 10.0, CX, CX + 10.0):
    RINGS += [(x, FRAME_TOP / 2 + CEIL / 2, 1.5), (x, FRAME_TOP / 2 + CEIL / 2, 0.8)]
RINGS += [(CX - 5.0, -9.0, 7.2), (CX + 5.0, -9.0, 7.2)]


def frame_face(hi, fr, origin, size):
    """White face, shading to grey at the outer edge, with thin grey rings and arcs; grey returns."""
    for name, rect in fr.items():
        if name != "north":
            fill(hi, rect, RETURN_GREY)
    x0, y0, w, h = rect_px(fr["north"])
    tile = Image.new("RGBA", (w, h))
    tp = tile.load()
    ox, oy = origin[0], origin[1]
    for i in range(w):
        for j in range(h):
            gx, gy = ox + (i + 0.5) / HI, oy + (j + 0.5) / HI
            # distance from the opening: 0 at the inner edge, 1 at the outer edge
            # the larger of the two distances, so the corners mitre
            t = max((CEIL - gy) / (CEIL - FRAME_TOP), (abs(gx - CX) - MOUTH_HW) / FRAME_W)
            c = mix(WHITE, WHITE_EDGE, max(0.0, min(1.0, t)) ** 1.6)
            in_ring = any(math.hypot(gx - cx, gy - cy) < r for (cx, cy, r) in RINGS if 1.2 < r < 2.0)
            for (cx, cy, r) in RINGS:
                if r > 5.0 and in_ring:
                    continue
                if abs(math.hypot(gx - cx, gy - cy) - r) < 0.13:
                    c = LINE_GREY
                    break
            if t > 0.93:
                c = RETURN_GREY
            tp[i, j] = c + (255,)
    hi.paste(tile, (x0, y0))


def ribbed(face_names, along):
    """Bold rounded ribs: horizontal bands ('h', for walls) or bands running front to back ('v', ceiling)."""
    pitch = 12   # texels: 3 px per rib

    def p(hi, fr, origin, size):
        for name, rect in fr.items():
            fill(hi, rect, RIB[3])
        for name in face_names:
            x0, y0, w, h = rect_px(fr[name])
            tile = Image.new("RGBA", (w, h))
            tp = tile.load()
            for i in range(w):
                for j in range(h):
                    if along == "h" and j >= h - round(PLINTH * HI):
                        tp[i, j] = RIB[1 if j == h - round(PLINTH * HI) else 3] + (255,)
                        continue
                    k = (j if along == "h" else i) % pitch
                    band = 0 if k < 2 else 1 if k < 5 else 2 if k < 8 else 3 if k < 10 else 4
                    tp[i, j] = RIB[band] + (255,)
            hi.paste(tile, (x0, y0))
    return p


def tunnel_floor(hi, fr, origin, size):
    for rect in fr.values():
        fill(hi, rect, FLOOR_C)
    x0, y0, w, h = rect_px(fr["up"])
    for i in range(0, w, 8):
        fill(hi, ((x0 + i) / HI, y0 / HI, 0.25, h / HI), FLOOR_L)
    # threshold plate across the mouth
    fill(hi, (x0 / HI, (y0 + h) / HI - 1.5, w / HI, 1.5), RIB[1])
    fill(hi, (x0 / HI, (y0 + h) / HI - 1.5, w / HI, 0.25), RIB[0])


WALL_PANEL = Image.open(ASSETS / "textures/block/toyota_wall_panel.png").convert("RGBA")


def wall_panel(hi, fr, origin, size):
    """The room's wall panel block texture, aligned to the block grid (1 texel per px, scaled to HI)."""
    for name, rect in fr.items():
        if name != "north":
            fill(hi, rect, WALL_PANEL.getpixel((1, 1))[:3])
    x0, y0, w, h = rect_px(fr["north"])
    tile = Image.new("RGBA", (w, h))
    tp = tile.load()
    for i in range(w):
        for j in range(h):
            gx, gy = origin[0] + (i + 0.5) / HI, origin[1] + (j + 0.5) / HI
            tp[i, j] = WALL_PANEL.getpixel((int(math.floor(gx + 16)) % 16, int(math.floor(gy)) % 16))
    hi.paste(tile, (x0, y0))


BIG = {  # 5 x 9
    "P": ["11110", "10001", "10001", "10001", "11110", "10000", "10000", "10000", "10000"],
    "O": ["01110", "10001", "10001", "10001", "10001", "10001", "10001", "10001", "01110"],
    "L": ["10000"] * 8 + ["11111"],
    "I": ["11111"] + ["00100"] * 7 + ["11111"],
    "C": ["01110", "10001", "10000", "10000", "10000", "10000", "10000", "10001", "01110"],
    "E": ["11111", "10000", "10000", "10000", "11110", "10000", "10000", "10000", "11111"],
    "B": ["11110", "10001", "10001", "10001", "11110", "10001", "10001", "10001", "11110"],
    "X": ["10001", "10001", "10001", "01010", "00100", "01010", "10001", "10001", "10001"],
}
SMALL = {  # 3 x 5
    "P": ["110", "101", "110", "100", "100"], "U": ["101", "101", "101", "101", "111"],
    "B": ["110", "101", "110", "101", "110"], "L": ["100", "100", "100", "100", "111"],
    "I": ["111", "010", "010", "010", "111"], "C": ["011", "100", "100", "100", "011"],
    "A": ["010", "101", "111", "101", "101"],
}


def text(tp, word, font, x, y, gap=1):
    for ch in word:
        rows = font[ch]
        for j, row in enumerate(rows):
            for i, bit in enumerate(row):
                if bit == "1":
                    tp[x + i, y + j] = SIGN_TEXT + (255,)
        x += len(rows[0]) + gap
    return x


def sign(hi, fr, origin, size):
    """POLICE PUBLIC CALL BOX on black with a navy edge, mirrored: it is read from inside the box."""
    for name, rect in fr.items():
        fill(hi, rect, SIGN_EDGE)
    x0, y0, w, h = rect_px(fr["north"])
    tile = Image.new("RGBA", (w, h), SIGN_EDGE + (255,))
    tp = tile.load()
    # the tunnel walls hide 2 columns at each end: the visible border is column 2, the field starts at 3
    for i in range(3, w - 3):
        for j in range(1, h - 1):
            tp[i, j] = SIGN_BG + (255,)
    big_w = lambda word: len(word) * 6 - 1
    small_w = lambda word: len(word) * 4 - 1
    gap = 5
    total = big_w("POLICE") + gap + small_w("PUBLIC") + gap + big_w("BOX")
    x = (w - total) // 2
    assert h == 15 and x >= 5, (w, h, x)
    text(tp, "POLICE", BIG, x, 3)
    x += big_w("POLICE") + gap
    text(tp, "PUBLIC", SMALL, x, 2)
    text(tp, "CALL", SMALL, x + (small_w("PUBLIC") - small_w("CALL")) // 2, 8)
    x += small_w("PUBLIC") + gap
    text(tp, "BOX", BIG, x, 3)
    lit = [(i, j) for i in range(w) for j in range(h) if tp[i, j][:3] == SIGN_TEXT]
    assert min(i for i, _ in lit) >= 4 and max(i for i, _ in lit) <= w - 5
    assert min(j for _, j in lit) == 2 and max(j for _, j in lit) == h - 3
    hi.paste(tile.transpose(Image.Transpose.FLIP_LEFT_RIGHT), (x0, y0))


def raised(colour, light, dark):
    def p(hi, fr, origin, size):
        for rect in fr.values():
            fill(hi, rect, dark)
        x, y, w, h = fr["north"]
        fill(hi, fr["north"], colour)
        fill(hi, (x, y, w, 0.25), light)
        fill(hi, (x, y, 0.25, h), light)
    return p


# ---------------------------------------------------------------- leaves from the exterior model

EXT_MODEL = ASSETS / "models/entity/tardis_2014.json"
EXT_TEXTURE = ASSETS / "textures/entity/tardis_2014.png"
EXT_TOP = 1.0      # exterior leaf top, absolute model y (y down, ground at 24)
SCALE = 2.0        # the exterior box renders at 2x: interior x/y = 2 x exterior

# Depth per exterior part kind, leaf-local z (0 = room face of the leaf, 1.25 = exterior face).
# Panels and panes are recessed from both faces so the leaf reads right from the room and from outside.
FRAME_UV = {(17, 0), (21, 0), (85, 52), (36, 52), (125, 41), (101, 52), (35, 52), (112, 52)}
FRAME_UV -= {(35, 52), (112, 52)}   # glazing bars: exterior face only (thin room bars are painted on the pane)
PANEL_UV = {(100, 41), (109, 41)}
GLASS_UV = {(118, 41)}
NOTICE_UV = (29, 52)
DEPTH = {"frame": (0.0, 1.25), "panel": (0.375, 0.5), "glass": (0.5, 0.25), "outer": (1.25, 0.25)}
EXT = Image.open(EXT_TEXTURE).convert("RGBA")
ES = EXT.size[0] // 128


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
    return "outer"   # handle, keyhole, notice, astragal, glazing bars: on the exterior face only


def put_ext(hi, rect, src_rect, alpha=None):
    x, y, w, h = rect_px(rect)
    if w <= 0 or h <= 0:
        return
    sx, sy, sw, sh = (round(v * ES) for v in src_rect)
    tile = EXT.crop((sx, sy, sx + max(sw, 1), sy + max(sh, 1))).resize((w, h), Image.NEAREST)
    if alpha is not None:
        tile.putalpha(alpha)
    hi.paste(tile, (x, y))


def leaf_painter(kind, c, dark=None):
    (eu, ev), (ew, eh, ed) = c["uv"], c["size"]
    src = float_faces(eu, ev, ew, eh, ed)

    def p(hi, fr, origin, size):
        # the exterior face: the exterior's own front (north) face, unchanged
        put_ext(hi, fr["south"], src["north"], alpha=150 if kind == "glass" else None)
        if kind == "outer":
            for name in ("west", "north", "east", "down", "up"):
                put_ext(hi, fr[name], src[name])
            return
        if kind == "glass":
            for name in ("west", "east", "down", "up"):
                fill(hi, fr[name], GLASS, GLASS_ALPHA)
            # room face: frosted, bright, with thin bars where the exterior's glazing bars are (3 x 2 panes)
            x, y, w, h = fr["north"]
            fill(hi, fr["north"], FROST, FROST_ALPHA)
            for fx in (0.75 / 2.75, 1.75 / 2.75):
                fill(hi, (x + w * fx, y, 0.5, h), DOOR_D)
            fill(hi, (x, y + h * (1.75 / 3.75), w, 0.5), DOOR_D)
            return
        if kind == "panel":
            x, y, w, h = fr["north"]
            fill(hi, fr["north"], DOOR)
            fill(hi, (x, y, w, 0.25), DOOR_L)
            fill(hi, (x, y, 0.25, h), DOOR_L)
            fill(hi, (x, y + h - 0.25, w, 0.25), DOOR_D)
            fill(hi, (x + w - 0.25, y, 0.25, h), DOOR_D)
        else:
            x, y, w, h = fr["north"]
            fill(hi, fr["north"], DOOR_L)
            if dark == "left":
                fill(hi, (x, y, 0.25, h), JOIN)
            if dark == "right":
                fill(hi, (x + w - 0.25, y, 0.25, h), JOIN)
        # edges: white on the room half, the exterior's own colour on the outer half
        for name in ("west", "east", "down", "up"):
            put_ext(hi, fr[name], src[name])
        half = 0.5
        for name in ("west", "east", "down", "up"):
            x, y, w, h = fr[name]
            if kind == "panel":
                fill(hi, fr[name], DOOR_D)
            elif name == "west":
                fill(hi, (x + w - half, y, half, h), DOOR_D)
            elif name == "east":
                fill(hi, (x, y, half, h), DOOR_D)
            else:
                fill(hi, (x, y + h - half, w, half), DOOR_D)
    return p


def leaf(mirror):
    """One leaf from the exterior model's door: Door1 <- LeftDoor, Door2 <- rightDoor, rotated 180 degrees about y
    (its exterior face now faces out of the TARDIS) and scaled 2x in x/y; cubes hinge-relative."""
    part = ext_doors()["rightDoor" if mirror else "LeftDoor"]
    px_, py_, pz_ = part["pivot"]
    hinge = CX + LEAF_W if mirror else CX - LEAF_W
    out = []
    notice = None
    for c in part["cubes"]:
        (ox, oy, oz), (sw, sh, sd) = c["origin"], c["size"]
        k = kind_of(c)
        ax1 = px_ + ox + sw
        x0 = CX - SCALE * ax1                      # 180 degree yaw mirrors x about the bank centre
        y0 = LEAF_TOP + SCALE * (py_ + oy - EXT_TOP)
        z0, d = DEPTH[k]
        size = (SCALE * sw, SCALE * sh, d)
        dark = None
        if k == "frame" and size[1] > 40:     # full-height stiles: a shadow line at the join and at the hinge
            dark = "left" if min(abs(x0 - CX), abs(x0 - CX + LEAF_W)) < 0.01 else "right"
        out.append(cube((x0 - hinge, y0, z0), size, f"leaf_{k}_{c['uv'][0]}_{c['uv'][1]}_{size}_{dark}",
                        leaf_painter(k, c, dark)))
        if tuple(c["uv"]) == NOTICE_UV:
            notice = (x0 - hinge, y0, size)
    if notice:
        # the back of the phone cabinet, behind the exterior notice, with a small dark knob
        nx, ny, (nw, nh, _) = notice
        out.append(cube((nx + 0.25, ny + 0.25, -0.5), (nw - 0.5, nh - 0.5, 0.5), "phone_cabinet",
                        raised(DOOR, DOOR_L, DOOR_D)))
        out.append(cube((nx + nw / 2 - 0.5, ny + nh / 2 - 0.5, -0.75), (1.0, 1.0, 0.25), "phone_knob",
                        solid((60, 64, 70))))
        # rim latch on the top rail, at the centre join (the hinge is 10 px from the join)
        join = LEAF_W if not mirror else -LEAF_W
        lx = join + (0.25 if join < 0 else -1.75)
        out.append(cube((lx, LEAF_TOP + 0.5, -0.75), (1.5, 2.5, 0.75), "rim_latch", raised((70, 72, 76), (110, 112, 116), (40, 42, 46))))
    return out


# ---------------------------------------------------------------- model

def main():
    jambs = []
    depth = DOOR_Z - ROOM_Z
    angle = math.degrees(math.atan2(MOUTH_HW - BACK_HW, depth))
    length = math.hypot(depth, MOUTH_HW - BACK_HW) + 0.6
    wall_h = FLOOR - CEIL
    children = []
    # angled tunnel walls: hinged at the mouth corners, turned inwards; ribs on the inner face
    for sign_, name in ((-1, "tunnel_left"), (1, "tunnel_right")):
        x_out = -1.0 if sign_ < 0 else 0.0
        inner = "east" if sign_ < 0 else "west"
        children.append({
            "name": name, "pivot": [CX + sign_ * MOUTH_HW, 0.0, ROOM_Z], "rotation": [0.0, -sign_ * angle, 0.0],
            "cubes": [cube((x_out, CEIL, 0.0), (1.0, wall_h, length), f"{name}_wall", ribbed([inner], "h")),
                      cube((0.0 if sign_ < 0 else -0.5, FLOOR - 1.0, 0.5), (0.5, 0.5, 9.5), "foot_light",
                           solid(STRIP), emissive=True)],
        })
    # flat ribbed ceiling and dark floor (the walls hide whatever runs past them at the back)
    jambs.append(cube((CX - MOUTH_HW, CEIL - 1.0, ROOM_Z), (2 * MOUTH_HW, 1.0, depth), "ceiling", ribbed(["down"], "v")))
    jambs.append(cube((CX - MOUTH_HW, FLOOR, ROOM_Z), (2 * MOUTH_HW, H - FLOOR, depth), "floor", tunnel_floor))
    # the box's door posts either side of the leaves, and the lit sign over them
    post_z, post_d = DOOR_Z - 0.25, 1.75
    for sign_ in (-1, 1):
        x0 = CX - BACK_HW - 0.5 if sign_ < 0 else CX + LEAF_W
        jambs.append(cube((x0, CEIL, post_z), (BACK_HW + 0.5 - LEAF_W, FLOOR - CEIL, post_d), "door_post",
                          raised(DOOR_D, DOOR, JOIN)))
    jambs.append(cube((CX - BACK_HW - 0.5, CEIL, post_z - 0.01), (2 * BACK_HW + 1.0, LEAF_TOP - CEIL, post_d),
                      "sign", sign, emissive=True))
    # portal frame, 1 px proud of the wall: two sides and a top band above the bank
    fz = ROOM_Z - 1.0
    for sign_ in (-1, 1):
        x0 = CX - MOUTH_HW - FRAME_W if sign_ < 0 else CX + MOUTH_HW
        jambs.append(cube((x0, CEIL, fz), (FRAME_W, H - CEIL, 1.0), "frame_side", frame_face, share=False))
    jambs.append(cube((CX - MOUTH_HW - FRAME_W, FRAME_TOP, fz), (2 * (MOUTH_HW + FRAME_W), CEIL - FRAME_TOP, 1.0),
                      "frame_top", frame_face, share=False))
    # dark wall panel either side of the frame
    for sign_ in (-1, 1):
        x0 = -16.0 if sign_ < 0 else CX + MOUTH_HW + FRAME_W
        w = (CX - MOUTH_HW - FRAME_W) + 16.0 if sign_ < 0 else 32.0 - x0
        jambs.append(cube((x0, 0.0, ROOM_Z), (w, H, 1.0), "wall", wall_panel, share=False))

    def door(name, pivot_x, cubes):
        return {"name": name, "pivot": [pivot_x, 0.0, DOOR_Z], "cubes": cubes}

    model = {
        "credit": "Series 7 interior doors (gen_series7_door.py)",
        "texture_width": ATLAS, "texture_height": ATLAS,
        "texture": "dwm:textures/entity/series_7_doors.png",
        "parts": [
            {"name": "frame", "pivot": [0.0, 0.0, 0.0], "cubes": [], "children": [door("Door1", CX - LEAF_W, leaf(False))]},
            {"name": "frame2", "pivot": [0.0, 0.0, 0.0], "cubes": [], "children": [door("Door2", CX + LEAF_W, leaf(True))]},
            {"name": "jambs", "cubes": jambs, "children": children},
        ],
        "animation": {"bindings": [
            {"part": "frame/Door1", "channel": "rot_y", "value": "door_progress * 90"},
            {"part": "frame2/Door2", "channel": "rot_y", "value": "-door_progress * 90"},
        ]},
    }
    (ASSETS / "models/entity/series_7_interior_door.json").write_text(json.dumps(model, indent=2) + "\n")
    hi = Image.new("RGBA", (ATLAS * HI, ATLAS * HI), (0, 0, 0, 0))
    for (u, v), size, origin, painter in JOBS:
        painter(hi, float_faces(u, v, *size), origin, size)
    hi.save(ASSETS / "textures/entity/series_7_doors.png")


def frame_block_texture():
    """The Toyota door frame block: the portal's white face with grey rings, for builders extending the frame."""
    img = Image.new("RGBA", (16, 16), WHITE + (255,))
    p = img.load()
    for i in range(16):
        for j in range(16):
            d = math.hypot(i - 7.5, j - 7.5)
            if abs(d - 5.0) < 0.5 or abs(d - 2.5) < 0.45 or abs(math.hypot(i + 4, j - 18) - 13.5) < 0.5:
                p[i, j] = LINE_GREY + (255,)
            elif i in (0, 15) or j in (0, 15):
                p[i, j] = WHITE_EDGE + (255,)
    img.save(ASSETS / "textures/block/toyota_door_frame.png")


main()
frame_block_texture()
