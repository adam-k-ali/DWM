package com.adamkali.dwm.block.entities;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.tardis.logic.RotorColour;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Series7ConsoleBlockEntityTest {
    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    private static Series7ConsoleBlockEntity console() {
        return new Series7ConsoleBlockEntity(BlockPos.ZERO, DWMBlocks.SERIES_7_CONSOLE.defaultBlockState());
    }

    private static Series7ConsoleBlockEntity reload(CompoundTag tag) {
        Series7ConsoleBlockEntity loaded = console();
        loaded.loadCustomOnly(TagValueInput.create(ProblemReporter.DISCARDING, RegistryAccess.EMPTY, tag));
        return loaded;
    }

    @Test
    void newConsoleIsOrangeAndUnlinked() {
        Series7ConsoleBlockEntity console = console();
        assertEquals(RotorColour.ORANGE, console.rotorColour());
        assertNull(console.getTardisId());
    }

    @Test
    void usesItsOwnBlockEntityTypeAndIsAConsoleBlockEntity() {
        assertSame(DWMBlockEntities.SERIES_7_CONSOLE_BLOCK_ENTITY, console().getType());
        assertInstanceOf(AbstractConsoleBlockEntity.class, console());
    }

    @Test
    void rotorColourAndTardisIdSurviveAnNbtRoundTrip() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-0000000000a7");
        for (RotorColour colour : RotorColour.values()) {
            Series7ConsoleBlockEntity console = console();
            console.setTardisId(id);
            console.setSyncedDisplay(console.syncedDisplay().withRotorColour(colour));
            Series7ConsoleBlockEntity loaded = reload(console.saveCustomOnly(RegistryAccess.EMPTY));
            assertEquals(colour, loaded.rotorColour());
            assertEquals(id, loaded.getTardisId());
        }
    }

    @Test
    void colourIsStoredByNameUnderRotorColour() {
        Series7ConsoleBlockEntity console = console();
        console.setSyncedDisplay(console.syncedDisplay().withRotorColour(RotorColour.TURQUOISE));
        assertEquals("turquoise", console.saveCustomOnly(RegistryAccess.EMPTY).getStringOr("rotor_colour", ""));
    }

    @Test
    void missingOrUnknownColourLoadsAsOrange() {
        assertEquals(RotorColour.ORANGE, reload(new CompoundTag()).rotorColour());
        CompoundTag unknown = new CompoundTag();
        unknown.putString("rotor_colour", "magenta");
        assertEquals(RotorColour.ORANGE, reload(unknown).rotorColour());
    }

    @Test
    void updateTagCarriesTheColourToClients() {
        Series7ConsoleBlockEntity console = console();
        console.setSyncedDisplay(console.syncedDisplay().withRotorColour(RotorColour.TURQUOISE));
        assertEquals(RotorColour.TURQUOISE, reload(console.getUpdateTag(RegistryAccess.EMPTY)).rotorColour());
    }

    @Test
    void settingTheDisplayWithoutAWorldIsHarmless() {
        // No level yet (as when a chunk loads): nothing to push the colour to, and no failure.
        Series7ConsoleBlockEntity console = console();
        assertDoesNotThrow(() -> console.setSyncedDisplay(console.syncedDisplay().withRotorColour(RotorColour.TURQUOISE)));
    }

    @Test
    void setRotorColourChangesTheDisplayAndSurvivesARefresh() {
        Series7ConsoleBlockEntity console = console();
        console.setRotorColour(RotorColour.TURQUOISE);
        assertEquals(RotorColour.TURQUOISE, console.rotorColour());
        console.setSyncedDisplay(console.syncedDisplay().refreshedFrom(null,
                com.adamkali.dwm.tardis.logic.ExteriorEnvironmentReadout.Reading.none()));
        assertEquals(RotorColour.TURQUOISE, console.rotorColour());
    }

    @Test
    void columnSitsWhereTheConsoleTubeEnds() {
        // 64 model pixels of tube = 4 blocks, and the column's own origin is its controller block.
        assertEquals(4, Series7ConsoleBlockEntity.COLUMN_OFFSET_Y);
    }
}
