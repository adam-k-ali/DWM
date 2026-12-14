package com.adamkali.dwm.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

import java.util.Map;
import java.util.function.Function;

/**
 * Draws the cubes a model JSON marks {@code "emissive": true} full-bright over the base pass, using
 * the entity's own skin, so they glow in the dark. The emissive models come from the sibling layer
 * registered by {@code JsonEntityModelLayers.registerWithEmissive}; a key with no emissive model
 * (a casing with no emissive cubes) is left unlit.
 *
 * @param <K> selects the emissive model for a state (e.g. the Dalek chassis)
 */
public class EmissiveModelLayer<S extends EntityRenderState, M extends EntityModel<S>, K> extends RenderLayer<S, M> {
    private final Map<K, ? extends EntityModel<S>> emissiveModels;
    private final Function<S, K> modelKey;
    private final Function<S, Identifier> texture;

    public EmissiveModelLayer(
            RenderLayerParent<S, M> renderer,
            Map<K, ? extends EntityModel<S>> emissiveModels,
            Function<S, K> modelKey,
            Function<S, Identifier> texture
    ) {
        super(renderer);
        this.emissiveModels = Map.copyOf(emissiveModels);
        this.modelKey = modelKey;
        this.texture = texture;
    }

    @Override
    public void submit(
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int lightCoords,
            S state,
            float yRot,
            float xRot
    ) {
        EntityModel<S> model = emissiveModels.get(modelKey.apply(state));
        if (model == null) {
            return;
        }
        model.setupAnim(state);
        submitNodeCollector.order(1).submitModel(
                model,
                state,
                poseStack,
                RenderTypes.entityTranslucentEmissive(texture.apply(state)),
                lightCoords,
                OverlayTexture.NO_OVERLAY,
                state.outlineColor,
                null
        );
    }
}
