package com.adamkali.dwm.model.tileentity;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.model.json.JsonEntityModel;
import com.adamkali.dwm.render.state.TardisRenderState;
import com.adamkali.dwm.tardis.logic.RotorColour;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.Identifier;

/**
 * The glass of the Series 7 console, in its own file so it is drawn last with a translucent render type: the
 * twelve-pane rotor tube above the collar and the shorter glass drum of the stand under the desks.
 */
public class Series7ConsoleGlassModel extends JsonEntityModel<TardisRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "series_7_console_glass"), "main");

    public static final Identifier TEXTURE_ORANGE = texture("series_7_console_glass");
    public static final Identifier TEXTURE_TURQUOISE = texture("series_7_console_glass_turquoise");

    public Series7ConsoleGlassModel(ModelPart root) {
        super(root);
    }

    public static Identifier texture(RotorColour colour) {
        return colour == RotorColour.TURQUOISE ? TEXTURE_TURQUOISE : TEXTURE_ORANGE;
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "textures/entity/" + name + ".png");
    }
}
