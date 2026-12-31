# Feature: Mondas Dimension

See also: [Docs Index](./index.md), [Cybermen](./feature-cybermen.md), [Skaro Dimension](./feature-skaro-dimension.md), [Steel](./feature-steel.md), [TARDIS Exterior Block](./feature-tardis-block.md), [Differentiation Strategy](./differentiation-strategy.md)

> **Status: Shipped.** Every ticket of the epic is in the mod; see [Implemented Now](#implemented-now).

## Product Intent
Give the Cybermen a home and players a third kind of destination. Skaro asks players to prepare for radiation. Mondas asks them to avoid being seen: it is a frozen, sunless planet where Cybermen march on the surface and the last living things survive in warm caverns below.

## Player Outcomes
- Reach Mondas by TARDIS and land in a chosen surface region.
- Hear a Cyberman patrol before it sees them, then hide, run or fight.
- Find the caverns, where peaceful people and animals are left.
- Gather a new wood family, ground blocks and plants, and build with a steel block set.

## Implemented Now
- **Dimension (DWM-083):** `dwm:mondas`, reached by TARDIS. The planet locator finds it by itself. Debug: `/execute in dwm:mondas run tp @s ~ 128 ~`.
  - **Sky:** time never passes. The sun and moon stay below the ground, stars are at full brightness, there are no clouds, and Overworld rain or storms never reach it. This uses dimension attributes, plus one small mixin (`LevelMondasWeatherMixin`) because vanilla has no setting that turns weather off. The view out through the TARDIS doors shows the same sky.
  - **Light:** the open surface has sky light level 4, as on an Overworld night, but is drawn brighter and in cold blue, so players can walk without a light source. Caves are dark.
  - **Beds:** set the spawn point but can't be slept in, because there is no morning.
  - **Biomes:** the four below. Frost Plains cover most of the planet, including its frozen seas. Machine Fields are the highlands, and Frostwood the damper lowlands.
  - **Thermal Caverns** start roughly 45 blocks below the surface, under about half of the planet. A deep pit or ravine can open into them. They have thermal moss floors and shallow warm pools, lit only by ventcaps.
  - **Ground:** vanilla stone turns to deepslate below Y 0, with vanilla caves, ores and geodes. There are no monster rooms and no surface lava lakes.
  - **Life:** the plants, animals and Cyberman patrols below.
  - **TARDIS:** the biome dial cycles the three surface biomes. The console reads breathable air, normal pressure, freezing temperature and low background radiation.
- **Ground (DWM-081):** `permafrost`, `frozen_permafrost` and `thermal_moss`, the natural ground of Mondas.
  - Frozen permafrost drops permafrost unless mined with Silk Touch. Thermal moss is mined fastest with a hoe, the other two with a shovel.
  - All three count as dirt, so saplings and flowers can be planted on them.
- **Frostwood (DWM-081):** every member that Ash has, without leaves, with the same recipes. The door uses the vanilla door shape.
- **Plants (DWM-084):** each grows wild only in the biomes listed under [Flora](#flora).
  - **Frostwood trees:** bare trunks 8 to 10 blocks tall with four limbs. Saplings grow at any light level.
  - **Frostwood saplings:** the trees have no leaves, so each Frostwood log has a 10% chance to drop a sapling as well as itself (more with Fortune). A tree is about 27 logs, so it usually gives two or three.
  - **Rimebloom:** a small flower that can be potted and crafted into light-blue dye.
  - **Frost lichen:** flat ground cover on any soil. Breeds Frostbacks.
  - **Ventcap:** gives light level 10 and stands on any full block.
  - **Heatroot:** eaten or replanted, and as filling as a carrot. It can be planted on any soil, needs no light, water or hoe, and has four stages. It only grows, with or without bone meal, while the block under it is thermal moss or touches thermal moss on one of its four sides. It does not grow wild, so players first get it from refuge farms.
- **Animals (DWM-086):** both have models, sounds and spawn eggs, and spawn in the dark by their own rules (`MondasFaunaSpawnRules`).
  - **Frostback:** herds of 3 to 6 on Frost Plains and in Frostwood, on permafrost or snow under open sky. It has 20 health and drops 1 to 3 mutton and up to 2 leather.
    - It bolts from any Cyberman it can see within 24 blocks, the distance at which a CyberMondan can see a player.
    - Some herds include a calf, with its own model. Two adults fed frost lichen breed one, and lichen helps it grow up. Using the spawn egg on an adult also gives one.
    - It doesn't freeze in powder snow.
  - **Lanternmoth:** groups of 2 to 4 over thermal moss in the Thermal Caverns. It has 6 health and drops nothing. Its abdomen and wing spots are drawn at full brightness but don't light the blocks around them. It counts as ambient life, like a bat, so it despawns far from players and doesn't compete with Frostbacks for the animal limit.
- **Mondasians (DWM-088):** peaceful survivors with 20 health, three skins (farmer, elder and the less common part-converted) and a heat lamp that glows in the dark. They open doors, never fight and drop nothing.
  - They run from any Cyberman within 12 blocks. CyberMondans hunt them, but go for players first.
  - They live only in refuges and stay there. Residents who die are not replaced. The spawn egg and `/summon` work anywhere.
- **Refuges (DWM-088):** `mondasian_refuge`, a village in a cavern of its own in the Thermal Caverns. Debug: `/execute in dwm:mondas run locate structure dwm:mondasian_refuge`.
  - **Way in:** a small brick hut on the surface with a lantern on each corner. A ladder runs from it straight down to the village, with a landing and a lantern every 8 blocks. Natural caves can also open into the cavern.
  - **Village:** four or five brick homes with two residents each, two fenced Heatroot farms and a warm pool, joined by gravel paths. The farms are where players first get Heatroot. There is no loot.
  - **Safety:** no monsters spawn in the refuge or on the ground above it. Cybermen can still walk there.
  - **Where:** it needs a natural cave floor in the Thermal Caverns under dry, fairly level ground. There is about one per 950 blocks.
- **Steel blocks (DWM-082):** steel plating with stairs, slab and wall, control panel, grating, pillar, lamp and door, plus the conversion chamber, steel scrap and cyber component. See [Steel](./feature-steel.md).
- **Cyberman patrols (DWM-085):** squads of 3 to 5 CyberMondans march across the surface. The rules are in [Cyberman patrols](#cyberman-patrols), and the numbers in `CyberPatrolLogic`.
  - **Formation:** the followers walk in two files on the leader's own trail, so only the leader finds a path. A follower that ends up more than 9 blocks away, such as after a fight, finds its own way back, and the leader waits up to 15 seconds for it. One that is stranded on a ledge may jump down up to 10 blocks. One that falls into a pit it can't climb out of is left behind.
  - **Leader lost:** the next member takes over. The squad is saved with the world.
  - **Alert:** a member's target is shared with every squadmate within 40 blocks of that target. That includes Mondasians, but a squad hunting one turns on a player as soon as a member sees them. The squad gives up 5 seconds after the last member lost sight of it.
  - **Footsteps:** heard up to 40 blocks away.
  - **Spawning:** only under open sky, and never in the caverns. The planet is always dark, so a spawn budget (`spawn_costs`) limits how close together squads can spawn, and a chance per attempt slows how fast they are replaced. In a test of 10 minutes per biome, a player had 2 to 4 squads around them in Machine Fields, 1 to 2 on Frost Plains, and about 1 in Frostwood, where the first took the longest to appear.
  - **Despawning:** a squad stays until the player is 128 blocks away, so it never thins out one by one.
  - **Drops:** 0 to 2 steel scrap, more with Looting. When a player makes the kill, there is a 15% chance of a cyber component, plus 5% per Looting level.
  - Spawn eggs and `/summon` give a single CyberMondan without a squad, which wanders as before.

- **Homesteads (DWM-087):** `mondas_homestead`, an abandoned brick house on Frost Plains or in Frostwood, with one loot chest and no guards. Debug: `/execute in dwm:mondas run locate structure dwm:mondas_homestead`.
  - **Two versions:** a cottage with a cold hearth and a hole in its roof, and a farmhouse with most of its roof gone, beside an empty animal pen. A few bricks, roof stairs and window panes are missing at random.
  - **Loot:** household things such as coal, bread, string, leather and candles, sometimes a Frostwood sapling or rimebloom, and rarely a clock.
- **Cyberman posts (DWM-087):** `cyberman_post`, a lit steel building in Machine Fields or on Frost Plains, with one loot chest. Debug: `/execute in dwm:mondas run locate structure dwm:cyberman_post`.
  - **Two versions:** a checkpoint (a guardhouse behind a walled forecourt) and a relay (an open-sided pavilion round a signal mast). The ways in have no doors.
  - **Guards:** 3 to 6 CyberMondans. Three posts are always manned and three have a 50% chance. Guards are placed once, never despawn and are not replaced when they die.
  - **On guard:** each stands at its own post and looks from side to side. When one sees a player, all of them attack, by the patrol alert rule. They go back to their posts afterwards, and give up a chase more than 40 blocks from the post. They never join a patrol.
  - **Loot:** steel scrap, steel ingots and plating, redstone, iron and copper, sometimes a cyber component, and rarely a steel pickaxe or sword.
- **Placement of both:** together with the conversion facility they share the structure set `mondas_surface_landmarks` (spacing 16 chunks, separation 6, nine homesteads to three posts to one facility), so their buildings never overlap; the buried rooms of a facility can reach under one. They need dry ground inside their own biomes that is level to within 3 blocks for a homestead and 4 for a post (structure type `dwm:level_site_jigsaw`). Much of Frost Plains is frozen sea, which has neither.
  - The templates are Java layouts in `MondasSurfaceTemplates`; the guards are in `worldgen/template_pool/mondas/cyberman_post.json`.
- **Conversion facility (DWM-089):** `conversion_facility`, a large dungeon under Machine Fields and the hardest place on Mondas. Debug: `/execute in dwm:mondas run locate structure dwm:conversion_facility`; the entrance is up to three chunks from the place it gives.
  - **Way in:** a steel blockhouse with a lit mast and two guards by its open door. Stairs lead 18 blocks down to a single buried floor.
  - **Rooms:** every facility has a passage, a hall, two wards with a side room behind each, a conversion room and a control room. The passage, wards, side rooms and conversion room come in two or three versions: a clear or gated passage, wards with beds or cells, a store, power room or barracks, and conversion chambers along the walls or in a ring. All ways between rooms are open, and every room can be reached on foot.
  - **Guards:** 13 to 27 CyberMondans, placed once and never replaced. They behave like the guards of a post, and each room is a squad of its own, so a fight in one room doesn't wake the whole facility.
  - **Loot:** a chest in each ward, store and conversion room and one in the control room, with steel, redstone, gold, cyber components and now and then a diamond or an enchanted steel sword or axe.
  - **Vault:** behind the control room, closed by a steel door with a button on either side. Its chest always holds 3 to 6 cyber components, 3 to 6 diamonds and an enchanted steel tool or sword, plus a few other finds such as steel lamps, a conversion chamber or an enchanted book.
  - **Where:** it needs dry ground in Machine Fields that is level to within 3 blocks for the blockhouse and covers every other room. It looks for such a spot up to two chunks round its own (`buried_rooms` and `search_radius` of `dwm:level_site_jigsaw`). In one test world there was about one per 1,600 blocks.
  - The templates are Java layouts in `ConversionFacilityTemplates`; the guards are in `worldgen/template_pool/mondas/conversion_facility/`.

## Contract
The rules below are fixed for every Mondas ticket. Changing one means changing this page first.

### Setting
- **Era:** late Mondas. Conversion is under way, and some people and animals are left.
- **Travel:** TARDIS only.
- **Cybermen:** CyberMondan only. The other three types come from elsewhere.
- **Minecraft version:** 26.2. Mondas is ported to later versions along with Gallifrey and Skaro.

### Dimension and biomes
Dimension `dwm:mondas` is always dark: no sun or moon, stars at full brightness, and a faint cold blue light that players can walk by.

| Biome | Where | Ground and look | Life |
| --- | --- | --- | --- |
| `dwm:mondas_frost_plains` | Surface, most common | Frozen permafrost, snow patches, frozen lakes | Frostbacks, occasional patrols |
| `dwm:mondas_frostwood` | Surface | Permafrost under pale, leafless frozen trees | Frostbacks, rare patrols |
| `dwm:mondas_machine_fields` | Surface, highland | Bare stone, gravel and steel plating debris | Common patrols |
| `dwm:mondas_thermal_caverns` | Underground only | Thermal moss, warm pools, glowing fungus | Lanternmoths, Mondasians, no patrols |

- `#dwm:is_mondas` lists all four biomes.
- `#dwm:is_mondas_surface` lists the three surface biomes and feeds the TARDIS biome dial, because the TARDIS lands on the surface.
- Underground stone is vanilla stone and deepslate, so vanilla ores work unchanged.
- No Overworld animals or monsters, and no Gallifrey or Skaro content.

### Blocks and items
Blocks are named after what they are crafted from: "steel door", not "cyber door".

| Family | IDs (`dwm:`) | Source |
| --- | --- | --- |
| Ground | `permafrost`, `frozen_permafrost`, `thermal_moss` | Mined on Mondas |
| Frostwood | The same members as Ash, without leaves | Frostwood trees |
| Steel blocks | `steel_plating` (with `_stairs`, `_slab`, `_wall`), `steel_control_panel`, `steel_grating`, `steel_pillar`, `steel_lamp`, `steel_door` | Crafted from `steel_ingot`; the lamp also needs a `cyber_component` |
| Decoration | `conversion_chamber` | Crafted from steel, lamps, glass, a control panel and a `cyber_component` |
| Items | `steel_scrap`, `cyber_component` | Dropped by CyberMondans; four scraps make a steel ingot |

- Buildings use regular Minecraft bricks. There are no new brick variants.
- Natural ground must not show an obvious repeat. Each ground block uses quiet grain, two or three textures and random turns through its blockstate.

### Flora
| Plant | Where | Role |
| --- | --- | --- |
| Frostwood tree | Frostwood | Wood; saplings grow in the dark |
| `rimebloom` | Frost Plains, Frostwood | Flower; light-blue dye |
| `frost_lichen` | Frost Plains | Ground cover; breeds Frostbacks |
| `ventcap` | Thermal Caverns | Glowing fungus; the caverns' natural light |
| `heatroot` | Refuge farms | Food crop; grows beside thermal moss without light |

### Mobs
| Mob | Where | Behaviour |
| --- | --- | --- |
| `frostback` | Frost Plains, Frostwood | Peaceful woolly herd animal. Flees Cybermen, so a running herd warns of a patrol |
| `lanternmoth` | Thermal Caverns | Peaceful small glowing flyer |
| `mondasian` | Refuges only, never in biome spawn lists | Peaceful survivor. Flees Cybermen, and Cybermen attack them |

Mondas animals use their own spawn rule, because the vanilla one needs light above 8.

### Cyberman patrols
- **Squad:** 3 to 5 CyberMondans, one of them the leader.
- **March:** the leader walks between points 24 to 48 blocks apart, and the others follow in two files.
- **Alert:** when one sees a player, the whole squad attacks. When it loses the player, it re-forms and marches on.
- **Warning:** footsteps carry further than the 24-block sight range.
- **Limit:** a spawn budget caps numbers, because the planet is always dark.
- CyberMondans spawn naturally on Mondas only, apart from whatever DWM-077 later adds to the Overworld.

### Structures
| Structure | Where | Contents |
| --- | --- | --- |
| `mondas_homestead` | Frost Plains, Frostwood | Small and common. Abandoned brick house, one loot chest, no guards |
| `cyberman_post` | Machine Fields, Frost Plains | Small. Steel-plated checkpoint, 3 to 6 stationed CyberMondans, one chest |
| `mondasian_refuge` | Thermal Caverns | Medium and rare. Peaceful village with Heatroot farms and a lit shaft to the surface |
| `conversion_facility` | Machine Fields | Large and rare. Multi-room dungeon with the best loot on Mondas |

- Posts and facilities keep a minimum distance from refuges: their structure sets need an `exclusion_zone` of at least 8 chunks round `dwm:mondasian_refuge` (checked by `MondasianRefugeResourceTest`).
- Structure templates never contain live mobs.

## Ticket Ownership
Epic: [E-008](https://github.com/adam-k-ali/DWM/issues/406).

| Ticket | Owns | Waits for | Status |
| --- | --- | --- | --- |
| [DWM-080](https://github.com/adam-k-ali/DWM/issues/407) | This contract | | This page |
| [DWM-081](https://github.com/adam-k-ali/DWM/issues/408) | Ground blocks and the Frostwood family | 080 | Shipped |
| [DWM-082](https://github.com/adam-k-ali/DWM/issues/409) | Steel blocks, conversion chamber, scrap and component items | 080 | Shipped |
| [DWM-083](https://github.com/adam-k-ali/DWM/issues/410) | Dimension, sky, biomes, biome dial and readout | 081 | Shipped |
| [DWM-084](https://github.com/adam-k-ali/DWM/issues/411) | Trees, plants and the Heatroot crop | 081, 083 | Shipped |
| [DWM-085](https://github.com/adam-k-ali/DWM/issues/412) | Patrols, Cyberman spawning and drops | 082 (items), 083 | Shipped |
| [DWM-086](https://github.com/adam-k-ali/DWM/issues/413) | Frostback and Lanternmoth | 083 | Shipped |
| [DWM-087](https://github.com/adam-k-ali/DWM/issues/414) | Homestead, Cyberman post, stationed Cybermen | 082, 083, 085 | Shipped |
| [DWM-088](https://github.com/adam-k-ali/DWM/issues/415) | Mondasians and refuges | 082, 083, 084 | Shipped |
| [DWM-089](https://github.com/adam-k-ali/DWM/issues/416) | Conversion facility | 082, 085, 087 | Shipped |

The first playable version is DWM-080, 081, 083, 085 and 086, plus the two dropped items from DWM-082.

[DWM-077](https://github.com/adam-k-ali/DWM/issues/379) (Cybermen world presence) keeps the Overworld tomb and the converted cow and pig.

## Known Constraints
- No cold hazard or protective clothing, no quests, trades or bosses.
- Mondasians are not turned into Cybermen, and the conversion chamber is decoration only.
- The biomes, plants and animals are original DWM ideas, not taken from the show.

## Future Opportunities
- The planet's propulsion unit as a surface landmark, and a full undercity.
- Converting Mondasians into CyberMondans, and Cybermats.
- A cold hazard with protective clothing.
