package com.adamkali.dwm.gametest.client;

import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.entities.Series7ConsoleBlockEntity;
import com.adamkali.dwm.tardis.logic.RotorColour;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;

/**
 * Two Series 7 consoles with a time rotor column on each, one orange (the default) and one turquoise, set
 * through the console's rotor colour (which it hands to the column above). Screenshots: {@code series_7_console}
 * (both, with their columns) and {@code series_7_console_desk} (a close look down at the orange desk and its
 * control widgets).
 */
@ClientGameTestCategory(GameTestCategory.ITEMS_UI)
public class Series7ConsoleClientGameTest implements FabricClientGameTest {
    private static final int Y = ClientGameTestSupport.PAD_Y;
    private static final int Z = 9;

    @Override
    public void runTest(ClientGameTestContext context) {
        BlockPos orange = new BlockPos(-3, Y, Z);
        BlockPos turquoise = new BlockPos(3, Y, Z);
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            var server = world.getServer();
            ClientGameTestSupport.stage(server, "creative");
            server.runOnServer(minecraft -> {
                var level = minecraft.overworld();
                for (BlockPos console : new BlockPos[] {orange, turquoise}) {
                    level.setBlock(console, DWMBlocks.SERIES_7_CONSOLE.defaultBlockState(), 3);
                    level.setBlock(console.above(Series7ConsoleBlockEntity.COLUMN_OFFSET_Y),
                            DWMBlocks.TIME_ROTOR_COLUMN.defaultBlockState(), 3);
                }
                ((Series7ConsoleBlockEntity) level.getBlockEntity(turquoise)).setRotorColour(RotorColour.TURQUOISE);
            });
            server.runCommand(String.format("tp @a 0 %d 0 0 0", Y + 3));
            ClientGameTestSupport.toggleHud(context);
            context.getInput().lookAt(new BlockPos(0, Y + 3, Z));
            context.waitTicks(40);
            ClientGameTestSupport.screenshot(context, "series_7_console");

            server.runCommand(String.format("tp @a -3 %d %d 0 0", Y + 3, Z - 3));
            context.getInput().lookAt(new BlockPos(-3, Y + 1, Z));
            context.waitTicks(20);
            ClientGameTestSupport.screenshot(context, "series_7_console_desk");
            ClientGameTestSupport.toggleHud(context);
        }
    }
}
