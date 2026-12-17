package com.adamkali.dwm.block.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Carries no data; exists so the crown block can have a block entity renderer. */
public class TimeRotorCrownBlockEntity extends BlockEntity {
    public TimeRotorCrownBlockEntity(BlockPos pos, BlockState state) {
        super(DWMBlockEntities.TIME_ROTOR_CROWN_BLOCK_ENTITY, pos, state);
    }
}
