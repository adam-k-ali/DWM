package com.adamkali.dwm.render;

import com.adamkali.dwm.block.entities.TimeRotorColumnBlockEntity;
import com.adamkali.dwm.model.json.EntityModelEmissive;
import com.adamkali.dwm.model.tileentity.TimeRotorColumnGlassModel;
import com.adamkali.dwm.model.tileentity.TimeRotorColumnModel;
import com.adamkali.dwm.render.state.TardisRenderState;
import com.adamkali.dwm.render.state.TimeRotorColumnRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;

/**
 * Draws the time rotor column from its controller block: the hub and beams (cutout), the beams again at full
 * brightness, then the glass tube (translucent) last. The rotor colour picks the texture set; the beams rest
 * until something fills in {@link TimeRotorColumnRenderState#rotorBobOffset} and the spin.
 */
public class TimeRotorColumnBlockEntityRenderer
        implements BlockEntityRenderer<TimeRotorColumnBlockEntity, TimeRotorColumnRenderState> {
    private final TimeRotorColumnModel body;
    private final TimeRotorColumnModel beams;
    private final TimeRotorColumnGlassModel glass;

    public TimeRotorColumnBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        body = new TimeRotorColumnModel(context.bakeLayer(TimeRotorColumnModel.LAYER_LOCATION));
        beams = new TimeRotorColumnModel(context.bakeLayer(EntityModelEmissive.emissiveLayer(TimeRotorColumnModel.LAYER_LOCATION)));
        glass = new TimeRotorColumnGlassModel(context.bakeLayer(TimeRotorColumnGlassModel.LAYER_LOCATION));
    }

    @Override
    public TimeRotorColumnRenderState createRenderState() {
        return new TimeRotorColumnRenderState();
    }

    @Override
    public void extractRenderState(
            TimeRotorColumnBlockEntity entity,
            TimeRotorColumnRenderState state,
            float partialTicks,
            Vec3 cameraPosition,
            ModelFeatureRenderer.CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTicks, cameraPosition, breakProgress);
        state.colour = entity.colour();
    }

    @Override
    public void submit(
            TimeRotorColumnRenderState state,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            CameraRenderState camera
    ) {
        // Submission is deferred, so the animation state must not be shared between columns.
        TardisRenderState anim = new TardisRenderState();
        anim.setRotorBobOffset(state.rotorBobOffset);
        anim.setRotorSpinRadians(state.rotorSpinRadians);

        poseStack.pushPose();
        poseStack.translate(0.5, 0.0, 0.5);
        collector.submitModel(
                body, anim, poseStack,
                RenderTypes.entityCutout(TimeRotorColumnModel.texture(state.colour)),
                state.lightCoords, OverlayTexture.NO_OVERLAY, 0, state.breakProgress);
        collector.order(1).submitModel(
                beams, anim, poseStack,
                RenderTypes.eyes(TimeRotorColumnModel.texture(state.colour)),
                state.lightCoords, OverlayTexture.NO_OVERLAY, 0, null);
        collector.order(2).submitModel(
                glass, new TardisRenderState(), poseStack,
                RenderTypes.entityTranslucent(TimeRotorColumnGlassModel.texture(state.colour)),
                state.lightCoords, OverlayTexture.NO_OVERLAY, 0, null);
        poseStack.popPose();
    }

    /**
     * The tube reaches four blocks above its controller, so it must not vanish when the controller's chunk
     * section is out of view but the hub is not (like a beacon's beam). Distance culling still applies.
     */
    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 64;
    }
}
