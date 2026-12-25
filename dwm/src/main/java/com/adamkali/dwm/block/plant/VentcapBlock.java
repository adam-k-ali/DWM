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

/** Glowing cavern fungus. Stands on any full block, like a vanilla mushroom, so cave stone holds it too. */
public class VentcapBlock extends VegetationBlock {
    public static final MapCodec<VentcapBlock> CODEC = simpleCodec(VentcapBlock::new);
    public static final int LIGHT_LEVEL = 10;
    private static final VoxelShape SHAPE = Block.column(12.0, 0.0, 12.0);

    public VentcapBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<VentcapBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.move(state.getOffset(pos));
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.isSolidRender();
    }
}
