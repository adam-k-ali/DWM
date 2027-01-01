package com.adamkali.dwm.tardis.interior;

import com.adamkali.dwm.network.OpenArsScreen;
import com.adamkali.dwm.tardis.boti.BotiPlotIndex;
import com.adamkali.dwm.tardis.data.TardisDataLoader;
import com.adamkali.dwm.tardis.data.model.TardisDataModel;
import com.adamkali.dwm.tardis.interior.ars.ArsGeometry;
import com.adamkali.dwm.tardis.interior.ars.ArsGrid;
import com.adamkali.dwm.tardis.interior.ars.ArsRoomPlacer;
import com.adamkali.dwm.tardis.interior.ars.ArsService;
import com.adamkali.dwm.tardis.logic.ArsLayoutLogic;
import com.adamkali.dwm.tardis.logic.TardisTravelService;
import com.adamkali.dwm.tardis.portal.PortalStreamSyncService;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/**
 * Replaces a TARDIS's console room with another {@link ConsoleRoomType}, keeping its ARS rooms. Everything in the
 * old room (blocks, container contents, items and decorations) is destroyed with no drops; players and mobs are
 * moved to the new room's entrance. Server thread only.
 */
public final class ConsoleRoomChangeService {
    public static final String NO_TARDIS_KEY = ArsService.NO_TARDIS_KEY;
    public static final String ALREADY_KEY = "dwm.console_room.already";
    public static final String CHANGED_KEY = "dwm.console_room.changed";

    /** Outcome of {@link #change}: the message names {@code room}. */
    public record Result(boolean success, String translationKey, ConsoleRoomType room) {
        public Component message() {
            return Component.translatable(translationKey, Component.translatable(room.nameKey()));
        }
    }

    private ConsoleRoomChangeService() {
    }

    /** Changes the console room in the TARDIS's plot in {@code dwm:tardis}. */
    public static Result change(@Nullable MinecraftServer server, @Nullable UUID tardisId, ConsoleRoomType to) {
        ServerLevel world = server == null ? null : server.getLevel(TardisDimensions.TARDIS_WORLD_KEY);
        if (world == null || TardisDataLoader.get(tardisId) == null) {
            return new Result(false, NO_TARDIS_KEY, to);
        }
        return change(world, TardisPlotAllocator.plotOrigin(tardisId), tardisId, to);
    }

    /**
     * Changes the console room at {@code anchor}. Refuses, with nothing changed, when the TARDIS is unknown or in
     * flight, its console room has not been generated, it already has this room, an ARS piece stands where the new
     * room goes or would be cut off by it, or the new room's template is missing.
     */
    public static Result change(ServerLevel world, BlockPos anchor, UUID tardisId, ConsoleRoomType to) {
        TardisDataModel model = TardisDataLoader.get(tardisId);
        @Nullable String refusal = refusal(world, anchor, tardisId, model, to);
        if (refusal != null) {
            return new Result(false, refusal, to);
        }
        ConsoleRoomType from = model.getConsoleRoom();
        BlockPos grid = ArsGrid.gridOrigin(anchor);
        BoundingBox area = area(from, to);
        ArsRoomPlacer.forceLoad(world, grid, area);

        AABB worldArea = AABB.of(ArsGeometry.toWorld(area, grid));
        List<LivingEntity> occupants = world.getEntitiesOfClass(LivingEntity.class, worldArea, ConsoleRoomChangeService::isMoved);
        world.getEntitiesOfClass(Entity.class, worldArea, entity -> !isMoved(entity)).forEach(Entity::discard);
        ArsRoomPlacer.clearBox(world, grid, area);

        model.setConsoleRoom(to);
        BlockPos entrance = FirstDoctorConsoleRoomPlacer.place(world, anchor, tardisId);
        ArsService.rejoinConsoleRoom(world, anchor, model, from, to);
        ArsRoomPlacer.enableLighting(world, grid, area);

        TardisInteriorService.refreshExteriorInteriorState(world.getServer(), tardisId, entrance);
        BotiPlotIndex.register(tardisId);
        PortalStreamSyncService.markBotiFootprintDirty(tardisId);
        for (LivingEntity occupant : occupants) {
            if (occupant instanceof ServerPlayer player) {
                if (player.isAlive()) {
                    TardisTeleport.teleport(player, world, entrance, player.getYRot());
                }
            } else {
                occupant.teleportTo(entrance.getX() + 0.5, entrance.getY(), entrance.getZ() + 0.5);
            }
        }
        // Chunks are saved as they change but models only with the world: save now so a crash cannot part the two.
        TardisDataLoader.persist(model);
        // An ARS screen left open would keep the old room's cells and doorways; a refresh never opens one.
        OpenArsScreen refresh = OpenArsScreen.of(tardisId, model, true);
        for (ServerPlayer player : world.players()) {
            if (TardisPlotAllocator.isInsideWindow(player.blockPosition(), anchor)) {
                ServerPlayNetworking.send(player, refresh);
            }
        }
        return new Result(true, CHANGED_KEY, to);
    }

    /** Players and mobs move to the new room's entrance; armour stands are decoration and go with the old room. */
    private static boolean isMoved(Entity entity) {
        return entity instanceof LivingEntity && !(entity instanceof ArmorStand);
    }

    private static @Nullable String refusal(
            ServerLevel world,
            BlockPos anchor,
            UUID tardisId,
            @Nullable TardisDataModel model,
            ConsoleRoomType to
    ) {
        if (model == null) {
            return NO_TARDIS_KEY;
        }
        if (TardisTravelService.isTraveling(tardisId)) {
            return ArsService.IN_FLIGHT_KEY;
        }
        ConsoleRoomType from = model.getConsoleRoom();
        if (!ArsService.isInteriorGenerated(world, anchor, from)) {
            return ArsService.NO_INTERIOR_KEY;
        }
        if (from == to) {
            return ALREADY_KEY;
        }
        ArsLayoutLogic.RoomChangeResult layout =
                ArsLayoutLogic.canChangeRoom(from, to, model.getArsPieces(), ArsService.definitions(world));
        if (layout != ArsLayoutLogic.RoomChangeResult.OK) {
            return layout.translationKey();
        }
        return ArsRoomPlacer.template(world, to.structure()).isEmpty() ? ArsService.MISSING_STRUCTURE_KEY : null;
    }

    /** Grid-local box of every cell either room reserves, at full piece height. No ARS piece stands in it. */
    static BoundingBox area(ConsoleRoomType from, ConsoleRoomType to) {
        int minX = ArsGrid.cellMinBlockX(ArsGrid.RESERVED_MIN_X);
        int minZ = ArsGrid.cellMinBlockZ(ArsGrid.RESERVED_MIN_Z);
        int cellsX = Math.max(from.reservedCells().size(), to.reservedCells().size())
                / (ArsGrid.RESERVED_MAX_Z - ArsGrid.RESERVED_MIN_Z + 1);
        return new BoundingBox(
                minX, ArsGrid.FLOOR_Y, minZ,
                minX + cellsX * ArsGrid.CELL_SIZE - 1,
                ArsGrid.FLOOR_Y + ArsGrid.MAX_PIECE_HEIGHT - 1,
                ArsGrid.cellMinBlockZ(ArsGrid.RESERVED_MAX_Z + 1) - 1);
    }
}
