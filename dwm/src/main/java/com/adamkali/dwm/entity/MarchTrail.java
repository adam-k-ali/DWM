package com.adamkali.dwm.entity;

import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * The ground a patrol leader has just walked. Followers walk the same ground a fixed distance behind, so they
 * need no path of their own and round corners and pits the way the leader did.
 */
public final class MarchTrail {
    static final double STEP = 0.5;
    static final double LENGTH = 10.0;
    private static final int MAX_POINTS = (int) (LENGTH / STEP) + 1;

    /** A point on the trail, and the horizontal unit direction the leader was walking there. */
    public record Point(Vec3 position, Vec3 direction) {
    }

    /** Newest first. */
    private final Deque<Vec3> points = new ArrayDeque<>();

    public void add(Vec3 position) {
        Vec3 last = points.peekFirst();
        if (last != null && last.subtract(position).horizontalDistance() < STEP) {
            return;
        }
        points.addFirst(position);
        if (points.size() > MAX_POINTS) {
            points.removeLast();
        }
    }

    public void clear() {
        points.clear();
    }

    /** The point {@code distance} blocks back along the trail from {@code head}, or null if it isn't that long yet. */
    public @Nullable Point behind(Vec3 head, double distance) {
        Vec3 from = head;
        double left = distance;
        for (Vec3 to : points) {
            Vec3 step = to.subtract(from);
            double length = step.horizontalDistance();
            if (length < 1.0E-4) {
                continue;
            }
            if (length >= left) {
                return new Point(from.add(step.scale(left / length)),
                        new Vec3(-step.x / length, 0.0, -step.z / length));
            }
            left -= length;
            from = to;
        }
        return null;
    }
}
