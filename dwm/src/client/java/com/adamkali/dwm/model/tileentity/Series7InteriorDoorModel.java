package com.adamkali.dwm.model.tileentity;

import com.adamkali.dwm.DWMReference;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.Identifier;

/** Series 7 interior doors: the classic door geometry and swing, with the Series 7 texture. */
public class Series7InteriorDoorModel extends TardisClassicInteriorDoorModel {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "series_7_interior_door"), "main");

    public Series7InteriorDoorModel(ModelPart root) {
        super(root, LAYER_LOCATION);
    }
}
