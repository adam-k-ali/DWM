"""Items, materials, plants and building blocks, with recipes read from the mod."""

from html import escape

from generator import components as c
from generator.mod_data import strip_namespace
from generator.site import Page

NEXT = "1.9.0"
COLOURS = ["white", "light_gray", "gray", "black", "brown", "red", "orange", "yellow", "lime", "green", "teal", "cyan",
           "light_blue", "blue", "purple", "magenta", "pink"]


def item(name, text, title=None, id=None, extra="", recipes=None, after=None):
    """One item with its picture, what it does and how to make it."""
    title = title or c.data.name(f"dwm:{name}")
    made = "".join(c.recipes_for(n) for n in (recipes if recipes is not None else [name]))
    after = after or c.arrived_after(name)
    return (
        f'<article class="item" id="{id or c.slug(title)}">{c.icon(name, "l")}<div><h3>{title} {c.badge(after)}</h3><p>{text}</p>{extra}'
        f'{f"""<div class="recipes">{made}</div>""" if made else ""}</div></article>'
    )


def head(title, lead):
    return f'<section class="page-head vortex"><div class="wrap"><h1>{title}</h1><p class="lead">{lead}</p></div></section>'


def swatches(names):
    """A row of small pictures with names, for families of blocks."""
    return c.tag("ul", *(c.tag("li", c.icon(n), c.tag("span", c.data.name(f"dwm:{n}"))) for n in names), _class="swatches")


# ---- pages ----------------------------------------------------------------


def sonic():
    modes = c.table(["Mode", "What it does", "How to get it"], [
        ("Open", "Opens and closes iron doors and iron trapdoors", "Comes with the sonic"),
        ("Shatter", "Breaks glass and panes. Nothing drops", "Shatter setting"),
        ("Prime", "Lights TNT", "Prime setting"),
        ("Disrupt", "Does 1 damage to slimes", "Disrupt setting"),
        ("Shear", "Shears a sheep", "Shear setting"),
        ("Seal", "Locks or unlocks your TARDIS, while its doors are closed", "Pair with your TARDIS"),
        ("Scan", "Shows the air outside your ship, its locks, cloak, flight and artron", "Pair with your TARDIS"),
        ("Ping", "Shows your cloaked TARDIS for 2 seconds, from up to 32 blocks away", "Pair with your TARDIS"),
    ], "Sonic screwdriver modes")
    body = head("Sonic screwdrivers", "One cheap tool that learns new tricks. Every casing does the same job, so pick the Doctor you like.")
    body += c.band(c.split(
        c.heading("Make one", id="make") + c.tag("p", "The Third Doctor's sonic is the first you can make. It knows one mode: Open.") + f'<div class="recipes">{c.recipe_card(c.data.recipes["sonic_third_doctor"])}</div>',
        c.heading("Use it", id="use") + c.bullets([
            "Use it on a door, glass, TNT, a slime or a sheep, with the right mode selected.",
            "Sneak and use it in the air to open the list of modes. Scroll to choose, then let go of sneak.",
            "The mode you have selected shows in the corner of the screen."])))
    body += c.band(c.heading("Eight modes", id="modes"), modes, theme="pale")
    body += c.band(c.heading("Settings", "Hold a setting in one hand and your sonic in the other, then use the setting. It is used up.", id="settings"),
                   '<div class="recipes">' + "".join(c.recipes_for(f"sonic_setting_{n}") for n in ("shatter", "prime", "disrupt", "shear")) + "</div>")
    body += c.band(c.split(
        c.heading("Pair it with your TARDIS", "Use your sonic once on your own ship's exterior, inside doors or console. Seal, Scan and Ping unlock together.", id="pair")
        + c.tag("p", "It works only on a ship you own. A friend with a bound key can still lock the doors, but their sonic cannot."),
        c.photo("console", "The console, one of the places you can pair a sonic")), theme="pale")
    body += c.band(c.heading("Four casings", "Combine any sonic with a pane of coloured glass to change its casing. It keeps the settings you fitted.", id="casings"),
                   '<div class="recipes">' + "".join(c.recipe_card(c.data.recipes[f"sonic_{n}_doctor_casing"]) for n in ("second", "third", "fourth", "fifth")) + "</div>")
    entries = [(f"{m} (sonic mode)", "Sonic screwdriver", "modes") for m in ("Open", "Shatter", "Prime", "Disrupt", "Shear", "Seal", "Scan", "Ping")]
    return Page("items/sonic-screwdrivers.html", "Sonic screwdrivers", "How to make and use a sonic screwdriver: eight modes, settings, casings and TARDIS pairing.",
                body, "Item", "tool gadget second third fourth fifth doctor", entries, "places/console")


