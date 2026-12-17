package com.adamkali.dwm.block;

import com.adamkali.dwm.block.entities.TimeRotorColumnBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Invisible controller of the Toyota time rotor column: a 3x3x5 glass tube of light beams drawn by a block
 * entity renderer from this one block, which stands at the bottom centre of the column. The 44 cells around
 * and above it stay air, so the block's own shape is a single cell.
 */
public class TimeRotorColumnBlock extends BaseEntityBlock {
    public static final MapCodec<TimeRotorColumnBlock> CODEC = simpleCodec(TimeRotorColumnBlock::new);
    /** Light the column gives off. */
    public static final int LIGHT_LEVEL = 12;

    public TimeRotorColumnBlock(Properties settings) {
        super(settings);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TimeRotorColumnBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }
}
