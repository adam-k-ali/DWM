package com.adamkali.dwm.inventory;

import com.adamkali.dwm.item.DWMDataComponents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ShulkerBoxSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import org.jspecify.annotations.NonNull;

/**
 * Menu for an open satchel. The server writes every change straight back to the held stack, and the menu closes
 * as soon as that exact stack leaves the hand, so contents cannot be duplicated or lost.
 */
public class SatchelMenu extends AbstractContainerMenu {
    public static final int ROWS = 3;
    public static final int COLUMNS = 9;
    public static final int SIZE = ROWS * COLUMNS;
    public static final int SLOTS_LEFT = 8;
    public static final int SLOTS_TOP = 30;
    public static final int INVENTORY_TOP = 96;

    private final SimpleContainer container;
    /** The open satchel. Empty on the client, which only mirrors the slots. */
    private final ItemStack satchel;
    private final InteractionHand hand;
    /** Inventory index of the open satchel, which must stay put, or -1 on the client. */
    private final int lockedInventorySlot;

    /** Client side. The server locks the open satchel's slot and sends the contents. */
    public SatchelMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, InteractionHand.MAIN_HAND, ItemStack.EMPTY, -1);
    }

    public SatchelMenu(int containerId, Inventory inventory, InteractionHand hand) {
        this(containerId, inventory, hand, inventory.player.getItemInHand(hand),
                hand == InteractionHand.MAIN_HAND ? inventory.getSelectedSlot() : Inventory.SLOT_OFFHAND);
    }

    private SatchelMenu(
            int containerId,
            Inventory inventory,
            InteractionHand hand,
            ItemStack satchel,
            int lockedInventorySlot
    ) {
        super(DWMMenuTypes.SATCHEL, containerId);
        this.hand = hand;
        this.satchel = satchel;
        this.lockedInventorySlot = lockedInventorySlot;
        this.container = new SimpleContainer(SIZE);
        satchel.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(container.getItems());
        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                addSlot(new SatchelSlot(container, column + row * COLUMNS,
                        SLOTS_LEFT + column * SLOT_SIZE, SLOTS_TOP + row * SLOT_SIZE));
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new InventorySlot(inventory, column + (row + 1) * 9,
                        SLOTS_LEFT + column * SLOT_SIZE, INVENTORY_TOP + row * SLOT_SIZE));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new InventorySlot(inventory, column, SLOTS_LEFT + column * SLOT_SIZE, INVENTORY_TOP + 58));
        }
        if (!satchel.isEmpty()) {
            satchel.set(DWMDataComponents.SATCHEL_OPEN, Unit.INSTANCE);
        }
    }

    public boolean isFor(ItemStack stack) {
        return stack == satchel;
    }

    private void save() {
        if (!satchel.isEmpty()) {
            satchel.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(container.getItems()));
        }
    }

    @Override
    public boolean stillValid(@NonNull Player player) {
        return !satchel.isEmpty() && player.getItemInHand(hand) == satchel;
    }

    /** Number keys and the offhand key swap by inventory index, so slot locks alone would not stop them. */
    @Override
    public void clicked(int slotIndex, int buttonNum, @NonNull ContainerInput input, @NonNull Player player) {
        if (input == ContainerInput.SWAP && buttonNum == lockedInventorySlot) {
            return;
        }
        super.clicked(slotIndex, buttonNum, input, player);
    }

    @Override
    public @NonNull ItemStack quickMoveStack(@NonNull Player player, int slotIndex) {
        Slot slot = slots.get(slotIndex);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        boolean moved = slotIndex < SIZE
                ? moveItemStackTo(stack, SIZE, slots.size(), true)
                : moveItemStackTo(stack, 0, SIZE, false);
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    @Override
    public void removed(@NonNull Player player) {
        super.removed(player);
        satchel.remove(DWMDataComponents.SATCHEL_OPEN);
    }

    private final class SatchelSlot extends ShulkerBoxSlot {
        private SatchelSlot(SimpleContainer container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public void setChanged() {
            super.setChanged();
            save();
        }
    }

    private final class InventorySlot extends Slot {
        private InventorySlot(Inventory inventory, int slot, int x, int y) {
            super(inventory, slot, x, y);
        }

        @Override
        public boolean mayPickup(@NonNull Player player) {
            return getContainerSlot() != lockedInventorySlot;
        }

        @Override
        public boolean mayPlace(@NonNull ItemStack stack) {
            return getContainerSlot() != lockedInventorySlot;
        }
    }
}
