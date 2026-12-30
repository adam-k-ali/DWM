package com.adamkali.dwm.network;

import com.adamkali.dwm.tardis.admin.TardisAdminDetail;
import java.util.UUID;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.Nullable;

/**
 * Detail of one TARDIS, optionally with the outcome of an operator action on it.
 *
 * @param detail  null when the TARDIS no longer exists
 * @param message outcome of an action; null on a plain refresh
 * @param close   true after a successful teleport, so the console gets out of the way
 */
public record TardisAdminDetailS2CPayload(
        UUID tardisId,
        @Nullable TardisAdminDetail detail,
        @Nullable Component message,
        boolean success,
        boolean close
) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TardisAdminDetailS2CPayload> ID =
            new CustomPacketPayload.Type<>(DWMPacketIds.TARDIS_ADMIN_DETAIL_PACKET_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, TardisAdminDetailS2CPayload> CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeUUID(payload.tardisId());
                buf.writeBoolean(payload.detail() != null);
                if (payload.detail() != null) {
                    payload.detail().write(buf);
                }
                buf.writeBoolean(payload.message() != null);
                if (payload.message() != null) {
                    ComponentSerialization.STREAM_CODEC.encode(buf, payload.message());
                }
                buf.writeBoolean(payload.success());
                buf.writeBoolean(payload.close());
            },
            buf -> new TardisAdminDetailS2CPayload(
                    buf.readUUID(),
                    buf.readBoolean() ? TardisAdminDetail.read(buf) : null,
                    buf.readBoolean() ? ComponentSerialization.STREAM_CODEC.decode(buf) : null,
                    buf.readBoolean(),
                    buf.readBoolean()
            )
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
