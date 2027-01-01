package com.adamkali.dwm.block.plant;

import com.adamkali.dwm.item.DWMItems;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Thal field crop. Farmland-only; generated solely by Thal settlement farm pieces, never as wild decoration. */
public class AshwheatBlock extends CropBlock {

    public AshwheatBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return DWMItems.ASHWHEAT_SEEDS;
    }
}
