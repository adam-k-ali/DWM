package com.adamkali.dwm.gametest.client;

import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.entity.MondasianEntity;
import com.adamkali.dwm.world.DWMBiomeKeys;
import com.adamkali.dwm.world.MondasDimensions;
import com.adamkali.dwm.world.structure.MondasianRefugeLayout;
import com.adamkali.dwm.world.structure.MondasianRefugeStructure;
import com.adamkali.dwm.world.structure.RefugeCavernPiece;
import com.adamkali.dwm.world.structure.RefugeFarmPiece;
import com.adamkali.dwm.world.structure.RefugeHomePiece;
import com.adamkali.dwm.world.structure.RefugeShaftPiece;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Finds the refuge nearest to spawn in freshly generated Mondas terrain and checks that world generation built it:
 * in the Thermal Caverns, lived in, and joined to the surface by one unbroken ladder. Screenshots:
 * {@code mondasian_refuge} (the plaza from above), {@code mondasian_refuge_farm}, {@code mondasian_refuge_home}
 * and {@code mondasian_refuge_home_inside},
 * {@code mondasian_refuge_shaft} (looking up the ladder) and {@code mondasian_refuge_surface} (the hut).
 */
@ClientGameTestCategory(GameTestCategory.WORLDGEN)
public class MondasianRefugeClientGameTest implements FabricClientGameTest {
    private static final int SEARCH_CHUNKS = 100;
    private static final int SETTLE_TICKS = 40;
    private static final int RESIDENTS_VISIBLE_TICKS = 40;

    /** World positions of the generated refuge. */
    private record Found(BlockPos plaza, BoundingBox farm, BoundingBox home, BlockPos shaftFoot, int surfaceY, Direction exit) {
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

            Found refuge = server.computeOnServer(MondasianRefugeClientGameTest::generateNearest);
            look(context, world, refuge.plaza().offset(-14, 9, 1), refuge.plaza().offset(2, 0, 0));
            context.waitTicks(RESIDENTS_VISIBLE_TICKS);
            server.runOnServer(minecraft -> assertLivedIn(mondas(minecraft), refuge));
            ClientGameTestSupport.screenshot(context, "mondasian_refuge");

            BlockPos farm = refuge.farm().getCenter();
            look(context, world, towards(farm, refuge.plaza(), 6).above(4), farm);
            ClientGameTestSupport.screenshot(context, "mondasian_refuge_farm");
            BlockPos home = refuge.home().getCenter();
            look(context, world, towards(home, refuge.plaza(), 8).above(1), home);
            ClientGameTestSupport.screenshot(context, "mondasian_refuge_home");

            look(context, world, towards(home, refuge.plaza(), 1).below(), towards(home, refuge.plaza(), -3).below(2));
            ClientGameTestSupport.screenshot(context, "mondasian_refuge_home_inside");

            server.runOnServer(minecraft -> assertClimbable(mondas(minecraft), refuge));
            look(context, world, refuge.shaftFoot().above(), refuge.shaftFoot().above(40));
            ClientGameTestSupport.screenshot(context, "mondasian_refuge_shaft");
            BlockPos hut = refuge.shaftFoot().atY(refuge.surfaceY() + 2);
            look(context, world, hut.relative(refuge.exit(), 10).relative(refuge.exit().getClockWise(), 5).above(3), hut);
            ClientGameTestSupport.screenshot(context, "mondasian_refuge_surface");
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

