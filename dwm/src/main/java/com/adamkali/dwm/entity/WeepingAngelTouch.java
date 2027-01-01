package com.adamkali.dwm.entity;

import net.minecraft.util.RandomSource;

/**
 * What a statue's touch does. Players get an even chance of a heavy hit or of being displaced to a random
 * safe spot far away; anything else is simply hit.
 */
public final class WeepingAngelTouch {
    /** Ticks a statue waits after a displacement before its next touch (5 seconds). */
    public static final int COOLDOWN_TICKS = 100;

    private WeepingAngelTouch() {
    }

    public enum Outcome {
        DAMAGE,
        DISPLACE
    }

    public static Outcome roll(RandomSource random, boolean targetIsPlayer) {
        if (!targetIsPlayer) {
            return Outcome.DAMAGE;
        }
        return random.nextBoolean() ? Outcome.DISPLACE : Outcome.DAMAGE;
    }
}
