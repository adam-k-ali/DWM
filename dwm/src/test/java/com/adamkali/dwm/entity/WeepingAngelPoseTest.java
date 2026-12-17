package com.adamkali.dwm.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeepingAngelPoseTest {
    @Test
    void huntingRaisesReachByOneStep() {
        assertEquals(WeepingAngelPose.STEP, WeepingAngelPose.step(0.0F, true, false), 1.0E-6F);
    }

    @Test
    void notHuntingLowersReachByOneStep() {
        assertEquals(1.0F - WeepingAngelPose.STEP, WeepingAngelPose.step(1.0F, false, false), 1.0E-6F);
    }

    @Test
    void reachNeverLeavesZeroToOne() {
        assertEquals(1.0F, WeepingAngelPose.step(1.0F, true, false), 1.0E-6F);
        assertEquals(0.0F, WeepingAngelPose.step(0.0F, false, false), 1.0E-6F);
        assertEquals(1.0F, WeepingAngelPose.step(0.95F, true, false), 1.0E-6F);
        assertEquals(0.0F, WeepingAngelPose.step(0.05F, false, false), 1.0E-6F);
    }

    @Test
    void frozenStatueHoldsItsPose() {
        assertEquals(0.4F, WeepingAngelPose.step(0.4F, true, true), 1.0E-6F);
        assertEquals(0.4F, WeepingAngelPose.step(0.4F, false, true), 1.0E-6F);
    }

    @Test
    void invalidReachIsRepaired() {
        assertEquals(0.0F, WeepingAngelPose.step(Float.NaN, false, true), 1.0E-6F);
        assertEquals(1.0F, WeepingAngelPose.step(5.0F, true, true), 1.0E-6F);
        assertEquals(0.0F, WeepingAngelPose.step(-3.0F, true, true), 1.0E-6F);
    }

    @Test
    void eyesAreUncoveredFromHalfReach() {
        assertFalse(WeepingAngelPose.eyesUncovered(0.0F));
        assertFalse(WeepingAngelPose.eyesUncovered(0.49F));
        assertTrue(WeepingAngelPose.eyesUncovered(0.5F));
        assertTrue(WeepingAngelPose.eyesUncovered(1.0F));
    }
}
