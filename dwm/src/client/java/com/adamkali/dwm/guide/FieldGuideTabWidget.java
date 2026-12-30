package com.adamkali.dwm.guide;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * Chapter tab on the left edge of the book, drawn with the vanilla recipe book tab sprites.
 */
@Environment(EnvType.CLIENT)
public final class FieldGuideTabWidget extends Button {
    private static final Identifier SPRITE = Identifier.withDefaultNamespace("recipe_book/tab");
    private static final Identifier SELECTED_SPRITE = Identifier.withDefaultNamespace("recipe_book/tab_selected");

    private final ItemStack icon;
    private final boolean selected;

    public FieldGuideTabWidget(int x, int y, Component chapter, ItemStack icon, boolean selected, OnPress onPress) {
        super(
                selected ? x - FieldGuideBookLayout.TAB_SELECTED_SHIFT : x,
                y,
                FieldGuideBookLayout.TAB_WIDTH,
                FieldGuideBookLayout.TAB_HEIGHT,
                chapter,
                onPress,
                DEFAULT_NARRATION
        );
        this.icon = icon;
        this.selected = selected;
        setTooltip(Tooltip.create(chapter));
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        graphics.blitSprite(
                RenderPipelines.GUI_TEXTURED,
                selected ? SELECTED_SPRITE : SPRITE,
                getX(),
                getY(),
                width,
                height
        );
        graphics.fakeItem(icon, getX() + (selected ? 9 : 6), getY() + 5);
    }

    @Override
    public boolean shouldTakeFocusAfterInteraction() {
        return false;
    }
}
