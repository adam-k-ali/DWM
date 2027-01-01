package com.adamkali.dwm.render;

import com.adamkali.dwm.entity.MondasianEntity;
import com.adamkali.dwm.model.entity.MondasianModel;
import com.adamkali.dwm.model.json.EntityModelEmissive;
import com.adamkali.dwm.render.state.MondasianRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

import java.util.Map;

public class MondasianRenderer extends MobRenderer<MondasianEntity, MondasianRenderState, MondasianModel> {
    public MondasianRenderer(EntityRendererProvider.Context context) {
        super(context, new MondasianModel(context.bakeLayer(MondasianModel.LAYER_LOCATION)), 0.5F);
        MondasianModel lamp = new MondasianModel(
                context.bakeLayer(EntityModelEmissive.emissiveLayer(MondasianModel.LAYER_LOCATION)));
        this.addLayer(new EmissiveModelLayer<>(this, Map.of(true, lamp), state -> true, this::getTextureLocation));
    }

    @Override
    public MondasianRenderState createRenderState() {
        return new MondasianRenderState();
    }

    @Override
    public void extractRenderState(MondasianEntity entity, MondasianRenderState state, float tickDelta) {
        super.extractRenderState(entity, state, tickDelta);
        state.variant = entity.getVariant();
    }

    @Override
    public Identifier getTextureLocation(MondasianRenderState state) {
        return state.variant.textureLocation();
    }
}
