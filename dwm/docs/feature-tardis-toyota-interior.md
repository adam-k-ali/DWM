# Feature: TARDIS Toyota Interior (Series 7)

See also: [Docs Index](./index.md), [TARDIS Exterior Block](./feature-tardis-block.md), [Building Content System](./feature-building-content.md), [Block and Item Definitions](./feature-block-item-definitions.md)

> **Status: planned design only.** Nothing in this document is implemented. There is no Toyota room, no Series 7 console block and none of the new blocks below. It is a blueprint for later tickets.

## Product Intent
Give the TARDIS a second, visually distinct interior: the Series 7 console room ("Toyota" is the working name). A player should be able to tell the two rooms apart at a glance, while the console controls and gameplay stay identical to the First Doctor room.

> **Reference.** The set was used from 2012 to 2017. It was redressed for Series 8: bookshelves, chalkboards and a workshop area were added, and the lighting moved from cool neon to a darker red-orange. The brief below follows the redressed (Series 8+) look, checked against a production still of the console room. The Palette section and the roundel/trim rules in Geometry Spec are isolated so they can change without touching the rest of the design.

## Visual Brief
- A dark, industrial room. None of the First Doctor's white roundels: nothing in this room uses a white-centred roundel.
- Octagonal footprint, so the room reads as round rather than as a box.
- A raised central dais carrying the hexagonal console.
- A glass time-rotor shaft rising from below the console to the ceiling, glowing orange (Series 8+).
- Raised galleries with metal railings, reached by staircases.
- Walls of dark blue-grey panelling crossed by copper circuit-trace lines.
- Cream polygon-framed roundels with a circular recessed dish, on the lower walls.
- Circular ring lights higher up the walls: a blue outer ring with an orange centre.
- Horizontal white dotted LED strips running along the walls.
- A grey metal floor with perforated, lit grille panels set radially around the console.

## Geometry Spec
All coordinates are **plot-local**, relative to the structure origin. The room must fit inside `TardisPlotAllocator.PLOT_SPACING` (64) on both horizontal axes. Conventions match `FirstDoctorConsoleRoomLayout`: the door bank is 3×2 and faces SOUTH, and the entrance is the standing position (feet) just in front of the door.

| Item | Value |
|---|---|
| Size X / Y / Z | 23 / 12 / 23 (`y=0` floor, `y=1..10` volume, `y=11` ceiling) |
| Door bank origin | (10, 1, 1): lower cell, slot 0; slots run east when facing south; centred on the north flat |
| Entrance (feet) | (11, 1, 2) |
| Console | (11, 2, 11), on the dais |
| Console light | `LOCAL_CONSOLE.above(3)`, i.e. (11, 5, 11) |
| Reserved structure id | `dwm:toyota_console_room` (no `.nbt` ships yet) |

Let `dx = x − 11` and `dz = z − 11`.

- **Footprint.** Cell `(x, z)` is inside when `|dx| ≤ 11`, `|dz| ≤ 11` and `|dx| + |dz| ≤ 17`. Cells outside are structure void. The north flat is `x = 5..17`, which contains the door bank (`x = 10..12`).
- **Walls.** Footprint cells with at least one 4-neighbour outside the footprint.
- **Dais.** Cells with `dx² + dz² ≤ 20` are raised one block at `y = 1`, so the console stands at `y = 2`.
- **Side galleries** (west `x = 1..5`, east `x = 17..21`, both `z = 6..13`):
  - Floor blocks at `y = 3`, so the walking surface is `y = 4`.
  - Railing on the gallery's own inner edge (`x = 5` west, `x = 17` east) at `y = 4`, so it stands on the gallery floor rather than overhanging it.
  - A three-step `quartz_stairs` run at `z = 16, 15, 14` (`y = 1, 2, 3`), ascending north into the gallery, with solid fill under each step.
  - The east side mirrors the west: `x → 22 − x`.
- **Rotor shaft.** The 3×3 column `x = 10..12`, `z = 10..12`, `y = 6..10` is kept clear for the time rotor. The rotor column block fills it, and the ceiling cells around it (`y = 11`) are plain ceiling until the ceiling detail is confirmed (see Constraints and Open Questions).
- **Wall bands** (bottom to top; deterministic and meant to be tuned in review):
  - `y = 1`: copper trim.
  - `y = 2..4`: Toyota roundels on every second wall cell, circuit-trace panels between them.
  - `y = 5`: LED strip.
  - `y = 6..8`: circuit-trace panels, with a ring light on every third wall cell at `y = 7`.
  - `y = 9`: copper trim.
  - `y = 10`: plain dark wall panel.