MATERIALS = [
    ("STEEL", "steel", "Steel", "Iron and coal, anywhere"), ("SILVER_DALEKANIUM", "silver_dalekanium", "Silver Dalekanium", "Dalekanium ore on Skaro"),
    ("BRONZE_DALEKANIUM", "bronze_dalekanium", "Bronze Dalekanium", "Silver Dalekanium and copper"), ("AZBANTIUM", "azbantium", "Azbantium", "Azbantium ore on Gallifrey"),
]


def equipment():
    rows = []
    for key, prefix, title, source in MATERIALS:
        stats = c.data.tool_materials[key]
        # A sword adds 3 and the player's own hit 1 to the material's bonus.
        rows.append((f'<span class="with-icon">{c.icon(f"{prefix}_sword")}{title}</span>', str(stats["durability"]), f"{stats['speed']:g}", f"{stats['damage'] + 4:g}", source))
    rows.insert(1, ("Iron, to compare", "250", "6", "6", "Iron ore"))
    rows.append(("Diamond, to compare", "1561", "8", "7", "Diamond ore"))
    tool_sets = "".join(
        f'<details><summary>{c.icon(f"{prefix}_pickaxe")}{title} tools</summary><div class="recipes">'
        + "".join(c.recipes_for(f"{prefix}_{tool}") for tool in ("sword", "pickaxe", "axe", "shovel", "hoe")) + "</div></details>"
        for _, prefix, title, _ in MATERIALS)
    body = head("Tools, weapons and suits", "Better steel, stolen Dalek weapons and a suit that keeps radiation out.")
    body += c.band(c.heading("Four tool materials", "Each makes a sword, pickaxe, axe, shovel and hoe. Steel and Dalekanium mine what iron can; Azbantium matches diamond.", id="tools"),
                   c.table(["Material", "Uses", "Mining speed", "Sword damage", "Made from"], rows, "Tool materials"), f'<div class="folds">{tool_sets}</div>')
    body += c.band(
        c.heading("Weapons and protection"),
        item("laser_gun", "Fires the same bolt as a Dalek: 4 damage, once a second. It needs no ammunition and never wears out. Thals carry these in battle."),
        item("eva_suit_helmet", "Each piece takes 25 points off the radiation around you, and the full suit stops all of it on Skaro. It is weak armour, about as good as leather, so mind the Daleks.",
             "EVA suit", recipes=[f"eva_suit_{p}" for p in ("helmet", "chestplate", "leggings", "boots")],
             extra=c.tag("p", c.link("~/planets/skaro.html#radiation", "See how much you need for each region"), _class="more")),
        item("radiation_meter", "Hold it to read the radiation where you stand. The console and a scanning sonic give the same reading."),
        item("azbantium_chestplate", "As strong as diamond armour.", "Azbantium armour", recipes=[f"azbantium_{p}" for p in ("helmet", "chestplate", "leggings", "boots")]),
        theme="pale")
    entries = [(f"{t} tools", "Equipment", "tools") for _, _, t, _ in MATERIALS]
    entries += [("Dalek Laser Gun", "Weapon", "dalek-laser-gun"), ("EVA suit", "Equipment, Skaro", "eva-suit"), ("Radiation Meter", "Equipment, Skaro", "radiation-meter"), ("Azbantium armour", "Equipment", "azbantium-armour")]
    return Page("items/equipment.html", "Tools, weapons and suits", "Tool materials, the Dalek laser gun, the EVA suit, the radiation meter and Azbantium armour.",
                body, "Items", "sword pickaxe axe armour gun suit", entries, "places/ska_daleks")


