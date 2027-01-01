package com.adamkali.dwm.network;

import com.adamkali.dwm.tardis.interior.ConsoleRoomType;
import java.util.UUID;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Asks the server to replace the TARDIS's console room with the {@link ConsoleRoomType} named {@code roomId}. Both
 * fields are untrusted; the server refuses an unknown id rather than falling back to a default room.
 */
public record ChangeConsoleRoomC2SPayload(UUID tardisId, String roomId) implements CustomPacketPayload {
    private static final int MAX_ID_LENGTH = 64;

    public static final CustomPacketPayload.Type<ChangeConsoleRoomC2SPayload> ID =
            new CustomPacketPayload.Type<>(DWMPacketIds.CHANGE_CONSOLE_ROOM_PACKET_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, ChangeConsoleRoomC2SPayload> CODEC = StreamCodec.composite(
            DWMPacketCodecs.UUID_PACKET_CODEC, ChangeConsoleRoomC2SPayload::tardisId,
            ByteBufCodecs.stringUtf8(MAX_ID_LENGTH), ChangeConsoleRoomC2SPayload::roomId,
            ChangeConsoleRoomC2SPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
