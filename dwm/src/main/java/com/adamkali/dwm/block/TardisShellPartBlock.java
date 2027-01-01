package com.adamkali.dwm.block;

import com.adamkali.dwm.tardis.TardisShellShapes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * An invisible cell of a TARDIS exterior other than the one holding {@link TardisBlock}, so the whole drawn
 * shell can be aimed at and bumped into. It only remembers where its base block is, and hands every
 * interaction to it. Parts fill free cells only, so a shell against a wall simply has fewer of them.
 */
public class TardisShellPartBlock extends Block {
    /** Cell offset from the base block, shifted to start at zero. */
    public static final IntegerProperty X = IntegerProperty.create("x", 0, TardisShellShapes.SPAN - 1);
    public static final IntegerProperty Y = IntegerProperty.create("y", 0, TardisShellShapes.HEIGHT - 1);
    public static final IntegerProperty Z = IntegerProperty.create("z", 0, TardisShellShapes.SPAN - 1);

    private static final int RADIUS = TardisShellShapes.SPAN / 2;

    public TardisShellPartBlock(Properties settings) {
        super(settings);
        this.registerDefaultState(this.stateDefinition.any().setValue(X, RADIUS).setValue(Y, 0).setValue(Z, RADIUS));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(X, Y, Z);
    }

    /** The base block's position for a part, and {@code pos} itself for any other block. */
    public static BlockPos basePos(BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof TardisShellPartBlock)) {
            return pos;
        }
        return pos.offset(RADIUS - state.getValue(X), -state.getValue(Y), RADIUS - state.getValue(Z));
    }

    /** Fills the free cells around the shell at {@code base}. Safe to call repeatedly. */
    public static void syncParts(Level level, BlockPos base) {
        forEachCell(base, (pos, dx, dy, dz) -> {
            if (level.isOutsideBuildHeight(pos) || !level.isLoaded(pos)) {
                return;
            }
            BlockState current = level.getBlockState(pos);
            if (current.is(DWMBlocks.TARDIS_SHELL_PART) || current.is(Blocks.LIGHT)
                    || !current.canBeReplaced() || !current.getFluidState().isEmpty()) {
                return;
            }
            level.setBlock(pos, DWMBlocks.TARDIS_SHELL_PART.defaultBlockState()
                    .setValue(X, dx + RADIUS)
                    .setValue(Y, dy)
                    .setValue(Z, dz + RADIUS), Block.UPDATE_CLIENTS);
        });
    }

    /** Removes the parts belonging to the shell at {@code base}, leaving any neighbouring shell's alone. */
    public static void removeParts(Level level, BlockPos base) {
        forEachCell(base, (pos, dx, dy, dz) -> {
            BlockState current = level.getBlockState(pos);
            if (current.is(DWMBlocks.TARDIS_SHELL_PART) && basePos(pos, current).equals(base)) {
                level.removeBlock(pos, false);
            }
        });
    }

    private interface Cell {
        void accept(BlockPos pos, int dx, int dy, int dz);
    }

    private static void forEachCell(BlockPos base, Cell cell) {
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dy = 0; dy < TardisShellShapes.HEIGHT; dy++) {
                for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                    if (dx != 0 || dy != 0 || dz != 0) {
                        cell.accept(base.offset(dx, dy, dz), dx, dy, dz);
                    }
                }
            }
        }
    }

    private static VoxelShape shape(BlockState state, BlockGetter world, BlockPos pos, boolean collision) {
        return TardisBlock.shellShape(world, basePos(pos, state),
                state.getValue(X) - RADIUS, state.getValue(Y), state.getValue(Z) - RADIUS, collision);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return shape(state, world, pos, false);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return shape(state, world, pos, true);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        BlockPos base = basePos(pos, state);
        BlockState baseState = world.getBlockState(base);
        if (!(baseState.getBlock() instanceof TardisBlock)) {
            return InteractionResult.PASS;
        }
        return baseState.useWithoutItem(world, player, hit.withPosition(base));
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        // Only creative players can break a shell; breaking any of it takes the whole TARDIS.
        BlockPos base = basePos(pos, state);
        if (!level.isClientSide() && level.getBlockState(base).getBlock() instanceof TardisBlock) {
            level.destroyBlock(base, false, player);
        }
        return super.playerWillDestroy(level, pos, state, player);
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
        // Returning air here would destroy the part, with break sound and particles, so clear it on a tick.
        if (isOrphaned(level, pos, state)) {
            ticks.scheduleTick(pos, this, 1);
        }
        return state;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // Catches parts left behind by a removal that skipped the base block's side effects.
        if (isOrphaned(level, pos, state)) {
            level.removeBlock(pos, false);
        }
    }

    private static boolean isOrphaned(LevelReader level, BlockPos pos, BlockState state) {
        return !(level.getBlockState(basePos(pos, state)).getBlock() instanceof TardisBlock);
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(DWMBlocks.TARDIS_BLOCK);
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return true;
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }
}
