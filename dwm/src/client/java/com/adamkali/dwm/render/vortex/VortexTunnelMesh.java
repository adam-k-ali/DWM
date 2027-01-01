package com.adamkali.dwm.render.vortex;

import com.adamkali.dwm.render.portal.PortalDoorFrame;
import net.minecraft.world.phys.Vec3;

/**
 * Pure geometry of the time vortex: a closed tube seen from inside, in the space of {@link #DOOR_FRAME}.
 * <p>
 * The tube starts just inside the TARDIS and is wider than any interior doorway, so every line of sight
 * through the door ends on it. UV = (angle around the axis, distance along it), both 0..1.
 */
public final class VortexTunnelMesh {
    /** Destination doorway: aperture bottom-centre at the origin, looking out along +Z. */
    public static final PortalDoorFrame DOOR_FRAME = new PortalDoorFrame(Vec3.ZERO, new Vec3(0.0, 0.0, 1.0));

    /** Height of the tunnel axis: about the middle of the classic (2 block) and Series 7 (2.7 block) doorways. */
    public static final float AXIS_Y = 1.25f;
    public static final float RADIUS = 5.0f;
    /** Slightly behind the door plane so no gap can show at the aperture edge. */
    public static final float START_Z = -0.5f;
    public static final float END_Z = 96.0f;

    /** From here the tube narrows to a point at {@link #END_Z}, so the far end is a glow and not a flat disc. */
    static final float TAPER_Z = 32.0f;

    static final int SEGMENTS = 48;
    static final int TAPER_RINGS = 12;
    /** x, y, z, u, v — matches {@code DefaultVertexFormat.POSITION_TEX}. */
    public static final int FLOATS_PER_VERTEX = 5;
    /** One quad per segment for the straight part and for each taper ring. */
    public static final int VERTEX_COUNT = SEGMENTS * (1 + TAPER_RINGS) * 4;

    private VortexTunnelMesh() {
    }

    /** Quad vertices, {@link #FLOATS_PER_VERTEX} floats each. */
    public static float[] build() {
        float[] out = new float[VERTEX_COUNT * FLOATS_PER_VERTEX];
        int at = 0;
        for (int ring = 0; ring <= TAPER_RINGS; ring++) {
            float near = ring == 0 ? START_Z : taperZ(ring - 1);
            float far = taperZ(ring);
            for (int i = 0; i < SEGMENTS; i++) {
                float u0 = i / (float) SEGMENTS;
                float u1 = (i + 1) / (float) SEGMENTS;
                at = put(out, at, u0, near);
                at = put(out, at, u1, near);
                at = put(out, at, u1, far);
                at = put(out, at, u0, far);
            }
        }
        return out;
    }

    private static float taperZ(int ring) {
        return ring == TAPER_RINGS ? END_Z : TAPER_Z + (END_Z - TAPER_Z) * ring / TAPER_RINGS;
    }

    private static float radius(float z) {
        return z <= TAPER_Z ? RADIUS : RADIUS * (END_Z - z) / (END_Z - TAPER_Z);
    }

    private static int put(float[] out, int at, float u, float z) {
        // Wrap so the last segment ends on exactly the first segment's vertices.
        double angle = (u >= 1.0f ? 0.0 : u) * Math.PI * 2.0;
        float radius = radius(z);
        out[at] = (float) (Math.cos(angle) * radius);
        out[at + 1] = AXIS_Y + (float) (Math.sin(angle) * radius);
        out[at + 2] = z;
        out[at + 3] = u;
        out[at + 4] = (z - START_Z) / (END_Z - START_Z);
        return at + FLOATS_PER_VERTEX;
    }
}
