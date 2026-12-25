package com.adamkali.dwm.gametest.client;

import com.adamkali.dwm.block.DWMBlocks;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * Mondas natural blocks. {@code mondas_ground_*} each show a floor and back wall of one ground block, large
 * enough that a repeating texture would be obvious. {@code mondas_frostwood} shows the wood set, with the
 * family's flat item icons in the hotbar.
 */
@ClientGameTestCategory(GameTestCategory.WORLDGEN)
public class MondasBlocksClientGameTest implements FabricClientGameTest {
    private static final int GROUND_Y = ClientGameTestSupport.PAD_Y - 1;
    private static final int PAD_Y = ClientGameTestSupport.PAD_Y;
    private static final int RENDER_TICKS = 40;
    private static final String[] HOTBAR = {
            "frostwood_door", "frostwood_trapdoor", "frostwood_sign", "frostwood_hanging_sign", "frostwood_boat",
            "frostwood_sapling", "permafrost", "frozen_permafrost", "thermal_moss"
    };

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            TestServerContext server = world.getServer();
            ClientGameTestSupport.stage(server, "spectator");
            ClientGameTestSupport.toggleHud(context);
            for (Block ground : DWMBlocks.MONDAS_GROUND) {
                server.runOnServer(minecraft -> placeGround(minecraft.overworld(), ground));
                server.runCommand("tp @a 0 " + (PAD_Y + 8) + " -4");
                context.waitTicks(5);
                context.getInput().lookAt(new BlockPos(0, PAD_Y, 12));
                context.waitTicks(RENDER_TICKS);
                ClientGameTestSupport.screenshot(context, "mondas_ground_" + idOf(ground));
            }

            server.runOnServer(minecraft -> {
                placeGround(minecraft.overworld(), DWMBlocks.FROZEN_PERMAFROST);
                placeFrostwood(minecraft.overworld());
            });
            server.runCommand("summon dwm:frostwood_boat -5 " + PAD_Y + " 3 {Rotation:[60f,0f]}");
            server.runCommand("gamemode creative @a");
            for (int i = 0; i < HOTBAR.length; i++) {
                server.runCommand("item replace entity @a hotbar." + i + " with dwm:" + HOTBAR[i]);
            }
            server.runCommand("tp @a 0 " + PAD_Y + " -1");
            ClientGameTestSupport.toggleHud(context);
            context.waitTicks(5);
            context.getInput().lookAt(new BlockPos(0, PAD_Y + 1, 6));
            context.waitTicks(RENDER_TICKS);
            ClientGameTestSupport.clearToasts(context);
            context.waitTicks(2);
            ClientGameTestSupport.screenshot(context, "mondas_frostwood");
        }
    }

    private static String idOf(Block block) {
        return block.builtInRegistryHolder().key().identifier().getPath();
    }

    /** 41 x 30 floor with an 8-high wall at the back. */
    private static void placeGround(ServerLevel level, Block ground) {
        for (int x = -20; x <= 20; x++) {
            for (int z = -5; z <= 24; z++) {
                set(level, x, GROUND_Y, z, ground.defaultBlockState());
            }
            for (int y = 0; y < 8; y++) {
                set(level, x, PAD_Y + y, 24, ground.defaultBlockState());
            }
        }
    }

    private static void placeFrostwood(ServerLevel level) {
        Block[] fullBlocks = {
                DWMBlocks.FROSTWOOD_LOG, DWMBlocks.FROSTWOOD_WOOD, DWMBlocks.STRIPPED_FROSTWOOD_LOG,
                DWMBlocks.STRIPPED_FROSTWOOD_WOOD, DWMBlocks.FROSTWOOD_PLANKS
        };
        for (int i = 0; i < fullBlocks.length; i++) {
            BlockState state = fullBlocks[i].defaultBlockState();
            set(level, -6 + i, PAD_Y, 8, state);
            set(level, -6 + i, PAD_Y + 1, 8, state.hasProperty(RotatedPillarBlock.AXIS)
                    ? state.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z) : state);
        }

        set(level, 0, PAD_Y, 7, DWMBlocks.FROSTWOOD_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST));
        set(level, 1, PAD_Y, 7, DWMBlocks.FROSTWOOD_SLAB.defaultBlockState());

        BlockState door = DWMBlocks.FROSTWOOD_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH);
        set(level, 3, PAD_Y, 7, door);
        set(level, 3, PAD_Y + 1, 7, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        set(level, 2, PAD_Y, 7, DWMBlocks.FROSTWOOD_PLANKS.defaultBlockState());
        set(level, 4, PAD_Y, 7, DWMBlocks.FROSTWOOD_PLANKS.defaultBlockState());
        set(level, 4, PAD_Y + 1, 7, DWMBlocks.FROSTWOOD_PLANKS.defaultBlockState());
        set(level, 4, PAD_Y + 1, 6, DWMBlocks.FROSTWOOD_WALL_SIGN.defaultBlockState()
                .setValue(WallSignBlock.FACING, Direction.NORTH));

        // Flag 3 on the fences so they connect to each other and to the gate.
        for (int x = 5; x <= 8; x++) {
            Block block = x == 7 ? DWMBlocks.FROSTWOOD_FENCE_GATE : DWMBlocks.FROSTWOOD_FENCE;
            level.setBlock(new BlockPos(x, PAD_Y, 6), Block.updateFromNeighbourShapes(
                    block.defaultBlockState(), level, new BlockPos(x, PAD_Y, 6)), 3);
        }

        set(level, -3, PAD_Y, 4, DWMBlocks.FROSTWOOD_SAPLING.defaultBlockState());
        set(level, -2, PAD_Y, 4, DWMBlocks.POTTED_FROSTWOOD_SAPLING.defaultBlockState());
        set(level, -1, PAD_Y, 4, DWMBlocks.FROSTWOOD_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, 8));
        set(level, 1, PAD_Y, 4, DWMBlocks.FROSTWOOD_PRESSURE_PLATE.defaultBlockState());
        set(level, 2, PAD_Y, 4, DWMBlocks.FROSTWOOD_TRAPDOOR.defaultBlockState());
        set(level, 3, PAD_Y, 4, DWMBlocks.FROSTWOOD_TRAPDOOR.defaultBlockState()
                .setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.FACING, Direction.NORTH));

        set(level, 0, PAD_Y + 3, 7, DWMBlocks.FROSTWOOD_PLANKS.defaultBlockState());
        set(level, 1, PAD_Y + 3, 7, DWMBlocks.FROSTWOOD_PLANKS.defaultBlockState());
        set(level, 0, PAD_Y + 2, 7, DWMBlocks.FROSTWOOD_HANGING_SIGN.defaultBlockState()
                .setValue(CeilingHangingSignBlock.ROTATION, 8));
        set(level, 1, PAD_Y + 3, 6, DWMBlocks.FROSTWOOD_BUTTON.defaultBlockState());
    }

    private static void set(ServerLevel level, int x, int y, int z, BlockState state) {
        level.setBlock(new BlockPos(x, y, z), state, 2 | 16);
    }
}
