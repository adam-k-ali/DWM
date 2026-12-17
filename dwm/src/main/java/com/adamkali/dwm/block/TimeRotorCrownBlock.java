package com.adamkali.dwm.block;

import com.adamkali.dwm.block.entities.TimeRotorCrownBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Invisible controller of the Toyota time rotor crown: the stacked, roundel-banded tiers with studded rims and a
 * fluted underside that cap the rotor, two blocks tall and about three blocks across, drawn by a block entity
 * renderer from this one block (bottom centre). The cells around it stay air.
 */
public class TimeRotorCrownBlock extends BaseEntityBlock {
    public static final MapCodec<TimeRotorCrownBlock> CODEC = simpleCodec(TimeRotorCrownBlock::new);
    public static final int LIGHT_LEVEL = 10;

    public TimeRotorCrownBlock(Properties settings) {
        super(settings);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TimeRotorCrownBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }
}
