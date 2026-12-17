# Feature: Series 7 Console

See also: [Docs Index](./index.md), [Time Rotor Column](./feature-time-rotor-column.md), [TARDIS Exterior Block](./feature-tardis-block.md)

## Product Intent
Give the Toyota (Series 7) interior its console: a six-panel sloped desk under a glass time rotor, with the same controls as the First Doctor console.

## Player Outcomes
- Place a Series 7 console in a creative build and fly the TARDIS from it exactly as from the First Doctor console.
- See the rotor in orange or turquoise, matching the time rotor column standing on it.

## Implemented Now
- `series_7_console` block (creative tab: Functional Blocks; invisible, unbreakable, light level 15, `facing` property). Like the First Doctor console it is protected from players and cannot be broken in survival.
- It extends the shared `AbstractConsoleBlock`, so every control, the interaction entities, the HUD, the circuit-fitted checks and the sonic work unchanged. The control widgets are the same twenty meshes in the same six panels; only where they sit on the desk differs (`Series7ConsoleControls`). Its desk is not squashed in Y, unlike the First Doctor console's 0.8 scale.
- A block-entity renderer draws the stand, six sloped desks, collar and six light beams (`series_7_console.json`), the shared widgets, and the glass last (`series_7_console_glass.json`: the 12-pane rotor tube and the stand drum). The beams bob and spin with the time rotor while the TARDIS travels, exactly as the First Doctor rotor does.
- The mesh is 64 model pixels (four blocks) tall; the tube ends where a time rotor column begins, so a column controller placed four blocks above the console continues it.
- Rotor colour is `rotor_colour` (`orange` or `turquoise`) in the console's synced display state. It picks the console textures and, whenever the console is on the server, is handed to a `time_rotor_column` standing four blocks above it. Display refreshes keep the colour; `Series7ConsoleBlockEntity#setRotorColour` changes it. New consoles are orange.
- The shared lookups find any console type: `FirstDoctorConsoleSync` and the console-room placer work on `AbstractConsoleBlockEntity`, and `ArsService.isInteriorGenerated` accepts any console block.

## How It Works In-Game
1. Place the console (creative inventory) where the interior's console stands.
2. Place a time rotor column controller four blocks above it if you want the tube to continue to the ceiling.

## Known Constraints
- The Toyota console room exists as a structure template, `dwm:toyota_console_room` (23x12x23: octagonal room, dais, Series 7 console at (11, 2, 11), time rotor column at (11, 6, 11), railed galleries and stairs, 3x2 door bank at (10, 1, 1)). Nothing places it yet; it is authored in `ToyotaConsoleRoomTemplates` (test sources) and written by `./gradlew generateStructureTemplates`.
- There is no interior-type concept yet: interiors are still the First Doctor room and nothing places a Series 7 console automatically. The sync finds whichever console stands at the interior's console position. A saved interior type, and a Series 7 room that stamps this console and the column, are the next step.
- Nothing decides which TARDIS state turns the rotor turquoise (see the column doc); the colour is data, and no game rule sets it yet.
- Not drawn on this console: the chameleon hologram above the chameleon dial and the unstabilised-flight rotor smoke (First Doctor only for now).
- The three coordinate-lock pads share one mesh with split hit boxes, as on the First Doctor console.
- The item is a flat icon, not a 3D special renderer.

## Future Opportunities
- Place `toyota_console_room` for a TARDIS, chosen by a stored interior type (the placer, plot sizes, BOTI fallback and ARS doorway are all still sized for the 11x7x17 First Doctor room).
- Hologram and rotor smoke for this console.

## Assets
- Entity models `series_7_console.json` (128x128 atlas, orange and turquoise) and `series_7_console_glass.json` (translucent panes, 64x64, orange and turquoise).
