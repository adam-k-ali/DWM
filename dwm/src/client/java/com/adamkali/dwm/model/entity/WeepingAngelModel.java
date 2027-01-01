package com.adamkali.dwm.model.entity;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.model.json.EntityModelAnimations;
import com.adamkali.dwm.model.json.JsonEntityModel;
import com.adamkali.dwm.model.json.anim.AnimationVariables;
import com.adamkali.dwm.render.state.WeepingAngelRenderState;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.Identifier;

/**
 * Mesh and pose bindings live in {@code models/entity/weeping_angel.json}. The stone look comes from the
 * entity variant; the JSON {@code texture} is the default variant. {@code reach} blends the rest pose into
 * the arms-out pose.
 */
public class WeepingAngelModel extends JsonEntityModel<WeepingAngelRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "weeping_angel"), "main");

    private static final AnimationVariables<WeepingAngelRenderState> VARIABLES =
            AnimationVariables.<WeepingAngelRenderState>builder()
                    .add("reach", state -> state.reach)
                    .build();

    public WeepingAngelModel(ModelPart root) {
        super(root, EntityModelAnimations.get(LAYER_LOCATION), VARIABLES);
    }
}
