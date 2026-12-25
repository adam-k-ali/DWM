package com.adamkali.dwm.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Hallway wall with pipes along it. A frame only fills half of its own block, so beside one the pipes carry on across
 * the gap ({@link #LEFT}/{@link #RIGHT}, seen facing the wall) instead of stopping short.
 */
public class ToyotaHallPipeWallBlock extends ToyotaHallWallBlock {
    public static final BooleanProperty LEFT = BooleanProperty.create("left");
    public static final BooleanProperty RIGHT = BooleanProperty.create("right");
    private static final MapCodec<ToyotaHallPipeWallBlock> CODEC = simpleCodec(ToyotaHallPipeWallBlock::new);

    public ToyotaHallPipeWallBlock(Properties settings) {
        super(settings);
        registerDefaultState(defaultBlockState().setValue(LEFT, false).setValue(RIGHT, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LEFT, RIGHT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState state = super.getStateForPlacement(ctx);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            state = connect(state, side, ctx.getLevel().getBlockState(ctx.getClickedPos().relative(side)));
        }
        return state;
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            LevelReader level,
            ScheduledTickAccess ticks,
            BlockPos pos,
            Direction directionToNeighbour,
            BlockPos neighbourPos,
            BlockState neighbourState,
            RandomSource random
    ) {
        return connect(super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random),
                directionToNeighbour, neighbourState);
    }

    /** Reaches towards {@code side} when the block there is a frame standing against its far edge. */
    static BlockState connect(BlockState state, Direction side, BlockState neighbour) {
        boolean gap = neighbour.getBlock() instanceof ToyotaHallFrameBlock && neighbour.getValue(FACING) == side;
        if (side == state.getValue(FACING).getCounterClockWise()) {
            return state.setValue(LEFT, gap);
        }
        return side == state.getValue(FACING).getClockWise() ? state.setValue(RIGHT, gap) : state;
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        BlockState mirrored = super.mirror(state, mirror);
        return mirror == Mirror.NONE ? mirrored
                : mirrored.setValue(LEFT, state.getValue(RIGHT)).setValue(RIGHT, state.getValue(LEFT));
    }
}
