package com.adamkali.dwm.tardis.logic;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.tardis.data.model.TardisDataModel;
import com.adamkali.dwm.tardis.data.model.TardisTravelPhase;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.assertEquals;

class TardisRestoreLogicTest {
    private static final TardisTravelPhase[] TRAVEL_PHASES = {
            TardisTravelPhase.DEMATERIALISING, TardisTravelPhase.IN_FLIGHT, TardisTravelPhase.MATERIALISING
    };

    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    private static TardisDataModel model(TardisTravelPhase phase) {
        TardisDataModel model = new TardisDataModel();
        model.setTravelPhase(phase);
        return model;
    }

    @Test
    void decide_noTardisWhenModelMissing() {
        assertEquals(TardisRestoreLogic.Outcome.NO_TARDIS, TardisRestoreLogic.decide(null, false, false));
    }

    @Test
    void decide_idleShellPresentOrMissing() {
        TardisDataModel model = model(TardisTravelPhase.IDLE);
        assertEquals(TardisRestoreLogic.Outcome.PRESENT, TardisRestoreLogic.decide(model, true, false));
        assertEquals(TardisRestoreLogic.Outcome.RESTORE, TardisRestoreLogic.decide(model, false, false));
    }

    @Test
    void decide_runningTravelIsLeftAlone() {
        for (TardisTravelPhase phase : TRAVEL_PHASES) {
            TardisDataModel model = model(phase);
            assertEquals(TardisRestoreLogic.Outcome.IN_FLIGHT, TardisRestoreLogic.decide(model, false, true));
            assertEquals(TardisRestoreLogic.Outcome.IN_FLIGHT, TardisRestoreLogic.decide(model, true, true));
        }
    }

    @Test
    void decide_travelLeftOverFromRestartIsRecovered() {
        for (TardisTravelPhase phase : TRAVEL_PHASES) {
            TardisDataModel model = model(phase);
            assertEquals(TardisRestoreLogic.Outcome.RESET_STALE, TardisRestoreLogic.decide(model, true, false));
            assertEquals(TardisRestoreLogic.Outcome.RESTORE, TardisRestoreLogic.decide(model, false, false));
        }
    }
}
