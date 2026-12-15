package com.adamkali.dwm.network;

import com.adamkali.dwm.block.chalkboard.ChalkCanvas;
import com.adamkali.dwm.block.chalkboard.ChalkboardWall;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Saves the drawing on the wall that holds the board at {@code pos}: {@code columns} x {@code rows} packed
 * drawings, row by row from the top left. Every field is untrusted; the server recomputes the wall from {@code pos}
 * and checks all of it with {@code ChalkboardSaveRules}.
 */
public record SaveChalkboardC2SPayload(BlockPos pos, int columns, int rows, List<byte[]> canvases)
        implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SaveChalkboardC2SPayload> ID =
            new CustomPacketPayload.Type<>(DWMPacketIds.SAVE_CHALKBOARD_PACKET_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, SaveChalkboardC2SPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, SaveChalkboardC2SPayload::pos,
            ByteBufCodecs.VAR_INT, SaveChalkboardC2SPayload::columns,
            ByteBufCodecs.VAR_INT, SaveChalkboardC2SPayload::rows,
            ByteBufCodecs.byteArray(ChalkCanvas.PACKED_BYTES).apply(ByteBufCodecs.list(ChalkboardWall.MAX_BOARDS)),
            SaveChalkboardC2SPayload::canvases,
            SaveChalkboardC2SPayload::new
    );

    public SaveChalkboardC2SPayload {
        if (!ChalkboardWall.validSize(columns, rows) || canvases.size() != columns * rows) {
            throw new IllegalArgumentException("wall size and board count disagree");
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof SaveChalkboardC2SPayload o
                && pos.equals(o.pos) && columns == o.columns && rows == o.rows
                && ChalkboardWall.sameCanvases(canvases, o.canvases);
    }

    @Override
    public int hashCode() {
        return 31 * (31 * (31 * pos.hashCode() + columns) + rows) + ChalkboardWall.hashCanvases(canvases);
    }
}
