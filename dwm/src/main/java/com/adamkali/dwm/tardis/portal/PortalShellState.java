package com.adamkali.dwm.tardis.portal;

import com.adamkali.dwm.tardis.data.model.TardisChameleonVariant;

/**
 * Synced exterior shell metadata shared by BOTI and SOTO portal streams.
 *
 * @param inVortex the shell is out of the world (see {@code TardisTravelService.isInVortex}), so the
 *                 interior doors look out on the time vortex instead of an exterior
 */
public record PortalShellState(
        TardisChameleonVariant variant,
        float doorSwing,
        boolean isOpen,
        float rightDoorSwing,
        boolean rightOpen,
        int exteriorRotation,
        boolean inVortex
) {
    public PortalShellState {
        if (variant == null) {
            variant = TardisChameleonVariant.TT_CAPSULE;
        }
    }

    /** Shell standing in the world. */
    public PortalShellState(
            TardisChameleonVariant variant,
            float doorSwing,
            boolean isOpen,
            float rightDoorSwing,
            boolean rightOpen,
            int exteriorRotation
    ) {
        this(variant, doorSwing, isOpen, rightDoorSwing, rightOpen, exteriorRotation, false);
    }
}
