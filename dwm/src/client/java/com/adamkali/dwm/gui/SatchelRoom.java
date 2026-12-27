package com.adamkali.dwm.gui;

import java.util.function.Consumer;

/**
 * Perspective view of the room inside the satchel, as textured quads in screen space. The eye moves with the
 * mouse, so near walls slide further than the far one and the bag looks deep.
 *
 * <p>Pure geometry: {@link SatchelRoomRenderState} draws it.
 */
public final class SatchelRoom {
    /** Room size in blocks. The eye stands at the near end, looking down the length. */
    static final int WIDTH = 18;
    static final int HEIGHT = 7;
    static final int DEPTH = 24;
    /** Every fourth block along the side walls is a plain pillar. */
    private static final int PILLAR_SPACING = 4;
    /** Everything nearer than this is outside the view for every eye position. */
    static final int NEAR = 2;

    private static final float EYE_HEIGHT = 3.3F;
    private static final float EYE_SHIFT_X = 2.2F;
    private static final float EYE_SHIFT_Y = 0.9F;
    private static final float FOCAL = (float) (1.0 / Math.tan(Math.toRadians(75.0 / 2.0)));

    private static final float CEILING_LIGHT = 1.0F;
    private static final float FLOOR_LIGHT = 0.8F;
    private static final float SIDE_LIGHT = 0.72F;
    private static final float END_LIGHT = 0.75F;
    /** Light lost at the far wall. */
    private static final float DEPTH_FADE = 0.4F;

    public enum Surface {
        ROUNDEL("toyota_roundel"),
        PLAIN("white_tardis_wall"),
        FLOOR("toyota_floor_grille");

        private final String texture;

        Surface(String texture) {
            this.texture = texture;
        }

        /** Block texture name. */
        public String texture() {
            return texture;
        }
    }

    public record Vertex(float x, float y, float u, float v) {
    }

    /** Corners in the GUI's winding: top left, bottom left, bottom right, top right of the texture. */
    public record Quad(Surface surface, Vertex a, Vertex b, Vertex c, Vertex d, float light) {
    }

    private final float width;
    private final float height;
    private final float eyeX;
    private final float eyeY;

    /**
     * @param width  view width in GUI pixels
     * @param height view height in GUI pixels
     * @param lookX  mouse position, -1 at the left edge of the screen to 1 at the right
     * @param lookY  mouse position, -1 at the top edge of the screen to 1 at the bottom
     */
    public SatchelRoom(float width, float height, float lookX, float lookY) {
        this.width = width;
        this.height = height;
        this.eyeX = WIDTH / 2.0F + Math.clamp(lookX, -1.0F, 1.0F) * EYE_SHIFT_X;
        this.eyeY = EYE_HEIGHT - Math.clamp(lookY, -1.0F, 1.0F) * EYE_SHIFT_Y;
    }

    /** Feeds every visible quad of the room to {@code out}. None of them overlap. */
    public void forEachQuad(Consumer<Quad> out) {
        for (int z = NEAR; z < DEPTH; z++) {
            float near = z;
            float far = z + 1;
            for (int x = 0; x < WIDTH; x++) {
                tile(out, Surface.PLAIN, CEILING_LIGHT, new float[]{x, HEIGHT, near}, new float[]{x, HEIGHT, far},
                        new float[]{x + 1, HEIGHT, near});
                tile(out, Surface.FLOOR, FLOOR_LIGHT, new float[]{x, 0, far}, new float[]{x, 0, near},
                        new float[]{x + 1, 0, far});
            }
            Surface side = z % PILLAR_SPACING == 0 ? Surface.PLAIN : Surface.ROUNDEL;
            for (int y = 0; y < HEIGHT; y++) {
                tile(out, side, SIDE_LIGHT, new float[]{0, y + 1, near}, new float[]{0, y, near},
                        new float[]{0, y + 1, far});
                tile(out, side, SIDE_LIGHT, new float[]{WIDTH, y + 1, far}, new float[]{WIDTH, y, far},
                        new float[]{WIDTH, y + 1, near});
            }
        }
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                tile(out, Surface.ROUNDEL, END_LIGHT, new float[]{x, y + 1, DEPTH}, new float[]{x, y, DEPTH},
                        new float[]{x + 1, y + 1, DEPTH});
            }
        }
    }

    /**
     * One block face, given its top left, bottom left and top right corners. The GUI has no depth, so textures
     * stretch straight across a quad. Near faces are cut smaller to hide the bend that causes.
     */
    private void tile(Consumer<Quad> out, Surface surface, float light, float[] origin, float[] down, float[] right) {
        float nearest = Math.min(origin[2], Math.min(down[2], right[2]));
        int cuts = nearest < 6 ? 4 : nearest < 12 ? 2 : 1;
        for (int row = 0; row < cuts; row++) {
            for (int column = 0; column < cuts; column++) {
                float u0 = column / (float) cuts;
                float u1 = (column + 1) / (float) cuts;
                float v0 = row / (float) cuts;
                float v1 = (row + 1) / (float) cuts;
                Quad quad = new Quad(surface,
                        project(origin, down, right, u0, v0),
                        project(origin, down, right, u0, v1),
                        project(origin, down, right, u1, v1),
                        project(origin, down, right, u1, v0),
                        light * (1.0F - DEPTH_FADE * nearest / DEPTH));
                if (isVisible(quad)) {
                    out.accept(quad);
                }
            }
        }
    }

    private Vertex project(float[] origin, float[] down, float[] right, float u, float v) {
        float x = origin[0] + (right[0] - origin[0]) * u + (down[0] - origin[0]) * v;
        float y = origin[1] + (right[1] - origin[1]) * u + (down[1] - origin[1]) * v;
        float z = origin[2] + (right[2] - origin[2]) * u + (down[2] - origin[2]) * v;
        float scale = FOCAL * height / 2.0F / z;
        return new Vertex(width / 2.0F + (x - eyeX) * scale, height / 2.0F - (y - eyeY) * scale, u, v);
    }

    private boolean isVisible(Quad quad) {
        float minX = Math.min(Math.min(quad.a.x, quad.b.x), Math.min(quad.c.x, quad.d.x));
        float maxX = Math.max(Math.max(quad.a.x, quad.b.x), Math.max(quad.c.x, quad.d.x));
        float minY = Math.min(Math.min(quad.a.y, quad.b.y), Math.min(quad.c.y, quad.d.y));
        float maxY = Math.max(Math.max(quad.a.y, quad.b.y), Math.max(quad.c.y, quad.d.y));
        return maxX > 0 && minX < width && maxY > 0 && minY < height;
    }
}
