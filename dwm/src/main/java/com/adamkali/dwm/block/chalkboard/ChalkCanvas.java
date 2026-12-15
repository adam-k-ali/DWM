package com.adamkali.dwm.block.chalkboard;

import java.util.Arrays;

/**
 * A chalkboard drawing: {@value #SIZE} x {@value #SIZE} pixels, each a colour index {@code 0..7}
 * ({@link #CLEAN} = bare slate). Pure data with no Minecraft dependency, so the server, the client screen and the
 * renderer share one definition.
 *
 * <p>Wire/NBT form: {@value #PACKED_BYTES} bytes, two pixels per byte, the even-x pixel in the low nibble.
 */
public final class ChalkCanvas {
    public static final int SIZE = 64;
    public static final int PIXELS = SIZE * SIZE;
    public static final int PACKED_BYTES = PIXELS / 2;
    public static final int CLEAN = 0;
    /** Highest valid colour index (clean, dust and six chalk colours). */
    public static final int MAX_COLOUR = 7;

    private final byte[] pixels;

    public ChalkCanvas() {
        this.pixels = new byte[PIXELS];
    }

    private ChalkCanvas(byte[] pixels) {
        this.pixels = pixels;
    }

    public ChalkCanvas copy() {
        return new ChalkCanvas(pixels.clone());
    }

    public static boolean inBounds(int x, int y) {
        return x >= 0 && y >= 0 && x < SIZE && y < SIZE;
    }

    /** Colour at {@code (x, y)}, or {@link #CLEAN} outside the board. */
    public int get(int x, int y) {
        return inBounds(x, y) ? pixels[y * SIZE + x] : CLEAN;
    }

    /** Sets a pixel; writes outside the board are ignored. @throws IllegalArgumentException on a bad colour. */
    public void set(int x, int y, int colour) {
        checkColour(colour);
        if (inBounds(x, y)) {
            pixels[y * SIZE + x] = (byte) colour;
        }
    }

    public void clear() {
        Arrays.fill(pixels, (byte) CLEAN);
    }

    public boolean isBlank() {
        for (byte pixel : pixels) {
            if (pixel != CLEAN) {
                return false;
            }
        }
        return true;
    }

    /** Fills the square brush of side {@code size} centred (rounding down) on {@code (cx, cy)}. */
    public void stamp(int cx, int cy, int size, int colour) {
        checkColour(colour);
        if (size < 1) {
            throw new IllegalArgumentException("brush size must be >= 1");
        }
        int from = -((size - 1) / 2);
        for (int dy = 0; dy < size; dy++) {
            for (int dx = 0; dx < size; dx++) {
                set(cx + from + dx, cy + from + dy, colour);
            }
        }
    }

    /** Draws a Bresenham line of brush stamps from {@code (x0, y0)} to {@code (x1, y1)}, inclusive. */
    public void line(int x0, int y0, int x1, int y1, int size, int colour) {
        int dx = Math.abs(x1 - x0);
        int dy = -Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx + dy;
        int x = x0;
        int y = y0;
        while (true) {
            stamp(x, y, size, colour);
            if (x == x1 && y == y1) {
                return;
            }
            int e2 = 2 * err;
            if (e2 >= dy) {
                err += dy;
                x += sx;
            }
            if (e2 <= dx) {
                err += dx;
                y += sy;
            }
        }
    }

    /** The packed {@value #PACKED_BYTES}-byte form. */
    public byte[] toBytes() {
        byte[] packed = new byte[PACKED_BYTES];
        for (int i = 0; i < PACKED_BYTES; i++) {
            packed[i] = (byte) (pixels[2 * i] | (pixels[2 * i + 1] << 4));
        }
        return packed;
    }

    /** True when {@code packed} is exactly {@value #PACKED_BYTES} bytes and every nibble is {@code 0..7}. */
    public static boolean isValidPacked(byte[] packed) {
        if (packed == null || packed.length != PACKED_BYTES) {
            return false;
        }
        for (byte b : packed) {
            if ((b & 0x08) != 0 || (b & 0x80) != 0) {
                return false;
            }
        }
        return true;
    }

    /** @throws IllegalArgumentException when {@link #isValidPacked} is false */
    public static ChalkCanvas fromBytes(byte[] packed) {
        if (!isValidPacked(packed)) {
            throw new IllegalArgumentException("not a valid packed chalk canvas");
        }
        byte[] pixels = new byte[PIXELS];
        for (int i = 0; i < PACKED_BYTES; i++) {
            pixels[2 * i] = (byte) (packed[i] & 0x0F);
            pixels[2 * i + 1] = (byte) ((packed[i] >> 4) & 0x0F);
        }
        return new ChalkCanvas(pixels);
    }

    private static void checkColour(int colour) {
        if (colour < 0 || colour > MAX_COLOUR) {
            throw new IllegalArgumentException("colour out of range: " + colour);
        }
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ChalkCanvas canvas && Arrays.equals(pixels, canvas.pixels);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(pixels);
    }
}
