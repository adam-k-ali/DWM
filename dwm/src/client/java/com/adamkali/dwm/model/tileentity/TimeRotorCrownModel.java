package com.adamkali.dwm.model.tileentity;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.model.json.JsonEntityModel;
import com.adamkali.dwm.render.state.TardisRenderState;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.Identifier;

/**
 * The time rotor crown: a collar and fluted dish under two roundel-banded tiers with studded rims and a cap that
 * meets the ceiling. Static; the rim studs are {@code emissive} cubes. The mesh stands on the bottom centre of its
 * controller block and is 32 model pixels (two blocks) tall.
 */
public class TimeRotorCrownModel extends JsonEntityModel<TardisRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "time_rotor_crown"), "main");

    public TimeRotorCrownModel(ModelPart root) {
        super(root);
    }
}
