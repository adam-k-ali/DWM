"""The front page and the page for broken links."""

from content import planets
from content.creatures import CREATURES, lineup
from content.structures import STRUCTURES
from generator import components as c
from generator.site import Page, search_box

FIRST_HOUR = [
    ("Find a police box", "TARDISes stand on the Overworld surface. They are rare, so travel far."),
    ("Step inside", "The first player through the doors owns it. You can own one."),
    ("Take a short hop", "A found TARDIS starts with 30 artron, enough for three trips in the same world."),
    ("Fit a planet locator", "Craft one from ferrite powder and an ender pearl. It opens the way to other planets."),
    ("Fill the tank", "Feed Zeiton Crystals into the console. Each adds 25 artron, up to 500."),
]
COUNTS = {16: "Sixteen", 17: "Seventeen", 18: "Eighteen", 19: "Nineteen", 20: "Twenty"}


def structure_list(world):
    rows = "".join(
        f'<li><a href="~/{s.path}"><strong>{s.title}</strong><span>{s.offers}</span></a></li>' for s in STRUCTURES if s.world == world
    )
    return f'<div><h3>On {world}</h3><ul class="link-list">{rows}</ul></div>'


def pages():
    steps = c.tag("ol", *(c.tag("li", c.tag("h3", a), c.tag("p", b)) for a, b in FIRST_HOUR), _class="grid grid--s steps")
    total = COUNTS.get(len(CREATURES), str(len(CREATURES)))
    body = (
        '<section class="hero"><div class="hero__text"><h1>Know the planet before you open the doors</h1>'
        '<p class="lead">Planets, creatures, structures and every system in your TARDIS, with the numbers behind them.</p>'
        + search_box("find", "Search the wiki", "Try “angel” or “circuit”")
        + '</div><div class="hero__picture"><img class="hero__vortex" src="~/img/site/v_hero.webp" alt="">'
        '<img class="hero__tardis" src="~/img/site/tardis.webp" alt="A police box TARDIS tumbling through the time vortex"></div></section>'
        + c.band(c.heading("Where will you land?", "Three worlds, all reached by TARDIS. Turn the planet locator dial on the console to choose one."), planets.cards())
        + c.band(c.heading("Your first hour"), steps, theme="pale")
        + c.band(c.heading("Who you will meet", f"{total} creatures, from grazing herds to a statue that hunts you."),
                 lineup(["dalek", "paradigm_dalek", "cybermondan", "weeping_angel", "thal", "time_lord", "frostback"]),
                 c.tag("p", c.button("~/creatures/index.html", "See every creature", inverse=True)), theme="vortex")
        + c.band(c.split(
            c.heading("Learn your console", "Six panels, ten circuits and a tank of artron. Found ships arrive with most circuits broken, and only the owner can repair and fly them.")
            + c.button("~/tardis/index.html", "Open the TARDIS guide"), c.photo("console", "The First Doctor console room")))
        + c.band(c.heading("Places worth the walk"), f'<div class="split">{structure_list("Skaro")}{structure_list("Mondas")}</div>', theme="pale")
        + c.band(c.heading("What you can make", "Every recipe in the mod, with the tools, circuits and blocks they lead to."),
                 '<div class="shelf">' + "".join(f'<a href="~/{href}">{c.icon(icon, "l")}<span>{title}</span></a>' for href, icon, title in [
                     ("items/sonic-screwdrivers.html", "sonic_fourth_doctor", "Sonic screwdrivers"), ("items/equipment.html", "laser_gun", "Tools and suits"),
                     ("items/tardis-gear.html", "tardis_key", "TARDIS gear"), ("items/materials.html", "zeiton_crystals", "Ores and materials"),
                     ("items/building.html", "steel_plating", "Building blocks"), ("items/recipes.html", "silver_dalekanium_ingot", "All recipes")]) + "</div>")
    )
    lost = (
        '<section class="page-head vortex"><div class="wrap"><h1>This page is lost in the vortex</h1><p class="lead">The address is wrong, or the page has moved.</p>'
        + c.tag("p", c.button("~/index.html", "Go to the front page", inverse=True)) + "</div></section>"
    )
    return [
        Page("index.html", "The Doctor Who Mod wiki", "The player guide to The Doctor Who Mod for Minecraft: planets, creatures, structures, TARDIS systems and recipes.",
             body, "Home", "home start", share_image="site/logo"),
        Page("404.html", "Page not found", "This page does not exist.", lost, share_image="site/logo"),
    ]
