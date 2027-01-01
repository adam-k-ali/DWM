package com.adamkali.dwm.network;

import com.adamkali.dwm.tardis.admin.TardisAdminLogic;
import com.adamkali.dwm.tardis.admin.TardisAdminLogic.Filter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** The operator console asks for one page of the list. Searching and filtering happen on the server. */
public record TardisAdminListC2SPayload(Filter filter, String query, int page, int requestId)
        implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TardisAdminListC2SPayload> ID =
            new CustomPacketPayload.Type<>(DWMPacketIds.TARDIS_ADMIN_LIST_REQUEST_PACKET_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, TardisAdminListC2SPayload> CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeEnum(payload.filter());
                buf.writeUtf(payload.query(), TardisAdminLogic.MAX_QUERY_LENGTH);
                buf.writeVarInt(payload.page());
                buf.writeVarInt(payload.requestId());
            },
            buf -> new TardisAdminListC2SPayload(
                    buf.readEnum(Filter.class),
                    buf.readUtf(TardisAdminLogic.MAX_QUERY_LENGTH),
                    buf.readVarInt(),
                    buf.readVarInt()
            )
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
