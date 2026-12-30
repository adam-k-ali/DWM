package com.adamkali.dwm.guide;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ComponentRenderUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Clickable line of text on a book page: a chapter, topic, search result or link.
 */
@Environment(EnvType.CLIENT)
public final class FieldGuideRowWidget extends Button {
    private static final Component TICK = Component.literal("✔");
    private static final int ICON_SIZE = 16;
    private static final int GAP = 3;

    private final Font font;
    private final Look look;

    /**
     * @param icon     drawn before the text, or empty
     * @param subtitle muted second line, or null
     * @param color    text colour
     * @param padding  space before the text and after the tick
     * @param ticked   whether to show the "read" tick
     * @param selected whether the row is highlighted
     * @param link     underline on hover instead of shading the row
     */
    public record Look(
            ItemStack icon,
            @Nullable Component subtitle,
            int color,
            int padding,
            boolean ticked,
            boolean selected,
            boolean link
    ) {
        public static Look link(ItemStack icon) {
            return new Look(icon, null, FieldGuideBookLayout.LINK_COLOR, 0, false, false, true);
        }
    }

    public FieldGuideRowWidget(
            Font font,
            int x,
            int y,
            int width,
            int height,
            Component message,
            Look look,
            OnPress onPress
    ) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        this.font = font;
        this.look = look;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        boolean highlighted = isHoveredOrFocused();
        if (look.selected()) {
            graphics.fill(getX(), getY(), getRight(), getBottom(), FieldGuideBookLayout.ROW_SELECTED_COLOR);
        } else if (highlighted && !look.link()) {
            graphics.fill(getX(), getY(), getRight(), getBottom(), FieldGuideBookLayout.ROW_HOVER_COLOR);
        }

        int textX = getX() + look.padding();
        if (!look.icon().isEmpty()) {
            graphics.fakeItem(look.icon(), textX, getY() + (height - ICON_SIZE) / 2);
            textX += ICON_SIZE + GAP;
        }
        int textRight = getRight() - look.padding();
        int lines = look.subtitle() == null ? 1 : 2;
        int textY = getY() + (height - lines * FieldGuideBookLayout.LINE_HEIGHT) / 2 + 1;
        if (look.ticked()) {
            textRight -= font.width(TICK);
            graphics.text(font, TICK, textRight, textY, FieldGuideBookLayout.READ_COLOR, false);
            textRight -= GAP;
        }

        Component text = highlighted && look.link()
                ? getMessage().copy().withStyle(Style.EMPTY.withUnderlined(true))
                : getMessage();
        drawClipped(graphics, text, textX, textY, textRight - textX, look.color());
        if (look.subtitle() != null) {
            drawClipped(
                    graphics,
                    look.subtitle(),
                    textX,
                    textY + FieldGuideBookLayout.LINE_HEIGHT,
                    textRight - textX,
                    FieldGuideBookLayout.MUTED_COLOR
            );
        }
    }

    private void drawClipped(GuiGraphicsExtractor graphics, Component text, int x, int y, int maxWidth, int color) {
        graphics.text(
                font,
                font.width(text) > maxWidth
                        ? ComponentRenderUtils.clipText(text, font, maxWidth)
                        : text.getVisualOrderText(),
                x,
                y,
                color,
                false
        );
    }

    @Override
    public boolean shouldTakeFocusAfterInteraction() {
        return false;
    }
}
