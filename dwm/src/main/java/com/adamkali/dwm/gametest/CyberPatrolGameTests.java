package com.adamkali.dwm.gametest;

import com.adamkali.dwm.entity.CyberMondanEntity;
import com.adamkali.dwm.entity.CyberPatrolLogic;
import com.adamkali.dwm.entity.DWMEntityTypes;
import com.adamkali.dwm.item.DWMItems;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Patrols need more room than a test structure, so each test that marches builds its own floor far away from
 * the other tests. A pig stands in for the player, because the mock player is always creative.
 */
public class CyberPatrolGameTests {
    private static final int FLOOR_RADIUS = 56;
    private static final int FLOOR_DISTANCE = 5000;
    private static final int FLOOR_SPACING = 200;

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 1200)
    public void squadMarchesTogetherInTwoFiles(GameTestHelper context) {
        BlockPos centre = floor(context, 0);
        List<CyberMondanEntity> squad = squad(context, centre, 5);
        CyberMondanEntity leader = squad.getFirst();
        Vec3 start = leader.position();
        double[] widest = {0.0};
        int[] marching = {0};
        context.onEachTick(() -> {
            if (leader.position().distanceTo(start) < 8.0) {
                return;
            }
            marching[0]++;
            for (CyberMondanEntity member : squad) {
                widest[0] = Math.max(widest[0], member.distanceTo(leader));
            }
        });
        context.succeedWhen(() -> {
            context.assertTrue(leader.position().distanceTo(start) > 22.0, "The leader should march to its first waypoint");
            context.assertTrue(marching[0] > 40 && widest[0] < 8.0,
                    "The squad should stay together, but a member was " + widest[0] + " blocks from the leader");
            Vec3 behind = squad.get(1).position().add(squad.get(2).position()).scale(0.5);
            context.assertTrue(squad.get(1).distanceTo(squad.get(2)) > 0.8, "The first row should walk side by side");
            context.assertTrue(squad.get(3).distanceTo(squad.get(4)) > 0.8, "The second row should walk side by side");
            context.assertTrue(leader.position().distanceTo(behind) < leader.distanceTo(squad.get(3)),
                    "The second row should walk behind the first");
            clear(context, centre, squad);
        });
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 1200)
    public void oneSightingAlertsTheSquadAndItReformsAfterwards(GameTestHelper context) {
        BlockPos centre = floor(context, 1);
        List<CyberMondanEntity> squad = squad(context, centre, 4);
        CyberMondanEntity leader = squad.getFirst();
        Pig pig = EntityTypes.PIG.create(context.getLevel(), EntitySpawnReason.COMMAND);
        pig.setNoAi(true);
        pig.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000.0);
        pig.setHealth(1000.0F);
        pig.snapTo(centre.getX() + 14.5, centre.getY(), centre.getZ() + 0.5, 0.0F, 0.0F);
        context.getLevel().addFreshEntity(pig);

        context.startSequence()
                .thenIdle(25)
                .thenExecute(() -> squad.getLast().setTarget(pig))
                .thenWaitUntil(() -> squad.forEach(member -> context.assertTrue(
                        member.getTarget() == pig, "Every member should attack what one of them sees")))
                .thenWaitUntil(() -> context.assertTrue(
                        squad.stream().anyMatch(member -> member.distanceTo(pig) < 3.0), "The squad should close in"))
                .thenExecute(() -> pig.teleportTo(centre.getX() + 0.5, centre.getY() + 60.0, centre.getZ() + 0.5))
                .thenWaitUntil(() -> squad.forEach(member -> context.assertTrue(
                        member.getTarget() == null, "The squad should give up a target nobody can see")))
                .thenExecute(() -> {
                    // Scattered further than the column is long, so re-forming means walking back.
                    squad.get(1).teleportTo(leader.getX() + 14.0, leader.getY(), leader.getZ());
                    squad.get(2).teleportTo(leader.getX() - 14.0, leader.getY(), leader.getZ());
                })
                .thenIdle(5)
                .thenWaitUntil(() -> squad.forEach(member -> context.assertTrue(
                        member.distanceTo(leader) < 5.5, "The squad should re-form on its leader")))
                .thenExecute(() -> {
                    pig.discard();
                    clear(context, centre, squad);
                })
                .thenSucceed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 200)
    public void squadPicksANewLeader(GameTestHelper context) {
        BlockPos centre = floor(context, 2);
        List<CyberMondanEntity> squad = squad(context, centre, 4);
        context.startSequence()
                .thenIdle(25)
                .thenExecute(() -> squad.getFirst().discard())
                .thenWaitUntil(() -> {
                    context.assertTrue(squad.get(1).isSquadLeader(), "The next member should take over");
                    context.assertTrue(squad.get(2).squadLeader() == squad.get(1) && squad.get(3).squadLeader() == squad.get(1),
                            "The others should follow the new leader");
                })
                .thenExecute(() -> clear(context, centre, squad))
                .thenSucceed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 800)
    public void strandedMemberJumpsDownToItsSquad(GameTestHelper context) {
        BlockPos centre = floor(context, 3);
        List<CyberMondanEntity> squad = squad(context, centre, 3);
        CyberMondanEntity stranded = squad.getLast();
        BlockPos ledge = centre.offset(15, 7, 0);
        context.getLevel().setBlock(ledge, Blocks.STONE.defaultBlockState(), 2);
        stranded.snapTo(ledge.getX() + 0.5, ledge.getY() + 1.0, ledge.getZ() + 0.5, 0.0F, 0.0F);
        context.succeedWhen(() -> {
            context.assertTrue(stranded.getY() < centre.getY() + 1.0 && stranded.distanceTo(squad.getFirst()) < 6.0,
                    "A member on a ledge should jump down and rejoin its squad");
            context.assertTrue(stranded.isAlive(), "The jump must not kill it");
            clear(context, centre, squad);
        });
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void onlyNaturalSpawnsBringASquad(GameTestHelper context) {
        EntityDefinitionGameTestSupport.spawnOnGrass(context, DWMEntityTypes.CYBERMONDAN).discard();
        ServerLevel level = context.getLevel();
        BlockPos pos = context.absolutePos(new BlockPos(4, 2, 4));
        for (int round = 0; round < 12; round++) {
            CyberMondanEntity first = spawn(level, pos, EntitySpawnReason.NATURAL);
            List<CyberMondanEntity> squad = level.getEntitiesOfClass(
                    CyberMondanEntity.class, new AABB(pos).inflate(8.0), member -> member.getSquad() != null);
            check(squad.size() >= CyberPatrolLogic.MIN_SQUAD && squad.size() <= CyberPatrolLogic.MAX_SQUAD,
                    "a patrol spawned with " + squad.size() + " members");
            check(squad.stream().allMatch(member -> first.getSquad().equals(member.getSquad())), "members of different squads");
            check(squad.stream().filter(CyberMondanEntity::isSquadLeader).toList().equals(List.of(first)), "needs one leader");
            squad.forEach(CyberMondanEntity::discard);
        }
        CyberMondanEntity egg = spawn(level, pos, EntitySpawnReason.SPAWN_ITEM_USE);
        check(egg.getSquad() == null, "a spawn egg must give a single CyberMondan");
        check(level.getEntitiesOfClass(CyberMondanEntity.class, new AABB(pos).inflate(8.0)).size() == 1, "an egg brought friends");
        egg.discard();
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void squadSurvivesSaveAndLoad(GameTestHelper context) {
        CyberMondanEntity original = EntityDefinitionGameTestSupport.spawnOnGrass(context, DWMEntityTypes.CYBERMONDAN);
        UUID squad = UUID.randomUUID();
        for (boolean leader : new boolean[]{true, false}) {
            original.joinSquad(squad, 3, leader);
            TagValueOutput output = TagValueOutput.createWithContext(
                    ProblemReporter.DISCARDING, context.getLevel().registryAccess());
            original.saveWithoutId(output);
            CyberMondanEntity reloaded = DWMEntityTypes.CYBERMONDAN.create(context.getLevel(), EntitySpawnReason.LOAD);
            reloaded.load(TagValueInput.create(
                    ProblemReporter.DISCARDING, context.getLevel().registryAccess(), output.buildResult()));
            check(squad.equals(reloaded.getSquad()) && reloaded.isSquadLeader() == leader, "squad lost on reload");
        }
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void cyberMondanDropsSteelScrap(GameTestHelper context) {
        ServerLevel level = context.getLevel();
        EntityDefinitionGameTestSupport.spawnOnGrass(context, DWMEntityTypes.CYBERMONDAN).discard();
        BlockPos pos = context.absolutePos(new BlockPos(4, 2, 4));
        for (int i = 0; i < 20; i++) {
            CyberMondanEntity victim = spawn(level, pos, EntitySpawnReason.COMMAND);
            victim.hurtServer(level, victim.damageSources().generic(), 1000.0F);
        }
        List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(6.0));
        check(drops.stream().anyMatch(item -> item.getItem().is(DWMItems.STEEL_SCRAP)), "20 CyberMondans dropped no scrap");
        check(drops.stream().noneMatch(item -> item.getItem().is(DWMItems.CYBER_COMPONENT)),
                "a component needs a player's kill");
        drops.forEach(ItemEntity::discard);
        context.succeed();
    }

    private static CyberMondanEntity spawn(ServerLevel level, BlockPos pos, EntitySpawnReason reason) {
        CyberMondanEntity mob = DWMEntityTypes.CYBERMONDAN.create(level, reason);
        mob.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), reason, null);
        level.addFreshEntityWithPassengers(mob);
        return mob;
    }

    private static List<CyberMondanEntity> squad(GameTestHelper context, BlockPos centre, int size) {
        UUID id = UUID.randomUUID();
        List<CyberMondanEntity> squad = new ArrayList<>();
        for (int slot = 0; slot < size; slot++) {
            CyberMondanEntity member = DWMEntityTypes.CYBERMONDAN.create(context.getLevel(), EntitySpawnReason.COMMAND);
            member.snapTo(centre.getX() + 0.5 + slot % 2, centre.getY(), centre.getZ() + 0.5 + slot, 0.0F, 0.0F);
            member.joinSquad(id, slot, slot == 0);
            member.setPersistenceRequired();
            context.getLevel().addFreshEntity(member);
            squad.add(member);
        }
        return squad;
    }

    private static BlockPos floor(GameTestHelper context, int index) {
        ServerLevel level = context.getLevel();
        BlockPos centre = context.absolutePos(new BlockPos(4, 2, 4))
                .offset(FLOOR_DISTANCE + index * FLOOR_SPACING, 0, 0);
        forceChunks(level, centre, true);
        for (BlockPos pos : BlockPos.betweenClosed(
                centre.offset(-FLOOR_RADIUS, -1, -FLOOR_RADIUS), centre.offset(FLOOR_RADIUS, -1, FLOOR_RADIUS))) {
            level.setBlock(pos, Blocks.STONE.defaultBlockState(), 2);
        }
        return centre;
    }

    private static void clear(GameTestHelper context, BlockPos centre, List<? extends LivingEntity> mobs) {
        mobs.forEach(LivingEntity::discard);
        forceChunks(context.getLevel(), centre, false);
    }

    private static void forceChunks(ServerLevel level, BlockPos centre, boolean forced) {
        for (int x = (centre.getX() - FLOOR_RADIUS) >> 4; x <= (centre.getX() + FLOOR_RADIUS) >> 4; x++) {
            for (int z = (centre.getZ() - FLOOR_RADIUS) >> 4; z <= (centre.getZ() + FLOOR_RADIUS) >> 4; z++) {
                level.setChunkForced(x, z, forced);
            }
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