def tardis_gear():
    circuits = ["stabilisers", "waypoints", "fast_return", "coordinate_locks", "planet_locator", "telepathic", "cloak", "chameleon", "remote_summon", "player_locator"]
    body = head("TARDIS gear", "Keys, a remote and the ten circuits that bring a found ship back to life.")
    body += c.band(
        c.heading("Carry these"),
        item("tardis_key", "Use it on your ship to bind it, then give it to a friend. Anyone holding a bound key can lock and unlock the doors."),
        item("stattenheim_remote", "Sneak and use it on the ground to call your own TARDIS to that spot. It costs 10 artron in the same world and 30 from another, and needs the remote summon circuit. The doors slam shut before it leaves. If your box has been destroyed or stranded, it brings it back at once for free."))
    body += c.band(
        c.heading("Ferrite powder and circuits", "Every circuit starts with ferrite powder. Five also have a cheaper recipe with Zeiton. " + c.link("~/tardis/index.html#circuits", "See what each circuit does"), id="circuits"),
        '<div class="recipes">' + c.recipes_for("ferrite_powder") + "".join(c.recipes_for(f"circuit_{n}") for n in circuits) + "</div>", theme="pale")
    body += c.band(
        c.heading("For the console room"),
        item("tardis_compact_scanner", "Shows the live status of your ship. There is one in the console room already; place more in your new rooms.", "Scanners", recipes=["tardis_compact_scanner", "tardis_full_scanner"]),
        item("time_rotor_column", "A glass column of light, five blocks tall, that grows from a single block. In the creative inventory only.", after=NEXT),
        item("series_7_console", "The console of the later Doctors, with the same controls as the First Doctor's. In the creative inventory only, and it cannot be broken in survival.", after=NEXT))
    entries = [("TARDIS Key", "TARDIS gear", "tardis-key"), ("Stattenheim Remote", "TARDIS gear", "stattenheim-remote"), ("Ferrite Powder", "Material", "circuits"),
               ("Time Rotor Column", "TARDIS gear", "time-rotor-column"), ("Series 7 Console", "TARDIS gear", "series-7-console")]
    return Page("items/tardis-gear.html", "TARDIS gear", "Recipes for the TARDIS key, Stattenheim remote, scanners and all ten console circuits.",
                body, "Items", "key remote circuit scanner", entries, "places/console")


def materials():
    body = head("Ores and materials", "Where to dig, what to bring, and what each thing turns into.")
    body += c.band(
        c.heading("From the ground"),
        item("zeiton_crystals", "Fuel for the TARDIS: each crystal adds 25 artron. Mine Zeiton ore with an iron pickaxe in Gallifrey stone, in any region. There are rare traces in Overworld stone too. "
             "One crystal makes four powder, and four powder make a crystal. Powder is for circuits; it is not fuel.", "Zeiton", recipes=["zeiton_crystals", "zeiton_powder"]),
        item("azbantium", "The hardest material in the mod. Azbantium ore is in Gallifrey stone in every region, and needs a diamond pickaxe. Makes tools and armour equal to diamond.", recipes=["azbantium", "azbantium_block"]),
        item("silver_dalekanium_ingot", "Smelt Dalekanium ore, found only on Skaro, for silver ingots. Mine it with an iron pickaxe. Add copper to make bronze. Both make tools a little better than steel, and Dalek walls.",
             "Dalekanium", recipes=["silver_dalekanium_ingot", "bronze_dalekanium_ingot"]))
    body += c.band(
        c.heading("From the workshop"),
        item("steel_ingot", "Your first upgrade over iron, and you can make it anywhere.", "Steel"),
        item("steel_scrap", "CyberMondans drop up to 2, more with Looting. Four make a steel ingot."),
        item("cyber_component", "CyberMondans drop one 15% of the time when a player makes the kill, plus 5% for each level of Looting. Conversion facility vaults always hold 3 to 6. Used for steel lamps and the conversion chamber."),
        item("ferrite_powder", "The base of every TARDIS circuit."), theme="pale")
    entries = [("Zeiton", "Material, Gallifrey", "zeiton"), ("Azbantium", "Material, Gallifrey", "azbantium"), ("Dalekanium", "Material, Skaro", "dalekanium"),
               ("Steel", "Material", "steel"), ("Steel Scrap", "Material, Mondas", "steel-scrap"), ("Cyber Component", "Material, Mondas", "cyber-component")]
    return Page("items/materials.html", "Ores and materials", "Zeiton, Azbantium, Dalekanium, steel and more: where to find them and what they make.",
                body, "Items", "ore ingot crystal powder mining", entries, "places/gal_bad")


