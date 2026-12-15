package com.adamkali.dwm.network;

import com.adamkali.dwm.block.chalkboard.ChalkCanvas;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Opens the chalkboard drawing screen for the board at {@code pos} with its current packed drawing. */
public record OpenChalkboardScreen(BlockPos pos, byte[] canvas, int revision) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<OpenChalkboardScreen> ID =
            new CustomPacketPayload.Type<>(DWMPacketIds.OPEN_CHALKBOARD_SCREEN_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenChalkboardScreen> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, OpenChalkboardScreen::pos,
            ByteBufCodecs.byteArray(ChalkCanvas.PACKED_BYTES), OpenChalkboardScreen::canvas,
            ByteBufCodecs.VAR_INT, OpenChalkboardScreen::revision,
            OpenChalkboardScreen::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof OpenChalkboardScreen o
                && pos.equals(o.pos) && revision == o.revision && Arrays.equals(canvas, o.canvas);
    }

    @Override
    public int hashCode() {
        return 31 * (31 * pos.hashCode() + revision) + Arrays.hashCode(canvas);
    }
}
