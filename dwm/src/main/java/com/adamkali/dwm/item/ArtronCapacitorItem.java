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
import java.util.function.IntSupplier;

/** Permanent tank upgrade, fitted by the owner at the console refueler. See {@link ArtronLogic#tryFitCapacitor}. */
public class ArtronCapacitorItem extends Item {
    /**
     * Capacitors fitted to the viewing player's own TARDIS. The client replaces this with the count the server
     * sends, so the tooltip can show it without pulling client classes into common.
     */
    public static IntSupplier fittedCount = () -> 0;

    public ArtronCapacitorItem(Properties properties) {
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
        tooltip.accept(Component.translatable("dwm.artron_capacitor.tooltip.amount", ArtronLogic.CAPACITOR_BONUS)
                .withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("dwm.artron_capacitor.tooltip.fitted",
                fittedCount.getAsInt(), ArtronLogic.MAX_CAPACITORS).withStyle(ChatFormatting.GRAY));
    }
}
