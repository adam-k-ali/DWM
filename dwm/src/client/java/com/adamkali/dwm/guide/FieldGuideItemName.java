package com.adamkali.dwm.guide;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ComponentRenderUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/**
 * Item name with a count to its right, in a row as tall as a slot. Long names wrap onto a second line, which shares
 * its width with the count, so that names like "Sonic Screwdriver (Third Doctor)" stay readable.
 */
@Environment(EnvType.CLIENT)
public final class FieldGuideItemName {
    private static final int COUNT_GAP = 3;

    private FieldGuideItemName() {
    }

    public static void draw(
            GuiGraphicsExtractor graphics,
            Font font,
            Component name,
            Component count,
            int x,
            int rowY,
            int width,
            int nameColor,
            int countColor,
            boolean shadow
    ) {
        int countWidth = font.width(count);
        int besideCount = countWidth == 0 ? width : width - countWidth - COUNT_GAP;
        int lastY = rowY + 5;
        List<FormattedCharSequence> lines = font.split(name, width);
        if (font.width(name) <= besideCount) {
            graphics.text(font, name, x, lastY, nameColor, shadow);
        } else if (lines.size() == 1) {
            graphics.text(font, name, x, rowY + 1, nameColor, shadow);
            lastY = rowY + 1 + FieldGuideBookLayout.LINE_HEIGHT;
        } else {
            graphics.text(font, lines.getFirst(), x, rowY + 1, nameColor, shadow);
            lastY = rowY + 1 + FieldGuideBookLayout.LINE_HEIGHT;
            graphics.text(font, secondLine(font, name, width, besideCount), x, lastY, nameColor, shadow);
        }
        graphics.text(font, count, x + width - countWidth, lastY, countColor, shadow);
    }

    /** Everything after the first line, shortened to fit beside the count. */
    private static FormattedCharSequence secondLine(Font font, Component name, int width, int maxWidth) {
        String text = name.getString();
        String first = font.getSplitter().splitLines(name, width, name.getStyle()).getFirst().getString();
        Component rest = Component.literal(text.substring(first.length()).strip()).withStyle(name.getStyle());
        return font.width(rest) > maxWidth
                ? ComponentRenderUtils.clipText(rest, font, maxWidth)
                : rest.getVisualOrderText();
    }
}
