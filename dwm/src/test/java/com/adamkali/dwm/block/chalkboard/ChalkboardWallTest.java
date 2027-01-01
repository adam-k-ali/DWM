package com.adamkali.dwm.block.chalkboard;

import com.adamkali.dwm.block.chalkboard.ChalkboardWall.Layout;
import com.adamkali.dwm.block.chalkboard.ChalkboardWall.Rect;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChalkboardWallTest {
    /** Boards at the given (column,row) offsets from the used board; the used board (0,0) is implied. */
    private static Rect find(int... cells) {
        Set<Long> boards = new HashSet<>();
        for (int i = 0; i < cells.length; i += 2) {
            boards.add(key(cells[i], cells[i + 1]));
        }
        return ChalkboardWall.find((c, r) -> boards.contains(key(c, r)));
    }

    private static long key(int c, int r) {
        return ((long) c << 32) | (r & 0xFFFFFFFFL);
    }

    @Test
    void aLoneBoardIsAWallOfOne() {
        assertEquals(new Rect(0, 0, 1, 1), find());
    }

    @Test
    void aRowOfThreeJoinsFromAnyBoard() {
        assertEquals(new Rect(0, 0, 3, 1), find(1, 0, 2, 0));
        assertEquals(new Rect(-1, 0, 3, 1), find(-1, 0, 1, 0));
        assertEquals(new Rect(-2, 0, 3, 1), find(-2, 0, -1, 0));
    }

    @Test
    void theLargestWallIsThreeByTwo() {
        assertEquals(new Rect(0, 0, 3, 2), find(1, 0, 2, 0, 0, 1, 1, 1, 2, 1));
    }

    @Test
    void aWallNeverExceedsTheCap() {
        // Four in a row and three stacked: only three wide / two tall are taken.
        assertEquals(3, find(1, 0, 2, 0, 3, 0).columns());
        assertEquals(2, find(0, 1, 0, 2).rows());
        assertEquals(1, find(0, 1, 0, 2).columns());
    }

    @Test
    void anLShapeTakesTheLargestFilledRectangleAroundTheUsedBoard() {
        // Used board at the corner of an L: a 2x1 row or a 1x2 column, the wider (row) wins the tie.
        assertEquals(new Rect(0, 0, 2, 1), find(1, 0, 0, 1));
        // A hole in the middle of a 3x2 leaves only the 2x2 on one side.
        Rect rect = find(1, 0, 0, 1, 1, 1, 2, 0);
        assertEquals(new Rect(0, 0, 2, 2), rect);
    }

    @Test
    void layoutNumbersBoardsRowByRowFromTheTopLeft() {
        // North-facing boards: across runs east (clockwise of north).
        BlockPos used = new BlockPos(10, 64, 10);
        Layout layout = Layout.of(used, Direction.NORTH, new Rect(-1, -1, 2, 2));
        assertEquals(Direction.EAST, layout.across(), "clockwise of north");
        assertEquals(new BlockPos(9, 65, 10), layout.origin(), "one column left, one row up");
        List<BlockPos> positions = layout.positions();
        assertEquals(4, positions.size());
        assertEquals(new BlockPos(9, 65, 10), positions.get(0));
        assertEquals(new BlockPos(10, 65, 10), positions.get(1));
        assertEquals(new BlockPos(9, 64, 10), positions.get(2));
        assertEquals(new BlockPos(10, 64, 10), positions.get(3));
        assertEquals(used, layout.at(1, 1), "the used board is the bottom right of this wall");
    }

    @Test
    void validSizeMatchesTheCap() {
        assertTrue(ChalkboardWall.validSize(3, 2));
        assertTrue(ChalkboardWall.validSize(1, 1));
        assertFalse(ChalkboardWall.validSize(4, 1));
        assertFalse(ChalkboardWall.validSize(1, 3));
        assertFalse(ChalkboardWall.validSize(0, 1));
    }

    @Test
    void canvasListsCompareByValue() {
        assertTrue(ChalkboardWall.sameCanvases(List.of(new byte[] {1, 2}), List.of(new byte[] {1, 2})));
        assertFalse(ChalkboardWall.sameCanvases(List.of(new byte[] {1, 2}), List.of(new byte[] {1, 3})));
        assertFalse(ChalkboardWall.sameCanvases(List.of(new byte[] {1}), List.of(new byte[] {1}, new byte[] {1})));
        assertEquals(ChalkboardWall.hashCanvases(List.of(new byte[] {1, 2})), ChalkboardWall.hashCanvases(List.of(new byte[] {1, 2})));
    }
}
