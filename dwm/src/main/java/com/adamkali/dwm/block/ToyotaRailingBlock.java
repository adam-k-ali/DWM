package com.adamkali.dwm.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.IronBarsBlock;

/**
 * Toyota gallery railing: a thin silver rail that connects like iron bars (north/east/south/west, waterlogged).
 * The look is data-driven (post + side multipart models); connection and collision are the vanilla bars logic.
 */
public class ToyotaRailingBlock extends IronBarsBlock {
    public static final MapCodec<ToyotaRailingBlock> CODEC = simpleCodec(ToyotaRailingBlock::new);

    public ToyotaRailingBlock(Properties settings) {
        super(settings);
    }

    @Override
    public MapCodec<ToyotaRailingBlock> codec() {
        return CODEC;
    }
}
