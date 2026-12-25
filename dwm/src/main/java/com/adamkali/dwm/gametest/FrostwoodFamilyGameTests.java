package com.adamkali.dwm.gametest;

import com.adamkali.dwm.block.DWMBlocks;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.List;

/** Frostwood behaviour that the generated-data checks in {@code MondasNaturalBlocksTest} cannot prove. */
public class FrostwoodFamilyGameTests {
    /** Breaking the upper half also removes the lower half, so only one of the two may drop the door. */
    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void twoBlockDoorsDropOnce(GameTestHelper context) {
        int x = 1;
        for (Block door : List.of(DWMBlocks.FROSTWOOD_DOOR, DWMBlocks.ASH_DOOR, DWMBlocks.DARK_ASH_DOOR)) {
            for (DoubleBlockHalf broken : DoubleBlockHalf.values()) {
                BlockPos lower = new BlockPos(x, 2, 2);
                context.setBlock(lower.below(), Blocks.STONE);
                BlockState state = door.defaultBlockState();
                context.setBlock(lower, state);
                context.setBlock(lower.above(), state.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));

                BlockPos target = broken == DoubleBlockHalf.LOWER ? lower : lower.above();
                context.getLevel().destroyBlock(context.absolutePos(target), true);

                context.assertBlockPresent(Blocks.AIR, lower);
                context.assertBlockPresent(Blocks.AIR, lower.above());
            }
            context.assertItemEntityCountIs(door.asItem(), new BlockPos(x, 2, 2), 4.0, 2);
            x += 2;
        }
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void saplingCanBePlantedOnMondasGround(GameTestHelper context) {
        BlockPos ground = new BlockPos(2, 1, 2);
        for (Block block : DWMBlocks.MONDAS_GROUND) {
            context.setBlock(ground, block);
            if (!DWMBlocks.FROSTWOOD_SAPLING.defaultBlockState()
                    .canSurvive(context.getLevel(), context.absolutePos(ground.above()))) {
                throw new AssertionError("Frostwood sapling should survive on " + block);
            }
        }
        context.succeed();
    }
}
