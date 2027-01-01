package com.adamkali.dwm.entity;

import com.adamkali.dwm.entity.WeepingAngelObservation.ObserverKind;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeepingAngelObservationTest {
    private static final double CONE = WeepingAngelObservation.GAZE_CONE;

    @Test
    void livingPlayerObserves() {
        assertTrue(WeepingAngelObservation.isEligibleObserver(ObserverKind.PLAYER, false, true, false, false));
    }

    @Test
    void spectatorAndDeadPlayersDoNotObserve() {
        assertFalse(WeepingAngelObservation.isEligibleObserver(ObserverKind.PLAYER, true, true, false, false));
        assertFalse(WeepingAngelObservation.isEligibleObserver(ObserverKind.PLAYER, false, false, false, false));
    }

    @Test
    void angelWithUncoveredEyesObserves() {
        assertTrue(WeepingAngelObservation.isEligibleObserver(ObserverKind.ANGEL, false, true, true, false));
    }

    @Test
    void angelHidingItsEyesDoesNotObserve() {
        assertFalse(WeepingAngelObservation.isEligibleObserver(ObserverKind.ANGEL, false, true, false, false));
    }

    @Test
    void angelNeverObservesItself() {
        assertFalse(WeepingAngelObservation.isEligibleObserver(ObserverKind.ANGEL, false, true, true, true));
        assertFalse(WeepingAngelObservation.isEligibleObserver(ObserverKind.PLAYER, false, true, false, true));
    }

    @Test
    void deadAngelDoesNotObserve() {
        assertFalse(WeepingAngelObservation.isEligibleObserver(ObserverKind.ANGEL, false, false, true, false));
    }

    @Test
    void lookingStraightAtTheTargetIsWithinTheGaze() {
        assertTrue(WeepingAngelObservation.withinGaze(new Vec3(0, 0, 1), new Vec3(0, 0, 10), CONE));
    }

    @Test
    void gazeConeEdgeIsSixtyDegrees() {
        Vec3 look = new Vec3(0, 0, 1);
        assertTrue(WeepingAngelObservation.withinGaze(look, direction(59.0), CONE));
        assertFalse(WeepingAngelObservation.withinGaze(look, direction(61.0), CONE));
    }

    @Test
    void lookingAwayOrBehindIsNotWithinTheGaze() {
        Vec3 look = new Vec3(0, 0, 1);
        assertFalse(WeepingAngelObservation.withinGaze(look, new Vec3(1, 0, 0), CONE));
        assertFalse(WeepingAngelObservation.withinGaze(look, new Vec3(0, 0, -5), CONE));
    }

    @Test
    void vectorLengthDoesNotMatter() {
        assertTrue(WeepingAngelObservation.withinGaze(new Vec3(0, 0, 0.01), new Vec3(0, 0, 500), CONE));
    }

    @Test
    void zeroVectorsNeverMatch() {
        assertFalse(WeepingAngelObservation.withinGaze(Vec3.ZERO, new Vec3(0, 0, 1), CONE));
        assertFalse(WeepingAngelObservation.withinGaze(new Vec3(0, 0, 1), Vec3.ZERO, CONE));
    }

    /** A unit vector rotated {@code degrees} away from +Z in the horizontal plane. */
    private static Vec3 direction(double degrees) {
        double radians = Math.toRadians(degrees);
        return new Vec3(Math.sin(radians), 0, Math.cos(radians));
    }
}
