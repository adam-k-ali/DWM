package com.adamkali.dwm.world.structure;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

    @Test
    void buriedRoomsNeedGroundOverEveryCorner() {
        // The roof is at 70 and the surface height is the first free block, so 73 leaves two blocks of cover.
        assertTrue(LevelSiteStructure.isBuried(HOUSE, (x, z) -> 73));
        assertFalse(LevelSiteStructure.isBuried(HOUSE, (x, z) -> 72));
        assertFalse(LevelSiteStructure.isBuried(HOUSE, (x, z) -> x == 8 && z == 0 ? 60 : 90));
    }

    @Test
    void searchStartsAtItsOwnChunkAndWorksOutwards() {
        ChunkPos own = new ChunkPos(10, -4);
        assertEquals(List.of(own), LevelSiteStructure.searchOrder(own, 0));
        List<ChunkPos> order = LevelSiteStructure.searchOrder(own, 2);
        assertEquals(25, order.size());
        assertEquals(own, order.getFirst());
        assertTrue(order.subList(1, 9).stream().allMatch(chunk -> chunk.getChessboardDistance(own) == 1));
    }
}
