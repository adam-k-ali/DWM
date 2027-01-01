package com.adamkali.dwm.gui;

import com.adamkali.dwm.block.chalkboard.ChalkCanvas;
import com.mojang.blaze3d.platform.InputConstants;
import com.adamkali.dwm.block.chalkboard.ChalkPalette;
import com.adamkali.dwm.block.chalkboard.ChalkWallCanvas;
import com.adamkali.dwm.block.chalkboard.ChalkboardWall;
import com.adamkali.dwm.network.CloseChalkboardC2SPayload;
import com.adamkali.dwm.network.OpenChalkboardScreen;
import com.adamkali.dwm.network.SaveChalkboardC2SPayload;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/**
 * Drawing screen for a wall of chalkboards. Boards joined on one wall (up to {@value ChalkboardWall#MAX_COLUMNS}
 * wide and {@value ChalkboardWall#MAX_ROWS} tall) open as <em>one</em> canvas, so a stroke runs straight across a join;
 * a lone board is a wall of one. On the right are labelled chalk colours, a Draw/Erase toggle and three brush sizes;
 * below the canvas are a toggle for the dashed board edges, a two-click Clear, Cancel and Done. The screen edits a
 * private copy and sends every board's drawing to the server when it closes (Cancel closes without saving); the
 * server owns every decision (see {@code ChalkboardServer}).
 */
@Environment(EnvType.CLIENT)
public class ChalkboardScreen extends Screen {
    static final int MAX_SCALE = 4;
    static final int MIN_SCALE = 1;
    private static final int SWATCH = 22;
    private static final int SWATCH_STEP = SWATCH + 4;
    /** Width of the right-hand column: four swatches and their gaps. */
    private static final int COLUMN_W = 4 * SWATCH + 3 * 4;
    private static final int COLUMN_GAP = 24;
    /** Height of the right-hand column below the canvas top: chalk, tool and brush sections. */
    private static final int COLUMN_H = 145;
    /** The Clear button needs this much room to show its confirmation text. */
    private static final int MIN_BOARD_AREA = 116;
    private static final int SLATE = 0xFF2F3B36;
    private static final int BORDER = 0xFF7A5236;
    private static final int SELECTED = 0xFFFFFFFF;
    private static final int LABEL = 0xFFB8B8B8;
    private static final int PANEL = 0xC0101010;
    private static final int PANEL_EDGE = 0xFF4A4A4A;
    private static final int EDGE_DASH = 0x99FFFFFF;
    private static final int[] BRUSHES = {1, 2, 3};
    private static final String[] BRUSH_KEYS = {"fine", "medium", "thick"};
    private static final int[] BRUSH_DOTS = {4, 8, 12};
    private static final int BRUSH_W = 32;
    private static final int BRUSH_H = 24;
    private static final int TOOL_W = 48;

    private final BlockPos pos;
    private final ChalkWallCanvas canvas;
    private final List<byte[]> original;
    private int colour = 2;
    private boolean erasing;
    private int brushIndex = 1;
    private boolean clearArmed;
    private boolean showEdges = true;
    /** Set by Cancel: the screen closes without saving the drawing. */
    private boolean discard;
    private boolean drawing;
    private int lastX;
    private int lastY;
    private boolean finished;
    private int left;
    private int top;
    private int columnX;
    private int toolY;
    private int brushY;
    private int footerY;
    /** Screen pixels per canvas pixel, chosen in {@link #init} so the wall and its controls fit the window. */
    private int scale = MAX_SCALE;
    private int canvasWidth;
    private int canvasHeight;
    private final Button[] brushButtons = new Button[BRUSHES.length];
    private Button drawButton;
    private Button eraseButton;

    public ChalkboardScreen(OpenChalkboardScreen payload) {
        super(Component.translatable("dwm.chalkboard.title"));
        this.pos = payload.pos();
        this.original = new ArrayList<>();
        for (byte[] board : payload.canvases()) {
            this.original.add(board.clone());
        }
        this.canvas = ChalkWallCanvas.fromBytes(payload.columns(), payload.rows(), payload.canvases());
    }

    public BlockPos pos() {
        return pos;
    }

    /**
     * Largest whole scale (1..4) at which a wall of {@code columns} x {@code rows} boards leaves room for the title,
     * the row of controls under it, the side column and a margin.
     */
    static int scaleFor(int screenWidth, int screenHeight, int columns, int rows) {
        int byHeight = (screenHeight - 80) / (rows * ChalkCanvas.SIZE);
        int byWidth = (screenWidth - (COLUMN_GAP + COLUMN_W + 40)) / (columns * ChalkCanvas.SIZE);
        return Math.max(MIN_SCALE, Math.min(MAX_SCALE, Math.min(byHeight, byWidth)));
    }

    /** Canvas pixel under a screen position, or {@code -1} outside a canvas {@code size} pixels wide. */
    static int canvasIndex(double mouse, int origin, int scale, int size) {
        double p = (mouse - origin) / scale;
        return p < 0 || p >= size ? -1 : (int) p;
    }

