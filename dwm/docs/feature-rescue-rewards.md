# Feature: Rescue Rewards

See also: [Docs Index](./index.md)

## Product Intent

Four items worth leaving home for. They are meant as rewards for answering distress signals, so none of them has a recipe, and a unit test (`RescueRewardRecipeTest`) fails if one is added.

**Status:** the items work, but the distress signals that will hand them out are not built yet. Until then they come only from the creative *Tools and Utilities* tab or `/give`.

## Artron Cell

- Use it on the console refueler to add **250 artron**, the same as 10 Zeiton Crystals. Anyone can.
- Fills up to the tank size. A full tank refuses the cell and keeps it.
- Stacks to 16.

## Artron Capacitor

- The TARDIS **owner** uses it on the console refueler to add **250 tank space** for good: 500, then 750, then 1,000. A TARDIS takes two. A third is refused and kept.
- It arrives empty: it adds room, not fuel, so the gauge percentage drops when one is fitted.
- Every artron percentage (console gauge, sonic Scan, monitors) is of the current tank size.
- The item tooltip shows how many are fitted to your own TARDIS. The monitor's Systems page shows it for the TARDIS it is in.

## Satchel

- Use it in either hand to open 27 slots. The contents stay with the bag, in the vanilla `minecraft:container` component.
- Behind the slots is a room of roundels, bigger than the bag, that shifts as the mouse moves.
- The held item shows the open bag until the screen closes.
- It does not hold another satchel or a shulker box. The same vanilla rule means shulker boxes and bundles refuse satchels when filled by hand.
- The open satchel is locked in place, and the screen closes if it leaves the hand.
- A dropped satchel that is destroyed spills its contents, as shulker boxes do.

## Survey Setting

A sonic setting that outlines ores and chests through walls. See [Sonic Screwdrivers](./feature-sonic-screwdrivers.md#field-modes).

## Known Constraints

- Sonics with no `sonic_state` (creative, `/give`, or from before settings existed) have every mode unlocked, Survey included.
- The satchel room is drawn from flat textured quads in the GUI. It is a view of a fixed room, not a live portal.
