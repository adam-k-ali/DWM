# Chalkboard and easel

Two craftable props for the Toyota interior (and anywhere else): a wall **chalkboard** and a free-standing **chalkboard easel**. Players right-click one to draw on it in a screen; the drawing is saved in the block and shown on the board in the world.

## Player-visible behaviour

- **Chalkboard** (`dwm:toyota_chalkboard`): mounts on the face you click; on a floor or ceiling it faces you. Breaks with an axe.
- **Chalkboard Easel** (`dwm:toyota_chalkboard_easel`): two blocks tall, faces you. Using either half opens the board.
- Right-click opens the drawing screen: a 64x64 canvas with a hint ("Click and drag to draw") and labelled sections for **Chalk** (seven colours: dust plus six chalks; hover for a name), **Tool** (Draw or Erase back to the clean slate, index 0) and **Brush size** (fine, medium, thick: 1, 2 or 3 pixels). Selected colour, tool and brush show a white outline.
- Below the screen: **Clear board** (press twice to confirm), **Cancel** (closes without saving) and **Done** (saves and closes). Esc also saves and closes.
- **Joined walls:** boards next to each other on one wall (same facing) share frame edges and read as one big board. Using any of them opens the whole wall as **one canvas**, so a stroke runs straight across the joins; there are no arrows to move between boards. A button under the canvas shows or hides dashed lines where each board ends. The wall is the largest filled rectangle around the board you used, at most **3 wide and 2 tall** (6 boards, 192 x 128 pixels); boards beyond that, or outside the rectangle, are not part of it and open as their own wall. An easel is always a wall of one.
- The canvas is drawn at the largest whole scale that fits the window (1 to 4 screen pixels per canvas pixel), so a 3 x 2 wall on a small window is small but complete.
- Only one player writes on a board at a time. Opening a wall locks **every** board in it. A lock lasts at most 5 minutes and is dropped when the writer walks more than 8 blocks away or closes the screen. Someone else using any locked board of the wall sees "Someone else is writing on this board".
- A drawing is saved when the screen closes, not while drawing.

Known limits in this version: a broken board does not keep its drawing (the item has no data); the easel has no recipe or creative-only gate yet.

## Data and network

- The block entity (`dwm:toyota_chalkboard`, class `ChalkboardBlockEntity`) stores `canvas` (the packed 64x64 4-bit drawing, 2048 bytes, saved as 512 ints) and `revision`, and syncs both to clients. The lock and per-player save times are never saved or synced.
- The easel keeps its block entity on the lower half only.
- Payloads: `OpenChalkboardScreen` (S2C: the used board's position, the wall's columns and rows, one packed drawing per board, row by row from the top left), `SaveChalkboardC2SPayload` (the same shape), `CloseChalkboardC2SPayload` (C2S). Sizes over 3 x 2, or a drawing count that does not match the size, fail to decode.
- `ChalkboardWall` finds the wall (largest filled rectangle around the used board within the cap) and numbers its boards; `ChalkWallCanvas` edits the whole wall as one canvas over one `ChalkCanvas` per board. `ChalkboardServer` recomputes the wall from the position on every save and close; the client's sizes are only checked against it.
- The server validates every save through `ChalkboardSaveRules` (a real board, the wall matches what the server found, every drawing valid, every board in reach and locked by the player, not too soon) before storing all boards together; a failed check stores nothing.

## Rendering

- `ChalkboardBlockEntityRenderer` draws the JSON entity mesh (`models/entity/toyota_chalkboard*.json`, one 64x64 atlas) and the drawing as one translucent quad over the slate. A wall board bakes 16 meshes, one per neighbour combination, so shared frame edges can be hidden.
- `ChalkTextures` keeps one dynamic 64x64 texture per visible board, rebuilt when `revision` changes and freed least-recently-used past 256 boards or on leaving the world.

## Verification

- Unit tests: `ChalkCanvasTest`, `ChalkboardSaveRulesTest`, `ChalkboardPayloadsTest`, `ChalkboardWallTest`, `ChalkWallCanvasTest`, `ChalkboardBlockEntityTest`, `ChalkPaletteTest`, `ToyotaChalkboardBlocksTest`, `ChalkboardScreenTest`.
- Client GameTest (`items-ui`): `./dwm/gradlew runClientGameTest -Pgametest.tests=Chalkboard`; screenshots `chalkboard_wall`, `chalkboard_screen` (2 x 2 wall), `chalkboard_screen_3x2` and `chalkboard_screen_single`.
- Not automated: a real two-player lock race, locking a whole wall on a live server, and drawing with the mouse.
