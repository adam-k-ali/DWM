package com.adamkali.dwm.render.vortex;

import com.adamkali.dwm.tardis.data.model.PortalAperture;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VortexTunnelMeshTest {
    private static final int F = VortexTunnelMesh.FLOATS_PER_VERTEX;
    private final float[] mesh = VortexTunnelMesh.build();

    @Test
    void build_hasDeclaredSizeAndUvRange() {
        assertEquals(VortexTunnelMesh.VERTEX_COUNT * F, mesh.length);
        assertEquals(0, VortexTunnelMesh.VERTEX_COUNT % 4);
        for (int i = 0; i < mesh.length; i += F) {
            assertTrue(mesh[i + 3] >= 0.0f && mesh[i + 3] <= 1.0f);
            assertTrue(mesh[i + 4] >= 0.0f && mesh[i + 4] <= 1.0f);
            assertEquals(mesh[i + 2] == VortexTunnelMesh.START_Z, mesh[i + 4] == 0.0f);
            assertEquals(mesh[i + 2] == VortexTunnelMesh.END_Z, mesh[i + 4] == 1.0f);
        }
    }

    /** Every edge is shared by two quads, except the open ring behind the door. */
    @Test
    void build_isClosedExceptAtTheDoor() {
        Map<String, Integer> edges = new HashMap<>();
        for (int q = 0; q < VortexTunnelMesh.VERTEX_COUNT; q += 4) {
            for (int c = 0; c < 4; c++) {
                String a = position(q + c);
                String b = position(q + (c + 1) % 4);
                if (!a.equals(b)) {
                    edges.merge(a.compareTo(b) < 0 ? a + "|" + b : b + "|" + a, 1, Integer::sum);
                }
            }
        }
        int open = 0;
        for (Map.Entry<String, Integer> edge : edges.entrySet()) {
            if (edge.getValue() == 1) {
                open++;
                for (String end : edge.getKey().split("\\|")) {
                    assertTrue(end.endsWith("," + VortexTunnelMesh.START_Z), "gap at " + edge.getKey());
                }
            } else {
                assertEquals(2, edge.getValue(), edge.getKey());
            }
        }
        assertEquals(VortexTunnelMesh.SEGMENTS, open);
    }

    @Test
    void tunnel_isWiderThanBothInteriorDoorways() {
        assertTrue(VortexTunnelMesh.START_Z < 0.0f);
        // Inner radius of the polygon, not of the circle through its corners.
        double inner = VortexTunnelMesh.RADIUS * Math.cos(Math.PI / VortexTunnelMesh.SEGMENTS);
        for (PortalAperture door : new PortalAperture[]{
                PortalAperture.CLASSIC_INTERIOR_DOORS, PortalAperture.SERIES_7_INTERIOR_DOORS}) {
            double halfWidth = (door.x1() - door.x0()) / 2.0;
            double height = door.y1() - door.y0();
            double reach = Math.max(VortexTunnelMesh.AXIS_Y, height - VortexTunnelMesh.AXIS_Y);
            assertTrue(Math.hypot(halfWidth, reach) < inner);
        }
    }

    private String position(int vertex) {
        int at = vertex * F;
        // + 0.0f folds the point's -0.0 into 0.0.
        return (mesh[at] + 0.0f) + "," + mesh[at + 1] + "," + mesh[at + 2];
    }
}
