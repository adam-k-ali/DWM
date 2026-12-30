"""Reads facts straight from the mod's own data, so the wiki cannot drift from the game."""

import json
import re
from functools import cached_property
from pathlib import Path

REPO = Path(__file__).resolve().parents[2]
MOD = REPO / "dwm"
RESOURCES = MOD / "src/main/resources"
GENERATED = MOD / "src/main/generated"
CLIENT = MOD / "src/client/resources"
ASSET_ROOTS = (CLIENT / "assets/dwm", GENERATED / "assets/dwm", RESOURCES / "assets/dwm")


def _load(path):
    return json.loads(path.read_text(encoding="utf-8"))


def strip_namespace(identifier):
    return identifier.split(":", 1)[-1]


def average_presence(chance, rolls):
    """Chance that something with this per-roll chance turns up at least once."""
    low, high = rolls
    counts = range(low, high + 1)
    return sum(1 - (1 - chance) ** n for n in counts) / len(counts)


def _span(value):
    if isinstance(value, dict):
        return int(value["min"]), int(value["max"])
    return int(value), int(value)


class ModData:
    @cached_property
    def properties(self):
        lines = (MOD / "gradle.properties").read_text(encoding="utf-8").splitlines()
        pairs = (line.split("=", 1) for line in lines if "=" in line and not line.startswith("#"))
        return {key.strip(): value.strip() for key, value in pairs}

    @property
    def version(self):
        return self.properties["mod_version"]

    @property
    def minecraft(self):
        return self.properties["minecraft_version"]

    def is_upcoming(self, after):
        """True while the released version is still the one that lacks this content."""
        if after is None:
            return False
        number = lambda text: tuple(int(part) for part in re.findall(r"\d+", text)[:3])
        return number(self.version) <= number(after)

    # ---- names -----------------------------------------------------------

    @cached_property
    def language(self):
        return _load(GENERATED / "assets/dwm/lang/en_us.json")

    def has_item(self, name):
        return f"item.dwm.{name}" in self.language or f"block.dwm.{name}" in self.language

    def name(self, identifier):
        if identifier.startswith("#"):
            return "Any " + strip_namespace(identifier).replace("_", " ").removesuffix("s")
        key = strip_namespace(identifier)
        if identifier.startswith("minecraft:"):
            return key.replace("_", " ").capitalize()
        for prefix in ("item", "block"):
            if f"{prefix}.dwm.{key}" in self.language:
                return self.language[f"{prefix}.dwm.{key}"]
        raise KeyError(f"No English name for {identifier}")

    # ---- creatures -------------------------------------------------------

    def creature(self, name):
        """Attributes of one creature, with inherited values filled in."""
        definition = _load(RESOURCES / f"data/dwm/entity/definition/{name}.json")
        parent = definition.get("parent")
        attributes = self.creature(strip_namespace(parent)) if parent else {}
        own = {strip_namespace(k): v for k, v in definition.get("attributes", {}).items()}
        return {**attributes, **own}

    @cached_property
    def creature_names(self):
        return sorted(p.stem for p in (RESOURCES / "data/dwm/entity/definition").glob("*.json"))

    # ---- tools -----------------------------------------------------------

    @cached_property
    def tool_materials(self):
        source = (MOD / "src/main/java/com/adamkali/dwm/item/DWMToolMaterials.java").read_text(encoding="utf-8")
        pattern = re.compile(
            r"ToolMaterial (\w+) = new ToolMaterial\(\s*BlockTags\.\w+,\s*"
            r"(\d+),\s*([\d.]+)F,\s*([\d.]+)F,\s*(\d+),"
        )
        found = {
            m[1]: {"durability": int(m[2]), "speed": float(m[3]), "damage": float(m[4]), "enchanting": int(m[5])}
            for m in pattern.finditer(source)
        }
        if not found:
            raise ValueError("DWMToolMaterials.java no longer matches the wiki's reader")
        return found

    # ---- recipes ---------------------------------------------------------

    @cached_property
    def recipes(self):
        found = {}
        for root in (RESOURCES, GENERATED):
            for path in sorted((root / "data/dwm/recipe").glob("*.json")):
                recipe = _load(path)
                recipe["type"] = strip_namespace(recipe["type"])
                found[path.stem] = recipe
        return found

    def recipes_for(self, item):
        wanted = item if ":" in item else f"dwm:{item}"
        return {k: r for k, r in self.recipes.items() if r["result"]["id"] == wanted}

    # ---- loot ------------------------------------------------------------

    def chest(self, name):
        """Pools of a chest: how many rolls, and each entry with its chance and amount."""
        pools = []
        for pool in _load(RESOURCES / f"data/dwm/loot_table/chests/{name}.json")["pools"]:
            total = sum(entry.get("weight", 1) for entry in pool["entries"])
            entries = []
            for entry in pool["entries"]:
                functions = entry.get("functions", [])
                amount = next((_span(f["count"]) for f in functions if "count" in f), (1, 1))
                entries.append({
                    "item": entry["name"],
                    "chance": entry.get("weight", 1) / total,
                    "amount": amount,
                    "enchanted": any("enchant" in f["function"] for f in functions),
                })
            pools.append({"rolls": _span(pool["rolls"]), "entries": entries})
        return pools

    # ---- icons -----------------------------------------------------------

    @staticmethod
    def _asset(relative):
        return next((root / relative for root in ASSET_ROOTS if (root / relative).is_file()), None)

    def _model(self, reference):
        path = self._asset(f"models/{strip_namespace(reference)}.json")
        return _load(path) if path else {}

    def icon(self, name):
        """How to draw an item: a shape name followed by the textures it needs, or None.

        Textures are paths inside the mod's textures folder. Items whose texture is an
        unwrapped 3D model return None and get a lettered tile instead.
        """
        for flat in (f"item/{name}_gui", f"item/{name}"):
            if self._asset(f"textures/{flat}.png") and (flat.endswith("_gui") or self._is_tile(flat)):
                return "flat", flat
        path = self._asset(f"items/{name}.json")
        if not path:
            return None
        reference = _load(path)["model"].get("model")
        if not isinstance(reference, str):
            return None
        model = self._model(reference)
        textures = {k: strip_namespace(v) for k, v in model.get("textures", {}).items() if isinstance(v, str)}
        parent = strip_namespace(model.get("parent", ""))
        own = {k: v for k, v in textures.items() if self._asset(f"textures/{v}.png")}
        if "layer0" in own:
            return "flat", own["layer0"]
        if parent.startswith("block/cube") or parent == "block/leaves":
            side = own.get("all") or own.get("side") or own.get("north")
            top = own.get("all") or own.get("end") or own.get("top") or own.get("up") or side
            return ("cube", top, side) if side else None
        if parent.endswith(("roundel_a", "roundel_b")) and {"outer", "inner"} <= own.keys():
            return "roundel", own["outer"], own["inner"]
        tile = next((v for k, v in own.items() if k != "particle" and self._is_tile(v)), None)
        if tile and "slab" in parent:
            return "slab", tile
        if tile and "stairs" in parent:
            return "stairs", tile
        return ("flat", tile) if tile else None

    def _is_tile(self, texture):
        """True for an ordinary 16-pixel texture, False for an unwrapped model sheet."""
        header = self.texture(texture).read_bytes()[16:24]
        return int.from_bytes(header[:4], "big") == 16

    def texture(self, relative):
        path = self._asset(f"textures/{relative}.png")
        if path is None:
            raise FileNotFoundError(f"No texture {relative}")
        return path
