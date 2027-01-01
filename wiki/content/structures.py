"""Structures: the overview and one page each. Loot chances come from the mod's loot tables."""

from dataclasses import dataclass, field

from content.creatures import lineup
from generator import components as c
from generator.site import Page

MONDAS = "1.9.0"


@dataclass
class Structure:
    id: str
    title: str
    world: str
    picture: str
    summary: str
    where: str
    guards: str
    offers: str
    facts: list
    parts: list
    parts_title: str
    tips: list
    creatures: list
    gallery: list = field(default_factory=list)
    chest: str | None = None
    chest_note: str = ""
    after: str | None = None
    keywords: str = ""

    @property
    def path(self):
        return f"structures/{self.id}.html"


STRUCTURES = [
    Structure(
        "dalek-outpost", "Dalek outpost", "Skaro", "outpost_wide",
        "A riveted checkpoint, sometimes with a watchtower, barricade or sensor mast attached.",
        "Irradiated Wastes and Drammankin Mountains. Ruined ones in the Petrified Jungle",
        "About 4 to 8 Daleks, or 1 to 3 in ruins", "One chest: Dalekanium, metals, redstone, rarely a radiation meter",
        [("Regions", "Wastes and Mountains, ruins in the Jungle"), ("Guards", "4 to 8, or 1 to 3 in ruins"), ("Chests", "One, in the core"), ("Respawning", "Never, for guards or loot")],
        [("The core", "A small fort of silver walls on a bronze floor, with one doorway. The chest and a technician are inside."),
         ("Watchtower", "A lookout on top raises the alarm across 48 blocks. Deal with it first."),
         ("Barricade", "A low wall with its own sentry."),
         ("Sensor mast", "A lit mast tended by a technician.")],
        "What you will find",
        ["Look for the tower before you walk up. No tower means no lookout.",
         "Draw guards out one or two at a time from beyond the walls.",
         "Run more than 40 blocks and garrisoned Daleks turn back.",
         "New to Skaro? Start with a ruin in the Petrified Jungle. It has the same chest and far fewer guards.",
         "Take the walls home. They are Dalekanium panels and riveted walls."],
        ["dalek", "paradigm_dalek", "dalek_mutant"],
        [("outpost", "The core and its watchtower")], "skaro/dalek_outpost", keywords="base fort checkpoint loot"),
    Structure(
        "dalek-trench", "Dalek trench", "Skaro", "trench",
        "A firing line cut two blocks into the ground. It zigzags, so you can never see its whole length.",
        "Irradiated Wastes. Ruined ones in the Petrified Jungle and Drammankin Mountains",
        "Gate sentries, gunners, couriers and bunker crews", "One chest in the checkpoint, the same loot as an outpost",
        [("Regions", "Wastes, ruins in the Jungle and Mountains"), ("Guards", "Four gate sentries and crews along the line"), ("Chests", "One, in the checkpoint yard"), ("Respawning", "Never, for guards or loot")],
        [("Checkpoint yard", "A sunken yard in the middle with gates north and south. Four sentries always stand here, beside the only chest."),
         ("Zigzags", "The lane turns four times in each stretch. A blast or a laser cannot travel the length of the line."),
         ("Bunkers", "Half-buried rooms off side doorways: a gun nest with firing slits, or a depot with technicians."),
         ("End caps", "Both arms end in a closed wall, with a gunner facing back down the trench.")],
        "How it is laid out",
        ["Go straight for the yard if you only want the chest. The arms hold no loot.",
         "Drop in through the gaps in the parapet, not through a gate.",
         "Use the corners. Fight from one bend to the next.",
         "Listen behind you. Couriers run the whole line."],
        ["dalek", "paradigm_dalek", "dalek_mutant"],
        [("trench_side", "A trench on open ground")], "skaro/dalek_outpost", keywords="bunker gunner battlefield loot"),
    Structure(
        "thal-settlement", "Thal settlement", "Skaro", "thal",
        "A shelter, three to five huts, two fields and a watch post, joined by paths.",
        "Thal Plateau, rare", "None. Dalek patrols do not spawn inside", "Shelter, beds, Ashwheat seeds, and battles to join",
        [("Region", "Thal Plateau only"), ("Residents", "About 5 to 13 Thals"), ("Chests", "None"), ("Safety", "No monsters spawn inside")],
        [("Shelter", "The biggest building, with a table, seats and beds. Two or three Thals live here."),
         ("Huts", "Three to five homes of petrified wood, with one or two Thals in each."),
         ("Fields", "Two watered fields of Ashwheat, the only crop on Skaro. Ripe plants return seeds."),
         ("Watch post", "A tower with a ladder inside and a railed platform. A good place to look out for Daleks.")],
        "What is there",
        ["Rest here. It is the only region of Skaro with radiation as low as 15%, and one suit piece blocks all of it.",
         "Take Ashwheat seeds with you. The Thal Plateau is the only place on Skaro where crops grow.",
         "Settlements are rare and can be kilometres apart, so save a waypoint when you find one."],
        ["thal", "dalek"], [("ska_thal", "The Thal Plateau, home of the settlements")], keywords="village farm battle ashwheat"),
    Structure(
        "conversion-facility", "Conversion facility", "Mondas", "cf_outside",
        "A Cyberman dungeon buried under Mondas. Up to 27 guards, and a vault that always holds diamonds.",
        "Under the Machine Fields", "13 to 27 CyberMondans", "Chests in most rooms, and a vault with diamonds",
        [("Region", "Machine Fields"), ("How rare", "Roughly one per 1,600 blocks"), ("Guards", "13 to 27 CyberMondans"), ("Respawning", "Never, for guards or loot")],
        [], "", ["Clear one room at a time. Each room is its own squad, so a fight does not wake the rest.",
                 "Land in Frostwood and walk in. Machine Fields has the most patrols on the planet.",
                 "CyberMondans are slow and barely move when hit. Step back between swings, do not rely on knockback.",
                 "Guards do not chase you more than 40 blocks from their post."],
        ["cybermondan", "mondasian"], after=MONDAS, chest="mondas/conversion_facility", keywords="dungeon vault diamonds cybermen loot"),
    Structure(
        "cyberman-post", "Cyberman post", "Mondas", "post",
        "A lit steel checkpoint or signal relay with open doorways.",
        "Machine Fields and Frost Plains", "3 to 6 CyberMondans", "One chest: steel, redstone, sometimes a cyber component",
        [("Regions", "Machine Fields and Frost Plains"), ("Guards", "3 to 6 CyberMondans"), ("Chests", "One"), ("Respawning", "Never, for guards or loot")],
        [("Checkpoint", "A guardhouse behind a walled forecourt."), ("Relay", "An open-sided pavilion around a signal mast. Easier to see into, and to be seen in."),
         ("No doors", "Neither version has a door, so guards can walk straight out to you.")],
        "Two versions",
        ["Count the guards from a distance. Three posts are always manned; three more are a coin toss.",
         "One guard's alarm brings all of them, so be ready before you strike.",
         "Take the steel plating too. A stone pickaxe is enough."],
        ["cybermondan"], [("post_relay", "A signal relay"), ("post_inside", "Inside a relay, beside the chest")], "mondas/cyberman_post",
        after=MONDAS, keywords="checkpoint relay steel loot"),
    Structure(
        "homestead", "Homestead", "Mondas", "home",
        "An abandoned brick cottage or farmhouse, open to the sky.",
        "Frost Plains and Frostwood", "None", "One chest of household things, and a roof for the night",
        [("Regions", "Frost Plains and Frostwood"), ("Guards", "None"), ("Chests", "One"), ("How rare", "The most common landmark on Mondas")],
        [("Cottage", "A cold hearth and a hole in the roof."), ("Farmhouse", "Most of the roof is gone. There is an empty animal pen beside it.")],
        "Two versions",
        ["A good first stop on Mondas. Patch the roof and you have a base.",
         "Take the Frostwood saplings if you find any. They grow in the dark."],
        ["frostback"], [("home_cottage", "A cottage on the Frost Plains"), ("home_inside", "Inside a farmhouse")], "mondas/homestead",
        after=MONDAS, keywords="house cottage farm ruin loot"),
    Structure(
        "mondasian-refuge", "Mondasian refuge", "Mondas", "ref",
        "A brick village in its own cavern. Look for a small hut with four lanterns and climb down the ladder.",
        "Thermal Caverns, about one per 950 blocks", "None. Monsters cannot spawn here", "A safe place to rest, and your first Heatroot",
        [("Region", "Thermal Caverns"), ("How rare", "About one per 950 blocks"), ("Residents", "8 to 10 Mondasians"), ("Chests", "None")],
        [("The hut", "A small brick hut on the surface, with a lantern on each corner. This is what to look for."),
         ("The ladder", "It goes straight down to the village, with a landing and a lantern every 8 blocks."),
         ("Homes", "Four or five, with two residents in each."),
         ("Farms and pool", "Two fenced Heatroot farms and a warm pool, joined by gravel paths.")],
        "What is there",
        ["Cybermen cannot spawn here, but they can walk in after you. Lose any patrol first.",
         "Take some Heatroot and thermal moss. Together they make a farm that needs no light.",
         "Residents who die are not replaced, so treat them well."],
        ["mondasian", "lanternmoth"], [("ref_surface", "The hut on the surface"), ("ref_home", "One of the homes"), ("ref_farm", "A Heatroot farm")],
        after=MONDAS, keywords="village safe heatroot farm ladder"),
]
BY_ID = {structure.id: structure for structure in STRUCTURES}


