package com.adamkali.dwm.tardis.admin;

import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.entities.TardisBlockEntity;
import com.adamkali.dwm.tardis.TardisExteriorFacing;
import com.adamkali.dwm.tardis.data.TardisDataLoader;
import com.adamkali.dwm.tardis.data.model.TardisDataModel;
import com.adamkali.dwm.tardis.data.model.TardisExteriorLocation;
import com.adamkali.dwm.tardis.data.model.TardisWaypoint;
import com.adamkali.dwm.tardis.interior.TardisDimensions;
import com.adamkali.dwm.tardis.interior.TardisInteriorService;
import com.adamkali.dwm.tardis.interior.TardisPlotSlots;
import com.adamkali.dwm.tardis.interior.TardisTeleport;
import com.adamkali.dwm.tardis.logic.FirstHourLogic;
import com.adamkali.dwm.tardis.logic.TardisLogic;
import com.adamkali.dwm.tardis.logic.TardisOwnershipLogic;
import com.adamkali.dwm.tardis.logic.TardisTravelService;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Server side of the operator console. Every caller must check {@link #canModerate} first: the command's permission
 * requirement does not protect the packets.
 */
public final class TardisAdminService {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String KEY = "dwm.admin.result.";

    /** Outcome of an operator action, with the message shown in the console. */
    public record Result(boolean success, Component message) {
        static Result ok(String key, Object... args) {
            return new Result(true, Component.translatable(KEY + key, args));
        }

        static Result fail(String key, Object... args) {
            return new Result(false, Component.translatable(KEY + key, args));
        }
    }

    private TardisAdminService() {
    }

    public static boolean canModerate(@Nullable ServerPlayer player) {
        return player != null && Commands.LEVEL_GAMEMASTERS.check(player.permissions());
    }

    public static TardisAdminPage page(
            MinecraftServer server,
            TardisAdminLogic.Filter filter,
            String query,
            int page
    ) {
        TardisDataLoader.ensureAllLoaded();
        List<TardisAdminEntry> all =
                TardisAdminLogic.entries(TardisDataLoader.cachedModels(), id -> ownerName(server, id));
        return TardisAdminLogic.page(all, filter, query, page);
    }

    public static Optional<TardisAdminDetail> detail(MinecraftServer server, UUID tardisId) {
        TardisDataModel model = TardisDataLoader.get(tardisId);
        return model == null
                ? Optional.empty()
                : Optional.of(TardisAdminLogic.detail(model, id -> ownerName(server, id)));
    }

    /** Online name, else the server's cached name. Never asks Mojang. */
    private static @Nullable String ownerName(MinecraftServer server, UUID playerId) {
        ServerPlayer online = server.getPlayerList().getPlayer(playerId);
        if (online != null) {
            return online.getGameProfile().name();
        }
        return server.services().nameToIdCache().get(playerId).map(NameAndId::name).orElse(null);
    }

    public static Result teleportToExterior(ServerPlayer admin, UUID tardisId) {
        TardisDataModel model = TardisDataLoader.get(tardisId);
        if (model == null) {
            return Result.fail("unknown");
        }
        if (model.getTravelPhase().isTraveling()) {
            return Result.fail("in_flight");
        }
        if (!model.hasExteriorLocation || model.exteriorDimension == null) {
            return Result.fail("no_exterior");
        }
        return teleportBeside(admin, TardisExteriorLocation.fromModel(model));
    }

    /** {@code location} must still be in the TARDIS's history: the client never chooses a free destination. */
    public static Result teleportToHistory(ServerPlayer admin, UUID tardisId, TardisExteriorLocation location) {
        TardisDataModel model = TardisDataLoader.get(tardisId);
        if (model == null) {
            return Result.fail("unknown");
        }
        if (!model.getLocationHistory().contains(location)) {
            return Result.fail("stale");
        }
        return teleportBeside(admin, location);
    }

    public static Result teleportToWaypoint(ServerPlayer admin, UUID tardisId, UUID waypointId) {
        TardisDataModel model = TardisDataLoader.get(tardisId);
        if (model == null) {
            return Result.fail("unknown");
        }
        for (TardisWaypoint w : model.getWaypoints()) {
            if (w != null && waypointId.equals(w.id)) {
                return teleportBeside(admin,
                        new TardisExteriorLocation(w.dimension, w.x, w.y, w.z, w.rotation));
            }
        }
        return Result.fail("stale");
    }

    /**
     * Puts the operator just outside the door of a shell at {@code location}. The spot may have been built over or
     * dug out since it was recorded, so anyone but a spectator is moved to the nearest footing, or not at all.
     */
    private static Result teleportBeside(ServerPlayer admin, TardisExteriorLocation location) {
        ServerLevel level = level(admin.level().getServer(), location.dimension);
        if (level == null) {
            return Result.fail("unknown_dimension", String.valueOf(location.dimension));
        }
        BlockPos shell = new BlockPos(location.x, location.y, location.z);
        BlockPos door = shell.relative(TardisExteriorFacing.doorDirection(location.rotation));
        float yaw = TardisExteriorFacing.exitYaw(admin.getYRot(), location.rotation);
        // With no shell standing there (a waypoint or past landing), the door cell itself is free.
        boolean standing = level.getBlockState(shell).is(DWMBlocks.TARDIS_BLOCK);
        if (standing) {
            Vec3 exit = TardisInteriorService.exitPosition(admin, level, shell, location.rotation);
            if (admin.isSpectator() || canStand(level, BlockPos.containing(exit), true)
                    && level.noCollision(admin.getDimensions(Pose.STANDING).makeBoundingBox(exit))) {
                TardisTeleport.teleport(admin, level, exit, yaw);
                return Result.ok("teleported");
            }
        }
        BlockPos pos = admin.isSpectator()
                ? door
                : TardisAdminLogic.nearestStandable(door, shell, spot -> canStand(level, spot, false)).orElse(null);
        if (pos == null) {
            return Result.fail("unsafe");
        }
        TardisTeleport.teleport(admin, level, pos, yaw);
        return Result.ok(pos.equals(door) ? "teleported" : "teleported_nearby");
    }

    /** {@code besideShell} allows the cells holding the shell's front, which the exit position stands clear of. */
    private static boolean canStand(ServerLevel level, BlockPos pos, boolean besideShell) {
        if (level.isOutsideBuildHeight(pos) || level.isOutsideBuildHeight(pos.above())) {
            return false;
        }
        BlockState floor = level.getBlockState(pos.below());
        return floor.isFaceSturdy(level, pos.below(), Direction.UP)
                && !floor.is(Blocks.MAGMA_BLOCK)
                && (isOpen(level, pos) || besideShell && level.getBlockState(pos).is(DWMBlocks.TARDIS_SHELL_PART))
                && (isOpen(level, pos.above()) || besideShell && level.getBlockState(pos.above()).is(DWMBlocks.TARDIS_SHELL_PART));
    }

    /** Room for a body, with nothing that burns, drowns or smothers it. */
    private static boolean isOpen(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getCollisionShape(level, pos).isEmpty()
                && state.getFluidState().isEmpty()
                && !state.is(BlockTags.FIRE)
                && !state.is(Blocks.POWDER_SNOW);
    }

    private static @Nullable ServerLevel level(MinecraftServer server, @Nullable String dimensionId) {
        Identifier id = dimensionId == null ? null : Identifier.tryParse(dimensionId);
        if (id == null) {
            return null;
        }
        ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, id);
        return server.getLevel(key);
    }

    /**
     * Puts the operator at the console room entrance without claiming the TARDIS or checking its doors. A landed
     * TARDIS that has never been entered gets its room built, as walking in would. Refuses rather than drop the
     * operator into an empty plot.
     */
    public static Result teleportInside(ServerPlayer admin, UUID tardisId) {
        TardisDataModel model = TardisDataLoader.get(tardisId);
        if (model == null) {
            return Result.fail("unknown");
        }
        MinecraftServer server = admin.level().getServer();
        ServerLevel interior = server.getLevel(TardisDimensions.TARDIS_WORLD_KEY);
        if (interior == null) {
            return Result.fail("no_interior");
        }

        BlockPos entrance = null;
        ServerLevel exterior = model.hasExteriorLocation ? level(server, model.exteriorDimension) : null;
        if (exterior != null && !model.getTravelPhase().isTraveling()
                && exterior.getBlockEntity(new BlockPos(model.exteriorX, model.exteriorY, model.exteriorZ))
                        instanceof TardisBlockEntity shell
                && tardisId.equals(shell.getTardisIdOrNull())) {
            entrance = TardisInteriorService.ensureInterior(exterior, shell);
        }
        if (entrance == null) {
            // No plot slot means no interior, and looking its entrance up would allocate one.
            if (TardisPlotSlots.storedSlot(model) != null) {
                BlockPos candidate = TardisInteriorService.entrance(tardisId);
                if (!interior.getBlockState(candidate.below()).isAir()) {
                    entrance = candidate;
                }
            }
        }
        if (entrance == null) {
            return Result.fail("no_interior");
        }
        TardisTeleport.teleport(admin, interior, entrance, admin.getYRot());
        return Result.ok("teleported");
    }

    /**
     * Assigns the TARDIS to a player, resolving the name as {@code /op} does: online players, then the server's
     * cache, then a profile lookup (which in offline mode accepts any name). One TARDIS per player.
     */
    public static Result setOwner(ServerPlayer admin, UUID tardisId, String playerName) {
        MinecraftServer server = admin.level().getServer();
        String name = playerName.trim();
        if (name.isEmpty()) {
            return Result.fail("no_name");
        }
        ServerPlayer online = server.getPlayerList().getPlayerByName(name);
        Optional<NameAndId> target = online != null
                ? Optional.of(new NameAndId(online.getGameProfile()))
                : server.services().nameToIdCache().get(name);
        if (target.isEmpty()) {
            return Result.fail("unknown_player", name);
        }
        String resolved = target.get().name();
        TardisOwnershipLogic.ForceClaimResult claim =
                TardisOwnershipLogic.tryForceClaim(tardisId, target.get().id());
        Result result = switch (claim) {
            case CLAIMED -> Result.ok("owner_set", resolved);
            case ALREADY_OWNER -> Result.ok("already_owner", resolved);
            case PLAYER_OWNS_ANOTHER -> Result.fail("owns_another", resolved);
            case UNKNOWN, INVALID -> Result.fail("unknown");
        };
        if (claim == TardisOwnershipLogic.ForceClaimResult.CLAIMED) {
            FirstHourLogic.notifyClaimed(online);
        }
        persist(admin, tardisId, result, "set owner to " + resolved);
        return result;
    }

    public static Result clearOwner(ServerPlayer admin, UUID tardisId) {
        TardisDataModel model = TardisDataLoader.get(tardisId);
        if (model == null) {
            return Result.fail("unknown");
        }
        model.setOwner(null);
        Result result = Result.ok("owner_cleared");
        persist(admin, tardisId, result, "cleared the owner");
        return result;
    }

    public static Result rebuild(ServerPlayer admin, UUID tardisId) {
        if (TardisDataLoader.get(tardisId) == null) {
            return Result.fail("unknown");
        }
        if (TardisTravelService.isTraveling(tardisId)) {
            return Result.fail("in_flight");
        }
        if (TardisInteriorService.regenerateInterior(admin.level().getServer(), tardisId) == null) {
            return Result.fail("rebuild_failed");
        }
        Result result = Result.ok("rebuilt");
        persist(admin, tardisId, result, "rebuilt the console room");
        return result;
    }

    public static Result deleteWaypoint(ServerPlayer admin, UUID tardisId, UUID waypointId) {
        if (!TardisLogic.deleteWaypoint(tardisId, waypointId)) {
            return Result.fail("stale");
        }
        Result result = Result.ok("waypoint_deleted");
        persist(admin, tardisId, result, "deleted waypoint " + waypointId);
        return result;
    }

    /** Saves a successful change straight away and records who made it in the server log. */
    private static void persist(ServerPlayer admin, UUID tardisId, Result result, String what) {
        TardisDataModel model = TardisDataLoader.get(tardisId);
        if (!result.success() || model == null) {
            return;
        }
        TardisDataLoader.persist(model);
        LOGGER.info("{} {} on TARDIS {}", admin.getGameProfile().name(), what, tardisId);
    }
}
