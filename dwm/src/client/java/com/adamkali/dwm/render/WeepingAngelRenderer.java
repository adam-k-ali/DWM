package com.adamkali.dwm.render;

import com.adamkali.dwm.entity.WeepingAngelEntity;
import com.adamkali.dwm.model.entity.WeepingAngelModel;
import com.adamkali.dwm.render.state.WeepingAngelRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class WeepingAngelRenderer extends MobRenderer<WeepingAngelEntity, WeepingAngelRenderState, WeepingAngelModel> {
    public WeepingAngelRenderer(EntityRendererProvider.Context context) {
        super(context, new WeepingAngelModel(context.bakeLayer(WeepingAngelModel.LAYER_LOCATION)), 0.5F);
    }

    @Override
    public WeepingAngelRenderState createRenderState() {
        return new WeepingAngelRenderState();
    }

    @Override
    public void extractRenderState(WeepingAngelEntity entity, WeepingAngelRenderState state, float tickDelta) {
        super.extractRenderState(entity, state, tickDelta);
        state.variant = entity.getVariant();
        state.reach = entity.getReach(tickDelta);
    }

    @Override
    public Identifier getTextureLocation(WeepingAngelRenderState state) {
        return state.variant.textureLocation();
    }
}
