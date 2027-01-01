package com.adamkali.dwm.tardis;

import com.adamkali.dwm.tardis.TardisShellShapes.Profile;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TardisShellShapesTest {
    /** Every box of the shell, relative to the base block's minimum corner. */
    private static List<AABB> shell(Profile profile, int rotation, boolean open) {
        List<AABB> boxes = new ArrayList<>();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 0; dy < TardisShellShapes.HEIGHT; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    for (AABB box : TardisShellShapes.cell(profile, rotation, dx, dy, dz, open).toAabbs()) {
                        assertTrue(box.minX >= 0 && box.minY >= 0 && box.minZ >= 0
                                && box.maxX <= 1 && box.maxY <= 1 && box.maxZ <= 1, "Slice leaves its cell");
                        boxes.add(box.move(dx, dy, dz));
                    }
                }
            }
        }
        return boxes;
    }

    private static boolean hits(List<AABB> shell, AABB other) {
        return shell.stream().anyMatch(box -> box.intersects(other));
    }

    /** A standing player at {@code forward} blocks out of the doors and {@code lateral} to one side. */
    private static AABB player(int rotation, double forward, double lateral) {
        double yaw = RotationSegment.convertToDegrees(rotation) * Mth.DEG_TO_RAD;
        double x = 0.5 + Math.sin(yaw) * forward + Math.cos(yaw) * lateral;
        double z = 0.5 - Math.cos(yaw) * forward + Math.sin(yaw) * lateral;
        return new AABB(x - 0.3, 0.13, z - 0.3, x + 0.3, 1.93, z + 0.3);
    }

    @Test
    void policeBoxMatchesTheDrawnShell() {
        AABB bounds = shell(Profile.POLICE_BOX, 0, false).stream().reduce(AABB::minmax).orElseThrow();
        assertEquals(new AABB(-0.375, 0.0, -0.375, 1.375, 3.75, 1.375), bounds);
    }

    @Test
    void capsuleIsWiderAndHasNoLamp() {
        AABB bounds = shell(Profile.CAPSULE, 0, false).stream().reduce(AABB::minmax).orElseThrow();
        assertEquals(new AABB(-0.625, 0.0, -0.625, 1.625, 3.5, 1.625), bounds);
    }

    @Test
    void openDoorwayLetsAPlayerWalkInAtEveryRotation() {
        for (Profile profile : Profile.values()) {
            for (int rotation = 0; rotation < 16; rotation++) {
                List<AABB> open = shell(profile, rotation, true);
                for (double forward = 2.0; forward >= 0.1; forward -= 0.05) {
                    assertFalse(hits(open, player(rotation, forward, 0.0)),
                            profile + " rotation " + rotation + " blocks the doorway at " + forward);
                }
            }
        }
    }

    @Test
    void sidesAndBackStaySolidWithTheDoorOpen() {
        for (Profile profile : Profile.values()) {
            for (int rotation = 0; rotation < 16; rotation++) {
                List<AABB> open = shell(profile, rotation, true);
                String name = profile + " rotation " + rotation;
                assertTrue(hits(open, player(rotation, -1.0, 0.0)), name + " back");
                assertTrue(hits(open, player(rotation, 0.0, 1.0)), name + " right");
                assertTrue(hits(open, player(rotation, 0.0, -1.0)), name + " left");
            }
        }
    }

    @Test
    void shutDoorwayIsSolid() {
        for (int rotation = 0; rotation < 16; rotation++) {
            assertTrue(hits(shell(Profile.POLICE_BOX, rotation, false), player(rotation, 1.0, 0.0)));
        }
    }

    @Test
    void exitPositionIsClearOfAShutShell() {
        for (Profile profile : Profile.values()) {
            for (int rotation = 0; rotation < 16; rotation++) {
                Vec3 exit = TardisShellShapes.exitPosition(BlockPos.ZERO, rotation, profile);
                AABB body = new AABB(exit.x - 0.3, 0.13, exit.z - 0.3, exit.x + 0.3, 1.93, exit.z + 0.3);
                assertFalse(hits(shell(profile, rotation, false), body), profile + " rotation " + rotation);
            }
        }
    }
}
