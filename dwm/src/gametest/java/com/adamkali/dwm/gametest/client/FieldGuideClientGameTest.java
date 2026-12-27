package com.adamkali.dwm.gametest.client;

import com.adamkali.dwm.gui.FieldGuideScreen;
import com.adamkali.dwm.guide.FieldGuideProgress;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/**
 * Walks through the Field Guide with real clicks and saves a {@code field_guide_*.png} for each kind of spread,
 * plus the recipe pinned to the HUD.
 */
@ClientGameTestCategory(GameTestCategory.ITEMS_UI)
public class FieldGuideClientGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            ClientGameTestSupport.stage(world.getServer(), "survival");
            world.getServer().runCommand("give @a minecraft:iron_ingot 12");
            world.getServer().runCommand("give @a minecraft:glass_pane 4");
            context.runOnClient(client -> FieldGuideProgress.get().reset());

            context.setScreen(FieldGuideScreen::new);
            context.waitForScreen(FieldGuideScreen.class);
            shoot(context, "contents");

            click(context, "dwm.guide.chapter.sonic");
            click(context, "dwm.guide.page.craft_sonic.title");
            shoot(context, "craft_sonic");
            click(context, "dwm.guide.recipe.pin");
            click(context, "block.minecraft.glass_pane");
            shoot(context, "ingredient_recipe");
            click(context, "dwm.guide.recipe.back");
            click(context, "dwm.guide.page.doctor_variants.title");
            shoot(context, "doctor_variants");

            click(context, "dwm.guide.chapter.circuits");
            shoot(context, "contents_circuits");
            click(context, "dwm.guide.page.late_circuits.title");
            click(context, "dwm.guide.recipe.path.zeiton");
            shoot(context, "late_circuits");

            click(context, "dwm.guide.chapter.console_room");
            click(context, "dwm.guide.page.tardis_wall.title");
            shoot(context, "tardis_wall");

            click(context, "dwm.guide.chapter.sonic");
            click(context, "dwm.guide.page.tardis_settings.title");
            shoot(context, "text_only");
            click(context, "dwm.guide.chapter.sonic");
            shoot(context, "contents_read");

            context.setScreen(() -> null);
            shoot(context, "pinned_hud");
            context.runOnClient(client -> FieldGuideProgress.get().reset());
        }
    }

    private static void click(ClientGameTestContext context, String translationKey) {
        context.clickScreenButton(translationKey);
        context.waitTicks(2);
    }

    private static void shoot(ClientGameTestContext context, String name) {
        context.waitTicks(10);
        ClientGameTestSupport.clearToasts(context);
        ClientGameTestSupport.screenshot(context, "field_guide_" + name);
    }
}
