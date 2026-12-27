package com.adamkali.dwm.gui;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SatchelRoomTest {
    private static final int WIDTH = 162;
    private static final int HEIGHT = 66;

    /** The room must fill the whole view wherever the mouse is, or the panel background shows through. */
    @Test
    void view_isCoveredWithoutGapsForEveryMousePosition() {
        for (float lookX = -1; lookX <= 1; lookX += 0.5F) {
            for (float lookY = -1; lookY <= 1; lookY += 0.5F) {
                List<SatchelRoom.Quad> quads = quads(lookX, lookY);
                // Off the pixel grid, so no sample lands exactly on an edge between two quads.
                for (float x = 0.37F; x < WIDTH; x += 5.13F) {
                    for (float y = 0.41F; y < HEIGHT; y += 3.17F) {
                        float px = x;
                        float py = y;
                        long hits = quads.stream().filter(quad -> contains(quad, px, py)).count();
                        assertEquals(1, hits, "at " + x + "," + y + " looking " + lookX + "," + lookY);
                    }
                }
            }
        }
    }

    @Test
    void nearWallsMoveFurtherThanTheFarWall() {
        float far = cornerX(1, true) - cornerX(-1, true);
        float near = cornerX(1, false) - cornerX(-1, false);
        assertTrue(far < -2, "far wall should visibly move, moved " + far);
        assertTrue(near < far * 3, "near wall moved " + near + ", far wall " + far);
    }

    @Test
    void light_fadesWithDepth() {
        List<SatchelRoom.Quad> floor = quads(0, 0).stream()
                .filter(quad -> quad.surface() == SatchelRoom.Surface.FLOOR)
                .sorted(Comparator.comparingDouble(quad -> quad.a().y()))
                .toList();
        assertTrue(floor.getFirst().light() < floor.getLast().light());
    }

    /** Leftmost edge of the far wall, or of the nearest visible right-hand pillar. */
    private static float cornerX(float lookX, boolean farWall) {
        List<SatchelRoom.Quad> all = new ArrayList<>();
        // Wide view so the near wall is never culled.
        new SatchelRoom(2000, HEIGHT, lookX, 0).forEachQuad(all::add);
        return (float) all.stream()
                .filter(quad -> quad.surface() == SatchelRoom.Surface.ROUNDEL)
                .filter(quad -> farWall == (Math.abs(quad.a().y() - quad.d().y()) < 1e-3))
                .mapToDouble(quad -> quad.a().x())
                .min().orElseThrow();
    }

    private static List<SatchelRoom.Quad> quads(float lookX, float lookY) {
        List<SatchelRoom.Quad> quads = new ArrayList<>();
        new SatchelRoom(WIDTH, HEIGHT, lookX, lookY).forEachQuad(quads::add);
        return quads;
    }

    private static boolean contains(SatchelRoom.Quad quad, float x, float y) {
        SatchelRoom.Vertex[] corners = {quad.a(), quad.b(), quad.c(), quad.d()};
        for (int i = 0; i < 4; i++) {
            SatchelRoom.Vertex from = corners[i];
            SatchelRoom.Vertex to = corners[(i + 1) % 4];
            // Counter-clockwise on screen, the winding vanilla GUI quads use.
            if ((to.x() - from.x()) * (y - from.y()) - (to.y() - from.y()) * (x - from.x()) > 0) {
                return false;
            }
        }
        return true;
    }
}
