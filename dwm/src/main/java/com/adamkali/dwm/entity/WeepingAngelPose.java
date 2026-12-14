package com.adamkali.dwm.entity;

/**
 * Pure pose logic for {@link WeepingAngelEntity}. {@code reach} runs from 0 (rest pose, hands raised to the
 * face) to 1 (arms out). It eases toward the target pose every tick and never changes while the statue is
 * frozen, so an observed angel is caught in whatever pose it had.
 */
public final class WeepingAngelPose {
    /** Reach gained or lost per tick; a full change takes 10 ticks. */
    public static final float STEP = 0.1F;
    /** At or above this reach the statue's eyes are uncovered and it can watch other statues. */
    public static final float EYES_UNCOVERED_AT = 0.5F;

    private WeepingAngelPose() {
    }

    /** Next reach value: toward 1 while hunting, toward 0 otherwise, unchanged while frozen. */
    public static float step(float current, boolean hunting, boolean frozen) {
        float clamped = clamp(current);
        if (frozen) {
            return clamped;
        }
        float target = hunting ? 1.0F : 0.0F;
        if (clamped < target) {
            return Math.min(target, clamped + STEP);
        }
        return Math.max(target, clamped - STEP);
    }

    public static boolean eyesUncovered(float reach) {
        return reach >= EYES_UNCOVERED_AT;
    }

    private static float clamp(float value) {
        if (Float.isNaN(value)) {
            return 0.0F;
        }
        return Math.max(0.0F, Math.min(1.0F, value));
    }
}
