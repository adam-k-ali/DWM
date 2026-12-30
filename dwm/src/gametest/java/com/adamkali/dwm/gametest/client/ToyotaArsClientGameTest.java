package com.adamkali.dwm.gametest.client;

import com.adamkali.dwm.block.AbstractConsoleBlock;
import com.adamkali.dwm.block.FirstDoctorConsoleControls.LookTarget;
import com.adamkali.dwm.gui.ArsScreen;
import com.adamkali.dwm.network.ArsGrowC2SPayload;
import com.adamkali.dwm.network.ServerPayloadTypeRegistry;
import com.adamkali.dwm.tardis.data.TardisDataLoader;
import com.adamkali.dwm.tardis.interior.ConsoleRoomChangeService;
import com.adamkali.dwm.tardis.interior.ConsoleRoomType;
import com.adamkali.dwm.tardis.interior.TardisDimensions;
import com.adamkali.dwm.tardis.interior.TardisPlotAllocator;
import com.adamkali.dwm.tardis.interior.ars.ArsCell;
import com.adamkali.dwm.tardis.interior.ars.ArsGrid;
import com.adamkali.dwm.tardis.logic.ArsLayoutLogic;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import org.lwjgl.glfw.GLFW;

/**
 * The ARS screen in a TARDIS changed to the Toyota room while the screen is open: the map switches to the new room, and
 * a piece clicked onto its east doorway grows there. Screenshots: {@code toyota_ars_map}, {@code toyota_ars_ghost},
 * {@code toyota_ars_refused}, {@code toyota_ars_layout}, {@code toyota_ars_world_east} and {@code _west}.
 */
@ClientGameTestCategory(GameTestCategory.TARDIS_EXTERIOR)
public class ToyotaArsClientGameTest implements FabricClientGameTest {
    private static final BlockPos SHELL_POS = new BlockPos(0, ClientGameTestSupport.PAD_Y, 6);
    private static final Identifier STRAIGHT = Identifier.fromNamespaceAndPath("dwm", "corridor_straight");
    private static final Identifier CROSS = Identifier.fromNamespaceAndPath("dwm", "corridor_cross");
    private static final Identifier BEDROOM = Identifier.fromNamespaceAndPath("dwm", "bedroom");
    private static final Identifier LIBRARY = Identifier.fromNamespaceAndPath("dwm", "library");

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            TestServerContext server = world.getServer();
            ClientGameTestSupport.stage(server, "creative");
            UUID id = ClientGameTestSupport.placeTardisWithOpenDoor(server, SHELL_POS);
            ClientGameTestSupport.waitForInteriorReady(server, SHELL_POS, id);
            BlockPos anchor = TardisPlotAllocator.plotOrigin(id);
            BlockPos grid = ArsGrid.gridOrigin(anchor);
            // Set directly: a claim is refused while the cache still holds a TARDIS this player owned in an earlier test's world.
            server.runOnServer(minecraft -> TardisDataLoader.get(id).setOwner(
                    minecraft.getPlayerList().getPlayers().getFirst().getUUID()));
            context.getInput().resizeWindow(854, 480);
            ClientGameTestSupport.toggleHud(context);
            BlockPos entrance = anchor.offset(ConsoleRoomType.FIRST_DOCTOR.entrance());
            tp(server, entrance.getX() + 0.5, entrance.getY(), entrance.getZ() + 0.5, 0, 0);
            context.waitTicks(20);

            InteractionResult opened = server.computeOnServer(minecraft -> AbstractConsoleBlock.activateControl(
                    LookTarget.ARS, minecraft.getLevel(TardisDimensions.TARDIS_WORLD_KEY),
                    anchor.offset(ConsoleRoomType.FIRST_DOCTOR.console()),
                    minecraft.getPlayerList().getPlayers().getFirst()));
            check(opened == InteractionResult.SUCCESS, "ARS control: " + opened);
            context.waitForScreen(ArsScreen.class);
            ArsScreen screen = context.computeOnClient(client -> (ArsScreen) client.gui.screen());

