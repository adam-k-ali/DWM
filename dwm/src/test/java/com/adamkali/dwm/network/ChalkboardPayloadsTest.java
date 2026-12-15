package com.adamkali.dwm.network;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.block.chalkboard.ChalkCanvas;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChalkboardPayloadsTest {
    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    private static byte[] drawing() {
        ChalkCanvas canvas = new ChalkCanvas();
        canvas.line(3, 3, 40, 22, 2, 5);
        return canvas.toBytes();
    }

    private static List<byte[]> wall(int boards) {
        List<byte[]> out = new ArrayList<>();
        for (int i = 0; i < boards; i++) {
            out.add(drawing());
        }
        return out;
    }

    @Test
    void openScreenRoundTripsForASingleBoardAndAFullWall() {
        for (int[] size : new int[][] {{1, 1}, {2, 1}, {3, 2}}) {
            OpenChalkboardScreen payload = new OpenChalkboardScreen(new BlockPos(12, -4, 900), size[0], size[1], wall(size[0] * size[1]));
            OpenChalkboardScreen decoded = roundTrip(OpenChalkboardScreen.CODEC, payload);
            assertEquals(payload, decoded);
            assertEquals(payload.hashCode(), decoded.hashCode());
            assertEquals(OpenChalkboardScreen.ID, decoded.type());
        }
    }

    @Test
    void saveRoundTrips() {
        SaveChalkboardC2SPayload payload = new SaveChalkboardC2SPayload(new BlockPos(12, -4, 900), 3, 2, wall(6));
        SaveChalkboardC2SPayload decoded = roundTrip(SaveChalkboardC2SPayload.CODEC, payload);
        assertEquals(payload, decoded);
        assertEquals(SaveChalkboardC2SPayload.ID, decoded.type());
    }

    @Test
    void payloadsRefuseASizeOverTheCapOrACountThatDisagrees() {
        assertThrows(IllegalArgumentException.class, () -> new SaveChalkboardC2SPayload(BlockPos.ZERO, 4, 1, wall(4)));
        assertThrows(IllegalArgumentException.class, () -> new SaveChalkboardC2SPayload(BlockPos.ZERO, 1, 3, wall(3)));
        assertThrows(IllegalArgumentException.class, () -> new SaveChalkboardC2SPayload(BlockPos.ZERO, 2, 2, wall(3)));
        assertThrows(IllegalArgumentException.class, () -> new OpenChalkboardScreen(BlockPos.ZERO, 2, 1, wall(1)));
    }

    @Test
    void closeRoundTrips() {
        CloseChalkboardC2SPayload payload = new CloseChalkboardC2SPayload(new BlockPos(1, 2, 3));
        assertEquals(payload, roundTrip(CloseChalkboardC2SPayload.CODEC, payload));
        assertEquals(CloseChalkboardC2SPayload.ID, payload.type());
    }

    @Test
    void codecRefusesAnOversizedCanvasOnBothSides() {
        SaveChalkboardC2SPayload big = new SaveChalkboardC2SPayload(BlockPos.ZERO, 1, 1, List.of(new byte[ChalkCanvas.PACKED_BYTES + 1]));
        RegistryFriendlyByteBuf out = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        assertThrows(RuntimeException.class, () -> SaveChalkboardC2SPayload.CODEC.encode(out, big));

        // A hostile client writes the oversized array by hand.
        RegistryFriendlyByteBuf in = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        BlockPos.STREAM_CODEC.encode(in, BlockPos.ZERO);
        in.writeVarInt(1);
        in.writeVarInt(1);
        in.writeVarInt(1);
        in.writeVarInt(ChalkCanvas.PACKED_BYTES + 1);
        in.writeBytes(new byte[ChalkCanvas.PACKED_BYTES + 1]);
        assertThrows(RuntimeException.class, () -> SaveChalkboardC2SPayload.CODEC.decode(in));
    }

    @Test
    void codecRefusesTooManyBoardsOnTheWire() {
        // A hostile client claims a 3x2 wall but sends seven boards.
        RegistryFriendlyByteBuf in = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        BlockPos.STREAM_CODEC.encode(in, BlockPos.ZERO);
        in.writeVarInt(3);
        in.writeVarInt(2);
        in.writeVarInt(7);
        for (int i = 0; i < 7; i++) {
            in.writeVarInt(ChalkCanvas.PACKED_BYTES);
            in.writeBytes(new byte[ChalkCanvas.PACKED_BYTES]);
        }
        assertThrows(RuntimeException.class, () -> SaveChalkboardC2SPayload.CODEC.decode(in));
    }

    @Test
    void idsAreDistinctAndNamespaced() {
        assertEquals("dwm:open_chalkboard_screen", DWMPacketIds.OPEN_CHALKBOARD_SCREEN_ID.toString());
        assertEquals("dwm:save_chalkboard", DWMPacketIds.SAVE_CHALKBOARD_PACKET_ID.toString());
        assertEquals("dwm:close_chalkboard", DWMPacketIds.CLOSE_CHALKBOARD_PACKET_ID.toString());
    }

    private static <T> T roundTrip(StreamCodec<RegistryFriendlyByteBuf, T> codec, T value) {
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        codec.encode(buf, value);
        T decoded = codec.decode(buf);
        assertEquals(0, buf.readableBytes(), "codec left unread bytes");
        return decoded;
    }
}
