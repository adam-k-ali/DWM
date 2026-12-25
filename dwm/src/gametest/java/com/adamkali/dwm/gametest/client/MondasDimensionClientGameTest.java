package com.adamkali.dwm.gametest.client;

import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.config.DWMConfig;
import com.adamkali.dwm.tardis.interior.TardisPlotAllocator;
import com.adamkali.dwm.tardis.logic.LandingSiteLogic;
import com.adamkali.dwm.tardis.portal.PortalStreamKind;
import com.adamkali.dwm.world.DWMBiomeKeys;
import com.adamkali.dwm.world.MondasDimensions;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.List;
import java.util.UUID;

/**
 * Real Mondas terrain. {@code mondas_sky} looks straight up at noon during an Overworld thunderstorm, so a sun,
 * a moon or missing stars would show. Each surface biome gets an eye-level shot without any light source and an
 * aerial one, {@code mondas_from_tardis_door} looks out of a landed TARDIS (that view draws its own sky), and the caverns get one as the player sees them and one with night vision.
 */
@ClientGameTestCategory(GameTestCategory.WORLDGEN)
public class MondasDimensionClientGameTest implements FabricClientGameTest {
    private static final List<ResourceKey<Biome>> SURFACE = List.of(
            DWMBiomeKeys.MONDAS_FROST_PLAINS,
            DWMBiomeKeys.MONDAS_FROSTWOOD,
            DWMBiomeKeys.MONDAS_MACHINE_FIELDS
    );
    private static final int SEARCH_RADIUS = 6400;
    private static final int SETTLE_TICKS = 40;

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            TestServerContext server = world.getServer();
            ClientGameTestSupport.stage(server, "spectator");
            server.runCommand("weather thunder");
            ClientGameTestSupport.toggleHud(context);

            for (ResourceKey<Biome> biome : SURFACE) {
                String name = biome.identifier().getPath();
                server.runOnServer(minecraft -> assertTardisCanLand(mondas(minecraft), biome));
                BlockPos ground = server.computeOnServer(minecraft -> dryGround(mondas(minecraft), biome));
                view(context, world, ground.above(), 0, 5);
                ClientGameTestSupport.screenshot(context, name);
                if (biome == DWMBiomeKeys.MONDAS_FROST_PLAINS) {
                    view(context, world, ground.above(), 0, -90);
                    ClientGameTestSupport.screenshot(context, "mondas_sky");
                    assertAlwaysNight(context, server);
                    view(context, world, ground.above(), 90, -20);
                    ClientGameTestSupport.screenshot(context, "mondas_sky_horizon");
                }
                view(context, world, ground.above(30), 0, 30);
                ClientGameTestSupport.screenshot(context, name + "_aerial");
            }

            BlockPos shell = server.computeOnServer(minecraft -> dryGround(mondas(minecraft), DWMBiomeKeys.MONDAS_FROST_PLAINS))
                    .above(12);
            lookOutOfTardis(context, world, shell);

            BlockPos ice = server.computeOnServer(minecraft -> frozenLake(mondas(minecraft)));
            view(context, world, ice.above(4), 0, 25);
            ClientGameTestSupport.screenshot(context, "mondas_frozen_lake");

