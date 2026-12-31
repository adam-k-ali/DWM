package com.adamkali.dwm.tardis.interior;

import com.adamkali.dwm.advancement.DWMCriteria;
import com.adamkali.dwm.block.TardisBlock;
import com.adamkali.dwm.block.TardisInteriorDoorBlock;
import com.adamkali.dwm.block.entities.TardisBlockEntity;
import com.adamkali.dwm.block.entities.TardisInteriorDoorBlockEntity;
import com.adamkali.dwm.tardis.TardisExteriorFacing;
import com.adamkali.dwm.tardis.boti.BotiPlotIndex;
import com.adamkali.dwm.tardis.data.TardisDataLoader;
import com.adamkali.dwm.tardis.data.model.TardisDataModel;
import com.adamkali.dwm.tardis.interior.ars.ArsService;
import com.adamkali.dwm.tardis.interior.migration.TardisPlotPreparer;
import com.adamkali.dwm.tardis.logic.ArsLayoutLogic;
import com.adamkali.dwm.tardis.logic.FirstHourLogic;
import com.adamkali.dwm.tardis.logic.TardisLogic;
import com.adamkali.dwm.tardis.logic.TardisOwnershipLogic;
import com.adamkali.dwm.tardis.logic.TardisTravelService;
import com.adamkali.dwm.tardis.portal.PortalStreamSyncService;
import com.adamkali.dwm.tardis.soto.SotoExteriorIndex;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

public final class TardisInteriorService {
    private TardisInteriorService() {
    }

    /**
     * Ensures the interior exists for this exterior TARDIS, recording the entrance on the block entity.
     * Sync path used by enter / rebuild — may force-load chunks. Approach preload uses
     * {@link TardisInteriorPreloadService} instead.
     *
     * @return entrance feet position in the TARDIS dimension, or null on failure
     */
    public static @Nullable BlockPos ensureInterior(ServerLevel exteriorWorld, TardisBlockEntity exteriorEntity) {
        UUID tardisId = exteriorEntity.getTardisId();
        if (tardisId == null) {
            return null;
        }

        // Sync enter wins over deferred preload.
        TardisInteriorPreloadService.cancel(tardisId);

        MinecraftServer server = exteriorWorld.getServer();
        ServerLevel interiorWorld = server.getLevel(TardisDimensions.TARDIS_WORLD_KEY);
        if (interiorWorld == null) {
            return null;
        }

        updateExteriorLocation(exteriorWorld, exteriorEntity);

        BlockPos origin = TardisPlotAllocator.plotOrigin(tardisId);
        if (exteriorEntity.isInteriorGenerated() && refreshEntrance(exteriorEntity) != null) {
            // Recover from a prior empty place (e.g. unloaded chunks) by regenerating if the floor is missing.
            BlockPos entrance = exteriorEntity.getInteriorEntrance();
            if (!interiorWorld.getBlockState(entrance.below()).isAir()) {
                BotiPlotIndex.register(tardisId);
                return entrance;
            }
        }

        return placeInterior(exteriorWorld, exteriorEntity, interiorWorld, origin, true);
    }

    /**
     * Deferred-preload place: assumes footprint chunks are already loaded (no force-load).
     *
     * @return true when placement bookkeeping completed
     */
    static boolean placeInteriorDeferred(
            ServerLevel exteriorWorld,
            TardisBlockEntity exteriorEntity,
            ServerLevel interiorWorld
    ) {
        UUID tardisId = exteriorEntity.getTardisIdOrNull();
        if (tardisId == null) {
            return false;
        }
        updateExteriorLocation(exteriorWorld, exteriorEntity);
        BlockPos origin = TardisPlotAllocator.plotOrigin(tardisId);
        return placeInterior(exteriorWorld, exteriorEntity, interiorWorld, origin, false) != null;
    }

    /** Where players stand after entering {@code tardisId}: its plot's anchor plus its console room's entrance. */
    public static BlockPos entrance(UUID tardisId) {
        return TardisPlotAllocator.plotOrigin(tardisId).offset(ConsoleRoomType.of(tardisId).entrance());
    }

    /**
     * The exterior's recorded interior entrance, corrected to the TARDIS's current plot. The entrance is always
     * {@code plotOrigin} plus its {@link ConsoleRoomType#entrance}; one recorded for another console room, or before interiors moved to 10000-block plots still points at
     * the legacy plot and is rewritten (and saved with the block entity) here. Null when none is recorded.
     */
    public static @Nullable BlockPos refreshEntrance(TardisBlockEntity exteriorEntity) {
        BlockPos recorded = exteriorEntity.getInteriorEntrance();
        UUID tardisId = exteriorEntity.getTardisIdOrNull();
        if (recorded == null || tardisId == null) {
            return recorded;
        }
        BlockPos expected = entrance(tardisId);
        if (!expected.equals(recorded)) {
            exteriorEntity.setInteriorEntrance(expected);
        }
        return expected;
    }

