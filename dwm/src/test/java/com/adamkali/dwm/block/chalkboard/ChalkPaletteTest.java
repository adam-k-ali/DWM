package com.adamkali.dwm.block.chalkboard;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChalkPaletteTest {
    @Test
    void cleanSlateIsTransparent() {
        assertEquals(0, ChalkPalette.argb(ChalkCanvas.CLEAN) >>> 24);
    }

    @Test
    void everyChalkColourIsOpaqueAndDistinct() {
        Set<Integer> seen = new HashSet<>();
        for (int c = 1; c <= ChalkCanvas.MAX_COLOUR; c++) {
            assertEquals(0xFF, ChalkPalette.argb(c) >>> 24, "colour " + c);
            assertTrue(seen.add(ChalkPalette.argb(c)), "duplicate colour " + c);
        }
    }

    @Test
    void namesCoverEveryColour() {
        for (int c = 0; c <= ChalkCanvas.MAX_COLOUR; c++) {
            assertFalse(ChalkPalette.name(c).isBlank());
        }
    }
}
