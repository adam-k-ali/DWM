package com.adamkali.dwm.model.tileentity;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.model.json.JsonEntityModel;
import com.adamkali.dwm.render.state.TardisRenderState;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.Identifier;

/**
 * Chalkboard block entity mesh. One baked copy exists per combination of neighbouring boards (see
 * {@link #hideSharedParts}) because part visibility is read when the deferred submission is drawn.
 */
public class ToyotaChalkboardModel extends JsonEntityModel<TardisRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "toyota_chalkboard"), "main");

    public static final int LEFT = 1;
    public static final int RIGHT = 2;
    public static final int UP = 4;
    public static final int DOWN = 8;
    public static final int MASKS = 16;

    public ToyotaChalkboardModel(ModelPart root) {
        super(root);
    }

    /** Hides the frame, corners, tray and duster that a neighbour on the given sides makes redundant. */
    public void hideSharedParts(int mask) {
        boolean left = (mask & LEFT) != 0;
        boolean right = (mask & RIGHT) != 0;
        boolean up = (mask & UP) != 0;
        boolean down = (mask & DOWN) != 0;
        root.getChild("frame_top").visible = !up;
        root.getChild("frame_bottom").visible = !down;
        root.getChild("frame_left").visible = !left;
        root.getChild("frame_right").visible = !right;
        root.getChild("corner_tl").visible = !(left && up);
        root.getChild("corner_tr").visible = !(right && up);
        root.getChild("corner_bl").visible = !(left && down);
        root.getChild("corner_br").visible = !(right && down);
        ModelPart tray = root.getChild("tray");
        tray.visible = !down;
        tray.getChild("duster").visible = !right;
    }
}
