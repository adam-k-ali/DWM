# Feature: Skaro Dimension

See also: [Docs Index](./index.md), [Gallifrey Dimension](./feature-gallifrey-dimension.md), [TARDIS Exterior Block](./feature-tardis-block.md), [Building Content System](./feature-building-content.md), [Differentiation Strategy](./differentiation-strategy.md), [Field Guide](./feature-field-guide.md)

## Product Intent
Give TARDIS travel a hostile destination world that is not another recolored Overworld: post–Thousand Year War Skaro, where preparation matters, instruments warn before the doors open, and every new material family is useful to builders.

## Player Outcomes
- Reach Skaro from the First Doctor console by cycling the planet locator, then land in a chosen region with the biome dial.
- Read radiation on the console, sonic scan, and a handheld meter before stepping outside; survive ambient exposure with a full EVA suit.
- Explore five distinct regions — irradiated wastes, a petrified jungle, the Drammankin mire and mountains, and a rare Thal plateau — built from vanilla terrain composition, petrified wood, and Dalek architecture.
- Encounter Dalek patrols, mutant fauna, Thal settlements, war landmarks, a Kaled bunker, and the Dalek city of Kaalann.

## Implemented Now
- Dimension `dwm:skaro` (noise overworld-style generator, overworld-like dimension type). Debug: `/execute in dwm:skaro run tp @s ~ 128 ~`.
- Biomes (tag `#dwm:is_skaro`): `dwm:skaro_irradiated_wastes`, `dwm:skaro_petrified_jungle`, `dwm:skaro_drammankin_mire`, `dwm:skaro_drammankin_mountains`, `dwm:skaro_thal_plateau`.
- **Distribution:** Irradiated Wastes dominate multi-noise climate; Petrified Jungle, Drammankin Mire, and Drammankin Mountains occupy wetter/highland niches; Thal Plateau is rare (high climate offset) and reads comparatively safe via a clearer muted sky.
- **Surface rules** compose the vanilla DWM-064 palette only (no custom Skaro stone/sand/dirt, no grass; petrified logs spawn via flora features, not surface rules):
  - Irradiated Wastes: sand / red sand / terracotta over sand; sickly yellow-green sky, fog, and water.
  - Petrified Jungle: podzol / rooted dirt / coarse dirt over dirt; ashen grey-brown atmosphere; dense dead petrified trunks, snags, and fallen logs (no leaves or saplings).
  - Drammankin Mire: mud over dirt; olive fog and murky water.
  - Drammankin Mountains: stone / tuff / gravel over tuff; cold ash-grey atmosphere.
  - Thal Plateau: dirt / coarse dirt / terracotta; muted blue-grey sky.
- Baseline caves, lakes, and vanilla ores in every biome. No Overworld hostiles, cave fauna, or farm animals. No Gallifrey plants, woods, ores, or fauna. **Dalek patrols** spawn from biome monster tables: small groups (1–3) in petrified jungle, Drammankin mire, and Drammankin mountains; lower weight and 1–2 groups in irradiated wastes and the Thal plateau. Rare, solo **Paradigm Daleks** share every Skaro monster table at a much lower weight. The peaceful [Thal](./feature-thal.md) NPC and its spawn egg are shipped, and Thals live only in the plateau settlements below (never in biome tables); Skaro fauna remains planned.
- TARDIS planet locator discovers Skaro automatically as a loaded world. `BiomeSelectorLogic` maps `dwm:skaro` to `#dwm:is_skaro`.
- **Petrified wood family** (DWM-064): mineralized Skaro trunks and builder variants.
  - Natural: `petrified_log`, `petrified_wood` (axis pillars).
  - Building: `stripped_petrified_log`, `stripped_petrified_wood`, `petrified_planks`, `petrified_stairs`, `petrified_slab`, `petrified_wall`.
  - Nonflammable and pickaxe-mineable; axe-strippable; survival craftable (log→planks, stairs/slab/wall, stonecutting).
  - Tags: `#dwm:petrified_blocks`, `#dwm:petrified_logs` (not `#minecraft:logs_that_burn`).
