package com.adamkali.dwm.model.tileentity;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.model.json.EntityModelAnimations;
import com.adamkali.dwm.model.json.JsonEntityModel;
import com.adamkali.dwm.render.state.TardisRenderState;
import com.adamkali.dwm.tardis.logic.RotorColour;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.Identifier;

/**
 * The time rotor column minus its glass: the ceiling hub and the six light beams. The beams use the same
 * {@code time_rotor} / {@code Time_middle} bob and spin channels as the consoles. The mesh is one block's origin
 * (bottom centre of the controller block) and rises 80 model pixels, five blocks.
 */
public class TimeRotorColumnModel extends JsonEntityModel<TardisRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "time_rotor_column"), "main");

    /** The JSON declares the orange atlas; the renderer swaps in the turquoise one by {@link RotorColour}. */
    public static final Identifier TEXTURE_ORANGE = texture("time_rotor_column_orange");
    public static final Identifier TEXTURE_TURQUOISE = texture("time_rotor_column_turquoise");

    public TimeRotorColumnModel(ModelPart root) {
        super(root, EntityModelAnimations.get(LAYER_LOCATION), TardisControlVariables.VARIABLES);
    }

    public static Identifier texture(RotorColour colour) {
        return colour == RotorColour.TURQUOISE ? TEXTURE_TURQUOISE : TEXTURE_ORANGE;
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "textures/entity/" + name + ".png");
    }
}
