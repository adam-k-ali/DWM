package com.adamkali.dwm.render.chalkboard;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.block.chalkboard.ChalkCanvas;
import com.adamkali.dwm.block.chalkboard.ChalkPalette;
import com.mojang.blaze3d.platform.NativeImage;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

/**
 * One dynamic 64x64 texture per visible chalkboard, rebuilt when the board's revision changes and freed
 * least-recently-used first so a world full of boards cannot grow without bound.
 */
public final class ChalkTextures {
    /** Boards drawn at once before the oldest texture is released. */
    public static final int MAX_TEXTURES = 256;

    private static final Map<Long, Entry> CACHE = new LinkedHashMap<>(64, 0.75F, true);

    private ChalkTextures() {
    }

    private record Entry(DynamicTexture texture, Identifier id, int revision) {
    }

    /** The texture for the board at {@code pos}, rebuilt from {@code canvas} if {@code revision} changed. */
    public static Identifier textureFor(BlockPos pos, int revision, java.util.function.Supplier<byte[]> canvas) {
        long key = pos.asLong();
        Entry entry = CACHE.get(key);
        if (entry != null && entry.revision() == revision) {
            return entry.id();
        }
        ChalkCanvas drawing = ChalkCanvas.fromBytes(canvas.get());
        if (entry != null) {
            paint(entry.texture(), drawing);
            CACHE.put(key, new Entry(entry.texture(), entry.id(), revision));
            return entry.id();
        }
        DynamicTexture texture = new DynamicTexture(() -> "chalkboard " + pos, ChalkCanvas.SIZE, ChalkCanvas.SIZE, true);
        Identifier id = Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "chalkboard/" + Long.toHexString(key));
        paint(texture, drawing);
        Minecraft.getInstance().getTextureManager().register(id, texture);
        CACHE.put(key, new Entry(texture, id, revision));
        trim();
        return id;
    }

    /** Writes {@code canvas} into {@code texture}; also used by the drawing screen's live preview. */
    public static void paint(DynamicTexture texture, ChalkCanvas canvas) {
        NativeImage pixels = texture.getPixels();
        for (int y = 0; y < ChalkCanvas.SIZE; y++) {
            for (int x = 0; x < ChalkCanvas.SIZE; x++) {
                pixels.setPixel(x, y, ChalkPalette.argb(canvas.get(x, y)));
            }
        }
        texture.upload();
    }

    private static void trim() {
        Iterator<Map.Entry<Long, Entry>> it = CACHE.entrySet().iterator();
        while (CACHE.size() > MAX_TEXTURES && it.hasNext()) {
            Entry oldest = it.next().getValue();
            it.remove();
            Minecraft.getInstance().getTextureManager().release(oldest.id());
        }
    }

    /** Frees every texture, on leaving a world. */
    public static void clear() {
        for (Entry entry : CACHE.values()) {
            Minecraft.getInstance().getTextureManager().release(entry.id());
        }
        CACHE.clear();
    }

    public static int size() {
        return CACHE.size();
    }
}
