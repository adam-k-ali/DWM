package com.adamkali.dwm.gametest.client;

import com.adamkali.dwm.entity.DWMEntityTypes;
import com.adamkali.dwm.world.DWMBiomeKeys;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

import java.util.List;

/**
 * Animals that Mondas spawned by itself, in the dark: {@code mondas_frostbacks} is a herd placed by chunk
 * generation and {@code mondas_lanternmoths} moths that appeared around a player in the caverns.
 */
@ClientGameTestCategory({GameTestCategory.WORLDGEN, GameTestCategory.ENTITIES})
public class MondasFaunaClientGameTest implements FabricClientGameTest {
    /** 15 x 15 chunks, just under the 256 that one forceload command allows. */
    private static final int HERD_AREA_BLOCKS = 7 * 16;
    private static final int SPAWN_WAIT_TICKS = 1200;

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            TestServerContext server = world.getServer();
            // Spectators don't trigger natural spawning, so a herd found now was placed by chunk generation.
            ClientGameTestSupport.stage(server, "spectator");
            server.runCommand("gamerule spawn_mobs true");
            ClientGameTestSupport.toggleHud(context);

            BlockPos plains = server.computeOnServer(minecraft -> MondasDimensionClientGameTest.dryGround(
                    MondasDimensionClientGameTest.mondas(minecraft), DWMBiomeKeys.MONDAS_FROST_PLAINS));
            server.runCommand("execute in dwm:mondas run forceload add "
                    + (plains.getX() - HERD_AREA_BLOCKS) + " " + (plains.getZ() - HERD_AREA_BLOCKS) + " "
                    + (plains.getX() + HERD_AREA_BLOCKS) + " " + (plains.getZ() + HERD_AREA_BLOCKS));
            BlockPos herd = waitForSpawn(context, server, DWMEntityTypes.FROSTBACK);
            MondasDimensionClientGameTest.view(context, world, herd.offset(0, 3, -7), 0, 25);
            ClientGameTestSupport.screenshot(context, "mondas_frostbacks");
            server.runCommand("execute in dwm:mondas run forceload remove all");

            BlockPos cave = server.computeOnServer(minecraft ->
                    MondasDimensionClientGameTest.cavernFloor(MondasDimensionClientGameTest.mondas(minecraft)));
            server.runCommand("gamemode creative @a");
            MondasDimensionClientGameTest.view(context, world, cave.above(), 0, 0);
            waitForSpawn(context, server, DWMEntityTypes.LANTERNMOTH);
            server.runCommand("gamemode spectator @a");
            MondasDimensionClientGameTest.view(context, world, cave.above(2), 0, 0);
            server.runOnServer(minecraft -> gatherInView(MondasDimensionClientGameTest.mondas(minecraft), cave));
            context.waitTicks(5);
            ClientGameTestSupport.screenshot(context, "mondas_lanternmoths");
            ClientGameTestSupport.toggleHud(context);
        }
    }

    /** Moths appear at least 24 blocks from the player, so up to three are brought in front of the camera. */
    private static void gatherInView(ServerLevel level, BlockPos cave) {
        List<? extends Mob> moths = level.getEntities(DWMEntityTypes.LANTERNMOTH, moth -> true);
        for (int i = 0; i < Math.min(3, moths.size()); i++) {
            Mob moth = moths.get(i);
            moth.setNoAi(true);
            moth.teleportTo(cave.getX() - 0.7 + 1.2 * i, cave.getY() + 3.2 + 0.4 * (i % 2), cave.getZ() + 3.5 + i);
        }
    }

    /** Position of the first mob of {@code type} that Mondas spawned; fails if none turns up in time. */
    private static BlockPos waitForSpawn(ClientGameTestContext context, TestServerContext server, EntityType<? extends Mob> type) {
        for (int waited = 0; waited < SPAWN_WAIT_TICKS; waited += 20) {
            context.waitTicks(20);
            BlockPos found = server.computeOnServer(minecraft -> {
                List<? extends Mob> mobs = MondasDimensionClientGameTest.mondas(minecraft).getEntities(type, mob -> true);
                return mobs.isEmpty() ? null : mobs.getFirst().blockPosition();
            });
            if (found != null) {
                return found;
            }
        }
        throw new AssertionError("No " + type + " spawned within " + SPAWN_WAIT_TICKS + " ticks");
    }
}
