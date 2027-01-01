package com.adamkali.dwm.tardis.interior;

import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.TardisInteriorDoorBlock;
import com.adamkali.dwm.block.entities.AbstractConsoleBlockEntity;
import com.adamkali.dwm.block.entities.TardisInteriorDoorBlockEntity;
import com.adamkali.dwm.block.entities.TardisMonitorBlockEntity;
import com.adamkali.dwm.tardis.boti.BotiInteriorSampler;
import com.adamkali.dwm.tardis.data.TardisDataLoader;
import com.adamkali.dwm.tardis.data.model.TardisDataModel;
import com.adamkali.dwm.tardis.interior.ars.ArsService;
import com.adamkali.dwm.tardis.logic.FirstDoctorConsoleSync;
import com.mojang.logging.LogUtils;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.slf4j.Logger;

/**
 * Places a TARDIS's console room, of whichever {@link ConsoleRoomType} it has saved, from its shipped structure
 * template, then links interior door / console block entities to the TARDIS id.
 */
public final class FirstDoctorConsoleRoomPlacer {
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final int SIZE_X = FirstDoctorConsoleRoomLayout.SIZE_X;
    public static final int SIZE_Y = FirstDoctorConsoleRoomLayout.SIZE_Y;
    public static final int SIZE_Z = FirstDoctorConsoleRoomLayout.SIZE_Z;

    /** Local entrance standing position relative to structure origin (feet). */
    public static final BlockPos LOCAL_ENTRANCE = FirstDoctorConsoleRoomLayout.LOCAL_ENTRANCE;

    /** Distinct from portal stream tickets so preload radius-0 columns do not merge with view-distance tickets. */
    private static final TicketType ROOM_LOAD_TICKET = new TicketType(40L, TicketType.FLAG_LOADING);

    private FirstDoctorConsoleRoomPlacer() {
    }

    /**
     * Ticket-only keep-alive for the console-room footprint. Does not call {@code getChunk}.
     */
    public static void addRoomTickets(ServerLevel world, BlockPos origin, ConsoleRoomType room) {
        if (world == null || origin == null) {
            return;
        }
        int[] bounds = room.chunkBounds(origin);
        var chunkManager = world.getChunkSource();
        for (int cx = bounds[0]; cx <= bounds[1]; cx++) {
            for (int cz = bounds[2]; cz <= bounds[3]; cz++) {
                chunkManager.addTicketWithRadius(ROOM_LOAD_TICKET, new ChunkPos(cx, cz), 0);
            }
        }
    }

