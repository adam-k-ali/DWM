"""Creatures: the overview with filters, and one page each."""

from dataclasses import dataclass, field

from generator import components as c
from generator.site import Page

EGG_ONLY = "Spawn egg only"
WORLDS = ["Overworld", "Gallifrey", "Skaro", "Mondas", EGG_ONLY]
TEMPERS = ["Hostile", "Peaceful", "Tameable"]
# The strongest creature in the mod sets the full length of each bar.
MOST = {"health": 60, "attack": 14, "armour": 10}
# Vanilla zombie speed, a pace every player knows.
ZOMBIE_SPEED = 0.23
MONDAS = "1.9.0"


@dataclass
class Creature:
    id: str
    title: str
    world: str
    temper: str
    ability: str
    where: str
    drops: str
    intro: str
    behaviour: list
    tips: list
    related: list
    looks: list
    looks_note: str = ""
    attack_label: str = "Attack"
    attack_note: str = ""
    after: str | None = None
    place: tuple | None = None
    extra: str = ""
    keywords: str = ""
    pages: list = field(default_factory=list)

    @property
    def path(self):
        return f"creatures/{self.id.replace('_', '-')}.html"

    @property
    def image(self):
        return f"creatures/{self.looks[0][1]}"

    @property
    def theme(self):
        return "theme-egg" if self.world == EGG_ONLY else f"theme-{self.world.lower()}"

    @property
    def stats(self):
        values = c.data.creature(self.id)
        return {
            "health": values["max_health"],
            "attack": values.get("attack_damage", 0),
            "armour": values.get("armor", 0),
            "knockback": values.get("knockback_resistance", 0),
            "speed": values.get("movement_speed", 0),
            "sight": values.get("follow_range"),
        }


DALEK_JOBS = c.band(
    c.heading("Jobs in a garrison", "Wild Daleks wander. Those at outposts and in trenches each have a post, and return to it when a fight ends."),
    c.table(["Job", "What it does when nobody is there", "Why it matters"], [
        ("Sentry", "Stands at a doorway and sweeps its eyestalk", "You cannot slip in unseen"),
        ("Lookout", "Watches from a raised platform", "Raises the alarm across 48 blocks, twice the usual range"),
        ("Patrol", "Walks a ring around its post, pausing at each point", "Wait for it to pass"),
        ("Technician", "Moves between workstations", "Often stands beside the chest"),
        ("Gunner", "Holds a firing step and sweeps a wide arc", "Covers a stretch of trench"),
        ("Courier", "Runs back and forth along a trench", "Can turn up behind you"),
    ], "Dalek garrison jobs"),
)

ANGEL_TOUCH = c.band(
    c.heading("What its touch does", "Each time it reaches you, one of two things happens. The odds are even."),
    c.grid(
        c.tag("div", c.tag("h3", "It hits"), c.tag("p", "14 damage, or seven hearts. Two hits kill an unarmoured player."), _class="point"),
        c.tag("div", c.tag("h3", "It sends you away"), c.tag("p", "You land in a safe spot between 64 and 1,000 blocks from where you stood, in the same world. It cannot do this again for 5 seconds."), _class="point"),
    ),
    theme="pale",
)

