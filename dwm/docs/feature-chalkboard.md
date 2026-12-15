# Chalkboard and easel

Two craftable props for the Toyota interior (and anywhere else): a wall **chalkboard** and a free-standing **chalkboard easel**. Players right-click one to draw on it in a screen; the drawing is saved in the block and shown on the board in the world.

## Player-visible behaviour

- **Chalkboard** (`dwm:toyota_chalkboard`): mounts on the face you click; on a floor or ceiling it faces you. Breaks with an axe.
- **Chalkboard Easel** (`dwm:toyota_chalkboard_easel`): two blocks tall, faces you. Using either half opens the board.
- Right-click opens the drawing screen: a 64x64 canvas, 8 chalk colours (index 0 is the clean slate), brush sizes 1-3, **Clear** (press twice to confirm) and **Done**.
- Boards next to each other on one wall (same facing) share frame edges and read as one big board. Arrows appear on the screen to move to the neighbouring board; the drawing is saved first.
- Only one player writes on a board at a time. A lock lasts at most 5 minutes and is dropped when the writer walks more than 8 blocks away or closes the screen. Someone else using a locked board sees "Someone else is writing on this board".
- A drawing is saved when the screen closes or moves to a neighbour, not while drawing.

Known limits in this version: a broken board does not keep its drawing (the item has no data); the easel has no recipe or creative-only gate yet.

## Data and network

- The block entity (`dwm:toyota_chalkboard`, class `ChalkboardBlockEntity`) stores `canvas` (the packed 64x64 4-bit drawing, 2048 bytes, saved as 512 ints) and `revision`, and syncs both to clients. The lock and per-player save times are never saved or synced.
- The easel keeps its block entity on the lower half only.
- Payloads: `OpenChalkboardScreen` (S2C), `SaveChalkboardC2SPayload`, `CloseChalkboardC2SPayload` (C2S). The server validates every save through `ChalkboardSaveRules` (valid canvas, a real board, in reach, holds the lock, not too soon, valid neighbour) before storing it.

## Rendering

- `ChalkboardBlockEntityRenderer` draws the JSON entity mesh (`models/entity/toyota_chalkboard*.json`, one 64x64 atlas) and the drawing as one translucent quad over the slate. A wall board bakes 16 meshes, one per neighbour combination, so shared frame edges can be hidden.
- `ChalkTextures` keeps one dynamic 64x64 texture per visible board, rebuilt when `revision` changes and freed least-recently-used past 256 boards or on leaving the world.

## Verification

- Unit tests: `ChalkCanvasTest`, `ChalkboardSaveRulesTest`, `ChalkboardPayloadsTest`, `ChalkboardBoardsTest`, `ChalkboardBlockEntityTest`, `ChalkPaletteTest`, `ToyotaChalkboardBlocksTest`, `ChalkboardScreenTest`.
- Client GameTest (`items-ui`): `./dwm/gradlew runClientGameTest -Pgametest.tests=Chalkboard`; screenshots `chalkboard_wall` and `chalkboard_screen`.
- Not automated: a real two-player lock race, and drawing with the mouse.
