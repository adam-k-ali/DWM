package com.adamkali.dwm.block;

import com.adamkali.dwm.MinecraftTestBootstrap;
import net.minecraft.world.level.block.RenderShape;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TimeRotorColumnBlockTest {
    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    @Test
    void controllerIsInvisibleAndGivesOffLight12() {
        var state = DWMBlocks.TIME_ROTOR_COLUMN.defaultBlockState();
        assertEquals(12, state.getLightEmission());
        assertEquals(RenderShape.INVISIBLE, state.getRenderShape());
    }
}