CREATURES = [
    Creature(
        "dalek", "Dalek", "Skaro", "Hostile",
        "Fires a laser every 2 seconds from up to 16 blocks. Takes off when you climb out of reach.",
        "Every region of Skaro. Groups of 1 to 3 in the Petrified Jungle, Drammankin Mire and Mountains; 1 or 2, less often, in the Irradiated Wastes and on the Thal Plateau. Outposts and trenches have their own garrisons.",
        "Nothing. One in four releases a mutant",
        "It glides, it shoots, and climbing a pillar will not save you.",
        [("Laser", "One bolt about every 2 seconds, from up to 16 blocks away. It needs to see you before it starts."),
         ("Flight", "If you are more than 2.5 blocks above it, or it cannot walk to you, it takes off and keeps firing."),
         ("Shared targets", "An idle Dalek within 16 blocks can join in when a companion spots you."),
         ("The mutant inside", "One in four destroyed Daleks releases a mutant that comes straight for you.")],
        ["Break line of sight. Corners beat pillars.",
         "Fight at an outpost from outside its walls, so only one or two guards see you.",
         "Run more than 40 blocks from the post of a garrisoned Dalek and it gives up.",
         "Keep your sword out after the casing breaks, in case of a mutant.",
         "Do not hunt them for loot. The chest they guard is the prize."],
        ["paradigm_dalek", "dalek_mutant", "thal"],
        [("Time War bronze", "dalek_time_war"), ("1963", "dalek"), ("Time War dark", "dalek_dark")],
        "The silver and blue 1963 casing is the most common. The bronze Time War casing and its scorched dark version have a glowing eye. All three fight the same way.",
        attack_label="Laser damage",
        place=("ska_daleks", "Daleks and a TARDIS in the Drammankin Mountains"), extra=DALEK_JOBS,
        keywords="exterminate laser casing 1963 time war bronze",
        pages=["structures/dalek-outpost.html", "structures/dalek-trench.html"],
    ),
    Creature(
        "paradigm_dalek", "Paradigm Dalek", "Skaro", "Hostile",
        "Laser reaches 20 blocks. Cannot be knocked back. Five colours, from Drone red to the rare Supreme white.",
        "Alone and rarely, in any region of Skaro.",
        "Nothing. One in four releases a mutant",
        "Bigger, tougher and better armoured than the Daleks around it.",
        [("Longer reach", "Its laser hits from up to 20 blocks, 4 more than an ordinary Dalek."),
         ("Immovable", "Knockback does nothing to it, so you cannot push it off a ledge."),
         ("Slower", "It moves a little slower than an ordinary Dalek, and stands about 1.4 times as tall."),
         ("Same tricks", "It flies, shares targets and can hide a mutant, like any Dalek.")],
        ["Listen for one voice. It travels alone, so you can pick your ground.",
         "Stay beyond 20 blocks until you are ready to fight.",
         "Fight around a corner. Its size makes tight spaces work for you."],
        ["dalek", "dalek_mutant", "thal"],
        [("Drone", "paradigm_drone"), ("Strategist", "paradigm_strategist"), ("Scientist", "paradigm_scientist"), ("Eternal", "paradigm_eternal"), ("Supreme", "paradigm_supreme")],
        "The colour shows rank only. Drones are the most common and the Supreme is the rarest, but all five fight the same way.",
        attack_label="Laser damage", keywords="drone strategist scientist eternal supreme laser",
    ),
    Creature(
        "dalek_mutant", "Dalek Mutant", "Skaro", "Hostile",
        "Leaps at whoever broke its casing.",
        "Only inside a Dalek. One in four destroyed Daleks releases one.",
        "Nothing",
        "What is left when the casing breaks. Small, slow and very angry.",
        [("Revenge", "It goes straight for whoever destroyed its casing."),
         ("Leap", "It crawls slowly, then jumps the last few blocks.")],
        ["Keep your sword out for a moment after every Dalek you destroy.",
         "Step back as it leaps. It is slow to catch up."],
        ["dalek", "paradigm_dalek"], [("Mutant", "dalek_mutant")], keywords="kaled",
    ),
    Creature(
        "cybermondan", "CyberMondan", "Mondas", "Hostile",
        "Marches in squads of 3 to 5. When one sees you, the whole squad attacks.",
        "The surface of Mondas, most often in the Machine Fields. Also guards Cyberman posts and conversion facilities.",
        "0 to 2 steel scrap. 15% chance of a cyber component when a player makes the kill, plus 5% for each level of Looting",
        "The first Cybermen. One is manageable. They do not come alone.",
        [("Squads", "They march together. A target seen by one is known to every squadmate within 40 blocks."),
         ("Footsteps", "You can hear a patrol marching from 40 blocks away."),
         ("Short memory", "Stay out of sight for 5 seconds and they give up."),
         ("Hunters", "They chase Mondasians, and Frostbacks bolt from them.")],
        ["Stop and listen before you cross open ground.",
         "Get behind a hill as soon as you are seen. Five seconds is all you need.",
         "Step back between swings. They hardly move when hit.",
         "Use Looting for cyber components, which make steel lamps."],
        ["cybus_cyberman", "cybermaster", "mondasian"], [("CyberMondan", "cybermondan")],
        after=MONDAS, place=("post", "A Cyberman checkpoint on Mondas"), keywords="cyberman cybermen steel scrap",
        pages=["structures/cyberman-post.html", "structures/conversion-facility.html"],
    ),
    Creature(
        "cybus_cyberman", "Cybus Cyberman", EGG_ONLY, "Hostile",
        "Electric grip: every hit slows you for 2 seconds.",
        "It does not spawn in the wild yet. Use its spawn egg in creative mode.", "Nothing",
        "Heavy steel from a parallel Earth, with hands that carry a charge.",
        [("Electric grip", "Every hit gives you Slowness II for 2 seconds, so it is hard to get away once it has you."),
         ("Heavy armour", "Its 8 armour points match a Paradigm Dalek.")],
        ["Do not let it land the first hit. Fight with room behind you.", "Drink milk to clear the slowness."],
        ["cybermondan", "cybermaster", "weapons_grade_cyberman"], [("Cybus", "cybus_cyberman")],
        after=MONDAS, keywords="cyberman cybermen",
    ),
    Creature(
        "cybermaster", "Cybermaster", EGG_ONLY, "Hostile",
        "Wrist laser with 16 block range. Regenerates to full health the first time you kill it.",
        "It does not spawn in the wild yet. Use its spawn egg in creative mode.", "Nothing",
        "A Cyberman built from a Time Lord. Killing it once is not enough.",
        [("Regeneration", "The first killing blow returns it to full health instead, with 3 seconds of heavy damage resistance. It works once."),
         ("Wrist laser", "Fires every 2 seconds at anything within 16 blocks.")],
        ["Back off while it regenerates. Hits in those 3 seconds are mostly wasted.",
         "Save your best weapon for its second life.", "Break line of sight between shots."],
        ["cybermondan", "cybus_cyberman", "time_lord"], [("Cybermaster", "cybermaster")],
        after=MONDAS, keywords="cyberman cybermen regenerate time lord",
    ),
    Creature(
        "weapons_grade_cyberman", "Weapons-Grade Cyberman", EGG_ONLY, "Hostile",
        "Dashes at distant targets. Repeated hits of one damage type weaken by up to 60%, so switch weapons.",
        "It does not spawn in the wild yet. Use its spawn egg in creative mode.", "Nothing",
        "It learns how you fight, then runs you down.",
        [("Adaptation", "Each repeated hit of the same damage type does 20% less, down to 40% of its strength. It forgets after 10 seconds."),
         ("Dash", "If you are 6 to 24 blocks away it can sprint at more than double speed for 1.5 seconds, then waits 6 seconds.")],
        ["Alternate a sword and a bow, so it never adapts fully.",
         "Stay either close or beyond 24 blocks. The middle is where it dashes."],
        ["cybermondan", "cybus_cyberman", "cybermaster"], [("Weapons-Grade", "weapons_grade_cyberman")],
        after=MONDAS, keywords="cyberman cybermen adapt dash",
    ),
    Creature(
        "weeping_angel", "Weeping Angel", "Overworld", "Hostile",
        "Frozen while anything looks at it. Its touch hits hard or throws you up to 1,000 blocks away.",
        "Caves in the Overworld, at least 8 blocks below sea level with no open sky. Always alone, and rare.",
        "Nothing",
        "A statue that only moves when nobody is looking. Do not turn your back.",
        [("Frozen by sight", "While any player within 64 blocks looks at it, it cannot move, attack or be pushed. Glass does not block your gaze, and neither does darkness."),
         ("Fast", "Look away and it moves about twice as fast as a zombie."),
         ("Another angel counts", "Two angels that face each other with their eyes uncovered hold each other still.")],
        ["Keep it in view and walk backwards.",
         "With a friend, take turns. Any player's gaze is enough.",
         "Light your way so you see it in time. Light alone does not stop it.",
         "Carry a compass, in case it sends you somewhere new."],
        ["time_lord", "dalek"], [("Limestone", "weeping_angel_limestone"), ("Mossy", "weeping_angel_mossy"), ("Slate", "weeping_angel_slate")],
        "Each angel is one of three stones, chosen at random. They behave the same way. This creature is still experimental, so expect its numbers to change.",
        after=MONDAS, extra=ANGEL_TOUCH, keywords="statue blink stone",
    ),
    Creature(
        "thal", "Thal", "Skaro", "Peaceful",
        "Runs from Daleks. Takes up a laser gun when a battle breaks out near its settlement.",
        "Thal settlements on the Thal Plateau. Two or three live in the shelter and one or two in each hut.", "Nothing",
        "The survivors of the Thousand Year War. They farm, and they keep watch.",
        [("Flight", "Runs from any Dalek within 12 blocks, opening doors on the way."),
         ("Armed in battle", "When Daleks attack the settlement, Thals pick up laser guns with a range of 16 blocks. Their bolts hurt Daleks, not each other."),
         ("No trades", "They do not trade.")],
        ["Defend the settlement during a battle. It ends when one side is wiped out, or after 3 minutes.",
         "Settlements are the safest place to rest on Skaro. Dalek patrols do not spawn inside."],
        ["dalek", "mondasian"], [("First", "thal_1"), ("Second", "thal_2"), ("Third", "thal_3"), ("Fourth", "thal_4")],
        "Thals come in four looks.", attack_label="Laser damage, in battle", place=("thal_close", "Thals outside their shelter"),
        keywords="settlement battle", pages=["structures/thal-settlement.html"],
    ),
    Creature(
        "mondasian", "Mondasian", "Mondas", "Peaceful",
        "Never fights. Runs from Cybermen within 12 blocks.",
        "Refuges in the Thermal Caverns, two to a home.", "Nothing",
        "The last people of Mondas who are still people.",
        [("Hiding", "They live only in underground refuges, where monsters cannot spawn."),
         ("Flight", "They run from any Cyberman within 12 blocks."),
         ("Not replaced", "If the residents of a refuge die, no new ones come.")],
        ["Shut the door behind you. Do not lead a patrol down the ladder."],
        ["cybermondan", "thal"], [("First", "mondasian_1"), ("Second", "mondasian_2"), ("Third", "mondasian_3")],
        "Mondasians come in three looks.", after=MONDAS, place=("ref_home", "A home in a Mondasian refuge"),
        keywords="refuge", pages=["structures/mondasian-refuge.html"],
    ),
    Creature(
        "frostback", "Frostback", "Mondas", "Peaceful",
        "Bolts from Cybermen it can see, so a running herd warns you of a patrol. Breeds with frost lichen.",
        "Frost Plains and Frostwood, in herds of 3 to 6.", "1 to 3 mutton and up to 2 leather",
        "Shaggy, calm, and the best alarm on Mondas.",
        [("Early warning", "It bolts from a Cyberman within 24 blocks. If a herd runs, look where it came from."),
         ("Breeding", "Feed two adults frost lichen, which grows on the Frost Plains.")],
        ["Keep a pen near your base for food, leather and warning.", "Do not chase a running herd towards the thing it fled."],
        ["lanternmoth", "cybermondan"], [("Adult", "frostback"), ("Calf", "frostback_calf")], after=MONDAS,
        place=("mon_plains", "The Frost Plains of Mondas"), keywords="food mutton leather animal",
    ),
    Creature(
        "lanternmoth", "Lanternmoth", "Mondas", "Peaceful",
        "A glowing flyer that gathers over thermal moss.",
        "The Thermal Caverns, in groups of 2 to 4.", "Nothing",
        "A drifting light in the only warm place on Mondas.",
        [("Glow", "Its body shines in the dark, so you can see a group from far across a cavern."),
         ("Moss", "It gathers over thermal moss, which also grows Heatroot.")],
        ["Follow them to find moss, and look for a refuge nearby."],
        ["frostback", "flutterwing"], [("Lanternmoth", "lanternmoth")], after=MONDAS,
        place=("mon_cave", "The Thermal Caverns"), keywords="cave light animal",
    ),
    Creature(
        "mewing_dog", "Mewing Dog", "Gallifrey", "Tameable",
        "Tame it with bones and it follows, sits and fights for you. Tamed dogs have 40 health.",
        "The Gallifrey Forest.", "Up to 2 leather",
        "Looks like a dog, sounds like a cat, and will follow you anywhere.",
        [("Taming", "Use bones on a wild one until hearts appear. It then follows you and joins your fights."),
         ("Tougher when tame", "A wild dog has 8 health. A tamed one has 40."),
         ("Sit and stay", "Use an empty hand on your dog to make it sit or follow.")],
        ["Bring a stack of bones to Gallifrey. Skeletons spawn there at night if you forget.",
         "Leave it sitting at home before you visit Skaro. It has no radiation suit."],
        ["broakir", "flutterwing", "time_lord"], [("Mewing Dog", "mewing_dog")],
        place=("gal_forest", "The Gallifrey Forest"), keywords="pet wolf tame bones",
    ),
    Creature(
        "time_lord", "Time Lord", "Gallifrey", "Peaceful",
        "Wanders and opens doors, in four robe styles. No trades yet.",
        "Gallifrey Plains and Forest.", "Nothing",
        "Citizens of Gallifrey, out for a walk and in no hurry.",
        [("Harmless", "They wander, open doors and never attack."), ("No trades", "They have nothing to sell you yet.")],
        ["Build near the plains if you want company."],
        ["mewing_dog", "broakir", "flutterwing"],
        [("First", "time_lord_1"), ("Second", "time_lord_2"), ("Third", "time_lord_3"), ("Fourth", "time_lord_4")],
        "Time Lords wear one of four robes.", place=("gal_plains", "The Gallifrey Plains"), keywords="gallifreyan robes",
    ),
    Creature(
        "broakir", "Broakir", "Gallifrey", "Peaceful",
        "A grazing animal that panics when hurt. It cannot be ridden or bred.",
        "Gallifrey Plains and Forest.", "Up to 2 leather",
        "A long-legged grazer of the red plains.",
        [("Skittish", "It runs when hurt."), ("Wild", "You cannot ride or breed it.")],
        ["Hunt it for leather if you arrive without any."],
        ["flutterwing", "mewing_dog", "time_lord"], [("Broakir", "broakir")],
        place=("gal_plains", "The Gallifrey Plains"), keywords="animal leather",
    ),
    Creature(
        "flutterwing", "Flutterwing", "Gallifrey", "Peaceful",
        "A large flying insect in four species.",
        "Gallifrey Plains and Forest.", "Nothing",
        "Broad wings over red grass. There are four species to spot.",
        [("Flight", "It drifts over grass and through trees, and does no harm.")],
        ["Try to find all four species in one visit."],
        ["broakir", "lanternmoth", "time_lord"],
        [("Blue crystal", "flutterwing_blue_crystal"), ("Madrigal", "flutterwing_madrigal"), ("Silverband", "flutterwing_silverband"), ("Wild endeavour", "flutterwing_wild_endeavour")],
        "The species differ only in their wings.", place=("gal_plains", "The Gallifrey Plains"), keywords="insect butterfly animal",
    ),
]
BY_ID = {creature.id: creature for creature in CREATURES}


