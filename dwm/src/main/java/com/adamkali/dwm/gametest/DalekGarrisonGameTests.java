package com.adamkali.dwm.gametest;

import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.entity.DWMEntityTypes;
import com.adamkali.dwm.entity.DalekEntity;
import com.adamkali.dwm.entity.DalekGarrisonLogic;
import com.adamkali.dwm.entity.DalekJob;
import com.adamkali.dwm.entity.ThalEntity;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class DalekGarrisonGameTests {
    private static final float NO_YAW = 0.0F;
    private static final int PAD_DISTANCE = 6000;
    private static final int PAD_SPACING = 200;
    private static final int PAD_MARGIN = 16;
    /** Covers the far garrison Dalek, 30 blocks east of the lookout. */
    private static final int PAD_REACH = 48;

    /** Invulnerable targets fail vanilla's {@code canBeSeenAsEnemy}, which drops them; a huge health pool does not. */
    private static void durable(ThalEntity thal) {
        thal.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000.0);
        thal.setHealth(1000.0F);
    }

    /** Other tests share the level: keep their mock players from pulling idle jobs into combat. */
    private static void ignoreStrangers(GameTestHelper context, DalekEntity dalek) {
        context.onEachTick(() -> dalek.setTarget(null));
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 300)
    public void sentryReturnsToPostAndGoesOnDuty(GameTestHelper context) {
        ThalEntity floor = EntityDefinitionGameTestSupport.spawnOnGrass(context, DWMEntityTypes.THAL);
        floor.discard();
        BlockPos post = context.absolutePos(new BlockPos(1, 2, 1));
        DalekEntity sentry = context.spawn(DWMEntityTypes.DALEK, new BlockPos(1, 2, 1));
        sentry.assignJob(DalekJob.SENTRY, post, NO_YAW, 0, List.of());
        ignoreStrangers(context, sentry);
        sentry.teleportTo(post.getX() + 5.5, post.getY(), post.getZ() + 5.5);
        context.succeedWhen(() -> {
            context.assertTrue(sentry.isOnDuty(), "Sentry should be on duty at its post");
            context.assertTrue(
                    sentry.distanceToSqr(post.getX() + 0.5, post.getY(), post.getZ() + 0.5) <= 4.0,
                    "Sentry should be back at its post");
        });
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 400)
    public void lookoutFliesBackToPlatform(GameTestHelper context) {
        ThalEntity floor = EntityDefinitionGameTestSupport.spawnOnGrass(context, DWMEntityTypes.THAL);
        floor.discard();
        context.setBlock(new BlockPos(1, 5, 1), Blocks.STONE.defaultBlockState());
        BlockPos post = context.absolutePos(new BlockPos(1, 6, 1));
        DalekEntity lookout = context.spawn(DWMEntityTypes.DALEK, new BlockPos(6, 2, 6));
        lookout.assignJob(DalekJob.LOOKOUT, post, NO_YAW, 0, List.of());
        ignoreStrangers(context, lookout);
        context.succeedWhen(() -> {
            context.assertTrue(lookout.isOnDuty(), "Lookout should be on duty");
            context.assertTrue(
                    lookout.getY() >= post.getY() - 0.5,
                    "Lookout should be back on the platform");
        });
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 600)
    public void patrollerWalksItsRing(GameTestHelper context) {
        ThalEntity floor = EntityDefinitionGameTestSupport.spawnOnGrass(context, DWMEntityTypes.THAL);
        floor.discard();
        BlockPos post = context.absolutePos(new BlockPos(4, 2, 4));
        DalekEntity patroller = context.spawn(DWMEntityTypes.DALEK, new BlockPos(4, 2, 4));
        patroller.assignJob(DalekJob.PATROL, post, NO_YAW, 3, List.of());
        ignoreStrangers(context, patroller);
        List<BlockPos> ring = DalekGarrisonLogic.patrolWaypoints(post, 3, DalekGarrisonLogic.PATROL_WAYPOINT_COUNT);
        Set<BlockPos> visited = new HashSet<>();
        context.succeedWhen(() -> {
            for (BlockPos waypoint : ring) {
                double dx = patroller.getX() - (waypoint.getX() + 0.5);
                double dz = patroller.getZ() - (waypoint.getZ() + 0.5);
                if (dx * dx + dz * dz <= 7.0) {
                    visited.add(waypoint);
                }
            }
            context.assertTrue(visited.size() >= 2, "Patroller should reach at least two waypoints, reached " + visited.size());
        });
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 900)
    public void courierRunsToTheFarEndOfItsRouteAndBack(GameTestHelper context) {
        ThalEntity floor = EntityDefinitionGameTestSupport.spawnOnGrass(context, DWMEntityTypes.THAL);
        floor.discard();
        BlockPos post = context.absolutePos(new BlockPos(1, 2, 1));
        BlockPos far = context.absolutePos(new BlockPos(1, 2, 8));
        DalekEntity courier = context.spawn(DWMEntityTypes.DALEK, new BlockPos(1, 2, 1));
        courier.assignJob(DalekJob.COURIER, post, NO_YAW, 0, List.of(far));
        ignoreStrangers(context, courier);
        AtomicInteger phase = new AtomicInteger();
        context.succeedWhen(() -> {
            double toFar = courier.distanceToSqr(far.getX() + 0.5, far.getY(), far.getZ() + 0.5);
            double toPost = courier.distanceToSqr(post.getX() + 0.5, post.getY(), post.getZ() + 0.5);
            if (phase.get() == 0 && toFar <= 6.25) {
                phase.set(1);
            }
            context.assertTrue(phase.get() == 1 && toPost <= 6.25, "Courier should reach the far end and come back");
        });
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 300)
    public void gunnerHoldsItsPostLikeASentry(GameTestHelper context) {
        ThalEntity floor = EntityDefinitionGameTestSupport.spawnOnGrass(context, DWMEntityTypes.THAL);
        floor.discard();
        BlockPos post = context.absolutePos(new BlockPos(1, 2, 1));
        DalekEntity gunner = context.spawn(DWMEntityTypes.DALEK, new BlockPos(1, 2, 1));
        gunner.assignJob(DalekJob.GUNNER, post, NO_YAW, 0, List.of());
        ignoreStrangers(context, gunner);
        gunner.teleportTo(post.getX() + 5.5, post.getY(), post.getZ() + 5.5);
        context.succeedWhen(() -> {
            context.assertTrue(gunner.isOnDuty(), "Gunner should be on duty at its post");
            context.assertTrue(
                    gunner.distanceToSqr(post.getX() + 0.5, post.getY(), post.getZ() + 0.5) <= 4.0,
                    "Gunner should be back at its post");
        });
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 600)
    public void technicianVisitsWorkSpot(GameTestHelper context) {
        ThalEntity floor = EntityDefinitionGameTestSupport.spawnOnGrass(context, DWMEntityTypes.THAL);
        floor.discard();
        BlockPos post = context.absolutePos(new BlockPos(1, 2, 1));
        BlockPos spot = context.absolutePos(new BlockPos(7, 2, 7));
        DalekEntity technician = context.spawn(DWMEntityTypes.DALEK, new BlockPos(1, 2, 1));
        technician.assignJob(DalekJob.TECHNICIAN, post, NO_YAW, 0, List.of(spot));
        ignoreStrangers(context, technician);
        context.succeedWhen(() -> context.assertTrue(
                technician.distanceToSqr(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5) <= 6.25,
                "Technician should walk to its work spot"));
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 400)
    public void lookoutAlarmReachesGarrisonButNotWildDaleks(GameTestHelper context) {
        BlockPos pad = pad(context, 0);
        AtomicReference<ThalEntity> intruder = new AtomicReference<>();
        AtomicReference<DalekEntity> lookout = new AtomicReference<>();
        AtomicReference<DalekEntity> farGarrison = new AtomicReference<>();
        AtomicReference<DalekEntity> wild = new AtomicReference<>();
        onceLoaded(context, () -> {
            intruder.set(intruder(context, pad));
            BlockPos lookoutPos = context.absolutePos(pad.offset(4, 2, 4));
            lookout.set(context.spawn(DWMEntityTypes.DALEK, pad.offset(4, 2, 4)));
            lookout.get().assignJob(DalekJob.LOOKOUT, lookoutPos, NO_YAW, 0, List.of());
            farGarrison.set(context.spawn(DWMEntityTypes.DALEK, pad.offset(4, 2, 4)));
            farGarrison.get().assignJob(DalekJob.SENTRY, lookoutPos, NO_YAW, 0, List.of());
            farGarrison.get().setNoAi(true);
            farGarrison.get().setNoGravity(true);
            farGarrison.get().teleportTo(lookoutPos.getX() + 30.5, lookoutPos.getY(), lookoutPos.getZ() + 0.5);
            wild.set(context.spawn(DWMEntityTypes.DALEK, pad.offset(5, 2, 5)));
            wild.get().setNoAi(true);
            lookout.get().setTarget(intruder.get());
        }).thenWaitUntil(() -> {
            lookout.get().setTarget(intruder.get());
            context.assertTrue(farGarrison.get().getTarget() == intruder.get(),
                    "Lookout alarm should reach a garrison Dalek 30 blocks away");
            context.assertTrue(wild.get().getTarget() == null, "Alarm must not recruit a wild Dalek");
        }).thenExecute(() -> {
            List.of(intruder.get(), lookout.get(), farGarrison.get(), wild.get()).forEach(Entity::discard);
            forcePadChunks(context, pad, false);
        }).thenSucceed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 100)
    public void leashDropsTargetBeyondFortyBlocks(GameTestHelper context) {
        BlockPos pad = pad(context, 1);
        AtomicReference<ThalEntity> intruder = new AtomicReference<>();
        AtomicReference<DalekEntity> strayed = new AtomicReference<>();
        AtomicReference<DalekEntity> local = new AtomicReference<>();
        AtomicInteger strayedLost = new AtomicInteger();
        AtomicInteger localLost = new AtomicInteger();
        onceLoaded(context, () -> {
            intruder.set(intruder(context, pad));
            BlockPos farPost = context.absolutePos(pad.offset(4, 2, 4)).offset(50, 0, 0);
            strayed.set(context.spawn(DWMEntityTypes.DALEK, pad.offset(3, 2, 3)));
            strayed.get().assignJob(DalekJob.SENTRY, farPost, NO_YAW, 0, List.of());
            local.set(context.spawn(DWMEntityTypes.DALEK, pad.offset(5, 2, 5)));
            local.get().assignJob(DalekJob.SENTRY, context.absolutePos(pad.offset(5, 2, 5)), NO_YAW, 0, List.of());
            strayed.get().setTarget(intruder.get());
            local.get().setTarget(intruder.get());
        }).thenExecuteFor(30, () -> {
            // Re-pin every tick so the only difference between the two is the leash.
            if (strayed.get().getTarget() == null) {
                strayedLost.incrementAndGet();
            }
            if (local.get().getTarget() == null) {
                localLost.incrementAndGet();
            }
            strayed.get().setTarget(intruder.get());
            local.get().setTarget(intruder.get());
        }).thenExecute(() -> {
            context.assertTrue(strayedLost.get() > 0, "A Dalek beyond the leash should drop its target");
            context.assertTrue(localLost.get() == 0, "A Dalek inside the leash should keep its target");
            List.of(intruder.get(), strayed.get(), local.get()).forEach(Entity::discard);
            forcePadChunks(context, pad, false);
        }).thenSucceed();
    }

    private static ThalEntity intruder(GameTestHelper context, BlockPos pad) {
        ThalEntity intruder = context.spawn(DWMEntityTypes.THAL, pad.offset(4, 2, 4));
        intruder.setNoAi(true);
        durable(intruder);
        return intruder;
    }

    /**
     * A Dalek with a target alerts every garrison Dalek within 48 blocks, including other tests'. Tests that hand one
     * a target run on their own force-loaded floor far from the test grid. The result is relative to the test.
     */
    private static BlockPos pad(GameTestHelper context, int index) {
        BlockPos pad = new BlockPos(index * PAD_SPACING, 0, -PAD_DISTANCE);
        forcePadChunks(context, pad, true);
        for (BlockPos pos : BlockPos.betweenClosed(pad.offset(0, 1, 0), pad.offset(8, 1, 8))) {
            context.setBlock(pos, DWMBlocks.GALLIFREY_GRASS_BLOCK.defaultBlockState());
        }
        return pad;
    }

    /** Mobs in a chunk that has only just been loaded can't be looked up yet. */
    private static GameTestSequence onceLoaded(GameTestHelper context, Runnable spawn) {
        return context.startSequence().thenIdle(20).thenExecute(spawn);
    }

    private static void forcePadChunks(GameTestHelper context, BlockPos pad, boolean forced) {
        BlockPos corner = context.absolutePos(pad);
        for (int x = (corner.getX() - PAD_MARGIN) >> 4; x <= (corner.getX() + PAD_REACH) >> 4; x++) {
            for (int z = (corner.getZ() - PAD_MARGIN) >> 4; z <= (corner.getZ() + PAD_MARGIN) >> 4; z++) {
                context.getLevel().setChunkForced(x, z, forced);
            }
        }
    }
}