PLANTS = [
    ("Gallifrey", [
        ("flower_of_remembrance", "Plains and Forest", "Decoration. Fits in a flower pot"),
        ("moonlight_bloom", "Plains and Forest", "Decoration. Fits in a flower pot"),
        ("saccharine_cane", "Wastes and Badlands", "Decoration. Stacks tall, and needs no water"),
        ("cardinal_sapling", "Forest", "Grows a Cardinal tree. Ash and Dark Ash have saplings too")]),
    ("Skaro", [
        ("ashwheat_seeds", "Thal settlement fields", "The only crop on Skaro. Grows on farmland; ripe plants return seeds"),
        ("varga_plant", "Wastes, Jungle and Mire, very rare", "Touching it poisons you for 5 seconds"),
        ("gravelight_fungus", "Jungle and Mire", "Gives off a faint light, level 3"),
        ("wraithreed", "Shores of the Mire", "Decoration. Stacks on itself beside water"),
        ("scorchbriar", "Wastes and Mountains", "Decoration, or compost")]),
    ("Mondas", [
        ("heatroot", "Refuge farms", "Food, as filling as a carrot. Grows without light on or beside thermal moss"),
        ("rimebloom", "Frost Plains and Frostwood", "Makes light blue dye"),
        ("frost_lichen", "Frost Plains", "Breeds Frostbacks"),
        ("ventcap", "Thermal Caverns", "A light you can place on any full block, level 10"),
        ("thermal_moss", "Thermal Caverns", "Warm ground that Heatroot needs"),
        ("frostwood_sapling", "Frostwood", "Grows in the dark")]),
]


def plants():
    body = head("Plants and crops", "What grows on each world, and which ones bite back.")
    entries = []
    for index, (world, rows) in enumerate(PLANTS):
        cells = []
        for name, where, use in rows:
            title = c.data.name(f"dwm:{name}")
            cells.append((f'<span class="with-icon" id="{c.slug(title)}">{c.icon(name)}{title}</span>', where, use))
            entries.append((title, f"Plant, {world}", c.slug(title)))
        body += c.band(c.heading(f"{world} {c.badge(NEXT if world == 'Mondas' else None)}"), c.table(["Plant", "Where", "What it does"], cells, f"Plants of {world}"), theme="pale" if index % 2 else "plain")
    return Page("items/plants.html", "Plants and crops", "Every plant on Gallifrey, Skaro and Mondas: where it grows and what it does.", body, "Items", "flower crop food farm", entries, "places/gal_plains")