def number(value):
    return f"{value:g}"


def hearts(value):
    amount = value / 2
    return f"{amount:g} heart{'' if amount == 1 else 's'}"


def lineup(ids):
    """A row of creatures standing side by side, each linking to its page."""
    return c.tag("div", *(
        c.link(f"~/{BY_ID[i].path}", c.image(BY_ID[i].image) + c.tag("span", BY_ID[i].title)) for i in ids
    ), _class="lineup")


def card(creature):
    stats = creature.stats
    small = "".join(
        c.bar(label, number(stats[key]) if stats[key] else "None", stats[key] / MOST[key])
        for label, key in (("Health", "health"), ("Attack", "attack"), ("Armour", "armour"))
    )
    return (
        f'<article class="creature-card" data-world="{creature.world}" data-temper="{creature.temper}">'
        f'<div class="creature-card__picture {creature.theme}">{c.image(creature.image)}</div>'
        f'<div class="creature-card__body"><div class="creature-card__title"><h2>{c.link("~/" + creature.path, creature.title)}</h2>'
        f'<span class="badge badge--{creature.temper.lower()}">{creature.temper}</span>{c.badge(creature.after)}</div>'
        f'<div class="bars bars--row">{small}</div><p>{creature.ability}</p>'
        f'{c.definitions([("Found", creature.world), ("Drops", creature.drops)], "pairs")}</div></article>'
    )


