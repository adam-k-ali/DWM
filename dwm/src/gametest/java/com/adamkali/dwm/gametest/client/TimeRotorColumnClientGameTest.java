package com.adamkali.dwm.gametest.client;

import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.entities.TimeRotorColumnBlockEntity;
import com.adamkali.dwm.tardis.logic.RotorColour;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;

/**
 * Two time rotor columns side by side, one orange (the default) and one turquoise, as set through the block
 * entity's colour. Screenshot: {@code time_rotor_column}.
 */
@ClientGameTestCategory(GameTestCategory.TARDIS_EXTERIOR)
public class TimeRotorColumnClientGameTest implements FabricClientGameTest {
    private static final int Y = ClientGameTestSupport.PAD_Y + 1;
    private static final int Z = 9;

    @Override
    public void runTest(ClientGameTestContext context) {
        BlockPos orange = new BlockPos(-3, Y, Z);
        BlockPos turquoise = new BlockPos(3, Y, Z);
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            var server = world.getServer();
            ClientGameTestSupport.stage(server, "spectator");
            server.runOnServer(minecraft -> {
                var level = minecraft.overworld();
                level.setBlock(orange, DWMBlocks.TIME_ROTOR_COLUMN.defaultBlockState(), 3);
                level.setBlock(turquoise, DWMBlocks.TIME_ROTOR_COLUMN.defaultBlockState(), 3);
                ((TimeRotorColumnBlockEntity) level.getBlockEntity(turquoise)).setColour(RotorColour.TURQUOISE);
            });
            context.getInput().lookAt(new BlockPos(0, Y + 2, Z));
            ClientGameTestSupport.toggleHud(context);
            context.waitTicks(40);
            ClientGameTestSupport.screenshot(context, "time_rotor_column");
            ClientGameTestSupport.toggleHud(context);
        }
    }
}
