package com.adamkali.dwm.gametest.client;

import com.adamkali.dwm.DWMReference;
import com.adamkali.dwm.entity.CyberMondanEntity;
import com.adamkali.dwm.world.DWMBiomeKeys;
import com.adamkali.dwm.world.MondasDimensions;
import com.adamkali.dwm.world.structure.GarrisonedPoolElement;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Finds conversion facilities (DWM-089) in freshly generated Mondas terrain and checks where they stand and that they
 * are guarded. Screenshots: {@code conversion_facility_<template>}, from inside each version of each room that the
 * nearest facilities have, and {@code conversion_facility_outside}.
 */
@ClientGameTestCategory(GameTestCategory.WORLDGEN)
public class ConversionFacilityClientGameTest implements FabricClientGameTest {
    private static final int SEARCH_REGIONS = 8;
    private static final int MAX_VISITS = 4;
    private static final int ROOMS = 9;
    private static final int SETTLE_TICKS = 40;
    private static final String ROOT = "mondas/conversion_facility/";

    /** Camera and target in template coordinates; rooms are entered from the south, so most look north. */
    private record View(BlockPos eye, BlockPos target) {
    }

    private static final Map<String, View> VIEWS = Map.ofEntries(
            Map.entry("entrance", new View(new BlockPos(7, 20, 12), new BlockPos(12, 16, 8))),
            Map.entry("passage", new View(new BlockPos(2, 2, 8), new BlockPos(2, 1, 0))),
            Map.entry("passage_gate", new View(new BlockPos(2, 2, 8), new BlockPos(2, 1, 0))),
            Map.entry("hall", new View(new BlockPos(2, 4, 14), new BlockPos(10, 1, 6))),
            Map.entry("ward_beds", new View(new BlockPos(6, 3, 13), new BlockPos(6, 1, 3))),
            Map.entry("ward_cells", new View(new BlockPos(6, 3, 13), new BlockPos(5, 1, 3))),
            Map.entry("conversion_line", new View(new BlockPos(7, 3, 17), new BlockPos(7, 1, 4))),
            Map.entry("conversion_ring", new View(new BlockPos(3, 4, 16), new BlockPos(7, 1, 9))),
            Map.entry("store", new View(new BlockPos(5, 3, 9), new BlockPos(5, 1, 1))),
            Map.entry("power_room", new View(new BlockPos(1, 3, 9), new BlockPos(6, 1, 4))),
            Map.entry("barracks", new View(new BlockPos(5, 3, 9), new BlockPos(5, 1, 1))),
            Map.entry("control_room", new View(new BlockPos(7, 4, 13), new BlockPos(7, 1, 5))));

