package com.adamkali.dwm.render.vortex;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.render.portal.PortalContentContext;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.blaze3d.ProjectionType;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Draws the time vortex tunnel into the portal target. The look is entirely in {@code core/time_vortex.fsh};
 * vanilla's {@code Globals.GameTime} drives the motion.
 */
public final class VortexRenderer {
    /**
     * No depth state: the tunnel is seen from inside and never overlaps itself. Must be registered before
     * {@link RenderPipelines#getStaticPipelines()} compiles GPU programs (see {@code RenderPipelinesMixin}).
     */
    public static final RenderPipeline VORTEX_PIPELINE = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                    .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                    .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                    .withLocation(Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "pipeline/time_vortex"))
                    .withVertexShader("core/position_tex")
                    .withFragmentShader(Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "core/time_vortex"))
                    .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
                    .withPrimitiveTopology(PrimitiveTopology.QUADS)
                    .withCull(false)
                    .build()
    );

    private static final int INDEX_COUNT = VortexTunnelMesh.VERTEX_COUNT / 4 * 6;

    private static GpuBuffer vertexBuffer;

    private VortexRenderer() {
    }

    /** The model-view stack must hold the portal view matrix for {@link VortexTunnelMesh#DOOR_FRAME} space. */
    static void render(PortalContentContext context) {
        GpuBuffer vertices = vertexBuffer();
        RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
        GpuBuffer indexBuffer = indices.getBuffer(INDEX_COUNT);
        GpuBufferSlice transforms =
                RenderSystem.getDynamicUniforms().writeTransform(RenderSystem.getModelViewMatrixCopy());

        // The tunnel has nothing on the near side of the door to clip, and the oblique clip bends the far plane.
        GpuBufferSlice previousProjection = RenderSystem.getProjectionMatrixBuffer();
        ProjectionType previousProjectionType = RenderSystem.getProjectionType();
        boolean unclipped = context.skyProjection() != null && previousProjection != null;
        if (unclipped) {
            RenderSystem.setProjectionMatrix(context.skyProjection(), ProjectionType.PERSPECTIVE);
        }
        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                () -> "dwm_time_vortex",
                context.target().colorTextureView(),
                Optional.empty(),
                context.target().depthTextureView(),
                OptionalDouble.empty())) {
            pass.setPipeline(RenderSystem.getCompiledPipeline(VORTEX_PIPELINE));
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", transforms);
            pass.setVertexBuffer(0, vertices.slice());
            pass.setIndexBuffer(indexBuffer, indices.type());
            pass.drawIndexed(INDEX_COUNT, 1, 0, 0, 0);
        } finally {
            if (unclipped) {
                RenderSystem.setProjectionMatrix(previousProjection, previousProjectionType);
            }
        }
    }

    private static GpuBuffer vertexBuffer() {
        if (vertexBuffer == null || vertexBuffer.isClosed()) {
            float[] mesh = VortexTunnelMesh.build();
            ByteBuffer bytes = ByteBuffer.allocateDirect(mesh.length * Float.BYTES).order(ByteOrder.nativeOrder());
            bytes.asFloatBuffer().put(mesh);
            vertexBuffer = RenderSystem.getDevice().createBuffer(
                    () -> "dwm_time_vortex", GpuBuffer.USAGE_VERTEX, bytes);
        }
        return vertexBuffer;
    }

    /** Releases the tunnel buffer; called on the render thread when the portal target is destroyed. */
    public static void close() {
        if (vertexBuffer != null) {
            vertexBuffer.close();
            vertexBuffer = null;
        }
    }
}
