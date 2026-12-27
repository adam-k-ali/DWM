package com.adamkali.dwm.item;

import com.adamkali.dwm.tardis.logic.ArtronLogic;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jspecify.annotations.NonNull;

import java.util.function.Consumer;

/** Single-use artron refill. The console refueler consumes it, see {@link ArtronLogic#tryFill}. */
public class ArtronCellItem extends Item {
    public ArtronCellItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(
            @NonNull ItemStack stack,
            @NonNull TooltipContext context,
            @NonNull TooltipDisplay display,
            @NonNull Consumer<Component> tooltip,
            @NonNull TooltipFlag flag
    ) {
        tooltip.accept(Component.translatable("dwm.artron_cell.tooltip.amount", ArtronLogic.CELL_FILL_AMOUNT)
                .withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("dwm.artron_cell.tooltip.use").withStyle(ChatFormatting.GRAY));
    }
}
