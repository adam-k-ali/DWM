package com.adamkali.dwm.gametest.client;

import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.ToyotaChalkboardBlock;
import com.adamkali.dwm.block.ToyotaChalkboardEaselBlock;
import com.adamkali.dwm.block.chalkboard.ChalkCanvas;
import com.adamkali.dwm.block.chalkboard.ChalkWallCanvas;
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
 * a drawing; then the drawing screen over a 2x2 wall, a 3x2 wall and a single board. Screenshots:
 * {@code chalkboard_wall}, {@code chalkboard_screen}, {@code chalkboard_screen_3x2}, {@code chalkboard_screen_single}.
 */
@ClientGameTestCategory(GameTestCategory.ITEMS_UI)
public class ChalkboardClientGameTest implements FabricClientGameTest {
    private static final int Y = ClientGameTestSupport.CAMERA_Y;
    private static final int Z = 5;

    @Override
    public void runTest(ClientGameTestContext context) {
        BlockPos single = new BlockPos(-4, Y, Z);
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

            // The drawing screen opens a joined wall as one canvas: 2x2, the widest and tallest 3x2, and a lone board.
            showScreen(context, wallBoard, wallDrawing(2, 2), "chalkboard_screen");
            showScreen(context, wallBoard, wallDrawing(3, 2), "chalkboard_screen_3x2");
            showScreen(context, single, wallDrawing(1, 1), "chalkboard_screen_single");
            ClientGameTestSupport.toggleHud(context);
        }
    }

    private static void showScreen(ClientGameTestContext context, BlockPos pos, ChalkWallCanvas drawing, String screenshot) {
        context.setScreen(() -> new ChalkboardScreen(new OpenChalkboardScreen(pos, drawing.columns(), drawing.rows(), drawing.toBytes())));
        context.waitTicks(5);
        ClientGameTestSupport.screenshot(context, screenshot);
        context.setScreen(() -> null);
    }

    /** A ring, a cross and an underline spread over the whole wall, so strokes cross the joins between boards. */
    static ChalkWallCanvas wallDrawing(int columns, int rows) {
        ChalkWallCanvas wall = new ChalkWallCanvas(columns, rows);
        int w = wall.width();
        int h = wall.height();
        double cx = (w - 1) / 2.0;
        double cy = (h - 1) / 2.0;
        double r = h / 2.0 - 6;
        for (int k = 0; k < 80; k++) {
            double t = Math.PI * 2 * k / 80;
            double u = Math.PI * 2 * (k + 1) / 80;
            wall.line((int) (cx + r * Math.cos(t)), (int) (cy + r * Math.sin(t)),
                    (int) (cx + r * Math.cos(u)), (int) (cy + r * Math.sin(u)), 2, 2);
        }
        wall.line(6, 6, w - 7, h - 7, 1, 3);
        wall.line(w - 7, 6, 6, h - 7, 1, 4);
        wall.line(6, h - 6, w - 7, h - 6, 3, 5);
        wall.line(4, 4, 24, 10, 2, 7);
        return wall;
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
