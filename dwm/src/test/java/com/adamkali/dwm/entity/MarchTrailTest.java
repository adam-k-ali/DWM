package com.adamkali.dwm.entity;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class MarchTrailTest {
    private static MarchTrail eastThenSouth() {
        MarchTrail trail = new MarchTrail();
        for (double x = 0.0; x <= 4.0; x += 0.25) {
            trail.add(new Vec3(x, 64.0, 0.0));
        }
        for (double z = 0.25; z <= 2.0; z += 0.25) {
            trail.add(new Vec3(4.0, 64.0, z));
        }
        return trail;
    }

    @Test
    void followsTheGroundTheLeaderWalkedRoundACorner() {
        MarchTrail trail = eastThenSouth();
        Vec3 head = new Vec3(4.0, 64.0, 2.0);

        MarchTrail.Point near = trail.behind(head, 1.0);
        assertNotNull(near);
        assertEquals(0.0, near.position().distanceTo(new Vec3(4.0, 64.0, 1.0)), 1e-6);
        assertEquals(0.0, near.direction().distanceTo(new Vec3(0.0, 0.0, 1.0)), 1e-6);

        MarchTrail.Point far = trail.behind(head, 4.0);
        assertNotNull(far);
        assertEquals(0.0, far.position().distanceTo(new Vec3(2.0, 64.0, 0.0)), 1e-6);
        assertEquals(0.0, far.direction().distanceTo(new Vec3(1.0, 0.0, 0.0)), 1e-6);
    }

    @Test
    void hasNoPlaceBeyondWhatWasWalked() {
        MarchTrail trail = eastThenSouth();
        assertNull(trail.behind(new Vec3(4.0, 64.0, 2.0), 7.0));
        trail.clear();
        assertNull(trail.behind(new Vec3(4.0, 64.0, 2.0), 1.0));
    }

    @Test
    void forgetsTheOldestGround() {
        MarchTrail trail = new MarchTrail();
        for (double x = 0.0; x <= 100.0; x += MarchTrail.STEP) {
            trail.add(new Vec3(x, 64.0, 0.0));
        }
        Vec3 head = new Vec3(100.0, 64.0, 0.0);
        assertNotNull(trail.behind(head, MarchTrail.LENGTH - 0.1));
        assertNull(trail.behind(head, MarchTrail.LENGTH + 1.0));
    }
}