def teaser(structure, level=2):
    facts = c.definitions([("Where", structure.where), ("Guards", structure.guards), ("Offers", structure.offers)], "pairs")
    return (
        f'<article class="tile">{c.image(f"places/{structure.picture}", structure.title)}'
        f'<h{level}>{c.link("~/" + structure.path, structure.title)} {c.badge(structure.after)}</h{level}><p>{structure.summary}</p>{facts}</article>'
    )


def gallery(pictures):
    return c.grid(*(c.photo(path, caption, caption) for path, caption in pictures))


FLOOR_PLAN = [
    ("Control room", "and vault", 27, 0, 15, 15, "vault"), ("Conversion room", "", 27, 15, 15, 19, "room"),
    ("Hall", "", 26, 34, 17, 17, "room"), ("Ward", "", 11, 36, 15, 13, "room"), ("Ward", "", 43, 36, 15, 13, "room"),
    ("Side room", "", 0, 37, 11, 11, "room"), ("Side room", "", 58, 37, 11, 11, "room"),
    ("", "", 32, 51, 5, 9, "room"), ("Stairs up", "", 25, 60, 19, 15, "stairs"),
]


def floor_plan():
    width, height = 69, 75
    rooms = "".join(
        f'<div class="plan__{kind}" style="left:{x / width * 100:.2f}%;top:{y / height * 100:.2f}%;width:{w / width * 100:.2f}%;height:{h / height * 100:.2f}%">'
        f"<b>{name}</b>{f'<span>{note}</span>' if note else ''}</div>"
        for name, note, x, y, w, h, kind in FLOOR_PLAN
    )
    return (
        '<figure class="plan"><div role="img" aria-label="Floor plan: stairs lead through a passage to the hall, with a ward and side room to each side, '
        f'then the conversion room, control room and vault ahead">{rooms}</div><figcaption>Floor plan. Room sizes are to scale.</figcaption></figure>'
    )


