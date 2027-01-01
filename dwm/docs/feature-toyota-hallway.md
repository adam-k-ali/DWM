# Feature: Toyota Hallway Blocks

See also: [Docs Index](./index.md), [TARDIS Architectural Reconfiguration System](./feature-tardis-ars.md), [Series 7 Console](./feature-series-7-console.md)

## Product Intent
Let players build the hallways and doorways of the Series 7 (Toyota) TARDIS: angled slate-blue metal walls, lit panels and tapered frames, some punched with holes.

## Player Outcomes
- Build a hallway that narrows at the floor and shoulder, with a clear 4-wide, 4-high opening through every frame.
- Light it, run pipes along it, or seal a doorway.

## Implemented Now
Eight blocks in Building Blocks. All drop themselves and are mined with a pickaxe.

| Block | Notes |
| --- | --- |
| `toyota_hall_wall` | Angled wall, four blocks high (`row` 0-3) |
| `toyota_hall_wall_lamp` | Same wall with a waist lamp (row 1) and a shoulder lamp (row 3); those rows give light 14 |
| `toyota_hall_wall_pipes` | Same wall with pipes at the skirting (row 0) and under the shoulder (row 2) |
| `toyota_hall_corner` | Post where two hallways meet, four blocks high: a wall and rib for each, with lamps in rows 1 and 3 (light 14) |
| `toyota_hall_door_frame` | Half a doorway frame, punched with holes, 8 px deep |
| `toyota_hall_rib` | Half a plain frame, 6 px deep |
| `toyota_hall_ceiling` | Full block that hangs 2 px into the hallway |
| `toyota_hall_bulkhead` | Panel 5 px deep that seals a doorway; collides as a full block |

The floor is the existing `toyota_floor_plate` (with stairs and slab), shared with the Toyota console room: slate metal with 1 px seams. `toyota_floor_grille` has a matching rim.

## How It Works In-Game
1. **Walls:** face the wall's position and stack four blocks. Each one takes the next row from the wall below it. The three wall types can be mixed.
2. **Frames:** look along the hallway. One frame is twelve blocks round a 4x4 opening: a four-block jamb on each side, in line with the walls, and four headers in the ceiling. Each block works out its part from the frame blocks around it. The frame stands against the far side of its blocks, so two frames placed back to back make a full one.
3. **Corners:** look into the corner from where the hallways cross and stack four corner posts. The rest of each rib is
   four rib headers and, on a side with no post, an ordinary rib jamb.
4. **Changing a part:** use a wall, corner or frame with an empty hand to step it to its next row or part.
5. **Pipes** reach across to a frame beside them.
6. **Sealing:** fill the 4x4 opening with bulkheads, facing the same way as the frame.

A typical 8-block stretch is door frame, two walls, rib, rib, two walls, door frame.

## Known Constraints
- The opening holds no frame blocks, so the corridor system can clear or plug it without breaking the frame. Frames reach into it from the wall and ceiling blocks.
- A wall or frame block never changes its row or part by itself, so removing one leaves the rest as they were.
- Slopes collide in 4 px steps.

## In the ARS
Pieces grown while a TARDIS has the Series 7 (Toyota) console room are built from these blocks: see
[Piece Styles](./feature-tardis-ars.md#piece-styles).

## Future Opportunities
- An ARS corridor with `toyota_hall_wall_pipes` ("service run" in the design); the pieces use lamp walls only.

## Assets
- `tools/toyota_hall/gen_assets.py` writes the textures, models, blockstates and item definitions, and the `toyota_floor_plate` texture. It and `ToyotaHallShapes` hold the same two cross-section profiles; change both together.
