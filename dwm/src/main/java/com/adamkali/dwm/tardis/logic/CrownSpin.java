package com.adamkali.dwm.tardis.logic;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Motion of the time rotor crown's rings: at {@code startTick} they stood at {@code startDegrees} turning at
 * {@code fromSpeed}, and over the next {@link #RAMP_TICKS} they ease to {@code toSpeed}. The angle at any moment
 * follows from these four values and the game time, so every client (late joiners and doorway portals included)
 * draws the same pose without keeping state. Speeds are degrees per tick; the model gives each ring its direction.
 */
public record CrownSpin(double startDegrees, double fromSpeed, double toSpeed, long startTick) {
    /** One turn in ten seconds. */
    public static final double SPEED = 360.0 / 200.0;
    /** Speed multiplier while travelling with the stabilisers off, as for the First Doctor rotor. */
    public static final double UNSTABILISED_FACTOR = 1.5;
    /** Ticks to reach a new speed. */
    public static final int RAMP_TICKS = 40;

    public static final CrownSpin AT_REST = new CrownSpin(0.0, 0.0, 0.0, 0L);

    /** The speed the rings should head for. */
    public static double targetSpeed(boolean travelling, boolean stabilisersEnabled) {
        if (!travelling) {
            return 0.0;
        }
        return stabilisersEnabled ? SPEED : SPEED * UNSTABILISED_FACTOR;
    }

    /** This motion easing to {@code speed} from where it is at {@code gameTime}; itself when already heading there. */
    public CrownSpin headingFor(double speed, long gameTime) {
        if (speed == toSpeed) {
            return this;
        }
        return new CrownSpin(degreesAt(gameTime, 0.0F), speedAt(gameTime), speed, gameTime);
    }

    double speedAt(long gameTime) {
        double ramp = Math.clamp((double) (gameTime - startTick) / RAMP_TICKS, 0.0, 1.0);
        return fromSpeed + (toSpeed - fromSpeed) * ramp;
    }

    /** Turn in degrees, from 0 up to 360. */
    double degreesAt(long gameTime, float partialTick) {
        double elapsed = Math.max(0.0, gameTime - startTick + (double) partialTick);
        double ramped = Math.min(elapsed, RAMP_TICKS);
        double turned = fromSpeed * ramped
                + (toSpeed - fromSpeed) * ramped * ramped / (2.0 * RAMP_TICKS)
                + toSpeed * (elapsed - ramped);
        return (startDegrees + turned) % 360.0;
    }

    /** Turn in radians, for the model. */
    public float radiansAt(long gameTime, float partialTick) {
        return (float) Math.toRadians(degreesAt(gameTime, partialTick));
    }

    public void write(ValueOutput output) {
        output.putDouble("spin_degrees", startDegrees);
        output.putDouble("spin_from", fromSpeed);
        output.putDouble("spin_to", toSpeed);
        output.putLong("spin_start", startTick);
    }

    public static CrownSpin read(ValueInput input) {
        return new CrownSpin(
                input.getDoubleOr("spin_degrees", 0.0),
                input.getDoubleOr("spin_from", 0.0),
                input.getDoubleOr("spin_to", 0.0),
                input.getLongOr("spin_start", 0L));
    }
}