def facility_sections():
    route = [
        ("Blockhouse", "Two guards at an open door, under a lit mast. Stairs lead down 18 blocks."),
        ("Passage and hall", "The passage may have a gate, but it is never sealed. The hall is the hub: wards on both sides, conversion room ahead."),
        ("Two wards", "Beds or cells, with a chest in each. The side room behind is a store, power room or barracks. Stores hold a chest too."),
        ("Conversion room", "Chambers along the walls or in a ring, and a chest."),
        ("Control room", "A chest, and a steel door at the back with a button beside it. That is the vault."),
    ]
    steps = "".join(c.tag("li", c.tag("h3", name), c.tag("p", text)) for name, text in route)
    rooms = [("cf_hall", "The hall"), ("cf_ward_beds", "A ward"), ("cf_conversion_line", "The conversion room"),
             ("cf_barracks", "Barracks"), ("cf_control_room", "The control room"), ("cf_store", "The store")]
    return (
        c.band(c.split(
            c.heading("The way through", "The layout never changes, though the rooms themselves come in two or three versions. Only the vault has a door.") + f'<ol class="route">{steps}</ol>',
            floor_plan()), theme="theme-mondas")
        + c.band(c.heading("Inside"), gallery(rooms))
    )


def vault():
    pools = c.data.chest("mondas/conversion_facility_vault")
    certain = [pool["entries"][0] for pool in pools[:2]]
    lines = [
        f'<li>{c.ingredient_icon(entry["item"], "m")}{entry["amount"][0]} to {entry["amount"][1]} {c.data.name(entry["item"]).lower()}s</li>' for entry in certain
    ]
    lines.append(f'<li>{c.icon("steel_sword")}An enchanted steel sword, pickaxe or axe</li>')
    low, high = pools[3]["rolls"]
    return (
        '<div class="panel">' + c.heading("The vault, always", "Found behind the control room.") + f'<ul class="certain">{"".join(lines)}</ul>'
        + f"<p>Plus {low} to {high} more finds from steel, gold, redstone blocks, steel lamps, golden apples, ender pearls, an enchanted book or a conversion chamber.</p></div>"
    )


