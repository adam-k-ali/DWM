package com.adamkali.dwm.render.vortex;

import com.adamkali.dwm.render.portal.PortalSceneStore;
import com.adamkali.dwm.tardis.portal.PortalStreamKind;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class VortexPortalGateTest {
    private final UUID id = UUID.randomUUID();

    @BeforeEach
    @AfterEach
    void reset() {
        VortexPortalGate.clearAll();
    }

    @Test
    void parked_showsExteriorWithoutAskingWhetherItIsReady() {
        assertFalse(VortexPortalGate.showVortex(id, false, () -> fail("must not be asked")));
    }

    @Test
    void landing_holdsTheVortexUntilTheExteriorIsReady() {
        assertTrue(VortexPortalGate.showVortex(id, true, () -> true));
        assertTrue(VortexPortalGate.showVortex(id, false, () -> false));
        assertFalse(VortexPortalGate.showVortex(id, false, () -> true));
        // Released: a later stream hiccup shows the normal placeholder, not the vortex.
        assertFalse(VortexPortalGate.showVortex(id, false, () -> false));
    }

    @Test
    void hold_isPerTardis() {
        assertTrue(VortexPortalGate.showVortex(id, true, () -> true));
        assertFalse(VortexPortalGate.showVortex(UUID.randomUUID(), false, () -> false));
    }

    @Test
    void invalidatingTheScene_releasesTheHold() {
        VortexPortalGate.showVortex(id, true, () -> true);
        PortalSceneStore.invalidate(PortalStreamKind.SOTO, id);
        assertFalse(VortexPortalGate.showVortex(id, false, () -> false));

        VortexPortalGate.showVortex(id, true, () -> true);
        PortalSceneStore.invalidateAll();
        assertFalse(VortexPortalGate.showVortex(id, false, () -> false));
    }
}
