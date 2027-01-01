package com.adamkali.dwm.block.entities;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.tardis.logic.RotorColour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TimeRotorColumnBlockEntityTest {
    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    private static TimeRotorColumnBlockEntity column() {
        return new TimeRotorColumnBlockEntity(BlockPos.ZERO, DWMBlocks.TIME_ROTOR_COLUMN.defaultBlockState());
    }

    private static TimeRotorColumnBlockEntity reload(CompoundTag tag) {
        TimeRotorColumnBlockEntity loaded = column();
        loaded.loadCustomOnly(TagValueInput.create(ProblemReporter.DISCARDING, RegistryAccess.EMPTY, tag));
        return loaded;
    }

    @Test
    void newColumnIsOrange() {
        assertEquals(RotorColour.ORANGE, column().colour());
    }

    @Test
    void colourSurvivesAnNbtRoundTrip() {
        for (RotorColour colour : RotorColour.values()) {
            TimeRotorColumnBlockEntity column = column();
            column.setColour(colour);
            assertEquals(colour, reload(column.saveCustomOnly(RegistryAccess.EMPTY)).colour());
        }
    }

    @Test
    void colourIsStoredByNameUnderRotorColour() {
        TimeRotorColumnBlockEntity column = column();
        column.setColour(RotorColour.TURQUOISE);
        assertEquals("turquoise", column.saveCustomOnly(RegistryAccess.EMPTY).getStringOr("rotor_colour", ""));
    }

    @Test
    void missingOrUnknownColourLoadsAsOrange() {
        assertEquals(RotorColour.ORANGE, reload(new CompoundTag()).colour());
        CompoundTag unknown = new CompoundTag();
        unknown.putString("rotor_colour", "magenta");
        assertEquals(RotorColour.ORANGE, reload(unknown).colour());
    }

    @Test
    void updateTagCarriesTheColourToClients() {
        TimeRotorColumnBlockEntity column = column();
        column.setColour(RotorColour.TURQUOISE);
        assertEquals(RotorColour.TURQUOISE, reload(column.getUpdateTag(RegistryAccess.EMPTY)).colour());
    }

    @Test
    void blockCreatesItsBlockEntity() {
        assertInstanceOf(TimeRotorColumnBlockEntity.class,
                DWMBlockEntities.TIME_ROTOR_COLUMN_BLOCK_ENTITY.create(BlockPos.ZERO, DWMBlocks.TIME_ROTOR_COLUMN.defaultBlockState()));
    }
}
