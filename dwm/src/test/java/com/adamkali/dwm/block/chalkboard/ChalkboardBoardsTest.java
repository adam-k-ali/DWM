package com.adamkali.dwm.block.chalkboard;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChalkboardBoardsTest {
    private static final BlockPos ORIGIN = new BlockPos(10, 64, 10);

    @Test
    void boardsOnANorthSouthWallAreAdjacentAlongXAndY() {
        for (Direction facing : new Direction[] {Direction.NORTH, Direction.SOUTH}) {
            assertTrue(ChalkboardBoards.adjacentOnWall(facing, ORIGIN, ORIGIN.east()), "right " + facing);
            assertTrue(ChalkboardBoards.adjacentOnWall(facing, ORIGIN, ORIGIN.west()), "left " + facing);
            assertTrue(ChalkboardBoards.adjacentOnWall(facing, ORIGIN, ORIGIN.above()), "above " + facing);
            assertTrue(ChalkboardBoards.adjacentOnWall(facing, ORIGIN, ORIGIN.below()), "below " + facing);
            assertFalse(ChalkboardBoards.adjacentOnWall(facing, ORIGIN, ORIGIN.north()), "in front " + facing);
            assertFalse(ChalkboardBoards.adjacentOnWall(facing, ORIGIN, ORIGIN.south()), "behind " + facing);
        }
    }

    @Test
    void boardsOnAnEastWestWallAreAdjacentAlongZAndY() {
        for (Direction facing : new Direction[] {Direction.EAST, Direction.WEST}) {
            assertTrue(ChalkboardBoards.adjacentOnWall(facing, ORIGIN, ORIGIN.north()));
            assertTrue(ChalkboardBoards.adjacentOnWall(facing, ORIGIN, ORIGIN.south()));
            assertTrue(ChalkboardBoards.adjacentOnWall(facing, ORIGIN, ORIGIN.above()));
            assertFalse(ChalkboardBoards.adjacentOnWall(facing, ORIGIN, ORIGIN.east()));
            assertFalse(ChalkboardBoards.adjacentOnWall(facing, ORIGIN, ORIGIN.west()));
        }
    }

    @Test
    void diagonalsAndFarBoardsAreNotAdjacent() {
        assertFalse(ChalkboardBoards.adjacentOnWall(Direction.NORTH, ORIGIN, ORIGIN.east().above()));
        assertFalse(ChalkboardBoards.adjacentOnWall(Direction.NORTH, ORIGIN, ORIGIN.east(2)));
        assertFalse(ChalkboardBoards.adjacentOnWall(Direction.NORTH, ORIGIN, ORIGIN));
    }

    @Test
    void aVerticalFacingHasNoWallPlane() {
        assertFalse(ChalkboardBoards.adjacentOnWall(Direction.UP, ORIGIN, ORIGIN.east()));
    }
}
