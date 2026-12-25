package com.adamkali.dwm.block.plant;

import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.item.DWMItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Mondas root crop. It lives off ground heat instead of light and water: any soil holds it, but it only grows
 * while its soil is thermal moss or has thermal moss on one of its four sides.
 */
public class HeatrootBlock extends CropBlock {
    public static final MapCodec<HeatrootBlock> CODEC = simpleCodec(HeatrootBlock::new);
    public static final int MAX_AGE = 3;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
    /** One growth step per this many random ticks on average, about 17 minutes from planting to harvest. */
    private static final int GROWTH_CHANCE = 5;
    private static final VoxelShape[] SHAPES = Block.boxes(MAX_AGE, age -> Block.column(16.0, 0.0, 4 + age * 3));

    public HeatrootBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<HeatrootBlock> codec() {
        return CODEC;
    }

    @Override
    protected IntegerProperty getAgeProperty() {
        return AGE;
    }

    @Override
    public int getMaxAge() {
        return MAX_AGE;
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return DWMItems.HEATROOT;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[this.getAge(state)];
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(BlockTags.SUPPORTS_VEGETATION);
    }

    /** Unlike vanilla crops, no light check. */
    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos soil = pos.below();
        return this.mayPlaceOn(level.getBlockState(soil), level, soil);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!this.isMaxAge(state) && isWarm(level, pos) && random.nextInt(GROWTH_CHANCE) == 0) {
            level.setBlock(pos, this.getStateForAge(this.getAge(state) + 1), 2);
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return super.isValidBonemealTarget(level, pos, state) && isWarm(level, pos);
    }

    @Override
    protected int getBonemealAgeIncrease(Level level) {
        return 1;
    }

    private static boolean isWarm(BlockGetter level, BlockPos pos) {
        BlockPos soil = pos.below();
        if (level.getBlockState(soil).is(DWMBlocks.THERMAL_MOSS)) {
            return true;
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (level.getBlockState(soil.relative(side)).is(DWMBlocks.THERMAL_MOSS)) {
                return true;
            }
        }
        return false;
    }
}
