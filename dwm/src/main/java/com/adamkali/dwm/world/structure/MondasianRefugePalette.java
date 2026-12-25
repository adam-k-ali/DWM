package com.adamkali.dwm.world.structure;

import com.adamkali.dwm.block.DWMBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.function.Predicate;

/** Block palette of the Mondasian refuge: regular bricks, Frostwood and what grows in the caverns. */
final class MondasianRefugePalette {
    static final BlockState AIR = Blocks.AIR.defaultBlockState();
    static final BlockState BRICKS = Blocks.BRICKS.defaultBlockState();
    static final BlockState BRICK_SLAB = Blocks.BRICK_SLAB.defaultBlockState();
    static final BlockState GLASS = Blocks.GLASS.defaultBlockState();
    static final BlockState GRAVEL = Blocks.GRAVEL.defaultBlockState();
    static final BlockState WATER = Blocks.WATER.defaultBlockState();
    static final BlockState LANTERN = Blocks.LANTERN.defaultBlockState();
    static final BlockState HANGING_LANTERN = LANTERN.setValue(LanternBlock.HANGING, true);
    static final BlockState PLANKS = DWMBlocks.FROSTWOOD_PLANKS.defaultBlockState();
    static final BlockState POST = DWMBlocks.FROSTWOOD_LOG.defaultBlockState();
    static final BlockState FENCE = DWMBlocks.FROSTWOOD_FENCE.defaultBlockState();
    static final BlockState MOSS = DWMBlocks.THERMAL_MOSS.defaultBlockState();
    static final BlockState SOIL = DWMBlocks.PERMAFROST.defaultBlockState();
    static final BlockState VENTCAP = DWMBlocks.VENTCAP.defaultBlockState();
    static final CropBlock CROP = (CropBlock) DWMBlocks.HEATROOT;

    private MondasianRefugePalette() {
    }

    /** What the ground is made of at height {@code y}. */
    static BlockState rock(int y) {
        return (y < 0 ? Blocks.DEEPSLATE : Blocks.STONE).defaultBlockState();
    }

    /** {@code ascending} is the side the raised step is on. */
    static BlockState brickStairs(Direction ascending) {
        return Blocks.BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, ascending);
    }

    static BlockState door(Direction inward, DoubleBlockHalf half) {
        return DWMBlocks.FROSTWOOD_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, inward)
                .setValue(DoorBlock.HALF, half);
    }

    static BlockState ladder(Direction awayFromWall) {
        return Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, awayFromWall);
    }

    static BlockState bed(Direction headDirection, BedPart part) {
        return Blocks.BED.orange().defaultBlockState()
                .setValue(BedBlock.FACING, headDirection)
                .setValue(BedBlock.PART, part);
    }

    /** World generation doesn't join modded fences by itself, so the connections are set here. */
    static BlockState fence(Predicate<Direction> connected) {
        BlockState state = FENCE;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(side), connected.test(side));
        }
        return state;
    }
}
