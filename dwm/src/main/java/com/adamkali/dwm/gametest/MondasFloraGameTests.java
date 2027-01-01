package com.adamkali.dwm.gametest;

import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.plant.HeatrootBlock;
import com.adamkali.dwm.item.DWMItems;
import com.adamkali.dwm.world.DWMConfiguredFeatures;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Mondas plants (DWM-084): growth without light, tree shape, soil rules and drops. */
public class MondasFloraGameTests {
    private static final BlockPos SOIL = new BlockPos(3, 1, 3);
    private static final BlockPos PLANT = SOIL.above();
    /** Enough random ticks that a plant which can grow will all but certainly have done so. */
    private static final int MANY_TICKS = 300;

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 100, skyAccess = true)
    public void frostwoodSaplingGrowsInTheDark(GameTestHelper context) {
        context.setBlock(SOIL, DWMBlocks.PERMAFROST);
        context.setBlock(PLANT, DWMBlocks.FROSTWOOD_SAPLING);
        enclose(context);
        context.runAfterDelay(20, () -> {
            assertDark(context);
            randomTick(context, 40);
            check(context.getBlockState(PLANT).is(DWMBlocks.FROSTWOOD_SAPLING)
                            && context.getBlockState(PLANT).getValue(SaplingBlock.STAGE) == 1,
                    "the sapling should ready itself in the dark and wait while the box blocks its tree, but is "
                            + context.getBlockState(PLANT));
            // The box is what kept it a sapling: with room it becomes a tree. This tick runs before light returns.
            for (BlockPos wall : BlockPos.betweenClosed(PLANT.offset(-1, 0, -1), PLANT.offset(1, 2, 1))) {
                if (!wall.equals(PLANT)) {
                    context.setBlock(wall, Blocks.AIR);
                }
            }
            randomTick(context, MANY_TICKS);
            context.assertBlockPresent(DWMBlocks.FROSTWOOD_LOG, PLANT);
            context.assertBlockPresent(DWMBlocks.PERMAFROST, SOIL);
            clearTree(context);
            context.succeed();
        });
    }

    /** Every log joins the trunk (corners count, as in vanilla branches), and nothing but logs is placed. */
    @GameTest(structure = "fabric-gametest-api-v1:empty", skyAccess = true)
    public void frostwoodTreesAreBareAndInOnePiece(GameTestHelper context) {
        for (long seed = 0; seed < 12; seed++) {
            context.setBlock(SOIL, DWMBlocks.PERMAFROST);
            context.setBlock(PLANT, Blocks.AIR);
            placeTree(context, seed);
            Set<BlockPos> logs = new HashSet<>();
            for (BlockPos pos : treeSpace()) {
                BlockState state = context.getBlockState(pos);
                if (state.is(DWMBlocks.FROSTWOOD_LOG)) {
                    logs.add(pos.immutable());
                } else {
                    check(state.isAir(), "a tree placed " + state);
                }
            }
            check(logs.size() >= 24 && logs.size() <= 30, "tree " + seed + " has " + logs.size() + " logs");

            Set<BlockPos> reached = new HashSet<>(Set.of(PLANT));
            Deque<BlockPos> open = new ArrayDeque<>(reached);
            while (!open.isEmpty()) {
                BlockPos at = open.poll();
                for (BlockPos next : BlockPos.betweenClosed(at.offset(-1, -1, -1), at.offset(1, 1, 1))) {
                    if (logs.contains(next) && reached.add(next.immutable())) {
                        open.add(next.immutable());
                    }
                }
            }
            check(reached.equals(logs), "tree " + seed + " has floating logs");
            clearTree(context);
        }
        context.succeed();
    }

    /** Leafless trees would otherwise be a dead end: felling them must bring back saplings. */
    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void frostwoodLogsDropSaplings(GameTestHelper context) {
        int logs = 0;
        int saplings = 0;
        for (int i = 0; i < 1000; i++) {
            for (ItemStack drop : drops(context, DWMBlocks.FROSTWOOD_LOG.defaultBlockState())) {
                logs += drop.is(DWMBlocks.FROSTWOOD_LOG.asItem()) ? drop.getCount() : 0;
                saplings += drop.is(DWMBlocks.FROSTWOOD_SAPLING.asItem()) ? drop.getCount() : 0;
            }
        }
        check(logs == 1000, "every log should drop itself, got " + logs);
        check(saplings > 50 && saplings < 160, "about one log in ten should drop a sapling, got " + saplings);
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = 100)
    public void heatrootRipensInTheDarkBesideThermalMoss(GameTestHelper context) {
        context.setBlock(SOIL, DWMBlocks.PERMAFROST);
        context.setBlock(SOIL.east(), DWMBlocks.THERMAL_MOSS);
        context.setBlock(PLANT, DWMBlocks.HEATROOT);
        enclose(context);
        context.runAfterDelay(20, () -> {
            assertDark(context);
            randomTick(context, MANY_TICKS);
            assertHeatrootAge(context, HeatrootBlock.MAX_AGE);

            context.setBlock(SOIL.east(), DWMBlocks.PERMAFROST);
            context.setBlock(PLANT, DWMBlocks.HEATROOT);
            check(!canBonemeal(context), "bone meal should do nothing without thermal moss");
            randomTick(context, MANY_TICKS);
            assertHeatrootAge(context, 0);

            context.setBlock(SOIL, DWMBlocks.THERMAL_MOSS);
            check(canBonemeal(context), "bone meal should work on thermal moss");
            randomTick(context, MANY_TICKS);
            assertHeatrootAge(context, HeatrootBlock.MAX_AGE);
            context.succeed();
        });
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void heatrootDropsRoots(GameTestHelper context) {
        check(DWMItems.HEATROOT.components().has(DataComponents.FOOD), "Heatroot should be edible");
        BlockState young = DWMBlocks.HEATROOT.defaultBlockState();
        BlockState ripe = young.setValue(HeatrootBlock.AGE, HeatrootBlock.MAX_AGE);
        int harvest = 0;
        for (int i = 0; i < 100; i++) {
            check(count(context, young, DWMItems.HEATROOT) == 1, "young Heatroot should give back the root planted");
            harvest += count(context, ripe, DWMItems.HEATROOT);
        }
        check(harvest > 200, "ripe Heatroot should give more than was planted, got " + harvest + " from 100");
        context.succeed();
    }

    @GameTest(structure = "fabric-gametest-api-v1:empty")
    public void plantsStandOnTheirGround(GameTestHelper context) {
        assertSurvives(context, DWMBlocks.RIMEBLOOM, DWMBlocks.FROZEN_PERMAFROST, true);
        assertSurvives(context, DWMBlocks.RIMEBLOOM, Blocks.STONE, false);
        assertSurvives(context, DWMBlocks.FROST_LICHEN, DWMBlocks.FROZEN_PERMAFROST, true);
        assertSurvives(context, DWMBlocks.FROST_LICHEN, Blocks.SNOW_BLOCK, false);
        assertSurvives(context, DWMBlocks.VENTCAP, DWMBlocks.THERMAL_MOSS, true);
        assertSurvives(context, DWMBlocks.VENTCAP, Blocks.DEEPSLATE, true);
        assertSurvives(context, DWMBlocks.VENTCAP, Blocks.GLASS, false);
        assertSurvives(context, DWMBlocks.HEATROOT, DWMBlocks.PERMAFROST, true);
        assertSurvives(context, DWMBlocks.HEATROOT, Blocks.FARMLAND, true);
        assertSurvives(context, DWMBlocks.HEATROOT, Blocks.STONE, false);
        context.succeed();
    }

    private static void assertSurvives(GameTestHelper context, Block plant, Block ground, boolean expected) {
        context.setBlock(SOIL, ground);
        check(plant.defaultBlockState().canSurvive(context.getLevel(), context.absolutePos(PLANT)) == expected,
                plant + (expected ? " should" : " should not") + " stand on " + ground);
    }

    /** Stone all round and above the plant, with one block of air over it. */
    private static void enclose(GameTestHelper context) {
        for (BlockPos pos : BlockPos.betweenClosed(PLANT.offset(-1, 0, -1), PLANT.offset(1, 2, 1))) {
            if (!pos.equals(PLANT) && !pos.equals(PLANT.above())) {
                context.setBlock(pos, Blocks.STONE);
            }
        }
    }

    private static void assertDark(GameTestHelper context) {
        int light = context.getLevel().getMaxLocalRawBrightness(context.absolutePos(PLANT.above()));
        check(light == 0, "the box should be dark, light is " + light);
    }

    private static void randomTick(GameTestHelper context, int times) {
        ServerLevel level = context.getLevel();
        BlockPos pos = context.absolutePos(PLANT);
        RandomSource random = RandomSource.create(7L);
        for (int i = 0; i < times; i++) {
            level.getBlockState(pos).randomTick(level, pos, random);
        }
    }

    private static void assertHeatrootAge(GameTestHelper context, int age) {
        BlockState state = context.getBlockState(PLANT);
        check(state.is(DWMBlocks.HEATROOT) && state.getValue(HeatrootBlock.AGE) == age,
                "expected Heatroot at age " + age + ", got " + state);
    }

    private static boolean canBonemeal(GameTestHelper context) {
        return ((BonemealableBlock) DWMBlocks.HEATROOT).isValidBonemealTarget(
                context.getLevel(), context.absolutePos(PLANT), context.getBlockState(PLANT),
                net.minecraft.world.level.block.BonemealSource.INTERACTION);
    }

    private static void placeTree(GameTestHelper context, long seed) {
        ServerLevel level = context.getLevel();
        boolean placed = level.registryAccess().lookupOrThrow(Registries.FEATURE)
                .getOrThrow(DWMConfiguredFeatures.FROSTWOOD).value()
                .place(level, level.getChunkSource().getGenerator(), RandomSource.create(seed), context.absolutePos(PLANT));
        check(placed, "tree " + seed + " was not placed");
    }

    /** Limbs reach three blocks out, which just fits between the walls of the test area. */
    private static Iterable<BlockPos> treeSpace() {
        return BlockPos.betweenClosed(PLANT.offset(-3, 0, -3), PLANT.offset(3, 14, 3));
    }

    private static void clearTree(GameTestHelper context) {
        for (BlockPos pos : treeSpace()) {
            context.setBlock(pos, Blocks.AIR);
        }
    }

    private static List<ItemStack> drops(GameTestHelper context, BlockState state) {
        return Block.getDrops(state, context.getLevel(), context.absolutePos(PLANT), null);
    }

    private static int count(GameTestHelper context, BlockState state, Item item) {
        return drops(context, state).stream().filter(stack -> stack.is(item)).mapToInt(ItemStack::getCount).sum();
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
