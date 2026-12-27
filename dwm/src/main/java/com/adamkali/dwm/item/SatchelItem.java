package com.adamkali.dwm.item;

import com.adamkali.dwm.inventory.SatchelMenu;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/** A 27-slot bag that is bigger on the inside. Its contents are stored on the item. */
public class SatchelItem extends Item {
    public SatchelItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NonNull InteractionResult use(@NonNull Level level, @NonNull Player player, @NonNull InteractionHand hand) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        ItemStack satchel = player.getItemInHand(hand);
        player.openMenu(new SimpleMenuProvider(
                (containerId, inventory, opener) -> new SatchelMenu(containerId, inventory, hand),
                satchel.getHoverName()
        ));
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.CONSUME;
    }

    /**
     * Same rule as shulker boxes, so neither fits in the other and bags cannot be nested. Vanilla containers that
     * use the rule (shulker boxes and bundles) refuse satchels too.
     */
    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    /** Closing the menu clears the open sprite. This catches copies made while it was open. */
    @Override
    public void inventoryTick(
            @NonNull ItemStack stack,
            @NonNull ServerLevel level,
            @NonNull Entity owner,
            @Nullable EquipmentSlot slot
    ) {
        if (stack.has(DWMDataComponents.SATCHEL_OPEN)
                && !(owner instanceof ServerPlayer player
                && player.containerMenu instanceof SatchelMenu menu
                && menu.isFor(stack))) {
            stack.remove(DWMDataComponents.SATCHEL_OPEN);
        }
    }

    /** Spills the contents when the dropped bag burns or is blown up, as shulker boxes do. */
    @Override
    public void onDestroyed(ItemEntity itemEntity) {
        ItemContainerContents contents =
                itemEntity.getItem().set(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        if (contents != null) {
            ItemUtils.onContainerDestroyed(itemEntity, contents.nonEmptyItemCopyStream());
        }
    }
}
