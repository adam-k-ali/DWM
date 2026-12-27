package com.adamkali.dwm.guide;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.gui.FieldGuideScreen;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ComponentRenderUtils;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/**
 * Shopping list for the recipe pinned in the Field Guide, on the right edge of the screen below status effects.
 */
@Environment(EnvType.CLIENT)
public final class FieldGuidePinnedHud {
    private static final Identifier ELEMENT_ID =
            Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "field_guide_pinned_recipe");
    private static final int WIDTH = 120;
    private static final int ROW_HEIGHT = 18;
    private static final int EDGE_INSET = 8;
    private static final int TOP = 60;
    private static final int TEXT_X = 20;
    private static final int TITLE_COLOR = 0xFFFFFFFF;
    private static final int NAME_COLOR = 0xFFAAAAAA;
    private static final int READY_COLOR = 0xFF55FF55;
    private static final int MISSING_COLOR = 0xFFFF5555;

    private FieldGuidePinnedHud() {
    }

    public static void initialize() {
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, ELEMENT_ID, FieldGuidePinnedHud::extract);
    }

    private static void extract(GuiGraphicsExtractor graphics, DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        Identifier pinned = FieldGuideProgress.get().pinnedRecipe();
        if (pinned == null || client.player == null || client.gui.screen() instanceof FieldGuideScreen) {
            return;
        }
        FieldGuideRecipes.view(client, pinned)
                .ifPresent(view -> render(graphics, client.font, view, client.player.getInventory()));
    }

    private static void render(
            GuiGraphicsExtractor graphics,
            Font font,
            FieldGuideRecipes.View view,
            Inventory inventory
    ) {
        int x = graphics.guiWidth() - WIDTH - EDGE_INSET;
        int y = TOP;
        TooltipRenderUtil.extractTooltipBackground(
                graphics,
                x,
                y,
                WIDTH,
                ROW_HEIGHT * (view.ingredients().size() + 1),
                null
        );
        graphics.fakeItem(view.result(), x, y);
        drawName(graphics, font, view.result().getHoverName(), x + TEXT_X, y + 4, WIDTH - TEXT_X, TITLE_COLOR);
        for (FieldGuideRecipes.Ingredient ingredient : view.ingredients()) {
            y += ROW_HEIGHT;
            int have = ingredient.have(inventory);
            String count = have + "/" + ingredient.needed();
            int countX = x + WIDTH - font.width(count);
            graphics.fakeItem(ingredient.shown(), x, y);
            drawName(
                    graphics,
                    font,
                    ingredient.shown().getHoverName(),
                    x + TEXT_X,
                    y + 4,
                    countX - x - TEXT_X - 4,
                    NAME_COLOR
            );
            graphics.text(font, count, countX, y + 4, have >= ingredient.needed() ? READY_COLOR : MISSING_COLOR);
        }
    }

    private static void drawName(
            GuiGraphicsExtractor graphics,
            Font font,
            Component name,
            int x,
            int y,
            int maxWidth,
            int color
    ) {
        graphics.text(
                font,
                font.width(name) > maxWidth
                        ? ComponentRenderUtils.clipText(name, font, maxWidth)
                        : name.getVisualOrderText(),
                x,
                y,
                color
        );
    }
}
