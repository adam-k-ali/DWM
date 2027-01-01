package com.adamkali.dwm.model.tileentity;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.model.json.JsonEntityModel;
import com.adamkali.dwm.render.state.TardisRenderState;
import com.adamkali.dwm.tardis.logic.RotorColour;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.Identifier;

/**
 * The 12-sided glass tube of the time rotor column, in its own file so it can be drawn last with a translucent
 * render type. Twelve thin panes, not a solid box, so no inner faces show through.
 */
public class TimeRotorColumnGlassModel extends JsonEntityModel<TardisRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "time_rotor_column_glass"), "main");

    public static final Identifier TEXTURE_ORANGE = texture("time_rotor_column_glass");
    public static final Identifier TEXTURE_TURQUOISE = texture("time_rotor_column_glass_turquoise");

    public TimeRotorColumnGlassModel(ModelPart root) {
        super(root);
    }

    public static Identifier texture(RotorColour colour) {
        return colour == RotorColour.TURQUOISE ? TEXTURE_TURQUOISE : TEXTURE_ORANGE;
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "textures/entity/" + name + ".png");
    }
}
