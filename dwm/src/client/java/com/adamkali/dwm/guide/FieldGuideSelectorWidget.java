package com.adamkali.dwm.guide;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * One of a row of choices (Vanilla/Zeiton, or a station), drawn with the vanilla tab sprites.
 */
@Environment(EnvType.CLIENT)
public final class FieldGuideSelectorWidget extends Button {
    private static final WidgetSprites SPRITES = new WidgetSprites(
            Identifier.withDefaultNamespace("widget/tab_selected"),
            Identifier.withDefaultNamespace("widget/tab"),
            Identifier.withDefaultNamespace("widget/tab_selected_highlighted"),
            Identifier.withDefaultNamespace("widget/tab_highlighted")
    );
    /** The unselected tab sprite starts with this many empty rows. */
    private static final int UNSELECTED_TOP = 4;
    private static final int SELECTED_TEXT = 0xFFFFFFFF;
    private static final int UNSELECTED_TEXT = 0xFFE0E0E0;
    private static final int HOVERED_TEXT = 0xFFFFFFA0;

    private final Font font;
    private final boolean selected;

    public FieldGuideSelectorWidget(
            Font font,
            int x,
            int y,
            int width,
            Component message,
            boolean selected,
            OnPress onPress
    ) {
        super(x, y, width, FieldGuideBookLayout.SELECTOR_HEIGHT, message, onPress, DEFAULT_NARRATION);
        this.font = font;
        this.selected = selected;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        boolean highlighted = isHoveredOrFocused();
        graphics.blitSprite(
                RenderPipelines.GUI_TEXTURED,
                SPRITES.get(selected, highlighted),
                getX(),
                getY(),
                width,
                height
        );
        int color = selected ? SELECTED_TEXT : highlighted ? HOVERED_TEXT : UNSELECTED_TEXT;
        int top = selected ? 0 : UNSELECTED_TOP;
        graphics.centeredText(
                font,
                getMessage(),
                getX() + width / 2,
                getY() + top + (height - top - 8) / 2 + 1,
                color
        );
    }

    @Override
    public boolean shouldTakeFocusAfterInteraction() {
        return false;
    }
}
