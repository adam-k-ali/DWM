package com.adamkali.dwm.gametest;

import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.entity.CyberMondanEntity;
import com.adamkali.dwm.entity.DWMEntityTypes;
import com.adamkali.dwm.entity.MondasianEntity;
import com.adamkali.dwm.entity.MondasianVariant;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

public class MondasianGameTests {
    /** Fleeing needs more room than the 8x8 test area, so it runs on private pads clear of every other test. */
    private static final int PAD_OFFSET = 12_000;
    private static final int PAD_SPACING = 200;
    private static final int PAD_RADIUS = 16;

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void mondasianMatchesDefinition(GameTestHelper context) {
        MondasianEntity mob = EntityDefinitionGameTestSupport.spawnOnGrass(context, DWMEntityTypes.MONDASIAN);
        var definition = EntityDefinitionGameTestSupport.definitionOf(mob);
        EntityDefinitionGameTestSupport.assertAttributesMatch(mob, definition);
        EntityDefinitionGameTestSupport.assertGoalsMatch(mob, definition);
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void mondasianVariantSurvivesSaveAndLoad(GameTestHelper context) {
        MondasianEntity original = EntityDefinitionGameTestSupport.spawnOnGrass(context, DWMEntityTypes.MONDASIAN);
        var registries = context.getLevel().registryAccess();
        for (MondasianVariant variant : MondasianVariant.values()) {
            original.setVariant(variant);
            TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
            original.saveWithoutId(output);

            MondasianEntity reloaded = DWMEntityTypes.MONDASIAN.create(context.getLevel(), EntitySpawnReason.LOAD);
            reloaded.load(TagValueInput.create(ProblemReporter.DISCARDING, registries, output.buildResult()));
            check(reloaded.getVariant() == variant, variant + " reloaded as " + reloaded.getVariant());
        }
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 200)
    public void mondasianFleesACyberMondan(GameTestHelper context) {
        BlockPos pad = layPad(context, 0);
        MondasianEntity mondasian = context.spawn(DWMEntityTypes.MONDASIAN, pad.offset(0, 1, -2));
        CyberMondanEntity cyberman = context.spawn(DWMEntityTypes.CYBERMONDAN, pad.offset(0, 1, 3));
        cyberman.setNoAi(true);
        double start = mondasian.distanceTo(cyberman);
        context.succeedWhen(() -> {
            context.assertTrue(mondasian.distanceTo(cyberman) > start + 3.0,
                    "The Mondasian should flee: started " + start + " away, now " + mondasian.distanceTo(cyberman));
            mondasian.discard();
            cyberman.discard();
            forcePad(context, pad, false);
        });
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 200)
    public void cyberMondanHuntsAMondasian(GameTestHelper context) {
        BlockPos pad = layPad(context, 1);
        MondasianEntity mondasian = context.spawn(DWMEntityTypes.MONDASIAN, pad.offset(0, 1, 6));
        mondasian.setNoAi(true);
        CyberMondanEntity cyberman = context.spawn(DWMEntityTypes.CYBERMONDAN, pad.offset(0, 1, 0));
        context.succeedWhen(() -> {
            context.assertTrue(mondasian.getHealth() < mondasian.getMaxHealth(),
                    "The CyberMondan should reach and hurt the Mondasian; its target is " + cyberman.getTarget());
            mondasian.discard();
            cyberman.discard();
            forcePad(context, pad, false);
        });
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void mondasiansDoNotSpawnNaturallyOutsideARefuge(GameTestHelper context) {
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 7, 1, 7)) {
            context.setBlock(pos, DWMBlocks.THERMAL_MOSS.defaultBlockState());
        }
        var level = context.getLevel();
        BlockPos pos = context.absolutePos(new BlockPos(4, 2, 4));
        for (EntitySpawnReason reason : new EntitySpawnReason[]{
                EntitySpawnReason.NATURAL, EntitySpawnReason.CHUNK_GENERATION,
                EntitySpawnReason.SPAWN_ITEM_USE, EntitySpawnReason.COMMAND}) {
            boolean deliberate = reason == EntitySpawnReason.SPAWN_ITEM_USE || reason == EntitySpawnReason.COMMAND;
            check(SpawnPlacements.checkSpawnRules(DWMEntityTypes.MONDASIAN, level, reason, pos, level.getRandom()) == deliberate,
                    "Unexpected spawn rule outcome for " + reason);
        }
        context.succeed();
    }

    private static BlockPos layPad(GameTestHelper context, int index) {
        BlockPos pad = new BlockPos(PAD_OFFSET + index * PAD_SPACING, 1, 0);
        forcePad(context, pad, true);
        for (int x = -PAD_RADIUS; x <= PAD_RADIUS; x++) {
            for (int z = -PAD_RADIUS; z <= PAD_RADIUS; z++) {
                context.setBlock(pad.offset(x, 0, z), DWMBlocks.THERMAL_MOSS.defaultBlockState());
                for (int y = 1; y <= 3; y++) {
                    context.setBlock(pad.offset(x, y, z), Blocks.AIR.defaultBlockState());
                }
            }
        }
        return pad;
    }

    private static void forcePad(GameTestHelper context, BlockPos pad, boolean forced) {
        BlockPos centre = context.absolutePos(pad);
        for (int cx = (centre.getX() - PAD_RADIUS) >> 4; cx <= (centre.getX() + PAD_RADIUS) >> 4; cx++) {
            for (int cz = (centre.getZ() - PAD_RADIUS) >> 4; cz <= (centre.getZ() + PAD_RADIUS) >> 4; cz++) {
                context.getLevel().setChunkForced(cx, cz, forced);
            }
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