def filters(name, label, options):
    buttons = "".join(
        f'<button type="button" data-filter="{name}" data-value="{"" if i == 0 else option}" aria-pressed="{"true" if i == 0 else "false"}">{option}</button>'
        for i, option in enumerate(options)
    )
    return f'<div role="group" aria-label="{label}"><p>{label}</p><div class="chips">{buttons}</div></div>'


def index_page():
    body = (
        '<section class="page-head vortex"><div class="wrap"><h1>Creatures</h1>'
        '<p class="lead">Bars compare each creature with the strongest in the mod: 60 health, 14 attack, 10 armour. Two health is one heart.</p>'
        f'<div class="filters" data-filters hidden>{filters("world", "Where", ["Anywhere", *WORLDS])}{filters("temper", "Temper", ["Any", *TEMPERS])}</div></div></section>'
        '<section class="band plain"><div class="wrap">'
        f'<p class="count" data-count aria-live="polite">Showing {len(CREATURES)} of {len(CREATURES)}</p>'
        f'<div class="grid grid--card" data-cards>{"".join(card(creature) for creature in CREATURES)}</div></div></section>'
    )
    return Page("creatures/index.html", "Creatures", "Every creature in The Doctor Who Mod, with health, attack, armour, abilities and drops.",
                body, "Section", "mobs monsters animals stats", share_image="places/ska_daleks")


