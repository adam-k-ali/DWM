package com.adamkali.dwm.gametest;

import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.ToyotaHallFrameBlock;
import com.adamkali.dwm.block.ToyotaHallFrameBlock.Part;
import com.adamkali.dwm.block.ToyotaHallPipeWallBlock;
import com.adamkali.dwm.block.ToyotaHallWallBlock;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Building the Toyota hallway by hand: walls and frames pick the right piece as they are placed. */
public class ToyotaHallGameTests {
    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void toyotaHall_WallsStackIntoRowsAndEmptyHandCycles(GameTestHelper context) {
        Player player = playerFacingNorth(context);
        Block[] walls = {DWMBlocks.TOYOTA_HALL_WALL, DWMBlocks.TOYOTA_HALL_WALL_LAMP, DWMBlocks.TOYOTA_HALL_WALL_PIPES, DWMBlocks.TOYOTA_HALL_WALL};
        for (int row = 0; row < walls.length; row++) {
            BlockState placed = place(context, player, walls[row], new BlockPos(1, 1 + row, 1));
            context.assertTrue(placed.getValue(ToyotaHallWallBlock.ROW) == row, "Wall " + row + " placed as " + placed);
        }

        BlockPos foot = context.absolutePos(new BlockPos(1, 1, 1));
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(foot), Direction.SOUTH, foot, false);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(DWMBlocks.TOYOTA_HALL_WALL));
        context.getLevel().getBlockState(foot).useWithoutItem(context.getLevel(), player, hit);
        context.assertTrue(context.getLevel().getBlockState(foot).getValue(ToyotaHallWallBlock.ROW) == 0, "A held block must not cycle the wall");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        context.getLevel().getBlockState(foot).useWithoutItem(context.getLevel(), player, hit);
        context.assertTrue(context.getLevel().getBlockState(foot).getValue(ToyotaHallWallBlock.ROW) == 1, "An empty hand should cycle the wall");
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void toyotaHall_FramePlacedByHandGoesRoundTheOpening(GameTestHelper context) {
        Player player = playerFacingNorth(context);
        // Facing north, left is west (low x).
        for (int row = 0; row < 4; row++) {
            assertPart(context, place(context, player, DWMBlocks.TOYOTA_HALL_DOOR_FRAME, new BlockPos(1, 1 + row, 1)), Part.values()[row]);
        }
        for (int row = 0; row < 4; row++) {
            assertPart(context, place(context, player, DWMBlocks.TOYOTA_HALL_DOOR_FRAME, new BlockPos(6, 1 + row, 1)), Part.values()[4 + row]);
        }
        for (int i = 0; i < 4; i++) {
            assertPart(context, place(context, player, DWMBlocks.TOYOTA_HALL_DOOR_FRAME, new BlockPos(2 + i, 5, 1)), Part.values()[8 + i]);
        }
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void toyotaHall_PipesReachAFrameAndLetGoWhenItIsRemoved(GameTestHelper context) {
        Player player = playerFacingNorth(context);
        BlockPos pipes = new BlockPos(1, 1, 1);
        BlockPos beside = new BlockPos(2, 1, 1);
        place(context, player, DWMBlocks.TOYOTA_HALL_WALL_PIPES, pipes);
        context.setBlock(beside, DWMBlocks.TOYOTA_HALL_RIB.defaultBlockState().setValue(ToyotaHallFrameBlock.FACING, Direction.EAST));
        context.assertTrue(context.getBlockState(pipes).getValue(ToyotaHallPipeWallBlock.RIGHT), "Pipes should reach the frame on their right");
        context.setBlock(beside, Blocks.AIR);
        context.assertFalse(context.getBlockState(pipes).getValue(ToyotaHallPipeWallBlock.RIGHT), "Pipes should stop once the frame is gone");
        context.succeed();
    }

    private static Player playerFacingNorth(GameTestHelper context) {
        Player player = context.makeMockPlayer(GameType.CREATIVE);
        player.setYRot(180);
        return player;
    }

    private static void assertPart(GameTestHelper context, BlockState state, Part part) {
        context.assertTrue(state.getValue(ToyotaHallFrameBlock.PART) == part, "Expected " + part + ", placed " + state);
    }

    private static BlockState place(GameTestHelper context, Player player, Block block, BlockPos rel) {
        BlockPos pos = context.absolutePos(rel);
        ItemStack stack = new ItemStack(block);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        ((BlockItem) stack.getItem()).place(new BlockPlaceContext(player, InteractionHand.MAIN_HAND, stack, hit));
        BlockState placed = context.getLevel().getBlockState(pos);
        context.assertTrue(placed.is(block), block + " was not placed at " + rel + ": " + placed);
        return placed;
    }
}
