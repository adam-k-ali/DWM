package com.adamkali.dwm.gametest.client;

import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.entities.TardisBlockEntity;
import com.adamkali.dwm.gui.SatchelScreen;
import com.adamkali.dwm.item.ArtronCapacitorItem;
import com.adamkali.dwm.item.DWMItems;
import com.adamkali.dwm.item.SonicFieldMode;
import com.adamkali.dwm.item.SonicStateLogic;
import com.adamkali.dwm.item.SonicSurveyLogic;
import com.adamkali.dwm.network.SyncArtronCapacitorsS2CPayload;
import com.adamkali.dwm.render.SonicFieldModeHudController;
import com.adamkali.dwm.render.SonicSurveyClientFx;
import com.adamkali.dwm.tardis.data.TardisDataLoader;
import com.adamkali.dwm.tardis.data.model.TardisDataModel;
import com.adamkali.dwm.tardis.logic.ArtronLogic;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.function.Predicate;

/**
 * Rescue rewards: the satchel screen with the mouse on either side ({@code satchel_left}, {@code satchel_right}),
 * the satchel held open ({@code satchel_held_open}), a Survey pulse through stone ({@code sonic_survey_outlines}),
 * and Survey on the mode wheel ({@code sonic_survey_carousel}).
 */
@ClientGameTestCategory(GameTestCategory.ITEMS_UI)
public class RescueRewardsClientGameTest implements FabricClientGameTest {
    private static final int WAIT_TICKS = 200;

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            ClientGameTestSupport.stage(world.getServer(), "survival");
            context.waitTicks(20);
            satchel(context, world.getServer());
            survey(context, world.getServer());
            capacitorCount(context, world.getServer());
        }
    }

    /** The capacitor tooltip counts what is fitted to the player's own TARDIS, which only the server knows. */
    private static void capacitorCount(ClientGameTestContext context, TestServerContext server) {
        server.runOnServer(minecraft -> {
            var player = minecraft.getPlayerList().getPlayers().getFirst();
            BlockPos pos = new BlockPos(0, ClientGameTestSupport.PAD_Y, 10);
            minecraft.overworld().setBlock(pos, DWMBlocks.TARDIS_BLOCK.defaultBlockState(), 3);
            if (!(minecraft.overworld().getBlockEntity(pos) instanceof TardisBlockEntity shell)) {
                throw new AssertionError("Expected a TardisBlockEntity at " + pos);
            }
            TardisDataModel model = TardisDataLoader.get(shell.getTardisId());
            model.setOwner(player.getUUID());
            ArtronLogic.tryFitCapacitor(model);
            SyncArtronCapacitorsS2CPayload.sendTo(player);
        });
        context.waitFor((Predicate<Minecraft>) client -> ArtronCapacitorItem.fittedCount.getAsInt() == 1, WAIT_TICKS);
    }

    private static void satchel(ClientGameTestContext context, TestServerContext server) {
        server.runOnServer(minecraft -> {
            var player = minecraft.getPlayerList().getPlayers().getFirst();
            ItemStack satchel = new ItemStack(DWMItems.SATCHEL);
            satchel.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(
                    new ItemStack(DWMItems.ZEITON_CRYSTALS, 12), ItemStack.EMPTY,
                    new ItemStack(Items.TORCH, 64), new ItemStack(DWMItems.ARTRON_CELL, 3))));
            player.setItemInHand(InteractionHand.MAIN_HAND, satchel);
            player.getInventory().setItem(1, new ItemStack(DWMItems.ARTRON_CELL, 16));
            player.getInventory().setItem(2, new ItemStack(DWMItems.ARTRON_CAPACITOR));
            player.getInventory().setItem(3, new ItemStack(DWMItems.SONIC_SETTING_SURVEY));
            player.getInventory().setItem(4, new ItemStack(DWMItems.SATCHEL));
        });
        context.waitTicks(10);
        use(context);
        context.waitFor((Predicate<Minecraft>) client -> client.gui.screen() instanceof SatchelScreen, WAIT_TICKS);
        moveMouse(context, 0.02, 0.1);
        context.waitTicks(5);
        ClientGameTestSupport.clearToasts(context);
        context.waitTicks(1);
        ClientGameTestSupport.screenshot(context, "satchel_left");
        moveMouse(context, 0.98, 0.9);
        context.waitTicks(2);
        ClientGameTestSupport.screenshot(context, "satchel_right");
        context.setScreen(() -> null);
        context.waitTicks(1);
        ClientGameTestSupport.screenshot(context, "satchel_held_open");
        server.runOnServer(minecraft -> minecraft.getPlayerList().getPlayers().getFirst().closeContainer());
    }

    private static void survey(ClientGameTestContext context, TestServerContext server) {
        server.runOnServer(minecraft -> {
            SonicSurveyLogic.clearCooldowns();
            var level = minecraft.overworld();
            BlockPos.betweenClosed(-5, ClientGameTestSupport.PAD_Y, 4, 5, ClientGameTestSupport.PAD_Y + 4, 8)
                    .forEach(pos -> level.setBlock(pos, Blocks.STONE.defaultBlockState(), 3));
            Block[] ores = {DWMBlocks.ZEITON_ORE, Blocks.GOLD_ORE, DWMBlocks.AZBANTIUM_ORE,
                    Blocks.DIAMOND_ORE, Blocks.CHEST};
            for (int i = 0; i < ores.length; i++) {
                level.setBlock(new BlockPos(4 - 2 * i, ClientGameTestSupport.PAD_Y + 1, 5),
                        ores[i].defaultBlockState(), 3);
            }
            ItemStack sonic = SonicStateLogic.openOnlyStack(new ItemStack(DWMItems.SONIC_THIRD_DOCTOR));
            SonicStateLogic.install(sonic, SonicFieldMode.SURVEY);
            SonicStateLogic.select(sonic, SonicFieldMode.SURVEY);
            minecraft.getPlayerList().getPlayers().getFirst().setItemInHand(InteractionHand.MAIN_HAND, sonic);
        });
        context.waitTicks(20);
        use(context);
        context.waitFor((Predicate<Minecraft>) client -> SonicSurveyClientFx.activeOutlines() == 5, WAIT_TICKS);
        context.waitTicks(5);
        ClientGameTestSupport.clearToasts(context);
        context.waitTicks(1);
        ClientGameTestSupport.screenshot(context, "sonic_survey_outlines");

        context.getInput().holdKey(options -> options.keyShift);
        context.waitTicks(2);
        context.runOnClient(client -> SonicFieldModeHudController.open(client.player.getMainHandItem()));
        context.waitTicks(20);
        ClientGameTestSupport.screenshot(context, "sonic_survey_carousel");
        context.getInput().releaseKey(options -> options.keyShift);
        context.waitFor((Predicate<Minecraft>) client -> SonicSurveyClientFx.activeOutlines() == 0, WAIT_TICKS);
    }

    private static void use(ClientGameTestContext context) {
        context.getInput().pressKey(options -> options.keyUse);
    }

    /** Moves the mouse to a fraction of the window's width and height. */
    private static void moveMouse(ClientGameTestContext context, double x, double y) {
        double[] window = context.computeOnClient(client -> new double[]{
                client.getWindow().getScreenWidth(), client.getWindow().getScreenHeight()});
        context.getInput().setCursorPos(window[0] * x, window[1] * y);
    }
}
