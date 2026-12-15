package com.adamkali.dwm.block;

import com.adamkali.dwm.MinecraftTestBootstrap;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ToyotaRailingBlockTest {
    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    @Test
    void connectsLikeIronBars() {
        assertInstanceOf(IronBarsBlock.class, DWMBlocks.TOYOTA_RAILING);
        BlockState state = DWMBlocks.TOYOTA_RAILING.defaultBlockState();
        assertFalse(state.getValue(IronBarsBlock.NORTH));
        assertFalse(state.getValue(IronBarsBlock.EAST));
        assertFalse(state.getValue(IronBarsBlock.SOUTH));
        assertFalse(state.getValue(IronBarsBlock.WEST));
        assertFalse(state.getValue(IronBarsBlock.WATERLOGGED));
    }

    @Test
    void codecIsTheRailingCodec() {
        assertSame(ToyotaRailingBlock.CODEC, ((ToyotaRailingBlock) DWMBlocks.TOYOTA_RAILING).codec());
    }

    @Test
    void multipartStateDrawsAPostAndFourSides() throws Exception {
        Path assets = Path.of("src/client/resources/assets/dwm");
        String state = Files.readString(assets.resolve("blockstates/toyota_railing.json"));
        assertTrue(state.contains("toyota_railing_post"));
        for (String side : new String[]{"north", "east", "south", "west"}) {
            assertTrue(state.contains("\"" + side + "\""), side);
        }
        assertTrue(Files.isRegularFile(assets.resolve("models/block/toyota_railing_side.json")));
        assertTrue(Files.isRegularFile(assets.resolve("textures/block/toyota_railing.png")));
        assertTrue(Files.isRegularFile(assets.resolve("items/toyota_railing.json")));
    }
}
