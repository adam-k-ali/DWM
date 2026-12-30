package com.adamkali.dwm.network;

import com.adamkali.dwm.tardis.admin.TardisAdminService;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

/** Server handling for the operator console packets. */
public final class TardisAdminNetworking {
    private TardisAdminNetworking() {
    }

    /** Opens the console. Returns false, sending nothing, when the player is not an operator. */
    public static boolean open(ServerPlayer player) {
        if (!TardisAdminService.canModerate(player)) {
            return false;
        }
        sendList(player, true);
        return true;
    }

    /**
     * Applies one console request. Returns false, doing nothing, when the sender is not an operator or the request
     * is incomplete.
     */
    public static boolean handle(TardisAdminActionC2SPayload payload, @Nullable ServerPlayer player) {
        if (payload == null || !TardisAdminService.canModerate(player)) {
            return false;
        }
        if (payload.action() == TardisAdminActionC2SPayload.Action.LIST) {
            sendList(player, false);
            return true;
        }
        UUID id = payload.tardisId();
        if (id == null) {
            return false;
        }
        TardisAdminService.Result result = switch (payload.action()) {
            case LIST, DETAIL -> null;
            case TELEPORT_EXTERIOR -> TardisAdminService.teleportToExterior(player, id);
            case TELEPORT_INTERIOR -> TardisAdminService.teleportInside(player, id);
            case TELEPORT_HISTORY -> payload.location() == null
                    ? null
                    : TardisAdminService.teleportToHistory(player, id, payload.location());
            case TELEPORT_WAYPOINT -> payload.waypointId() == null
                    ? null
                    : TardisAdminService.teleportToWaypoint(player, id, payload.waypointId());
            case SET_OWNER -> TardisAdminService.setOwner(player, id, payload.playerName());
            case CLEAR_OWNER -> TardisAdminService.clearOwner(player, id);
            case REBUILD -> TardisAdminService.rebuild(player, id);
            case DELETE_WAYPOINT -> payload.waypointId() == null
                    ? null
                    : TardisAdminService.deleteWaypoint(player, id, payload.waypointId());
        };
        boolean teleport = switch (payload.action()) {
            case TELEPORT_EXTERIOR, TELEPORT_INTERIOR, TELEPORT_HISTORY, TELEPORT_WAYPOINT -> true;
            default -> false;
        };
        Component message = result == null ? null : result.message();
        boolean success = result != null && result.success();
        if (teleport && success) {
            player.sendOverlayMessage(message);
        }
        if (result != null && !teleport) {
            sendList(player, false);
        }
        ServerPlayNetworking.send(player, new TardisAdminDetailS2CPayload(
                id,
                TardisAdminService.detail(player.level().getServer(), id).orElse(null),
                message,
                success,
                teleport && success
        ));
        return true;
    }

    private static void sendList(ServerPlayer player, boolean open) {
        ServerPlayNetworking.send(player, new TardisAdminListS2CPayload(
                TardisAdminService.entries(player.level().getServer()), open));
    }
}
