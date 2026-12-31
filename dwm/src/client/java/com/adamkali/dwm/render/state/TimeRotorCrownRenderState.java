package com.adamkali.dwm.render.state;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;

/** Extracted time rotor crown state: how far its rings have turned. */
public class TimeRotorCrownRenderState extends BlockEntityRenderState {
    /** Turn of the rings in radians; the model gives each ring its direction. */
    public float spinRadians;
}
