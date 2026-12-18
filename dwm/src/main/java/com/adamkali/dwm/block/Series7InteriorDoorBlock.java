package com.adamkali.dwm.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * The inside of the Series 7 police box doors: a pale double-door bank with window panes, set in a
 * recessed arched frame and a narrowing dark tunnel. A separate, taller block from the classic door:
 * the bank is 3 wide and {@value #BANK_HEIGHT} high (the exterior leaves at their rendered scale), addressed by
 * {@link #ROW} rather than the classic {@code half}. Behaviour (swing, lock, exit, SOTO preview) is shared
 * with {@link TardisInteriorDoorBlock}.
 */
public class Series7InteriorDoorBlock extends TardisInteriorDoorBlock {
    private static final MapCodec<Series7InteriorDoorBlock> CODEC = simpleCodec(Series7InteriorDoorBlock::new);

    public static final int BANK_HEIGHT = 3;
    /** Row of this cell in the bank, counted up from the origin cell. The classic {@code half} stays LOWER. */
    public static final IntegerProperty ROW = IntegerProperty.create("row", 0, BANK_HEIGHT - 1);

    public Series7InteriorDoorBlock(Properties settings) {
        super(settings);
        this.registerDefaultState(this.defaultBlockState().setValue(ROW, 0));
    }

    @Override
    protected MapCodec<TardisInteriorDoorBlock> codec() {
        return CODEC.xmap(b -> (TardisInteriorDoorBlock) b, b -> (Series7InteriorDoorBlock) b);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ROW);
    }

    public static BlockState cellState(Block block, net.minecraft.core.Direction facing, int row, int slot, boolean open) {
        return TardisInteriorDoorBlock.bankCellState(block, facing,
                net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER, slot, open)
                .setValue(ROW, row);
    }
}
