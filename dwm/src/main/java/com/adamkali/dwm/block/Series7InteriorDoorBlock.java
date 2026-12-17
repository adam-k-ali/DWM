package com.adamkali.dwm.block;

import com.mojang.serialization.MapCodec;

/**
 * The inside of the Series 7 police box doors: a pale double-door bank with window panes at the top,
 * set in a recessed ribbed frame. Behaves exactly like {@link TardisInteriorDoorBlock} (swing, lock,
 * exit to the exterior, SOTO preview); only the model and texture differ.
 */
public class Series7InteriorDoorBlock extends TardisInteriorDoorBlock {
    private static final MapCodec<Series7InteriorDoorBlock> CODEC = simpleCodec(Series7InteriorDoorBlock::new);

    public Series7InteriorDoorBlock(Properties settings) {
        super(settings);
    }

    @Override
    protected MapCodec<TardisInteriorDoorBlock> codec() {
        return CODEC.xmap(b -> (TardisInteriorDoorBlock) b, b -> (Series7InteriorDoorBlock) b);
    }
}