WOOD = ["log", "planks", "stairs", "slab", "fence", "fence_gate", "door", "trapdoor", "button", "pressure_plate", "sign", "hanging_sign", "boat"]
FAMILIES = [
    ("TARDIS interiors", "For your console room", "Make chronoplasm powder, smelt it into TARDIS wall, then shape the wall into roundels. Everything here comes in 17 colours.",
     ["white_chronoplasm_powder", "white_tardis_wall", "white_roundel_a", "white_roundel_b", "white_big_roundel_a", "white_big_roundel_b"], None),
    ("Furniture and props", "Sit, spin and decorate", "Use a chair with an empty hand to sit, and sneak to stand. Use the globe to spin it. The door button is in the creative inventory only.",
     ["tardis_chair_small", "tardis_chair_large", "tardis_globe", "decorational_column", "tardis_ceiling_vent", "tardis_door_button"], None),
    ("Steel", "Cyberman architecture", "As tough as iron blocks. Lamps give light level 14. Mobs cannot spawn on grating. Doors open with redstone, not by hand. The conversion chamber is only for show.",
     ["steel_plating", "steel_plating_stairs", "steel_plating_slab", "steel_plating_wall", "steel_control_panel", "steel_grating", "steel_pillar", "steel_lamp", "steel_door", "conversion_chamber"], NEXT),
    ("Dalekanium", "Dalek architecture", "Panels and riveted walls in silver and bronze. A stonecutter turns one into the other.",
     ["silver_dalekanium_panel", "silver_dalekanium_riveted_wall", "bronze_dalekanium_panel", "bronze_dalekanium_riveted_wall"], None),
    ("Citadel", "Gallifreyan halls", "Walls, panels, tiles and glass from the Citadel of the Time Lords.",
     ["citadel_wall", "citadel_panel", "citadel_tile", "citadel_glass"], None),
    ("Gallifrey stone and sand", "From the ground up", "Stone, bricks, cobblestone and sandstone, most with stairs, slabs and walls. Orange sand has its own full set.",
     ["gallifrey_stone", "gallifrey_stone_bricks", "chiseled_gallifrey_stone_bricks", "mossy_gallifrey_stone_bricks", "gallifrey_cobblestone", "gallifrey_smooth_stone", "gallifrey_sandstone", "orange_sandstone", "chiseled_orange_sandstone"], None),
    ("Ash", "Silver-trunked wood", "From the Plains and Forest of Gallifrey. Dark Ash makes the same set.", [f"ash_{p}" for p in WOOD], None),
    ("Cardinal", "Near-black wood with a red tint", "From the Forest of Gallifrey. Its door is three blocks tall.", [f"cardinal_{p}" for p in WOOD], None),
    ("Frostwood", "Pale wood", "From the Frostwood region of Mondas.", [f"frostwood_{p}" for p in WOOD], NEXT),
    ("Petrified wood", "Wood turned to stone", "From the Petrified Jungle on Skaro. It does not burn, and you mine it with a pickaxe.",
     ["petrified_log", "petrified_planks", "petrified_stairs", "petrified_slab", "petrified_wall"], None),
    ("Toyota hallway", "The later TARDIS", "Angled metal walls, lit panels and frames for a hallway with a clear 4 by 4 opening. Stack walls four high. Use a wall or frame with an empty hand to change its part. In the creative inventory only.",
     ["toyota_hall_wall", "toyota_hall_wall_lamp", "toyota_hall_wall_pipes", "toyota_hall_corner", "toyota_hall_door_frame", "toyota_hall_rib", "toyota_hall_ceiling", "toyota_hall_bulkhead", "toyota_floor_plate", "toyota_floor_grille", "toyota_roundel", "toyota_wall_panel", "toyota_railing"], NEXT),
    ("Chalkboards", "Draw on the wall", "Use a board to draw on it with seven chalks. Boards side by side, up to 3 wide and 2 tall, join into one big canvas. In the creative inventory only.",
     ["toyota_chalkboard", "toyota_chalkboard_easel"], NEXT),
]


