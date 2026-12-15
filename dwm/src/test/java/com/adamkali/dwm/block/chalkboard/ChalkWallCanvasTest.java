package com.adamkali.dwm.block.chalkboard;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChalkWallCanvasTest {
    @Test
    void sizeIsSixtyFourPixelsPerBoard() {
        ChalkWallCanvas wall = new ChalkWallCanvas(3, 2);
        assertEquals(192, wall.width());
        assertEquals(128, wall.height());
        assertEquals(6, wall.toBytes().size());
    }

    @Test
    void aPixelLandsOnTheBoardThatOwnsIt() {
        ChalkWallCanvas wall = new ChalkWallCanvas(2, 2);
        wall.set(70, 5, 3); // second board of the first row, local (6, 5)
        wall.set(3, 100, 4); // first board of the second row, local (3, 36)
        List<byte[]> boards = wall.toBytes();
        assertEquals(3, ChalkCanvas.fromBytes(boards.get(1)).get(6, 5));
        assertEquals(4, ChalkCanvas.fromBytes(boards.get(2)).get(3, 36));
        assertTrue(ChalkCanvas.fromBytes(boards.get(0)).isBlank());
        assertTrue(ChalkCanvas.fromBytes(boards.get(3)).isBlank());
        assertEquals(3, wall.get(70, 5));
    }

    @Test
    void aStrokeRunsStraightAcrossAJoin() {
        ChalkWallCanvas wall = new ChalkWallCanvas(2, 1);
        wall.line(60, 10, 70, 10, 1, 2);
        for (int x = 60; x <= 70; x++) {
            assertEquals(2, wall.get(x, 10), "x=" + x);
        }
        List<byte[]> boards = wall.toBytes();
        assertEquals(2, ChalkCanvas.fromBytes(boards.get(0)).get(63, 10));
        assertEquals(2, ChalkCanvas.fromBytes(boards.get(1)).get(0, 10));
    }

    @Test
    void aBrushStampStraddlesTheSeam() {
        ChalkWallCanvas wall = new ChalkWallCanvas(1, 2);
        wall.stamp(10, 64, 3, 5); // centred on the first row of the lower board
        assertEquals(5, wall.get(10, 63));
        assertEquals(5, wall.get(10, 64));
        assertEquals(5, wall.get(11, 65));
    }

    @Test
    void writesOutsideTheWallAreIgnoredAndBadColoursRefused() {
        ChalkWallCanvas wall = new ChalkWallCanvas(1, 1);
        wall.set(-1, 0, 2);
        wall.set(64, 0, 2);
        assertEquals(0, wall.get(64, 0));
        assertThrows(IllegalArgumentException.class, () -> wall.set(0, 0, 8));
    }

    @Test
    void clearWipesEveryBoard() {
        ChalkWallCanvas wall = new ChalkWallCanvas(2, 1);
        wall.stamp(10, 10, 3, 2);
        wall.stamp(100, 10, 3, 2);
        wall.clear();
        wall.toBytes().forEach(board -> assertTrue(ChalkCanvas.fromBytes(board).isBlank()));
    }

    @Test
    void roundTripsThroughPackedBytes() {
        ChalkWallCanvas wall = new ChalkWallCanvas(3, 2);
        wall.line(5, 5, 180, 120, 2, 6);
        ChalkWallCanvas copy = ChalkWallCanvas.fromBytes(3, 2, wall.toBytes());
        assertTrue(ChalkboardWall.sameCanvases(wall.toBytes(), copy.toBytes()));
        assertEquals(6, copy.get(5, 5));
    }

    @Test
    void refusesAWrongSizeOrCount() {
        assertThrows(IllegalArgumentException.class, () -> new ChalkWallCanvas(4, 1));
        assertThrows(IllegalArgumentException.class, () -> new ChalkWallCanvas(1, 3));
        assertThrows(IllegalArgumentException.class,
                () -> ChalkWallCanvas.fromBytes(2, 1, List.of(new byte[ChalkCanvas.PACKED_BYTES])));
        assertThrows(IllegalArgumentException.class,
                () -> ChalkWallCanvas.fromBytes(1, 1, List.of(new byte[3])));
    }
}
