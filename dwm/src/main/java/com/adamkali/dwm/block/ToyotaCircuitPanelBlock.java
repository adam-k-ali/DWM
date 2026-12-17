package com.adamkali.dwm.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.Shapes;

/**
 * Toyota wall panel with a copper circuit trace on its front. The trace's orientation is a quarter-turn
 * {@link #ROTATION} (0-3) that an empty-handed use cycles, so one block covers every way a trace can run.
 */
public class ToyotaCircuitPanelBlock extends TardisDecorBlock {
    public static final IntegerProperty ROTATION = IntegerProperty.create("rotation", 0, 3);
    private static final MapCodec<ToyotaCircuitPanelBlock> CODEC = simpleCodec(ToyotaCircuitPanelBlock::new);

    public ToyotaCircuitPanelBlock(Properties settings) {
        super(settings, Shapes.block());
        registerDefaultState(defaultBlockState().setValue(ROTATION, 0));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ROTATION);
    }

    /** The next quarter turn, wrapping 3 -> 0. */
    static int nextRotation(int rotation) {
        return (rotation + 1) & 3;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            level.setBlock(pos, state.setValue(ROTATION, nextRotation(state.getValue(ROTATION))), 3);
        }
        return InteractionResult.SUCCESS;
    }
}
