package com.adamkali.dwm.gametest.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;

/**
 * The Toyota console room ({@code dwm:toyota_console_room}) placed whole, photographed from the entrance, from the
 * walkway, up at the ceiling cone and from the door side. Screenshots: {@code toyota_room_*}.
 */
@ClientGameTestCategory(GameTestCategory.WORLDGEN)
public class ToyotaConsoleRoomClientGameTest implements FabricClientGameTest {
    /** Minimum corner of the 23 x 16 x 23 template; the room is centred on x = z = 0. */
    private static final BlockPos ORIGIN = new BlockPos(-11, ClientGameTestSupport.PAD_Y, -11);

    private record Shot(String name, double x, double y, double z, double lookX, double lookY, double lookZ) {
    }

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            var server = world.getServer();
            ClientGameTestSupport.stage(server, "spectator");
            context.waitTicks(20);
            server.runCommand(String.format("place template dwm:toyota_console_room %d %d %d",
                    ORIGIN.getX(), ORIGIN.getY(), ORIGIN.getZ()));
            context.waitTicks(40);
            ClientGameTestSupport.toggleHud(context);

            Shot[] shots = {
                    // From just inside the door, looking across the dais at the far wall.
                    new Shot("toyota_room_from_door", 0, 103, -7, 0, 104, 8),
                    // High on the south walkway, back toward the console and the door frame.
                    new Shot("toyota_room_from_walkway", 0, 108, 9, 0, 103, -4),
                    // Standing by the console, looking up the rotor shaft at the ceiling cone.
                    new Shot("toyota_room_ceiling_cone", 4, 102, 5, 0, 112, 0),
                    // From the north-east, across the console to the west stairs and the arches.
                    new Shot("toyota_room_arches", 7, 104, -6, -8, 108, 6),
            };
            for (Shot shot : shots) {
                server.runCommand(String.format("tp @a %s %s %s", shot.x(), shot.y(), shot.z()));
                context.waitTicks(10);
                context.getInput().lookAt(new BlockPos((int) shot.lookX(), (int) shot.lookY(), (int) shot.lookZ()));
                context.waitTicks(20);
                ClientGameTestSupport.screenshot(context, shot.name());
            }
            ClientGameTestSupport.toggleHud(context);
        }
    }
}
