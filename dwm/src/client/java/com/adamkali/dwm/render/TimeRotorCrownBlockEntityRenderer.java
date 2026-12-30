package com.adamkali.dwm.render;

import com.adamkali.dwm.block.entities.TimeRotorCrownBlockEntity;
import com.adamkali.dwm.model.json.EntityModelEmissive;
import com.adamkali.dwm.model.json.EntityModelTextures;
import com.adamkali.dwm.model.tileentity.TimeRotorCrownModel;
import com.adamkali.dwm.render.state.TardisRenderState;
import com.adamkali.dwm.render.state.TimeRotorCrownRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Draws the rotor crown from its controller block: the body (cutout), then the rim studs at full brightness. The
 * rings' angle is worked out from the block entity's synced {@link com.adamkali.dwm.tardis.logic.CrownSpin} and the
 * game time alone, because doorway portals rebuild their block entities every frame.
 */
public class TimeRotorCrownBlockEntityRenderer
        implements BlockEntityRenderer<TimeRotorCrownBlockEntity, TimeRotorCrownRenderState> {
    private final TimeRotorCrownModel body;
    private final TimeRotorCrownModel studs;
    private final Identifier texture;

    public TimeRotorCrownBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        body = new TimeRotorCrownModel(context.bakeLayer(TimeRotorCrownModel.LAYER_LOCATION));
        studs = new TimeRotorCrownModel(context.bakeLayer(
                EntityModelEmissive.emissiveLayer(TimeRotorCrownModel.LAYER_LOCATION)));
        texture = EntityModelTextures.get(TimeRotorCrownModel.LAYER_LOCATION);
    }

    @Override
    public TimeRotorCrownRenderState createRenderState() {
        return new TimeRotorCrownRenderState();
    }

    @Override
    public void extractRenderState(
            TimeRotorCrownBlockEntity entity,
            TimeRotorCrownRenderState state,
            float partialTicks,
            Vec3 cameraPosition,
            ModelFeatureRenderer.CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTicks, cameraPosition, breakProgress);
        Level level = entity.getLevel();
        state.spinRadians = level == null ? 0.0F : entity.spin().radiansAt(level.getGameTime(), partialTicks);
    }

    @Override
    public void submit(
            TimeRotorCrownRenderState state,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            CameraRenderState camera
    ) {
        // Submission is deferred, so the animation state must not be shared between crowns.
        TardisRenderState anim = new TardisRenderState();
        anim.setRotorSpinRadians(state.spinRadians);

        poseStack.pushPose();
        poseStack.translate(0.5, 0.0, 0.5);
        collector.submitModel(
                body, anim, poseStack, RenderTypes.entityCutout(texture),
                state.lightCoords, OverlayTexture.NO_OVERLAY, 0, state.breakProgress);
        collector.order(1).submitModel(
                studs, anim, poseStack, RenderTypes.eyes(texture),
                state.lightCoords, OverlayTexture.NO_OVERLAY, 0, null);
        poseStack.popPose();
    }

    /** Nearly six blocks across, wider than its one-block controller: never cull it by the controller's bounds. */
    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 64;
    }
}