    /** Whether closing should send the drawing: not after Cancel, and only when it differs from what was opened. */
    static boolean shouldSave(List<byte[]> packed, List<byte[]> original, boolean discard) {
        return !discard && !ChalkboardWall.sameCanvases(packed, original);
    }

    @Override
    protected void init() {
        scale = scaleFor(width, height, canvas.columns(), canvas.rows());
        canvasWidth = canvas.width() * scale;
        canvasHeight = canvas.height() * scale;
        int boardArea = Math.max(canvasWidth, MIN_BOARD_AREA);
        int bodyHeight = Math.max(canvasHeight + 26, COLUMN_H);
        left = (width - (boardArea + COLUMN_GAP + COLUMN_W)) / 2;
        top = (height - (bodyHeight + 44)) / 2 + 16;
        columnX = left + boardArea + COLUMN_GAP;
        toolY = top + 83;
        brushY = top + 121;
        footerY = top + bodyHeight + 8;

        drawButton = addRenderableWidget(Button.builder(Component.translatable("dwm.chalkboard.tool.draw"), b -> erasing = false)
                .bounds(columnX, toolY, TOOL_W, 20).build());
        eraseButton = addRenderableWidget(Button.builder(Component.translatable("dwm.chalkboard.tool.erase"), b -> erasing = true)
                .tooltip(Tooltip.create(Component.translatable("dwm.chalkboard.tool.erase.tooltip")))
                .bounds(columnX + TOOL_W + 4, toolY, TOOL_W, 20).build());
        for (int i = 0; i < BRUSHES.length; i++) {
            int index = i;
            brushButtons[i] = addRenderableWidget(Button.builder(Component.empty(), b -> brushIndex = index)
                    .tooltip(Tooltip.create(Component.translatable("dwm.chalkboard.brush." + BRUSH_KEYS[i])))
                    .bounds(columnX + i * (BRUSH_W + 2), brushY, BRUSH_W, BRUSH_H).build());
        }

        if (canvas.columns() * canvas.rows() > 1) {
            addRenderableWidget(Button.builder(edgesLabel(), this::edgesPressed)
                    .tooltip(Tooltip.create(Component.translatable("dwm.chalkboard.edges.tooltip")))
                    .bounds(left, top + canvasHeight + 8, boardArea, 20).build());
        }
        addRenderableWidget(Button.builder(Component.translatable("dwm.chalkboard.clear"), b -> clearPressed(b))
                .bounds(left, footerY, boardArea, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("dwm.chalkboard.cancel"), b -> cancelPressed())
                .tooltip(Tooltip.create(Component.translatable("dwm.chalkboard.cancel.tooltip")))
                .bounds(columnX, footerY, TOOL_W, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .tooltip(Tooltip.create(Component.translatable("dwm.chalkboard.done.tooltip")))
                .bounds(columnX + TOOL_W + 4, footerY, TOOL_W, 20).build());
    }

    private Component edgesLabel() {
        return Component.translatable(showEdges ? "dwm.chalkboard.edges.hide" : "dwm.chalkboard.edges.show");
    }

    private void edgesPressed(Button button) {
        showEdges = !showEdges;
        button.setMessage(edgesLabel());
    }

    private void cancelPressed() {
        discard = true;
        onClose();
    }

    private void clearPressed(Button button) {
        if (!clearArmed) {
            clearArmed = true;
            button.setMessage(Component.translatable("dwm.chalkboard.clear_confirm"));
            return;
        }
        canvas.clear();
        clearArmed = false;
        button.setMessage(Component.translatable("dwm.chalkboard.clear"));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) {
            return false;
        }
        int swatch = swatchAt(event.x(), event.y());
        if (swatch >= 0) {
            colour = swatch;
            erasing = false;
            return true;
        }
        int x = canvasIndex(event.x(), left, scale, canvas.width());
        int y = canvasIndex(event.y(), top, scale, canvas.height());
        if (x < 0 || y < 0) {
            return false;
        }
        drawing = true;
        lastX = x;
        lastY = y;
        canvas.stamp(x, y, BRUSHES[brushIndex], activeColour());
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (!drawing) {
            return super.mouseDragged(event, dx, dy);
        }
        int x = Math.max(0, Math.min(canvas.width() - 1, (int) Math.floor((event.x() - left) / scale)));
        int y = Math.max(0, Math.min(canvas.height() - 1, (int) Math.floor((event.y() - top) / scale)));
        canvas.line(lastX, lastY, x, y, BRUSHES[brushIndex], activeColour());
        lastX = x;
        lastY = y;
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        drawing = false;
        return super.mouseReleased(event);
    }

    /** The colour a stroke paints: the clean slate when erasing. */
    private int activeColour() {
        return erasing ? ChalkCanvas.CLEAN : colour;
    }

    private int swatchX(int colourIndex) {
        return columnX + ((colourIndex - 1) % 4) * SWATCH_STEP;
    }

