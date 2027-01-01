package com.adamkali.dwm.entity;

import com.adamkali.dwm.entity.WeepingAngelDisplacement.Bounds;
import com.adamkali.dwm.entity.WeepingAngelDisplacement.Column;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeepingAngelDisplacementTest {
    private static final Bounds HUGE = new Bounds(-30_000_000, -30_000_000, 30_000_000, 30_000_000);

    @Test
    void targetsStayWithinTheRing() {
        RandomSource random = RandomSource.create(377L);
        for (int i = 0; i < 2000; i++) {
            Column column = WeepingAngelDisplacement.pickTarget(
                    random, 100.0, -250.0,
                    WeepingAngelDisplacement.MIN_RADIUS, WeepingAngelDisplacement.MAX_RADIUS, HUGE);
            double distance = Math.hypot(column.x() - 100.0, column.z() + 250.0);
            assertTrue(distance >= WeepingAngelDisplacement.MIN_RADIUS - 1.5, "too close: " + distance);
            assertTrue(distance <= WeepingAngelDisplacement.MAX_RADIUS + 1.5, "too far: " + distance);
        }
    }

    @Test
    void targetsCoverAllDirections() {
        RandomSource random = RandomSource.create(5L);
        boolean east = false;
        boolean west = false;
        boolean north = false;
        boolean south = false;
        for (int i = 0; i < 400; i++) {
            Column c = WeepingAngelDisplacement.pickTarget(random, 0, 0, 64, 1000, HUGE);
            east |= c.x() > 200;
            west |= c.x() < -200;
            south |= c.z() > 200;
            north |= c.z() < -200;
        }
        assertTrue(east && west && north && south);
    }

    @Test
    void targetsNeverLeaveTheWorldBorder() {
        Bounds border = new Bounds(-50, -50, 50, 50);
        RandomSource random = RandomSource.create(9L);
        for (int i = 0; i < 500; i++) {
            Column c = WeepingAngelDisplacement.pickTarget(random, 0, 0, 64, 1000, border);
            assertTrue(c.x() >= -49 && c.x() <= 49, "x " + c.x());
            assertTrue(c.z() >= -49 && c.z() <= 49, "z " + c.z());
        }
    }

    @Test
    void clampPullsPointsOneBlockInside() {
        Bounds border = new Bounds(-100, -100, 100, 100);
        assertEquals(new Column(99, 99), WeepingAngelDisplacement.clampToBounds(5000, 5000, border));
        assertEquals(new Column(-99, -99), WeepingAngelDisplacement.clampToBounds(-5000, -5000, border));
        assertEquals(new Column(10, -20), WeepingAngelDisplacement.clampToBounds(10, -20, border));
    }

    @Test
    void sameSeedPicksTheSameTarget() {
        Column a = WeepingAngelDisplacement.pickTarget(RandomSource.create(42L), 0, 0, 64, 1000, HUGE);
        Column b = WeepingAngelDisplacement.pickTarget(RandomSource.create(42L), 0, 0, 64, 1000, HUGE);
        assertEquals(a, b);
    }

    @Test
    void safeStandNeedsFloorAndRoomAndNoHazard() {
        assertTrue(WeepingAngelDisplacement.isSafeStand(true, true, true, false, false));
        assertFalse(WeepingAngelDisplacement.isSafeStand(false, true, true, false, false), "no floor");
        assertFalse(WeepingAngelDisplacement.isSafeStand(true, false, true, false, false), "feet blocked");
        assertFalse(WeepingAngelDisplacement.isSafeStand(true, true, false, false, false), "head blocked: suffocation");
        assertFalse(WeepingAngelDisplacement.isSafeStand(true, true, true, true, false), "liquid");
        assertFalse(WeepingAngelDisplacement.isSafeStand(true, true, true, false, true), "hazardous floor");
    }
}
