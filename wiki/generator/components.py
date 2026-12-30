"""HTML building blocks shared by every page.

Links and asset paths are written from the site root as "~/planets/skaro.html".
The site writer turns "~/" into the right relative prefix for each page.
"""

import math
import re
from html import escape
from pathlib import Path

from .mod_data import ModData, average_presence, strip_namespace

data = ModData()

# Pictures of items whose texture alone would not show what they look like.
RENDERS = Path(__file__).resolve().parents[1] / "static/img/items"

# Every texture an icon asks for, so the site writer copies only what is used.
used_textures = set()

VANILLA_TILES = {
    "iron": "#d5d5d5", "gold": "#f2cb45", "redstone": "#a5180e", "diamond": "#62ddd6", "glass": "#cfe6ee",
    "copper": "#d07a52", "coal": "#2c2c2c", "ender": "#1f6b5c", "stick": "#8a6535", "yellow": "#f2c62f",
    "gunpowder": "#7c7c7c", "slime": "#74bf5b", "amethyst": "#9a6cd0", "phantom": "#b9b3a0", "sand": "#dccf9d",
    "white": "#eceff0", "red": "#a52a24", "gray": "#5c6469", "light_blue": "#6fb6dc", "black": "#22242a",
    "compass": "#8b8f95", "clock": "#e3b73c", "lever": "#7a6547", "string": "#e8e8e8",
}


def slug(text):
    return re.sub(r"[^a-z0-9]+", "-", text.lower()).strip("-")


def attributes(**values):
    parts = []
    for key, value in values.items():
        if value is None or value is False:
            continue
        name = key.strip("_").replace("_", "-")
        parts.append(f" {name}" if value is True else f' {name}="{escape(str(value))}"')
    return "".join(parts)


def tag(name, *children, **values):
    return f"<{name}{attributes(**values)}>{''.join(children)}</{name}>"


def image(path, alt="", cls=None, lazy=True):
    return f"<img{attributes(src=f'~/img/{path}.webp', alt=alt, _class=cls, loading='lazy' if lazy else None)}>" \
        if alt else f'<img src="~/img/{path}.webp" alt=""{attributes(_class=cls, loading="lazy" if lazy else None)}>'


def link(href, text, cls=None):
    return tag("a", text, href=href, _class=cls)


def button(href, text, inverse=False):
    return link(href, text, "button button--light" if inverse else "button")


def heading(text, lead=None, level=2, id=None):
    lead_html = tag("p", lead, _class="lead") if lead else ""
    return tag("div", tag(f"h{level}", text, id=id), lead_html, _class="section-heading")


def band(*children, theme="plain", id=None):
    return tag("section", tag("div", *children, _class="wrap"), _class=f"band {theme}", id=id)


def grid(*children, size="m", tag_name="div"):
    return tag(tag_name, *children, _class=f"grid grid--{size}")


def split(left, right):
    """Two columns. Text beside a picture is centred on it; text beside text lines up at the top."""
    middle = "<figure" in left + right or "<ul class=\"zones" in right
    return tag("div", tag("div", left), tag("div", right), _class="split split--middle" if middle else "split")


def bullets(items):
    return tag("ul", *(tag("li", item) for item in items), _class="bullets")


def definitions(pairs, cls="facts"):
    return tag("dl", *(tag("div", tag("dt", k), tag("dd", v)) for k, v in pairs), _class=cls)


def table(headers, rows, label=None):
    """A table that folds into labelled cards on narrow screens."""
    head = tag("thead", tag("tr", *(tag("th", h, scope="col") for h in headers)))
    body = "".join(
        tag("tr", *(
            tag("th", cell, scope="row") if i == 0 else tag("td", cell, data_label=headers[i])
            for i, cell in enumerate(row)
        ))
        for row in rows
    )
    return tag("table", head, tag("tbody", body), _class="table", aria_label=label)


def bar(label, value, share, note=None):
    fill = f'<span class="bar__track" aria-hidden="true"><span style="width:{min(share, 1) * 100:.0f}%"></span></span>'
    return tag("div", tag("span", label), tag("strong", value), fill, tag("small", note) if note else "", _class="bar")


def photo(path, alt, caption=None, cls="photo"):
    picture = image(f"places/{path}", alt)
    return tag("figure", picture, tag("figcaption", caption) if caption else "", _class=cls)


