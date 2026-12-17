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
 * Opens the chalkboard drawing screen for the wall that holds the board at {@code pos}: {@code columns} x
 * {@code rows} boards, one packed drawing each, row by row from the top left (see {@link ChalkboardWall}).
 */
public record OpenChalkboardScreen(BlockPos pos, int columns, int rows, List<byte[]> canvases)
        implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<OpenChalkboardScreen> ID =
            new CustomPacketPayload.Type<>(DWMPacketIds.OPEN_CHALKBOARD_SCREEN_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenChalkboardScreen> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, OpenChalkboardScreen::pos,
            ByteBufCodecs.VAR_INT, OpenChalkboardScreen::columns,
            ByteBufCodecs.VAR_INT, OpenChalkboardScreen::rows,
            ByteBufCodecs.byteArray(ChalkCanvas.PACKED_BYTES).apply(ByteBufCodecs.list(ChalkboardWall.MAX_BOARDS)),
            OpenChalkboardScreen::canvases,
            OpenChalkboardScreen::new
    );

    public OpenChalkboardScreen {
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
        return other instanceof OpenChalkboardScreen o
                && pos.equals(o.pos) && columns == o.columns && rows == o.rows
                && ChalkboardWall.sameCanvases(canvases, o.canvases);
    }

    @Override
    public int hashCode() {
        return 31 * (31 * (31 * pos.hashCode() + columns) + rows) + ChalkboardWall.hashCanvases(canvases);
    }
}