    @Override
    public void runTest(ClientGameTestContext context) {
        // Test worlds have structures switched off by default.
        try (TestSingleplayerContext world = context.worldBuilder()
                .adjustSettings(settings -> settings.setGenerateStructures(true))
                .create()) {
            TestServerContext server = world.getServer();
            ClientGameTestSupport.stage(server, "spectator");
            ClientGameTestSupport.toggleHud(context);

            List<List<PoolElementStructurePiece>> found = server.computeOnServer(ConversionFacilityClientGameTest::find);
            Set<String> seen = new HashSet<>();
            for (List<PoolElementStructurePiece> facility : found.subList(0, Math.min(MAX_VISITS, found.size()))) {
                if (facility.stream().map(ConversionFacilityClientGameTest::template).allMatch(seen::contains)) {
                    continue;
                }
                server.runOnServer(minecraft -> forceChunks(minecraft, facility, true));
                // Mobs in chunks that have only just been loaded can't be looked up yet.
                context.waitTicks(SETTLE_TICKS);
                PoolElementStructurePiece entrance = facility.getFirst();
                if (seen.isEmpty()) {
                    look(context, world, world(entrance, new BlockPos(17, 25, 36)), world(entrance, new BlockPos(9, 21, 9)));
                    ClientGameTestSupport.screenshot(context, "conversion_facility_outside");
                }
                server.runOnServer(minecraft -> assertGuards(mondas(minecraft), facility));
                for (PoolElementStructurePiece piece : facility) {
                    String template = template(piece);
                    if (seen.add(template)) {
                        View view = VIEWS.get(template);
                        look(context, world, world(piece, view.eye()), world(piece, view.target()));
                        ClientGameTestSupport.screenshot(context, "conversion_facility_" + template);
                    }
                }
                server.runOnServer(minecraft -> forceChunks(minecraft, facility, false));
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

    /** Every facility within {@link #SEARCH_REGIONS} placement regions of spawn, nearest first. */
    private static List<List<PoolElementStructurePiece>> find(MinecraftServer server) {
        ServerLevel level = mondas(server);
        Structure facility = level.registryAccess().lookupOrThrow(Registries.STRUCTURE)
                .getValueOrThrow(ResourceKey.create(Registries.STRUCTURE, id("conversion_facility")));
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

        List<List<PoolElementStructurePiece>> found = new ArrayList<>();
        int machineFields = 0;
        for (ChunkPos chunk : candidates) {
            if (!placement.isStructureChunk(state, chunk.x(), chunk.z())) {
                continue;
            }
            machineFields += isMachineFields(level, new BlockPos(chunk.getMiddleBlockX(), 100, chunk.getMiddleBlockZ())) ? 1 : 0;
            StructureStart start = level.getChunk(chunk.x(), chunk.z(), ChunkStatus.STRUCTURE_STARTS)
                    .getStartForStructure(facility);
            if (start == null || !start.isValid()) {
                continue;
            }
            List<PoolElementStructurePiece> pieces = start.getPieces().stream()
                    .map(PoolElementStructurePiece.class::cast).toList();
            if (pieces.size() != ROOMS) {
                throw new AssertionError("A facility has " + pieces.size() + " rooms: " + pieces);
            }
            for (PoolElementStructurePiece piece : pieces) {
                if (!isMachineFields(level, piece.getBoundingBox().getCenter())) {
                    throw new AssertionError(template(piece) + " is outside Machine Fields");
                }
            }
            found.add(pieces);
        }
        System.out.println("[dwm-gametest] " + found.size() + " conversion facilities at " + candidates.size()
                + " sites, " + machineFields + " of them in Machine Fields; nearest: "
                + found.stream().limit(MAX_VISITS).map(pieces -> pieces.getFirst().getBoundingBox().getCenter()).toList());
        if (found.isEmpty()) {
            throw new AssertionError("No conversion facility near spawn");
        }
        return found;
    }

    private static boolean isMachineFields(ServerLevel level, BlockPos pos) {
        return level.getUncachedNoiseBiome(pos.getX() >> 2, pos.getY() >> 2, pos.getZ() >> 2)
                .is(DWMBiomeKeys.MONDAS_MACHINE_FIELDS);
    }

    private static void forceChunks(MinecraftServer server, List<PoolElementStructurePiece> pieces, boolean forced) {
        ServerLevel level = mondas(server);
        BoundingBox box = bounds(pieces);
        for (int cx = (box.minX() >> 4) - 1; cx <= (box.maxX() >> 4) + 1; cx++) {
            for (int cz = (box.minZ() >> 4) - 1; cz <= (box.maxZ() >> 4) + 1; cz++) {
                level.setChunkForced(cx, cz, forced);
                if (forced) {
                    level.getChunk(cx, cz);
                }
            }
        }
    }

    private static BoundingBox bounds(List<PoolElementStructurePiece> pieces) {
        return BoundingBox.encapsulatingBoxes(
                pieces.stream().map(PoolElementStructurePiece::getBoundingBox).toList()).orElseThrow();
    }

    /** A patrol may be passing by, so only CyberMondans with a post count. */
    private static void assertGuards(ServerLevel level, List<PoolElementStructurePiece> pieces) {
        long guards = level.getEntitiesOfClass(CyberMondanEntity.class, AABB.of(bounds(pieces)).inflate(3.0)).stream()
                .filter(cyberman -> cyberman.getPost() != null).count();
        int always = 0;
        int most = 0;
        for (PoolElementStructurePiece piece : pieces) {
            var garrison = ((GarrisonedPoolElement) piece.getElement()).garrison();
            always += (int) garrison.stream().filter(post -> post.chance() == 1.0F).count();
            most += garrison.size();
        }
        System.out.println("[dwm-gametest] " + guards + " guards, expected " + always + " to " + most);
        if (guards < always || guards > most) {
            throw new AssertionError(guards + " guards, expected " + always + " to " + most);
        }
    }

    private static String template(PoolElementStructurePiece piece) {
        return ((GarrisonedPoolElement) piece.getElement()).getTemplateLocation().getPath().substring(ROOT.length());
    }

    private static BlockPos world(PoolElementStructurePiece piece, BlockPos local) {
        return StructureTemplate.transform(local, Mirror.NONE, piece.getRotation(), BlockPos.ZERO).offset(piece.getPosition());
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
