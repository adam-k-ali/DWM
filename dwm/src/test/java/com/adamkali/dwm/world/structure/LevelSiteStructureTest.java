package com.adamkali.dwm.world.structure;

import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LevelSiteStructureTest {
    private static final List<BoundingBox> HOUSE = List.of(new BoundingBox(0, 64, 0, 8, 70, 8));

    @Test
    void acceptsAGentleSlopeUpToTheLimit() {
        assertTrue(LevelSiteStructure.isLevel(HOUSE, (x, z) -> 64 + x / 4, 2));
        assertFalse(LevelSiteStructure.isLevel(HOUSE, (x, z) -> 64 + x / 4, 1));
    }

    @Test
    void rejectsAPitUnderTheMiddleOrOneCorner() {
        assertFalse(LevelSiteStructure.isLevel(HOUSE, (x, z) -> x == 4 && z == 4 ? 50 : 64, 3));
        assertFalse(LevelSiteStructure.isLevel(HOUSE, (x, z) -> x == 8 && z == 8 ? 50 : 64, 3));
    }
}
