"""Planets: the overview and one page for each world."""

import json

from content.creatures import lineup
from generator import components as c
from generator.site import Page

MONDAS_AFTER = "1.9.0"
RADIATION = {
    "Thal Plateau": 0.15, "Petrified Jungle": 0.40, "Drammankin Mountains": 0.55,
    "Drammankin Mire": 0.80, "Irradiated Wastes": 0.95,
}
# Each correctly worn EVA suit piece takes this much off the reading.
SUIT_PIECE = 0.25

SUMMARY = [
    ("Gallifrey", "gal", "Red plains under a burnt orange sky. The gentlest place to land first, and the only one with tameable dogs.",
     [("Regions", "4"), ("Danger", "Ordinary night monsters"), ("Bring", "A sword")], None),
    ("Skaro", "ska", "A poisoned war world. Radiation burns you, and Dalek patrols shoot on sight.",
     [("Regions", "5"), ("Danger", "Radiation, Daleks"), ("Bring", "Full EVA suit")], None),
    ("Mondas", "mon", "Frozen and dark forever. Listen for marching Cybermen, then find the warm caverns below.",
     [("Regions", "4"), ("Danger", "Cyberman squads"), ("Bring", "Armour, a pickaxe")], MONDAS_AFTER),
]


def cards():
    return c.tag("div", *(
        f'<article class="planet-card theme-{name.lower()}">{c.image(f"places/{picture}", f"In-game view of {name}")}'
        f'<div><h3>{name} {c.badge(after)}</h3><p>{text}</p>{c.definitions(facts, "pairs")}'
        f'{c.link(f"~/planets/{name.lower()}.html", f"Explore {name}", "more")}</div></article>'
        for name, picture, text, facts, after in SUMMARY
    ), _class="grid grid--planet")


def structure_teasers(ids):
    from content.structures import BY_ID, teaser
    return c.grid(*(teaser(BY_ID[i], level=3) for i in ids), size="l")


def planet_page(name, picture, intro, facts, regions, creatures, structures, materials, extra="", after=None, keywords=""):
    theme = f"theme-{name.lower()}"
    body = c.upcoming_note(after, f"{name} is")
    body += (
        f'<section class="planet-hero {theme}">{c.image(f"places/{picture}", f"In-game view of {name}", lazy=False)}'
        f'<div class="wrap"><div class="planet-hero__text"><h1>{name}</h1><p class="lead">{intro}</p></div></div></section>'
    )
    body += c.tag("section", c.tag("div", c.definitions(facts), _class="wrap"), _class=f"fact-strip {theme}")
    body += c.band(
        c.heading("Regions", "Turn the biome dial on the console to pick where you land."),
        c.grid(*(
            c.tag("article", c.image(f"places/{image}", f"{title}"), c.tag("h3", title, id=c.slug(title)), c.tag("p", text), _class="tile")
            for title, image, text in regions
        ), size="l" if len(regions) == 4 else "m"),
    )
    body += extra
    body += c.band(c.heading("Who lives here"), lineup(creatures), theme=theme)
    if structures:
        body += c.band(c.heading("Structures"), structure_teasers(structures))
    rows = [(f'<span class="with-icon">{c.icon(icon)}{title}</span>', where, use) for icon, title, where, use in materials]
    body += c.band(c.heading("What to gather"), c.table(["Material", "Where", "What it is for"], rows, f"Materials on {name}"),
                   c.tag("p", c.link("~/items/materials.html", "All ores and materials"), " ", c.link("~/items/plants.html", "All plants"), _class="more"),
                   theme="pale" if structures else "plain")
    return Page(f"planets/{name.lower()}.html", name, f"{name} in The Doctor Who Mod: regions, creatures, structures and materials.", body, "Planet", keywords,
                [(title, f"Region, {name}", c.slug(title)) for title, _, _ in regions], f"places/{picture}")


def hearts_a_minute(exposure):
    """Damage grows with exposure: a full reading costs 15 hearts a minute."""
    return int(exposure * 150 + 0.5) / 10


