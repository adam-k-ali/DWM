package com.adamkali.dwm.tardis.logic;

import com.adamkali.dwm.tardis.data.model.TardisChameleonVariant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.Vec3;

/**
 * Works out which door leaf a player is looking at, by casting their view ray onto the plane of the drawn
 * doors (which is not the plane of the block hitbox). Clicks that never cross the doors from the front
 * count as the left leaf.
 */
public final class DoorAimLogic {
    /** Half-width, in blocks, of the strip around the seam that means "both doors" on the exterior. */
    public static final double EXTERIOR_MIDDLE_HALF_WIDTH = 0.125;
    /** As {@link #EXTERIOR_MIDDLE_HALF_WIDTH}, for the wider interior door bank. */
    public static final double INTERIOR_MIDDLE_HALF_WIDTH = 0.25;

    /** Interior leaf faces, in blocks from the cell centre towards the room. */
    private static final double CLASSIC_INTERIOR_PLANE = 7.0 / 16.0;
    private static final double SERIES_7_INTERIOR_PLANE = -3.0 / 16.0;

    private DoorAimLogic() {
    }

    public static DoorLeafLogic.Aim exterior(
            Vec3 eye,
            Vec3 hit,
            BlockPos pos,
            int facingRotation,
            TardisChameleonVariant variant
    ) {
        if (!variant.hasDoubleDoors()) {
            return DoorLeafLogic.Aim.LEFT;
        }
        double yaw = RotationSegment.convertToDegrees(facingRotation) * Mth.DEG_TO_RAD;
        Vec3 outward = new Vec3(Math.sin(yaw), 0.0, -Math.cos(yaw));
        Vec3 towardsRight = new Vec3(Math.cos(yaw), 0.0, Math.sin(yaw));
        Vec3 centre = Vec3.atCenterOf(pos);
        // The shell renders at twice model scale, which puts the door plane at -2 * aperture z.
        return aim(eye, hit, centre, outward, towardsRight,
                -2.0 * variant.getAperture().z(), EXTERIOR_MIDDLE_HALF_WIDTH);
    }

    /**
     * @param origin origin (slot 0) cell of the 3-wide door bank
     * @param facing direction the doors face, into the room
     */
    public static DoorLeafLogic.Aim interior(Vec3 eye, Vec3 hit, BlockPos origin, Direction facing, boolean series7) {
        Vec3 alongBank = facing.getCounterClockWise().getUnitVec3();
        Vec3 centre = Vec3.atCenterOf(origin).add(alongBank);
        return aim(eye, hit, centre, facing.getUnitVec3(), alongBank,
                series7 ? SERIES_7_INTERIOR_PLANE : CLASSIC_INTERIOR_PLANE, INTERIOR_MIDDLE_HALF_WIDTH);
    }

    private static DoorLeafLogic.Aim aim(
            Vec3 eye,
            Vec3 hit,
            Vec3 centre,
            Vec3 outward,
            Vec3 towardsRight,
            double planeDistance,
            double middleHalfWidth
    ) {
        Vec3 ray = hit.subtract(eye);
        double approach = ray.dot(outward);
        double eyeDistance = eye.subtract(centre).dot(outward) - planeDistance;
        if (approach >= -1.0e-6 || eyeDistance <= 0.0) {
            return DoorLeafLogic.Aim.LEFT;
        }
        Vec3 onPlane = eye.add(ray.scale(-eyeDistance / approach));
        double lateral = onPlane.subtract(centre).dot(towardsRight);
        if (Math.abs(lateral) <= middleHalfWidth) {
            return DoorLeafLogic.Aim.BOTH;
        }
        return lateral < 0.0 ? DoorLeafLogic.Aim.LEFT : DoorLeafLogic.Aim.RIGHT;
    }
}
