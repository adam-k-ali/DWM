package com.adamkali.dwm.block.chalkboard;

import java.util.ArrayList;
import java.util.List;

/**
 * The drawing on a whole wall of joined boards, edited as one canvas: {@code columns * 64} by {@code rows * 64}
 * pixels over {@code columns * rows} {@link ChalkCanvas} boards, so a stroke runs straight across a join. Pure
 * data with no Minecraft dependency. Boards are numbered row by row from the top left, as in {@link ChalkboardWall}.
 */
public final class ChalkWallCanvas {
    private final int columns;
    private final int rows;
    private final ChalkCanvas[] boards;

    public ChalkWallCanvas(int columns, int rows) {
        this(columns, rows, blankBoards(columns, rows));
    }

    private ChalkWallCanvas(int columns, int rows, ChalkCanvas[] boards) {
        if (!ChalkboardWall.validSize(columns, rows)) {
            throw new IllegalArgumentException("not a valid wall size: " + columns + "x" + rows);
        }
        this.columns = columns;
        this.rows = rows;
        this.boards = boards;
    }

    private static ChalkCanvas[] blankBoards(int columns, int rows) {
        if (!ChalkboardWall.validSize(columns, rows)) {
            throw new IllegalArgumentException("not a valid wall size: " + columns + "x" + rows);
        }
        ChalkCanvas[] boards = new ChalkCanvas[columns * rows];
        for (int i = 0; i < boards.length; i++) {
            boards[i] = new ChalkCanvas();
        }
        return boards;
    }

    public int columns() {
        return columns;
    }

    public int rows() {
        return rows;
    }

    /** Width in pixels. */
    public int width() {
        return columns * ChalkCanvas.SIZE;
    }

    /** Height in pixels. */
    public int height() {
        return rows * ChalkCanvas.SIZE;
    }

    public boolean inBounds(int x, int y) {
        return x >= 0 && y >= 0 && x < width() && y < height();
    }

    /** Colour at wall pixel {@code (x, y)}, or {@link ChalkCanvas#CLEAN} outside the wall. */
    public int get(int x, int y) {
        return inBounds(x, y) ? boardAt(x, y).get(x % ChalkCanvas.SIZE, y % ChalkCanvas.SIZE) : ChalkCanvas.CLEAN;
    }

    /** Sets a pixel; writes outside the wall are ignored. @throws IllegalArgumentException on a bad colour. */
    public void set(int x, int y, int colour) {
        if (colour < 0 || colour > ChalkCanvas.MAX_COLOUR) {
            throw new IllegalArgumentException("colour out of range: " + colour);
        }
        if (inBounds(x, y)) {
            boardAt(x, y).set(x % ChalkCanvas.SIZE, y % ChalkCanvas.SIZE, colour);
        }
    }

    private ChalkCanvas boardAt(int x, int y) {
        return boards[(y / ChalkCanvas.SIZE) * columns + x / ChalkCanvas.SIZE];
    }

    public void clear() {
        for (ChalkCanvas board : boards) {
            board.clear();
        }
    }

    /** Fills the square brush of side {@code size} centred (rounding down) on {@code (cx, cy)}. */
    public void stamp(int cx, int cy, int size, int colour) {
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

    /** One packed drawing per board, in wall order. */
    public List<byte[]> toBytes() {
        List<byte[]> out = new ArrayList<>(boards.length);
        for (ChalkCanvas board : boards) {
            out.add(board.toBytes());
        }
        return out;
    }

    /** @throws IllegalArgumentException on a bad size, a wrong number of boards or any invalid packed drawing */
    public static ChalkWallCanvas fromBytes(int columns, int rows, List<byte[]> packed) {
        if (!ChalkboardWall.validSize(columns, rows) || packed.size() != columns * rows) {
            throw new IllegalArgumentException("wall size and board count disagree");
        }
        ChalkCanvas[] boards = new ChalkCanvas[packed.size()];
        for (int i = 0; i < boards.length; i++) {
            boards[i] = ChalkCanvas.fromBytes(packed.get(i));
        }
        return new ChalkWallCanvas(columns, rows, boards);
    }
}
