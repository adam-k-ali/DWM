package com.adamkali.dwm.tardis.portal;

import com.adamkali.dwm.tardis.data.model.TardisChameleonVariant;
import com.adamkali.dwm.tardis.interior.ConsoleRoomType;

/**
 * Synced exterior shell metadata shared by BOTI and SOTO portal streams.
 *
 * @param inVortex the shell is out of the world (see {@code TardisTravelService.isInVortex}), so the
 *                 interior doors look out on the time vortex instead of an exterior
 * @param consoleRoom the interior behind the doors, which decides where the BOTI look-in stands
 */
public record PortalShellState(
        TardisChameleonVariant variant,
        float doorSwing,
        boolean isOpen,
        float rightDoorSwing,
        boolean rightOpen,
        int exteriorRotation,
        boolean inVortex,
        ConsoleRoomType consoleRoom
) {
    public PortalShellState {
        if (variant == null) {
            variant = TardisChameleonVariant.TT_CAPSULE;
        }
        if (consoleRoom == null) {
            consoleRoom = ConsoleRoomType.FIRST_DOCTOR;
        }
    }

    /** Shell standing in the world, with a First Doctor console room. */
    public PortalShellState(
            TardisChameleonVariant variant,
            float doorSwing,
            boolean isOpen,
            float rightDoorSwing,
            boolean rightOpen,
            int exteriorRotation
    ) {
        this(variant, doorSwing, isOpen, rightDoorSwing, rightOpen, exteriorRotation, false, ConsoleRoomType.FIRST_DOCTOR);
    }
}
