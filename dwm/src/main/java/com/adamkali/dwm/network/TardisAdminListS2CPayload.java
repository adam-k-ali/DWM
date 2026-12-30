package com.adamkali.dwm.network;

import com.adamkali.dwm.tardis.admin.TardisAdminEntry;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * The operator console's TARDIS list.
 *
 * @param open true from {@code /tardis admin}: open the console. False refreshes one that is already open and never
 *             reopens a closed one
 */
public record TardisAdminListS2CPayload(List<TardisAdminEntry> entries, boolean open) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TardisAdminListS2CPayload> ID =
            new CustomPacketPayload.Type<>(DWMPacketIds.TARDIS_ADMIN_LIST_PACKET_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, TardisAdminListS2CPayload> CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeCollection(payload.entries(), (b, entry) -> entry.write(b));
                buf.writeBoolean(payload.open());
            },
            buf -> new TardisAdminListS2CPayload(buf.readList(b -> TardisAdminEntry.read(b)), buf.readBoolean())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
