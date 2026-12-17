package com.adamkali.dwm.block;

import com.adamkali.dwm.MinecraftTestBootstrap;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** The Toyota decor blocks: circuit panels (facing + trace rotation), roundel, ring light and LED strip. */
class ToyotaDecorBlocksTest {
    private static final List<Block> PANELS = List.of(
            DWMBlocks.TOYOTA_CIRCUIT_PANEL_STRAIGHT, DWMBlocks.TOYOTA_CIRCUIT_PANEL_CORNER,
            DWMBlocks.TOYOTA_CIRCUIT_PANEL_TEE, DWMBlocks.TOYOTA_CIRCUIT_PANEL_END);
    private static final List<String> IDS = List.of(
            "toyota_circuit_panel_straight", "toyota_circuit_panel_corner", "toyota_circuit_panel_tee",
            "toyota_circuit_panel_end", "toyota_roundel", "toyota_ring_light", "toyota_led_strip");

    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    @Test
    void circuitPanelsStartAtRotationZeroFacingNorth() {
        for (Block panel : PANELS) {
            BlockState state = panel.defaultBlockState();
            assertEquals(0, state.getValue(ToyotaCircuitPanelBlock.ROTATION));
            assertEquals(Direction.NORTH, state.getValue(HorizontalDirectionalBlock.FACING));
        }
    }

    @Test
    void rotationCyclesThroughFourQuarterTurns() {
        assertEquals(1, ToyotaCircuitPanelBlock.nextRotation(0));
        assertEquals(3, ToyotaCircuitPanelBlock.nextRotation(2));
        assertEquals(0, ToyotaCircuitPanelBlock.nextRotation(3));
    }

    @Test
    void lightLevelsMatchTheDesign() {
        assertEquals(10, DWMBlocks.TOYOTA_RING_LIGHT.defaultBlockState().getLightEmission());
        assertEquals(6, DWMBlocks.TOYOTA_LED_STRIP.defaultBlockState().getLightEmission());
        assertEquals(0, DWMBlocks.TOYOTA_ROUNDEL.defaultBlockState().getLightEmission());
        assertEquals(0, DWMBlocks.TOYOTA_CIRCUIT_PANEL_TEE.defaultBlockState().getLightEmission());
    }

    @Test
    void everyBlockIsAFullCube() {
        for (Block block : List.of(DWMBlocks.TOYOTA_ROUNDEL, DWMBlocks.TOYOTA_RING_LIGHT, DWMBlocks.TOYOTA_LED_STRIP,
                DWMBlocks.TOYOTA_CIRCUIT_PANEL_END)) {
            BlockState state = block.defaultBlockState();
            assertEquals(Shapes.block().bounds(), state.getShape(null, null).bounds());
        }
    }

    @Test
    void everyBlockHasStatesModelsAndTextures() {
        Path assets = Path.of("src/client/resources/assets/dwm");
        for (String id : IDS) {
            assertTrue(Files.isRegularFile(assets.resolve("blockstates/" + id + ".json")), "blockstate " + id);
            assertTrue(Files.isRegularFile(assets.resolve("items/" + id + ".json")), "item " + id);
            assertTrue(Files.isRegularFile(assets.resolve("textures/block/" + id + ".png")), "texture " + id);
        }
        for (String id : IDS.subList(0, 4)) {
            for (int rotation = 0; rotation < 4; rotation++) {
                assertTrue(Files.isRegularFile(assets.resolve("models/block/" + id + "_" + rotation + ".json")), id + "_" + rotation);
            }
        }
    }
}
