package com.adamkali.dwm.gametest.client;

import com.adamkali.dwm.block.AbstractConsoleBlock;
import com.mojang.blaze3d.platform.InputConstants;
import com.adamkali.dwm.block.FirstDoctorConsoleControls.LookTarget;
import com.adamkali.dwm.gui.ArsScreen;
import com.adamkali.dwm.network.ArsGrowC2SPayload;
import com.adamkali.dwm.network.ServerPayloadTypeRegistry;
import com.adamkali.dwm.tardis.data.TardisDataLoader;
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
import net.minecraft.client.gui.components.PopupScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;

/**
 * The owner changes to the Toyota room on the ARS screen: blocked by a corridor, then confirmed once that is jettisoned.
 * The open screen's map switches to the new room, and a piece clicked onto its east doorway grows there. Screenshots:
 * {@code ars_room_list}, {@code _blocked}, {@code _picked}, {@code _confirm} and {@code _changed}, {@code toyota_ars_map}, {@code toyota_ars_ghost},
 * {@code toyota_ars_refused}, {@code toyota_ars_layout}, {@code toyota_ars_world_east} and {@code _west},
 * {@code toyota_ars_hall_*}.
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

            // A corridor on the First Doctor room's east side stands where the Toyota room goes.
            check(server.computeOnServer(minecraft -> ServerPayloadTypeRegistry.safelyHandleArsGrow(
                    new ArsGrowC2SPayload(id, STRAIGHT, 5, 4, 1), minecraft.getPlayerList().getPlayers().getFirst())),
                    "corridor refused");
            context.waitFor(client -> screen.state().layout().size() == 1, 100);
            context.clickScreenButton("dwm.gui.ars.choose_room");
            context.waitTicks(2);
            ClientGameTestSupport.screenshot(context, "ars_room_list");
            click(context, context.computeOnClient(client -> screen.roomRowCenter(ConsoleRoomType.TOYOTA)));
            check(context.computeOnClient(client -> screen.state().selectedRoom()) == ConsoleRoomType.TOYOTA, "Toyota not picked");
            ClientGameTestSupport.screenshot(context, "ars_room_blocked");
            // Clicking the piece in the way goes back to the pieces with it selected.
            click(context, context.computeOnClient(client -> screen.cellCenter(new ArsCell(5, 4))));
            check(!context.computeOnClient(client -> screen.state().choosingRoom()), "still choosing a room");
            context.clickScreenButton("dwm.gui.ars.jettison");
            context.waitFor(client -> screen.state().layout().isEmpty(), 100);

            context.clickScreenButton("dwm.gui.ars.choose_room");
            click(context, context.computeOnClient(client -> screen.roomRowCenter(ConsoleRoomType.TOYOTA)));
            ClientGameTestSupport.screenshot(context, "ars_room_picked");
            context.clickScreenButton("dwm.gui.ars.change_room");
            context.waitForScreen(PopupScreen.class);
            context.waitTicks(2);
            ClientGameTestSupport.screenshot(context, "ars_room_confirm");
            context.clickScreenButton("gui.cancel");
            context.waitForScreen(ArsScreen.class);
            context.waitTicks(10);
            check(server.computeOnServer(minecraft -> TardisDataLoader.get(id).getConsoleRoom()) == ConsoleRoomType.FIRST_DOCTOR,
                    "changed after Cancel");
            context.clickScreenButton("dwm.gui.ars.change_room");
            context.waitForScreen(PopupScreen.class);
            context.clickScreenButton("dwm.gui.ars.confirm_room.yes");
            context.waitFor(client -> screen.state().consoleRoom() == ConsoleRoomType.TOYOTA, 100);
            ClientGameTestSupport.screenshot(context, "ars_room_changed");
            context.clickScreenButton("dwm.gui.ars.back_to_pieces");
            moveCursor(context, new int[]{-1000, -1000});
            context.waitTicks(20);
            check(context.computeOnClient(client -> client.gui.screen()) == screen, "the room change closed the ARS screen");
            ClientGameTestSupport.screenshot(context, "toyota_ars_map");

            click(context, context.computeOnClient(client -> screen.paletteRowCenter(STRAIGHT)));
            context.getInput().pressKey(InputConstants.KEY_R);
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
            // The Series 7 pieces: along the corridor from the lobby, in the crossing, and both sides of a room's doorway.
            hallShot(context, server, grid, "corridor", 48.5, 36, -90, 0);
            hallShot(context, server, grid, "crossing", 57.6, 37.4, -120, -5);
            hallShot(context, server, grid, "room_doorway", 60, 35, 0, 0);
            hallShot(context, server, grid, "from_room", 60, 45, 180, 0);
            ClientGameTestSupport.toggleHud(context);
        }
    }

    private static void hallShot(ClientGameTestContext context, TestServerContext server, BlockPos grid, String name,
                                 double x, double z, int yaw, int pitch) {
        tp(server, grid.getX() + x, grid.getY() + 1, grid.getZ() + z, yaw, pitch);
        context.waitTicks(40);
        ClientGameTestSupport.screenshot(context, "toyota_ars_hall_" + name);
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
        context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
        context.waitTicks(2);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
