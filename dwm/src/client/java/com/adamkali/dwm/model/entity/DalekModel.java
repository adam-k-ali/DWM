package com.adamkali.dwm.model.entity;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.model.json.EntityModelAnimations;
import com.adamkali.dwm.model.json.JsonEntityModel;
import com.adamkali.dwm.model.json.anim.AnimationVariables;
import com.adamkali.dwm.entity.DalekFlightFx;
import com.adamkali.dwm.render.state.DalekRenderState;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.Identifier;

/**
 * Mesh and animation live in {@code models/entity/dalek.json}. The skin comes from the entity
 * variant; the JSON {@code texture} is the default variant.
 */
public class DalekModel extends JsonEntityModel<DalekRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "dalek"), "main");

    private static final AnimationVariables<DalekRenderState> VARIABLES = AnimationVariables.<DalekRenderState>living()
            .add("lean_pitch", state -> state.leanPitch)
            .add("lean_roll", state -> state.leanRoll)
            .add("flight_bob", state -> bobOffset(state.ageInTicks, state.flying))
            .build();

    public DalekModel(ModelPart root) {
        this(root, LAYER_LOCATION);
    }

    /** For other Dalek casings: same animation variables, mesh and bindings from {@code layer}'s JSON. */
    protected DalekModel(ModelPart root, ModelLayerLocation layer) {
        super(root, EntityModelAnimations.get(layer), VARIABLES);
    }

    /**
     * Model over {@code root} animated with {@code animationLayer}'s bindings; used for the emissive
     * mesh, which keeps every part name of its chassis.
     */
    public static DalekModel withAnimationOf(ModelPart root, ModelLayerLocation animationLayer) {
        return new DalekModel(root, animationLayer);
    }

    public static float bobOffset(float ageInTicks, boolean flying) {
        return DalekFlightFx.bobOffset(ageInTicks, flying);
    }
}
