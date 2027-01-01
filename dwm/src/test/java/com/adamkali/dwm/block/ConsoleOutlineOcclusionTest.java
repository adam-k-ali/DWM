package com.adamkali.dwm.block;

import com.adamkali.dwm.MinecraftTestBootstrap;
import com.adamkali.dwm.block.FirstDoctorConsoleControls.LookTarget;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * (Series 7 only: the First Doctor console's own outline is existing behaviour and out of scope here.)
 * Controls are picked as interaction entities, and vanilla only picks an entity that is nearer than the block hit,
 * so a console's outline must not swallow its controls: from a standing player's eye, the ray to each control must
 * reach the control's box before it reaches the block outline.
 */
class ConsoleOutlineOcclusionTest {
    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    private static final BlockPos POS = new BlockPos(0, 64, 0);
    private static final double EYE_HEIGHT = 1.62;
    private static final double STAND_BACK = 2.2;

    @Test
    void series7OutlineDoesNotHideAnyControl() {
        assertNoneOccluded("Series 7", Series7ConsoleControls.LAYOUT, Series7ConsoleBlock.OUTLINE_SHAPE);
    }

    private static void assertNoneOccluded(String name, ConsoleControlLayout layout, VoxelShape outline) {
        List<String> hidden = new ArrayList<>();
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            for (LookTarget target : LookTarget.interactiveValues()) {
                AABB box = layout.worldBoxForTarget(target, POS, facing);
                Vec3 centre = box.getCenter();
                // Stand on the control's radial line, outside the console, at eye height.
                Vec3 radial = new Vec3(centre.x - (POS.getX() + 0.5), 0, centre.z - (POS.getZ() + 0.5));
                double radius = radial.length();
                Vec3 dir = radial.normalize();
                Vec3 eye = new Vec3(
                        POS.getX() + 0.5 + dir.x * (radius + STAND_BACK),
                        POS.getY() + EYE_HEIGHT,
                        POS.getZ() + 0.5 + dir.z * (radius + STAND_BACK));
                Optional<Vec3> entityHit = box.clip(eye, centre);
                if (entityHit.isEmpty()) {
                    continue;
                }
                var blockHit = outline.clip(eye, centre, POS);
                if (blockHit != null && blockHit.getLocation().distanceTo(eye) < entityHit.get().distanceTo(eye) - 1e-6) {
                    hidden.add(target + "/" + facing);
                }
            }
        }
        assertTrue(hidden.isEmpty(), name + " controls hidden behind the outline: " + hidden);
    }
}