            BlockPos cave = server.computeOnServer(minecraft -> cavernFloor(mondas(minecraft)));
            view(context, world, cave.above(2), 0, 10);
            ClientGameTestSupport.screenshot(context, "mondas_thermal_caverns");
            server.runCommand("effect give @a minecraft:night_vision infinite 0 true");
            context.waitTicks(SETTLE_TICKS);
            ClientGameTestSupport.screenshot(context, "mondas_thermal_caverns_night_vision");
            ClientGameTestSupport.toggleHud(context);
        }
    }

    /** Checked while the Overworld has a noon thunderstorm, the case that would hide the stars. */
    private static void assertAlwaysNight(ClientGameTestContext context, TestServerContext server) {
        server.runOnServer(minecraft -> {
            if (!minecraft.overworld().isRaining() || mondas(minecraft).canHaveWeather()) {
                throw new AssertionError("Expected rain in the Overworld and no weather on Mondas");
            }
        });
        float stars = context.computeOnClient(client -> client.gameRenderer.mainCamera().attributeProbe()
                .getValue(EnvironmentAttributes.STAR_BRIGHTNESS, 1.0F));
        if (stars != 1.0F) {
            throw new AssertionError("Stars are at " + stars + " instead of full brightness");
        }
    }

    /** The steps the biome dial's landing takes: locate the biome, load the site, find a surface cell. */
    private static void assertTardisCanLand(ServerLevel level, ResourceKey<Biome> biome) {
        BlockPos site = LandingSiteLogic.locateClosestBiome(level, biome, new BlockPos(0, 80, 0))
                .orElseThrow(() -> new AssertionError("The dial cannot locate " + biome.identifier()));
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                level.getChunk((site.getX() >> 4) + dx, (site.getZ() >> 4) + dz);
            }
        }
        BlockPos landing = LandingSiteLogic.findSurfaceLanding(level, site, Direction.NORTH)
                .orElseThrow(() -> new AssertionError("No landing cell in " + biome.identifier() + " at " + site));
        if (!level.canSeeSky(landing) || !level.getBiome(landing).is(biome)) {
            throw new AssertionError("Dialled " + biome.identifier() + " but landed at " + landing
                    + " in " + level.getBiome(landing).unwrapKey());
        }
    }

    private static ServerLevel mondas(net.minecraft.server.MinecraftServer server) {
        ServerLevel level = server.getLevel(MondasDimensions.MONDAS_WORLD_KEY);
        if (level == null) {
            throw new AssertionError("dwm:mondas did not load");
        }
        return level;
    }

    private static void view(ClientGameTestContext context, TestSingleplayerContext world, BlockPos eye, int yaw, int pitch) {
        world.getServer().runCommand("execute in dwm:mondas run tp @a " + eye.getX() + " " + eye.getY() + " "
                + eye.getZ() + " " + yaw + " " + pitch);
        context.waitTicks(5);
        world.getConnection().waitForChunksRender();
        context.waitTicks(SETTLE_TICKS);
    }

    /** A dry surface block of {@code biome}, with the biome's own ground still around it 24 blocks out. */
    private static BlockPos dryGround(ServerLevel level, ResourceKey<Biome> biome) {
        for (int ring = 0; ring < 12; ring++) {
            for (Direction side : Direction.Plane.HORIZONTAL) {
                BlockPos origin = new BlockPos(side.getStepX() * ring * 600, 80, side.getStepZ() * ring * 600);
                var found = level.findClosestBiome3d(b -> b.is(biome), origin, SEARCH_RADIUS, 64, 64);
                if (found == null) {
                    continue;
                }
                BlockPos near = found.getFirst();
                BlockPos top = surface(level, near);
                boolean inside = top.getY() > level.getSeaLevel() + 2;
                for (Direction edge : Direction.Plane.HORIZONTAL) {
                    inside = inside && level.getBiome(surface(level, near.relative(edge, 24))).is(biome);
                }
                if (inside) {
                    return top;
                }
            }
        }
        throw new AssertionError("No dry " + biome.identifier() + " found");
    }

    /** A TARDIS on a small pad above the plains, seen from its console room at Overworld noon in a storm. */
    private static void lookOutOfTardis(ClientGameTestContext context, TestSingleplayerContext world, BlockPos shell) {
        TestServerContext server = world.getServer();
        DWMConfig.setBoolean(DWMConfig.ENABLE_DOOR_PORTALS, true);
        try {
            server.runCommand("execute in dwm:mondas run forceload add " + (shell.getX() - 48) + " " + (shell.getZ() - 48)
                    + " " + (shell.getX() + 48) + " " + (shell.getZ() + 48));
            server.runOnServer(minecraft -> {
                for (BlockPos pad : BlockPos.betweenClosed(shell.offset(-2, -1, -2), shell.offset(2, -1, 2))) {
                    mondas(minecraft).setBlock(pad, DWMBlocks.STEEL_PLATING.defaultBlockState(), 3);
                }
            });
            UUID id = ClientGameTestSupport.placeTardisWithOpenDoor(server, MondasDimensions.MONDAS_WORLD_KEY, shell);
            ClientGameTestSupport.waitForInteriorReady(server, MondasDimensions.MONDAS_WORLD_KEY, shell, id);
            BlockPos plot = TardisPlotAllocator.plotOrigin(id);
            server.runCommand(String.format("execute in dwm:tardis run tp @a %.1f %.1f %.1f 180 -10",
                    plot.getX() + 5.5, plot.getY() + 1.0, plot.getZ() + 3.5));
            ClientGameTestSupport.waitForPortalRendered(context, PortalStreamKind.SOTO, id);
            context.waitTicks(SETTLE_TICKS);
            ClientGameTestSupport.screenshot(context, "mondas_from_tardis_door");
        } finally {
            DWMConfig.setBoolean(DWMConfig.ENABLE_DOOR_PORTALS, false);
        }
    }

    private static BlockPos frozenLake(ServerLevel level) {
        var generator = level.getChunkSource().getGenerator();
        var random = level.getChunkSource().randomState();
        for (int ring = 1; ring < 100; ring++) {
            for (Direction side : Direction.Plane.HORIZONTAL) {
                int x = side.getStepX() * ring * 64;
                int z = side.getStepZ() * ring * 64;
                if (generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, random) < level.getSeaLevel() - 4) {
                    BlockPos top = surface(level, new BlockPos(x, 0, z));
                    if (!level.getBlockState(top).is(Blocks.ICE)) {
                        throw new AssertionError("Open water at " + top + " is " + level.getBlockState(top));
                    }
                    return top;
                }
            }
        }
        throw new AssertionError("No water found");
    }

    private static BlockPos surface(ServerLevel level, BlockPos pos) {
        level.getChunk(pos);
        return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos).below();
    }

    /** The mossy cavern floor with the most open space over it near the closest caverns. */
    private static BlockPos cavernFloor(ServerLevel level) {
        var found = level.findClosestBiome3d(
                b -> b.is(DWMBiomeKeys.MONDAS_THERMAL_CAVERNS), new BlockPos(0, 0, 0), SEARCH_RADIUS, 64, 64);
        if (found == null) {
            throw new AssertionError("No Thermal Caverns found");
        }
        BlockPos best = null;
        int bestScore = 0;
        BlockPos centre = found.getFirst();
        for (BlockPos pos : BlockPos.betweenClosed(
                centre.getX() - 40, -50, centre.getZ() - 40, centre.getX() + 40, 50, centre.getZ() + 40)) {
            if (!level.getBlockState(pos).is(DWMBlocks.THERMAL_MOSS)) {
                continue;
            }
            int score = 0;
            while (score < 12 && level.isEmptyBlock(pos.above(3).south(score + 1))) {
                score++;
            }
            if (score > bestScore && level.isEmptyBlock(pos.above(2)) && level.isEmptyBlock(pos.above(3))) {
                bestScore = score;
                best = pos.immutable();
            }
        }
        if (best == null) {
            throw new AssertionError("No thermal moss floor near " + centre);
        }
        return best;
    }
}