    /**
     * True when every room column is already present in the chunk cache (no force-load).
     */
    public static boolean areRoomChunksLoaded(ServerLevel world, BlockPos origin, ConsoleRoomType room) {
        if (world == null || origin == null) {
            return false;
        }
        int[] bounds = room.chunkBounds(origin);
        var chunkManager = world.getChunkSource();
        for (int cx = bounds[0]; cx <= bounds[1]; cx++) {
            for (int cz = bounds[2]; cz <= bounds[3]; cz++) {
                if (!chunkManager.hasChunk(cx, cz)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Synchronously force-loads room chunks (blocking). Prefer {@link #addRoomTickets}
     * + {@link #areRoomChunksLoaded} for approach-time preload.
     */
    public static void forceLoadRoomChunks(ServerLevel world, BlockPos origin, ConsoleRoomType room) {
        if (world == null || origin == null) {
            return;
        }
        forceLoadChunks(world, room.chunkBounds(origin));
    }

    /**
     * Synchronously force-loads every chunk in the inclusive bounds
     * {@code [minChunkX, maxChunkX, minChunkZ, maxChunkZ]}, with the same short-lived room ticket.
     */
    public static void forceLoadChunks(ServerLevel world, int[] bounds) {
        if (world == null || bounds == null) {
            return;
        }
        var chunkManager = world.getChunkSource();
        for (int cx = bounds[0]; cx <= bounds[1]; cx++) {
            for (int cz = bounds[2]; cz <= bounds[3]; cz++) {
                chunkManager.addTicketWithRadius(ROOM_LOAD_TICKET, new ChunkPos(cx, cz), 0);
            }
        }
        for (int cx = bounds[0]; cx <= bounds[1]; cx++) {
            for (int cz = bounds[2]; cz <= bounds[3]; cz++) {
                world.getChunk(cx, cz);
            }
        }
    }

    /**
     * Places the console room after force-loading footprint chunks (sync enter / rebuild path).
     * Prefer {@link #placeAssumingChunksLoaded} when chunks were ticketed asynchronously first.
     */
    public static BlockPos place(ServerLevel world, BlockPos origin, UUID tardisId) {
        forceLoadRoomChunks(world, origin, ConsoleRoomType.of(tardisId));
        return placeAssumingChunksLoaded(world, origin, tardisId);
    }

    /**
     * Places the console room assuming footprint columns are already loaded (deferred preload).
     */
    public static BlockPos placeAssumingChunksLoaded(ServerLevel world, BlockPos origin, UUID tardisId) {
        ConsoleRoomType room = ConsoleRoomType.of(tardisId);
        if (!tryPlaceFromTemplate(world, origin, room)) {
            LOGGER.error(
                    "Failed to load structure template {}; interior not placed for {}",
                    room.structure(),
                    tardisId
            );
            return origin.offset(room.entrance());
        }

        completeInteriorDoorBank(world, origin, room);
        placeInteriorLight(world, origin, room);
        stampInteriorEntities(world, origin, room, tardisId);
        applyDoorOpenFromModel(world, origin, room, tardisId);
        // The template's side walls are solid; keep the way into the ARS rooms open.
        ArsService.restoreConsoleDoorway(world, origin, tardisId);
        BotiInteriorSampler.enableFootprintLighting(world, origin, room);
        FirstDoctorConsoleSync.syncFromModel(world.getServer(), tardisId);

        return origin.offset(room.entrance());
    }

    private static boolean tryPlaceFromTemplate(ServerLevel world, BlockPos origin, ConsoleRoomType room) {
        Optional<StructureTemplate> structure = world.getServer()
                .getStructureTemplateManager()
                .get(room.structure());
        if (structure.isEmpty()) {
            return false;
        }
        StructurePlaceSettings data = new StructurePlaceSettings()
                .setMirror(Mirror.NONE)
                .setRotation(Rotation.NONE)
                .setIgnoreEntities(true);
        BlockPos position = origin.offset(room.templateOrigin());
        structure.get().placeInWorld(world, position, position, data, RandomSource.create(), Block.UPDATE_CLIENTS);
        return true;
    }

    static void placeInteriorLight(ServerLevel world, BlockPos origin, ConsoleRoomType room) {
        world.setBlock(
                origin.offset(room.consoleLight()),
                Blocks.LIGHT.defaultBlockState(),
                Block.UPDATE_CLIENTS
        );
    }

    /**
     * The First Doctor template may only contain the door-bank origin cell; fill the remaining five
     * cells so BER, collision, SOTO, and exit teleport all see a full 3×2 bank. The Toyota template already holds its whole 3×3 bank.
     */
    static void completeInteriorDoorBank(ServerLevel world, BlockPos origin, ConsoleRoomType room) {
        if (room != ConsoleRoomType.FIRST_DOCTOR) {
            return;
        }
        BlockPos doorOrigin = origin.offset(room.doorOrigin());
        BlockState originState = world.getBlockState(doorOrigin);
        if (!TardisInteriorDoorBlock.isDoor(originState)
                || !TardisInteriorDoorBlock.isOrigin(originState)) {
            Direction facing = Direction.SOUTH;
            boolean open = false;
            if (TardisInteriorDoorBlock.isDoor(originState)) {
                facing = originState.getValue(TardisInteriorDoorBlock.FACING);
                open = originState.getValue(TardisInteriorDoorBlock.OPEN);
            }
            world.setBlock(
                    doorOrigin,
                    TardisInteriorDoorBlock.bankCellState(facing, DoubleBlockHalf.LOWER, 0, open),
                    Block.UPDATE_CLIENTS
            );
            originState = world.getBlockState(doorOrigin);
        }

        Direction facing = originState.getValue(TardisInteriorDoorBlock.FACING);
        boolean open = originState.getValue(TardisInteriorDoorBlock.OPEN);
        Block doorBlock = originState.getBlock();
        for (DoubleBlockHalf half : DoubleBlockHalf.values()) {
            for (int slot = 0; slot < TardisInteriorDoorBlock.BANK_WIDTH; slot++) {
                BlockPos cell = TardisInteriorDoorBlock.cellPos(doorOrigin, facing, half, slot);
                world.setBlock(
                        cell,
                        TardisInteriorDoorBlock.bankCellState(doorBlock, facing, half, slot, open),
                        Block.UPDATE_CLIENTS
                );
            }
        }
    }

    private static void applyDoorOpenFromModel(ServerLevel world, BlockPos origin, ConsoleRoomType room, UUID tardisId) {
        TardisDataModel model = TardisDataLoader.get(tardisId);
        boolean open = model != null && model.doorState.isOpen;
        BlockPos doorOrigin = origin.offset(room.doorOrigin());
        BlockState originState = world.getBlockState(doorOrigin);
        if (!TardisInteriorDoorBlock.isDoor(originState)) {
            return;
        }
        TardisInteriorDoorBlock.setOpen(world, doorOrigin, originState, open, true);
        if (world.getBlockEntity(doorOrigin) instanceof TardisInteriorDoorBlockEntity door) {
            door.setOpen(open, true);
        }
    }

    private static void stampInteriorEntities(ServerLevel world, BlockPos origin, ConsoleRoomType room, UUID tardisId) {
        BoundingBox box = room.worldBox(origin);
        for (BlockPos pos : BlockPos.betweenClosed(
                box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
            if (world.getBlockEntity(pos) instanceof TardisInteriorDoorBlockEntity doorEntity) {
                doorEntity.setTardisId(tardisId);
            } else if (world.getBlockEntity(pos) instanceof AbstractConsoleBlockEntity consoleEntity) {
                consoleEntity.setTardisId(tardisId);
            } else if (world.getBlockEntity(pos) instanceof TardisMonitorBlockEntity monitorEntity) {
                monitorEntity.setTardisId(tardisId);
            }
        }
    }
}
