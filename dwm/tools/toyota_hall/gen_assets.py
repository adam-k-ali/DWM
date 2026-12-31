#!/usr/bin/env python3
"""Writes the Toyota hallway block textures, models, blockstates and item definitions.

Offline helper (needs Pillow). Run from the repo root: python3 dwm/tools/toyota_hall/gen_assets.py

The hallway is one cross-section, measured in pixels (16 = one block) as (half-width from the centre line, height above
the floor). Walls fill the block columns 32..48 px out, four rows high; the doorway frame and rib live in those same
columns plus the four ceiling blocks between them, and hang into the 4 x 4 opening, which stays free of blocks.
Models are authored for facing=south: a wall's back is z = 16, a frame hugs z = 16. ToyotaHallShapes.java holds the
same two profiles for collision.
"""
import json
import math
import random
from pathlib import Path

from PIL import Image

ASSETS = Path("dwm/src/client/resources/assets/dwm")
FRAME = [(20, 0), (26, 20), (17, 48), (13, 53.5), (8, 55), (0, 55)]
WALL = [(30, 0), (38, 20), (28, 52), (20.8, 64)]
CEILING_Y = 62
HEADER_Y = 48  # below this the frame belongs to the jambs, above it to the header
LIP_INSET = 2
LIGHT_GAP = .05  # faces on a block's edge take the light of the block beyond, black if that is solid, so frames stop just short
FACES = {"west": (0, 0), "east": (0, 1), "down": (1, 0), "up": (1, 1), "north": (2, 0), "south": (2, 1)}
YAW = {"south": 0, "west": 90, "north": 180, "east": 270}


# ---- textures ----

