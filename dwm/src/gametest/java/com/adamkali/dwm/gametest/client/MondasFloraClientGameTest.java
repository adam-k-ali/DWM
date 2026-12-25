package com.adamkali.dwm.gametest.client;

import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.block.plant.HeatrootBlock;
import com.adamkali.dwm.world.DWMConfiguredFeatures;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;

/**
 * Mondas plant close-ups. {@code mondas_flora} (noon) and {@code mondas_flora_night} show, from screen-right to
 * screen-left, frost lichen and rimebloom on frozen permafrost, ventcaps on thermal moss, and Heatroot at each
 * of its four ages beside a strip of moss; the hotbar holds the item icons. {@code mondas_frostwood_trees} shows
 * three grown trees. Wild plants and trees are in the {@code MondasDimension} shots.
 */
@ClientGameTestCategory(GameTestCategory.WORLDGEN)
public class MondasFloraClientGameTest implements FabricClientGameTest {
    private static final int PLANT_Y = ClientGameTestSupport.PAD_Y;
    private static final int RENDER_TICKS = 40;
    private static final String[] HOTBAR = {
            "rimebloom", "frost_lichen", "ventcap", "heatroot", "frostwood_sapling"
    };

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            TestServerContext server = world.getServer();
            ClientGameTestSupport.stage(server, "creative");
            server.runCommand("gamerule random_tick_speed 0");
            server.runOnServer(minecraft -> placeFlora(minecraft.overworld()));
            for (int i = 0; i < HOTBAR.length; i++) {
                server.runCommand("item replace entity @a hotbar." + i + " with dwm:" + HOTBAR[i]);
            }
            server.runCommand("tp @a 0 " + PLANT_Y + " 0");
            context.waitTicks(5);
            context.getInput().lookAt(new BlockPos(0, PLANT_Y, 5));
            context.waitTicks(RENDER_TICKS);
            ClientGameTestSupport.screenshot(context, "mondas_flora");

            server.runOnServer(minecraft -> growTrees(minecraft.overworld()));
            server.runCommand("tp @a 0 " + PLANT_Y + " 10 0 -12");
            context.waitTicks(RENDER_TICKS);
            ClientGameTestSupport.screenshot(context, "mondas_frostwood_trees");
            server.runCommand("tp @a 0 " + PLANT_Y + " 0 0 12");

            server.runCommand("time set midnight");
            context.waitTicks(RENDER_TICKS);
            ClientGameTestSupport.screenshot(context, "mondas_flora_night");
        }
    }

    private static void growTrees(ServerLevel level) {
        var tree = level.registryAccess().lookupOrThrow(Registries.CONFIGURED_FEATURE)
                .getOrThrow(DWMConfiguredFeatures.FROSTWOOD).value();
        for (int i = 0; i < 3; i++) {
            BlockPos trunk = new BlockPos(-9 + i * 9, PLANT_Y, 24);
            level.setBlock(trunk.below(), DWMBlocks.PERMAFROST.defaultBlockState(), 2);
            if (!tree.place(level, level.getChunkSource().getGenerator(), RandomSource.create(i), trunk)) {
                throw new AssertionError("Frostwood tree " + i + " did not grow");
            }
        }
    }

    private static void placeFlora(ServerLevel level) {
        for (int z = 3; z <= 6; z++) {
            for (int x = -5; x <= -3; x++) {
                place(level, x, z, DWMBlocks.FROZEN_PERMAFROST,
                        (x + z) % 3 == 0 ? DWMBlocks.RIMEBLOOM : DWMBlocks.FROST_LICHEN);
            }
            for (int x = -2; x <= 0; x++) {
                place(level, x, z, DWMBlocks.THERMAL_MOSS, (x + z) % 2 == 0 ? DWMBlocks.VENTCAP : null);
            }
            for (int age = 0; age <= HeatrootBlock.MAX_AGE; age++) {
                boolean moss = z % 2 == 0;
                place(level, 1 + age, z, moss ? DWMBlocks.THERMAL_MOSS : DWMBlocks.PERMAFROST, null);
                if (!moss) {
                    level.setBlock(new BlockPos(1 + age, PLANT_Y, z),
                            DWMBlocks.HEATROOT.defaultBlockState().setValue(HeatrootBlock.AGE, age), 2);
                }
            }
        }
    }

    private static void place(ServerLevel level, int x, int z, Block ground, Block plant) {
        level.setBlock(new BlockPos(x, PLANT_Y - 1, z), ground.defaultBlockState(), 2);
        if (plant != null) {
            level.setBlock(new BlockPos(x, PLANT_Y, z), plant.defaultBlockState(), 2);
        }
    }
}
