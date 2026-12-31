package com.adamkali.dwm.block;

import com.adamkali.dwm.MinecraftTestBootstrap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SteelBlocksFamilyTest {
    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    @Test
    void familyHasTheAgreedIds() {
        assertEquals(
                List.of("steel_plating", "steel_plating_stairs", "steel_plating_slab", "steel_plating_wall",
                        "steel_control_panel", "steel_grating", "steel_pillar", "steel_lamp", "steel_door"),
                DWMBlocks.STEEL_BUILDING_BLOCKS.stream().map(b -> BuiltInRegistries.BLOCK.getKey(b).getPath()).toList()
        );
        assertEquals("dwm:conversion_chamber", BuiltInRegistries.BLOCK.getKey(DWMBlocks.CONVERSION_CHAMBER).toString());
    }

    @Test
    void everySteelBlockIsAsToughAsIron() {
        for (Block block : DWMBlocks.STEEL_BUILDING_BLOCKS) {
            assertEquals(5.0F, block.defaultDestroyTime(), block + " hardness");
            assertEquals(SoundType.IRON, block.defaultBlockState().getSoundType(), block + " sound");
            assertEquals(block != DWMBlocks.STEEL_DOOR, block.defaultBlockState().requiresCorrectToolForDrops(), block + " tool");
        }
        assertEquals(5.0F, DWMBlocks.CONVERSION_CHAMBER.defaultDestroyTime());
    }

    @Test
    void onlyTheLampAndTheTopOfTheChamberGiveLight() {
        for (Block block : DWMBlocks.STEEL_BUILDING_BLOCKS) {
            assertEquals(block == DWMBlocks.STEEL_LAMP ? 14 : 0, block.defaultBlockState().getLightEmission(), block + " light");
        }
        BlockState lower = DWMBlocks.CONVERSION_CHAMBER.defaultBlockState();
        assertEquals(0, lower.getLightEmission());
        assertEquals(ConversionChamberBlock.LIGHT_LEVEL,
                lower.setValue(ConversionChamberBlock.HALF, DoubleBlockHalf.UPPER).getLightEmission());
    }

    @Test
    void shapesAndTypes() {
        assertInstanceOf(RotatedPillarBlock.class, DWMBlocks.STEEL_PILLAR);
        assertInstanceOf(RotatedPillarBlock.class, DWMBlocks.STEEL_LAMP);
        assertEquals(BlockSetType.IRON, assertInstanceOf(DoorBlock.class, DWMBlocks.STEEL_DOOR).type());
        assertFalse(DWMBlocks.STEEL_GRATING.defaultBlockState().canOcclude());
        assertTrue(DWMBlocks.STEEL_PLATING.defaultBlockState().canOcclude());
    }

    @Test
    void chamberCabinetIsSetBackFromItsFront() {
        BlockState north = DWMBlocks.CONVERSION_CHAMBER.defaultBlockState();
        BlockPos pos = BlockPos.ZERO;
        // Slice above the floor plate: the front two pixels are open on the side the chamber faces.
        assertEquals(2 / 16.0, north.getShape(null, pos).toAabbs().stream()
                .filter(box -> box.maxY > 0.5).mapToDouble(box -> box.minZ).min().orElseThrow(), 1e-9);
        assertEquals(14 / 16.0, north.setValue(ConversionChamberBlock.FACING, Direction.SOUTH).getShape(null, pos).toAabbs().stream()
                .filter(box -> box.maxY > 0.5).mapToDouble(box -> box.maxZ).max().orElseThrow(), 1e-9);
    }
}
