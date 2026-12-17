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
 * The Series 7 console minus its glass: the stand, the six sloped panel desks, the collar and the six rotor
 * beams. The beams use the same {@code time_rotor} / {@code Time_middle} bob and spin channels as the First
 * Doctor console, so {@link FirstDoctorConsoleModel#rotorBobOffset} and
 * {@link FirstDoctorConsoleModel#rotorSpinRadians} drive both. Origin is the block's bottom centre; the mesh
 * rises 64 model pixels (four blocks) and is drawn at full height.
 */
public class Series7ConsoleModel extends JsonEntityModel<TardisRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "series_7_console"), "main");

    /** The JSON declares the orange atlas; the renderer swaps in the turquoise one by {@link RotorColour}. */
    public static final Identifier TEXTURE_ORANGE = texture("series_7_console_orange");
    public static final Identifier TEXTURE_TURQUOISE = texture("series_7_console_turquoise");

    public Series7ConsoleModel(ModelPart root) {
        super(root, EntityModelAnimations.get(LAYER_LOCATION), TardisControlVariables.VARIABLES);
    }

    public static Identifier texture(RotorColour colour) {
        return colour == RotorColour.TURQUOISE ? TEXTURE_TURQUOISE : TEXTURE_ORANGE;
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "textures/entity/" + name + ".png");
    }
}