def viewer(creature):
    pictures = "".join(
        f'<img src="~/img/creatures/{file}.webp" alt="{creature.title}, {label}"{" hidden" if i else ""}>'
        for i, (label, file) in enumerate(creature.looks)
    )
    if len(creature.looks) == 1:
        return f'<div class="viewer">{pictures}</div>'
    buttons = "".join(
        f'<button type="button" aria-pressed="{"false" if i else "true"}">{label}</button>' for i, (label, _) in enumerate(creature.looks)
    )
    return f'<div class="viewer" data-viewer>{pictures}<div class="chips" role="group" aria-label="Looks" hidden>{buttons}</div></div>'


def stat_bars(creature):
    stats = creature.stats
    rows = [c.bar("Health", f"{number(stats['health'])}, or {hearts(stats['health'])}", stats["health"] / MOST["health"])]
    if stats["attack"]:
        rows.append(c.bar(creature.attack_label, f"{number(stats['attack'])}, or {hearts(stats['attack'])}", stats["attack"] / MOST["attack"]))
    if stats["armour"]:
        rows.append(c.bar("Armour", number(stats["armour"]), stats["armour"] / MOST["armour"]))
    if stats["knockback"]:
        rows.append(c.bar("Knockback resistance", f"{stats['knockback'] * 100:.0f}%", stats["knockback"]))
    return c.tag("div", *rows, _class="bars")