- **Floor.** Plain floor plate everywhere, with floor grille panels on the cells just outside the dais (`20 < dx² + dz² ≤ 30`) where `(dx + dz) % 2 == 0`, giving a radial ring of lit panels.
- **Ceiling.** Every footprint cell has a ceiling block at `y = 11`.

## Palette
No existing roundel or wall family fits this room. The existing roundels are square recesses with a flat two-tone look: every coloured roundel takes its `inner` texture from `white_tardis_wall` (the white roundels use `black_tardis_wall`). The `*_tardis_wall` families are flat colour with no panelling. The room is built almost entirely from the new blocks in [New Blocks](#new-blocks).

| Role | Block | Interim stand-in |
|---|---|---|
| Walls | dark wall panel (`dwm:toyota_wall_panel`) | `GRAY_TARDIS_WALL` |
| Wall detail | circuit-trace panels (`dwm:toyota_circuit_panel_*`) | dark wall panel |
| Lower-wall roundels | Toyota roundel (`dwm:toyota_roundel`) | none; leave the cell as wall panel |
| Upper-wall lights | ring light (`dwm:toyota_ring_light`) | none |
| Wall light bands | LED strip (`dwm:toyota_led_strip`) | none |
| Floor | floor plate (`dwm:toyota_floor_plate`) | `GRAY_TARDIS_WALL` |
| Floor lights | floor grille panel (`dwm:toyota_floor_grille`) | floor plate |
| Dais | floor plate | `GRAY_TARDIS_WALL` |
| Ceiling | dark wall panel | `GRAY_TARDIS_WALL` |
| Trim | copper trim (`dwm:toyota_copper_trim`) | vanilla `waxed_cut_copper` |
| Stairs | floor-plate stairs | vanilla `quartz_stairs` |
| Rails | Toyota railing (`dwm:toyota_railing`) | vanilla `iron_bars` |
| Rotor shaft | time-rotor column, orange | vanilla `glass_pane` |
| Light | `minecraft:light` at the console light position | — |

Colours (all to be picked from reference stills with `dwm/tools/palette/`, not by eye):
- Walls and ceiling: dark blue-grey metal.
- Circuit traces and trim: copper / dull brass.
- Roundel frames: cream / light beige.
- Ring lights: blue outer ring, orange centre.
- LED strips: white.
- Floor: mid grey, with lit white-ish perforations in the grilles.
- Rotor: orange (Series 8+).

The only brass-like family in the mod today is Dalekanium, which is Skaro-themed, so it is not reused here.

## Series 7 Console
### Today
- There is no console abstraction. The First Doctor console is First-Doctor-specific end to end:
  - `FirstDoctorConsoleBlock`: block and the `activateControl` dispatch over every control.
  - `FirstDoctorConsoleControls`: the six hex `ConsolePanel`s, the 19-control `LookTarget` enum and per-control hit boxes (via `ConsoleControlSpec`).
  - `FirstDoctorConsoleBlockEntity`: tardis link, synced display state, spawning one `ConsoleControlInteractionEntity` per control.
  - Client: `FirstDoctorConsoleBlockEntityRenderer`, `FirstDoctorConsoleSpecialRenderer`, `FirstDoctorConsoleModel`, the JSON entity model with its 40×40 texture, and 19 widget meshes.
- Already generic and reusable: `ConsoleDisplayState`, `ConsolePilotLogic`, `CircuitInstallLogic`, the `dwm.console.*` lang keys and the widget meshes.
- A copy-paste console would duplicate roughly 1.4k lines of Java plus a model, so the base must be extracted first.

### Design
- **Block.** `dwm:series_7_console` with a `FACING` property, an INVISIBLE render shape (the mesh comes from the block entity renderer), a pedestal collision box, strength −1 and light 15, matching the First Doctor console. It is creative-only and cannot be broken in survival, like the First Doctor console.
- **Refactor first.** Extract an abstract console base covering the shared behaviour:
  - the `activateControl` dispatch, owner and broken-circuit gates;
  - `tardisId` and `ConsoleDisplayState` sync;
  - control-entity maintenance.

  Detach `ConsoleControlSpec` and `LookTarget` from `FirstDoctorConsoleControls`, and replace the hard-wired `instanceof FirstDoctorConsoleBlock` checks in `ConsoleControlInteractionEntity`, `ConsoleControlHud`, `SonicTardisLogic` and `CircuitFittedLogic`.
- **Layout.** A hexagonal deck around a translucent time-rotor column, six panels like the First Doctor console. The control set and behaviour are unchanged, so players keep their muscle memory. Panel assignments:

  | Panel | Purpose | Controls |
  |---|---|---|
  | 1 Environment | exterior atmosphere | oxygen, pressure, temperature, radiation readers |
  | 2 Communications | comms | telepathic circuit |
  | 3 Navigation | destination | biome, waypoint, player and planet dials; X/Y/Z coordinate locks |
  | 4 Security | access | cloak lever, door lock |
  | 5 Systems | power | refueler (artron gauge) |
  | 6 Helm | flight | materialisation lever, chameleon circuit, fast return, stabilisers |

  That is all 19 interactive `LookTarget` values. Hit boxes live in a Series 7 `ConsoleControlSpec` catalog, with mounts taken from the new mesh.
- **Assets.** A JSON entity model and texture under `assets/dwm/models/entity/`, a model class and render layer registration (`DWMRenderLayerManager`), a block entity renderer and item special renderer, plus blockstate, item model and lang entries. The widget meshes are reused.
- **Rotor animation.** Reuse the `TardisControlVariables` inputs (`rotor_bob`, `rotor_spin`) so the rotor bobs while travelling and spins faster with stabilisers off, as on the First Doctor console.
- **Room link.** `FirstDoctorConsoleSync.findConsole` and the placer's `stampInteriorEntities` currently look for the First Doctor console at a fixed position. They must resolve the console by interior type.
- **Tests this needs.** Hit-box geometry (model on `FirstDoctorConsoleControlsTest`), model animation (`FirstDoctorConsoleModelTest`), a client GameTest screenshot of the console, and a server GameTest for control activation.

## New Blocks
Every block below is absent today. Each lists its behaviour and the implementation route.

Every Toyota block needs its own model. The existing `roundel_a` / `big_roundel_a` models (a square recess with a white inner box) are not reused.

**Emissive faces.** Several blocks below have glowing parts. Before ticketing, check whether block model elements on the current `minecraft_version` accept `light_emission`. If they do, every glow below stays in JSON models. If not, use a render-layer overlay, as `tardis_globe_glow.png` and `DalekGlowLayer` do.

- **Toyota roundel** (`dwm:toyota_roundel`). A cream polygon frame with a circular recessed dish in the middle, flush with the wall panels. Needs `FACING`. JSON element rotation is limited to fixed angle steps (22.5° on older versions), which cannot make a pentagon's 72° edges. So either cut the polygon out of the face texture over a recessed element, or build it in Blockbench and bake it to elements. Confirm the side count against reference stills first (see Constraints and Open Questions).
- **Ring light** (`dwm:toyota_ring_light`). A shallow disc standing slightly proud of the wall, with `FACING`. Emissive blue outer ring, emissive orange centre. Light level around 10.
- **Circuit-trace panels** (`dwm:toyota_circuit_panel_*`). Dark wall panels carrying copper trace lines. Vanilla has no connected textures, so the traces only join up across blocks if they come as a set of pieces: straight, corner, T-junction and end cap, each with `FACING` and an axis/rotation property. Traces must meet the block edge at the same offsets on every piece.
- **Dark wall panel** (`dwm:toyota_wall_panel`). Plain dark blue-grey metal with panel seams. A plain JSON block (`tardis_wall_base` parent) plus texture.
- **LED strip** (`dwm:toyota_led_strip`). A thin horizontal bar with `FACING` and a row of emissive white dots. Connects visually end to end, so the dot spacing must tile across blocks.
- **Floor plate** (`dwm:toyota_floor_plate`). Mid-grey metal plate, plus `stairs` and `slab` definitions with it as `base` for the dais and gallery stairs.
- **Floor grille panel** (`dwm:toyota_floor_grille`). A floor plate with a perforated insert whose holes are emissive.
- **Toyota railing** (`dwm:toyota_railing`). A curved silver metal rail. Needs a fence-like block (Java, or a `wall` type if the shape fits).
- **Copper trim** (`dwm:toyota_copper_trim`). A plain JSON block, with a ribbed or riveted face so long runs don't read as flat copper. Generate its palette with `dwm/tools/palette/`; the existing `bronze_dalekanium` palette is the nearest seed.
- **Time-rotor column** (`dwm:time_rotor_column`). A glass shaft with glowing orange tubes, spanning the room height and animating with the travel phase. The rotor only exists inside the console mesh today, so this is a block entity plus renderer, driven by the same travel-phase inputs as the console rotor. Make the glow colour a property or variant, so the earlier cool-toned look can be added later. Java registration; not JSON-definable.
- **Series 8 set dressing** (later). A chalkboard decor block in the `TardisDecorBlock` family. Vanilla bookshelves are fine for the bookshelves.

Not planned: organic or coral textures (2005–2010 room), or white roundels.

### Wiring checklist per block
1. Block definition JSON (`data/dwm/block/definition/`) or Java registration.
2. Creative tab entry in `DWMBlocks`.
3. `DWMLanguageProvider` line.
4. `DWMLootTableProvider` drop.
5. Blockstate and model JSON under `src/client/resources` (hand-maintained for wall and roundel families).
6. Recipe, if craftable.
7. An allowlist entry in `pruneDatagenItemModels` (`build.gradle`) for datagen-owned item models, otherwise the item model is silently deleted.
8. Run `./dwm/gradlew runDatagen` and commit intentional output.

## Interior Selection Gap
There is no notion of interior type today. `TardisDimensions.CONSOLE_ROOM_STRUCTURE_ID` is a single global id, and `TardisDataModel` has no room field. Supporting a second room needs, in order:
- A nullable `TardisDataModel.interiorType`, defaulting to First Doctor when null, so existing saves load unchanged.
- A room descriptor (structure id, size, entrance, door origin and facing, console and light positions) replacing the `FirstDoctorConsoleRoomLayout` statics.
- A selection rule or UI. That is a product decision and is not made here.

These call sites hard-code First Doctor room constants and must move to the descriptor:

| Area | Where |
|---|---|
| Placement | `FirstDoctorConsoleRoomPlacer` |
| Rebuild box and preload tickets | `TardisInteriorService`, `TardisInteriorPreloadService` |
| Monitor lookup by plot | `TardisDataLoader.findAtInteriorPos` |
| Console position, in-room check | `TardisTravelAudio`, `FirstDoctorConsoleSync` |
| Door origin | `TardisLogic`, `PortalStreamSyncService` |
| Light position and chunk bounds | `BotiInteriorSampler` |
| BOTI client door geometry | `BotiPortalContent`, `TardisBotiRenderer` (hard-coded door centre and `Direction.SOUTH`) |
| GameTests | `TardisInteriorGameTests`, `TardisMonitorGameTests` |

## Follow-up Work
Suggested split, as backlog tickets (IDs not yet allocated):
1. `TardisDataModel.interiorType` and the room descriptor.
2. Layout class `ToyotaConsoleRoomLayout` plus unit tests (size, anchors, symmetry, door bank, BOTI visibility, console on dais), then the `dwm:toyota_console_room` structure. Authoring options: build it in-game, or write it as a `TemplateLayout` and register it in `StructureTemplateGeneratorTest.allTemplates()` so it gets a drift check.
3. Console base-class extraction.
4. Series 7 console block, block entity, controls and model.
5. Emissive-face spike: confirm `light_emission` on model elements, or settle the render-layer route.
6. New blocks, one ticket per family: Toyota roundel; ring light; circuit-trace panels; wall panel, floor plate (with stairs and slab) and floor grille; LED strip; copper trim; railing; rotor column.
7. Per-room BOTI/SOTO door geometry on the client.
8. Interior selection UI or command.

## Constraints and Open Questions
- **Roundel shape.** The Toyota roundel frame is believed to be pentagonal, but in a small production still it can read as octagonal. Confirm the side count from a close-up still before modelling.
- **Gallery layout.** The production still shows a staircase behind the console leading to an upper level. Two side galleries are the current plan; confirm against wider reference shots before building the structure.
- **Ceiling.** Fan art shows a large drum of Gallifreyan-script panels with yellow lights above the rotor. Not yet confirmed against production stills, so it is not in the palette.
- **Colours.** All palette colours are approximate until sampled from reference stills.
- Room size is capped by `PLOT_SPACING` (64). 23×12×23 leaves wide margin.
- `BotiRelativePosCodec` packs 5 bits per axis (0..31), and 23 fits. Production sync uses relative VAR_INT coordinates instead.
- BOTI sampling cost grows with room volume. Re-check `PortalStreamGameTests.botiStream_FullSampleStaysWithinBudget` with the new room, since 23×12×23 (6348 cells before the octagon cut) is nearly 5× the First Doctor's 11×7×17 (1309 cells).
- The door-bank facing is hard-coded to SOUTH in several places. Keep the Toyota door SOUTH-facing until the client geometry is generalised.