    private static Found generateNearest(MinecraftServer server) {
        ServerLevel level = mondas(server);
        var structure = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(MondasianRefugeStructure.KEY);
        var nearest = level.getChunkSource().getGenerator().findNearestMapStructure(
                level, HolderSet.direct(structure), BlockPos.ZERO, SEARCH_CHUNKS, false);
        if (nearest == null) {
            throw new AssertionError("No refuge within " + SEARCH_CHUNKS + " placement regions of spawn");
        }
        ChunkPos chunk = ChunkPos.containing(nearest.getFirst());
        StructureStart start = level.getChunk(chunk.x(), chunk.z()).getStartForStructure(structure.value());
        if (start == null || !start.isValid()) {
            throw new AssertionError("The located refuge has no start in chunk " + chunk);
        }
        BoundingBox all = start.getBoundingBox();
        for (int cx = (all.minX() >> 4) - 1; cx <= (all.maxX() >> 4) + 1; cx++) {
            for (int cz = (all.minZ() >> 4) - 1; cz <= (all.maxZ() >> 4) + 1; cz++) {
                level.setChunkForced(cx, cz, true);
                level.getChunk(cx, cz);
            }
        }

        BlockPos plaza = new BlockPos(chunk.getMiddleBlockX(), box(start, RefugeHomePiece.class).minY() + 1, chunk.getMiddleBlockZ());
        if (!level.getBiome(plaza.above(3)).is(DWMBiomeKeys.MONDAS_THERMAL_CAVERNS)) {
            throw new AssertionError("Refuge at " + plaza + " is in " + level.getBiome(plaza.above(3)).unwrapKey());
        }
        BoundingBox cavern = box(start, RefugeCavernPiece.class);
        BoundingBox shaft = box(start, RefugeShaftPiece.class);
        if (cavern.maxY() >= shaft.maxY() - RefugeShaftPiece.HUT_ROOF) {
            throw new AssertionError("The cavern breaks through the surface");
        }
        int surfaceY = shaft.maxY() - RefugeShaftPiece.HUT_ROOF - 1;
        BlockPos foot = shaft.getCenter().atY(shaft.minY() + 1);
        Direction exit = Direction.Plane.HORIZONTAL.stream()
                .filter(side -> level.getBlockState(foot.atY(surfaceY + 1).relative(side, 2)).getBlock() instanceof DoorBlock)
                .findFirst()
                .orElseThrow(() -> new AssertionError("The surface hut has no door"));
        return new Found(plaza, box(start, RefugeFarmPiece.class), box(start, RefugeHomePiece.class), foot, surfaceY, exit);
    }

    private static BoundingBox box(StructureStart start, Class<? extends StructurePiece> type) {
        return start.getPieces().stream().filter(type::isInstance).findFirst().orElseThrow().getBoundingBox();
    }

    private static void assertLivedIn(ServerLevel level, Found refuge) {
        List<MondasianEntity> residents = level.getEntitiesOfClass(
                MondasianEntity.class, new AABB(refuge.plaza()).inflate(MondasianRefugeLayout.CAVERN_BOUND));
        int fewest = MondasianRefugeLayout.HOME_MIN * MondasianRefugeLayout.RESIDENTS_PER_HOME;
        if (residents.size() < fewest) {
            throw new AssertionError("Expected at least " + fewest + " residents, found " + residents.size());
        }
        int ripening = 0;
        for (BlockPos pos : BlockPos.betweenClosed(refuge.farm().minX(), refuge.farm().minY(), refuge.farm().minZ(),
                refuge.farm().maxX(), refuge.farm().maxY(), refuge.farm().maxZ())) {
            ripening += level.getBlockState(pos).is(DWMBlocks.HEATROOT) ? 1 : 0;
        }
        if (ripening != 20) {
            throw new AssertionError("Expected 20 Heatroot in the farm, found " + ripening);
        }
    }

    private static void assertClimbable(ServerLevel level, Found refuge) {
        Direction ladder = Direction.Plane.HORIZONTAL.stream()
                .filter(side -> level.getBlockState(refuge.shaftFoot().relative(side)).is(BlockTags.CLIMBABLE))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No ladder at the foot of the shaft " + refuge.shaftFoot()));
        for (int y = refuge.shaftFoot().getY(); y <= refuge.surfaceY() + 1; y++) {
            BlockPos rung = refuge.shaftFoot().relative(ladder).atY(y);
            if (!level.getBlockState(rung).is(BlockTags.CLIMBABLE)) {
                throw new AssertionError("The ladder is broken at " + rung);
            }
        }
        BlockPos outside = refuge.shaftFoot().atY(refuge.surfaceY() + 1).relative(refuge.exit(), 3);
        if (!level.canSeeSky(outside.above()) || !level.isEmptyBlock(outside) || level.isEmptyBlock(outside.below())) {
            throw new AssertionError("The shaft doesn't come out on open ground at " + outside);
        }
    }

    /** {@code distance} blocks from {@code from} towards {@code to}. */
    private static BlockPos towards(BlockPos from, BlockPos to, int distance) {
        double dx = to.getX() - from.getX();
        double dz = to.getZ() - from.getZ();
        double length = Math.max(1.0, Math.sqrt(dx * dx + dz * dz));
        return from.offset((int) Math.round(dx / length * distance), 0, (int) Math.round(dz / length * distance));
    }

    /** Teleports, waits for the chunks, then aims; the teleport would otherwise reset the rotation. */
    private static void look(ClientGameTestContext context, TestSingleplayerContext world, BlockPos eye, BlockPos target) {
        world.getServer().runCommand("execute in dwm:mondas run tp @a " + eye.getX() + " " + eye.getY() + " " + eye.getZ());
        context.waitTicks(5);
        world.getConnection().waitForChunksRender();
        context.getInput().lookAt(target);
        context.waitTicks(SETTLE_TICKS);
    }
}
