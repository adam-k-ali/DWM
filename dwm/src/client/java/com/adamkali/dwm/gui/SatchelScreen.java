package com.adamkali.dwm.gui;

import com.adamkali.dwm.inventory.SatchelMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.jspecify.annotations.NonNull;

/** The satchel: glassy slots in front of a room that shifts as the mouse moves. */
public class SatchelScreen extends AbstractContainerScreen<SatchelMenu> {
    /** Vanilla panel, stretched to make space above the slots for the room to show. */
    private static final Identifier PANEL = Identifier.withDefaultNamespace("textures/gui/container/shulker_box.png");
    private static final int PANEL_WIDTH = 176;
    private static final int PANEL_HEADER = 17;
    private static final int PANEL_SLOTS = 54;
    private static final int PANEL_FOOTER = 96;

    private static final int VIEW_LEFT = 7;
    private static final int VIEW_TOP = PANEL_HEADER;
    private static final int VIEW_WIDTH = 162;
    private static final int VIEW_HEIGHT = 66;
    private static final int VIEW_BOTTOM = VIEW_TOP + VIEW_HEIGHT;

    private static final int VIEW_BACKGROUND = 0xFF0A1A3C;
    private static final int SLOT_FILL = 0x6B060E22;
    private static final int SLOT_BORDER = 0x80ACD6FF;

    public SatchelScreen(SatchelMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, PANEL_WIDTH, VIEW_BOTTOM + PANEL_FOOTER);
        this.inventoryLabelY = SatchelMenu.INVENTORY_TOP - 11;
    }

    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        panel(graphics, 0, 0, PANEL_HEADER + PANEL_SLOTS);
        panel(graphics, VIEW_BOTTOM - PANEL_SLOTS, PANEL_HEADER, PANEL_SLOTS);
        panel(graphics, VIEW_BOTTOM, PANEL_HEADER + PANEL_SLOTS, PANEL_FOOTER);

        int left = leftPos + VIEW_LEFT;
        int top = topPos + VIEW_TOP;
        graphics.fill(left, top, left + VIEW_WIDTH, top + VIEW_HEIGHT, VIEW_BACKGROUND);
        SatchelRoomRenderState.submit(graphics,
                new SatchelRoom(VIEW_WIDTH, VIEW_HEIGHT, look(mouseX, width), look(mouseY, height)),
                left, top, VIEW_WIDTH, VIEW_HEIGHT);
        for (int slot = 0; slot < SatchelMenu.SIZE; slot++) {
            int x = leftPos + menu.getSlot(slot).x - 1;
            int y = topPos + menu.getSlot(slot).y - 1;
            graphics.fill(x + 1, y + 1, x + 17, y + 17, SLOT_FILL);
            graphics.outline(x, y, 18, 18, SLOT_BORDER);
        }
    }

    private void panel(GuiGraphicsExtractor graphics, int y, int textureY, int height) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, PANEL, leftPos, topPos + y,
                0.0F, textureY, PANEL_WIDTH, height, 256, 256);
    }

    private static float look(int mouse, int size) {
        return size <= 0 ? 0.0F : Math.clamp(2.0F * mouse / size - 1.0F, -1.0F, 1.0F);
    }
}