def badge(after):
    """Marks content that the newest release does not have yet. Goes away with the next version bump."""
    return tag("span", "Next update", _class="badge badge--next") if data.is_upcoming(after) else ""


# Items that arrived after each release, matched against the start of their id.
UPCOMING_ITEMS = {"1.9.0": (
    "frostwood", "stripped_frostwood", "steel_plating", "steel_control_panel", "steel_grating", "steel_pillar", "steel_lamp", "steel_door",
    "steel_scrap", "conversion_chamber", "cyber", "toyota", "time_rotor", "series_7", "rimebloom", "ventcap", "heatroot", "frost_lichen",
    "thermal_moss", "permafrost", "frozen_permafrost",
)}


def arrived_after(identifier):
    key = strip_namespace(identifier)
    return next((version for version, prefixes in UPCOMING_ITEMS.items() if key.startswith(prefixes)), None)


def upcoming_note(after, subject):
    if not data.is_upcoming(after):
        return ""
    text = f"{subject} not in version {data.version}. You will get this with the next update."
    return tag("div", tag("p", text, _class="wrap"), _class="notice")


# ---- items ---------------------------------------------------------------


def _texture(name):
    used_textures.add(name)
    return f"~/textures/{name}.png"


def icon(name, size="m"):
    """An item picture drawn from the mod's own textures. Decorative: always sits beside its name."""
    cls = f"icon icon--{size}"
    if (RENDERS / f"{name}.webp").is_file():
        return f'<img class="{cls} icon--render" src="~/img/items/{name}.webp" alt="">'
    drawing = data.icon(name)
    if drawing is None:
        return _letters(data.name(f"dwm:{name}"), "#c5d3e0", cls)
    shape, *textures = drawing
    if shape == "cube":
        faces = "".join(
            f'<i class="cube__{face}" style="background-image:url({_texture(texture)})"></i>'
            for face, texture in (("top", textures[0]), ("left", textures[1]), ("right", textures[1]))
        )
        return f'<span class="{cls} cube" aria-hidden="true">{faces}</span>'
    layers = ",".join(f"url({_texture(texture)})" for texture in reversed(textures))
    return f'<span class="{cls} icon--{shape}" aria-hidden="true" style="background-image:{layers}"></span>'


def _letters(name, colour, cls):
    words = [w for w in re.findall(r"[A-Za-z]+", name) if w.lower() not in ("of", "any", "the", "tardis", "toyota")]
    text = words[0][:2].title()
    red, green, blue = (int(colour[i:i + 2], 16) for i in (1, 3, 5))
    ink = "#10161d" if red * .3 + green * .59 + blue * .11 > 120 else "#ffffff"
    return f'<span class="{cls} icon--letters" aria-hidden="true" style="background:{colour};color:{ink}">{text}</span>'


def ingredient_icon(identifier, size="s"):
    """DWM items show their texture. Minecraft's own art is not ours to publish, so those get a tile."""
    if isinstance(identifier, list):
        identifier = identifier[0]
    key = strip_namespace(identifier)
    if identifier.startswith("dwm:"):
        return icon(key, size)
    if identifier == "#dwm:sonic_screwdrivers":
        return icon("sonic_third_doctor", size)
    member = key.removesuffix("s")
    if identifier.startswith("#dwm:") and data.has_item(member):
        return icon(member, size)
    matches = [word for word in VANILLA_TILES if word in key]
    colour = VANILLA_TILES[max(matches, key=len)] if matches else "#b7a27c"
    return _letters(data.name(identifier), colour, f"icon icon--{size}")


def ingredient_name(identifier):
    if isinstance(identifier, list):
        return " or ".join(data.name(option) for option in identifier)
    return data.name(identifier)


def _cells(recipe):
    """The crafting slots of a recipe, row by row, and how wide the shape is."""
    if "pattern" in recipe:
        width = max(len(row) for row in recipe["pattern"])
        return [recipe["key"].get(symbol) for row in recipe["pattern"] for symbol in row.ljust(width)], width
    if "input" in recipe:
        return [recipe["input"], recipe["material"]], 2
    if "ingredients" in recipe:
        count = len(recipe["ingredients"])
        return list(recipe["ingredients"]), 1 if count == 1 else 2 if count <= 4 else 3
    return [recipe["ingredient"]], 1


