# Feature: Building Content System

See also: [Docs Index](./index.md)

## Product Intent
Enable players to quickly build coherent Doctor Who-inspired interiors and exteriors using a curated, modular block library.

## Player Outcomes
- Build themed spaces without heavy custom texturing workflows.
- Mix-and-match block families while preserving visual consistency.
- Use recipes that support survival-friendly progression.

## Implemented Now
- Themed block families including:
  - Roundel A / Roundel B
  - Big Roundel A / Big Roundel B
  - TARDIS Wall
  - Chronoplasm Powder variants (multiple colors)
  - Skaro petrified builder variants: stripped log/wood, planks, stairs, slab, wall (natural log/wood live in the Natural Blocks tab)
  - Silver / bronze Dalekanium panel and riveted wall (craft from matching ingots; stonecut between variants)
  - Steel plating, control panel, grating, pillar, lamp and door, plus the conversion chamber (see [Steel](./feature-steel.md))
- Interior decor props (placeable, craftable from white TARDIS wall):
  - Small / large TARDIS chairs (sittable: empty-hand use; sneak to stand)
  - Decorational column
  - TARDIS ceiling vent
  - TARDIS globe (brass armillary sphere that slowly turns on its tilted axis; empty-hand use spins it up)
  - Compact / full TARDIS scanners — working **TARDIS monitors** inside an interior (live ship-status screens; see [TARDIS Exterior Block](./feature-tardis-block.md))
- Localization and item/block presentation for these families.
- Recipe coverage for obtaining and combining core decorative materials.

## How It Works In-Game
1. Gather base resources.
2. Craft themed block components from provided recipes.
3. Combine families to create room panels, corridors, and console-like spaces.
4. Sit in TARDIS chairs with an empty hand; sneak to dismount.
5. Use a TARDIS globe with an empty hand to spin it: the sphere whirls through three turns, its rings swing open and the core lifts, then it settles back to its slow ambient turn. The spin is cosmetic and is not saved.

## Known Constraints
- Current focus is on strong decorative breadth and consistency.
- Some visual polish relies on the completeness of bundled texture assets.

## Future Opportunities
- Add builder starter kits and pattern guides.
- Expand family variants while maintaining naming/material consistency.
