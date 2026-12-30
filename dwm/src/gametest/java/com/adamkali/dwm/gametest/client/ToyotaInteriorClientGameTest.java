package com.adamkali.dwm.gametest.client;

import com.adamkali.dwm.tardis.interior.ConsoleRoomChangeService;
import com.adamkali.dwm.tardis.interior.ConsoleRoomType;
import com.adamkali.dwm.tardis.interior.TardisPlotAllocator;
import com.adamkali.dwm.tardis.interior.ars.ArsGrid;
import com.adamkali.dwm.tardis.interior.ars.ArsService;
import com.adamkali.dwm.tardis.portal.PortalStreamKind;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

import java.util.UUID;

/**
 * A TARDIS changed to the Toyota console room: the look in through the police box doors, the look out from inside,
 * and an ARS corridor joined to the lower floor on each side. Screenshots: {@code toyota_interior_*}.
 */
@ClientGameTestCategory(GameTestCategory.PORTAL)
public class ToyotaInteriorClientGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            var server = world.getServer();
            BlockPos tardisPos = new BlockPos(0, ClientGameTestSupport.PAD_Y, 4);
            ClientGameTestSupport.stage(server, "spectator", true);
            TardisSotoPortalClientGameTest.placeLandmarks(world);
            UUID id = ClientGameTestSupport.placeTardisWithOpenDoor(server, tardisPos);
            ClientGameTestSupport.waitForInteriorReady(server, tardisPos, id);
            context.getInput().lookAt(tardisPos.above());
            // Stream the First Doctor room first, so the change has to replace it on the client.
            ClientGameTestSupport.waitForPortalRendered(context, PortalStreamKind.BOTI, id);

            server.runOnServer(minecraft -> {
                var result = ConsoleRoomChangeService.change(minecraft, id, ConsoleRoomType.TOYOTA);
                if (!result.success()) {
                    throw new AssertionError("Console room change refused: " + result.translationKey());
                }
                for (int cellX : new int[]{2, 6}) {
                    var grown = ArsService.grow(minecraft, id,
                            Identifier.fromNamespaceAndPath("dwm", "corridor_straight"), cellX, 4, 1, true);
                    if (!grown.success()) {
                        throw new AssertionError("Corridor refused at " + cellX + ": " + grown.translationKey());
                    }
                }
            });
            ClientGameTestSupport.setRightDoorOpen(server, id, true);
            ClientGameTestSupport.waitForInteriorReady(server, tardisPos, id);
            context.waitTicks(100);
            ClientGameTestSupport.toggleHud(context);
            ClientGameTestSupport.assertPortalsStillAvailable(context);
            ClientGameTestSupport.screenshot(context, "toyota_interior_look_in");

            BlockPos anchor = TardisPlotAllocator.plotOrigin(id);
            tp(world, anchor, 8.5, 5.0, 3.5, 180, 0);
            ClientGameTestSupport.waitForPortalRendered(context, PortalStreamKind.SOTO, id);
            context.waitTicks(60);
            ClientGameTestSupport.screenshot(context, "toyota_interior_look_out");

            BlockPos grid = ArsGrid.gridOrigin(anchor);
            // On the lower floor, through each doorway into its corridor, then back in from the east corridor.
            tp(world, grid, 28.5, 1.0, 36.0, 90, 0);
            context.waitTicks(40);
            ClientGameTestSupport.screenshot(context, "toyota_interior_west_corridor");
            tp(world, grid, 42.5, 1.0, 36.0, -90, 0);
            context.waitTicks(40);
            ClientGameTestSupport.screenshot(context, "toyota_interior_east_corridor");
            tp(world, grid, 53.0, 1.0, 36.0, 90, 0);
            context.waitTicks(40);
            ClientGameTestSupport.screenshot(context, "toyota_interior_from_east_corridor");
            ClientGameTestSupport.toggleHud(context);
        }
    }

    private static void tp(TestSingleplayerContext world, BlockPos origin, double x, double y, double z, int yaw, int pitch) {
        world.getServer().runCommand(String.format("execute in dwm:tardis run tp @a %.1f %.1f %.1f %d %d",
                origin.getX() + x, origin.getY() + y, origin.getZ() + z, yaw, pitch));
    }
}
