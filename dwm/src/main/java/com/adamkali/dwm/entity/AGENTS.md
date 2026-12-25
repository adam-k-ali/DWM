# AGENTS.md

## Scope
This file applies to `com.adamkali.dwm.entity` and `com.adamkali.dwm.entity.definition` — living mobs, projectiles, seats, and the JSON attribute/AI overlay.

## Local Context
Product behaviour for fauna is documented in `docs/feature-gallifrey-dimension.md`, `docs/feature-dalek.md`, `docs/feature-cybermen.md`, `docs/feature-weeping-angels.md`, `docs/feature-skaro-dimension.md`, and `docs/feature-mondas-dimension.md`. Authoring stats and AI goals is documented in `docs/feature-entity-definitions.md`.

### Attributes and AI
Do **not** hardcode `createAttributes()` values or `registerGoals()` lists on living mobs. Edit `src/main/resources/data/dwm/entity/definition/<id>.json` and the matching JSON Schema branch if you add a goal `type`. Entity classes keep a one-liner:

```java
EntityDefinitions.createAttributes(ID);
EntityDefinitions.registerGoals(this, this.goalSelector, this.targetSelector);
```

JSON is loaded from the jar at init (`EntityDefinitions.initialize()`). `/reload` does not apply. Navigation, variants, sounds, spawn rules, and renderers stay in Java.

### Package layout
| Type | Responsibility |
|------|----------------|
| `*Entity` | Entity class: interactions, NBT, sounds, navigation, variants |
| `definition/` | Codec, loader, apply API (`EntityDefinitions`, `EntityGoal`) |
| `DWMEntityTypes` | `EntityType` registration + spawn placement |
| Client `DWMEntityRenderers` | Renderers only |

## Commands
- Unit tests: `./dwm/gradlew test --tests "com.adamkali.dwm.entity.*"`
- GameTests: `./dwm/gradlew runGametest` (Broakir, Flutterwing, MewingDog, MondasFauna, TimeLord, Thal, Mondasian, Dalek incl. Paradigm and mutant, Cybermen)
- Schema: `ResourceValidationTests.validateEntityDefinitions`

## Conventions
- New living mobs: register the type in `DWMEntityTypes`, add `data/dwm/entity/definition/<id>.json`, keep Java for class-specific behaviour.
- Variants that share most of another mob's definition set `"parent": "<ns:id>"` and list only what differs (maps merge per key, `goals`/`targets` replace wholesale); see `docs/feature-entity-definitions.md`.
- Custom `Goal` subclasses stay in Java; JSON only supplies constructor parameters and optional `can_use` / `filter`.
- `look_at` / `nearest_attackable_target` accept `minecraft:player` and Dalek entity ids (Thal targets).
- `dwm:avoid_entity` takes an entity-type **tag** (`#dwm:thal_fears`); extend the tag in `DWMEntityTagProvider` rather than editing the goal.
- Mondas animals spawn through `MondasFaunaSpawnRules`, because vanilla `Animal.checkAnimalSpawnRules` needs light above 8. A Mondas `Animal` must also override `getWalkTargetValue`, or it refuses to spawn in the dark.
- `ThalSpawnRules` is the pure spawn policy for Thals (no natural/chunk-generation spawns outside settlements); do not add Thals to biome spawner lists. `MondasianSpawnRules` is the same for Mondasians and refuges.

## Common Pitfalls
- Changing JSON requires a process restart, not `/reload`.
- Goal types in the `goals` array must be `Selector.GOAL`; target types belong in `targets`.
- `dwm:dalek_flight`, `dwm:dalek_share_target`, `dwm:dalek_raise_alarm`, the Dalek job goals (`dwm:dalek_hold_post` for sentry/lookout/gunner, `dwm:dalek_patrol`, `dwm:dalek_tend_station`, `dwm:dalek_courier`) and `dwm:not_flying` require `DalekEntity`.
- Dalek job goals run only with no live target; do not use vanilla `setHomeTo` (it blinds target goals) — the 40-block leash in `DalekEntity` handles straying.
- `dwm:guard_post`, `dwm:squad_march`, `dwm:squad_follow` and `dwm:squad_alert` require `CyberMondanEntity`. Its biome entries stay at a pack size of 1: the spawned CyberMondan brings its squad in `finalizeSpawn`.
- `dwm:armed` and `dwm:not_armed` conditions require `ThalEntity`.
- `dwm:tamable_panic`, sit/follow/owner-target goals require `TamableAnimal`.
