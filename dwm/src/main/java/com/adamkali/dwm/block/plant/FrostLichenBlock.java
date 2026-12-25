package com.adamkali.dwm.block.plant;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Flat crust with short tufts that covers the Frost Plains. Grows on any soil. */
public class FrostLichenBlock extends VegetationBlock {
    public static final MapCodec<FrostLichenBlock> CODEC = simpleCodec(FrostLichenBlock::new);
    private static final VoxelShape SHAPE = Block.column(16.0, 0.0, 3.0);

    public FrostLichenBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<FrostLichenBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
