package com.adamkali.dwm.tardis.logic;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.tardis.data.model.TardisChameleonVariant;
import com.adamkali.dwm.tardis.data.model.TardisDataModel;
import com.adamkali.dwm.tardis.data.model.TardisTravelPhase;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleDisplayStateTest {
    @BeforeEach
    void setUp() {
        MinecraftTestBootstrap.ensure();
    }

    @Test
    void from_copiesModelFlagsAndReading() {
        TardisDataModel model = new TardisDataModel();
        model.variant = TardisChameleonVariant.FIRST_DOCTOR_BOX;
        model.stabilisersEnabled = Boolean.FALSE;
        model.cloaked = true;
        model.doorsLocked = true;
        model.lockX = true;
        model.lockY = false;
        model.lockZ = true;

        ExteriorEnvironmentReadout.Reading reading =
                new ExteriorEnvironmentReadout.Reading(false, 0.25F, 0.5F, 0.75F, 1.0F);

        ConsoleDisplayState state = ConsoleDisplayState.from(model, reading);

        assertEquals(TardisChameleonVariant.FIRST_DOCTOR_BOX, state.variant());
        assertFalse(state.stabilisersEnabled());
        assertTrue(state.cloaked());
        assertTrue(state.doorsLocked());
        assertTrue(state.lockX());
        assertFalse(state.lockY());
        assertTrue(state.lockZ());
        assertEquals(reading, state.reading());
        assertEquals(ArtronLogic.CAPACITY, state.artron());
    }

    @Test
    void from_copiesArtronFromModel() {
        TardisDataModel model = new TardisDataModel();
        model.artron = 125;
        ConsoleDisplayState state = ConsoleDisplayState.from(model, ExteriorEnvironmentReadout.Reading.none());
        assertEquals(125, state.artron());
    }

    @Test
    void from_nullModel_usesDefaultsWithReading() {
        ExteriorEnvironmentReadout.Reading reading =
                new ExteriorEnvironmentReadout.Reading(false, 0.1F, 0.2F, 0.3F, 0.4F);
        ConsoleDisplayState state = ConsoleDisplayState.from(null, reading);

        assertEquals(TardisChameleonVariant.TT_CAPSULE, state.variant());
        assertTrue(state.stabilisersEnabled());
        assertFalse(state.cloaked());
        assertEquals(reading, state.reading());
        assertEquals(ArtronLogic.CAPACITY, state.artron());
    }

    @Test
    void withReading_preservesFlags() {
        ConsoleDisplayState base = ConsoleDisplayState.from(null, ExteriorEnvironmentReadout.Reading.none())
                .withReading(new ExteriorEnvironmentReadout.Reading(false, 0.9F, 0.8F, 0.7F, 0.6F));

        assertEquals(0.9F, base.reading().oxygen(), 1e-4);
        assertTrue(base.stabilisersEnabled());
        assertEquals(TardisChameleonVariant.TT_CAPSULE, base.variant());
        assertEquals(ArtronLogic.CAPACITY, base.artron());
    }

    @Test
    void defaults_matchSafeConsoleStartup() {
        ConsoleDisplayState defaults = ConsoleDisplayState.defaults();
        assertEquals(TardisChameleonVariant.TT_CAPSULE, defaults.variant());
        assertTrue(defaults.stabilisersEnabled());
        assertFalse(defaults.cloaked());
        assertTrue(defaults.reading().noSignal());
        assertEquals(ArtronLogic.CAPACITY, defaults.artron());
    }

    @Test
    void rotorColour_defaultsToOrangeEverywhere() {
        assertEquals(RotorColour.ORANGE, ConsoleDisplayState.defaults().rotorColour());
        assertEquals(RotorColour.ORANGE,
                ConsoleDisplayState.from(null, ExteriorEnvironmentReadout.Reading.none()).rotorColour());
        assertEquals(RotorColour.ORANGE,
                ConsoleDisplayState.from(new TardisDataModel(), ExteriorEnvironmentReadout.Reading.none()).rotorColour());
    }

    @Test
    void rotorColour_nullFallsBackToDefault() {
        ConsoleDisplayState state = ConsoleDisplayState.defaults().withRotorColour(null);
        assertEquals(RotorColour.DEFAULT, state.rotorColour());
    }

    @Test
    void withRotorColour_changesOnlyTheColour() {
        ConsoleDisplayState base = ConsoleDisplayState.defaults();
        ConsoleDisplayState turquoise = base.withRotorColour(RotorColour.TURQUOISE);
        assertEquals(RotorColour.TURQUOISE, turquoise.rotorColour());
        assertNotEquals(base, turquoise);
        assertEquals(base, turquoise.withRotorColour(RotorColour.ORANGE));
        assertEquals(turquoise.rotorColour(), turquoise.withReading(ExteriorEnvironmentReadout.Reading.none()).rotorColour());
    }

    @Test
    void rotorColour_survivesNbtUnderRotorColour() {
        ConsoleDisplayState turquoise = ConsoleDisplayState.defaults().withRotorColour(RotorColour.TURQUOISE);
        TagValueOutput output = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
        turquoise.write(output);
        CompoundTag tag = output.buildResult();
        assertEquals("turquoise", tag.getStringOr("rotor_colour", ""));
        ConsoleDisplayState read = ConsoleDisplayState.read(
                TagValueInput.create(ProblemReporter.DISCARDING, RegistryAccess.EMPTY, tag));
        assertEquals(RotorColour.TURQUOISE, read.rotorColour());
    }

    @Test
    void rotorColour_missingFromAnOldSaveReadsAsOrange() {
        ConsoleDisplayState read = ConsoleDisplayState.read(
                TagValueInput.create(ProblemReporter.DISCARDING, RegistryAccess.EMPTY, new CompoundTag()));
        assertEquals(RotorColour.ORANGE, read.rotorColour());
    }

    @Test
    void travelling_followsEveryPhaseButIdle() {
        TardisDataModel model = new TardisDataModel();
        for (TardisTravelPhase phase : TardisTravelPhase.values()) {
            model.setTravelPhase(phase);
            assertEquals(phase != TardisTravelPhase.IDLE,
                    ConsoleDisplayState.from(model, ExteriorEnvironmentReadout.Reading.none()).travelling(), phase.name());
        }
        assertFalse(ConsoleDisplayState.defaults().travelling());
    }

    @Test
    void travelling_isPartOfTheSnapshotAndSurvivesNbt() {
        TardisDataModel model = new TardisDataModel();
        ConsoleDisplayState landed = ConsoleDisplayState.from(model, ExteriorEnvironmentReadout.Reading.none());
        model.setTravelPhase(TardisTravelPhase.IN_FLIGHT);
        ConsoleDisplayState flying = landed.refreshedFrom(model, landed.reading());
        assertNotEquals(landed, flying);
        assertTrue(flying.withRotorColour(RotorColour.TURQUOISE).withReading(landed.reading()).travelling());

        TagValueOutput output = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
        flying.write(output);
        assertTrue(ConsoleDisplayState.read(TagValueInput.create(
                ProblemReporter.DISCARDING, RegistryAccess.EMPTY, output.buildResult())).travelling());
    }

    @Test
    void refreshedFrom_keepsTheRotorColourWhileTakingTheModel() {
        TardisDataModel model = new TardisDataModel();
        model.cloaked = true;
        ConsoleDisplayState turquoise = ConsoleDisplayState.defaults().withRotorColour(RotorColour.TURQUOISE);

        ConsoleDisplayState refreshed = turquoise.refreshedFrom(model, ExteriorEnvironmentReadout.Reading.none());

        assertTrue(refreshed.cloaked(), "the model is taken");
        assertEquals(RotorColour.TURQUOISE, refreshed.rotorColour(), "the colour is kept");
        assertEquals(RotorColour.TURQUOISE,
                turquoise.refreshedFrom(null, ExteriorEnvironmentReadout.Reading.none()).rotorColour());
    }
}