def structure_page(s):
    theme = f"theme-{s.world.lower()}"
    body = c.upcoming_note(s.after, f"{s.title}s are" if s.title != "Conversion facility" else "Conversion facilities are")
    body += (
        f'<section class="place-hero {theme}"><div class="place-hero__text"><h1>{s.title}</h1><p class="lead">{s.summary}</p></div>'
        f'{c.image(f"places/{s.picture}", s.title, lazy=False)}</section>'
    )
    body += c.tag("section", c.tag("div", c.definitions(s.facts), _class="wrap"), _class=f"fact-strip {theme}")
    if s.id == "conversion-facility":
        body += facility_sections()
    else:
        parts = (c.tag("div", c.tag("h3", a), c.tag("p", b), _class="point") for a, b in s.parts)
        body += c.band(c.heading(s.parts_title), c.grid(*parts, size="s"))
        if s.gallery and len(s.gallery) > 1:
            body += c.band(gallery(s.gallery))
    if s.chest:
        low, high = c.data.chest(s.chest)[0]["rolls"]
        loot = c.heading("What is in the chest" if s.id != "conversion-facility" else "Room chests", f"The chance of finding each thing in one chest. A chest rolls {low} to {high} times.") + c.loot_bars(s.chest)
        side = vault() if s.id == "conversion-facility" else ""
        body += c.band(c.split(loot, side) if side else loot, theme="pale")
    if s.id == "thal-settlement":
        body += c.band(c.split(
            c.heading("When battle comes", "Now and then the Daleks attack. A message tells you when it starts.")
            + c.bullets(["Two to four Daleks arrive from 40 to 60 blocks away.", "Thals within 48 blocks arm themselves with laser guns, and two or three armed Thals join them.",
                         "It ends when one side is wiped out, or after 3 minutes.", "The next battle is at least 10 minutes away."]),
            c.photo("ska_daleks", "Daleks on Skaro")), theme="theme-skaro")
    advice = c.heading("Plan the raid" if s.chest and s.guards != "None" else "Good to know") + c.bullets(s.tips)
    aside = c.photo(s.gallery[0][0], s.gallery[0][1]) if len(s.gallery) == 1 else ""
    body += c.band(c.split(advice, aside) if aside else advice)
    body += c.band(c.heading("Who is there"), lineup(s.creatures),
                   c.tag("p", c.link(f"~/planets/{s.world.lower()}.html", f"Read about {s.world}"), _class="more"), theme="vortex")
    return Page(s.path, s.title, f"{s.title} on {s.world} in The Doctor Who Mod: where to find it, who guards it and what it holds.",
                body, f"Structure, {s.world}", s.keywords, share_image=f"places/{s.picture}")


def pages():
    sections = "".join(
        c.band(c.heading(f"On {world}"), c.grid(*(teaser(s, 3) for s in STRUCTURES if s.world == world), size="l"), theme=theme)
        for world, theme in (("Skaro", "plain"), ("Mondas", "pale"))
    )
    overworld = c.band(c.split(
        c.heading("In the Overworld") + c.tag("h3", "Police box") + c.tag("p", "A TARDIS standing on the surface, waiting for an owner. They are rare, so travel far. The first player through the doors claims it.")
        + c.tag("p", c.link("~/tardis/index.html", "Read about the TARDIS"), _class="more"),
        '<div class="standing">' + c.image("exteriors/second_doctor_box", "A police box TARDIS") + "</div>"))
    index = Page("structures/index.html", "Structures", "Every structure in The Doctor Who Mod: where it is, who guards it and what it offers.",
                 '<section class="page-head vortex"><div class="wrap"><h1>Structures</h1><p class="lead">Seven kinds of place worth the walk, from an empty cottage to a dungeon with 27 guards. Gallifrey has none yet.</p></div></section>'
                 + sections + overworld, "Section", "buildings dungeons loot chests villages", share_image="places/cf_outside")
    return [index, *(structure_page(s) for s in STRUCTURES)]
