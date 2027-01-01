"""The TARDIS: console, circuits, artron, rooms and exteriors."""

from generator import components as c
from generator.site import Page

PANELS = [
    ("Environment", "Environment", "Read the air outside before you leave. Anyone aboard can use it.",
     [("Oxygen", "None underwater; thin in the Nether and End"), ("Pressure", "Changes with height and planet"),
      ("Temperature", "Follows the biome outside"), ("Radiation", "The one to check on Skaro")]),
    ("Comms", "Communications", "Home, without coordinates.",
     [("Telepathic circuit", "Sets course for your bed, or world spawn if you have none")]),
    ("Navigation", "Navigation", "Choose where to go. Four dials and three locks.",
     [("Planet locator", "Cycles through every world"), ("Biome dial", "Picks a region on that world"), ("Waypoints", "Save and return to up to 16 places"),
      ("Player locator", "Flies to another online player"), ("Coordinate locks", "Hold X, Y or Z at your present position")]),
    ("Security", "Security", "Keep others out, or stay out of sight.",
     [("Cloak", "Hides the ship outside. It is still solid"), ("Door lock", "Works for you and anyone holding a bound key, while the doors are shut")]),
    ("Systems", "Systems", "Fuel and floor plan.",
     [("Refueler", "Shows the artron tank. Use Zeiton Crystals on it to fill up"), ("Architectural Reconfiguration", "Opens a map to grow and remove rooms")]),
    ("Helm", "Helm", "Fly the ship.",
     [("Materialisation lever", "Pull to take off, pull again in flight to land"), ("Chameleon circuit", "Changes the exterior"),
      ("Fast return", "Steps back through your last 16 landings"), ("Stabilisers", "On: land exactly. Off: land 4 to 24 blocks away")]),
]
CIRCUITS = [
    ("stabilisers", "Precise landings"), ("waypoints", "Save 16 places"), ("fast_return", "Retrace your landings"),
    ("coordinate_locks", "Hold X, Y or Z"), ("planet_locator", "Travel to other worlds"), ("telepathic", "Course for home"),
    ("cloak", "Hide the exterior"), ("chameleon", "Change the exterior"), ("remote_summon", "Call the ship to you"), ("player_locator", "Fly to a player"),
]
FUEL = [("A full tank", 500, "500"), ("Fly to another planet", 30, "30"), ("Fly within one planet", 10, "10"), ("One Zeiton Crystal", 25, "adds 25")]
ROOMS = [("Corridor, five shapes", "1 by 1", 5), ("Bedroom", "2 by 1", 20), ("Library", "2 by 2", 40), ("ARS Chamber", "3 by 3", 80)]
EXTERIORS = [
    ("tt_capsule", "TT Capsule"), ("first_doctor_box", "First Doctor"), ("second_doctor_box", "Second Doctor"), ("third_doctor_box", "Third Doctor"),
    ("fourth_doctor_box", "Fourth Doctor"), ("fifth_doctor_box", "Fifth Doctor"), ("sixth_doctor_box", "Sixth Doctor"), ("seventh_doctor_box", "Seventh Doctor"),
    ("tardis_2005", "2005"), ("tardis_2010", "2010"), ("tardis_2014", "2014"), ("tardis_2018", "2018"),
]


def circuit_ingredients(recipe):
    """What to add to ferrite powder, with repeats counted."""
    names = [c.data.name(i) for i in recipe["ingredients"] if i != "dwm:ferrite_powder"]
    return " and ".join(f"{names.count(n)} {n}" if names.count(n) > 1 else n for n in dict.fromkeys(names))


def circuit_rows():
    for name, gives in CIRCUITS:
        zeiton = c.data.recipes.get(f"circuit_{name}_from_zeiton")
        title = c.data.name(f"dwm:circuit_{name}").removesuffix(" Circuit")
        yield (
            f'<span class="with-icon" id="circuit-{c.slug(name)}">{c.icon(f"circuit_{name}")}{title}</span>', gives,
            circuit_ingredients(c.data.recipes[f"circuit_{name}"]), circuit_ingredients(zeiton) if zeiton else "No Zeiton recipe",
        )