def radiation_band():
    zones = "".join(
        f'<li data-zone="{level}"><span>{zone}</span><strong>Lose {hearts_a_minute(level):g} hearts a minute</strong>'
        f'<span class="bar__track" aria-hidden="true"><span style="width:{level * 100:.0f}%"></span></span></li>'
        for zone, level in RADIATION.items()
    )
    buttons = "".join(f'<button type="button" aria-pressed="{"true" if n == 0 else "false"}">{n}</button>' for n in range(5))
    left = (
        c.heading("Dress for the radiation", "Exposure hurts you every 2 seconds and ignores normal armour. Each piece of the EVA suit takes 25 points off the reading. It stops as soon as you leave.", id="radiation")
        + f'<div class="chips chips--square" role="group" aria-label="Suit pieces you are wearing" hidden><p>Suit pieces you are wearing</p>{buttons}</div>'
        + f'<p class="with-icon">{c.icon("eva_suit_helmet", "l")}{c.icon("radiation_meter", "l")}'
        + f'<span>Make the suit from yellow wool, and a radiation meter from iron, glass and redstone. {c.link("~/items/equipment.html#eva-suit", "See the recipes")}</span></p>'
    )
    return c.tag("section", c.tag("div", c.split(left, f'<ul class="zones">{zones}</ul>'), _class="wrap"),
                 _class="band theme-skaro", data_radiation=json.dumps(SUIT_PIECE))


