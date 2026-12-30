# TARDIS moderation console

Server operators run `/tardis admin` to see and moderate every TARDIS on the server. It needs the same permission
level as `/tardis claim` (gamemaster), checked again by the server on every request from the screen.

## What it shows

- A list of every TARDIS, searchable by owner name, TARDIS id or exterior dimension, with **All**, **Flying** and
  **Unowned** filters. It is sent 50 at a time, with `<` and `>` to turn pages; search and filters run on the
  server, so they cover every page.
- **Overview:** exterior location and facing, interior plot, added ARS rooms, doors, cloak and artron. While a TARDIS
  is in flight the exterior is where it left from.
- **History:** the fast-return stack (up to 16 departure points, newest first). No time or pilot is recorded.
- **Waypoints:** up to 16, by name.

The open screen re-reads the selected TARDIS every two seconds and the list every five.

## What an operator can do

| Action | Notes |
| --- | --- |
| Go outside | Lands beside the exterior's door. Not while in flight. |
| Go inside | Does not claim the TARDIS. Refused if there is no console room to enter. |
| Teleport to a history entry or waypoint | |
| Set owner | By player name, resolved as `/op` does. On an offline-mode server any name is accepted, so check the spelling. One TARDIS per player. |
| Clear owner | The next player without a TARDIS to walk in claims it. |
| Rebuild room | Replaces the console room, as `/tardis rebuild` does. Not while in flight. |
| Delete waypoint | |

Changes are saved immediately and written to the server log with the operator's name.

Owner names come from the server's player cache; an owner it no longer remembers shows as **Unknown player**.
