package com.adamkali.dwm.gametest.client;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.entity.CyberMondanEntity;
import com.adamkali.dwm.world.DWMBiomeKeys;
import com.adamkali.dwm.world.MondasDimensions;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Finds homesteads and Cyberman posts in freshly generated Mondas terrain and checks that each version generates, in
 * its own biomes, with guards at the posts only. Screenshots: {@code mondas_homestead_cottage},
 * {@code mondas_homestead_farmstead}, {@code cyberman_post_checkpoint}, {@code cyberman_post_relay} (each from
 * outside), and the same names with {@code _inside}.
 */
@ClientGameTestCategory(GameTestCategory.WORLDGEN)
public class MondasSurfaceLandmarksClientGameTest implements FabricClientGameTest {
    private static final int SEARCH_REGIONS = 12;
    private static final int SETTLE_TICKS = 40;
    private static final Set<ResourceKey<Biome>> HOMESTEAD_BIOMES =
            Set.of(DWMBiomeKeys.MONDAS_FROST_PLAINS, DWMBiomeKeys.MONDAS_FROSTWOOD);
    private static final Set<ResourceKey<Biome>> POST_BIOMES =
            Set.of(DWMBiomeKeys.MONDAS_FROST_PLAINS, DWMBiomeKeys.MONDAS_MACHINE_FIELDS);

    /** {@code front} is the side the entrance faces. */
    private record Found(String name, BoundingBox box, Direction front) {
    }

    @Override
    public void runTest(ClientGameTestContext context) {
        // Test worlds have structures switched off by default.
        try (TestSingleplayerContext world = context.worldBuilder()
                .adjustSettings(settings -> settings.setGenerateStructures(true))
                .create()) {
            TestServerContext server = world.getServer();
            ClientGameTestSupport.stage(server, "spectator");
            ClientGameTestSupport.toggleHud(context);

            List<Found> found = server.computeOnServer(MondasSurfaceLandmarksClientGameTest::findOneOfEach);
            for (Found landmark : found) {
                server.runOnServer(minecraft -> load(minecraft, landmark.box()));
                BlockPos centre = landmark.box().getCenter();
                Direction front = landmark.front();
                look(context, world, centre.relative(front, 14).relative(front.getClockWise(), 8).above(4), centre);
                server.runOnServer(minecraft -> assertGuards(mondas(minecraft), landmark));
                ClientGameTestSupport.screenshot(context, landmark.name());
                BlockPos chest = server.computeOnServer(minecraft -> chest(mondas(minecraft), landmark));
                look(context, world, chest.relative(front, 3).above(), chest);
                ClientGameTestSupport.screenshot(context, landmark.name() + "_inside");
            }
            ClientGameTestSupport.toggleHud(context);
        }
    }

    private static ServerLevel mondas(MinecraftServer server) {
        ServerLevel level = server.getLevel(MondasDimensions.MONDAS_WORLD_KEY);
        if (level == null) {
            throw new AssertionError("dwm:mondas did not load");
        }
        return level;
    }

