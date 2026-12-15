package com.adamkali.dwm.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** The player closed the chalkboard screen: the server releases that board's drawing lock. */
public record CloseChalkboardC2SPayload(BlockPos pos) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<CloseChalkboardC2SPayload> ID =
            new CustomPacketPayload.Type<>(DWMPacketIds.CLOSE_CHALKBOARD_PACKET_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, CloseChalkboardC2SPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, CloseChalkboardC2SPayload::pos,
            CloseChalkboardC2SPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
