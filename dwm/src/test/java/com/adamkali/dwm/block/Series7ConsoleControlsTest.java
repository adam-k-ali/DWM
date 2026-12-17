package com.adamkali.dwm.block;

import com.adamkali.dwm.block.FirstDoctorConsoleControls.InteractionPose;
import com.adamkali.dwm.block.FirstDoctorConsoleControls.LookTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Series7ConsoleControlsTest {
    private static final BlockPos POS = new BlockPos(7, 64, -3);

    @Test
    void everyInteractiveControlHasASpec() {
        for (LookTarget target : LookTarget.interactiveValues()) {
            assertNotNull(Series7ConsoleControls.spec(target), target.name());
        }
        assertNull(Series7ConsoleControls.spec(LookTarget.NONE));
        assertNull(Series7ConsoleControls.spec(null));
        assertEquals(LookTarget.interactiveValues().length, Series7ConsoleControls.specs().size());
    }

    @Test
    void keepsTheFirstDoctorWidgetShapesPanelsAndScales() {
        for (LookTarget target : LookTarget.interactiveValues()) {
            ConsoleControlSpec fd = FirstDoctorConsoleControls.spec(target);
            ConsoleControlSpec s7 = Series7ConsoleControls.spec(target);
            assertEquals(fd.panelYaw(), s7.panelYaw(), target.name());
            assertEquals(fd.scale(), s7.scale(), target.name());
            assertEquals(fd.mountX(), s7.mountX(), target.name());
            assertEquals(fd.minX(), s7.minX(), target.name());
            assertEquals(fd.maxX(), s7.maxX(), target.name());
            assertEquals(fd.minY(), s7.minY(), target.name());
            assertEquals(fd.maxY(), s7.maxY(), target.name());
            assertEquals(fd.minZ(), s7.minZ(), target.name());
            assertEquals(fd.maxZ(), s7.maxZ(), target.name());
        }
    }

    @Test
    void widgetsSitOnTheDeckTopInTheOuterOrMiddleRow() {
        LookTarget[] outer = {
                LookTarget.STABILISERS, LookTarget.RADIATION_READER, LookTarget.DOOR_LOCK, LookTarget.ARS,
                LookTarget.COORDINATE_LOCK_X, LookTarget.COORDINATE_LOCK_Y, LookTarget.COORDINATE_LOCK_Z};
        for (LookTarget target : LookTarget.interactiveValues()) {
            ConsoleControlSpec spec = Series7ConsoleControls.spec(target);
            boolean isOuter = java.util.Arrays.asList(outer).contains(target);
            assertEquals(0.0F, spec.mountY(), target.name());
            assertEquals(isOuter ? Series7ConsoleControls.OUTER_ROW_Z_PX : Series7ConsoleControls.MIDDLE_ROW_Z_PX,
                    spec.mountZ(), target.name());
        }
    }

    @Test
    void layoutMatchesTheStaticsForEveryTargetAndFacing() {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            for (LookTarget target : LookTarget.interactiveValues()) {
                assertEquals(Series7ConsoleControls.interactionPose(target, POS, facing),
                        Series7ConsoleControls.LAYOUT.interactionPose(target, POS, facing));
                assertEquals(Series7ConsoleControls.worldBoxForTarget(target, POS, facing),
                        Series7ConsoleControls.LAYOUT.worldBoxForTarget(target, POS, facing));
            }
        }
        assertNull(Series7ConsoleControls.LAYOUT.interactionPose(LookTarget.NONE, POS, Direction.NORTH));
    }

    @Test
    void controlsSitOnTheDeckAroundTheConsole() {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            for (LookTarget target : LookTarget.interactiveValues()) {
                AABB box = Series7ConsoleControls.worldBoxForTarget(target, POS, facing);
                Vec3 c = box.getCenter();
                double dx = c.x - (POS.getX() + 0.5);
                double dz = c.z - (POS.getZ() + 0.5);
                double radius = Math.hypot(dx, dz);
                // between the collar and the rim (rim at 24-26 px = ~1.6 blocks)
                assertTrue(radius > 0.3 && radius < 1.6, target + " " + facing + " radius " + radius);
                double y = c.y - POS.getY();
                // desk top is ~1.1 blocks up, tilted 15 degrees
                assertTrue(y > 0.9 && y < 1.6, target + " " + facing + " y " + y);
            }
        }
    }

    @Test
    void turningTheConsoleRotatesEveryControlAboutItsCentre() {
        for (LookTarget target : LookTarget.interactiveValues()) {
            Vec3 north = Series7ConsoleControls.worldBoxForTarget(target, POS, Direction.NORTH).getCenter();
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                Vec3 turned = Series7ConsoleControls.worldBoxForTarget(target, POS, facing).getCenter();
                assertEquals(north.y, turned.y, 1e-6, target + " height must not depend on facing");
                assertEquals(Math.hypot(north.x - (POS.getX() + 0.5), north.z - (POS.getZ() + 0.5)),
                        Math.hypot(turned.x - (POS.getX() + 0.5), turned.z - (POS.getZ() + 0.5)), 1e-6, target.name());
            }
        }
    }

    @Test
    void theDeskIsNotSquashedLikeTheFirstDoctorConsole() {
        // The First Doctor console draws Y at 0.8; the Series 7 draws it at full height, so a tall control is
        // taller in the world than the same mesh on the First Doctor console.
        Direction facing = Direction.NORTH;
        double s7 = Series7ConsoleControls.worldBoxForTarget(LookTarget.MATERIALISATION_LEVER, POS, facing).getYsize();
        double fd = FirstDoctorConsoleControls.worldBoxForTarget(LookTarget.MATERIALISATION_LEVER, POS, facing).getYsize();
        assertTrue(s7 > fd, "series 7 " + s7 + " vs first doctor " + fd);
    }

    @Test
    void interactionEntitiesAreAtLeastTheMinimumUsableSizeAndCentredOnTheBox() {
        for (LookTarget target : LookTarget.interactiveValues()) {
            InteractionPose pose = Series7ConsoleControls.interactionPose(target, POS, Direction.WEST);
            assertNotNull(pose, target.name());
            assertTrue(pose.width() >= 0.18F, target.name());
            assertTrue(pose.height() >= 0.18F, target.name());
            AABB box = Series7ConsoleControls.worldBoxForTarget(target, POS, Direction.WEST);
            assertEquals(box.getCenter().x, pose.position().x, 1e-6, target.name());
            assertEquals(box.getCenter().z, pose.position().z, 1e-6, target.name());
        }
    }
}