STATIONS = {"smelting": "Furnace", "blasting": "Blast furnace", "stonecutting": "Stonecutter"}


def recipe_card(recipe, title=None):
    cells, width = _cells(recipe)
    result = strip_namespace(recipe["result"]["id"])
    count = recipe["result"].get("count", 1)
    counts = {}
    for cell in filter(None, cells):
        key = ingredient_name(cell)
        counts.setdefault(key, [cell, 0])[1] += 1
    slots = "".join(f'<span class="slot">{ingredient_icon(cell) if cell else ""}</span>' for cell in cells)
    parts = "".join(
        tag("li", ingredient_icon(cell, "xs"), f"{amount} × {escape(name)}") for name, (cell, amount) in counts.items()
    )
    shapeless = recipe["type"] == "crafting_shapeless" and sum(n for _, n in counts.values()) > 1
    station = STATIONS.get(recipe["type"], "Any arrangement" if shapeless else "Crafting table")
    made = f"{count} × {data.name(recipe['result']['id'])}" if count > 1 else data.name(recipe["result"]["id"])
    involved = [recipe["result"]["id"], *(cell for cell in cells if isinstance(cell, str))]
    after = next(filter(None, map(arrived_after, involved)), None)
    return tag(
        "div",
        tag("div",
            f'<div class="recipe__grid" style="--columns:{width}">{slots}</div>',
            '<span class="recipe__arrow">→</span>',
            f'<span class="slot slot--result">{icon(result, "m")}{f"<b>{count}</b>" if count > 1 else ""}</span>',
            _class="recipe__picture", aria_hidden="true"),
        tag("div", tag("h4", escape(title or made), " ", badge(after)), tag("ul", parts), tag("p", station), _class="recipe__text"),
        _class="recipe",
    )


def recipes_for(name, include_stonecutting=False):
    """Cards for every way to make an item. A blast furnace copy of a furnace recipe is left out."""
    found = data.recipes_for(name).values()
    smelted = any(r["type"] == "smelting" for r in found)
    cards = [
        recipe_card(r) for r in found
        if not (r["type"] == "blasting" and smelted) and (include_stonecutting or r["type"] != "stonecutting")
    ]
    return "".join(cards)


# ---- loot ----------------------------------------------------------------


def loot_bars(chest, pool=0):
    """Chance that a chest holds each item at least once, worked out from the loot table."""
    contents = data.chest(chest)[pool]
    merged = {}
    for entry in contents["entries"]:
        name = data.name(entry["item"])
        if entry["enchanted"]:
            name = "Enchanted " + name.lower()
        merged[name] = entry
    rows = []
    for name, entry in sorted(merged.items(), key=lambda pair: -pair[1]["chance"]):
        chance = average_presence(entry["chance"], contents["rolls"])
        low, high = entry["amount"]
        amount = str(low) if low == high else f"{low} to {high}"
        rows.append(
            f'<li>{ingredient_icon(entry["item"], "s")}<span>{name}<small>{amount} at a time</small></span>'
            f'<span class="bar__track" aria-hidden="true"><span style="width:{chance * 100:.0f}%"></span></span>'
            f"<strong>{chance * 100:.0f}%</strong></li>"
        )
    return tag("ul", *rows, _class="loot")


def console_wheel(names):
    """Six clickable wedges laid out like the console seen from above."""
    wedges = []
    for index, name in enumerate(names):
        start, end = math.radians(index * 60 - 120), math.radians(index * 60 - 60)
        corners = [(66, start), (192, start), (192, end), (66, end)]
        points = ", ".join(
            f"{50 + radius * math.cos(angle) / 4:.2f}% {50 + radius * math.sin(angle) / 4:.2f}%"
            for radius, angle in corners
        )
        middle = (start + end) / 2
        left, top = 50 + 30.5 * math.cos(middle), 50 + 30.5 * math.sin(middle)
        wedges.append(
            f'<button type="button" data-panel="{index}" aria-pressed="false" style="clip-path:polygon({points})">'
            f'<span style="left:{left:.2f}%;top:{top:.2f}%">{name}</span></button>'
        )
    return f'<div class="wheel" role="group" aria-label="Console panels">{"".join(wedges)}<i aria-hidden="true"></i></div>'
