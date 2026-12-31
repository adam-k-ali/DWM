# Feature: Steel

See also: [Docs Index](./index.md), [Colour palette](./palettes/steel.md), [Azbantium](./feature-azbantium.md)

## Product Intent
Give survival players a mid-tier metal between iron and diamond: craftable from common ingredients, useful for tools, without introducing a custom furnace or ore.

## Player Outcomes
- Craft steel ingots from iron and coal.
- Craft a full steel tool set (sword, pickaxe, axe, shovel, hoe).
- Repair steel tools with steel ingots.
- Build with a steel block set: plating, control panels, grating, pillars, lamps and doors.
- Place a conversion chamber as a decorative centrepiece.

## Implemented Now
- **Item:** Steel Ingot (`dwm:steel_ingot`) — shapeless `minecraft:iron_ingot` + `minecraft:coal` (charcoal does not substitute)
- **Tools:** sword, pickaxe, axe, shovel, hoe
- **Tier:** iron harvest level (`INCORRECT_FOR_IRON_TOOL`); durability 500, mining speed 7.0, attack bonus 2.5, enchantability 12 (strictly between iron and diamond)
- **Building blocks:** Steel Plating (with stairs, slab and wall), Steel Control Panel, Steel Grating, Steel Pillar, Steel Lamp, Steel Door
  - As tough as an iron block (hardness 5.0, blast resistance 6.0). A stone pickaxe or better is needed for drops, except for the door
  - Pillars and lamps can be placed along any axis; lamps give light level 14
  - Grating is see-through, can be waterlogged, and mobs cannot spawn on it
  - The door works like an iron door: it opens with redstone, not by hand
- **Decoration:** Conversion Chamber (`dwm:conversion_chamber`), two blocks tall, light level 9 from its roof lamp. It places and breaks as one block and does not convert anything
- **Ingredients:** Steel Scrap (`dwm:steel_scrap`) and Cyber Component (`dwm:cyber_component`)
- Localization, recipes, tags, and models via datagen

## How It Works In-Game
1. Combine one iron ingot and one coal in a crafting grid to make a steel ingot.
2. Craft tools with steel ingots and sticks using the same shaped patterns as iron/diamond tools.
3. Steel tools mine the same blocks as iron tools, but last longer and mine/hit slightly harder.
4. Craft a 2×2 of steel ingots into 8 plating. Cut plating into stairs, slabs, walls, pillars or grating at a stonecutter, or craft those shapes.
5. Craft 6 ingots into 3 doors, and 8 plating around redstone into 8 control panels.
6. Craft 4 plating, 4 glass and a cyber component into 4 lamps. The conversion chamber takes 4 ingots, 2 lamps, a cyber component, glass and a control panel.
7. Four steel scraps make one steel ingot.

## Known Constraints
- No steel armor or storage block. The Dalek architecture grille is separate Skaro work.
- No ore or smelting path — steel is craft-only.
- Nothing drops steel scrap or cyber components yet, so lamps and conversion chambers need creative mode until CyberMondans drop them ([DWM-085](https://github.com/adam-k-ali/DWM/issues/412)).

## Future Opportunities (Planned)
- Storage block packing and Dalek architecture grille family may reuse `steel_ingot`.