    /**
     * Empties a plot window of leftovers the first time this TARDIS uses it ({@link TardisPlotPreparer}): a new
     * 10000-block window can overlap old interiors in {@code dwm:tardis}. A no-op once the model is marked prepared.
     */
    public static void preparePlotOnce(ServerLevel interiorWorld, UUID tardisId, BlockPos origin) {
        TardisDataModel model = TardisDataLoader.get(tardisId);
        if (model == null || model.isPlotPrepared()) {
            return;
        }
        TardisPlotPreparer.prepare(interiorWorld, origin);
        model.plotPrepared = Boolean.TRUE;
        TardisDataLoader.persist(model);
    }

    private static @Nullable BlockPos placeInterior(
            ServerLevel exteriorWorld,
            TardisBlockEntity exteriorEntity,
            ServerLevel interiorWorld,
            BlockPos origin,
            boolean forceLoadChunks
    ) {
        UUID tardisId = exteriorEntity.getTardisId();
        preparePlotOnce(interiorWorld, tardisId, origin);
        BlockPos entrance = forceLoadChunks
                ? FirstDoctorConsoleRoomPlacer.place(interiorWorld, origin, tardisId)
                : FirstDoctorConsoleRoomPlacer.placeAssumingChunksLoaded(interiorWorld, origin, tardisId);
        exteriorEntity.setInteriorEntrance(entrance);
        exteriorEntity.setInteriorGenerated(true);
        BotiPlotIndex.register(tardisId);
        PortalStreamSyncService.markBotiFootprintDirty(tardisId);
        return entrance;
    }

    public static boolean tryEnterFromExterior(ServerPlayer player, ServerLevel exteriorWorld, TardisBlockEntity exteriorEntity) {
        if (TardisTravelService.isTraveling(exteriorEntity.getTardisIdOrNull())) {
            return false;
        }
        if (!TardisEntryGate.canEnter(TardisLogic.getDoorState(exteriorEntity.getTardisId()))) {
            return false;
        }
        BlockPos entrance = ensureInterior(exteriorWorld, exteriorEntity);
        if (entrance == null) {
            return false;
        }
        ServerLevel interiorWorld = exteriorWorld.getServer().getLevel(TardisDimensions.TARDIS_WORLD_KEY);
        if (interiorWorld == null) {
            return false;
        }
        BlockState exteriorState = exteriorWorld.getBlockState(exteriorEntity.getBlockPos());
        int exteriorRotation = exteriorState.hasProperty(TardisBlock.FACING_ROTATION)
                ? exteriorState.getValue(TardisBlock.FACING_ROTATION)
                : 0;
        TardisTeleport.teleport(player, interiorWorld, entrance,
                TardisExteriorFacing.enterYaw(player.getYRot(), exteriorRotation));
        DWMCriteria.FIND_TARDIS.trigger(player);
        if (TardisOwnershipLogic.tryClaimOnEnter(exteriorEntity.getTardisIdOrNull(), player.getUUID())) {
            FirstHourLogic.notifyClaimed(player);
        }
        return true;
    }

    public static boolean tryExitToExterior(ServerPlayer player, TardisInteriorDoorBlockEntity doorEntity) {
        UUID tardisId = doorEntity.getTardisId();
        if (tardisId == null) {
            return false;
        }
        if (TardisTravelService.isTraveling(tardisId)) {
            return false;
        }
        TardisDataModel model = TardisDataLoader.get(tardisId);
        if (model == null || !model.hasExteriorLocation || model.exteriorDimension == null) {
            return false;
        }

        MinecraftServer server = player.level().getServer();
        if (server == null) {
            return false;
        }
        ResourceKey<Level> worldKey = ResourceKey.create(Registries.DIMENSION, Identifier.parse(model.exteriorDimension));
        ServerLevel exteriorWorld = server.getLevel(worldKey);
        if (exteriorWorld == null) {
            return false;
        }

        BlockPos exteriorPos = new BlockPos(model.exteriorX, model.exteriorY, model.exteriorZ);
        Direction doorFacing = TardisExteriorFacing.doorDirection(model.exteriorRotation);
        BlockPos exitPos = exteriorPos.relative(doorFacing);
        TardisTeleport.teleport(player, exteriorWorld, exitPos,
                TardisExteriorFacing.exitYaw(player.getYRot(), model.exteriorRotation));
        return true;
    }

    /**
     * Rebuilds the console room at the deterministic plot in {@code dwm:tardis} for {@code tardisId}.
     * Preserves all linked TARDIS data (UUID, owner, waypoints, destinations, etc.).
     *
     * @return entrance feet position, or null on failure
     */
    public static @Nullable BlockPos regenerateInterior(MinecraftServer server, UUID tardisId) {
        if (server == null || tardisId == null) {
            return null;
        }
        ServerLevel interiorWorld = server.getLevel(TardisDimensions.TARDIS_WORLD_KEY);
        if (interiorWorld == null) {
            return null;
        }
        return regenerateInterior(interiorWorld, TardisPlotAllocator.plotOrigin(tardisId), tardisId);
    }

