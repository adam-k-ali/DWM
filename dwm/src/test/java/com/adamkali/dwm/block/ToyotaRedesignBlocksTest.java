package com.adamkali.dwm.block;

import com.adamkali.dwm.MinecraftTestBootstrap;
import net.minecraft.world.level.block.Block;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** The Series 7 redesign blocks: hex and pale panels, lights, arch ribs, door frame, desk and bench. */
class ToyotaRedesignBlocksTest {
    private static final Path CLIENT = Path.of("src/client/resources/assets/dwm");
    private static final List<String> FACING_DECOR = List.of("toyota_pale_roundel", "toyota_light_row", "toyota_arch_rib",
            "toyota_arch_rib_top", "toyota_door_frame", "toyota_desk", "toyota_bench");
    private static final List<String> PLAIN = List.of("toyota_hex_panel", "toyota_hex_panel_lit", "toyota_pale_panel",
            "toyota_dais_rim", "toyota_ceiling_ring");

    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    @Test
    void lightLevelsMatchTheDesign() {
        assertEquals(10, DWMBlocks.TOYOTA_HEX_PANEL_LIT.defaultBlockState().getLightEmission());
        assertEquals(12, DWMBlocks.TOYOTA_DAIS_RIM.defaultBlockState().getLightEmission());
        assertEquals(8, DWMBlocks.TOYOTA_PALE_ROUNDEL.defaultBlockState().getLightEmission());
        assertEquals(12, DWMBlocks.TOYOTA_LIGHT_ROW.defaultBlockState().getLightEmission());
        assertEquals(0, DWMBlocks.TOYOTA_HEX_PANEL.defaultBlockState().getLightEmission());
    }

    @Test
    void benchIsSittable() {
        assertInstanceOf(TardisChairBlock.class, DWMBlocks.TOYOTA_BENCH);
        assertEquals(0.5, ((TardisChairBlock) DWMBlocks.TOYOTA_BENCH).seatHeight(), 1e-9);
    }

    @Test
    void shapesAreMirroredModelBoxes() {
        // Arch rib model box z 12..16 becomes z 0..4 for facing=north.
        var bounds = ToyotaDecorShapes.ARCH_RIB.bounds();
        assertEquals(0.0, bounds.minZ, 1e-9);
        assertEquals(0.25, bounds.maxZ, 1e-9);
        assertEquals(1.0, bounds.maxY, 1e-9);
    }

    @Test
    void everyBlockHasItsTexture() {
        for (String id : PLAIN) {
            assertTrue(Files.isRegularFile(CLIENT.resolve("textures/block/" + id + ".png")), id);
        }
        for (String id : FACING_DECOR) {
            assertTrue(Files.isRegularFile(CLIENT.resolve("textures/block/" + id + ".png")) || id.startsWith("toyota_arch_rib_top"),
                    id);
        }
    }

    @Test
    void everyFacingDecorBlockHasStateModelAndItem() {
        for (String id : FACING_DECOR) {
            assertTrue(Files.isRegularFile(CLIENT.resolve("blockstates/" + id + ".json")), id + " blockstate");
            assertTrue(Files.isRegularFile(CLIENT.resolve("models/block/" + id + ".json")), id + " model");
            assertTrue(Files.isRegularFile(CLIENT.resolve("items/" + id + ".json")), id + " item");
        }
    }

    @Test
    void registered() {
        for (Block block : List.of(DWMBlocks.TOYOTA_HEX_PANEL, DWMBlocks.TOYOTA_PALE_PANEL, DWMBlocks.TOYOTA_CEILING_RING,
                DWMBlocks.TOYOTA_ARCH_RIB, DWMBlocks.TOYOTA_ARCH_RIB_TOP, DWMBlocks.TOYOTA_DOOR_FRAME, DWMBlocks.TOYOTA_DESK)) {
            assertNotNull(block);
        }
    }
}
