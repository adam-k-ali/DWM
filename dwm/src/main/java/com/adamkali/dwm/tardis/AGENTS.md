# AGENTS.md

## Scope
This file applies to `com.adamkali.dwm.tardis` and its subpackages — the TARDIS exterior, interior dimension, console, travel, and portal systems.

## Local Context
TARDIS gameplay spans persistence, server-authoritative logic, world placement, and heavy client rendering. Product behaviour is documented in `docs/feature-tardis-block.md`, `docs/feature-tardis-door-button.md`, and `docs/feature-chameleon-system.md` (experimental, config-gated).

### Package layout
| Package | Responsibility |
|---------|----------------|
| `tardis.logic` | Server-side rules and orchestration (`TardisLogic`, travel, locks, circuits, landing). Prefer extracting testable pure logic here. |
| `tardis.admin` | Operator console (`/tardis admin`): read-only mapping/filtering (`TardisAdminLogic`) and permission-gated actions (`TardisAdminService`). |
| `tardis.data` / `data.model` | Persistence (`TardisDataLoader`, JSON on disk) and immutable-ish state models (`TardisDataModel`, waypoints, door/travel phase). |
| `tardis.interior` | Interior dimension layout, plot allocation, room placement, deferred approach preload (`TardisInteriorService`, `TardisInteriorPreloadService`, `FirstDoctorConsoleRoomLayout`). `ConsoleRoomType` holds every per-room position: use `ConsoleRoomType.of(tardisId)`, never the First Doctor constants, for a live interior. `ConsoleRoomChangeService` swaps rooms. |
| `tardis.portal` | Portal stream sampling/sync between exterior aperture and interior view (`PortalStreamSyncService`). |
| `tardis.boti` | Bigger-on-the-inside interior mesh sampling and relative position codec (shared data for client BOTI renderer). |
| `tardis.soto` | Scanning-the-outside exterior sampling and atmosphere (chameleon/SOTO path). |
| `block` / `block.entities` (outside package) | Block types and BEs that TARDIS logic drives — keep block interaction thin, delegate to logic. |
| `src/client/java/.../render/` | Client renderers (`TardisBlockEntityRenderer`, `PortalDoorRenderer`, `TardisBotiRenderer`, console HUD, monitor screens in `TardisDecorBlockEntityRenderer` laid out by `TardisMonitorScreenLayout`). No gameplay state changes. |

Entry orchestration for doors/travel generally flows: block/BE interaction → `TardisLogic` / feature `*Logic` → `TardisDataLoader` persist → optional `PortalStreamSyncService` or interior services.

## Commands
- Unit tests: `./dwm/gradlew test --tests "com.adamkali.dwm.tardis.*"`
- GameTests (door/interior/landing/console): `./dwm/gradlew runGametest`
- Vanilla APIs (portal/BOTI/SOTO): Grep `dwm/minecraft-sources` first; unpack with `./dwm/gradlew unpackMinecraftSources` (see repo-root **Reading Minecraft sources**).

## Conventions
- **Server authoritative** — mutate `TardisDataModel` on the server; sync to clients via existing payloads/render state, not client-side persistence.
- **Logic extraction** — new rules belong in focused `*Logic` classes with JUnit tests under `src/test/java/.../tardis/logic/`.
- **GameTests** — redirect TARDIS saves in tests: `TardisDataLoader.tardisSaveDirectory = context.getWorld().getServer().getSavePath(WorldSavePath.ROOT).resolve("gametest_tardis_data");`
- **Rendering** — portal/BOTI changes stay in `src/client/java`; keep ghost-mesh / preload logic testable where possible (`TardisInteriorPreloadService` tests, `SotoGhostMeshCacheTest`, etc.).
- Blocks register in `DWMBlocks`; TARDIS-specific blocks often pair with dedicated BEs and datagen in `com.adamkali.dwm.datagen`.

## Common Pitfalls
- Do not reference client render classes from `tardis.logic` or `tardis.data`.
- Door swing/travel phase timing — use GameTest waits; unit-test phase transitions in logic tests.
- Chameleon GUI is config-gated and off by default. Door portals (BOTI/SOTO, `enableDoorPortals`) default **on**; client GameTests set the toggle explicitly in `ClientGameTestSupport.stage(...)` (off for most scenarios, on for the portal scenarios) — do not assume either state in tests without setting config.
- Interior rebuild/plot allocation is order-sensitive — check `TardisInteriorGameTests` before changing placement rules.
- Travel audio assets may be regenerated via `tools/` scripts — commit resulting OGGs under client resources, not fixture WAVs.
- Do not glob `~/.gradle/caches` for vanilla sources; portal/chunk/light work must read `dwm/minecraft-sources` (not NeoForge `ng_execute` trees).
