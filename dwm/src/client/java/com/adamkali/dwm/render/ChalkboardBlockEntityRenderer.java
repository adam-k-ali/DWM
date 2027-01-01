package com.adamkali.dwm.render;

import com.adamkali.dwm.block.ToyotaChalkboardBlock;
import com.adamkali.dwm.block.ToyotaChalkboardEaselBlock;
import com.adamkali.dwm.block.entities.ChalkboardBlockEntity;
import com.adamkali.dwm.model.json.EntityModelTextures;
import com.adamkali.dwm.model.tileentity.ToyotaChalkboardEaselModel;
import com.adamkali.dwm.model.tileentity.ToyotaChalkboardModel;
import com.adamkali.dwm.render.chalkboard.ChalkTextures;
import com.adamkali.dwm.render.state.ChalkboardRenderState;
import com.adamkali.dwm.render.state.TardisRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Draws wall chalkboards and easels: the JSON entity mesh, then the board's 64x64 chalk drawing as one quad
 * over the slate. Wall boards bake one mesh per neighbour mask so shared frame edges can be hidden.
 */
public class ChalkboardBlockEntityRenderer implements BlockEntityRenderer<ChalkboardBlockEntity, ChalkboardRenderState> {
    /** Easel board lean from vertical, degrees, as in the model file. */
    static final float EASEL_LEAN = 12.0F;
    /** Distance of the drawing in front of the slate face, in pixels, so it never z-fights. */
    private static final float CANVAS_OFFSET = 0.05F;

    private final ToyotaChalkboardModel[] boards = new ToyotaChalkboardModel[ToyotaChalkboardModel.MASKS];
    private final ToyotaChalkboardEaselModel easel;
    private final Identifier boardTexture;
    private final Identifier easelTexture;

    public ChalkboardBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        for (int mask = 0; mask < boards.length; mask++) {
            boards[mask] = new ToyotaChalkboardModel(context.bakeLayer(ToyotaChalkboardModel.LAYER_LOCATION));
            boards[mask].hideSharedParts(mask);
        }
        easel = new ToyotaChalkboardEaselModel(context.bakeLayer(ToyotaChalkboardEaselModel.LAYER_LOCATION));
        boardTexture = EntityModelTextures.get(ToyotaChalkboardModel.LAYER_LOCATION);
        easelTexture = EntityModelTextures.get(ToyotaChalkboardEaselModel.LAYER_LOCATION);
    }

    @Override
    public ChalkboardRenderState createRenderState() {
        return new ChalkboardRenderState();
    }

    @Override
    public void extractRenderState(
            ChalkboardBlockEntity entity,
            ChalkboardRenderState state,
            float partialTicks,
            Vec3 cameraPosition,
            ModelFeatureRenderer.CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTicks, cameraPosition, breakProgress);
        BlockState block = entity.getBlockState();
        state.easel = block.getBlock() instanceof ToyotaChalkboardEaselBlock;
        state.facing = state.easel ? block.getValue(ToyotaChalkboardEaselBlock.FACING) : block.getValue(ToyotaChalkboardBlock.FACING);
        state.neighbourMask = state.easel ? 0 : neighbourMask(entity.getLevel(), entity, state.facing);
        state.canvasTexture = ChalkTextures.textureFor(entity.getBlockPos(), entity.revision(), entity::canvas);
    }

    /** Which sides of a wall board have another board with the same facing, as seen by someone reading it. */
    static int neighbourMask(Level level, ChalkboardBlockEntity entity, Direction facing) {
        if (level == null) {
            return 0;
        }
        Direction right = facing.getClockWise();
        int mask = 0;
        if (sameBoard(level, entity, facing, right.getOpposite())) {
            mask |= ToyotaChalkboardModel.LEFT;
        }
        if (sameBoard(level, entity, facing, right)) {
            mask |= ToyotaChalkboardModel.RIGHT;
        }
        if (sameBoard(level, entity, facing, Direction.UP)) {
            mask |= ToyotaChalkboardModel.UP;
        }
        if (sameBoard(level, entity, facing, Direction.DOWN)) {
            mask |= ToyotaChalkboardModel.DOWN;
        }
        return mask;
    }

    private static boolean sameBoard(Level level, ChalkboardBlockEntity entity, Direction facing, Direction side) {
        BlockState other = level.getBlockState(entity.getBlockPos().relative(side));
        return other.getBlock() instanceof ToyotaChalkboardBlock && other.getValue(ToyotaChalkboardBlock.FACING) == facing;
    }

    @Override
    public void submit(
            ChalkboardRenderState state,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            CameraRenderState camera
    ) {
        poseStack.pushPose();
        TardisDecorBlockEntityRenderer.applyTransforms(poseStack, state.facing);
        collector.submitModel(
                state.easel ? easel : boards[state.neighbourMask],
                new TardisRenderState(),
                poseStack,
                RenderTypes.entityCutout(state.easel ? easelTexture : boardTexture),
                state.lightCoords,
                OverlayTexture.NO_OVERLAY,
                0,
                state.breakProgress);
        if (state.canvasTexture != null) {
            submitCanvas(state, poseStack, collector);
        }
        poseStack.popPose();
    }

    private static void submitCanvas(ChalkboardRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
        poseStack.pushPose();
        float frontZ;
        float bottomY;
        if (state.easel) {
            // lean pivot (0, 0, -6), board offset (0, 12, -8.5), slate front at z 7
            poseStack.translate(0.0F, 0.0F, -6.0F / 16.0F);
            poseStack.mulPose(Axis.XP.rotationDegrees(EASEL_LEAN));
            frontZ = -8.5F + 7.0F - CANVAS_OFFSET;
            bottomY = 12.0F;
        } else {
            frontZ = 7.0F - CANVAS_OFFSET;
            bottomY = 0.0F;
        }
        float z = frontZ / 16.0F;
        float y0 = bottomY / 16.0F;
        float y1 = y0 + 1.0F;
        int light = state.lightCoords;
        collector.order(1).submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(state.canvasTexture),
                (pose, consumer) -> emitQuad(pose.pose(), consumer, y0, y1, z, light));
        poseStack.popPose();
    }

    /** Quad facing -Z: the viewer's right is -X, so the canvas's left edge sits at +X. */
    private static void emitQuad(Matrix4f matrix, VertexConsumer consumer, float y0, float y1, float z, int light) {
        vertex(matrix, consumer, 0.5F, y0, z, 0.0F, 1.0F, light);
        vertex(matrix, consumer, -0.5F, y0, z, 1.0F, 1.0F, light);
        vertex(matrix, consumer, -0.5F, y1, z, 1.0F, 0.0F, light);
        vertex(matrix, consumer, 0.5F, y1, z, 0.0F, 0.0F, light);
    }

    private static void vertex(Matrix4f matrix, VertexConsumer consumer, float x, float y, float z, float u, float v, int light) {
        consumer.addVertex(matrix, x, y, z)
                .setColor(0xFFFFFFFF)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(0.0F, 0.0F, -1.0F);
    }

    @Override
    public int getViewDistance() {
        return 64;
    }
}
