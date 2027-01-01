package com.adamkali.dwm.model.tileentity;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.model.json.EntityModelAnimations;
import com.adamkali.dwm.model.json.JsonEntityModel;
import com.adamkali.dwm.render.state.TardisRenderState;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.Identifier;

/**
 * The time rotor crown: a collar and fluted dish under three roundel-banded rings with studded rims and a cap that
 * meets the ceiling. The three rings ({@code ring_bottom}, {@code ring_middle}, {@code ring_top}) turn by
 * {@code rotor_spin}, seen from above clockwise, anticlockwise and clockwise; the rest is fixed. The rim studs are
 * {@code emissive} cubes. The mesh stands on the bottom centre of its controller block and is 64 model pixels (four
 * blocks) tall.
 */
public class TimeRotorCrownModel extends JsonEntityModel<TardisRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "time_rotor_crown"), "main");

    public TimeRotorCrownModel(ModelPart root) {
        super(root, EntityModelAnimations.get(LAYER_LOCATION), TardisControlVariables.VARIABLES);
    }
}
