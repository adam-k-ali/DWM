package com.adamkali.dwm.gui;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChalkboardScreenTest {
    @Test
    void canvasIndexMapsScreenPixelsToCanvasPixels() {
        assertEquals(0, ChalkboardScreen.canvasIndex(100, 100, 4, 64));
        assertEquals(0, ChalkboardScreen.canvasIndex(103.9, 100, 4, 64));
        assertEquals(1, ChalkboardScreen.canvasIndex(104, 100, 4, 64));
        assertEquals(63, ChalkboardScreen.canvasIndex(100 + 64 * 4 - 0.1, 100, 4, 64));
        assertEquals(191, ChalkboardScreen.canvasIndex(100 + 192 * 2 - 0.1, 100, 2, 192), "a three-board-wide wall");
    }

    @Test
    void canvasIndexRefusesOutsideTheCanvas() {
        assertEquals(-1, ChalkboardScreen.canvasIndex(99.9, 100, 4, 64));
        assertEquals(-1, ChalkboardScreen.canvasIndex(100 + 64 * 4, 100, 4, 64));
        assertEquals(-1, ChalkboardScreen.canvasIndex(100 + 192 * 2, 100, 2, 192));
    }

    @Test
    void scaleShrinksToFitSmallWindowsButNeverBelowOne() {
        // One board: height decides.
        assertEquals(4, ChalkboardScreen.scaleFor(1000, 400, 1, 1));
        assertEquals(2, ChalkboardScreen.scaleFor(427, 240, 1, 1));
        // The widest and tallest wall (3x2) at a 427x240 window is drawn at one screen pixel per canvas pixel.
        assertEquals(1, ChalkboardScreen.scaleFor(427, 240, 3, 2));
        // A roomy window lets a 3x2 wall scale up; width and height both count.
        assertEquals(3, ChalkboardScreen.scaleFor(960, 540, 3, 2));
        assertEquals(2, ChalkboardScreen.scaleFor(700, 540, 3, 2), "width-limited");
        assertEquals(1, ChalkboardScreen.scaleFor(100, 100, 3, 2));
    }

    @Test
    void closingSavesOnlyAChangedDrawingAndNeverAfterCancel() {
        List<byte[]> opened = List.of(new byte[] {1, 2, 3}, new byte[] {4});
        List<byte[]> changed = List.of(new byte[] {1, 2, 3}, new byte[] {5});
        assertTrue(ChalkboardScreen.shouldSave(changed, opened, false));
        assertFalse(ChalkboardScreen.shouldSave(List.of(new byte[] {1, 2, 3}, new byte[] {4}), opened, false));
        assertFalse(ChalkboardScreen.shouldSave(changed, opened, true));
    }
}
