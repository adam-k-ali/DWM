package com.adamkali.dwm.model.tileentity;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.model.json.EntityModelAnimations;
import com.adamkali.dwm.model.json.JsonEntityModel;
import com.adamkali.dwm.model.json.anim.AnimationVariables;
import com.adamkali.dwm.render.state.TardisRenderState;
import java.util.List;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.Identifier;

/**
 * One mesh of the Series 7 console's controls ({@code models/entity/series_7_controls/<name>.json}, all sharing
 * {@code series_7_controls.png}). Interactive controls are one mesh each, centred on their mount; the decor of each
 * panel is one mesh in deck coordinates. Part poses are driven by the eased {@code s7_*} channels (see
 * {@code Series7ControlAnimator}) and the reader {@code needle}.
 */
public class Series7ControlModel extends JsonEntityModel<TardisRenderState> {
    /** Every mesh name, i.e. every file in {@code series_7_controls/}. */
    public static final List<String> NAMES = List.of(
            "fader_oxygen", "fader_pressure", "fader_temperature", "fader_radiation", "panes", "grip", "dome",
            "gauge", "redlever", "navdish", "heavy", "switch", "gate", "dial", "tap_x", "tap_y", "tap_z", "monitor",
            "decor_1", "decor_3", "decor_4", "decor_5", "decor_6");

    /** Eased channels the control meshes read, 0 to 1 unless noted. */
    public static final String TWIST = "s7_twist";
    public static final String DIAL = "s7_dial";
    public static final String LIT = "s7_lit";
    public static final String LOCK_X = "s7_lock_x";
    public static final String LOCK_Y = "s7_lock_y";
    public static final String LOCK_Z = "s7_lock_z";
    public static final String MATERIALISE = "s7_mat";
    public static final String FLICK = "s7_flick";
    public static final String STAB_OFF = "s7_stab_off";
    public static final String ARS = "s7_ars";

    public static final AnimationVariables<TardisRenderState> VARIABLES = AnimationVariables.<TardisRenderState>builder()
            .add("needle", TardisRenderState::getNeedle)
            .add(TWIST, s -> s.getChannel(TWIST))
            .add(DIAL, s -> s.getChannel(DIAL))
            .add(LIT, s -> s.getChannel(LIT))
            .add(LOCK_X, s -> s.getChannel(LOCK_X))
            .add(LOCK_Y, s -> s.getChannel(LOCK_Y))
            .add(LOCK_Z, s -> s.getChannel(LOCK_Z))
            .add(MATERIALISE, s -> s.getChannel(MATERIALISE))
            .add(FLICK, s -> s.getChannel(FLICK))
            .add(STAB_OFF, s -> s.getChannel(STAB_OFF))
            .add(ARS, s -> s.getChannel(ARS))
            .build();

    public Series7ControlModel(ModelPart root, ModelLayerLocation layer) {
        super(root, EntityModelAnimations.get(layer), VARIABLES);
    }

    public static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(
                Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "series_7_controls/" + name), "main");
    }
}
