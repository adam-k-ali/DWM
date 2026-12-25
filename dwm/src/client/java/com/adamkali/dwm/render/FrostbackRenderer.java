package com.adamkali.dwm.render;

import com.adamkali.dwm.entity.FrostbackEntity;
import com.adamkali.dwm.model.entity.FrostbackModel;
import com.adamkali.dwm.model.json.EntityModelTextures;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public class FrostbackRenderer extends AgeableMobRenderer<FrostbackEntity, LivingEntityRenderState, FrostbackModel> {
    public FrostbackRenderer(EntityRendererProvider.Context context) {
        super(context, model(context, FrostbackModel.LAYER_LOCATION), model(context, FrostbackModel.CALF_LAYER_LOCATION), 0.7F);
    }

    private static FrostbackModel model(EntityRendererProvider.Context context, ModelLayerLocation layer) {
        return new FrostbackModel(context.bakeLayer(layer), layer);
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) {
        return EntityModelTextures.get(state.isBaby ? FrostbackModel.CALF_LAYER_LOCATION : FrostbackModel.LAYER_LOCATION);
    }
}