def rgb(s):
    return tuple(int(s[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


def brushed(colours, seed, horizontal=True):
    """Short runs of three close tones: smooth metal rather than noise."""
    rnd = random.Random(seed)
    im = Image.new("RGBA", (16, 16))
    for a in range(16):
        b = 0
        while b < 16:
            n = rnd.choice([3, 4, 5, 6, 8])
            c = rgb(rnd.choices(colours, (.62, .24, .14))[0])
            for k in range(b, min(16, b + n)):
                im.putpixel((k, a) if horizontal else (a, k), c)
            b += n
    return im


def textures():
    wall = ["#455162", "#495567", "#414d5e"]
    floor = brushed(["#515b69", "#56606e", "#4d5664"], 11)
    for i in range(16):
        floor.putpixel((i, 15), rgb("#454e5b"))
        floor.putpixel((0, i), rgb("#454e5b"))
    for i in range(1, 16):
        floor.putpixel((i, 0), rgb("#606b7a"))
    bulkhead = brushed(wall, 17, False)
    for i in range(16):
        for xy, c in (((i, 0), "#5b697c"), ((0, i), "#5b697c"), ((i, 15), "#34404f"), ((15, i), "#34404f")):
            bulkhead.putpixel(xy, rgb(c))
    for i in range(3, 13):
        for xy, c in (((i, 3), "#34404f"), ((3, i), "#34404f"), ((i, 12), "#5b697c"), ((12, i), "#5b697c")):
            bulkhead.putpixel(xy, rgb(c))
    pipe = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            pipe.putpixel((x, y), rgb(["#556275", "#7d8ca0", "#8a99ac", "#647387"][y % 4]))
    floor.save(ASSETS / "textures/block/toyota_floor_plate.png")  # shared with the console room: plate, stairs, slab, grille sides
    return {
        "wall": brushed(wall, 3),
        "frame": brushed(["#5b697c", "#617084", "#576478"], 5, False),
        "frame_lip": brushed(["#7d8ca0", "#8a99ac", "#728195"], 7),
        "ceiling": brushed(["#3b4757", "#404c5d", "#374352"], 13),
        "bulkhead": bulkhead,
        "pipe": pipe,
        "lamp": Image.new("RGBA", (16, 16), rgb("#ffffff")),
        "lamp_surround": Image.new("RGBA", (16, 16), rgb("#252d38")),
        "hole": Image.new("RGBA", (16, 16), rgb("#141920")),
    }


# ---- elements ----

def r(v):
    v = round(v, 4)
    return int(v) if v == int(v) else v


def element(a, b, tex, faces, cull=(), rotation=None, light=0):
    """A box with explicit UVs: position-mapped so neighbouring boxes line up, always inside the sprite."""
    lo = [min(p, q) for p, q in zip(a, b)]
    hi = [max(p, q) for p, q in zip(a, b)]
    out = {"from": [r(v) for v in lo], "to": [r(v) for v in hi]}
    if rotation:
        origin, axis, angle = rotation
        out["rotation"] = {"origin": [r(v) for v in origin], "axis": axis, "angle": r(angle)}
    if light:
        out["shade"] = False
        out["light_emission"] = light
    out["faces"] = {}
    for f in faces:
        axis = FACES[f][0]
        ua, va = {0: (2, 1), 1: (0, 2), 2: (0, 1)}[axis]
        uv = [0, 0, 0, 0]
        for i, ax in ((0, ua), (1, va)):
            size = min(16, hi[ax] - lo[ax])
            start = lo[ax] % 16
            if start + size > 16:
                start = 16 - size
            if i == 1 and axis != 1:  # v runs down the texture, y runs up
                start = 16 - size - start
            uv[i], uv[i + 2] = r(start), r(start + size)
        out["faces"][f] = {"uv": uv, "texture": "#" + tex}
        if f in cull:
            out["faces"][f]["cullface"] = f
    return out


class Side:
    """Maps (half-width, height, along) to block coordinates: x (frames) or z (walls) = offset + sign * half-width."""

    def __init__(self, axis, sign, offset, base):
        self.axis, self.sign, self.offset, self.base = axis, sign, offset, base

    def point(self, hw, y, along):
        u = self.offset + self.sign * hw
        return (u, y - self.base, along) if self.axis == 0 else (along, y - self.base, u)

    def face(self, outward):
        positive = (self.sign > 0) == outward
        return {(0, True): "east", (0, False): "west", (2, True): "south", (2, False): "north"}[self.axis, positive]

    def ends(self):
        return ("north", "south") if self.axis == 0 else ("west", "east")

    def sloped(self, p, q, t0, t1, near, far, along, tex, faces, light=0):
        """A box lying on profile segment p->q, from t0 to t1 up it, `near`..`far` px out of the hallway."""
        dhw, dy = q[0] - p[0], q[1] - p[1]
        angle = math.degrees(math.atan2(dhw, dy)) * self.sign * (-1 if self.axis == 0 else 1)
        rotation = (self.point(p[0], p[1], 0 if self.axis == 0 else 8), "z" if self.axis == 0 else "x", angle)
        return element(self.point(p[0] + near, p[1] + t0, along[0]), self.point(p[0] + far, p[1] + t1, along[1]),
                       tex, faces, rotation=rotation, light=light)


def pieces(profile, i, y0, y1, thickness):
    """The t range of segment i lying between heights y0 and y1, run past real corners so the outside has no gap."""
    p, q = profile[i], profile[i + 1]
    length = math.dist(p, q)
    if q[1] <= p[1]:
        return None
    a, b = max(p[1], y0), min(q[1], y1)
    if b - a < 1e-6:
        return None

    def corner(j):
        if not 0 < j < len(profile) - 1:
            return 0
        d = [math.atan2(profile[k + 1][1] - profile[k][1], profile[k + 1][0] - profile[k][0]) for k in (j - 1, j)]
        return thickness * math.tan(abs(d[1] - d[0]) / 2) + .1

    k = length / (q[1] - p[1])
    t0, t1 = (a - p[1]) * k, (b - p[1]) * k
    if a == p[1] and p[1] != HEADER_Y:
        t0 -= corner(i)
    if b == q[1]:
        t1 += corner(i + 1)
    return t0, t1


def width_at(profile, y):
    for p, q in zip(profile, profile[1:]):
        if p[1] <= y <= q[1] and q[1] > p[1]:
            return p[0] + (q[0] - p[0]) * (y - p[1]) / (q[1] - p[1])
    return profile[-1][0]


def outside(profile, hw, y):
    """How far (px) a point lies outside the convex hallway profile; negative inside."""
    best = -1e9
    for p, q in zip(profile, profile[1:]):
        dx, dy = q[0] - p[0], q[1] - p[1]
        best = max(best, ((hw - p[0]) * dy - (y - p[1]) * dx) / math.hypot(dx, dy))
    return best


def wall_row(side, row, gap=0):
    """One block of the angled wall panel: sloped skin over a stepped core."""
    y0, y1 = row * 16, row * 16 + 16
    near, far = side.ends()
    inner, back = side.face(False), side.face(True)
    out = [element(side.point(47, y0, 0), side.point(48, y1, 16), "wall", [back], cull=[back])]
    depth = [math.ceil(max(width_at(WALL, y), width_at(WALL, y + 1)) + 1) for y in range(y0, y1)]
    start = 0
    for i in range(1, 17):
        if i == 16 or depth[i] != depth[start]:
            spans = [(depth[start], 48)] if depth[start] >= 32 else [(depth[start], 32), (32, 48)]
            for a, b in spans:
                faces = [near, far] + (["down"] if start == 0 else []) + (["up"] if i == 16 else [])
                out.append(element(side.point(a, y0 + start, gap), side.point(b, y0 + i, 16 - gap), "wall", faces,
                                   cull=faces if a >= 32 else ()))
            start = i
    for i in range(len(WALL) - 1):
        t = pieces(WALL, i, y0, y1, 3)
        if t:
            out.append(side.sloped(WALL[i], WALL[i + 1], *t, 0, 3, (0, 16), "wall", [inner] if gap else [inner, near, far]))
            if gap:  # the skin itself runs edge to edge, so no seam shows; only its ends stop short
                out.append(side.sloped(WALL[i], WALL[i + 1], *t, 0, 3, (gap, 16 - gap), "wall", [near, far]))
    return out


def lamp(side, segment, t0, t1, width, centre=8):
    p, q = WALL[segment], WALL[segment + 1]
    faces = [side.face(False), *side.ends(), "up", "down"]
    return [side.sloped(p, q, t0 - 1, t1 + 1, -.8, .5, (centre - 1 - width / 2, centre + 1 + width / 2), "lamp_surround", faces),
            side.sloped(p, q, t0, t1, -1.2, .5, (centre - width / 2, centre + width / 2), "lamp", faces, light=15)]


def pipe(side, segment, t, radius, start=0, end=16):
    """An eight-sided pipe along the wall: two boxes, one turned 45 degrees."""
    p, q = WALL[segment], WALL[segment + 1]
    length = math.dist(p, q)
    d = ((q[0] - p[0]) / length, (q[1] - p[1]) / length)
    hw, y = p[0] + d[0] * t - d[1] * 3.2, p[1] + d[1] * t + d[0] * 3.2
    out = []
    half = radius * math.tan(math.pi / 8)
    for angle in (0, 45):
        for a, b, faces in ((radius, half, ["north", "south", "west", "east"]), (half, radius, ["up", "down"])):
            out.append(element(side.point(hw - a, y - b, start), side.point(hw + a, y + b, end), "pipe", faces,
                               rotation=(side.point(hw, y, 8), "x", angle) if angle else None))
    return out


def hole_centres():
    """Punched holes, from the design's spacing along each jamb, snapped to whole pixels."""
    out = []
    for i, t, off in ((0, 6.5, 7.5), (0, 14, 7.5), (1, 2.5, 7.5), (1, 10, 7.5), (1, 17.5, 7.5), (1, 25, 7.5), (2, 3.5, 6.6)):
        p, q = FRAME[i], FRAME[i + 1]
        length = math.dist(p, q)
        d = ((q[0] - p[0]) / length, (q[1] - p[1]) / length)
        out.append((round(p[0] + d[0] * t + d[1] * off), round(p[1] + d[1] * t - d[0] * off)))
    return out + [(8, 59.5), (0, 59.5), (-8, 59.5)]  # three px high: the header has five to spare


def in_hole(x, y):
    return any(abs(x + .5 - cx) < 2 and abs(y + .5 - cy) < 2 and abs(x + .5 - cx) + abs(y + .5 - cy) < 2.4
               for cx, cy in hole_centres())


def rectangles(cells):
    """Greedy cover of a set of (x, y) pixels, broken at block edges so every UV stays in the sprite."""
    cells, out = set(cells), []
    while cells:
        x, y = min(cells, key=lambda c: (c[1], c[0]))
        w = 1
        while (x + w, y) in cells and (x + w) % 16:
            w += 1
        h = 1
        while (y + h) % 16 and all((x + i, y + h) in cells for i in range(w)):
            h += 1
        cells -= {(x + i, y + j) for i in range(w) for j in range(h)}
        out.append((x, y, x + w, y + h))
    return out


def frame_part(side, y0, y1, hw0, hw1, front, holes):
    """The slice of a frame between two heights and two half-widths, from z = front to 16."""
    solid = [(x, y) for y in range(y0, min(y1, CEILING_Y)) for x in range(hw0, hw1)
             if min(outside(FRAME, abs(cx), cy) for cx in (x, x + 1) for cy in (y, y + 1)) >= 3
             and x < width_at(WALL, y) + 1]
    back = 16 - LIGHT_GAP
    out = [element(side.point(a, b, 15), side.point(c, d, back), "frame", ["south"]) for a, b, c, d in rectangles(solid)]
    plate = [c for c in solid if not (holes and in_hole(*c))]
    face = front + .06  # just behind the skins, which overlap the plate's edge
    for a, b, c, d in rectangles(plate):
        faces = ["north"]
        for name, edge in ((side.face(False), [(a - 1, y) for y in range(b, d)]), (side.face(True), [(c, y) for y in range(b, d)]),
                           ("down", [(x, b - 1) for x in range(a, c)]), ("up", [(x, d) for x in range(a, c)])):
            if holes and any(in_hole(*e) for e in edge):
                faces.append(name)
        out.append(element(side.point(a, b, face), side.point(c, d, front + 1.5), "frame", faces))
    if holes:
        dark = [c for c in solid if in_hole(*c)]
        out += [element(side.point(a, b, front + 1.5), side.point(c, d, front + 2), "hole", ["north"])
                for a, b, c, d in rectangles(dark)]
    inner = side.face(False)
    for i in range(len(FRAME) - 1):
        p, q = FRAME[i], FRAME[i + 1]
        if q[1] == p[1]:  # the flat top, over the header's middle two blocks
            a, b = max(-p[0], hw0), min(p[0], hw1)
            if y1 > HEADER_Y and b > a:
                for near, far, z, tex in ((2, 3, front, "frame"), (0, 2.2, front + LIP_INSET, "frame_lip")):
                    for end, faces in ((16, ["down", "north"]), (back, ["south"])):
                        out.append(element(side.point(a, p[1] + near, z), side.point(b, p[1] + far, end), tex, faces))
            continue
        if not hw0 <= p[0] < hw1:
            continue
        for near, far, z, tex in ((2, 5.2, front + .015 * (i % 2), "frame"), (0, 2.2, front + LIP_INSET + .015 * (i % 2), "frame_lip")):
            t = pieces(FRAME, i, y0, y1, far)
            if t:
                for end, faces in ((16, [inner, "north"]), (back, ["south"])):
                    out.append(side.sloped(p, q, *t, near, far, (z, end), tex, faces))
    return out


def ceiling(front=0):
    sides = ["north", "south", "west", "east"]
    return [element((0, 0, 0), (16, 16, 16), "ceiling", ["up", *sides], cull=["up", *sides]),
            element((0, CEILING_Y - 64, front), (16, 0, 16), "ceiling", ["down", *sides])]


# ---- blocks ----

PIPE_ROWS = (0, 2)
PIPE_REACH = {"left": (16, 26), "right": (-10, 0)}  # as far as the rib, the deeper-set of the two frames
WALL_SIDE = [Side(2, 1, -32, row * 16) for row in range(4)]


def wall_model(kind, row):
    side = WALL_SIDE[row]
    out = wall_row(side, row)
    if kind == "wall_lamp" and row == 1:
        out += lamp(side, 1, .8, 10.8, 6)
    if kind == "wall_lamp" and row == 3:
        out += lamp(side, 2, 2.2, 9.4, 10)
    if kind == "wall_pipes":
        out += pipes(row, 0, 16)
    return out


def pipes(row, start, end):
    """The pipes crossing one row: a skirting pipe at the foot, two under the shoulder."""
    runs = {0: [(0, 3.5, 1.7)], 2: [(1, 28, 1.7), (1, 22.5, 1.2)]}.get(row, [])
    return [e for run in runs for e in pipe(WALL_SIDE[row], *run, start, end)]


def frame_model(part, front, holes):
    where, index = part.rsplit("_", 1)
    index = int(index)
    if where == "header":  # header_0 is the viewer's left; positive half-widths are on the left
        left = 32 - 16 * index
        if left > 0:
            return ceiling(LIGHT_GAP) + frame_part(Side(0, 1, 16 - left, 64), HEADER_Y, 64, left - 16, left, front, holes)
        return ceiling(LIGHT_GAP) + frame_part(Side(0, -1, 16 - left, 64), HEADER_Y, 64, -left, 16 - left, front, holes)
    side = Side(0, 1, -32, index * 16) if where == "left" else Side(0, -1, 48, index * 16)
    return wall_row(side, index, LIGHT_GAP) + (frame_part(side, index * 16, index * 16 + 16, 16, 48, front, holes) if index < 3 else [])


def turned(e):
    """An element mirrored in the diagonal plane x = z, which takes one hallway of a corner to the other."""
    e = json.loads(json.dumps(e))
    swap = {"west": "north", "north": "west", "east": "south", "south": "east"}
    for v in [e["from"], e["to"]] + ([e["rotation"]["origin"]] if "rotation" in e else []):
        v[0], v[2] = v[2], v[0]
    if "rotation" in e:
        e["rotation"]["axis"] = {"x": "z", "z": "x"}[e["rotation"]["axis"]]
        e["rotation"]["angle"] = r(-e["rotation"]["angle"])
    faces = {}
    for name, f in e["faces"].items():
        if name in ("up", "down"):
            u0, v0, u1, v1 = f["uv"]
            f["uv"] = [v0, u0, v1, u1]
        if "cullface" in f:
            f["cullface"] = swap.get(name, name)
        faces[swap.get(name, name)] = f
    e["faces"] = faces
    return e


def corner_model(row):
    """The post between two hallways, for facing=south: the right-hand jamb of a rib, and the same turned for the other hallway."""
    front = FRAMES["rib"][0]
    side = Side(0, -1, 48, row * 16)
    y0, y1 = row * 16, row * 16 + 16
    # The core is square in plan, so neither wall's waist is filled in by the end of the other wall.
    core = []
    depth = [48 - math.ceil(max(width_at(WALL, y), width_at(WALL, y + 1)) + 1) for y in range(y0, y1)]
    start = 0
    for i in range(1, 17):
        if i == 16 or depth[i] != depth[start]:
            faces = ["north", "south", "west", "east"] + (["down"] if start == 0 else []) + (["up"] if i == 16 else [])
            size = min(16, depth[start])
            core.append(element((0, start, 0), (size, i, size), "wall", faces, cull=("north", "west", "up", "down")))
            start = i
    out = []
    if max(depth) > 16:  # the top of the slope leans out of the block
        for y in range(16):
            if depth[y] > 16:
                out.append(element((16, y, 0), (depth[y], y + 1, 16), "wall", ["north", "south", "east"]))
    end = 16 if row == 3 else front + .5  # below the shoulder the rib covers the rest
    for i in range(len(WALL) - 1):
        t = pieces(WALL, i, y0, y1, 3)
        if t:
            out.append(side.sloped(WALL[i], WALL[i + 1], *t, 0, 3, (0, end), "wall", ["east", "north", "south"]))
    if row == 1:
        out += lamp(side, 1, .8, 10.8, 6, 5)
    if row == 3:
        out += lamp(side, 2, 2.2, 9.4, 7, 5)  # narrower than on a wall: only 10 px show beside the rib
    if row < 3:
        out += frame_part(side, y0, y1, 16, 48, front, False)
    return core + out + [turned(e) for e in out]


PARTS = [f"{where}_{i}" for where in ("left", "right", "header") for i in range(4)]
FRAMES = {"door_frame": (8, True), "rib": (10, False)}


def model(elements, display=None):
    used = sorted({f["texture"][1:] for e in elements for f in e["faces"].values()})
    for e in elements:
        assert all(-16 <= v <= 32 for v in e["from"] + e["to"]), e
        assert all(0 <= v <= 16 for f in e["faces"].values() for v in f["uv"]), e
    main = next(t for t in ("frame", "wall", *used) if t in used)
    # Lamp blocks are flat lit by the game because they glow; smooth shading on the rest would show as dark wedges beside them.
    out = {"parent": "minecraft:block/block", "ambientocclusion": False,
           "textures": {"particle": f"dwm:block/toyota_hall_{main}", **{t: f"dwm:block/toyota_hall_{t}" for t in used}}}
    if display:
        out["display"] = display
    out["elements"] = elements
    return out


def moved(elements, offset, scale):
    """Elements shifted then shrunk about the origin, for the item models of blocks that take several parts."""
    out = json.loads(json.dumps(elements))
    for e in out:
        for v in [e["from"], e["to"]] + ([e["rotation"]["origin"]] if "rotation" in e else []):
            v[:] = [r((c + o) * scale) for c, o in zip(v, offset)]
        for f in e["faces"].values():
            f.pop("cullface", None)
    return out


def write(path, data):
    """One element per line: the models are long lists of boxes."""
    path = ASSETS / path
    path.parent.mkdir(parents=True, exist_ok=True)
    elements = data.pop("elements", None)
    text = json.dumps(data, indent=2)
    if elements is not None:
        text = text[:-2] + ',\n  "elements": [\n' + ",\n".join("    " + json.dumps(e) for e in elements) + "\n  ]\n}"
    path.write_text(text + "\n")


def block(name, models, states, item):
    for suffix, elements in models.items():
        write(f"models/block/toyota_hall_{name}{suffix}.json", model(elements))
    write(f"blockstates/toyota_hall_{name}.json", states)
    if item is not None:
        write(f"models/block/toyota_hall_{name}_item.json", item)
    write(f"items/toyota_hall_{name}.json",
          {"model": {"type": "minecraft:model", "model": f"dwm:block/toyota_hall_{name}{'_item' if item else ''}"}})


def pipe_states():
    """The wall for each row, plus a stub reaching the frame beside it on either side."""
    out = []
    for facing, yaw in YAW.items():
        for row in range(4):
            for reach in ("", "left", "right") if row in PIPE_ROWS else ("",):
                when = {"facing": facing, "row": str(row), **({reach: "true"} if reach else {})}
                apply = {"model": f"dwm:block/toyota_hall_wall_pipes_{row}" + (f"_{reach}" if reach else "")}
                out.append({"when": when, "apply": {**apply, **({"y": yaw} if yaw else {})}})
    return {"multipart": out}


def variants(name, prop=None, values=()):
    out = {}
    for facing, yaw in YAW.items():
        for value in values or [None]:
            key = f"facing={facing}" + (f",{prop}={value}" if prop else "")
            out[key] = {"model": f"dwm:block/toyota_hall_{name}" + (f"_{value}" if prop else "")}
            if yaw:
                out[key]["y"] = yaw
    return {"variants": out}


def display(gui_scale, gui_rotation=(30, 135, 0)):
    return {"gui": {"rotation": list(gui_rotation), "translation": [0, 0, 0], "scale": [gui_scale] * 3}}


def main():
    (ASSETS / "textures/block").mkdir(parents=True, exist_ok=True)
    for name, im in textures().items():
        im.save(ASSETS / f"textures/block/toyota_hall_{name}.png")

    for kind in ("wall", "wall_lamp", "wall_pipes"):
        rows = {f"_{row}": wall_model(kind, row) for row in range(4)}
        # Two blocks wide, four high, shrunk to one block.
        mini = [e for row in range(4) for x in (0, 16) for e in moved(rows[f"_{row}"], (x + 16, row * 16, 16), .25)]
        states = variants(kind, "row", range(4))
        if kind == "wall_pipes":
            rows |= {f"_{row}_{reach}": pipes(row, *span) for row in PIPE_ROWS for reach, span in PIPE_REACH.items()}
            states = pipe_states()
        block(kind, rows, states, model(mini, display(.75)))

    rows = {f"_{row}": corner_model(row) for row in range(4)}
    mini = [e for row in range(4) for e in moved(rows[f"_{row}"], (18, row * 16, 18), .25)]
    block("corner", rows, variants("corner", "row", range(4)), model(mini, display(.75, (30, 45, 0))))

    for kind, (front, holes) in FRAMES.items():
        parts = {f"_{part}": frame_model(part, front, holes) for part in PARTS}
        mini = []
        for part in PARTS:
            where, index = part.rsplit("_", 1)
            index = int(index)
            at = (96 - 16, index * 16) if where == "left" else (0, index * 16) if where == "right" else (64 - 16 * index, 64)
            mini += moved(parts[f"_{part}"], (at[0], at[1] + 8, 40), 1 / 6)
        block(kind, parts, variants(kind, "part", PARTS), model(mini, display(.8, (15, 155, 0))))

    write("models/block/toyota_hall_ceiling.json", model(ceiling()))
    write("blockstates/toyota_hall_ceiling.json", {"variants": {"": {"model": "dwm:block/toyota_hall_ceiling"}}})
    write("items/toyota_hall_ceiling.json", {"model": {"type": "minecraft:model", "model": "dwm:block/toyota_hall_ceiling"}})

    every = ["north", "south", "west", "east", "up", "down"]
    # Sits behind the frame's lip (z 10), so the lip still shows round a sealed doorway.
    slab = [element((0, 0, 11), (16, 16, 16), "bulkhead", every, cull=every[1:])]
    block("bulkhead", {"": slab}, variants("bulkhead"), None)


if __name__ == "__main__":
    main()
