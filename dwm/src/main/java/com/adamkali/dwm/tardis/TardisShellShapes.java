package com.adamkali.dwm.tardis;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Outline and collision of the exterior shell, which is drawn far larger than the block that owns it. The
 * shell is split over the {@link #SPAN}×{@link #HEIGHT}×{@link #SPAN} cells around that block, and each
 * cell takes the slice inside it. Slices are voxelised so that all sixteen facings can be followed.
 */
public final class TardisShellShapes {
    /** Cells across, centred on the base block. */
    public static final int SPAN = 3;
    /** Cells up, starting at the base block. */
    public static final int HEIGHT = 4;

    public enum Profile {
        POLICE_BOX(0.875, 0.875),
        CAPSULE(1.125, 0.9375);

        /** Half-width of the walls (police box) or radius (capsule). */
        private final double halfWidth;
        /** Distance from the centre to the drawn doors, rounded out to the shell surface. */
        private final double doorFace;

        Profile(double halfWidth, double doorFace) {
            this.halfWidth = halfWidth;
            this.doorFace = doorFace;
        }

        public double halfWidth() {
            return halfWidth;
        }

        public double doorFace() {
            return doorFace;
        }
    }

    private static final int VOXELS = 8;
    private static final double POLICE_ROOF = 3.375;
    private static final double LAMP_HALF_WIDTH = 0.125;
    private static final double LAMP_TOP = 3.75;
    private static final double CAPSULE_ROOF = 3.5;
    private static final double DOORWAY_HALF_WIDTH = 0.625;
    private static final double DOORWAY_BOTTOM = 0.125;
    private static final double DOORWAY_TOP = 2.875;
    /** How far past the centre the doorway reaches, so a player can get well inside the base cell. */
    private static final double DOORWAY_DEPTH = 0.4;
    /** Space between the shell and a player put outside it: half a player's width along a diagonal. */
    private static final double EXIT_CLEARANCE = 0.45;

    private record Key(Profile profile, int rotation, int dx, int dy, int dz, boolean open) {
    }

    private static final Map<Key, VoxelShape> CACHE = new ConcurrentHashMap<>();

    private TardisShellShapes() {
    }

    /**
     * The slice of the shell in one cell, in that cell's own coordinates.
     *
     * @param rotation {@code TardisBlock.FACING_ROTATION}
     * @param dx       cell offset from the base block, as are {@code dy} and {@code dz}
     * @param open     cut the doorway out, for the collision of a shell that can be walked into
     */
    public static VoxelShape cell(Profile profile, int rotation, int dx, int dy, int dz, boolean open) {
        return CACHE.computeIfAbsent(new Key(profile, rotation, dx, dy, dz, open), TardisShellShapes::voxelise);
    }

    /** Where a player leaving the interior stands: just clear of the shell, in front of the drawn doors. */
    public static Vec3 exitPosition(BlockPos base, int rotation, Profile profile) {
        double yaw = yaw(rotation);
        double distance = Math.max(profile.halfWidth(), profile.doorFace()) + EXIT_CLEARANCE;
        return new Vec3(
                base.getX() + 0.5 + Math.sin(yaw) * distance,
                base.getY(),
                base.getZ() + 0.5 - Math.cos(yaw) * distance);
    }

    private static double yaw(int rotation) {
        return RotationSegment.convertToDegrees(rotation) * Mth.DEG_TO_RAD;
    }

    private static VoxelShape voxelise(Key key) {
        double yaw = yaw(key.rotation());
        double sin = Math.sin(yaw);
        double cos = Math.cos(yaw);
        double size = 1.0 / VOXELS;
        VoxelShape shape = Shapes.empty();
        for (int i = 0; i < VOXELS; i++) {
            for (int k = 0; k < VOXELS; k++) {
                // Voxel centre relative to the shell's vertical axis, then turned to face the doors.
                double x = key.dx() + (i + 0.5) * size - 0.5;
                double z = key.dz() + (k + 0.5) * size - 0.5;
                double lateral = x * cos + z * sin;
                double forward = x * sin - z * cos;
                int runStart = -1;
                for (int j = 0; j <= VOXELS; j++) {
                    boolean solid = j < VOXELS && solid(
                            key.profile(), lateral, key.dy() + (j + 0.5) * size, forward, key.open());
                    if (solid && runStart < 0) {
                        runStart = j;
                    } else if (!solid && runStart >= 0) {
                        shape = Shapes.or(shape, Shapes.box(
                                i * size, runStart * size, k * size,
                                (i + 1) * size, j * size, (k + 1) * size));
                        runStart = -1;
                    }
                }
            }
        }
        return shape.optimize();
    }

    private static boolean solid(Profile profile, double lateral, double y, double forward, boolean open) {
        if (open && y > DOORWAY_BOTTOM && y < DOORWAY_TOP
                && Math.abs(lateral) < DOORWAY_HALF_WIDTH && forward > -DOORWAY_DEPTH) {
            return false;
        }
        if (profile == Profile.CAPSULE) {
            return y < CAPSULE_ROOF && lateral * lateral + forward * forward <= profile.halfWidth() * profile.halfWidth();
        }
        double halfWidth = y < POLICE_ROOF ? profile.halfWidth() : LAMP_HALF_WIDTH;
        return y < LAMP_TOP && Math.abs(lateral) <= halfWidth && Math.abs(forward) <= halfWidth;
    }
}
