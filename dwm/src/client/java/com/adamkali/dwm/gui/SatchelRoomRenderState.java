package com.adamkali.dwm.gui;

import com.adamkali.dwm.DWMReference;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Every quad of a {@link SatchelRoom} that shares one texture. */
record SatchelRoomRenderState(
        TextureSetup textureSetup,
        Matrix3x2fc pose,
        List<SatchelRoom.Quad> quads,
        @Nullable ScreenRectangle scissorArea,
        @Nullable ScreenRectangle bounds
) implements GuiElementRenderState {
    /** Blue light of the room. */
    private static final float TINT_RED = 0.62F;
    private static final float TINT_GREEN = 0.82F;
    private static final float TINT_BLUE = 1.0F;

    /** Draws {@code room} with its top left corner at the given position, clipped to its size. */
    static void submit(GuiGraphicsExtractor graphics, SatchelRoom room, int left, int top, int width, int height) {
        Map<SatchelRoom.Surface, List<SatchelRoom.Quad>> bySurface = new EnumMap<>(SatchelRoom.Surface.class);
        room.forEachQuad(quad -> bySurface.computeIfAbsent(quad.surface(), key -> new ArrayList<>()).add(quad));
        graphics.enableScissor(left, top, left + width, top + height);
        graphics.pose().pushMatrix();
        graphics.pose().translate(left, top);
        Matrix3x2f pose = new Matrix3x2f(graphics.pose());
        ScreenRectangle scissor = new ScreenRectangle(0, 0, width, height).transformMaxBounds(pose);
        bySurface.forEach((surface, quads) -> {
            AbstractTexture texture = Minecraft.getInstance().getTextureManager().getTexture(
                    Identifier.fromNamespaceAndPath(
                            DWMReference.MOD_ID, "textures/block/" + surface.texture() + ".png"));
            graphics.guiRenderState.addGuiElement(new SatchelRoomRenderState(
                    TextureSetup.singleTexture(texture.getTextureView(), texture.getSampler()),
                    pose, quads, scissor, scissor));
        });
        graphics.pose().popMatrix();
        graphics.disableScissor();
    }

    @Override
    public void buildVertices(@NonNull VertexConsumer vertices) {
        for (SatchelRoom.Quad quad : quads) {
            int color = ARGB.colorFromFloat(1.0F,
                    quad.light() * TINT_RED, quad.light() * TINT_GREEN, quad.light() * TINT_BLUE);
            vertex(vertices, quad.a(), color);
            vertex(vertices, quad.b(), color);
            vertex(vertices, quad.c(), color);
            vertex(vertices, quad.d(), color);
        }
    }

    private void vertex(VertexConsumer vertices, SatchelRoom.Vertex vertex, int color) {
        vertices.addVertexWith2DPose(pose, vertex.x(), vertex.y()).setUv(vertex.u(), vertex.v()).setColor(color);
    }

    @Override
    public @NonNull RenderPipeline pipeline() {
        return RenderPipelines.GUI_TEXTURED;
    }
}