def pace(creature):
    ratio = creature.stats["speed"] / ZOMBIE_SPEED
    if 0.95 <= ratio <= 1.05:
        return "The same as a zombie"
    return f"{ratio:.1f} times a zombie" if ratio > 1 else f"{ratio * 100:.0f}% of a zombie"


def creature_page(creature):
    facts = [("Where", creature.world), ("Drops", creature.drops), ("Walking pace", pace(creature))]
    if creature.temper == "Hostile" and creature.stats["sight"]:
        facts.append(("Notices you from", f"{number(creature.stats['sight'])} blocks"))
    points = c.grid(*(c.tag("div", c.tag("h3", a), c.tag("p", b), _class="point") for a, b in creature.behaviour), size="s")
    advice = c.heading("How to survive one" if creature.temper == "Hostile" else "Good to know") + c.bullets(creature.tips)
    body = c.upcoming_note(creature.after, f"{creature.title}s are" if creature.title[-1] != "n" else "Cybermen are")
    body += (
        f'<section class="creature-hero {creature.theme}"><div class="wrap split">{viewer(creature)}'
        f'<div><h1>{creature.title}</h1><p class="lead">{creature.temper}. {creature.intro}</p>{stat_bars(creature)}'
        '<p class="fine">Bars compare with the strongest creature in the mod.</p></div></div></section>'
    )
    body += c.tag("section", c.tag("div", c.definitions(facts), _class="wrap"), _class=f"fact-strip {creature.theme}")
    body += c.band(c.heading("How it fights" if creature.temper == "Hostile" else "How it behaves"), points)
    body += creature.extra
    if creature.place:
        body += c.band(c.split(advice, c.photo(*creature.place)), theme="pale" if creature.extra != ANGEL_TOUCH else "plain")
    else:
        body += c.band(advice, theme="pale" if creature.extra != ANGEL_TOUCH else "plain")
    where = c.heading("Where to find it") + c.tag("p", creature.where)
    links = []
    if creature.world in ("Skaro", "Mondas", "Gallifrey"):
        links.append(c.link(f"~/planets/{creature.world.lower()}.html", f"Read about {creature.world}"))
    links += [c.link(f"~/{path}", path.split("/")[1][:-5].replace("-", " ").capitalize()) for path in creature.pages]
    where += c.tag("p", *links, _class="more") if links else ""
    looks = c.heading("Looks") + c.tag("p", creature.looks_note) if creature.looks_note else ""
    body += c.band(c.split(where, looks) if looks else where, theme="plain" if creature.extra != ANGEL_TOUCH else "pale")
    body += c.band(c.heading("Related creatures"), lineup(creature.related), theme="vortex")
    kind = "Creature, spawn egg only" if creature.world == EGG_ONLY else f"Creature, {creature.world}"
    return Page(creature.path, creature.title, f"{creature.title} in The Doctor Who Mod: stats, abilities, drops and where to find it.",
                body, kind, creature.keywords, share_image=creature.image)


def pages():
    return [index_page(), *(creature_page(creature) for creature in CREATURES)]
