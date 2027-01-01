package com.adamkali.dwm.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.jspecify.annotations.Nullable;

/**
 * Model submission with an optional block-breaking overlay. Minecraft 26.3 split the crumbling overlay
 * out of {@code submitModel} into its own call; this keeps the call sites that carry a break
 * progress in one line.
 */
final class ModelSubmits {
    private ModelSubmits() {
    }

    static <S> void submitModel(
            OrderedSubmitNodeCollector collector,
            Model<? super S> model,
            S state,
            PoseStack poseStack,
            RenderType renderType,
            int lightCoords,
            int overlayCoords,
            int outlineColor,
            ModelFeatureRenderer.@Nullable CrumblingOverlay crumblingOverlay
    ) {
        collector.submitModel(model, state, poseStack, renderType, lightCoords, overlayCoords, outlineColor);
        if (crumblingOverlay != null) {
            collector.submitCrumblingOverlay(
                    model, state, poseStack, renderType, lightCoords, overlayCoords, -1, crumblingOverlay);
        }
    }
}
