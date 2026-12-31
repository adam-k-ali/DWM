package com.adamkali.dwm.world.structure;

import net.minecraft.core.BlockPos;

import java.util.List;
import java.util.UUID;

/**
 * A mob that knows what to do at a garrison post. {@link GarrisonedPoolElement} can place any mob; one that doesn't
 * implement this is placed at its post and then behaves as usual.
 */
public interface GarrisonMob {
    /** Called once, after the mob has been placed and has had its {@code finalizeSpawn}. */
    void takePost(GarrisonPost post, Station station);

    /**
     * A post resolved to world coordinates.
     *
     * @param pos       block the mob stands in
     * @param yaw       direction it faces there
     * @param workSpots world positions of {@link GarrisonPost#workSpots()}
     * @param seed      the post's own random seed, the same whichever chunk places it
     * @param garrison  shared by every post of the same piece
     * @param index     place of the post in the piece's garrison list
     */
    record Station(BlockPos pos, float yaw, List<BlockPos> workSpots, long seed, UUID garrison, int index) {
    }
}
