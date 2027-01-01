package com.adamkali.dwm.render;

import com.adamkali.dwm.entity.LanternmothEntity;
import com.adamkali.dwm.model.entity.LanternmothModel;
import com.adamkali.dwm.model.json.EntityModelEmissive;
import com.adamkali.dwm.model.json.EntityModelTextures;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

import java.util.Map;

/** The abdomen and wing spots are drawn full-bright, so the moth shows in dark caverns. */
public class LanternmothRenderer extends MobRenderer<LanternmothEntity, LivingEntityRenderState, LanternmothModel> {
    public LanternmothRenderer(EntityRendererProvider.Context context) {
        super(context, new LanternmothModel(context.bakeLayer(LanternmothModel.LAYER_LOCATION)), 0.25F);
        LanternmothModel glow = new LanternmothModel(
                context.bakeLayer(EntityModelEmissive.emissiveLayer(LanternmothModel.LAYER_LOCATION)));
        this.addLayer(new EmissiveModelLayer<>(
                this,
                Map.of(LanternmothModel.LAYER_LOCATION, glow),
                state -> LanternmothModel.LAYER_LOCATION,
                this::getTextureLocation
        ));
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) {
        return EntityModelTextures.get(LanternmothModel.LAYER_LOCATION);
    }
}
