package com.adamkali.dwm.gametest.client;

import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.entities.TardisBlockEntity;
import com.adamkali.dwm.gui.TardisAdminScreen;
import com.adamkali.dwm.tardis.admin.TardisAdminLogic;
import com.adamkali.dwm.tardis.data.TardisDataLoader;
import com.adamkali.dwm.tardis.data.model.TardisDataModel;
import com.adamkali.dwm.tardis.data.model.TardisExteriorLocation;
import com.adamkali.dwm.tardis.data.model.TardisTravelPhase;
import com.adamkali.dwm.tardis.data.model.TardisWaypoint;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.BlockPos;
import net.minecraft.server.players.NameAndId;

import com.adamkali.dwm.tardis.interior.TardisDimensions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import java.util.List;
import java.util.UUID;

/**
 * The operator console opened with {@code /tardis admin}: list, overview, history, waypoints, then a confirmed
 * waypoint deletion, going inside, rebuilding the console room and going back outside. Screenshots: {@code tardis_admin_overview},
 * {@code tardis_admin_history}, {@code tardis_admin_waypoints}, {@code tardis_admin_rebuild},
 * {@code tardis_admin_set_owner}, {@code tardis_admin_in_flight}, {@code tardis_admin_page_two}, {@code tardis_admin_search},
 * {@code tardis_admin_no_matches}.
 */
