package com.adamkali.dwm.entity;

import com.adamkali.dwm.entity.WeepingAngelTouch.Outcome;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeepingAngelTouchTest {
    @Test
    void nonPlayersAreAlwaysHit() {
        RandomSource random = RandomSource.create(1L);
        for (int i = 0; i < 100; i++) {
            assertEquals(Outcome.DAMAGE, WeepingAngelTouch.roll(random, false));
        }
    }

    @Test
    void playersAreHitOrDisplacedAboutEvenly() {
        RandomSource random = RandomSource.create(377L);
        int displaced = 0;
        int trials = 4000;
        for (int i = 0; i < trials; i++) {
            if (WeepingAngelTouch.roll(random, true) == Outcome.DISPLACE) {
                displaced++;
            }
        }
        double share = displaced / (double) trials;
        assertTrue(share > 0.45 && share < 0.55, "displace share " + share);
    }

    @Test
    void cooldownIsFiveSeconds() {
        assertEquals(5 * 20, WeepingAngelTouch.COOLDOWN_TICKS);
    }
}
