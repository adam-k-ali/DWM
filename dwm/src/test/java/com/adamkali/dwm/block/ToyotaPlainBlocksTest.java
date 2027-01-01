package com.adamkali.dwm.block;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.MinecraftTestBootstrap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** The Toyota interior's data-defined blocks: registration, properties and the assets they need. */
class ToyotaPlainBlocksTest {
    private static final Map<String, Block> BLOCKS = Map.of(
            "toyota_wall_panel", DWMBlocks.TOYOTA_WALL_PANEL,
            "toyota_copper_trim", DWMBlocks.TOYOTA_COPPER_TRIM,
            "toyota_floor_plate", DWMBlocks.TOYOTA_FLOOR_PLATE,
            "toyota_floor_plate_stairs", DWMBlocks.TOYOTA_FLOOR_PLATE_STAIRS,
            "toyota_floor_plate_slab", DWMBlocks.TOYOTA_FLOOR_PLATE_SLAB,
            "toyota_floor_grille", DWMBlocks.TOYOTA_FLOOR_GRILLE);

    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    @Test
    void everyBlockIsRegisteredUnderItsId() {
        BLOCKS.forEach((id, block) -> assertSame(
                block, BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, id)), id));
    }

    @Test
    void floorPlateVariantsUseTheRightBlockClasses() {
        assertInstanceOf(StairBlock.class, DWMBlocks.TOYOTA_FLOOR_PLATE_STAIRS);
        assertInstanceOf(SlabBlock.class, DWMBlocks.TOYOTA_FLOOR_PLATE_SLAB);
    }

    @Test
    void onlyTheGrilleGivesOffLight() {
        BLOCKS.forEach((id, block) -> {
            int expected = block == DWMBlocks.TOYOTA_FLOOR_GRILLE ? 7 : 0;
            assertEquals(expected, block.defaultBlockState().getLightEmission(), id);
        });
    }

    @Test
    void everyBlockHasItsItemDefinitionAndTexture() {
        Path assets = Path.of("src/client/resources/assets/dwm");
        for (String id : new String[]{"toyota_wall_panel", "toyota_copper_trim", "toyota_floor_plate", "toyota_floor_grille"}) {
            assertTrue(Files.isRegularFile(assets.resolve("textures/block/" + id + ".png")), "texture " + id);
        }
        for (String id : BLOCKS.keySet()) {
            assertTrue(Files.isRegularFile(assets.resolve("items/" + id + ".json")), "item " + id);
        }
    }
}
