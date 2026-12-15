package com.adamkali.dwm.gui;

import com.adamkali.dwm.block.ToyotaChalkboardBlock;
import com.adamkali.dwm.block.chalkboard.ChalkCanvas;
import com.adamkali.dwm.block.chalkboard.ChalkPalette;
import com.adamkali.dwm.network.CloseChalkboardC2SPayload;
import com.adamkali.dwm.network.OpenChalkboardScreen;
import com.adamkali.dwm.network.SaveChalkboardC2SPayload;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.lwjgl.glfw.GLFW;

/**
 * Drawing screen for one chalkboard: a 64x64 canvas, eight chalk colours, three brush sizes, a two-click clear
 * and arrows to the boards beside it on the wall. The screen edits a private copy and sends the whole canvas to
 * the server when it closes or moves to a neighbour; the server owns every decision (see {@code ChalkboardServer}).
 */
@Environment(EnvType.CLIENT)
public class ChalkboardScreen extends Screen {
    static final int MAX_SCALE = 4;
    static final int MIN_SCALE = 2;
    private static final int SWATCH = 20;
    private static final int SLATE = 0xFF2F3B36;
    private static final int BORDER = 0xFF7A5236;
    private static final int SELECTED = 0xFFFFFFFF;
    private static final int[] BRUSHES = {1, 2, 3};

    private final BlockPos pos;
    private final ChalkCanvas canvas;
    private final byte[] original;
    private int colour = 2;
    private int brushIndex = 1;
    private boolean clearArmed;
    private boolean drawing;
    private int lastX;
    private int lastY;
    private boolean finished;
    private int left;
    private int top;
    /** Screen pixels per canvas pixel, chosen in {@link #init} so the canvas and its buttons fit the window. */
    private int scale = MAX_SCALE;
    private int canvasPixels = ChalkCanvas.SIZE * MAX_SCALE;

    public ChalkboardScreen(OpenChalkboardScreen payload) {
        super(Component.translatable("dwm.chalkboard.title"));
        this.pos = payload.pos();
        this.original = payload.canvas().clone();
        this.canvas = ChalkCanvas.fromBytes(payload.canvas());
    }

    public BlockPos pos() {
        return pos;
    }

    /** Largest whole scale (2..4) at which the canvas leaves room for the arrows and a margin. */
    static int scaleFor(int screenHeight) {
        return Math.max(MIN_SCALE, Math.min(MAX_SCALE, (screenHeight - 64) / ChalkCanvas.SIZE));
    }

    /** Canvas pixel under a screen position, or {@code -1} outside it. Pure arithmetic for tests. */
    static int canvasIndex(double mouse, int origin, int scale) {
        double p = (mouse - origin) / scale;
        return p < 0 || p >= ChalkCanvas.SIZE ? -1 : (int) p;
    }

