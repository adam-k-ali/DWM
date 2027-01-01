package com.adamkali.dwm.block.chalkboard;

/** The eight chalk colours as ARGB. Index 0 is clean slate: fully transparent so the board shows through. */
public final class ChalkPalette {
    private static final int[] ARGB = {
            0x00000000, 0xFF4B5A53, 0xFFEFECE2, 0xFFF1DF7A, 0xFFF0A3C0, 0xFF9CC9EF, 0xFFA6DC9C, 0xFFFFB070,
    };
    private static final String[] NAMES = {"clean", "dust", "white", "yellow", "pink", "blue", "green", "orange"};

    private ChalkPalette() {
    }

    public static int argb(int colour) {
        return ARGB[Math.floorMod(colour, ChalkCanvas.MAX_COLOUR + 1)];
    }

    public static String name(int colour) {
        return NAMES[Math.floorMod(colour, ChalkCanvas.MAX_COLOUR + 1)];
    }
}
