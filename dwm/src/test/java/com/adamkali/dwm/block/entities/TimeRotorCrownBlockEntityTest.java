package com.adamkali.dwm.block.entities;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.tardis.logic.CrownSpin;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TimeRotorCrownBlockEntityTest {
    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    private static TimeRotorCrownBlockEntity load(CompoundTag tag) {
        TimeRotorCrownBlockEntity crown =
                new TimeRotorCrownBlockEntity(BlockPos.ZERO, DWMBlocks.TIME_ROTOR_CROWN.defaultBlockState());
        crown.loadCustomOnly(TagValueInput.create(ProblemReporter.DISCARDING, RegistryAccess.EMPTY, tag));
        return crown;
    }

    @Test
    void crownsSavedBeforeTheSpinExistedAreAtRest() {
        assertEquals(CrownSpin.AT_REST, load(new CompoundTag()).spin());
    }

    @Test
    void spinSurvivesSavingAndReachesClients() {
        CompoundTag tag = new CompoundTag();
        tag.putDouble("spin_degrees", 90.0);
        tag.putDouble("spin_from", 0.5);
        tag.putDouble("spin_to", CrownSpin.SPEED);
        tag.putLong("spin_start", 1234L);
        TimeRotorCrownBlockEntity crown = load(tag);
        assertEquals(new CrownSpin(90.0, 0.5, CrownSpin.SPEED, 1234L), crown.spin());
        assertEquals(crown.spin(), load(crown.saveCustomOnly(RegistryAccess.EMPTY)).spin());
        assertEquals(crown.spin(), load(crown.getUpdateTag(RegistryAccess.EMPTY)).spin());
    }
}
