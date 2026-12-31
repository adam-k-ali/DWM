package com.adamkali.dwm.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * Angled Toyota hallway wall, four blocks high. Each block is one {@link #ROW} of the slope: stacking walls picks the
 * next row, and an empty-handed use cycles it. {@link #FACING} points the way the wall's back does. The plain, lamp and
 * pipe walls are all this class, so they stack on and sit beside each other.
 */
public class ToyotaHallWallBlock extends HorizontalDirectionalBlock {
    public static final IntegerProperty ROW = IntegerProperty.create("row", 0, ToyotaHallShapes.ROWS - 1);
    private static final MapCodec<ToyotaHallWallBlock> CODEC = simpleCodec(ToyotaHallWallBlock::new);
    private static final int LAMP_LIGHT = 14;

    private final Map<Direction, VoxelShape[]> shapes = new EnumMap<>(Direction.class);

    public ToyotaHallWallBlock(Properties settings) {
        this(settings, (facing, row) -> TardisDecorShapes.rotateHorizontal(ToyotaHallShapes.wall(row), facing));
    }

    /** @param shape the outline of one row for a facing */
    protected ToyotaHallWallBlock(Properties settings, BiFunction<Direction, Integer, VoxelShape> shape) {
        super(settings);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            VoxelShape[] rows = new VoxelShape[ToyotaHallShapes.ROWS];
            for (int row = 0; row < rows.length; row++) {
                rows[row] = shape.apply(facing, row);
            }
            shapes.put(facing, rows);
        }
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ROW, 0));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ROW);
    }

    /** Light of a lamp wall: only the rows that carry a lamp (waist and shoulder) are lit. */
    static int lampLight(BlockState state) {
        return state.getValue(ROW) % 2 == 1 ? LAMP_LIGHT : 0;
    }

    /** The row above {@code row}; a fifth block starts a new wall. */
    static int nextRow(int row) {
        return (row + 1) % ToyotaHallShapes.ROWS;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState state = defaultBlockState().setValue(FACING, placementFacing(ctx));
        BlockState below = ctx.getLevel().getBlockState(ctx.getClickedPos().below());
        return isSameWall(state, below) ? state.setValue(ROW, nextRow(below.getValue(ROW))) : state;
    }

    protected Direction placementFacing(BlockPlaceContext ctx) {
        return TardisDecorShapes.facingForPlacement(ctx.getHorizontalDirection());
    }

    private boolean isSameWall(BlockState state, BlockState other) {
        return joins(other) && other.getValue(FACING) == state.getValue(FACING);
    }

    /** Whether {@code other} is a block this one stacks on and lines up with. */
    protected boolean joins(BlockState other) {
        return other.getBlock() instanceof ToyotaHallWallBlock && !(other.getBlock() instanceof ToyotaHallCornerBlock);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        // Also called when a held item does nothing, so without the hand check a wall could not be stacked by clicking one.
        if (!player.mayBuild() || !player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            level.setBlock(pos, state.setValue(ROW, nextRow(state.getValue(ROW))), Block.UPDATE_ALL);
        }
        return InteractionResult.SUCCESS;
    }

    /** Drops the hidden faces between neighbouring blocks of one wall. */
    @Override
    protected boolean skipRendering(BlockState state, BlockState neighbour, Direction direction) {
        if (!isSameWall(state, neighbour) || direction.getAxis() == state.getValue(FACING).getAxis()) {
            return super.skipRendering(state, neighbour, direction);
        }
        return neighbour.getValue(ROW) == state.getValue(ROW) + direction.getStepY();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return shapes.get(state.getValue(FACING))[state.getValue(ROW)];
    }
}
