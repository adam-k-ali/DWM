package com.adamkali.dwm.entity;

import com.adamkali.dwm.entity.CyberPatrolLogic.Member;
import com.adamkali.dwm.entity.CyberPatrolLogic.SpawnRate;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CyberPatrolLogicTest {
    private static final double SIGHT_RANGE = 24.0;
    /** Vanilla gives each spawned mob up to this much extra follow range. */
    private static final double MAX_SIGHT_BONUS = 1.115;

    @Test
    void squadsHaveThreeToFiveMembers() {
        RandomSource random = RandomSource.create(1);
        Set<Integer> sizes = new HashSet<>();
        for (int i = 0; i < 200; i++) {
            sizes.add(CyberPatrolLogic.squadSize(random));
        }
        assertEquals(Set.of(3, 4, 5), sizes);
    }

    @Test
    void waypointsAre24To48BlocksApart() {
        RandomSource random = RandomSource.create(2);
        BlockPos from = new BlockPos(10, 70, -30);
        for (int i = 0; i < 2000; i++) {
            BlockPos to = CyberPatrolLogic.waypoint(from, random.nextDouble() * Math.PI * 2.0, random);
            double distance = Math.sqrt(from.distSqr(to));
            assertTrue(distance >= 24.0 && distance <= 48.0, "leg of " + distance);
        }
    }

    @Test
    void theFirstTryKeepsTheHeadingAndLaterTriesTurnWider() {
        RandomSource random = RandomSource.create(3);
        double widest = 0.0;
        for (int i = 0; i < 500; i++) {
            double turn = Math.abs(CyberPatrolLogic.nextHeading(1.0, 0.0, random) - 1.0);
            assertTrue(turn <= CyberPatrolLogic.MAX_TURN + 1e-9);
            widest = Math.max(widest, Math.abs(CyberPatrolLogic.nextHeading(1.0, 1.0, random) - 1.0));
        }
        assertTrue(widest > Math.PI * 0.9 && widest <= Math.PI + 1e-9);
    }

    @Test
    void followersFormTwoFiles() {
        assertEquals(CyberPatrolLogic.rowDistance(0), CyberPatrolLogic.rowDistance(1));
        assertEquals(CyberPatrolLogic.rowDistance(2), CyberPatrolLogic.rowDistance(3));
        assertEquals(CyberPatrolLogic.ROW_SPACING, CyberPatrolLogic.rowDistance(0));
        assertEquals(2 * CyberPatrolLogic.ROW_SPACING, CyberPatrolLogic.rowDistance(2));
        assertEquals(CyberPatrolLogic.fileOffset(0), CyberPatrolLogic.fileOffset(2));
        assertEquals(CyberPatrolLogic.fileOffset(1), CyberPatrolLogic.fileOffset(3));
        assertEquals(-CyberPatrolLogic.fileOffset(0), CyberPatrolLogic.fileOffset(1));
        // Walking south (+Z), the right hand is west (-X).
        assertEquals(new Vec3(-2.0, 0.0, 0.0), CyberPatrolLogic.toTheRight(Vec3.ZERO, new Vec3(0, 0, 1), 2.0));
        assertTrue(CyberPatrolLogic.rowDistance(CyberPatrolLogic.MAX_SQUAD - 2) + 1.0 < MarchTrail.LENGTH,
                "the last row must fit on the trail");
    }

    @Test
    void theFilesCloseUpWhenAMemberFalls() {
        Member leader = new Member(0, true);
        Member second = new Member(2, false);
        Member fourth = new Member(4, false);
        assertEquals(0, CyberPatrolLogic.fileIndex(second, List.of(leader, fourth)));
        assertEquals(1, CyberPatrolLogic.fileIndex(fourth, List.of(leader, second)));
    }

    @Test
    void theLowestSlotTakesOverFromAFallenLeader() {
        Member first = new Member(1, false);
        Member second = new Member(2, false);
        assertTrue(CyberPatrolLogic.shouldLead(first, List.of(second)));
        assertFalse(CyberPatrolLogic.shouldLead(second, List.of(first)));
        assertFalse(CyberPatrolLogic.shouldLead(first, List.of(second, new Member(3, true))),
                "a promoted leader keeps the post");
        assertTrue(CyberPatrolLogic.shouldLead(new Member(3, true), List.of(first, second)));
        assertTrue(CyberPatrolLogic.shouldLead(second, List.of()), "the last member leads itself");
    }

    @Test
    void aReunitedSquadKeepsOneLeader() {
        Member original = new Member(0, true);
        Member promoted = new Member(2, true);
        assertTrue(CyberPatrolLogic.shouldLead(original, List.of(promoted)));
        assertFalse(CyberPatrolLogic.shouldLead(promoted, List.of(original)));
    }

    @Test
    void theLeaderWaitsForStragglersButNotForever() {
        assertFalse(CyberPatrolLogic.leaderWaits(CyberPatrolLogic.WAIT_DISTANCE, 0));
        assertTrue(CyberPatrolLogic.leaderWaits(CyberPatrolLogic.WAIT_DISTANCE + 1, 0));
        assertFalse(CyberPatrolLogic.leaderWaits(CyberPatrolLogic.WAIT_DISTANCE + 1, CyberPatrolLogic.MAX_WAIT_TICKS));
        assertTrue(CyberPatrolLogic.REGROUP_DISTANCE < CyberPatrolLogic.WAIT_DISTANCE,
                "a straggler must be on its way back before the leader stops for it");
    }

    @Test
    void footstepsCarryFurtherThanSight() {
        assertTrue(CyberPatrolLogic.STEP_VOLUME * 16.0 > SIGHT_RANGE * MAX_SIGHT_BONUS + 8.0);
    }

    @Test
    void patrolsAreCommonInMachineFieldsAndRareInFrostwood() {
        assertMoreOften(CyberPatrolLogic.MACHINE_FIELDS, CyberPatrolLogic.FROST_PLAINS);
        assertMoreOften(CyberPatrolLogic.FROST_PLAINS, CyberPatrolLogic.FROSTWOOD);
    }

    @Test
    void guardsGoBackOnlyWhenTheyHaveLeftTheirPostWellBehind() {
        BlockPos post = new BlockPos(10, 70, 10);
        assertFalse(CyberPatrolLogic.isTooFarFromPost(post.east(40), post));
        assertTrue(CyberPatrolLogic.isTooFarFromPost(post.east(41), post));
        assertTrue(CyberPatrolLogic.POST_LEASH > SIGHT_RANGE * MAX_SIGHT_BONUS, "a guard must be able to reach what it sees");
    }

    @Test
    void guardsLookToBothSides() {
        float left = 0.0F;
        float right = 0.0F;
        for (int tick = 0; tick < 1000; tick++) {
            left = Math.min(left, CyberPatrolLogic.watchSweep(tick));
            right = Math.max(right, CyberPatrolLogic.watchSweep(tick));
        }
        assertEquals(-30.0F, left, 0.1F);
        assertEquals(30.0F, right, 0.1F);
    }

    private static void assertMoreOften(SpawnRate more, SpawnRate less) {
        assertTrue(more.energyBudget() > less.energyBudget() && more.chance() > less.chance());
        assertTrue(less.energyBudget() > 0.0 && less.chance() > 0.0F);
    }
}
