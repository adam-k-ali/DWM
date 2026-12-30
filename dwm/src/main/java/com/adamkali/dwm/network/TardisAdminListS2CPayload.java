package com.adamkali.dwm.network;

import com.adamkali.dwm.tardis.admin.TardisAdminPage;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * One page of the operator console's TARDIS list.
 *
 * @param requestId echoes the {@link TardisAdminListC2SPayload} answered, so a late reply to an older search is
 *                  dropped
 * @param open      true from {@code /tardis admin}: open the console. False refreshes one that is already open and
 *                  never reopens a closed one
 */
public record TardisAdminListS2CPayload(TardisAdminPage page, int requestId, boolean open)
        implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TardisAdminListS2CPayload> ID =
            new CustomPacketPayload.Type<>(DWMPacketIds.TARDIS_ADMIN_LIST_PACKET_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, TardisAdminListS2CPayload> CODEC = StreamCodec.of(
            (buf, payload) -> {
                payload.page().write(buf);
                buf.writeVarInt(payload.requestId());
                buf.writeBoolean(payload.open());
            },
            buf -> new TardisAdminListS2CPayload(TardisAdminPage.read(buf), buf.readVarInt(), buf.readBoolean())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
