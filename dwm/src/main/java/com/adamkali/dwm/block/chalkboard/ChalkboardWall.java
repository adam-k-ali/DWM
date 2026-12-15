package com.adamkali.dwm.block.chalkboard;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * Pure geometry for chalkboards joined on one wall. Boards of the same facing that touch left, right, above or
 * below form a <em>wall</em>: the largest filled rectangle around the board a player used, no more than
 * {@value #MAX_COLUMNS} wide and {@value #MAX_ROWS} tall. A wall opens in one screen as a single canvas.
 *
 * <p>Boards in a wall are numbered row by row from the top left: {@code index = row * columns + column}.
 */
public final class ChalkboardWall {
    public static final int MAX_COLUMNS = 3;
    public static final int MAX_ROWS = 2;
    public static final int MAX_BOARDS = MAX_COLUMNS * MAX_ROWS;

    private ChalkboardWall() {
    }

    /**
     * A rectangle of boards, as offsets from the board that was used (which is at column 0, row 0): columns grow
     * to the player's right, rows grow downward, so {@code minColumn} and {@code minRow} are zero or negative.
     */
    public record Rect(int minColumn, int minRow, int columns, int rows) {
    }

    /**
     * The wall around the used board. {@code isBoard(column, row)} says whether a joined board sits at that offset
     * (the used board itself, at 0,0, is always assumed to be one). Picks the largest filled rectangle that
     * contains the used board and fits the cap; on a tie the wider one, then the one that puts the used board
     * furthest left and top, so the answer never depends on iteration luck.
     */
    public static Rect find(BiPredicate<Integer, Integer> isBoard) {
        Rect best = new Rect(0, 0, 1, 1);
        for (int columns = 1; columns <= MAX_COLUMNS; columns++) {
            for (int rows = 1; rows <= MAX_ROWS; rows++) {
                for (int inColumn = 0; inColumn < columns; inColumn++) {
                    for (int inRow = 0; inRow < rows; inRow++) {
                        Rect candidate = new Rect(-inColumn, -inRow, columns, rows);
                        if (!filled(candidate, isBoard)) {
                            continue;
                        }
                        int area = columns * rows;
                        int bestArea = best.columns() * best.rows();
                        if (area > bestArea || (area == bestArea && columns > best.columns())) {
                            best = candidate;
                        }
                    }
                }
            }
        }
        return best;
    }

    private static boolean filled(Rect rect, BiPredicate<Integer, Integer> isBoard) {
        for (int row = 0; row < rect.rows(); row++) {
            for (int column = 0; column < rect.columns(); column++) {
                int c = rect.minColumn() + column;
                int r = rect.minRow() + row;
                if ((c != 0 || r != 0) && !isBoard.test(c, r)) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Where a wall sits in the world: its top-left board, the direction "right" runs, and its size. */
    public record Layout(BlockPos origin, Direction across, int columns, int rows) {
        /** The layout of {@code rect} around {@code used}, for boards that face {@code facing}. */
        public static Layout of(BlockPos used, Direction facing, Rect rect) {
            Direction across = facing.getClockWise();
            BlockPos origin = used.relative(across, rect.minColumn()).relative(Direction.DOWN, rect.minRow());
            return new Layout(origin, across, rect.columns(), rect.rows());
        }

        /** A wall of one board: used for easels and anything that does not join. */
        public static Layout single(BlockPos pos) {
            return new Layout(pos, Direction.EAST, 1, 1);
        }

        public BlockPos at(int column, int row) {
            return origin.relative(across, column).relative(Direction.DOWN, row);
        }

        public int size() {
            return columns * rows;
        }

        /** Every board position, in wall order (row by row from the top left). */
        public List<BlockPos> positions() {
            List<BlockPos> out = new ArrayList<>(size());
            for (int row = 0; row < rows; row++) {
                for (int column = 0; column < columns; column++) {
                    out.add(at(column, row));
                }
            }
            return out;
        }
    }

    /** True when {@code columns} x {@code rows} is a wall size the game allows. */
    public static boolean validSize(int columns, int rows) {
        return columns >= 1 && columns <= MAX_COLUMNS && rows >= 1 && rows <= MAX_ROWS;
    }

    /** Value equality for lists of packed canvases (arrays compare by identity otherwise). */
    public static boolean sameCanvases(List<byte[]> a, List<byte[]> b) {
        if (a.size() != b.size()) {
            return false;
        }
        for (int i = 0; i < a.size(); i++) {
            if (!Arrays.equals(a.get(i), b.get(i))) {
                return false;
            }
        }
        return true;
    }

    public static int hashCanvases(List<byte[]> canvases) {
        int hash = 1;
        for (byte[] canvas : canvases) {
            hash = 31 * hash + Arrays.hashCode(canvas);
        }
        return hash;
    }
}
