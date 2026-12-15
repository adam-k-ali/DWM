package com.adamkali.dwm.block.chalkboard;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/** Pure geometry for chalkboards that sit side by side or stacked on one wall. */
public final class ChalkboardBoards {
    private ChalkboardBoards() {
    }

    /**
     * Whether {@code b} is exactly one block from {@code a} within the wall plane of boards that face
     * {@code facing}: left, right, above or below, never in front of or behind it.
     */
    public static boolean adjacentOnWall(Direction facing, BlockPos a, BlockPos b) {
        BlockPos d = b.subtract(a);
        if (Math.abs(d.getX()) + Math.abs(d.getY()) + Math.abs(d.getZ()) != 1) {
            return false;
        }
        return switch (facing.getAxis()) {
            case X -> d.getX() == 0;
            case Z -> d.getZ() == 0;
            default -> false;
        };
    }
}
