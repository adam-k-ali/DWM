package com.adamkali.dwm.render.state;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

/** Extracted facing, easel flag, neighbour mask and the board's canvas texture for one chalkboard. */
public class ChalkboardRenderState extends BlockEntityRenderState {
    public Direction facing = Direction.NORTH;
    public boolean easel;
    public int neighbourMask;
    public @Nullable Identifier canvasTexture;
}
