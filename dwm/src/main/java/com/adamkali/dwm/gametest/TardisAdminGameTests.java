package com.adamkali.dwm.gametest;

import com.adamkali.dwm.network.TardisAdminActionC2SPayload;
import com.adamkali.dwm.network.TardisAdminActionC2SPayload.Action;
import com.adamkali.dwm.network.TardisAdminListC2SPayload;
import com.adamkali.dwm.network.TardisAdminNetworking;
import com.adamkali.dwm.tardis.admin.TardisAdminLogic;
import com.adamkali.dwm.tardis.admin.TardisAdminService;
import com.adamkali.dwm.tardis.data.TardisDataLoader;
import com.adamkali.dwm.tardis.data.model.TardisDataModel;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.entities.TardisBlockEntity;
import com.adamkali.dwm.tardis.TardisExteriorFacing;
import com.adamkali.dwm.tardis.data.model.TardisExteriorLocation;
import com.adamkali.dwm.tardis.data.model.TardisTravelPhase;
import com.adamkali.dwm.tardis.data.model.TardisWaypoint;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.players.NameAndId;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Server checks for the operator console. The GameTest server has no {@code dwm:tardis} dimension, so going inside
 * and rebuilding are covered by {@code TardisAdminClientGameTest}.
 */
public class TardisAdminGameTests {

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void nonOperatorRequestsAreRefused(GameTestHelper context) {
        ServerPlayer player = context.makeMockServerPlayerInLevel();
        TardisDataModel model = TardisDataLoader.create();
        UUID owner = UUID.randomUUID();
        model.setOwner(owner);

        context.assertTrue(!TardisAdminService.canModerate(player), "mock player should not be an operator");
        boolean handled = TardisAdminNetworking.handle(
                TardisAdminActionC2SPayload.of(Action.CLEAR_OWNER, model.uuid), player);
        context.assertTrue(!handled, "a non-operator's request must be refused");
        context.assertTrue(owner.equals(model.ownerUuid), "a refused request must change nothing");
        context.assertTrue(!TardisAdminNetworking.handleList(
                        new TardisAdminListC2SPayload(TardisAdminLogic.Filter.ALL, "", 0, 1), player),
                "a non-operator must not get the list");
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void operatorTeleportsToTheDoor(GameTestHelper context) {
        ServerPlayer admin = operator(context);
        TardisDataModel model = placeTardis(context, new BlockPos(1, 2, 3));
        BlockPos shell = new BlockPos(model.exteriorX, model.exteriorY, model.exteriorZ);
        floor(context, shell.relative(TardisExteriorFacing.doorDirection(model.exteriorRotation)));
        floor(context, shell.relative(TardisExteriorFacing.doorDirection(model.exteriorRotation), 2));

        send(admin, TardisAdminActionC2SPayload.of(Action.TELEPORT_EXTERIOR, model.uuid));
        context.assertTrue(admin.level().dimension().equals(context.getLevel().dimension()), "should be outside");
        // The shell overhangs its door cell, so the operator stands clear of it, further out than one block.
        Vec3 out = admin.position().subtract(Vec3.atBottomCenterOf(shell));
        Direction doors = TardisExteriorFacing.doorDirection(model.exteriorRotation);
        context.assertTrue(out.dot(doors.getUnitVec3()) > 1.0 && context.getLevel().noCollision(admin),
                "should land in front of the door, not in the shell");
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void historyTeleportOnlyFollowsRecordedEntries(GameTestHelper context) {
        ServerPlayer admin = operator(context);
        TardisDataModel model = placeTardis(context, new BlockPos(1, 2, 1));
        BlockPos there = context.absolutePos(new BlockPos(5, 2, 5));
        String dimension = model.exteriorDimension;
        TardisExteriorLocation recorded =
                new TardisExteriorLocation(dimension, there.getX(), there.getY(), there.getZ(), 0);
        model.getLocationHistory().add(recorded);
        floor(context, there.relative(TardisExteriorFacing.doorDirection(0)));
        Vec3 before = admin.position();

        TardisExteriorLocation forged =
                new TardisExteriorLocation(dimension, there.getX() + 500, there.getY(), there.getZ(), 0);
        context.assertTrue(!TardisAdminService.teleportToHistory(admin, model.uuid, forged).success(),
                "an unrecorded location must be refused");
        context.assertTrue(before.equals(admin.position()), "a refusal must not move the operator");

        send(admin, new TardisAdminActionC2SPayload(Action.TELEPORT_HISTORY, model.uuid, null, "", recorded));
        context.assertTrue(admin.blockPosition().equals(there.relative(TardisExteriorFacing.doorDirection(0))),
                "should arrive beside the recorded location");
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void waypointTeleportChecksTheLandingSpot(GameTestHelper context) {
        ServerPlayer admin = operator(context);
        TardisDataModel model = placeTardis(context, new BlockPos(1, 2, 1));
        BlockPos there = context.absolutePos(new BlockPos(5, 3, 5));
        BlockPos door = there.relative(TardisExteriorFacing.doorDirection(0));
        TardisWaypoint safe = waypoint(model, there);
        // Far above the test area: nothing to stand on anywhere near.
        TardisWaypoint midair = waypoint(model, there.above(100));
        floor(context, door);

        Vec3 before = admin.position();
        context.assertTrue(!TardisAdminService.teleportToWaypoint(admin, model.uuid, UUID.randomUUID()).success(),
                "an unknown waypoint must be refused");
        context.assertTrue(!TardisAdminService.teleportToWaypoint(admin, model.uuid, midair.id).success(),
                "nowhere to stand must be refused");
        context.assertTrue(before.equals(admin.position()), "a refusal must not move the operator");

        send(admin, new TardisAdminActionC2SPayload(Action.TELEPORT_WAYPOINT, model.uuid, safe.id, "", null));
        context.assertTrue(admin.blockPosition().equals(door), "should arrive at the waypoint's door");

        // Built over since it was saved: move to footing nearby instead of inside the block.
        context.getLevel().setBlockAndUpdate(door, Blocks.STONE.defaultBlockState());
        send(admin, new TardisAdminActionC2SPayload(Action.TELEPORT_WAYPOINT, model.uuid, safe.id, "", null));
        context.assertTrue(!admin.blockPosition().equals(door), "must not arrive inside a block");
        context.assertTrue(context.getLevel().noCollision(admin), "should arrive in open space");
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void ownerIsOnePerPlayerAndCanBeCleared(GameTestHelper context) {
        ServerPlayer admin = operator(context);
        String name = "AdminTestOwner";
        UUID ownerId = UUID.randomUUID();
        context.getLevel().getServer().services().nameToIdCache().add(new NameAndId(ownerId, name));
        TardisDataModel first = TardisDataLoader.create();
        TardisDataModel second = TardisDataLoader.create();

        context.assertTrue(TardisAdminService.setOwner(admin, first.uuid, name).success(), "should assign");
        context.assertTrue(ownerId.equals(first.ownerUuid), "owner should be stored");
        context.assertTrue(!TardisAdminService.setOwner(admin, second.uuid, name).success(),
                "one TARDIS per player");
        context.assertTrue(second.ownerUuid == null, "the refused TARDIS stays unowned");

        send(admin, TardisAdminActionC2SPayload.of(Action.CLEAR_OWNER, first.uuid));
        context.assertTrue(first.ownerUuid == null, "owner should be cleared");
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void flightBlocksRebuildAndExteriorTeleport(GameTestHelper context) {
        ServerPlayer admin = operator(context);
        TardisDataModel model = placeTardis(context, new BlockPos(1, 2, 1));
        model.setTravelPhase(TardisTravelPhase.IN_FLIGHT);
        Vec3 before = admin.position();
        context.assertTrue(!TardisAdminService.rebuild(admin, model.uuid).success(), "no rebuild in flight");
        context.assertTrue(!TardisAdminService.teleportToExterior(admin, model.uuid).success(),
                "no exterior teleport in flight");
        context.assertTrue(before.equals(admin.position()), "a refusal must not move the operator");
        model.setTravelPhase(TardisTravelPhase.IDLE);
        context.succeed();
    }

    private static void floor(GameTestHelper context, BlockPos standing) {
        context.getLevel().setBlockAndUpdate(standing.below(), Blocks.STONE.defaultBlockState());
    }

    private static TardisWaypoint waypoint(TardisDataModel model, BlockPos pos) {
        TardisWaypoint waypoint = new TardisWaypoint(UUID.randomUUID(), "Test", model.exteriorDimension,
                pos.getX(), pos.getY(), pos.getZ(), 0);
        model.getWaypoints().add(waypoint);
        return waypoint;
    }

    private static ServerPlayer operator(GameTestHelper context) {
        ServerPlayer player = context.makeMockServerPlayerInLevel();
        // The GameTest server grants operators nothing by default, so name the level.
        context.getLevel().getServer().getPlayerList().op(new NameAndId(player.getGameProfile()),
                Optional.of(LevelBasedPermissionSet.GAMEMASTER), Optional.empty());
        context.assertTrue(TardisAdminService.canModerate(player), "mock player should now be an operator");
        return player;
    }

    private static void send(ServerPlayer admin, TardisAdminActionC2SPayload payload) {
        if (!TardisAdminNetworking.handle(payload, admin)) {
            throw new AssertionError("The operator's request was not handled");
        }
    }

    private static TardisDataModel placeTardis(GameTestHelper context, BlockPos relative) {
        context.setBlock(relative, DWMBlocks.TARDIS_BLOCK.defaultBlockState());
        BlockPos pos = context.absolutePos(relative);
        TardisBlockEntity shell = (TardisBlockEntity) context.getLevel().getBlockEntity(pos);
        TardisDataModel model = TardisDataLoader.getOrCreate(shell.getTardisId());
        model.setExteriorLocation(context.getLevel().dimension().identifier().toString(),
                pos.getX(), pos.getY(), pos.getZ(), 0);
        return model;
    }
}
