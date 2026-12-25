package com.adamkali.dwm.model.entity;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.model.json.EntityModelAnimations;
import com.adamkali.dwm.model.json.JsonEntityModel;
import com.adamkali.dwm.model.json.anim.AnimationVariables;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

/**
 * Mesh and animation live in {@code models/entity/frostback.json}, and in {@code frostback_calf.json} for calves.
 */
public class FrostbackModel extends JsonEntityModel<LivingEntityRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "frostback"), "main");
    public static final ModelLayerLocation CALF_LAYER_LOCATION =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "frostback_calf"), "main");

    private static final AnimationVariables<LivingEntityRenderState> VARIABLES = AnimationVariables.<LivingEntityRenderState>living().build();

    public FrostbackModel(ModelPart root, ModelLayerLocation layer) {
        super(root, EntityModelAnimations.get(layer), VARIABLES);
    }
}
