package com.adamkali.dwm.guide;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Inventory slot on a book page. Shows the item's tooltip, and can be clicked when it has an action.
 */
@Environment(EnvType.CLIENT)
public final class FieldGuideSlotWidget extends Button {
    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");

    private final Minecraft client;
    private final List<ItemStack> options;
    private @Nullable Component hint;
    private boolean selected;
    private int count;
    private BooleanSupplier missing = () -> false;

    /**
     * @param options items that fit the slot; several cycle
     * @param onClick receives the item shown when the slot is clicked, or null if the slot is only informative
     */
    public FieldGuideSlotWidget(
            Minecraft client,
            int x,
            int y,
            List<ItemStack> options,
            @Nullable Consumer<ItemStack> onClick
    ) {
        super(
                x,
                y,
                FieldGuideBookLayout.SLOT_SIZE,
                FieldGuideBookLayout.SLOT_SIZE,
                options.getFirst().getHoverName(),
                button -> {
                    if (onClick != null) {
                        onClick.accept(FieldGuideRecipes.shown(options));
                    }
                },
                DEFAULT_NARRATION
        );
        this.client = client;
        this.options = List.copyOf(options);
        this.count = options.getFirst().getCount();
        this.active = onClick != null;
    }

    /** Extra tooltip line that explains what a click does. */
    public FieldGuideSlotWidget hint(Component hint) {
        this.hint = hint;
        return this;
    }

    public FieldGuideSlotWidget selected(boolean selected) {
        this.selected = selected;
        return this;
    }

    public FieldGuideSlotWidget count(int count) {
        this.count = count;
        return this;
    }

    /** Tints the slot red while the supplier is true. */
    public FieldGuideSlotWidget missingWhen(BooleanSupplier missing) {
        this.missing = missing;
        return this;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        if (selected) {
            graphics.outline(getX() - 1, getY() - 1, width + 2, height + 2, FieldGuideBookLayout.LINK_COLOR);
        }
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_SPRITE, getX(), getY(), width, height);
        ItemStack stack = FieldGuideRecipes.shown(options);
        int itemX = getX() + 1;
        int itemY = getY() + 1;
        graphics.fakeItem(stack, itemX, itemY);
        if (missing.getAsBoolean()) {
            graphics.fill(itemX, itemY, itemX + 16, itemY + 16, FieldGuideBookLayout.SLOT_MISSING_COLOR);
        }
        if (count > 1) {
            graphics.itemDecorations(client.font, stack, itemX, itemY, String.valueOf(count));
        }
        if (isHoveredOrFocused()) {
            graphics.fill(itemX, itemY, itemX + 16, itemY + 16, FieldGuideBookLayout.SLOT_HOVER_COLOR);
        }
        if (isHovered()) {
            List<Component> lines = new ArrayList<>(Screen.getTooltipFromItem(client, stack));
            if (hint != null) {
                lines.add(hint.copy().withStyle(ChatFormatting.GRAY));
            }
            graphics.setComponentTooltipForNextFrame(client.font, lines, mouseX, mouseY);
        }
    }

    @Override
    public boolean shouldTakeFocusAfterInteraction() {
        return false;
    }
}
