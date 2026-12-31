package com.adamkali.dwm.gametest.client;

import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.ToyotaHallFrameBlock;
import com.adamkali.dwm.block.ToyotaHallWallBlock;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Two hallways from the Toyota hall blocks, one along z and one along x so both rotations show: a lamp bay, a pipe bay
 * and a sealed end each. Screenshots: {@code toyota_hall_*}.
 */
@ClientGameTestCategory(GameTestCategory.ITEMS_UI)
public class ToyotaHallClientGameTest implements FabricClientGameTest {
    private static final int LENGTH = 16;
    private static final BlockPos ALONG_SOUTH = new BlockPos(-4, ClientGameTestSupport.PAD_Y, 2);
    private static final BlockPos ALONG_EAST = new BlockPos(20, ClientGameTestSupport.PAD_Y, 10);

    private record Shot(String name, double x, double y, double z, float yaw, float pitch) {
    }

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            var server = world.getServer();
            ClientGameTestSupport.stage(server, "spectator");
            server.runOnServer(s -> {
                buildHall(s.overworld(), ALONG_SOUTH, Direction.SOUTH);
                buildHall(s.overworld(), ALONG_EAST, Direction.EAST);
            });
            context.waitTicks(60);
            ClientGameTestSupport.toggleHud(context);
            Shot[] shots = {
                    new Shot("toyota_hall_south", 0, 101, 2.6, 0, 0),
                    new Shot("toyota_hall_south_from_outside", 0, 101.5, -2.5, 0, 0),
                    new Shot("toyota_hall_south_angled", 1.2, 101, 3.2, 25, -5),
                    new Shot("toyota_hall_frame_corner", 1, 101.2, 6.6, 20, -30),
                    new Shot("toyota_hall_frame_close", 0.8, 101, 7.6, 50, 0),
                    new Shot("toyota_hall_pipes", 1.2, 101.6, 11.5, 60, 5),
                    new Shot("toyota_hall_sealed", 0, 101, 13, 0, 0),
                    new Shot("toyota_hall_back_to_open", 0, 101, 17, 180, 0),
                    new Shot("toyota_hall_east", 20.6, 101, 7, -90, 0),
                    new Shot("toyota_hall_east_sealed", 31, 101, 7, -90, 0),
                    new Shot("toyota_hall_east_angled", 21.2, 101, 7.2, -115, -5),
            };
            for (Shot shot : shots) {
                server.runCommand(String.format("tp @a %s %s %s %s %s", shot.x(), shot.y(), shot.z(), shot.yaw(), shot.pitch()));
                context.waitTicks(20);
                ClientGameTestSupport.screenshot(context, shot.name());
            }
            ClientGameTestSupport.toggleHud(context);

            // The item models, in the hotbar.
            server.runCommand("gamemode creative @a");
            server.runCommand("tp @a 0 101 -4 180 0");
            server.runOnServer(s -> {
                var inventory = s.getPlayerList().getPlayers().getFirst().getInventory();
                List<Block> blocks = List.of(DWMBlocks.TOYOTA_HALL_DOOR_FRAME, DWMBlocks.TOYOTA_HALL_RIB, DWMBlocks.TOYOTA_HALL_WALL,
                        DWMBlocks.TOYOTA_HALL_WALL_LAMP, DWMBlocks.TOYOTA_HALL_WALL_PIPES, DWMBlocks.TOYOTA_HALL_BULKHEAD,
                        DWMBlocks.TOYOTA_HALL_CEILING, DWMBlocks.TOYOTA_FLOOR_PLATE, DWMBlocks.TOYOTA_HALL_CORNER);
                for (int slot = 0; slot < blocks.size(); slot++) {
                    inventory.setItem(slot, new ItemStack(blocks.get(slot)));
                }
            });
            context.waitTicks(40);
            ClientGameTestSupport.clearToasts(context);
            ClientGameTestSupport.screenshot(context, "toyota_hall_items");
        }
    }

    /** A hallway of two 8-block cells running {@code along} from {@code origin}, its left edge's first floor block. */
    private static void buildHall(ServerLevel level, BlockPos origin, Direction along) {
        // Seen looking along the hallway, columns count from the right for the origin given.
        Direction across = along.getAxis() == Direction.Axis.Z ? Direction.EAST : Direction.NORTH;
        boolean columnsRunLeft = across == along.getCounterClockWise();
        for (int step = 0; step < LENGTH; step++) {
            int inCell = step % 8;
            boolean hugsStart = inCell == 0 || inCell == 4;
            Direction frameFacing = hugsStart ? along.getOpposite() : along;
            Block frame = inCell == 0 || inCell == 7 ? DWMBlocks.TOYOTA_HALL_DOOR_FRAME
                    : inCell == 3 || inCell == 4 ? DWMBlocks.TOYOTA_HALL_RIB : null;
            Block wall = step < 8 ? DWMBlocks.TOYOTA_HALL_WALL_LAMP
                    : inCell < 4 ? DWMBlocks.TOYOTA_HALL_WALL_PIPES : DWMBlocks.TOYOTA_HALL_WALL;
            for (int column = 1; column <= 6; column++) {
                BlockPos floor = origin.relative(along, step).relative(across, column).below();
                level.setBlock(floor, DWMBlocks.TOYOTA_FLOOR_PLATE.defaultBlockState(), 2);
                boolean edge = column == 1 || column == 6;
                // Column 1 is on the viewer's right when columns run left; a frame facing back swaps the sides again.
                boolean onLeft = (column == 1) != columnsRunLeft != hugsStart;
                for (int row = 0; row < 4 && edge; row++) {
                    BlockState state = frame != null
                            ? frame.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frameFacing)
                                    .setValue(ToyotaHallFrameBlock.PART, ToyotaHallFrameBlock.Part.values()[(onLeft ? 0 : 4) + row])
                            : wall.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, column == 1 ? across.getOpposite() : across)
                                    .setValue(ToyotaHallWallBlock.ROW, row);
                    // Neighbour shapes too, as placing by hand or from a template does: pipes reach for the frame beside them.
                    level.setBlock(floor.above(row + 1), Block.updateFromNeighbourShapes(state, level, floor.above(row + 1)), Block.UPDATE_ALL);
                }
                BlockState top = DWMBlocks.TOYOTA_HALL_CEILING.defaultBlockState();
                if (frame != null && !edge) {
                    int fromLeft = columnsRunLeft != hugsStart ? 5 - column : column - 2;
                    top = frame.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frameFacing)
                            .setValue(ToyotaHallFrameBlock.PART, ToyotaHallFrameBlock.Part.values()[8 + fromLeft]);
                }
                level.setBlock(floor.above(5), top, 2);
                if (step == LENGTH - 1 && !edge) {
                    for (int row = 1; row <= 4; row++) {
                        level.setBlock(floor.above(row), DWMBlocks.TOYOTA_HALL_BULKHEAD.defaultBlockState()
                                .setValue(HorizontalDirectionalBlock.FACING, along), 2);
                    }
                }
            }
        }
    }
}
