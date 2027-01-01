package com.adamkali.dwm.block.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Block entity of the First Doctor console; all behaviour is in {@link AbstractConsoleBlockEntity}. */
public class FirstDoctorConsoleBlockEntity extends AbstractConsoleBlockEntity {
    public FirstDoctorConsoleBlockEntity(BlockPos pos, BlockState state) {
        super(DWMBlockEntities.FIRST_DOCTOR_CONSOLE_BLOCK_ENTITY, pos, state);
    }
}