    private int swatchY(int colourIndex) {
        return top + 13 + ((colourIndex - 1) / 4) * SWATCH_STEP;
    }

    /** Chalk colour (1..7) under the mouse, or {@code -1}. The clean slate is the Erase tool, not a swatch. */
    private int swatchAt(double mx, double my) {
        for (int i = 1; i <= ChalkCanvas.MAX_COLOUR; i++) {
            int x = swatchX(i);
            int y = swatchY(i);
            if (mx >= x && mx < x + SWATCH && my >= y && my < y + SWATCH) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int panelRight = columnX + COLUMN_W + 12;
        graphics.fill(left - 12, top - 26, panelRight, footerY + 32, PANEL);
        graphics.outline(left - 12, top - 26, panelRight - left + 12, footerY + 32 - top + 26, PANEL_EDGE);
        graphics.text(font, title, left, top - 16, SELECTED);
        Component hint = Component.translatable("dwm.chalkboard.hint");
        graphics.text(font, hint, columnX + COLUMN_W - font.width(hint), top - 16, LABEL);

        graphics.fill(left - 4, top - 4, left + canvasWidth + 4, top + canvasHeight + 4, BORDER);
        graphics.fill(left, top, left + canvasWidth, top + canvasHeight, SLATE);
        for (int y = 0; y < canvas.height(); y++) {
            int x = 0;
            while (x < canvas.width()) {
                int c = canvas.get(x, y);
                int start = x;
                while (x < canvas.width() && canvas.get(x, y) == c) {
                    x++;
                }
                if (c != ChalkCanvas.CLEAN) {
                    graphics.fill(left + start * scale, top + y * scale, left + x * scale, top + (y + 1) * scale, ChalkPalette.argb(c));
                }
            }
        }
        if (showEdges) {
            for (int k = 1; k < canvas.columns(); k++) {
                int x = left + k * ChalkCanvas.SIZE * scale;
                for (int y = top; y < top + canvasHeight; y += 4) {
                    graphics.fill(x, y, x + 1, Math.min(y + 2, top + canvasHeight), EDGE_DASH);
                }
            }
            for (int k = 1; k < canvas.rows(); k++) {
                int y = top + k * ChalkCanvas.SIZE * scale;
                for (int x = left; x < left + canvasWidth; x += 4) {
                    graphics.fill(x, y, Math.min(x + 2, left + canvasWidth), y + 1, EDGE_DASH);
                }
            }
        }

        graphics.text(font, Component.translatable("dwm.chalkboard.section.chalk"), columnX, top, LABEL);
        graphics.text(font, Component.translatable("dwm.chalkboard.section.tool"), columnX, top + 70, LABEL);
        graphics.text(font, Component.translatable("dwm.chalkboard.section.brush"), columnX, top + 110, LABEL);
        for (int i = 1; i <= ChalkCanvas.MAX_COLOUR; i++) {
            int x = swatchX(i);
            int y = swatchY(i);
            graphics.fill(x - 1, y - 1, x + SWATCH + 1, y + SWATCH + 1, 0xFF151515);
            graphics.fill(x, y, x + SWATCH, y + SWATCH, 0xFF000000 | ChalkPalette.argb(i));
            if (!erasing && i == colour) {
                graphics.outline(x - 3, y - 3, SWATCH + 6, SWATCH + 6, SELECTED);
            }
        }
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        outlineIf(graphics, !erasing, drawButton);
        outlineIf(graphics, erasing, eraseButton);
        for (int i = 0; i < brushButtons.length; i++) {
            Button button = brushButtons[i];
            int dot = BRUSH_DOTS[i];
            graphics.fill(button.getX() + (BRUSH_W - dot) / 2, button.getY() + (BRUSH_H - dot) / 2,
                    button.getX() + (BRUSH_W + dot) / 2, button.getY() + (BRUSH_H + dot) / 2, SELECTED);
            outlineIf(graphics, i == brushIndex, button);
        }
        int hovered = swatchAt(mouseX, mouseY);
        if (hovered >= 0) {
            graphics.setTooltipForNextFrame(Component.translatable("dwm.chalkboard.chalk." + ChalkPalette.name(hovered)), mouseX, mouseY);
        }
    }

    private static void outlineIf(GuiGraphicsExtractor graphics, boolean selected, Button button) {
        if (selected) {
            graphics.outline(button.getX() - 2, button.getY() - 2, button.getWidth() + 4, button.getHeight() + 4, SELECTED);
        }
    }

    @Override
    public void removed() {
        if (!finished) {
            finished = true;
            List<byte[]> packed = canvas.toBytes();
            if (shouldSave(packed, original, discard)) {
                ClientPlayNetworking.send(new SaveChalkboardC2SPayload(pos, canvas.columns(), canvas.rows(), packed));
            }
            ClientPlayNetworking.send(new CloseChalkboardC2SPayload(pos));
        }
        super.removed();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
