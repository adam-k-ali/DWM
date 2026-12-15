package com.adamkali.dwm.gametest.client;

import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.ToyotaChalkboardBlock;
import com.adamkali.dwm.block.ToyotaChalkboardEaselBlock;
import com.adamkali.dwm.block.chalkboard.ChalkCanvas;
import com.adamkali.dwm.block.entities.ChalkboardBlockEntity;
import com.adamkali.dwm.gui.ChalkboardScreen;
import com.adamkali.dwm.network.OpenChalkboardScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * Chalkboards on the stage: a single board, a 2x2 wall of boards that share frame edges, and an easel, each with
 * a drawing; then the drawing screen over the single board. Screenshots: {@code chalkboard_wall},
 * {@code chalkboard_screen} (over a board with neighbours, so its arrows show).
 */
@ClientGameTestCategory(GameTestCategory.ITEMS_UI)
public class ChalkboardClientGameTest implements FabricClientGameTest {
    private static final int Y = ClientGameTestSupport.CAMERA_Y;
    private static final int Z = 5;

    @Override
    public void runTest(ClientGameTestContext context) {
        BlockPos single = new BlockPos(-4, Y, Z);
        // Has a board to its right and one above, so the screen shows two neighbour arrows.
        BlockPos wallBoard = new BlockPos(-1, Y, Z);
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            var server = world.getServer();
            ClientGameTestSupport.stage(server, "spectator");
            server.runOnServer(minecraft -> {
                var level = minecraft.overworld();
                var board = DWMBlocks.TOYOTA_CHALKBOARD.defaultBlockState().setValue(ToyotaChalkboardBlock.FACING, Direction.SOUTH);
                level.setBlock(single, board, 3);
                for (int x = -1; x <= 0; x++) {
                    for (int y = 0; y <= 1; y++) {
                        level.setBlock(new BlockPos(x, Y + y, Z), board, 3);
                    }
                }
                BlockPos easel = new BlockPos(3, Y, Z - 1);
                var easelState = DWMBlocks.TOYOTA_CHALKBOARD_EASEL.defaultBlockState()
                        .setValue(ToyotaChalkboardEaselBlock.FACING, Direction.SOUTH);
                level.setBlock(easel, easelState.setValue(ToyotaChalkboardEaselBlock.HALF, DoubleBlockHalf.LOWER), 3);
                level.setBlock(easel.above(), easelState.setValue(ToyotaChalkboardEaselBlock.HALF, DoubleBlockHalf.UPPER), 3);
                for (BlockPos pos : new BlockPos[] {single, new BlockPos(-1, Y, Z), new BlockPos(0, Y + 1, Z), easel}) {
                    ((ChalkboardBlockEntity) level.getBlockEntity(pos)).setCanvas(sampleDrawing().toBytes());
                }
            });
            context.getInput().lookAt(new BlockPos(0, Y + 1, Z));
            ClientGameTestSupport.toggleHud(context);
            context.waitTicks(40);
            ClientGameTestSupport.screenshot(context, "chalkboard_wall");

            ChalkCanvas drawing = sampleDrawing();
            context.setScreen(() -> new ChalkboardScreen(new OpenChalkboardScreen(wallBoard, drawing.toBytes(), 1)));
            context.waitTicks(5);
            ClientGameTestSupport.screenshot(context, "chalkboard_screen");
            context.setScreen(() -> null);
            ClientGameTestSupport.toggleHud(context);
        }
    }

    /** A ring, a cross and a squiggle in different colours. */
    static ChalkCanvas sampleDrawing() {
        ChalkCanvas canvas = new ChalkCanvas();
        for (int k = 0; k < 40; k++) {
            double t = Math.PI * 2 * k / 40;
            double u = Math.PI * 2 * (k + 1) / 40;
            canvas.line((int) (32 + 22 * Math.cos(t)), (int) (32 + 22 * Math.sin(t)),
                    (int) (32 + 22 * Math.cos(u)), (int) (32 + 22 * Math.sin(u)), 2, 2);
        }
        canvas.line(8, 8, 56, 56, 1, 3);
        canvas.line(56, 8, 8, 56, 1, 4);
        canvas.line(6, 58, 58, 58, 3, 5);
        canvas.line(4, 4, 20, 10, 2, 7);
        return canvas;
    }
}
