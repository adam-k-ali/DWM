package com.adamkali.dwm.tardis.logic;

import com.adamkali.dwm.block.entities.TardisBlockEntity;
import com.adamkali.dwm.tardis.TardisExteriorFacing;
import com.adamkali.dwm.tardis.data.model.TardisDataModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Brings back a lost exterior shell: one destroyed in creative or by a command, or stranded by a
 * server restart part-way through travel. Identity, owner, settings and interior are kept.
 */
public final class TardisRestoreLogic {
    /** How far in front of the caller {@code /tardis restore} puts the shell. */
    private static final int DISTANCE_IN_FRONT = 2;

    private TardisRestoreLogic() {
    }

    public enum Outcome {
        NO_TARDIS,
        /** Travel is genuinely running; the shell is meant to be absent or moving. */
        IN_FLIGHT,
        /** The shell is where the save says and nothing is wrong. */
        PRESENT,
        /** The shell is there but the travel phase was left over from before a restart. */
        RESET_STALE,
        /** The shell is missing and must be placed again. */
        RESTORE
    }

    public enum Result {
        RESTORED,
        RESET,
        PRESENT,
        NO_TARDIS,
        IN_FLIGHT,
        INVALID_LANDING
    }

    public static Outcome decide(@Nullable TardisDataModel model, boolean shellPresent, boolean travelActive) {
        if (model == null) {
            return Outcome.NO_TARDIS;
        }
        boolean travelling = model.getTravelPhase().isTraveling();
        if (travelling && travelActive) {
            return Outcome.IN_FLIGHT;
        }
        if (shellPresent) {
            return travelling ? Outcome.RESET_STALE : Outcome.PRESENT;
        }
        return Outcome.RESTORE;
    }

    /** {@link #decide} against the live world. Loads the saved exterior chunk. */
    public static Outcome inspect(MinecraftServer server, @Nullable TardisDataModel model) {
        if (model == null) {
            return Outcome.NO_TARDIS;
        }
        return decide(model, isShellPresent(server, model), TardisTravelService.isActive(model.uuid));
    }

    /** Whether this TARDIS's own shell stands at its saved exterior position. */
    static boolean isShellPresent(MinecraftServer server, TardisDataModel model) {
        ServerLevel world = savedExteriorWorld(server, model);
        if (world == null) {
            return false;
        }
        BlockPos pos = new BlockPos(model.exteriorX, model.exteriorY, model.exteriorZ);
        world.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
        // getTardisIdOrNull: getTardisId() would mint a new TARDIS for an unlinked shell.
        return world.getBlockEntity(pos) instanceof TardisBlockEntity be
                && model.uuid.equals(be.getTardisIdOrNull());
    }

    /**
     * Restores the shell just in front of a player, door facing them.
     */
    public static Result restoreNear(
            MinecraftServer server,
            @Nullable TardisDataModel model,
            ServerLevel world,
            BlockPos playerPos,
            Direction playerFacing
    ) {
        BlockPos origin = playerPos.relative(playerFacing, DISTANCE_IN_FRONT);
        return restore(server, model, world, origin, playerFacing.getOpposite());
    }

    /**
     * Restores the shell at its saved exterior location, for a caller stuck inside the interior.
     */
    public static Result restoreAtSavedLocation(MinecraftServer server, @Nullable TardisDataModel model) {
        if (model == null) {
            return Result.NO_TARDIS;
        }
        ServerLevel world = savedExteriorWorld(server, model);
        if (world == null) {
            return settle(server, model).orElse(Result.INVALID_LANDING);
        }
        BlockPos origin = new BlockPos(model.exteriorX, model.exteriorY, model.exteriorZ);
        return restore(server, model, world, origin, TardisExteriorFacing.doorDirection(model.exteriorRotation));
    }

    /**
     * Restores the shell at {@code origin}, or the closest valid column to it.
     */
    public static Result restore(
            MinecraftServer server,
            @Nullable TardisDataModel model,
            ServerLevel world,
            BlockPos origin,
            Direction doorFacing
    ) {
        Optional<Result> settled = settle(server, model);
        if (settled.isPresent()) {
            return settled.get();
        }
        // The spiral search only reads loaded columns.
        int radius = LandingSiteLogic.NEARBY_TICKET_CHUNK_RADIUS;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                world.getChunk((origin.getX() >> 4) + dx, (origin.getZ() >> 4) + dz);
            }
        }
        Optional<BlockPos> landing = LandingSiteLogic.findLandingAtOrNearby(world, origin, doorFacing);
        if (landing.isEmpty()) {
            return Result.INVALID_LANDING;
        }
        TardisTravelService.restoreShell(
                server,
                model,
                world,
                landing.get(),
                TardisExteriorFacing.facingRotationForDoor(doorFacing)
        );
        return Result.RESTORED;
    }

    /** Handles every outcome that places nothing; empty when the shell still has to be placed. */
    private static Optional<Result> settle(MinecraftServer server, @Nullable TardisDataModel model) {
        return switch (inspect(server, model)) {
            case NO_TARDIS -> Optional.of(Result.NO_TARDIS);
            case IN_FLIGHT -> Optional.of(Result.IN_FLIGHT);
            case PRESENT -> Optional.of(Result.PRESENT);
            case RESET_STALE -> {
                TardisTravelService.resetStaleTravel(server, model);
                yield Optional.of(Result.RESET);
            }
            case RESTORE -> Optional.empty();
        };
    }

    private static @Nullable ServerLevel savedExteriorWorld(MinecraftServer server, TardisDataModel model) {
        if (!model.hasExteriorLocation || model.exteriorDimension == null) {
            return null;
        }
        Identifier id = Identifier.tryParse(model.exteriorDimension);
        return id == null ? null : server.getLevel(ResourceKey.create(Registries.DIMENSION, id));
    }
}
