package com.adamkali.dwm.block;

import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Collision/outline shapes for the Toyota redesign decor blocks, for {@code facing=north}. The block models are
 * authored for {@code facing=south} (wall plane at z = 16, front toward -z), so every box here is the model box
 * mirrored in z.
 */
public final class ToyotaDecorShapes {
    /** White lamp row: a full block, like the LED strip, so no wall gap shows beside it. */
    public static final VoxelShape LIGHT_ROW = Shapes.block();

    /** Straight arch rib: 4 wide, 4 deep, full height. */
    public static final VoxelShape ARCH_RIB = modelBox(6, 0, 12, 10, 16, 16);

    /** Rib crown: the rib with a 12-deep elbow reaching into the room at the top. */
    public static final VoxelShape ARCH_RIB_TOP = Shapes.or(modelBox(6, 0, 12, 10, 12, 16), modelBox(6, 12, 4, 10, 16, 16));

    /** Door frame jamb or lintel: 8 deep against the wall. */
    public static final VoxelShape DOOR_FRAME = modelBox(0, 0, 8, 16, 16, 16);

    /** Console desk: a 12-wide pedestal under a thin tilted top, with a screen. */
    public static final VoxelShape DESK = Shapes.or(modelBox(2, 0, 4, 14, 8, 12), modelBox(0, 8, 2, 16, 10, 14),
            modelBox(3, 10, 9, 13, 15, 11));

    /** Bench: seat and back, the back toward the wall. */
    public static final VoxelShape BENCH = Shapes.or(modelBox(0, 0, 2, 16, 8, 14), modelBox(0, 8, 11, 16, 16, 14));

    /** Seat surface of {@link #BENCH} (8/16). */
    public static final double BENCH_SEAT_Y = 8.0 / 16.0;

    private ToyotaDecorShapes() {
    }

    private static VoxelShape modelBox(double x0, double y0, double z0, double x1, double y1, double z1) {
        return Shapes.box(x0 / 16.0, y0 / 16.0, (16.0 - z1) / 16.0, x1 / 16.0, y1 / 16.0, (16.0 - z0) / 16.0);
    }
}
