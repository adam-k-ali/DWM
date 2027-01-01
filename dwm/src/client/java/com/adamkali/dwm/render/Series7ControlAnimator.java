package com.adamkali.dwm.render;

import java.util.HashMap;
import java.util.Map;

/**
 * Client-side easing for the Series 7 control channels: the server only sets a target; each channel stores its
 * start, target and start tick and eases toward the target with the frame's partial tick, as in the design's
 * animations board. One animator per console; the first value it sees is taken as already settled.
 */
public final class Series7ControlAnimator {
    /** Easing curve and its duration in ticks (20 a second). */
    public enum Curve {
        EASE_OUT_CUBIC(10) {
            @Override public float apply(float p) {
                float q = 1.0F - p;
                return 1.0F - q * q * q;
            }
        },
        EASE_IN_OUT_CUBIC(8) {
            @Override public float apply(float p) {
                return p < 0.5F ? 4.0F * p * p * p : 1.0F - (float) Math.pow(-2.0F * p + 2.0F, 3.0F) / 2.0F;
            }
        },
        /** A small overshoot past the target, then it seats (grip twist, dial stud). */
        BACK_OUT(6) {
            @Override public float apply(float p) {
                float c1 = 1.70158F;
                float c3 = c1 + 1.0F;
                float q = p - 1.0F;
                return 1.0F + c3 * q * q * q + c1 * q * q;
            }
        },
        /** A needle that wobbles about two swings before settling. */
        DAMPED_SPRING(16) {
            @Override public float apply(float p) {
                return 1.0F - (float) (Math.exp(-5.0F * p) * Math.cos(Math.PI * 4.0F * p));
            }
        };

        public final int ticks;

        Curve(int ticks) {
            this.ticks = ticks;
        }

        public abstract float apply(float p);
    }

    private static final class Track {
        float start;
        float target;
        float startTick;
        Curve curve;
    }

    private final Map<String, Track> tracks = new HashMap<>();

    /** The eased value of {@code key} at {@code nowTicks} (game time plus partial tick) heading for {@code target}. */
    public float value(String key, float target, float nowTicks, Curve curve) {
        Track track = tracks.get(key);
        if (track == null) {
            track = new Track();
            track.start = target;
            track.target = target;
            track.startTick = nowTicks;
            track.curve = curve;
            tracks.put(key, track);
            return target;
        }
        float current = sample(track, nowTicks);
        if (track.target != target) {
            track.start = current;
            track.target = target;
            track.startTick = nowTicks;
            track.curve = curve;
            return current;
        }
        return current;
    }

    private static float sample(Track track, float nowTicks) {
        float p = (nowTicks - track.startTick) / track.curve.ticks;
        if (p >= 1.0F) {
            return track.target;
        }
        if (p <= 0.0F) {
            return track.start;
        }
        return track.start + (track.target - track.start) * track.curve.apply(p);
    }
}
