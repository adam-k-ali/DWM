package com.adamkali.dwm.gametest;

import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.entity.CyberMondanEntity;
import com.adamkali.dwm.entity.DWMEntityTypes;
import com.adamkali.dwm.entity.FrostbackEntity;
import com.adamkali.dwm.entity.LanternmothEntity;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** Frostback and Lanternmoth. {@code MondasFaunaClientGameTest} checks that they really spawn on Mondas. */
public class MondasFaunaGameTests {
    /** Fleeing needs more room than the test area, so it runs on a private pad this many blocks away. */
    private static final int FLEE_PAD_OFFSET = 12_000;
    private static final int FLEE_PAD_RADIUS = 24;

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void frostbackMatchesDefinition(GameTestHelper context) {
        assertMatchesDefinition(context, DWMEntityTypes.FROSTBACK);
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void lanternmothMatchesDefinition(GameTestHelper context) {
        assertMatchesDefinition(context, DWMEntityTypes.LANTERNMOTH);
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 200)
    public void mondasAnimalsAcceptTotalDarkness(GameTestHelper context) {
        BlockPos moss = sealedCell(context, new BlockPos(1, 1, 1), DWMBlocks.THERMAL_MOSS);
        BlockPos frozen = sealedCell(context, new BlockPos(5, 1, 5), DWMBlocks.FROZEN_PERMAFROST);
        ServerLevel level = context.getLevel();
        context.succeedWhen(() -> {
            context.assertTrue(level.getMaxLocalRawBrightness(moss) == 0 && level.getMaxLocalRawBrightness(frozen) == 0,
                    "Waiting for the sealed cells to go dark");
            context.assertTrue(placementAllows(level, DWMEntityTypes.LANTERNMOTH, moss),
                    "A Lanternmoth should spawn on thermal moss in the dark");
            context.assertFalse(placementAllows(level, DWMEntityTypes.LANTERNMOTH, frozen),
                    "A Lanternmoth should only spawn on thermal moss");
            context.assertFalse(placementAllows(level, DWMEntityTypes.FROSTBACK, frozen),
                    "A Frostback should not spawn under a roof");
            // The second, per-mob check is where vanilla animals refuse dark positions.
            context.assertTrue(mobAccepts(level, DWMEntityTypes.LANTERNMOTH, moss), "The Lanternmoth refused a dark cell");
            context.assertTrue(mobAccepts(level, DWMEntityTypes.FROSTBACK, frozen), "The Frostback refused a dark cell");
        });
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 200)
    public void frostbackSpawnsOnOpenFrozenGround(GameTestHelper context) {
        BlockPos frozen = new BlockPos(1, 1, 1);
        BlockPos snow = new BlockPos(3, 1, 1);
        BlockPos stone = new BlockPos(5, 1, 1);
        context.setBlock(frozen, DWMBlocks.FROZEN_PERMAFROST);
        context.setBlock(snow, Blocks.SNOW_BLOCK);
        context.setBlock(stone, Blocks.STONE);
        ServerLevel level = context.getLevel();
        context.succeedWhen(() -> {
            context.assertTrue(placementAllows(level, DWMEntityTypes.FROSTBACK, context.absolutePos(frozen.above())),
                    "A Frostback should spawn on frozen permafrost");
            context.assertTrue(placementAllows(level, DWMEntityTypes.FROSTBACK, context.absolutePos(snow.above())),
                    "A Frostback should spawn on snow");
            context.assertFalse(placementAllows(level, DWMEntityTypes.FROSTBACK, context.absolutePos(stone.above())),
                    "A Frostback should not spawn on stone");
        });
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 300)
    public void frostbackBoltsFromDistantCyberMondan(GameTestHelper context) {
        BlockPos pad = new BlockPos(FLEE_PAD_OFFSET, 1, 0);
        forcePadChunks(context, pad, true);
        for (BlockPos pos : BlockPos.betweenClosed(
                pad.offset(-FLEE_PAD_RADIUS, 0, -FLEE_PAD_RADIUS), pad.offset(FLEE_PAD_RADIUS, 3, FLEE_PAD_RADIUS))) {
            context.setBlock(pos, pos.getY() == pad.getY() ? DWMBlocks.FROZEN_PERMAFROST : Blocks.AIR);
        }
        FrostbackEntity frostback = context.spawn(DWMEntityTypes.FROSTBACK, pad.offset(0, 1, -6));
        CyberMondanEntity cyberman = context.spawn(DWMEntityTypes.CYBERMONDAN, pad.offset(0, 1, 12));
        cyberman.setNoAi(true);
        double start = frostback.distanceTo(cyberman);
        context.succeedWhen(() -> {
            context.assertTrue(
                    frostback.distanceTo(cyberman) > start + 5.0,
                    "The Frostback should bolt: started " + start + " blocks away, now " + frostback.distanceTo(cyberman));
            frostback.discard();
            cyberman.discard();
            forcePadChunks(context, pad, false);
        });
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void frostbackOffspringIsACalf(GameTestHelper context) {
        FrostbackEntity adult = EntityDefinitionGameTestSupport.spawnOnGrass(context, DWMEntityTypes.FROSTBACK);
        FrostbackEntity calf = adult.getBreedOffspring(context.getLevel(), adult);
        calf.setBaby(true);
        context.assertTrue(calf.getBbHeight() == 1.0F && calf.getBbWidth() == 0.7F,
                "Calf hitbox is " + calf.getBbWidth() + " x " + calf.getBbHeight());
        calf.setBaby(false);
        context.assertTrue(calf.getBbHeight() == adult.getBbHeight(), "A grown calf should have the adult hitbox");
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 300)
    public void frostbacksBreedWithFrostLichen(GameTestHelper context) {
        FrostbackEntity first = EntityDefinitionGameTestSupport.spawnOnGrass(context, DWMEntityTypes.FROSTBACK);
        FrostbackEntity second = context.spawn(DWMEntityTypes.FROSTBACK, new BlockPos(6, 2, 4));
        Player player = context.makeMockServerPlayer(GameType.SURVIVAL);
        for (FrostbackEntity adult : List.of(first, second)) {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(DWMBlocks.FROST_LICHEN));
            adult.mobInteract(player, InteractionHand.MAIN_HAND);
            context.assertTrue(adult.isInLove(), "Frost lichen should put a Frostback in love mode");
        }
        AABB area = first.getBoundingBox().inflate(8.0);
        context.succeedWhen(() -> context.assertTrue(
                context.getLevel().getEntitiesOfClass(FrostbackEntity.class, area).stream().anyMatch(FrostbackEntity::isBaby),
                "Waiting for a calf"));
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 200)
    public void lanternmothFliesAndHovers(GameTestHelper context) {
        LanternmothEntity moth = EntityDefinitionGameTestSupport.spawnOnGrass(context, DWMEntityTypes.LANTERNMOTH);
        double floor = moth.getY();
        // Its random flight would replace the path ordered here, and may head back down.
        moth.getGoalSelector().removeAllGoals(goal -> goal instanceof WaterAvoidingRandomFlyingGoal);
        moth.getNavigation().moveTo(moth.getX(), floor + 3.0, moth.getZ(), 1.0);
        context.succeedWhen(() -> context.assertTrue(
                moth.getY() > floor + 1.0 && moth.isNoGravity(), "The Lanternmoth has not taken off"));
    }

    private static void assertMatchesDefinition(GameTestHelper context, EntityType<? extends Mob> type) {
        Mob mob = EntityDefinitionGameTestSupport.spawnOnGrass(context, type);
        var definition = EntityDefinitionGameTestSupport.definitionOf(mob);
        EntityDefinitionGameTestSupport.assertAttributesMatch(mob, definition);
        EntityDefinitionGameTestSupport.assertGoalsMatch(mob, definition);
        context.succeed();
    }

    /** Walls and roofs the two air blocks above {@code ground}; returns the absolute position of the lower one. */
    private static BlockPos sealedCell(GameTestHelper context, BlockPos ground, Block block) {
        BlockPos cell = ground.above();
        for (BlockPos pos : BlockPos.betweenClosed(cell.offset(-1, -1, -1), cell.offset(1, 2, 1))) {
            context.setBlock(pos, Blocks.STONE);
        }
        context.setBlock(ground, block);
        context.setBlock(cell, Blocks.AIR);
        context.setBlock(cell.above(), Blocks.AIR);
        return context.absolutePos(cell);
    }

    private static boolean placementAllows(ServerLevel level, EntityType<?> type, BlockPos pos) {
        return SpawnPlacements.isSpawnPositionOk(type, level, pos)
                && SpawnPlacements.checkSpawnRules(type, level, EntitySpawnReason.NATURAL, pos, level.getRandom());
    }

    private static boolean mobAccepts(ServerLevel level, EntityType<? extends Mob> type, BlockPos pos) {
        Mob mob = type.create(level, EntitySpawnReason.NATURAL);
        mob.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
        return mob.checkSpawnRules(level, EntitySpawnReason.NATURAL);
    }

    private static void forcePadChunks(GameTestHelper context, BlockPos pad, boolean forced) {
        BlockPos centre = context.absolutePos(pad);
        for (int cx = (centre.getX() - FLEE_PAD_RADIUS) >> 4; cx <= (centre.getX() + FLEE_PAD_RADIUS) >> 4; cx++) {
            for (int cz = (centre.getZ() - FLEE_PAD_RADIUS) >> 4; cz <= (centre.getZ() + FLEE_PAD_RADIUS) >> 4; cz++) {
                context.getLevel().setChunkForced(cx, cz, forced);
            }
        }
    }
}
