package com.adamkali.dwm.tardis.logic;

import com.adamkali.dwm.MinecraftTestBootstrap;
import net.minecraft.core.RegistryAccess;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CrownSpinTest {
    private static final double EPS = 1e-6;
    /** A game time large enough that float arithmetic would stutter. */
    private static final long START = 50_000_000L;

    @BeforeAll
    static void bootstrap() {
        MinecraftTestBootstrap.ensure();
    }

    private static CrownSpin flying() {
        return CrownSpin.AT_REST.headingFor(CrownSpin.SPEED, START);
    }

    @Test
    void targetSpeedFollowsFlightAndStabilisers() {
        assertEquals(0.0, CrownSpin.targetSpeed(false, true));
        assertEquals(0.0, CrownSpin.targetSpeed(false, false));
        assertEquals(CrownSpin.SPEED, CrownSpin.targetSpeed(true, true));
        assertEquals(CrownSpin.SPEED * 1.5, CrownSpin.targetSpeed(true, false), EPS);
    }

    @Test
    void restStaysStill() {
        assertEquals(0.0, CrownSpin.AT_REST.degreesAt(START, 0.5F));
        assertSame(CrownSpin.AT_REST, CrownSpin.AT_REST.headingFor(0.0, START));
    }

    @Test
    void oneTurnTakesTenSecondsAtFullSpeed() {
        CrownSpin spin = flying();
        long t = START + CrownSpin.RAMP_TICKS;
        assertEquals(CrownSpin.SPEED, spin.speedAt(t), EPS);
        assertEquals(spin.degreesAt(t, 0.0F), spin.degreesAt(t + 200, 0.0F), EPS);
        assertEquals(spin.degreesAt(t, 0.0F) + 180.0, spin.degreesAt(t + 100, 0.0F), EPS);
    }

    @Test
    void neverJumpsWhenTheFlightStateChanges() {
        // Take off, lose the stabilisers half way up to speed, then land.
        CrownSpin spin = flying();
        long t = START;
        double last = 0.0;
        for (int tick = 0; tick < 400; tick++, t++) {
            if (tick == 20) {
                spin = spin.headingFor(CrownSpin.targetSpeed(true, false), t);
            } else if (tick == 200) {
                spin = spin.headingFor(CrownSpin.targetSpeed(false, false), t);
            }
            double now = spin.degreesAt(t, 0.0F);
            double step = (now - last + 360.0) % 360.0;
            assertTrue(step <= CrownSpin.SPEED * CrownSpin.UNSTABILISED_FACTOR + EPS, "tick " + tick + " step " + step);
            last = now;
        }
        assertEquals(0.0, spin.speedAt(t));
        assertEquals(spin.degreesAt(t, 0.0F), spin.degreesAt(t + 1000, 0.0F), EPS);
        assertTrue(spin.degreesAt(t, 0.0F) > 0.0, "the rings stop where they are, not back at the start");
    }

    @Test
    void partialTicksMoveSmoothlyLateInAWorld() {
        CrownSpin spin = flying();
        double a = spin.degreesAt(START + 60, 0.25F);
        double b = spin.degreesAt(START + 60, 0.5F);
        assertEquals(CrownSpin.SPEED * 0.25, b - a, EPS);
    }

    @Test
    void aClientClockBehindTheServerDoesNotTurnBackwards() {
        assertEquals(0.0, flying().degreesAt(START - 5, 0.0F));
    }

    @Test
    void survivesNbt() {
        CrownSpin spin = flying().headingFor(CrownSpin.targetSpeed(true, false), START + 33);
        TagValueOutput output = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
        spin.write(output);
        assertEquals(spin, CrownSpin.read(
                TagValueInput.create(ProblemReporter.DISCARDING, RegistryAccess.EMPTY, output.buildResult())));
    }
}
