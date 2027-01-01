# The Doctor Who Mod wiki

The player guide, published with GitHub Pages at <https://adam-k-ali.github.io/DWM/>. It needs only Python 3.10 or newer, with no packages to install.

```
python3 wiki/build.py            # write the site to wiki/dist
python3 wiki/build.py --serve    # write it, then show it at http://localhost:8000/DWM/
python3 -m unittest discover -s wiki/tests
```

The build stops if a link, picture or search entry points at something that does not exist.

## Where things are

| Path | What it holds |
| --- | --- |
| `content/` | The words, one module per section |
| `generator/mod_data.py` | Reads facts from the mod's own files |
| `generator/components.py` | Shared pieces: recipe cards, loot bars, icons, tables |
| `generator/site.py` | Header, footer, search index, link checker |
| `static/` | Styles, script, fonts and pictures |

## What updates by itself

These come from the mod when the site is built, so do not type them into a page:

- creature health, attack, armour, speed and knockback resistance
- every recipe, item name and item texture
- chest contents and the chance of finding each item
- tool durability, speed and damage
- the mod and Minecraft versions

Everything else is written by hand from the feature docs and the code, such as abilities, regions and tips. Update it when the behaviour changes.

## Adding things

- **A creature:** add it to `CREATURES` in `content/creatures.py` and put a transparent picture in `static/img/creatures/`. A test fails while a creature in the mod has no page.
- **A structure:** add it to `STRUCTURES` in `content/structures.py`.
- **Something not released yet:** set `after` to the newest released version, or add the item's id to `UPCOMING_ITEMS`. It gets a "Next update" label, which goes away when `mod_version` is raised.

Pictures of places are screenshots from the client GameTests. Minecraft's own textures are not published here; vanilla ingredients show as lettered tiles.

## Publishing

`.github/workflows/wiki.yml` checks every pull request that touches the wiki or the data it reads, and publishes from `main`. The repository's Pages source must be set to **GitHub Actions**.

Fonts are Hammersmith One and Cabin, both under the SIL Open Font License (see `static/fonts/`).