@ClientGameTestCategory(GameTestCategory.ITEMS_UI)
public class TardisAdminClientGameTest implements FabricClientGameTest {
    /** Sorts first: the list is ordered by owner name. */
    private static final String OWNER = "Juniper_K";

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            var server = world.getServer();
            ClientGameTestSupport.stage(server, "creative");
            UUID[] ownerId = {UUID.randomUUID()};
            UUID tardisId = server.computeOnServer(minecraft -> {
                var player = minecraft.getPlayerList().getPlayers().getFirst();
                minecraft.getPlayerList().op(new NameAndId(player.getGameProfile()));

                minecraft.services().nameToIdCache().add(new NameAndId(ownerId[0], OWNER));

                var level = minecraft.overworld();
                UUID first = null;
                for (int i = 0; i < 3; i++) {
                    BlockPos pos = new BlockPos(-4 + 4 * i, ClientGameTestSupport.CAMERA_Y, 8);
                    // Footing around the box, so "Go outside" has somewhere safe to arrive.
                    for (BlockPos floor : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, -1, 1))) {
                        level.setBlock(floor, Blocks.STONE.defaultBlockState(), 3);
                    }
                    level.setBlock(pos, DWMBlocks.TARDIS_BLOCK.defaultBlockState(), 3);
                    UUID id = ((TardisBlockEntity) level.getBlockEntity(pos)).getTardisId();
                    TardisDataModel model = TardisDataLoader.getOrCreate(id);
                    model.setExteriorLocation("minecraft:overworld", pos.getX(), pos.getY(), pos.getZ(), 0);
                    if (i == 0) {
                        first = id;
                        model.setOwner(ownerId[0]);
                        for (int entry = 0; entry < 9; entry++) {
                            model.getLocationHistory().add(new TardisExteriorLocation(
                                    entry % 2 == 0 ? "dwm:skaro" : "minecraft:the_nether",
                                    -3021 + entry * 400, 64 + entry, 884 - entry * 90, entry % 4 * 4));
                        }
                        model.getWaypoints().add(new TardisWaypoint(UUID.randomUUID(), "Home dock",
                                "minecraft:overworld", pos.getX(), pos.getY(), pos.getZ(), 0));
                        model.getWaypoints().add(new TardisWaypoint(UUID.randomUUID(), "Skaro lookout",
                                "dwm:skaro", -90, 66, 210, 4));
                    } else if (i == 1) {
                        model.setOwner(UUID.randomUUID());
                    }
                }
                // Enough unowned TARDISes to need a second page.
                for (int i = 0; i < TardisAdminLogic.PAGE_SIZE; i++) {
                    TardisDataLoader.create();
                }
                return first;
            });
            context.waitTicks(20);

            open(context, tardisId);
            context.waitTicks(5);
            ClientGameTestSupport.screenshot(context, "tardis_admin_overview");

            // Paging and searching are answered by the server.
            context.clickScreenButton("dwm.gui.admin.next_page");
            context.waitFor(client -> screen(client.gui.screen()).shownPage() == 1);
            context.waitTicks(5);
            ClientGameTestSupport.screenshot(context, "tardis_admin_page_two");
            context.clickScreenButton("dwm.gui.admin.previous_page");
            context.waitFor(client -> screen(client.gui.screen()).shownPage() == 0);

            // Searching away from the selected TARDIS must move the selection, never leave actions on a hidden one.
            UUID other = server.computeOnServer(minecraft -> TardisDataLoader.cachedModels().stream()
                    .filter(model -> model.ownerUuid == null)
                    .findFirst()
                    .orElseThrow()
                    .uuid);
            search(context, other.toString());
            context.waitFor(client -> other.equals(screen(client.gui.screen()).selectedId()));
            search(context, "nobody");
            context.waitFor(client -> screen(client.gui.screen()).shownIds().isEmpty()
                    && screen(client.gui.screen()).selectedId() == null);
            context.waitTicks(5);
            ClientGameTestSupport.screenshot(context, "tardis_admin_no_matches");
            search(context, tardisId.toString());
            context.waitFor(client -> screen(client.gui.screen()).shownIds().equals(List.of(tardisId))
                    && screen(client.gui.screen()).hasDetail());
            context.waitTicks(5);
            ClientGameTestSupport.screenshot(context, "tardis_admin_search");

            context.runOnClient(client -> screen(client.gui.screen()).showTab(TardisAdminScreen.Tab.HISTORY));
            context.waitTicks(5);
            ClientGameTestSupport.screenshot(context, "tardis_admin_history");

            context.clickScreenButton("dwm.gui.admin.rebuild");
            context.waitTicks(5);
            ClientGameTestSupport.screenshot(context, "tardis_admin_rebuild");
            context.clickScreenButton("gui.no");
            context.waitForScreen(TardisAdminScreen.class);

            context.clickScreenButton("dwm.gui.admin.set_owner");
            context.waitTicks(5);
            ClientGameTestSupport.screenshot(context, "tardis_admin_set_owner");
            context.clickScreenButton("gui.cancel");

            context.runOnClient(client -> screen(client.gui.screen()).showTab(TardisAdminScreen.Tab.WAYPOINTS));
            context.waitTicks(5);
            ClientGameTestSupport.screenshot(context, "tardis_admin_waypoints");

            server.runOnServer(minecraft ->
                    TardisDataLoader.get(tardisId).setTravelPhase(TardisTravelPhase.IN_FLIGHT));
            context.runOnClient(client -> screen(client.gui.screen()).showTab(TardisAdminScreen.Tab.OVERVIEW));
            // Long enough for the screen's own refresh to pick up the phase.
            context.waitTicks(60);
            ClientGameTestSupport.screenshot(context, "tardis_admin_in_flight");
            server.runOnServer(minecraft ->
                    TardisDataLoader.get(tardisId).setTravelPhase(TardisTravelPhase.IDLE));
            context.runOnClient(client -> screen(client.gui.screen()).showTab(TardisAdminScreen.Tab.WAYPOINTS));
            context.waitTicks(60);

            // The first of the two delete buttons, then confirm: the request must reach the server.
            context.clickScreenButton("dwm.gui.admin.delete");
            context.clickScreenButton("gui.yes");
            context.waitTicks(20);
            int left = server.computeOnServer(minecraft -> TardisDataLoader.get(tardisId).getWaypoints().size());
            if (left != 1) {
                throw new AssertionError("Expected the deleted waypoint to be gone, " + left + " left");
            }

            // Go inside a landed TARDIS that has never been entered: the room is built and nobody claims it.
            showOverview(context);
            context.clickScreenButton("dwm.gui.admin.teleport_interior");
            context.waitFor(client -> client.level != null
                    && TardisDimensions.isTardisWorld(client.level.dimension()));
            context.waitTicks(40);
            UUID ownerBefore = server.computeOnServer(minecraft -> TardisDataLoader.get(tardisId).ownerUuid);
            BlockPos marker = server.computeOnServer(minecraft -> {
                var player = minecraft.getPlayerList().getPlayers().getFirst();
                if (player.level().getBlockState(player.blockPosition().below()).isAir()) {
                    throw new AssertionError("Expected to stand on the console room floor");
                }
                BlockPos above = player.blockPosition().above(2);
                player.level().setBlock(above, Blocks.DIRT.defaultBlockState(), 3);
                return above;
            });
            if (ownerBefore == null || !ownerBefore.equals(ownerId[0])) {
                throw new AssertionError("Visiting must not change the owner");
            }

            open(context, tardisId);
            context.clickScreenButton("dwm.gui.admin.rebuild");
            context.clickScreenButton("gui.yes");
            context.waitTicks(40);
            server.runOnServer(minecraft -> {
                var level = minecraft.getPlayerList().getPlayers().getFirst().level();
                if (level.getBlockState(marker).is(Blocks.DIRT)) {
                    throw new AssertionError("Rebuild should have replaced the console room");
                }
            });

            showOverview(context);
            context.clickScreenButton("dwm.gui.admin.teleport_exterior");
            context.waitFor(client -> client.level != null && client.level.dimension() == Level.OVERWORLD);
        }
    }

    private static void open(ClientGameTestContext context, UUID tardisId) {
        context.runOnClient(client -> client.player.connection.sendCommand("tardis admin"));
        context.waitForScreen(TardisAdminScreen.class);
        context.runOnClient(client -> screen(client.gui.screen()).select(tardisId));
        context.waitFor(client -> screen(client.gui.screen()).hasDetail());
    }

    private static void search(ClientGameTestContext context, String text) {
        context.runOnClient(client -> client.gui.screen().children().stream()
                .filter(EditBox.class::isInstance)
                .map(EditBox.class::cast)
                .findFirst()
                .orElseThrow()
                .setValue(text));
    }

    private static void showOverview(ClientGameTestContext context) {
        context.runOnClient(client -> screen(client.gui.screen()).showTab(TardisAdminScreen.Tab.OVERVIEW));
        context.waitTicks(2);
    }

    private static TardisAdminScreen screen(Object screen) {
        if (screen instanceof TardisAdminScreen admin) {
            return admin;
        }
        throw new AssertionError("Expected the TARDIS admin screen, got " + screen);
    }
}
