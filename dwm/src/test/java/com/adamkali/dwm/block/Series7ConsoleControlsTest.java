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
    void controlsSitOnTheDeckTopInTheirPlateRows() {
        for (LookTarget target : LookTarget.interactiveValues()) {
            ConsoleControlSpec spec = Series7ConsoleControls.spec(target);
            assertEquals(0.0F, spec.mountY(), target.name());
            assertEquals(1.0F, spec.scale(), target.name());
            // every footprint stays inside the 26 px wide deck (plates 26 / 20 / 14 wide at z -10 to 6)
            float x0 = spec.mountX() + spec.minX();
            float x1 = spec.mountX() + spec.maxX();
            float z0 = spec.mountZ() + spec.minZ();
            float z1 = spec.mountZ() + spec.maxZ();
            assertTrue(x0 >= -13.0F && x1 <= 13.0F, target + " x " + x0 + ".." + x1);
            assertTrue(z0 >= -10.0F && z1 <= 6.0F, target + " z " + z0 + ".." + z1);
            if (z1 > 0.0F) {
                assertTrue(x0 >= -7.0F && x1 <= 7.0F, target + " reaches past the 14 px top plate");
            }
        }
    }

    @Test
    void theHelmHoldsTheDialLeverSwitchAndStabilisers() {
        float helm = FirstDoctorConsoleControls.PANEL6_YAW_RAD;
        for (LookTarget target : new LookTarget[] {LookTarget.CHAMELEON_CIRCUIT, LookTarget.MATERIALISATION_LEVER,
                LookTarget.FAST_RETURN, LookTarget.STABILISERS}) {
            assertEquals(helm, Series7ConsoleControls.spec(target).panelYaw(), target.name());
        }
        assertEquals(-5.5F, Series7ConsoleControls.spec(LookTarget.CHAMELEON_CIRCUIT).mountX());
        assertEquals(-5.5F, Series7ConsoleControls.spec(LookTarget.CHAMELEON_CIRCUIT).mountZ());
        assertEquals(Series7ConsoleControls.TOP_ROW_Z_PX, Series7ConsoleControls.spec(LookTarget.STABILISERS).mountZ());
    }

    @Test
    void theFourFadersSitTwoPixelsApartOnEnvironment() {
        LookTarget[] readers = {LookTarget.OXYGEN_READER, LookTarget.PRESSURE_READER,
                LookTarget.TEMPERATURE_READER, LookTarget.RADIATION_READER};
        for (int i = 0; i < readers.length; i++) {
            ConsoleControlSpec spec = Series7ConsoleControls.spec(readers[i]);
            assertEquals(FirstDoctorConsoleControls.PANEL1_YAW_RAD, spec.panelYaw());
            assertEquals(-3.0F + 2.0F * i, spec.mountX());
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
            assertTrue(pose.width() >= 0.1F, target.name());
            assertTrue(pose.height() >= 0.1F, target.name());
            AABB box = Series7ConsoleControls.worldBoxForTarget(target, POS, Direction.WEST);
            assertEquals(box.getCenter().x, pose.position().x, 1e-6, target.name());
            assertEquals(box.getCenter().z, pose.position().z, 1e-6, target.name());
        }
    }
}