    /**
     * Clears the room footprint, re-places the structure template, and re-stamps interior entities. If another
     * console room stands in the plot (a crash between saving the room type and saving its blocks), that room is
     * cleared too and the ARS rooms are joined to the saved one.
     * Does not create a new TARDIS id or clear {@link TardisDataModel} fields.
     *
     * @return entrance feet position, or null if refused (e.g. traveling)
     */
    public static @Nullable BlockPos regenerateInterior(ServerLevel world, BlockPos origin, UUID tardisId) {
        if (world == null || origin == null || tardisId == null) {
            return null;
        }
        if (TardisTravelService.isTraveling(tardisId)) {
            return null;
        }

        ConsoleRoomType room = ConsoleRoomType.of(tardisId);
        FirstDoctorConsoleRoomPlacer.forceLoadRoomChunks(world, origin, room);

        @Nullable ConsoleRoomType leftover = leftoverRoom(world, origin, tardisId, room);
        BoundingBox box = leftover == null
                ? room.worldBox(origin)
                : BoundingBox.encapsulating(room.worldBox(origin), leftover.worldBox(origin));
        List<ServerPlayer> occupants = new ArrayList<>(world.getEntitiesOfClass(ServerPlayer.class, AABB.of(box)));

        for (BlockPos pos : BlockPos.betweenClosed(
                box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
            world.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        }

        BlockPos entrance = FirstDoctorConsoleRoomPlacer.place(world, origin, tardisId);
        if (leftover != null) {
            ArsService.rejoinConsoleRoom(world, origin, TardisDataLoader.get(tardisId), leftover, room);
        }
        refreshExteriorInteriorState(world.getServer(), tardisId, entrance);
        BotiPlotIndex.register(tardisId);
        PortalStreamSyncService.markBotiFootprintDirty(tardisId);

        for (ServerPlayer occupant : occupants) {
            if (occupant.isAlive()) {
                TardisTeleport.teleport(occupant, world, entrance, occupant.getYRot());
            }
        }
        return entrance;
    }

    /**
     * A console room other than {@code room} whose console or doors stand in the plot, or {@code null}. Never one
     * whose cells hold an ARS piece, since clearing it would destroy that piece.
     */
    private static @Nullable ConsoleRoomType leftoverRoom(
            ServerLevel world,
            BlockPos origin,
            UUID tardisId,
            ConsoleRoomType room
    ) {
        TardisDataModel model = TardisDataLoader.get(tardisId);
        if (model == null) {
            return null;
        }
        for (ConsoleRoomType other : ConsoleRoomType.values()) {
            if (other == room || ArsLayoutLogic.canChangeRoom(
                    room, other, model.getArsPieces(), ArsService.definitions(world))
                    == ArsLayoutLogic.RoomChangeResult.PIECE_IN_THE_WAY) {
                continue;
            }
            FirstDoctorConsoleRoomPlacer.forceLoadRoomChunks(world, origin, other);
            if (ArsService.isInteriorGenerated(world, origin, other)
                    || TardisInteriorDoorBlock.isDoor(world.getBlockState(origin.offset(other.doorOrigin())))) {
                return other;
            }
        }
        return null;
    }

    static void refreshExteriorInteriorState(
            @Nullable MinecraftServer server,
            UUID tardisId,
            BlockPos entrance
    ) {
        if (server == null) {
            return;
        }
        TardisDataModel model = TardisDataLoader.get(tardisId);
        ResourceKey<Level> worldKey = SotoExteriorIndex.getWorldKey(tardisId);
        BlockPos exteriorPos = SotoExteriorIndex.getExteriorPos(tardisId);
        if (worldKey == null || exteriorPos == null) {
            if (model == null || !model.hasExteriorLocation || model.exteriorDimension == null) {
                return;
            }
            worldKey = ResourceKey.create(Registries.DIMENSION, Identifier.parse(model.exteriorDimension));
            exteriorPos = new BlockPos(model.exteriorX, model.exteriorY, model.exteriorZ);
        }
        ServerLevel exteriorWorld = server.getLevel(worldKey);
        if (exteriorWorld == null) {
            return;
        }
        if (exteriorWorld.getBlockEntity(exteriorPos) instanceof TardisBlockEntity exteriorEntity) {
            exteriorEntity.setInteriorEntrance(entrance);
            exteriorEntity.setInteriorGenerated(true);
        }
    }

    private static void updateExteriorLocation(ServerLevel exteriorWorld, TardisBlockEntity exteriorEntity) {
        UUID tardisId = exteriorEntity.getTardisId();
        TardisDataModel model = TardisDataLoader.getOrCreate(tardisId);
        int rotation = 0;
        if (exteriorWorld.getBlockState(exteriorEntity.getBlockPos()).hasProperty(TardisBlock.FACING_ROTATION)) {
            rotation = exteriorWorld.getBlockState(exteriorEntity.getBlockPos()).getValue(TardisBlock.FACING_ROTATION);
        }
        BlockPos pos = exteriorEntity.getBlockPos();
        model.setExteriorLocation(
                exteriorWorld.dimension().identifier().toString(),
                pos.getX(),
                pos.getY(),
                pos.getZ(),
                rotation
        );
        SotoExteriorIndex.register(tardisId, model);
        PortalStreamSyncService.setMetaChanged(tardisId);
    }
}