def building():
    body = head("Building blocks", "Matching sets for Time Lord halls, Dalek forts and Cyberman bunkers.")
    entries = []
    for index, (title, lead, text, names, after) in enumerate(FAMILIES):
        has_recipes = any(c.data.recipes_for(n) for n in names)
        more = c.tag("p", c.link("~/items/recipes.html", "Find the recipes"), _class="more") if has_recipes else ""
        body += c.band(c.heading(f"{title} {c.badge(after)}", lead, id=c.slug(title)), swatches(names), c.tag("p", text), more, theme="pale" if index % 2 else "plain")
        entries.append((title, "Building blocks", c.slug(title)))
    return Page("items/building.html", "Building blocks", "Block families in The Doctor Who Mod: roundels, steel, Dalekanium, Citadel, Gallifrey stone and four kinds of wood.",
                body, "Items", "blocks decoration build wood stone chair door", entries, "places/ars_doorway")


def recipe_groups():
    """Every recipe once, by result name. Coloured blocks are shown in white, since the rest follow the same shape."""
    other_colours = tuple(f"{colour}_" for colour in COLOURS if colour != "white")
    coloured = ("chronoplasm_powder", "tardis_wall", "roundel_a", "roundel_b")
    groups = {}
    for recipe in c.data.recipes.values():
        result = strip_namespace(recipe["result"]["id"])
        if result.endswith(coloured) and result.startswith(other_colours):
            continue
        if result not in groups:
            groups[result] = c.recipes_for(result, include_stonecutting=True)
    return sorted(groups.items(), key=lambda pair: (c.data.name("dwm:" + pair[0]) if c.data.has_item(pair[0]) else c.data.name("minecraft:" + pair[0])))


def recipes():
    groups = recipe_groups()
    body = head("All recipes", "Type part of a name to find an item, or an ingredient to see what it makes.")
    cards = "".join(
        f'<div class="recipe-group" id="{c.slug(name)}">{cards}</div>' if cards else "" for name, cards in groups
    )
    body += c.band(
        '<div class="finder" data-finder hidden><label for="recipe-filter">Find a recipe</label><input id="recipe-filter" type="search" autocomplete="off" placeholder="Try “steel” or “ender pearl”"><p data-count aria-live="polite"></p></div>',
        c.tag("p", "TARDIS walls, roundels and chronoplasm powder are shown in white. The other 16 colours follow the same shapes."),
        f'<div class="recipes recipes--all" data-recipes>{cards}</div>')
    entries = [(c.data.name(f"dwm:{name}"), "Recipe", c.slug(name)) for name, cards in groups if cards and c.data.has_item(name)]
    return Page("items/recipes.html", "All recipes", "Every crafting, smelting and stonecutting recipe in The Doctor Who Mod.", body, "Items", "crafting craft make", entries, "places/ars")


def pages():
    parts = [sonic(), equipment(), tardis_gear(), materials(), plants(), building(), recipes()]
    icons = ["sonic_fourth_doctor", "laser_gun", "tardis_key", "zeiton_crystals", "moonlight_bloom", "steel_plating", "silver_dalekanium_ingot"]
    tiles = "".join(
        f'<a href="~/{page.path}">{c.icon(icon, "l")}<div><h2>{page.title}</h2><p>{escape(page.description)}</p></div></a>' for page, icon in zip(parts, icons)
    )
    body = head("Items and recipes", "What to make, what it does and where the parts come from. In the game, press G for the Field Guide.")
    body += c.band(f'<div class="doors">{tiles}</div>')
    body += c.band(
        c.heading("The Field Guide", "Press G in the game to open a book of recipes and how-tos. You are also given a copy when you first join a world.", id="field-guide")
        + c.bullets(["Search for a topic, and see a tick on each one you have read.",
                     "Missing ingredients show in red. Pin a recipe to the screen while you gather them.",
                     "The Creatures chapter explains how to deal with Weeping Angels."]), theme="pale")
    index = Page("items/index.html", "Items and recipes", "Sonic screwdrivers, tools, TARDIS gear, materials, plants, building blocks and every recipe.",
                 body, "Section", "crafting craft", [("Field Guide", "In-game book, press G", "field-guide")], "places/console")
    return [index, *parts]
