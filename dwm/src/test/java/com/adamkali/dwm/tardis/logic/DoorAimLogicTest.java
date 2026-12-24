package com.adamkali.dwm.tardis.logic;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.tardis.data.model.TardisChameleonVariant;
import com.adamkali.dwm.tardis.logic.DoorLeafLogic.Aim;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DoorAimLogicTest {
    private static final BlockPos POS = new BlockPos(10, 64, -7);
    private static final TardisChameleonVariant BOX = TardisChameleonVariant.FIRST_DOCTOR_BOX;
    /** Distance of the drawn door plane from the block centre. */
    private static final double PLANE = 0.6875;

    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    /**
     * A point in the shell's own frame: {@code right} towards the right leaf, {@code out} out of the doors.
     * Rotation 0 has the doors facing north and the right leaf towards +X.
     */
    private static Vec3 local(int rotation, double right, double up, double out) {
        double yaw = Math.toRadians(rotation * 22.5);
        return Vec3.atCenterOf(POS).add(
                right * Math.cos(yaw) + out * Math.sin(yaw),
                up,
                right * Math.sin(yaw) - out * Math.cos(yaw));
    }

    /** Aim for a player at {@code (eyeRight, 3 out)} looking at the door plane point {@code targetRight}. */
    private static Aim lookingAt(int rotation, double eyeRight, double targetRight, TardisChameleonVariant variant) {
        Vec3 eye = local(rotation, eyeRight, 0.5, 3.0);
        Vec3 target = local(rotation, targetRight, 0.0, PLANE);
        // The hit the game reports lies further along the same ray, on the block face.
        Vec3 hit = eye.add(target.subtract(eye).scale(1.08));
        return DoorAimLogic.exterior(eye, hit, POS, rotation, variant);
    }

    @Test
    void exterior_classifiesByWhereTheViewRayCrossesTheDoors_atEveryRotationAndAngle() {
        for (int rotation = 0; rotation < 16; rotation++) {
            for (double eyeRight : new double[]{-2.0, 0.0, 2.0}) {
                assertEquals(Aim.LEFT, lookingAt(rotation, eyeRight, -0.3, BOX), rotation + "/" + eyeRight);
                assertEquals(Aim.RIGHT, lookingAt(rotation, eyeRight, 0.3, BOX), rotation + "/" + eyeRight);
                assertEquals(Aim.BOTH, lookingAt(rotation, eyeRight, 0.1, BOX), rotation + "/" + eyeRight);
            }
        }
    }

    @Test
    void exterior_singleDoorCapsuleIsAlwaysTheLeftLeaf() {
        assertEquals(Aim.LEFT, lookingAt(0, 0.0, 0.3, TardisChameleonVariant.TT_CAPSULE));
    }

    @Test
    void exterior_clickFromBehindCountsAsTheLeftLeaf() {
        Vec3 eye = local(0, 0.3, 0.5, -3.0);
        assertEquals(Aim.LEFT, DoorAimLogic.exterior(eye, local(0, 0.3, 0.0, -0.5), POS, 0, BOX));
    }

    @Test
    void interior_leftIsTheOriginCellSideOfTheBank() {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            Vec3 along = facing.getCounterClockWise().getUnitVec3();
            Vec3 centre = Vec3.atCenterOf(POS).add(along);
            Vec3 eye = centre.add(facing.getUnitVec3().scale(3.0));
            for (boolean series7 : new boolean[]{false, true}) {
                assertEquals(Aim.LEFT, DoorAimLogic.interior(eye, centre.add(along.scale(-0.8)), POS, facing, series7));
                assertEquals(Aim.RIGHT, DoorAimLogic.interior(eye, centre.add(along.scale(0.8)), POS, facing, series7));
                assertEquals(Aim.BOTH, DoorAimLogic.interior(eye, centre, POS, facing, series7));
            }
        }
    }
}
