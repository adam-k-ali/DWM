package com.adamkali.dwm.render.vortex;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;

/**
 * Chooses between the time vortex and the exterior look-out for a TARDIS's interior doors.
 * After landing the vortex is held until the new exterior can be drawn, so the doorway goes straight
 * from one to the other instead of flashing the loading placeholder.
 */
public final class VortexPortalGate {
    private static final Set<UUID> HOLDING = ConcurrentHashMap.newKeySet();

    private VortexPortalGate() {
    }

    /**
     * @param inVortex      synced flag: the exterior shell is out of the world
     * @param exteriorReady whether the exterior look-out can draw; only asked after a flight was shown
     */
    public static boolean showVortex(UUID tardisId, boolean inVortex, BooleanSupplier exteriorReady) {
        if (inVortex) {
            HOLDING.add(tardisId);
            return true;
        }
        if (!HOLDING.contains(tardisId)) {
            return false;
        }
        if (exteriorReady.getAsBoolean()) {
            HOLDING.remove(tardisId);
            return false;
        }
        return true;
    }

    public static void clear(UUID tardisId) {
        HOLDING.remove(tardisId);
    }

    public static void clearAll() {
        HOLDING.clear();
    }
}
