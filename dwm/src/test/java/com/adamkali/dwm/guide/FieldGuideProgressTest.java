package com.adamkali.dwm.guide;

import com.adamkali.dwm.DWMReference;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FieldGuideProgressTest {
    private static final FieldGuidePage FIRST = page("first");
    private static final FieldGuidePage SECOND = page("second");

    @TempDir
    private Path dir;

    @Test
    void readTopicsAndPinSurviveAReload() {
        Path file = dir.resolve("config/progress.json");
        FieldGuideProgress progress = new FieldGuideProgress(file);
        progress.markRead(FIRST);
        progress.pin(id("tardis_key"));

        FieldGuideProgress reloaded = new FieldGuideProgress(file);
        assertTrue(reloaded.isRead(FIRST));
        assertEquals(id("tardis_key"), reloaded.pinnedRecipe());
        assertEquals(1, reloaded.readCount(List.of(FIRST, SECOND)));
        assertEquals(SECOND, reloaded.firstUnread(List.of(FIRST, SECOND)));
    }

    @Test
    void unpinAndResetAreSaved() {
        Path file = dir.resolve("progress.json");
        FieldGuideProgress progress = new FieldGuideProgress(file);
        progress.markRead(FIRST);
        progress.pin(id("tardis_key"));
        progress.reset();

        FieldGuideProgress reloaded = new FieldGuideProgress(file);
        assertNull(reloaded.pinnedRecipe());
        assertEquals(FIRST, reloaded.firstUnread(List.of(FIRST)));
    }

    @Test
    void brokenFileStartsEmpty() throws IOException {
        Path file = dir.resolve("progress.json");
        Files.writeString(file, "{not json");
        assertEquals(0, new FieldGuideProgress(file).readCount(List.of(FIRST)));
    }

    private static FieldGuidePage page(String path) {
        return new FieldGuidePage(
                id(path),
                Optional.empty(),
                List.of(),
                List.of(new FieldGuideContent.Text("title", "body"))
        );
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, path);
    }
}
