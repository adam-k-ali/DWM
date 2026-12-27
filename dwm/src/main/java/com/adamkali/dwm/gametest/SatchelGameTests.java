package com.adamkali.dwm.gametest;

import com.adamkali.dwm.inventory.SatchelMenu;
import com.adamkali.dwm.item.DWMDataComponents;
import com.adamkali.dwm.item.DWMItems;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;

public class SatchelGameTests {
    private static final int HOTBAR_START = SatchelMenu.SIZE + 27;

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void contents_stayWithTheBag(GameTestHelper context) {
        ServerPlayer player = playerHoldingSatchel(context);
        ItemStack satchel = player.getMainHandItem();
        player.getInventory().setItem(9, new ItemStack(Items.DIAMOND, 5));
        SatchelMenu menu = open(player);
        check(satchel.has(DWMDataComponents.SATCHEL_OPEN), "Open satchel should show the open sprite");

        menu.clicked(SatchelMenu.SIZE, 0, ContainerInput.QUICK_MOVE, player);
        check(player.getInventory().getItem(9).isEmpty(), "Shift-click should move the diamonds");
        check(count(satchel, Items.DIAMOND) == 5, "Contents must be saved on the item at once");

        player.closeContainer();
        check(!satchel.has(DWMDataComponents.SATCHEL_OPEN), "Closing should restore the closed sprite");
        check(open(player).getSlot(0).getItem().is(Items.DIAMOND), "Reopening should show the diamonds");

        // Take half back out by hand.
        player.containerMenu.clicked(0, 1, ContainerInput.PICKUP, player);
        check(count(satchel, Items.DIAMOND) == 2, "Taking items must update the item");
        player.closeContainer();
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void refusesSatchelsAndShulkerBoxes(GameTestHelper context) {
        ServerPlayer player = playerHoldingSatchel(context);
        SatchelMenu menu = open(player);
        for (Item item : new Item[]{DWMItems.SATCHEL, Items.SHULKER_BOX}) {
            player.getInventory().setItem(9, new ItemStack(item));
            menu.clicked(SatchelMenu.SIZE, 0, ContainerInput.QUICK_MOVE, player);
            menu.clicked(SatchelMenu.SIZE, 0, ContainerInput.PICKUP, player);
            menu.clicked(0, 0, ContainerInput.PICKUP, player);
            check(menu.getCarried().is(item) && !menu.getSlot(0).hasItem(), item + " must not fit in a satchel");
            menu.setCarried(ItemStack.EMPTY);
        }
        player.closeContainer();
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void openSatchel_cannotBeMoved(GameTestHelper context) {
        ServerPlayer player = playerHoldingSatchel(context);
        ItemStack satchel = player.getMainHandItem();
        SatchelMenu menu = open(player);
        int held = HOTBAR_START + player.getInventory().getSelectedSlot();

        menu.clicked(held, 0, ContainerInput.PICKUP, player);
        menu.clicked(held, 0, ContainerInput.QUICK_MOVE, player);
        menu.clicked(held, 1, ContainerInput.THROW, player);
        menu.clicked(held, 5, ContainerInput.SWAP, player);
        menu.clicked(0, player.getInventory().getSelectedSlot(), ContainerInput.SWAP, player);
        menu.clicked(SatchelMenu.SIZE, player.getInventory().getSelectedSlot(), ContainerInput.SWAP, player);
        check(player.getMainHandItem() == satchel && menu.getCarried().isEmpty(), "The open satchel must stay put");
        check(menu.stillValid(player), "The menu should still be valid");

        player.getInventory().setItem(player.getInventory().getSelectedSlot(), ItemStack.EMPTY);
        check(!menu.stillValid(player), "The menu must close once the satchel leaves the hand");
        player.closeContainer();
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void offhandSatchel_cannotBeSwappedOut(GameTestHelper context) {
        ServerPlayer player = context.makeMockServerPlayerInLevel();
        ItemStack satchel = new ItemStack(DWMItems.SATCHEL);
        player.setItemInHand(InteractionHand.OFF_HAND, satchel);
        satchel.use(context.getLevel(), player, InteractionHand.OFF_HAND);
        player.containerMenu.clicked(SatchelMenu.SIZE, Inventory.SLOT_OFFHAND, ContainerInput.SWAP, player);
        check(player.getOffhandItem() == satchel, "The open satchel must stay in the offhand");
        player.closeContainer();
        context.succeed();
    }

    private static ServerPlayer playerHoldingSatchel(GameTestHelper context) {
        ServerPlayer player = context.makeMockServerPlayerInLevel();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(DWMItems.SATCHEL));
        return player;
    }

    private static SatchelMenu open(ServerPlayer player) {
        player.getMainHandItem().use(player.level(), player, InteractionHand.MAIN_HAND);
        if (player.containerMenu instanceof SatchelMenu menu) {
            return menu;
        }
        throw new AssertionError("Using the satchel should open it");
    }

    private static int count(ItemStack satchel, Item item) {
        return satchel.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
                .nonEmptyItemCopyStream()
                .filter(stack -> stack.is(item))
                .mapToInt(ItemStack::getCount)
                .sum();
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
