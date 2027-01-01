package com.adamkali.dwm.entity;

import net.minecraft.world.phys.Vec3;

/**
 * Pure rules for who can observe a {@link WeepingAngelEntity}. The world-facing check
 * ({@link WeepingAngelEntity#isObserved}) feeds real entities through these so the decisions can be tested
 * without a level. Light level is deliberately not part of observation: a statue in pitch darkness is
 * still frozen while someone faces it.
 */
public final class WeepingAngelObservation {
    /** Wide gaze cone: {@code dot(look, toTarget) > 1 - GAZE_CONE}, roughly 60 degrees either side. */
    public static final double GAZE_CONE = 0.5;
    /** Observers farther than this (blocks) are ignored. */
    public static final double RANGE = 64.0;

    private WeepingAngelObservation() {
    }

    public enum ObserverKind {
        PLAYER,
        ANGEL
    }

    /**
     * Whether an entity may count as an observer at all.
     *
     * @param eyesUncovered for angels, whether their eyes are open (see {@link WeepingAngelPose#eyesUncovered});
     *                      ignored for players
     * @param isSelf        an angel never observes itself
     */
    public static boolean isEligibleObserver(
            ObserverKind kind,
            boolean spectator,
            boolean alive,
            boolean eyesUncovered,
            boolean isSelf
    ) {
        if (isSelf || !alive) {
            return false;
        }
        return switch (kind) {
            case PLAYER -> !spectator;
            case ANGEL -> eyesUncovered;
        };
    }

    /**
     * Whether {@code toTarget} (from the observer's eyes to a point on the statue) lies inside the observer's
     * gaze cone around {@code look}. Both vectors need not be normalised. A zero-length vector is never a
     * match.
     */
    public static boolean withinGaze(Vec3 look, Vec3 toTarget, double cone) {
        if (look.lengthSqr() < 1.0E-9 || toTarget.lengthSqr() < 1.0E-9) {
            return false;
        }
        return look.normalize().dot(toTarget.normalize()) > 1.0 - cone;
    }
}