    @Override
    protected void init() {
        scale = scaleFor(height);
        canvasPixels = ChalkCanvas.SIZE * scale;
        left = (width - canvasPixels) / 2 - 50;
        top = (height - canvasPixels) / 2;
        int sideX = sideX();
        for (int i = 0; i < BRUSHES.length; i++) {
            int size = BRUSHES[i];
            int index = i;
            addRenderableWidget(Button.builder(Component.literal(Integer.toString(size)), b -> brushIndex = index)
                    .bounds(sideX + i * 26, top + 2 * (SWATCH + 4) + 6, 24, 20).build());
        }
        addRenderableWidget(Button.builder(Component.translatable("dwm.chalkboard.clear"), b -> clearPressed(b))
                .bounds(sideX, top + 2 * (SWATCH + 4) + 32, 76, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(sideX, top + Math.max(canvasPixels - 20, 2 * (SWATCH + 4) + 58), 76, 20).build());
        addArrow("^", left + canvasPixels / 2 - 10, top - 24);
        addArrow("v", left + canvasPixels / 2 - 10, top + canvasPixels + 4);
        addArrow("<", left - 24, top + canvasPixels / 2 - 10);
        addArrow(">", left + canvasPixels + 4, top + canvasPixels / 2 - 10);
    }

    /** An arrow to the neighbouring board in the direction its label names; absent when there is none. */
    private void addArrow(String label, int x, int y) {
        BlockPos next = neighbour(label);
        if (next == null) {
            return;
        }
        addRenderableWidget(Button.builder(Component.literal(label), b -> moveTo(next)).bounds(x, y, 20, 20).build());
    }

    private BlockPos neighbour(String label) {
        if (minecraft == null || minecraft.level == null) {
            return null;
        }
        Level level = minecraft.level;
        BlockState here = level.getBlockState(pos);
        if (!(here.getBlock() instanceof ToyotaChalkboardBlock)) {
            return null;
        }
        Direction facing = here.getValue(ToyotaChalkboardBlock.FACING);
        Direction right = facing.getClockWise();
        Direction side = switch (label) {
            case "^" -> Direction.UP;
            case "v" -> Direction.DOWN;
            case "<" -> right.getOpposite();
            default -> right;
        };
        BlockPos next = pos.relative(side);
        BlockState other = level.getBlockState(next);
        return other.getBlock() instanceof ToyotaChalkboardBlock && other.getValue(ToyotaChalkboardBlock.FACING) == facing
                ? next : null;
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

    private void moveTo(BlockPos next) {
        finished = true;
        ClientPlayNetworking.send(new SaveChalkboardC2SPayload(pos, canvas.toBytes(), Optional.of(next)));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        if (event.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return false;
        }
        int swatch = swatchAt(event.x(), event.y());
        if (swatch >= 0) {
            colour = swatch;
            return true;
        }
        int x = canvasIndex(event.x(), left, scale);
        int y = canvasIndex(event.y(), top, scale);
        if (x < 0 || y < 0) {
            return false;
        }
        drawing = true;
        lastX = x;
        lastY = y;
        canvas.stamp(x, y, BRUSHES[brushIndex], colour);
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (!drawing) {
            return super.mouseDragged(event, dx, dy);
        }
        int x = Math.max(0, Math.min(ChalkCanvas.SIZE - 1, (int) Math.floor((event.x() - left) / scale)));
        int y = Math.max(0, Math.min(ChalkCanvas.SIZE - 1, (int) Math.floor((event.y() - top) / scale)));
        canvas.line(lastX, lastY, x, y, BRUSHES[brushIndex], colour);
        lastX = x;
        lastY = y;
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        drawing = false;
        return super.mouseReleased(event);
    }

    /** Left edge of the side panel: clear of the 20-pixel right arrow that sits beside the canvas. */
    private int sideX() {
        return left + canvasPixels + 32;
    }

    private int swatchAt(double mx, double my) {
        int sideX = sideX();
        for (int i = 0; i <= ChalkCanvas.MAX_COLOUR; i++) {
            int x = sideX + (i % 4) * (SWATCH + 4);
            int y = top + (i / 4) * (SWATCH + 4);
            if (mx >= x && mx < x + SWATCH && my >= y && my < y + SWATCH) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(left - 4, top - 4, left + canvasPixels + 4, top + canvasPixels + 4, BORDER);
        graphics.fill(left, top, left + canvasPixels, top + canvasPixels, SLATE);
        for (int y = 0; y < ChalkCanvas.SIZE; y++) {
            int x = 0;
            while (x < ChalkCanvas.SIZE) {
                int c = canvas.get(x, y);
                int start = x;
                while (x < ChalkCanvas.SIZE && canvas.get(x, y) == c) {
                    x++;
                }
                if (c != ChalkCanvas.CLEAN) {
                    graphics.fill(left + start * scale, top + y * scale, left + x * scale, top + (y + 1) * scale, ChalkPalette.argb(c));
                }
            }
        }
        int sideX = sideX();
        for (int i = 0; i <= ChalkCanvas.MAX_COLOUR; i++) {
            int x = sideX + (i % 4) * (SWATCH + 4);
            int y = top + (i / 4) * (SWATCH + 4);
            if (i == colour) {
                graphics.fill(x - 2, y - 2, x + SWATCH + 2, y + SWATCH + 2, SELECTED);
            }
            graphics.fill(x, y, x + SWATCH, y + SWATCH, i == 0 ? 0xFF1D2522 : 0xFF000000 | ChalkPalette.argb(i));
        }
        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }

    @Override
    public void removed() {
        if (!finished) {
            finished = true;
            byte[] packed = canvas.toBytes();
            if (!java.util.Arrays.equals(packed, original)) {
                ClientPlayNetworking.send(new SaveChalkboardC2SPayload(pos, packed, Optional.empty()));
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
