package com.adamkali.dwm.gui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChalkboardScreenTest {
    @Test
    void canvasIndexMapsScreenPixelsToCanvasPixels() {
        assertEquals(0, ChalkboardScreen.canvasIndex(100, 100, 4));
        assertEquals(0, ChalkboardScreen.canvasIndex(103.9, 100, 4));
        assertEquals(1, ChalkboardScreen.canvasIndex(104, 100, 4));
        assertEquals(63, ChalkboardScreen.canvasIndex(100 + 64 * 4 - 0.1, 100, 4));
    }

    @Test
    void canvasIndexRefusesOutsideTheCanvas() {
        assertEquals(-1, ChalkboardScreen.canvasIndex(99.9, 100, 4));
        assertEquals(-1, ChalkboardScreen.canvasIndex(100 + 64 * 4, 100, 4));
    }

    @Test
    void scaleShrinksToFitSmallWindowsButNeverBelowTwo() {
        assertEquals(4, ChalkboardScreen.scaleFor(400));
        assertEquals(3, ChalkboardScreen.scaleFor(260));
        assertEquals(2, ChalkboardScreen.scaleFor(240));
        assertEquals(2, ChalkboardScreen.scaleFor(100));
    }
}
