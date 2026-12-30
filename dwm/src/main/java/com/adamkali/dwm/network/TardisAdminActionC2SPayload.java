package com.adamkali.dwm.network;

import com.adamkali.dwm.tardis.admin.TardisAdminDetail;
import com.adamkali.dwm.tardis.data.model.TardisExteriorLocation;
import java.util.UUID;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.Nullable;

/**
 * A request from the operator console. The server checks permission on every one.
 *
 * @param tardisId   the target; null only for {@link Action#LIST}
 * @param waypointId for the waypoint actions
 * @param playerName for {@link Action#SET_OWNER}
 * @param location   for {@link Action#TELEPORT_HISTORY}; must match an entry the server holds
 */
public record TardisAdminActionC2SPayload(
        Action action,
        @Nullable UUID tardisId,
        @Nullable UUID waypointId,
        String playerName,
        @Nullable TardisExteriorLocation location
) implements CustomPacketPayload {
    public enum Action {
        LIST, DETAIL, TELEPORT_EXTERIOR, TELEPORT_INTERIOR, TELEPORT_HISTORY, TELEPORT_WAYPOINT,
        SET_OWNER, CLEAR_OWNER, REBUILD, DELETE_WAYPOINT
    }

    public static final int MAX_NAME_LENGTH = 16;

    public static final CustomPacketPayload.Type<TardisAdminActionC2SPayload> ID =
            new CustomPacketPayload.Type<>(DWMPacketIds.TARDIS_ADMIN_ACTION_PACKET_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, TardisAdminActionC2SPayload> CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeEnum(payload.action());
                buf.writeNullable(payload.tardisId(), (b, value) -> b.writeUUID(value));
                buf.writeNullable(payload.waypointId(), (b, value) -> b.writeUUID(value));
                buf.writeUtf(payload.playerName(), MAX_NAME_LENGTH);
                buf.writeNullable(payload.location(), (b, value) -> TardisAdminDetail.writeLocation(b, value));
            },
            buf -> new TardisAdminActionC2SPayload(
                    buf.readEnum(Action.class),
                    buf.readNullable(b -> b.readUUID()),
                    buf.readNullable(b -> b.readUUID()),
                    buf.readUtf(MAX_NAME_LENGTH),
                    buf.readNullable(b -> TardisAdminDetail.readLocation(b))
            )
    );

    public static TardisAdminActionC2SPayload list() {
        return of(Action.LIST, null);
    }

    public static TardisAdminActionC2SPayload of(Action action, @Nullable UUID tardisId) {
        return new TardisAdminActionC2SPayload(action, tardisId, null, "", null);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
