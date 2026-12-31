package com.adamkali.dwm.guide;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Which topics this player has read and which recipe they pinned. Kept in a client config file, so it carries
 * across worlds and servers.
 */
@Environment(EnvType.CLIENT)
public final class FieldGuideProgress {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static @Nullable FieldGuideProgress instance;

    private final Path file;
    private final Set<String> read = new TreeSet<>();
    private @Nullable Identifier pinnedRecipe;

    private record Saved(@Nullable List<String> read, @Nullable String pinnedRecipe) {
    }

    FieldGuideProgress(Path file) {
        this.file = file;
        load();
    }

    public static FieldGuideProgress get() {
        if (instance == null) {
            instance = new FieldGuideProgress(
                    FabricLoader.getInstance().getConfigDir().resolve("dwm-field-guide.json")
            );
        }
        return instance;
    }

    public boolean isRead(FieldGuidePage page) {
        return read.contains(page.id().toString());
    }

    public int readCount(Collection<FieldGuidePage> pages) {
        return (int) pages.stream().filter(this::isRead).count();
    }

    public @Nullable FieldGuidePage firstUnread(Collection<FieldGuidePage> pages) {
        return pages.stream().filter(page -> !isRead(page)).findFirst().orElse(null);
    }

    public void markRead(FieldGuidePage page) {
        if (read.add(page.id().toString())) {
            save();
        }
    }

    public @Nullable Identifier pinnedRecipe() {
        return pinnedRecipe;
    }

    public void pin(@Nullable Identifier recipeId) {
        pinnedRecipe = recipeId;
        save();
    }

    /** Forgets every read topic and the pinned recipe. */
    public void reset() {
        read.clear();
        pin(null);
    }

    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        try {
            Saved saved = new Gson().fromJson(Files.readString(file), Saved.class);
            if (saved == null) {
                return;
            }
            if (saved.read() != null) {
                read.addAll(saved.read());
            }
            if (saved.pinnedRecipe() != null) {
                pinnedRecipe = Identifier.tryParse(saved.pinnedRecipe());
            }
        } catch (IOException | JsonParseException e) {
            LOGGER.error("Failed to load field guide progress from {}", file, e);
        }
    }

    private void save() {
        try {
            Files.createDirectories(file.getParent());
            String pinned = pinnedRecipe == null ? null : pinnedRecipe.toString();
            Files.writeString(file, new Gson().toJson(new Saved(List.copyOf(read), pinned)));
        } catch (IOException e) {
            LOGGER.error("Failed to save field guide progress to {}", file, e);
        }
    }
}