    /** The nearest of each template, by walking the placement grid outwards from spawn. */
    private static List<Found> findOneOfEach(MinecraftServer server) {
        ServerLevel level = mondas(server);
        var structures = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        Structure homestead = structures.getValueOrThrow(ResourceKey.create(Registries.STRUCTURE, id("mondas_homestead")));
        Structure post = structures.getValueOrThrow(ResourceKey.create(Registries.STRUCTURE, id("cyberman_post")));
        var placement = (RandomSpreadStructurePlacement) level.registryAccess().lookupOrThrow(Registries.STRUCTURE_SET)
                .getValueOrThrow(ResourceKey.create(Registries.STRUCTURE_SET, id("mondas_surface_landmarks"))).placement();
        var state = level.getChunkSource().getGeneratorState();

        List<ChunkPos> candidates = new ArrayList<>();
        for (int x = -SEARCH_REGIONS; x <= SEARCH_REGIONS; x++) {
            for (int z = -SEARCH_REGIONS; z <= SEARCH_REGIONS; z++) {
                candidates.add(placement.getPotentialStructureChunk(
                        state.getLevelSeed(), x * placement.spacing(), z * placement.spacing()));
            }
        }
        candidates.sort(Comparator.comparingInt(chunk -> chunk.x() * chunk.x() + chunk.z() * chunk.z()));

        Map<String, Found> found = new LinkedHashMap<>();
        int checked = 0;
        int homesteads = 0;
        int posts = 0;
        for (ChunkPos chunk : candidates) {
            if (found.size() == 4 && checked >= 60) {
                break;
            }
            checked++;
            if (!placement.isStructureChunk(state, chunk.x(), chunk.z())) {
                continue;
            }
            var access = level.getChunk(chunk.x(), chunk.z(), ChunkStatus.STRUCTURE_STARTS);
            for (Structure structure : List.of(homestead, post)) {
                StructureStart start = access.getStartForStructure(structure);
                if (start == null || !start.isValid()) {
                    continue;
                }
                homesteads += structure == homestead ? 1 : 0;
                posts += structure == post ? 1 : 0;
                Found landmark = describe(structure == homestead ? "mondas_homestead_" : "cyberman_post_", start);
                assertBiome(level, landmark, structure == homestead ? HOMESTEAD_BIOMES : POST_BIOMES);
                found.putIfAbsent(landmark.name(), landmark);
            }
        }
        System.out.println("[dwm-gametest] " + checked + " sites checked: " + homesteads + " homesteads and "
                + posts + " posts; showing " + found);
        if (found.size() != 4) {
            throw new AssertionError("Expected both homesteads and both posts near spawn, found " + found.keySet());
        }
        return List.copyOf(found.values());
    }

    private static Found describe(String prefix, StructureStart start) {
        PoolElementStructurePiece piece = (PoolElementStructurePiece) start.getPieces().getFirst();
        String element = piece.getElement().toString();
        String template = List.of("cottage", "farmstead", "checkpoint", "relay").stream().filter(element::contains)
                .findFirst().orElseThrow(() -> new AssertionError("Unknown template " + element));
        return new Found(prefix + template, piece.getBoundingBox(), piece.getRotation().rotate(Direction.SOUTH));
    }

    private static void assertBiome(ServerLevel level, Found landmark, Set<ResourceKey<Biome>> allowed) {
        BlockPos centre = landmark.box().getCenter();
        ResourceKey<Biome> biome = level.getUncachedNoiseBiome(centre.getX() >> 2, centre.getY() >> 2, centre.getZ() >> 2)
                .unwrapKey().orElseThrow();
        if (!allowed.contains(biome)) {
            throw new AssertionError(landmark + " is in " + biome);
        }
    }

    private static void load(MinecraftServer server, BoundingBox box) {
        ServerLevel level = mondas(server);
        for (int cx = (box.minX() >> 4) - 1; cx <= (box.maxX() >> 4) + 1; cx++) {
            for (int cz = (box.minZ() >> 4) - 1; cz <= (box.maxZ() >> 4) + 1; cz++) {
                level.setChunkForced(cx, cz, true);
                level.getChunk(cx, cz);
            }
        }
    }

    private static BlockPos chest(ServerLevel level, Found landmark) {
        return BlockPos.betweenClosedStream(landmark.box()).filter(pos -> level.getBlockState(pos).is(Blocks.CHEST))
                .map(BlockPos::immutable).findFirst().orElseThrow(() -> new AssertionError(landmark + " has no chest"));
    }

    /** A patrol may be passing by, so only CyberMondans with a post count. */
    private static void assertGuards(ServerLevel level, Found landmark) {
        long guards = level.getEntitiesOfClass(CyberMondanEntity.class, AABB.of(landmark.box()).inflate(3.0)).stream()
                .filter(cyberman -> cyberman.getPost() != null).count();
        boolean isPost = landmark.name().startsWith("cyberman_post");
        if (isPost ? guards < 3 || guards > 6 : guards != 0) {
            throw new AssertionError(landmark + " has " + guards + " guards");
        }
    }

    /** Teleports, waits for the chunks, then aims; the teleport would otherwise reset the rotation. */
    private static void look(ClientGameTestContext context, TestSingleplayerContext world, BlockPos eye, BlockPos target) {
        world.getServer().runCommand("execute in dwm:mondas run tp @a " + eye.getX() + " " + eye.getY() + " " + eye.getZ());
        context.waitTicks(5);
        world.getConnection().waitForChunksRender();
        context.getInput().lookAt(target);
        context.waitTicks(SETTLE_TICKS);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, path);
    }
}
