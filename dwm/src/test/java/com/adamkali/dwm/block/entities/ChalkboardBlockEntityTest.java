package com.adamkali.dwm.block.entities;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.chalkboard.ChalkCanvas;
import com.adamkali.dwm.block.chalkboard.ChalkboardSaveRules;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChalkboardBlockEntityTest {
    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    private static ChalkboardBlockEntity board() {
        return new ChalkboardBlockEntity(BlockPos.ZERO, DWMBlocks.TOYOTA_CHALKBOARD.defaultBlockState());
    }

    private static byte[] drawing() {
        ChalkCanvas canvas = new ChalkCanvas();
        canvas.line(0, 0, 63, 63, 2, 3);
        canvas.stamp(10, 50, 3, 7);
        return canvas.toBytes();
    }

    @Test
    void newBoardIsBlankAtRevisionZero() {
        ChalkboardBlockEntity board = board();
        assertTrue(ChalkCanvas.fromBytes(board.canvas()).isBlank());
        assertEquals(0, board.revision());
    }

    @Test
    void setCanvasStoresACopyAndBumpsTheRevision() {
        ChalkboardBlockEntity board = board();
        byte[] packed = drawing();
        board.setCanvas(packed);
        packed[0] = 0x77;
        assertNotEquals(0x77, board.canvas()[0], "the board must not alias the caller's array");
        board.canvas()[0] = 0x55;
        assertNotEquals(0x55, board.canvas()[0], "canvas() must hand out a copy");
        assertEquals(1, board.revision());
        board.setCanvas(drawing());
        assertEquals(2, board.revision());
    }

    @Test
    void setCanvasRefusesAnInvalidCanvas() {
        assertThrows(IllegalArgumentException.class, () -> board().setCanvas(new byte[10]));
        byte[] bad = new byte[ChalkCanvas.PACKED_BYTES];
        bad[0] = (byte) 0x8F;
        assertThrows(IllegalArgumentException.class, () -> board().setCanvas(bad));
    }

    @Test
    void integerPackingRoundTripsAnyCanvas() {
        byte[] packed = drawing();
        List<Integer> ints = ChalkboardBlockEntity.toInts(packed);
        assertEquals(ChalkCanvas.PACKED_BYTES / 4, ints.size());
        assertArrayEquals(packed, ChalkboardBlockEntity.fromInts(ints));
    }

    @Test
    void integerPackingRefusesAWrongLength() {
        assertNull(ChalkboardBlockEntity.fromInts(List.of(1, 2, 3)));
    }

    @Test
    void lockIsOnlyReleasedByItsOwner() {
        ChalkboardBlockEntity board = board();
        UUID owner = UUID.randomUUID();
        board.acquireLock(owner, 100);
        board.releaseLock(UUID.randomUUID());
        assertEquals(new ChalkboardSaveRules.Lock(owner, 100), board.lock());
        board.releaseLock(owner);
        assertNull(board.lock());
    }

    @Test
    void saveTimesArePerPlayerAndStartLongAgo() {
        ChalkboardBlockEntity board = board();
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        assertTrue(0 - board.lastSaveTick(a) >= ChalkboardSaveRules.MIN_TICKS_BETWEEN_SAVES);
        board.recordSave(a, 40);
        assertEquals(40, board.lastSaveTick(a));
        assertNotEquals(40, board.lastSaveTick(b));
    }
}
