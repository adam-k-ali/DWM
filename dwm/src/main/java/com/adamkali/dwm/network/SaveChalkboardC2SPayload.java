package com.adamkali.dwm.network;

import com.adamkali.dwm.block.chalkboard.ChalkCanvas;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Saves the drawing on the board at {@code pos}. {@code next}, when present, names an adjoining board to move on
 * to. Every field is untrusted; the server checks them with {@code ChalkboardSaveRules}.
 */
public record SaveChalkboardC2SPayload(BlockPos pos, byte[] canvas, Optional<BlockPos> next)
        implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SaveChalkboardC2SPayload> ID =
            new CustomPacketPayload.Type<>(DWMPacketIds.SAVE_CHALKBOARD_PACKET_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, SaveChalkboardC2SPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, SaveChalkboardC2SPayload::pos,
            ByteBufCodecs.byteArray(ChalkCanvas.PACKED_BYTES), SaveChalkboardC2SPayload::canvas,
            ByteBufCodecs.optional(BlockPos.STREAM_CODEC), SaveChalkboardC2SPayload::next,
            SaveChalkboardC2SPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof SaveChalkboardC2SPayload o
                && pos.equals(o.pos) && next.equals(o.next) && Arrays.equals(canvas, o.canvas);
    }

    @Override
    public int hashCode() {
        return 31 * (31 * pos.hashCode() + next.hashCode()) + Arrays.hashCode(canvas);
    }
}
