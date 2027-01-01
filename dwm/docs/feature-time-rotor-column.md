# Feature: Time Rotor Column

See also: [Docs Index](./index.md), [TARDIS Exterior Block](./feature-tardis-block.md)

## Product Intent
Give the Toyota (Series 7) interior its signature glass time rotor: a tall tube of light beams that rises from the console to the ceiling.

## Player Outcomes
- Build a time rotor column in any TARDIS interior from one block.
- See the rotor in orange or turquoise.

## Implemented Now
- `time_rotor_column` block (creative tab: Building Blocks; invisible, light level 12). It is the controller: place it at the bottom centre of the column.
- A block-entity renderer draws a 3x3x5 column from that one block: a 12-sided glass tube of six light beams (full bright) under a ceiling hub. There are no supports, collars or other blocks; the 44 other cells of the 3x3x5 space stay air.
- Rotor colour is data on the block entity: `rotor_colour` (`orange` or `turquoise`), saved with the block, synced to clients, and settable through `TimeRotorColumnBlockEntity#setColour`. New columns are orange.
- The beams carry the same `time_rotor` bob and `Time_middle` spin channels as the First Doctor console, so a console can drive them. Nothing drives them yet: the column rests.

## How It Works In-Game
1. Place the column block on the floor where the rotor should stand.
2. It draws the glass tube five blocks up from the block's base; leave the space above it clear.

## Known Constraints
- Nothing in the mod decides which TARDIS state turns the rotor turquoise. The colour is plain data defaulting to orange until that rule is chosen; there is no in-game way to change it yet (a command, or a console driving it, can call the setter).
- The block itself is one cell; the tube is a render, so it does not collide and breaking is by the controller block.

## Future Opportunities
- Make the column bob and spin with the console below it (the [Series 7 console](./feature-series-7-console.md) already hands it its colour).
- Pick the colour from a TARDIS state once one is chosen.

## Assets
- Entity models `time_rotor_column.json` (body, 128x128 atlas, one orange and one turquoise texture) and `time_rotor_column_glass.json` (translucent pane file, 64x128).