            server.runOnServer(minecraft -> {
                var changed = ConsoleRoomChangeService.change(minecraft, id, ConsoleRoomType.TOYOTA);
                check(changed.success(), "change refused: " + changed.translationKey());
            });
            context.waitFor(client -> screen.state().consoleRoom() == ConsoleRoomType.TOYOTA, 100);
            moveCursor(context, new int[]{-1000, -1000});
            context.waitTicks(20);
            check(context.computeOnClient(client -> client.gui.screen()) == screen, "the room change closed the ARS screen");
            ClientGameTestSupport.screenshot(context, "toyota_ars_map");

            click(context, context.computeOnClient(client -> screen.paletteRowCenter(STRAIGHT)));
            context.getInput().pressKey(GLFW.GLFW_KEY_R);
            moveCursor(context, context.computeOnClient(client -> screen.cellCenter(new ArsCell(5, 4))));
            context.waitTicks(5);
            check(context.computeOnClient(client -> screen.placementAt(new ArsCell(5, 4))) == ArsLayoutLogic.PlaceResult.RESERVED,
                    "(5, 4) belongs to the Toyota room");
            ClientGameTestSupport.screenshot(context, "toyota_ars_refused");
            moveCursor(context, context.computeOnClient(client -> screen.cellCenter(new ArsCell(6, 4))));
            context.waitTicks(5);
            ClientGameTestSupport.screenshot(context, "toyota_ars_ghost");
            click(context, context.computeOnClient(client -> screen.cellCenter(new ArsCell(6, 4))));
            context.waitFor(client -> screen.state().layout().size() == 1, 100);

            for (ArsGrowC2SPayload grow : new ArsGrowC2SPayload[]{
                    new ArsGrowC2SPayload(id, CROSS, 7, 4, 0),
                    new ArsGrowC2SPayload(id, BEDROOM, 7, 5, 0),
                    new ArsGrowC2SPayload(id, STRAIGHT, 2, 4, 1),
                    new ArsGrowC2SPayload(id, CROSS, 1, 4, 0),
                    new ArsGrowC2SPayload(id, LIBRARY, 1, 5, 0)}) {
                boolean grown = server.computeOnServer(minecraft -> ServerPayloadTypeRegistry.safelyHandleArsGrow(
                        grow, minecraft.getPlayerList().getPlayers().getFirst()));
                check(grown, "refused: " + grow);
            }
            context.waitFor(client -> screen.state().layout().size() == 6, 100);
            context.runOnClient(client -> screen.state().clearPalette());
            moveCursor(context, new int[]{-1000, -1000});
            context.waitTicks(5);
            ClientGameTestSupport.screenshot(context, "toyota_ars_layout");
            context.setScreen(() -> null);

            server.runCommand("gamemode spectator @a");
            tp(server, grid.getX() + 41.5, grid.getY() + 1, grid.getZ() + 36.0, -90, 0);
            context.waitTicks(60);
            ClientGameTestSupport.screenshot(context, "toyota_ars_world_east");
            tp(server, grid.getX() + 29.5, grid.getY() + 1, grid.getZ() + 36.0, 90, 0);
            context.waitTicks(40);
            ClientGameTestSupport.screenshot(context, "toyota_ars_world_west");
            ClientGameTestSupport.toggleHud(context);
        }
    }

    private static void tp(TestServerContext server, double x, double y, double z, int yaw, int pitch) {
        server.runCommand("execute in dwm:tardis run tp @a " + x + " " + y + " " + z + " " + yaw + " " + pitch);
    }

    private static void moveCursor(ClientGameTestContext context, int[] guiPoint) {
        double scale = context.computeOnClient(client -> client.getWindow().getGuiScale());
        context.getInput().setCursorPos(guiPoint[0] * scale, guiPoint[1] * scale);
    }

    private static void click(ClientGameTestContext context, int[] guiPoint) {
        moveCursor(context, guiPoint);
        context.waitTicks(1);
        context.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
        context.waitTicks(2);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