def console():
    panels = "".join(
        f'<div class="console-panel" data-panel-text="{i}"><h3>{name}</h3><p>{summary}</p>{c.definitions(controls, "controls")}</div>'
        for i, (_, name, summary, controls) in enumerate(PANELS)
    )
    return c.band(
        c.heading("The six console panels", '<span data-with-script hidden>Choose a panel to see its controls.</span>', id="console"),
        f'<div class="split console" data-console data-start="2">{c.console_wheel([p[0] for p in PANELS])}<div class="console-panels">{panels}</div></div>',
    )


def pages():
    first_flight = [
        ("Set a destination", "Turn the biome dial, pick a waypoint, or use fast return. A found ship can already hop within its world."),
        ("Shut the doors", "They do not close by themselves when you take off."),
        ("Pull the lever", "The ship fades out. Artron is spent now, not when you land."),
        ("Pull it again", "Once you are in flight, a second pull lands the ship."),
        ("Check outside", "Read the environment panel or a scanner before you open the doors."),
    ]
    steps = c.tag("ol", *(c.tag("li", c.tag("h3", a), c.tag("p", b)) for a, b in first_flight), _class="grid grid--s steps")
    fuel = "".join(c.bar(label, value, amount / 500) for label, amount, value in FUEL)
    rooms = "".join(f"<li><strong>{name}</strong><span>{size}</span><b>{cost} artron</b></li>" for name, size, cost in ROOMS)
    exteriors = "".join(c.tag("figure", c.image(f"exteriors/{key}"), c.tag("figcaption", name)) for key, name in EXTERIORS)
    who = c.table(["What", "Owner", "Holder of a bound key", "Any visitor"], [
        ("Read the instruments and scanners", "Yes", "Yes", "Yes"), ("Refuel with Zeiton Crystals", "Yes", "Yes", "Yes"),
        ("Lock and unlock the doors", "Yes", "Yes", "No"), ("Fly, fit circuits, change the exterior", "Yes", "No", "No"),
        ("Grow and remove rooms, change the console room", "Yes", "No", "No")], "Who can do what aboard a TARDIS")
    body = (
        '<section class="place-hero vortex"><div class="place-hero__text"><h1>The TARDIS</h1><p class="lead">Step in first and it is yours. '
        "Visitors can read the instruments, but only the owner can fly, repair or rebuild it.</p></div>"
        + c.image("places/console", "The First Doctor console room", lazy=False) + "</section>"
    )
    body += c.band(c.heading("Your first flight", "Police boxes stand on the Overworld surface. Find one, walk in, and it is yours. You can own one.", id="first-flight"), steps, theme="pale")
    body += console()
    body += c.band(
        c.heading("Circuits", "A found TARDIS arrives with these missing or broken. Use the crafted circuit on its control to fit it, in any order. Every recipe starts with ferrite powder.", id="circuits"),
        c.table(["Circuit", "What it gives you", "Add to ferrite powder", "Or, with Zeiton"], circuit_rows(), "TARDIS circuits"),
        c.tag("p", "Remote summon has no control. Hold a Stattenheim remote in your other hand and use the circuit."), theme="pale")
    body += c.band(c.split(
        c.heading("Artron, the fuel", "Taking off costs artron. Landing and cloaking are free. A found ship starts with 30, so its first planet trip uses the whole tank.", id="artron")
        + f'<p class="with-icon">{c.icon("zeiton_crystals", "l")}<span>Zeiton comes from Gallifrey, with rare traces in the Overworld. {c.link("~/items/materials.html#zeiton", "More about Zeiton")}</span></p>',
        f'<div class="bars">{fuel}</div>'), theme="vortex")
    body += c.band(c.split(
        c.photo("ars", "The Architectural Reconfiguration map"),
        c.heading("Grow new rooms", "The Architectural Reconfiguration map lays rooms on a grid around the console room. Removing one refunds half its cost, and destroys everything inside.", id="rooms")
        + f'<ul class="price-list">{rooms}</ul><p>You must be landed to change rooms.</p>'
        '<p><strong>Change the console room.</strong> Press Console Room on the map to switch between the First Doctor and Toyota rooms, for free. '
        'Everything built or stored in the old console room is destroyed, so empty your chests first. '
        'Corridors and doorways grown from the Toyota room are slate metal, with lamps and punched frames. Rooms you already have keep their look.</p>'))
    body += c.band(c.grid(c.photo("ars_library", "The library", "The library"), c.photo("ars_doorway", "The console room, opened onto a corridor", "The console room, opened onto a corridor"), size="l"))
    body += c.band(c.heading("Twelve exteriors", "Turn the chameleon circuit on the Helm panel to change shape.", id="exteriors"), f'<div class="exteriors">{exteriors}</div>', theme="pale")
    body += c.band(c.split(
        c.heading("Who can do what", id="crew") + who,
        c.heading("Scanners", "Place a compact or full scanner inside your ship and it shows live status. Use it with an empty hand to change page, and sneak to go back.", id="scanners")
        + c.bullets(["Location: the world, region and position outside", "Destination: where you are heading", "Systems: artron and the state of the ship", "Atmosphere: the readings outside"])))
    body += c.band(c.split(
        c.heading("The doors", "Police box doors have two leaves, and a click moves the one you are looking at.", id="doors")
        + c.bullets(["The left leaf opens first, and that is enough to walk through. Left and right are as seen from inside, so swap them outside.",
                     "From closed, click the right leaf or the seam between them to open both.",
                     "With both open, the left leaf or the seam closes both, and the right leaf closes on its own.",
                     "The TT Capsule has a single door outside, which moves both leaves inside.",
                     "In flight, open the inside doors to see the time vortex."]),
        c.heading("Lost your TARDIS?", "If the box is destroyed, or a server restart strands it in flight, you can get it back for no artron.", id="restore")
        + c.bullets(["Type /tardis restore and it appears just in front of you. From inside, it returns to its last saved location.",
                     "Or sneak and use a Stattenheim remote on the ground. This needs the remote summon circuit to be working.",
                     "Your rooms and settings are kept."])), theme="pale")
    body += c.band(
        c.heading("For server operators", "Type /tardis admin to see and moderate every TARDIS on the server. It needs gamemaster permission.", id="admin")
        + c.bullets(["Search by owner, TARDIS id or dimension, and see each ship's location, doors, artron, history and waypoints.",
                     "Teleport to a ship, set or clear its owner, rebuild its console room or delete a waypoint."]))
    body += c.band(
        c.heading("Carry these"),
        c.grid(*(
            f'<div class="carry">{c.icon(icon, "l")}<div><h3>{title}</h3><p>{text}</p><p class="more">{c.link(f"~/items/{target}", "See the recipe")}</p></div></div>'
            for icon, target, title, text in [
                ("tardis_key", "tardis-gear.html#tardis-key", "TARDIS key", "Use it on your ship to bind it, then give it to a friend. They can lock and unlock the doors."),
                ("stattenheim_remote", "tardis-gear.html#stattenheim-remote", "Stattenheim remote", "Sneak and use it on the ground to call your TARDIS there. Costs the same artron as a normal flight. Needs the remote summon circuit."),
                ("sonic_third_doctor", "sonic-screwdrivers.html", "Sonic screwdriver", "Use it on your ship to pair it. You can then lock the doors, scan the ship and find it when it is cloaked."),
            ])), theme="pale")
    entries = [(c.data.name(f"dwm:circuit_{name}"), "TARDIS circuit", f"circuit-{c.slug(name)}") for name, _ in CIRCUITS]
    entries += [(name + " panel", "TARDIS console", "console") for _, name, _, _ in PANELS]
    entries += [("Artron and refuelling", "TARDIS system", "artron"), ("Architectural Reconfiguration System (ARS)", "TARDIS system", "rooms"),
                ("Exteriors", "TARDIS system", "exteriors"), ("Scanners", "TARDIS system", "scanners"), ("Door lock and crew", "TARDIS system", "crew"),
                ("First flight", "TARDIS guide", "first-flight"),
                ("Doors", "TARDIS system", "doors"), ("Lost TARDIS (/tardis restore)", "TARDIS system", "restore"),
                ("Moderation console (/tardis admin)", "Server operators", "admin")]
    return [Page("tardis/index.html", "The TARDIS", "How the TARDIS works in The Doctor Who Mod: console panels, circuits, artron, rooms and exteriors.",
                 body, "Section", "console circuits artron fuel ars rooms exterior police box", entries, "places/console")]
