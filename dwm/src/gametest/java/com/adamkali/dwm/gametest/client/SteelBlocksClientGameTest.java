package com.adamkali.dwm.gametest.client;

import com.adamkali.dwm.block.ConversionChamberBlock;
import com.adamkali.dwm.block.DWMBlocks;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * Steel building set: {@code steel_blocks} (noon) and {@code steel_blocks_night} show a plated wall with a closed and
 * an open door, two conversion chambers and a row of loose shapes; {@code steel_conversion_chamber} is a chamber close up and
 * {@code steel_items} shows the item models.
 */
@ClientGameTestCategory(GameTestCategory.ITEMS_UI)
public class SteelBlocksClientGameTest implements FabricClientGameTest {
    private static final int Y = ClientGameTestSupport.PAD_Y;
    private static final int WALL_Z = 7;
    private static final int RENDER_TICKS = 40;
    private static final String[] HOTBAR = {
            "steel_plating_wall", "steel_control_panel", "steel_grating", "steel_pillar", "steel_lamp",
            "steel_door", "conversion_chamber", "steel_scrap", "cyber_component"
    };

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            ClientGameTestSupport.stage(world.getServer(), "creative");
            world.getServer().runOnServer(server -> build(server.overworld()));
            for (int slot = 0; slot < HOTBAR.length; slot++) {
                world.getServer().runCommand("item replace entity @p hotbar." + slot + " with dwm:" + HOTBAR[slot]);
            }
            world.getServer().runCommand("tp @a 0.5 " + Y + " 0.5");
            context.waitTicks(5);
            context.getInput().lookAt(new BlockPos(0, Y + 1, WALL_Z));
            context.waitTicks(RENDER_TICKS);
            ClientGameTestSupport.clearToasts(context);
            ClientGameTestSupport.screenshot(context, "steel_items");

            ClientGameTestSupport.toggleHud(context);
            context.waitTicks(5);
            ClientGameTestSupport.screenshot(context, "steel_blocks");
            world.getServer().runCommand("time set midnight");
            context.waitTicks(RENDER_TICKS);
            ClientGameTestSupport.screenshot(context, "steel_blocks_night");

            // Close up on one chamber, still at night so its lamp shows.
            world.getServer().runCommand("tp @a -3 " + Y + " 2.5");
            context.waitTicks(5);
            context.getInput().lookAt(new BlockPos(-4, Y + 1, WALL_Z - 1));
            context.waitTicks(RENDER_TICKS);
            ClientGameTestSupport.screenshot(context, "steel_conversion_chamber");
            ClientGameTestSupport.toggleHud(context);
        }
    }

    private static void build(ServerLevel level) {
        for (int x = -5; x <= 5; x++) {
            for (int y = 0; y <= 3; y++) {
                boolean opening = y < 2 && (x == -1 || x == 1);
                if (!opening) {
                    Block block = Math.abs(x) == 5 || x == 0 ? DWMBlocks.STEEL_PILLAR
                            : y == 1 && Math.abs(x) == 2 ? DWMBlocks.STEEL_CONTROL_PANEL
                            : y == 2 && Math.abs(x) == 3 ? DWMBlocks.STEEL_LAMP
                            : DWMBlocks.STEEL_PLATING;
                    set(level, x, y, WALL_Z, block.defaultBlockState());
                }
            }
            for (int z = 4; z < WALL_Z; z++) {
                level.setBlock(new BlockPos(x, Y - 1, z), DWMBlocks.STEEL_GRATING.defaultBlockState(), 2);
                level.setBlock(new BlockPos(x, Y - 2, z), DWMBlocks.STEEL_PLATING.defaultBlockState(), 2);
            }
        }
        set(level, -4, 2, WALL_Z, DWMBlocks.STEEL_LAMP.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
        door(level, 1, false);
        door(level, -1, true);
        chamber(level, 4);
        chamber(level, -4);
        // The -Z faces look at the camera.
        set(level, 2, 0, 5, DWMBlocks.STEEL_PLATING_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH));
        set(level, 1, 0, 5, DWMBlocks.STEEL_PLATING_SLAB.defaultBlockState());
        for (int x = -2; x <= -1; x++) {
            level.setBlock(new BlockPos(x, Y, 5), DWMBlocks.STEEL_PLATING_WALL.defaultBlockState(), 3);
        }
    }

    private static void door(ServerLevel level, int x, boolean open) {
        BlockState state = DWMBlocks.STEEL_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, Direction.SOUTH)
                .setValue(DoorBlock.HINGE, DoorHingeSide.LEFT)
                .setValue(DoorBlock.OPEN, open);
        set(level, x, 0, WALL_Z, state);
        set(level, x, 1, WALL_Z, state.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
    }

    private static void chamber(ServerLevel level, int x) {
        BlockState state = DWMBlocks.CONVERSION_CHAMBER.defaultBlockState().setValue(ConversionChamberBlock.FACING, Direction.NORTH);
        set(level, x, 0, WALL_Z - 1, state);
        set(level, x, 1, WALL_Z - 1, state.setValue(ConversionChamberBlock.HALF, DoubleBlockHalf.UPPER));
    }

    /** No neighbour updates, so half-built doors and chambers survive until their other half is placed. */
    private static void set(ServerLevel level, int x, int y, int z, BlockState state) {
        level.setBlock(new BlockPos(x, Y + y, z), state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }
}
