# Feature: DWM Field Guide

See also: [Docs Index](./index.md)

## Product Intent

Give players an always-available in-mod playbook for DWM crafting chains and core interactions without relying on EMI/JEI/REI or memorizing the creative tab.

## Player Outcomes

- Open a curated guide from anywhere in a world (keybind, first-join book, or Mod Menu).
- Browse Quick Start, Sonic, Console Circuits, Console Room Builder, Skaro Survival, and Creatures chapters immediately — no progression gate.
- Read pages in an open-book layout with chapter tabs, search, read ticks, and page-turn navigation.
- See which ingredients are still missing, and pin a recipe to the HUD while gathering them.
- See vanilla-style crafting-table, furnace, and stonecutter recipe previews for referenced recipes.

## Access

| Method | Default |
| --- | --- |
| Keybind | **G** (`Controls → Doctor Who Mod → Open Field Guide`) |
| Item | **Field Guide** book given once on first join into the last hotbar slot (use in air). Losing it is expected — G and Mod Menu remain. |
| Mod Menu | **Mods → The Doctor Who Mod → Open Field Guide** (requires a loaded world) |

The screen is client-only; catalog content is loaded from datapacks and synced with the world.

## Presentation

The guide is an open book built from vanilla GUI art: two leaves of `book.png`, recipe-book tabs, inventory slots, and standard buttons.

- **Chapter tabs:** one per chapter down the left edge, on every spread. A tab opens the contents at that chapter.
- **Contents spread:** where the guide opens, at the first chapter with unread topics.
  - Left page: total topics read, a search box, and the chapter list. A chapter gets a tick once all its topics are read.
  - Right page: the chapter's topics with icons and read ticks, and **Continue reading**, which opens the first unread topic. Typing in the search box replaces this with matching topics; titles and chapter names are searched. Lists that do not fit scroll with the mouse wheel.
- **Topic spread:**
  - Left page: a link back to the contents, the text, up to two **See also** links, and the topic's position in its chapter at the foot of the page.
  - Right page: the recipe. Topics without one use both pages for text. Text that does not fit continues on another spread, and the recipe stays in view.
  - **Ingredients** lists what the recipe needs and how many the player holds. Missing ingredients are red.
  - Clicking an ingredient opens the topic that teaches it. If there is none, its own recipe is shown in place with a **Back** link. Ingredients nothing crafts are not clickable.
  - Topics with several results show a row of result slots, the result's name, and a cost line. Zeiton alternatives add **Vanilla** and **Zeiton** tabs.
- **Pin to HUD:** keeps the shown recipe on the right edge of the screen with a have/needed count per ingredient, until it is unpinned.
- **Navigation:** page arrows walk every topic in reading order, across chapters. They are hidden at the two ends of the book. **Done** closes the guide.

A topic counts as read once it has been opened. Read topics and the pinned recipe are saved in `config/dwm-field-guide.json` on the client, so they carry across worlds.

## Content (v1)

| Chapter | Topics |
| --- | --- |
| **Quick Start** | Find TARDIS, claim, first hop, bind key |
| **Sonic Toolkit** | Craft sonic, doctor variants, sneak-use carousel, field settings, TARDIS settings (pair / Seal / Scan / Ping) |
| **Console Circuits** | Install ritual, landing kit, planet locator, late circuits (vanilla + Zeiton) |
| **Console Room Builder** | Chronoplasm, wall, roundels (A/B/Big on one page), interior props (white canonical recipes; pattern note for colours), TARDIS monitors (pages + compact scanner recipe) |
| **Skaro Survival** | Radiation hazards, radiation meter craft, EVA suit crafts |

Future phases may add Gallifrey building, Azbantium, and chameleon notes.

## Datapack layout

The catalog is three synced dynamic registries. Registry keys use the vanilla `minecraft` namespace so Fabric does not insert an extra registry-namespace folder. File path is the entry id (`data/dwm/guide/page/find_tardis.json` → `dwm:find_tardis`). Nested `id` fields must match the file id.

| Registry | Folder | Built-in entry |
| --- | --- | --- |
| `minecraft:guide/book` | `data/<ns>/guide/book/` | `dwm:field_guide` |
| `minecraft:guide/chapter` | `data/<ns>/guide/chapter/` | `dwm:quick_start`, `dwm:sonic`, `dwm:circuits`, `dwm:console_room`, `dwm:skaro` |
| `minecraft:guide/page` | `data/<ns>/guide/page/` | one JSON per page |

**Book**

```json
{
  "guide": { "id": "dwm:field_guide" },
  "chapters": [
    { "id": "dwm:quick_start" },
    { "id": "dwm:sonic" },
    { "id": "dwm:circuits" },
    { "id": "dwm:console_room" },
    { "id": "dwm:skaro" }
  ]
}
```

**Chapter**

```json
{
  "chapter": { "id": "dwm:quick_start" },
  "titleKey": "dwm.guide.chapter.quick_start",
  "icon": "dwm:tardis_block",
  "pages": [
    { "id": "dwm:find_tardis" },
    { "id": "dwm:claim_tardis" }
  ]
}
```

`icon` is optional on chapters and pages: the item shown on the tab or topic row (default: the Field Guide book).

**Page** — optional `seeAlso` links (the first two are shown), exactly one `text` block, plus optional recipe blocks (`crafting`, `smelting`, `stonecutting`). `pattern: true` shows the colour-swap footnote.

```json
{
  "page": { "id": "dwm:chronoplasm" },
  "icon": "dwm:white_chronoplasm_powder",
  "seeAlso": [{ "id": "dwm:tardis_wall" }],
  "content": [
    {
      "type": "text",
      "titleKey": "dwm.guide.page.chronoplasm.title",
      "bodyKey": "dwm.guide.page.chronoplasm.body"
    },
    {
      "type": "crafting",
      "recipes": ["dwm:white_chronoplasm_powder"],
      "pattern": true
    }
  ]
}
```

`/reload` rebuilds the registries. Other datapacks replace entries by id (replacing `dwm:field_guide` replaces the chapter list). Lang strings remain in the language provider / `en_us.json`.

## Known Constraints

- Recipes, ingredient links, and the pinned HUD resolve against the integrated server's recipe manager. Multiplayer and missing datapacks show a fallback message, no pin button, and no HUD panel.
- The guide lists curated pages, not every colour variant — pattern pages link white recipes and note dye swaps. Roundel A, B, and Big share one page with a result picker. Late Circuits groups vanilla and Zeiton recipes by result item. The picker shows five results at a time, centred on the selection.
- The datapack still has one page JSON per topic, however many spreads its text needs.

## Testing

- Unit: `FieldGuideCatalogTest`, `FieldGuideRecipeGridBuilderTest`, `FieldGuideBodyPaginatorTest`, `FieldGuideBookLayoutTest`, `FieldGuideProgressTest`, `FieldGuideVariantGroupsTest`, `FieldGuideGrantLogicTest`.
- GameTest: `FieldGuideGrantGameTests` covers first-join grant slotting.
- Client GameTest: `FieldGuideClientGameTest` clicks through each kind of spread and saves `field_guide_*.png` screenshots, including the pinned HUD.
