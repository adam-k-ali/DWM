package com.adamkali.dwm.block;

import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Collision/outline shapes for the Toyota hallway blocks, for {@code facing=north}. The hallway is one cross-section in
 * pixels, as (half-width from the centre line, height above the floor); walls and frame jambs stand in the block columns
 * 32..48 px out. The slopes are approximated in 4 px steps. {@code tools/toyota_hall/gen_assets.py} builds the block
 * models from the same two profiles, for {@code facing=south}, so boxes here are turned half a circle.
 */
public final class ToyotaHallShapes {
    /** Height in blocks of a wall or jamb. */
    public static final int ROWS = 4;
    /** Front plane of the punched doorway frame and of the thinner plain rib, in model z (the back is 16). */
    public static final int DOOR_FRAME_FRONT = 8;
    public static final int RIB_FRONT = 10;

    private static final double[][] FRAME = {{20, 0}, {26, 20}, {17, 48}, {13, 53.5}, {8, 55}, {0, 55}};
    private static final double[][] WALL = {{30, 0}, {38, 20}, {28, 52}, {20.8, 64}};
    private static final int STEP = 4;

    private ToyotaHallShapes() {
    }

    /** One block of the angled wall, kept inside its own block; only the top of the slope overhangs, above head height. */
    public static VoxelShape wall(int row) {
        VoxelShape shape = Shapes.empty();
        for (int y = 0; y < 16; y += STEP) {
            double depth = Math.max(32, widthAt(WALL, row * 16 + y + STEP / 2.0)) - 32;
            shape = Shapes.or(shape, fromSouth(0, y, depth, 16, y + STEP, 16));
        }
        return shape;
    }

    /** One block of a frame: a jamb (wall panel plus the frame reaching into the opening) or a header (ceiling plus the arch hanging from it). */
    public static VoxelShape frame(ToyotaHallFrameBlock.Part part, int front) {
        VoxelShape shape = part.isHeader() ? Shapes.block() : Shapes.empty();
        for (int y = 0; y < 16; y += STEP) {
            if (part.isHeader()) {
                // Header blocks sit above the opening; the arch hangs 48..64 px up, one block below them.
                int inner = part.index() == 0 || part.index() == 3 ? 16 : 0;
                double from = Math.max(inner, widthAt(FRAME, 48 + y + STEP / 2.0));
                if (from < inner + 16) {
                    shape = Shapes.or(shape, across(part, from - inner, 16, y - 16, front));
                }
                continue;
            }
            double height = part.index() * 16 + y + STEP / 2.0;
            shape = Shapes.or(shape, across(part, Math.max(32, widthAt(WALL, height)) - 32, 16, y, 0));
            if (part.index() < ROWS - 1) {
                shape = Shapes.or(shape, across(part, widthAt(FRAME, height) - 32, 16, y, front));
            }
        }
        return shape;
    }

    /** A step from {@code near} to {@code far} px outward of the block's inner edge, which for left-hand parts is model x = 0. */
    private static VoxelShape across(ToyotaHallFrameBlock.Part part, double near, double far, int y, int front) {
        return part.isLeft()
                ? fromSouth(near, y, front, far, y + STEP, 16)
                : fromSouth(16 - far, y, front, 16 - near, y + STEP, 16);
    }

    private static double widthAt(double[][] profile, double y) {
        for (int i = 1; i < profile.length; i++) {
            double[] p = profile[i - 1];
            double[] q = profile[i];
            if (q[1] > p[1] && y >= p[1] && y <= q[1]) {
                return p[0] + (q[0] - p[0]) * (y - p[1]) / (q[1] - p[1]);
            }
        }
        return profile[profile.length - 1][0];
    }

    /** A box in model pixels ({@code facing=south}) turned to {@code facing=north}. */
    private static VoxelShape fromSouth(double x0, double y0, double z0, double x1, double y1, double z1) {
        return Shapes.box((16 - x1) / 16, y0 / 16, (16 - z1) / 16, (16 - x0) / 16, y1 / 16, (16 - z0) / 16);
    }
}
