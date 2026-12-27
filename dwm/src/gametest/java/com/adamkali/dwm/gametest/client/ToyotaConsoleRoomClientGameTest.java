package com.adamkali.dwm.gametest.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import com.adamkali.dwm.block.TardisInteriorDoorBlock;
import com.adamkali.dwm.render.chalkboard.ChalkTextures;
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
                    // From the entrance landing, down the stairs onto the console platform.
                    new Shot("toyota_room_from_door", 0, 106.6, 4, 0, 106, -9),
                    // From the south side of the upper ring, across the platform to the door frame.
                    new Shot("toyota_room_from_ring", 0, 109.5, 8, 0, 105, -4),
                    // From the platform, up to the bookshelves and chalkboard on the ring.
                    new Shot("toyota_room_bookshelves", 0, 106.5, -4, 0, 109, 10),
                    // From the platform, up at the rotor crown under the ceiling.
                    new Shot("toyota_room_rotor_crown", 6, 106.2, 6, 0, 111.5, 0),
                    // High on the north-west ring, across the whole room.
                    new Shot("toyota_room_overview", -7, 110.5, -6, 4, 104, 4),
                    new Shot("toyota_room_entrance_up_close", 0.4, 106.1, -6.6, 0, 106.1, -10),
                    new Shot("toyota_room_crown_side", 8, 108.5, 0, 0, 109.5, 0),
                    // On the lowered floor, across to the south stair and the pillars under the deck.
                    new Shot("toyota_room_lower_floor", -7, 101.6, 2, 0, 102, 8),
                    // From the platform, up the east stair to the ring.
                    new Shot("toyota_room_ring_stair", 2, 105.8, 0, 9, 107, 0),
            };
            for (Shot shot : shots) {
                server.runCommand(String.format("tp @a %s %s %s", shot.x(), shot.y(), shot.z()));
                context.waitTicks(10);
                context.getInput().lookAt(new BlockPos((int) shot.lookX(), (int) shot.lookY(), (int) shot.lookZ()));
                context.waitTicks(20);
                ClientGameTestSupport.screenshot(context, shot.name());
            }
            // Swing the doors open into the room so their exterior faces show (toyota_room_doors_open).
            BlockPos door = ORIGIN.offset(10, 5, 1);
            server.runOnServer(s -> {
                var level = s.overworld();
                TardisInteriorDoorBlock.setOpen(level, door, level.getBlockState(door), true, true);
            });
            context.waitTicks(60);
            for (Shot shot : new Shot[]{
                    new Shot("toyota_room_doors_open", 0.4, 106.1, -6, 0, 106.1, -10),
                    new Shot("toyota_room_doors_open_side", 2.2, 106.4, -6.2, -1, 106.3, -10),
            }) {
                server.runCommand(String.format("tp @a %s %s %s", shot.x(), shot.y(), shot.z()));
                context.waitTicks(10);
                context.getInput().lookAt(new BlockPos((int) shot.lookX(), (int) shot.lookY(), (int) shot.lookZ()));
                context.waitTicks(20);
                ClientGameTestSupport.screenshot(context, shot.name());
            }
            ClientGameTestSupport.toggleHud(context);
            if (context.computeOnClient(client -> ChalkTextures.size()) == 0) {
                throw new AssertionError("The room's chalkboard was never drawn, so leaving the world proves nothing");
            }
        }
        // Leaving the world must free the board's texture on the render thread.
        context.waitTicks(2);
        int leaked = context.computeOnClient(client -> ChalkTextures.size());
        if (leaked != 0) {
            throw new AssertionError(leaked + " chalkboard texture(s) left after leaving the world");
        }
    }
}
