# Weeping Angels

See also: [Docs Index](./index.md), [Entity Definitions](./feature-entity-definitions.md)

## Product Intent
A stone statue hunter that turns ordinary cave exploration into tension: it only moves when nobody is looking. The entity id is `dwm:weeping_angel`.

## Status
Experimental. This page grows with each slice of the feature; sections marked *planned* are not in the game yet.

## Appearance
A hooded, veiled stone mourner with a long cloak. It has no legs, no wings and a blank carved mask. Three stone looks share one model and one texture layout:

| Variant | Look |
| --- | --- |
| `limestone` | Pale calcite grey with rain streaks |
| `mossy` | Moss on every upward face, creeping up the cloak, with lichen specks |
| `slate` | Dark grey with hairline cracks |

The variant is chosen at random when the statue spawns and is stored as the `Variant` string tag. To pick one:

```
/summon dwm:weeping_angel ~ ~ ~ {Variant:"slate"}
```

An unknown value falls back to `limestone`.

## Pose
The model blends between two poses with a `reach` value (0 to 1), exposed to `weeping_angel.json` as an animation variable:

- **Rest (0):** hands clasped at the chest, head bowed.
- **Reaching (1):** arms held out in front.

`reach` eases toward 1 while the statue has a target and back to 0 otherwise (10 ticks for a full change). It never changes while the statue is frozen. Logic lives in `WeepingAngelPose`.

## Stats
Defined in `data/dwm/entity/definition/weeping_angel.json`: 60 health, 10 armor, full knockback resistance, speed 0.45 (about twice a zombie), 14 melee damage. It targets players without needing line of sight.

## Freezing
A statue is frozen whenever anything is looking at it. While frozen it cannot walk, jump, turn, be pushed or knocked back, or attack, and its pose holds. Gravity still applies.

- **Observers:** any living, non-spectator player within 64 blocks, and any other statue within 64 blocks whose eyes are uncovered (`reach` of at least 0.5). A statue that is hiding its eyes does not observe, and a statue never observes itself.
- **Gaze test:** vanilla's `isLookingAtMe` with a wide cone (about 60 degrees either side of the view direction), sampled at eye, chest and feet height. Glass does not block it and light level does not matter.
- **Goal condition:** `dwm:unobserved` in `weeping_angel.json` gates its melee attack and stroll goals; see [Entity Definitions](./feature-entity-definitions.md).
- **Mutual locks:** two hunting statues that face each other with eyes uncovered hold each other frozen until something breaks line of sight. That is intended.
- When a statue is released a stone grinding sound plays.

Logic lives in `WeepingAngelObservation` (pure decisions) and `WeepingAngelEntity`.

## Touch
When an unfrozen statue hits a player it rolls an even chance of one of two outcomes (anything that is not a player is simply hit):

- **Hit:** the normal 14 melee damage.
- **Displace:** the player is moved to a random safe spot between 64 and 1000 blocks away in the same dimension, then the statue's touch is on a 5-second cooldown.

Displacement (`WeepingAngelDisplacement`, a server tick service):
- Picks a random point in the ring, inside the world border, and pins its chunk with a loading ticket until it loads. The player gets brief Darkness and Slowness while this runs.
- Looks for a safe standing place in that column: the surface, or the highest safe floor under the Nether roof. The floor must be solid, feet and head space free of blocks, no liquid, and no magma, cactus, campfire or fire.
- Up to 6 columns are tried within 100 ticks. If none works the player takes the 14 damage instead.
- A job is dropped if the player disconnects, dies or changes dimension.

## Spawning
Natural and chunk-generation spawns happen in the Overworld at weight 3 (a zombie is 95), in groups of one, and only in caves: no open sky above and at least 8 blocks below sea level. The vanilla monster darkness rule still applies. The spawn egg, `/summon` and spawners are not restricted. Rules live in `WeepingAngelSpawnRules` and the biome modifier is in `DWMMain`.

The Field Guide has a Creatures chapter with a Weeping Angels page describing the freeze rule and the touch.

## Spawn egg
`dwm:weeping_angel_spawn_egg` in the Spawn Eggs creative tab.

## Known Constraints
- Statues spawn naturally only in caves, and one at a time; there is no structure or surface spawn.

## Testing
- JUnit: `WeepingAngelObservationTest`, `WeepingAngelTouchTest`, `WeepingAngelSpawnRulesTest`, `WeepingAngelDisplacementTest`, `WeepingAngelPoseTest`, `WeepingAngelEntityTest`, `WeepingAngelModelTest` (bakes the real model and checks the pose bindings).
- GameTests (`runGametest`): `WeepingAngelGameTests` (freeze and thaw with a mock player, mutual freezing, covered eyes).
- Client GameTest: `entities_weeping_angels` screenshot in the `entities` category.