- **Petrified Jungle flora** (DWM-068 slice): configured features `petrified_tree`, `petrified_snag`, and `fallen_petrified_tree` placed only in `skaro_petrified_jungle` (branching trunks, straight snags, fallen logs — all `petrified_log`, no saplings/leaves).
- **Dalekanium** (materials + panel slice): Skaro-only ore that smelts to silver Dalekanium ingots; bronze alloy from silver + copper; silver and bronze tool sets slightly stronger than steel; silver/bronze panels and riveted walls craftable from matching ingots. See [Dalekanium](./feature-dalekanium.md).
- **Vanilla terrain palette (intentional, not placeholder):** stone, tuff, deepslate, gravel, basalt, sand, red sand, terracotta, dirt, coarse dirt, rooted dirt, mud, and podzol. There is no custom Skaro stone, sand, sandstone, dust, or dirt family.
- **Dalek outpost** (DWM-069 slice): a modular jigsaw landmark built from bronze and silver Dalekanium plus a few vanilla accents (iron bars, sea lanterns, iron chain, a waxed lightning rod). See [Landmarks](#landmarks).
- **Thal plateau settlement** (`dwm:thal_settlement`, DWM-071 settlement slice): a rare, code-built village of the peaceful Thals. See [Thal settlement](#thal-plateau-settlement) below.
- **Radiation hazards and survival equipment** (DWM-067):
  - Server-authoritative ambient exposure only on Skaro for survival players (creative/spectator ignored). No stored dose — leaving Skaro clears future exposure immediately.
  - Biome ambient values (`0.0–1.0`): Thal Plateau `0.15`, Petrified Jungle `0.40`, Drammankin Mountains `0.55`, Drammankin Mire `0.80`, Irradiated Wastes `0.95`.
  - Mitigation: each correctly equipped EVA-suit piece subtracts `0.25` from ambient (`effective = clamp01(ambient - 0.25 * pieces)`). A full set prevents ambient damage.
  - Damage cadence: every **40** ticks; amount `1.0 × effective` via custom damage type `dwm:radiation` (bypasses vanilla armor; suit mitigation is the only reduction).
  - Instruments agree on environmental (unmitigated) readings: console radiation reader, sonic Scan, and the handheld `radiation_meter` colour-coded percentage screen.
  - Crafting: yellow-wool EVA suit (helmet uses a glass visor); meter from iron, glass, and redstone. Field Guide chapter **Skaro Survival** documents hazards, meter, and suit recipes.
  - First-person visor overlay while wearing the EVA helmet (vanilla camera overlay; hidden in third person, F1, and spyglass).

## Landmarks
Small, frequent discoveries that tell Skaro's war history. They are distinct from the planned major structures: the Kaled bunker (DWM-073) and the Dalek city of Kaalann (DWM-074) are larger, rarer destinations. Landmark templates never embed entities. Dalek outposts are the exception by data: their pools use a garrisoned pool element that spawns persistent Daleks at fixed posts. An intact outpost is manned by sentries at the core doorway, a patrol, a technician at the console, a watchtower lookout, a barricade sentry and a sensor-mast technician (roughly 4–8 Daleks, depending on wings and chance rolls). A ruined outpost keeps only a remnant of 1–3 sentries or patrollers, with no technicians or lookouts. Garrisons do not respawn. Other landmarks stay unpopulated; any further population belongs to later tickets.

### Dalek outpost
- **Structures:** `dwm:dalek_outpost` (intact checkpoint) and `dwm:dalek_outpost_ruined` (same templates, decayed).
- **Eligible biomes:**
  - Intact: Irradiated Wastes and Drammankin Mountains (`#dwm:has_structure/dalek_outpost`).
  - Ruined: Petrified Jungle (`#dwm:has_structure/dalek_outpost_ruined`).
  - Never on the Thal Plateau or in the Drammankin Mire.
- **Rarity:** both share the structure set `dwm:skaro_military_landmarks` (random spread, spacing 32 chunks, separation 12, weight 1 each). Trenches share this set (see below) and later military landmarks (wreckage) will join it, so they never cluster on top of an outpost.
- **Pieces** (jigsaw depth 1, `max_distance_from_center` 32). Each wing has one connector facing the core:

  | Piece | Size cap (X×Y×Z) | Projection | Notes |
  |---|---|---|---|
  | Core checkpoint | 11×7×11 | rigid | Riveted room on a one-block apron; 3-wide, 2-high doorway at floor level; grille windows; lit roof with railings; the only loot chest; connectors on three sides. |
  | Watchtower | 5×14×5 | rigid | Open legs, ladder up a bronze pillar through a hatch, railed platform, lit roof. |
  | Barricade | 7×3×3 | terrain_matching | Low riveted wall and grille that follows uneven ground. |
  | Sensor mast | 3×8×3 | rigid | Pad, plinth, chain mast with crossbar, lamp and lightning rod. |

  Wing pool weights: watchtower 3, barricade 4, sensor mast 3, nothing 2.
- **Terrain adaptation:** `beard_thin` packs terrain under rigid pieces and clears it above them. Together with the carved apron in front of the doorway, this keeps the approach walkable on uneven ground.
- **Ruined variant:** a `pool_aliases` entry maps the wing pool to a ruined copy. The processor list `dwm:skaro/dalek_outpost_ruined` rots about 30% of silver walls (`#dwm:silver_dalekanium_architecture`) and turns about 15% of bronze floor panels to gravel. Floors, the chest, and the doorway survive.
- **Garrison:** the core and wing pools use `dwm:garrisoned_single_pool_element`, which adds a `garrison` list to the pool JSON (`entity`, `job`, template-local `pos`, `facing`, `chance`, optional `variant`, `radius`, `work_spots`). Each post spawns a persistent Dalek once, from the chunk that contains it. Intact: two sentries at the doorway, a technician at the console, a chance-based patrol, a watchtower lookout on the deck, a barricade sentry and a sensor-mast technician. Ruined: a remnant of 1–3 sentries or patrollers, no technicians or lookouts. Garrisons do not respawn. Jobs are described in [Dalek](./feature-dalek.md).
- **Loot boundary:** exactly one chest, in the core, with loot table `dwm:chests/skaro/dalek_outpost`. It holds existing items only: silver and bronze Dalekanium ingots, iron and copper ingots, redstone, gunpowder, and a rare radiation meter. Wings never hold containers.
- **Authoring:** templates are Java layouts in `src/test/java/com/adamkali/dwm/world/structure/DalekOutpostTemplates.java`. `./gradlew generateStructureTemplates` writes `data/dwm/structure/skaro/dalek_outpost/*.nbt`, and `StructureTemplateGeneratorTest` fails the build if the committed files drift from the layouts.
- **Debug:**
  - `/execute in dwm:skaro run locate structure dwm:dalek_outpost`
  - `/place structure dwm:dalek_outpost` (or `dwm:dalek_outpost_ruined`)

### Dalek trench
A fortified battlefield line, carved two blocks into the ground: a sunken checkpoint yard opens a trench north and south; the trench runs on as zig-zag stretches (firing bays joined by traverses, so a blast or a shot cannot travel the length of the line) and short straight segments, some with side doorways to bunkers, and both arms always end in a closed cap. Daleks gather at the checkpoint and bunkers and work the line.
- **Structures:** `dwm:dalek_trench` (intact) and `dwm:dalek_trench_ruined` (same templates, decayed by the outpost ruin processor list). Both use the structure type `dwm:dalek_trench`, a jigsaw assembly with the same JSON shape as `minecraft:jigsaw`.
- **Eligible biomes:**
  - Intact: Irradiated Wastes (`#dwm:has_structure/dalek_trench`).
  - Ruined: Petrified Jungle and Drammankin Mountains (`#dwm:has_structure/dalek_trench_ruined`).
  - Never on the Thal Plateau or in the Drammankin Mire.
- **Rarity:** weight 1 each in `dwm:skaro_military_landmarks` (see above), so the Thal settlement exclusion zone applies. A trench is rejected, never truncated or stretched, when the sampled corners and centre of any piece sit on liquid (surface height differs from ocean-floor height, no tolerance) or in a biome outside the structure's biome tag, so trenches are absent near lakes and biome borders and the random-spread slot simply yields none there.
- **Pieces** (jigsaw depth 5, `max_distance_from_center` 112, enough for both arms to reach full length and still close with an end cap). Pieces join end to end through `dwm:dalek_trench_link` connectors; junctions pull bunkers through `dwm:dalek_trench_bunker`.

  | Piece | Size cap (X×Y×Z) | Projection | Notes |
  |---|---|---|---|
  | Checkpoint | 11×5×11 | rigid | Sunken yard with 3-wide, 3-high gates north and south, four pillars with lamps, a ground-level grille parapet with gaps to step in by; the only loot chest; start piece. |
  | Segment | 5×4×8 | terrain_matching | Three-wide lane lined underground, with a ground-level iron-bar parapet and open gaps to drop in by (a two-block drop); follows uneven ground. |
  | Zig-zag (and mirror) | 9×4×18 | terrain_matching | Three bays joined by two traverses: the lane turns four times, then leaves on the same axis it entered, so it chains like a straight segment. The mirror flips it east to west. Only the lane and a one-block lining are placed. |
  | Junction | 5×4×8 | terrain_matching | A segment with a 3-high doorway in each side wall that opens a bunker. |
  | Bunker | 9×6×9 | rigid | Half-buried roofed room with gunports at ground level on its north face and a 3-wide, 3-high doorway; two garrison variants (gun nest, depot). |
  | End cap | 5×4×3 | terrain_matching | Closed trench end; only ever drawn from the fallback pool. |

  Segment pool weights: zig-zag 4, mirrored zig-zag 4, junction 3, straight segment 2. The end cap is not in the segment pool: it is the only entry of its `fallback` pool (`end_caps`, `ruined_end_caps`), which jigsaw draws from at the depth limit or when nothing else fits, so arms run to full length and close with a cap. Bunker pool: gun nest 1, depot 1.
- **Garrison:** every piece uses `dwm:garrisoned_single_pool_element`. Checkpoint: four always-present gate sentries, a technician at the chest, a chance-based patrol and courier. Straight segments: chance-based gunners at the firing steps and couriers running the lane. Zig-zag stretches: gunners at the traverse ends, a sentry in the middle bay, and a courier whose route follows every corner of the zig-zag. Junctions: a sentry and a courier. Gun nest bunker: gunners at the gunports and a sentry. Depot bunker: technicians at their benches and a chance-based lookout. End cap: a gunner facing down the trench. A ruined trench has the same posts under the ruin processors. Jobs are described in [Dalek](./feature-dalek.md).
- **Loot boundary:** exactly one chest, in the checkpoint, using `dwm:chests/skaro/dalek_outpost`. Segments, bunkers and caps never hold containers.
- **Terrain adaptation:** `beard_thin`. The trench is sunk 2 blocks: the structure starts at `start_height` -2 and every terrain-matching element sets `"sink": 2` (an optional `garrisoned_single_pool_element` field, 0 to 8, that lowers the piece below vanilla terrain matching), so segments and caps follow uneven ground two blocks deep, and their posts and courier routes sit on the lowered floor. The rigid checkpoint and bunkers do not follow slopes, so on steep ground their floor can sit a block or two off the lane.
- **Authoring:** `src/test/java/com/adamkali/dwm/world/structure/DalekTrenchTemplates.java`; `./gradlew generateStructureTemplates` writes `data/dwm/structure/skaro/dalek_trench/*.nbt`.
- **Debug:** `/execute in dwm:skaro run locate structure dwm:dalek_trench`, `/place structure dwm:dalek_trench` (or `dwm:dalek_trench_ruined`).

## Thal Plateau Settlement
A hand-placed-looking village that is generated entirely from code (no NBT templates), deterministic for a given world seed and location.

| Aspect | Value |
| --- | --- |
| Structure / set | `dwm:thal_settlement` (type `dwm:thal_settlement`), structure set `dwm:thal_settlement` |
| Where | Only where the centre of the settlement is in `dwm:skaro_thal_plateau` (biome tag `#dwm:has_structure/thal_settlement`, which lists only that biome) and every building stands in that tag; never in other biomes or dimensions |
| Rarity | `random_spread`, spacing 40 / separation 14 chunks, with an `exclusion_zone` of 6 chunks against `dwm:skaro_military_landmarks`, so no Dalek outpost (or later military landmark) is placed beside a settlement. The plateau itself is already rare, so settlements are rare on top of that; a site is also rejected when its surface varies by more than 6 blocks across the settlement, its centre is in water, or more than a quarter of the sampled building columns lie under more than 2 blocks of water or lava. In a seed-12345 test world the nearest settlement was roughly 1 to 2.7 km from each sampled point |
| Contents | 1 communal shelter (larger hall with table, seats and beds), 3 to 5 huts, 2 fields, 1 watch post, and a path network |
| Materials | Petrified planks, stripped petrified logs, stairs, slabs and walls for walls, frames and roofs; oak doors (Thals open doors); dirt paths; lanterns, beds, crafting tables and barrels as furnishings |
| Fields | Farmland either side of a central water channel, planted with Ashwheat at mixed growth stages (`ThalSettlementPalette.FIELD_CROP`) |
| Watch post | A 3x3 petrified-log tower with a door, an inside ladder and a railed platform. Nobody guards it (guards are out of scope) |
| Paths | Every building's doorstep is joined to the shelter's by 4-connected dirt-path tiles at one shared floor level that never cross a building; the whole network is walkable with no steps, and two blocks of headroom are cleared above it |
| Residents | 2 to 3 Thals in the shelter and 1 to 2 in each hut, spawned persistent when the building is generated and homed to the settlement centre (radius 36) so they stay resident. A once-only flag stored in the piece prevents duplicates when a chunk is regenerated or re-processed |
| Spawn policy | `ThalSpawnRules.isInsideSettlement` finds the settlement through the structure lookup, so `NATURAL` and `CHUNK_GENERATION` spawns succeed only inside a settlement; biome membership alone never spawns a Thal |
| Monsters | The structure overrides the `monster` spawn category with an empty list over its full bounding box, so Dalek patrols from the biome table do not spawn inside a settlement |

Build order is height-driven: the common floor level is the median sampled surface, buildings sit on a filled foundation and clear the air above them, and terrain beards (`beard_thin`) blend the surroundings.

Not included: trades, dialogue, quests, guards, raids, or Ashwheat with new progression. Debug: `/execute in dwm:skaro run locate structure dwm:thal_settlement`, then teleport nearby.

## Skaro Flora (DWM-068)
Restrained and Skaro-only: none of these are Gallifrey plants or in any Gallifrey tag (`#dwm:skaro_plants`). All contact effects run server-side.

| Plant | Habitat | Behaviour | Obtainable / renewable |
|---|---|---|---|
| Petrified trees, snags, fallen trunks | Petrified Jungle | Nonliving petrified wood only; no leaves or saplings | Logs obtainable; not renewable (no saplings) |
| Varga Plant | Very rare in Irradiated Wastes, Petrified Jungle, Drammankin Mire | Poison (5 s) on contact; only refreshed when under 2 s remain | Drops itself; not renewable |
| Gravelight | Petrified Jungle, Drammankin Mire | Light level 3; no radiation logic | Drops itself; not renewable |
| Wraithreed | Drammankin Mire shores | Stackable; base needs soil beside water | Drops itself; stacks on itself |
| Scorchbriar | Sparse in Irradiated Wastes and Drammankin Mountains | Decoration; pops off without ground | Drops itself; compostable |
| Ashwheat / Ashwheat Seeds | Thal settlement farms only (never wild) | Farmland crop, 8 ages; ripe harvest returns seeds | Renewable via seeds; Thal Plateau is the only arable region |

## Planned (not yet in the jar)
- Remaining Dalek architecture builder family (DWM-065): wall, floor, light, door, damaged variants.
- Remaining DWM-069 landmarks (wreckage/crater, mutation nest, petrified carcass/copse, dry channel), Skaro fauna, Kaalann, and related tickets (DWM-072–074). Dalek biome patrols shipped under DWM-070 and the Thal settlement under DWM-071; Dalek outposts are garrisoned; Dalek population for the Kaled bunker and Kaalann is still planned.
- Major hostile structures outside `dwm:skaro_military_landmarks` (Kaled bunker DWM-073, Kaalann DWM-074) must add their own `exclusion_zone` against `dwm:thal_settlement` so they never generate beside a settlement.

## How It Works In-Game
1. Mine petrified logs with a pickaxe (or strip with an axe), then craft planks, stairs, slabs, and walls like other builder sets.
2. At the console, cycle the planet locator until **Skaro** is selected, then cycle the biome dial among the five tagged regions.
3. Check radiation on the console reader, sonic Scan, or hold a radiation meter and read its screen before opening the doors.
4. Craft and wear the full EVA suit when exploring hazardous biomes.
5. Pull the materialisation lever to dematerialise, then again in flight to land on Skaro.
6. Debug without a TARDIS: `/execute in dwm:skaro run tp @s ~ 128 ~`.

## Known Constraints
- Skaro is a TARDIS destination, not an alternate travel network or a campaign with bosses, quests, reputation, or a research GUI.
- Terrain identity comes from **vanilla composition**, atmosphere, petrified vegetation, and Dalek architecture — not a full custom stone, sand, and dirt palette. That composition choice is product intent for DWM-066, not temporary art.
- Petrified material is mineralized wood: pickaxe-effective, nonflammable, no saplings or leaves.
- Sky/fog use biome colors and overworld dimension effects; there is no custom Skaro sky renderer.
- Ambient radiation has no persistent dose, medicine, oxygen, suit degradation, block/entity weapon radiation, or structure hotspots (owned by later tickets).
- Dalek architecture, remaining flora, entities, and structures remain owned by their child tickets under E-007. Biome Dalek patrols are owned by DWM-070; core combat remains DWM-051.

## Future Opportunities
- Custom dimension effects for Skaro sky, fog, and clouds.
- Thal trades or professions if a later settlement loop needs them; guards for the watch post; settlement variants (walled, larger).
- Additional Dalek ranks, vehicles, or city-state mechanics beyond the baseline patrol and structure presence.
- EVA-suit degradation, medicines, or structure-scale radiation hotspots.
