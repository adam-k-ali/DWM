package com.adamkali.dwm.render.state;

import com.adamkali.dwm.tardis.logic.ConsoleDisplayState;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Direction;

/** Extracted Series 7 console BER state: facing, synced instruments (which carry the rotor colour) and rotor motion. */
public class Series7ConsoleRenderState extends BlockEntityRenderState {
    public Direction facing = Direction.NORTH;
    public ConsoleDisplayState display = ConsoleDisplayState.defaults();
    public float rotorBobOffset;
    /** {@code Time_middle} Y-spin in radians (0 when landed). */
    public float rotorSpinRadians;
}
