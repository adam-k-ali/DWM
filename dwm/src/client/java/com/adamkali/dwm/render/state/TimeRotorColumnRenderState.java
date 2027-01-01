package com.adamkali.dwm.render.state;

import com.adamkali.dwm.tardis.logic.RotorColour;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;

/** Extracted time rotor column state: the rotor colour and the bob and spin of its beams. */
public class TimeRotorColumnRenderState extends BlockEntityRenderState {
    public RotorColour colour = RotorColour.DEFAULT;
    /** {@code time_rotor} vertical offset in model pixels (0 at rest, never above). */
    public float rotorBobOffset;
    /** {@code Time_middle} Y-spin in radians. */
    public float rotorSpinRadians;
}
