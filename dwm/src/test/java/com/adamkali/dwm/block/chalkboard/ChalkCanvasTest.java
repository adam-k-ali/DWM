package com.adamkali.dwm.block.chalkboard;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChalkCanvasTest {
    @Test
    void newCanvasIsBlank() {
        ChalkCanvas canvas = new ChalkCanvas();
        assertTrue(canvas.isBlank());
        assertEquals(ChalkCanvas.CLEAN, canvas.get(10, 10));
        assertEquals(2048, canvas.toBytes().length);
    }

    @Test
    void outOfBoundsReadsCleanAndWritesAreIgnored() {
        ChalkCanvas canvas = new ChalkCanvas();
        canvas.set(-1, 0, 3);
        canvas.set(64, 0, 3);
        canvas.set(0, 64, 3);
        assertTrue(canvas.isBlank());
        assertEquals(ChalkCanvas.CLEAN, canvas.get(-5, 99));
    }

    @Test
    void rejectsColoursOutsideThePalette() {
        ChalkCanvas canvas = new ChalkCanvas();
        assertThrows(IllegalArgumentException.class, () -> canvas.set(0, 0, 8));
        assertThrows(IllegalArgumentException.class, () -> canvas.set(0, 0, -1));
    }

    @Test
    void evenXPixelIsTheLowNibble() {
        ChalkCanvas canvas = new ChalkCanvas();
        canvas.set(0, 0, 5);
        canvas.set(1, 0, 3);
        byte first = canvas.toBytes()[0];
        assertEquals(5, first & 0x0F);
        assertEquals(3, (first >> 4) & 0x0F);
    }

    @Test
    void packingRoundTripsEveryPixel() {
        ChalkCanvas canvas = new ChalkCanvas();
        for (int y = 0; y < ChalkCanvas.SIZE; y++) {
            for (int x = 0; x < ChalkCanvas.SIZE; x++) {
                canvas.set(x, y, (x * 3 + y * 5) % 8);
            }
        }
        assertEquals(canvas, ChalkCanvas.fromBytes(canvas.toBytes()));
    }

    @Test
    void fromBytesRejectsWrongLengthAndBadNibbles() {
        assertFalse(ChalkCanvas.isValidPacked(null));
        assertFalse(ChalkCanvas.isValidPacked(new byte[2047]));
        assertFalse(ChalkCanvas.isValidPacked(new byte[2049]));
        byte[] low = new byte[ChalkCanvas.PACKED_BYTES];
        low[7] = 0x08;
        byte[] high = new byte[ChalkCanvas.PACKED_BYTES];
        high[7] = (byte) 0x80;
        assertFalse(ChalkCanvas.isValidPacked(low));
        assertFalse(ChalkCanvas.isValidPacked(high));
        assertThrows(IllegalArgumentException.class, () -> ChalkCanvas.fromBytes(low));
        assertTrue(ChalkCanvas.isValidPacked(new byte[ChalkCanvas.PACKED_BYTES]));
    }

    @Test
    void stampCoversTheBrushSquare() {
        ChalkCanvas canvas = new ChalkCanvas();
        canvas.stamp(10, 10, 3, 2);
        for (int y = 9; y <= 11; y++) {
            for (int x = 9; x <= 11; x++) {
                assertEquals(2, canvas.get(x, y));
            }
        }
        assertEquals(0, canvas.get(12, 10));
        ChalkCanvas single = new ChalkCanvas();
        single.stamp(4, 4, 1, 6);
        assertEquals(6, single.get(4, 4));
        assertEquals(0, single.get(5, 4));
        assertThrows(IllegalArgumentException.class, () -> single.stamp(0, 0, 0, 1));
    }

    @Test
    void lineIsInclusiveAndConnected() {
        ChalkCanvas canvas = new ChalkCanvas();
        canvas.line(2, 2, 12, 7, 1, 4);
        assertEquals(4, canvas.get(2, 2));
        assertEquals(4, canvas.get(12, 7));
        for (int x = 2; x <= 12; x++) {
            boolean any = false;
            for (int y = 2; y <= 7; y++) {
                any |= canvas.get(x, y) == 4;
            }
            assertTrue(any, "gap at x=" + x);
        }
    }

    @Test
    void lineWorksBackwardsAndClipsAtTheEdge() {
        ChalkCanvas canvas = new ChalkCanvas();
        canvas.line(70, 5, 60, 5, 1, 7);
        assertEquals(7, canvas.get(63, 5));
        assertEquals(7, canvas.get(60, 5));
    }

    @Test
    void clearAndCopyAreIndependent() {
        ChalkCanvas canvas = new ChalkCanvas();
        canvas.set(1, 1, 2);
        ChalkCanvas copy = canvas.copy();
        canvas.clear();
        assertTrue(canvas.isBlank());
        assertEquals(2, copy.get(1, 1));
    }
}