def pages():
    index = Page(
        "planets/index.html", "Planets", "The three worlds of The Doctor Who Mod: Gallifrey, Skaro and Mondas.",
        '<section class="page-head vortex"><div class="wrap"><h1>Planets</h1><p class="lead">Three worlds, all reached by TARDIS. You need a planet locator circuit and 30 artron for each trip.</p></div></section>'
        + c.band(cards())
        + c.band(c.split(
            c.heading("How to get there") + c.tag("ol", *(c.tag("li", step) for step in [
                f'Fit a {c.link("~/tardis/index.html#circuits", "planet locator circuit")} to your console. It takes ferrite powder and an ender pearl.',
                "Check the artron tank. A trip to another world costs 30.",
                "Turn the planet locator dial until the world you want appears.",
                "Turn the biome dial to choose a region, then pull the lever.",
                "Read the environment panel before you open the doors."]), _class="bullets"),
            c.photo("console", "The First Doctor console room")), theme="pale"),
        "Section", "worlds dimensions travel", share_image="places/ska")
    skaro = planet_page(
        "Skaro", "ska", "The Thousand Year War ended here and left everything poisoned. Read the dial, suit up, then open the doors.",
        [("Getting there", "TARDIS with a planet locator"), ("Hostiles", "Daleks, Paradigm Daleks, mutants"), ("Radiation", "15% to 95%"), ("Safest region", "Thal Plateau")],
        [("Irradiated Wastes", "ska_wastes", "Sand and terracotta under a sickly sky. The most common region and the most radioactive. Fewer Dalek patrols than elsewhere."),
         ("Petrified Jungle", "ska_jungle", "Dense trunks turned to stone, with no leaves and no saplings. Groups of up to three Daleks. Ruined outposts."),
         ("Drammankin Mire", "ska_mire", "Mud, murky water and olive fog. Radiation is nearly as bad as the wastes, and patrols are common."),
         ("Drammankin Mountains", "ska_mount", "Stone, tuff and gravel heights. Home to intact outposts and ruined trenches."),
         ("Thal Plateau", "ska_thal", "Rare and comparatively safe. The only place you will find Thals, and the only farmland on Skaro.")],
        ["dalek", "paradigm_dalek", "dalek_mutant", "thal"], ["dalek-outpost", "dalek-trench", "thal-settlement"],
        [("dalekanium_ore", "Dalekanium ore", "Skaro only", "Silver ingots; add copper for bronze. Tools slightly better than steel, panels and riveted walls"),
         ("petrified_log", "Petrified logs", "Petrified Jungle", "Fireproof planks, stairs, slabs and walls. Mine with a pickaxe"),
         ("ashwheat_seeds", "Ashwheat", "Thal settlement fields", "Skaro's only crop. Ripe plants return seeds"),
         ("gravelight_fungus", "Gravelight", "Petrified Jungle and Mire", "A faint natural light"),
         ("varga_plant", "Varga Plant", "Very rare, three regions", "Avoid touching it: 5 seconds of poison")],
        radiation_band(), keywords="radiation daleks thals")
    gallifrey = planet_page(
        "Gallifrey", "gal", "Deep red grass, silver-trunked ash forests and no radiation at all. Come here for Zeiton to fuel the TARDIS.",
        [("Getting there", "TARDIS with a planet locator"), ("Hostiles", "Zombies, skeletons, creepers and other night monsters"), ("Radiation", "None to worry about"), ("Best reason to visit", "Zeiton and Azbantium")],
        [("Gallifrey Plains", "gal_plains", "Open red grass with scattered Ash trees, flowers of remembrance and moonlight blooms. Most wildlife is here."),
         ("Gallifrey Forest", "gal_forest", "Ash, Dark Ash and Cardinal trees. The only place Mewing Dogs live."),
         ("Gallifrey Wastes", "gal_wastes", "Deep red sand and tall saccharine cane, which grows here without water. No animals."),
         ("Gallifrey Badlands", "gal_bad", "Pale orange dunes of sand and sandstone, with saccharine cane. No animals here either.")],
        ["time_lord", "mewing_dog", "broakir", "flutterwing"], [],
        [("zeiton_ore", "Zeiton ore", "Gallifrey stone, all regions", "TARDIS fuel, and a cheaper route to late circuits. Needs an iron pickaxe"),
         ("azbantium_ore", "Azbantium ore", "Gallifrey stone, all regions", "Tools and armour. Needs a diamond pickaxe"),
         ("cardinal_log", "Ash, Dark Ash and Cardinal", "Plains and Forest", "Three full wood sets for building"),
         ("gallifrey_iron_ore", "Coal, iron, gold and diamond", "Gallifrey stone", "The usual drops, spread much as in the Overworld")],
        keywords="time lords zeiton azbantium")
    mondas = planet_page(
        "Mondas", "mon", "Earth's frozen twin, with no sun and no morning. Your ears matter more than your sword: patrols can be heard 40 blocks away.",
        [("Getting there", "TARDIS with a planet locator"), ("Hostiles", "CyberMondan squads"), ("Time of day", "Always night. Beds set your spawn but you cannot sleep"), ("Safest place", "Mondasian refuges")],
        [("Frost Plains", "mon_plains", "Frozen permafrost, snow and icebound seas. The most common region. One or two squads around you at a time."),
         ("Frostwood", "mon_wood", "Pale, leafless trees. Patrols are rarest here, so it is the best place to land."),
         ("Machine Fields", "mon_mach", "Bare stone and steel debris on the highlands. Two to four squads at once, and conversion facilities below."),
         ("Thermal Caverns", "mon_cave", "Warm moss, shallow pools and glowing ventcaps, about 45 blocks down. No patrols. You reach it on foot, not by TARDIS.")],
        ["cybermondan", "mondasian", "frostback", "lanternmoth"], ["conversion-facility", "cyberman-post", "homestead", "mondasian-refuge"],
        [("steel_scrap", "Steel scrap", "Dropped by CyberMondans", "Four make a steel ingot"),
         ("cyber_component", "Cyber component", "CyberMondans, 15% when you make the kill", "Steel lamps and the conversion chamber"),
         ("frostwood_log", "Frostwood", "Frostwood region", "A pale wood set. Saplings grow in the dark"),
         ("heatroot", "Heatroot", "Refuge farms", "As filling as a carrot. Grows without light beside thermal moss"),
         ("frost_lichen", "Frost lichen", "Frost Plains", "Breeds Frostbacks"),
         ("ventcap", "Ventcap", "Thermal Caverns", "A light source you can place on any full block")],
        after=MONDAS_AFTER, keywords="cybermen ice night")
    return [index, gallifrey, skaro, mondas]
