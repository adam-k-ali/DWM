package com.adamkali.dwm.render;

import com.adamkali.dwm.block.entities.TimeRotorCrownBlockEntity;
import com.adamkali.dwm.model.json.EntityModelEmissive;
import com.adamkali.dwm.model.json.EntityModelTextures;
import com.adamkali.dwm.model.tileentity.TimeRotorCrownModel;
import com.adamkali.dwm.render.state.TardisRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/** Draws the rotor crown from its controller block: the body (cutout), then the rim studs at full brightness. */
public class TimeRotorCrownBlockEntityRenderer
        implements BlockEntityRenderer<TimeRotorCrownBlockEntity, BlockEntityRenderState> {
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
    public BlockEntityRenderState createRenderState() {
        return new BlockEntityRenderState();
    }

    @Override
    public void submit(
            BlockEntityRenderState state,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            CameraRenderState camera
    ) {
        poseStack.pushPose();
        poseStack.translate(0.5, 0.0, 0.5);
        collector.submitModel(
                body, new TardisRenderState(), poseStack, RenderTypes.entityCutout(texture),
                state.lightCoords, OverlayTexture.NO_OVERLAY, 0, state.breakProgress);
        collector.order(1).submitModel(
                studs, new TardisRenderState(), poseStack, RenderTypes.eyes(texture),
                state.lightCoords, OverlayTexture.NO_OVERLAY, 0, null);
        poseStack.popPose();
    }

    /** About three blocks across, wider than its one-block controller: never cull it by the controller's bounds. */
    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 64;
    }
}
