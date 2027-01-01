package com.adamkali.dwm.gametest;

import com.adamkali.dwm.block.DWMBlocks;
import com.adamkali.dwm.entity.DWMEntityTypes;
import com.adamkali.dwm.entity.MondasianEntity;
import com.adamkali.dwm.entity.MondasianSpawnRules;
import com.adamkali.dwm.world.structure.MondasianRefugeLayout;
import com.adamkali.dwm.world.structure.MondasianRefugeStructure;
import com.adamkali.dwm.world.structure.MondasianRefugeStructure.Entrance;
import com.adamkali.dwm.world.structure.RefugeFarmPiece;
import com.adamkali.dwm.world.structure.RefugeShaftPiece;
import com.adamkali.dwm.world.structure.ThalFrame;
import com.adamkali.dwm.world.structure.ThalSettlementLayout.Cell;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Builds a refuge inside a block of solid rock, chunk by chunk as world generation does, and checks that it is
 * sealed, connected, farmed, lived in and climbable.
 */
public class MondasianRefugeGameTests {
    private static final long SEED = 88L;
    private static final int OFFSET = 24_000;
    private static final int FLOOR_OFFSET = 8;
    private static final int SURFACE_ABOVE_FLOOR = 40;
    private static final int RADIUS = MondasianRefugeLayout.CAVERN_BOUND + 2;
    private static final int ENTITY_VISIBLE_TICKS = 10;
    /** Long enough for residents to walk out of the cavern if nothing kept them there. */
    private static final int STAY_TICKS = 400;

    @GameTest(structure = "fabric-gametest-api-v1:empty", maxTicks = STAY_TICKS + 100)
    public void refugeIsSealedClimbableFarmedAndLivedIn(GameTestHelper context) {
        Site site = new Site(context);
        site.build();
        context.runAfterDelay(ENTITY_VISIBLE_TICKS, () -> site.releaseOnFailure(() -> {
            assertCavern(site);
            assertFarms(site);
            assertShaft(site);
            assertResidentsSpawnOnce(site);
            assertSpawnRules(site);
        }));
        context.runAfterDelay(STAY_TICKS, () -> {
            site.releaseOnFailure(() -> assertResidentsStayed(site));
            site.release();
            context.succeed();
        });
    }

    private static void assertCavern(Site site) {
        check(!site.level.getBlockState(site.waterPocket).is(Blocks.WATER), "water beside the cavern was not sealed");
        for (Cell cell : MondasianRefugeLayout.pathCells(site.layout)) {
            BlockPos ground = site.at(cell.x(), 0, cell.z());
            check(site.level.getBlockState(ground).is(Blocks.GRAVEL), "path missing at " + ground);
            check(site.level.getBlockState(ground.above()).isAir() && site.level.getBlockState(ground.above(2)).isAir(),
                    "path blocked at " + ground);
        }
        for (ThalFrame building : site.layout.buildings()) {
            if (site.layout.homes().contains(building)) {
                BlockPos door = site.at(building.doorCell().x(), 1, building.doorCell().z());
                check(site.level.getBlockState(door).getBlock() instanceof DoorBlock, "home has no door at " + door);
            }
        }
    }

    private static void assertFarms(Site site) {
        for (ThalFrame farm : site.layout.farms()) {
            int crops = 0;
            for (int x = farm.minX(); x <= farm.maxX(); x++) {
                for (int z = farm.minZ(); z <= farm.maxZ(); z++) {
                    BlockPos pos = site.at(x, 1, z);
                    BlockState state = site.level.getBlockState(pos);
                    if (!state.is(DWMBlocks.HEATROOT)) {
                        continue;
                    }
                    crops++;
                    boolean warm = site.level.getBlockState(pos.below()).is(DWMBlocks.THERMAL_MOSS);
                    for (Direction side : Direction.Plane.HORIZONTAL) {
                        warm |= site.level.getBlockState(pos.below().relative(side)).is(DWMBlocks.THERMAL_MOSS);
                    }
                    check(warm && state.canSurvive(site.level, pos), "Heatroot can't grow at " + pos);
                }
            }
            check(crops == (RefugeFarmPiece.SIZE - 2) * (RefugeFarmPiece.SIZE - 3), "farm has " + crops + " Heatroot");
        }
    }

    private static void assertShaft(Site site) {
        ThalFrame shaft = site.layout.shaft();
        int x = shaft.minX() + RefugeShaftPiece.SIZE / 2;
        int z = shaft.minZ() + RefugeShaftPiece.SIZE / 2;
        Direction wall = RefugeShaftPiece.ladderWall(shaft.facing(), site.entrance.exit());
        for (int y = 1; y <= SURFACE_ABOVE_FLOOR + 1; y++) {
            BlockPos rung = site.at(x + wall.getStepX(), y, z + wall.getStepZ());
            BlockState state = site.level.getBlockState(rung);
            check(state.is(BlockTags.CLIMBABLE) && state.canSurvive(site.level, rung), "ladder broken at " + rung);
        }
        // Lights are updated a few ticks after placing, so check the lanterns, not the light level.
        int lanterns = 0;
        for (int y = 1; y <= SURFACE_ABOVE_FLOOR + RefugeShaftPiece.HUT_ROOF; y++) {
            lanterns += site.level.getBlockState(site.at(x, y, z)).is(Blocks.LANTERN) ? 1 : 0;
        }
        int expected = RefugeShaftPiece.landings(0, SURFACE_ABOVE_FLOOR).size() + 2;
        check(lanterns == expected, "expected " + expected + " lanterns in the shaft, found " + lanterns);

        Direction plazaDoor = shaft.facing();
        BlockPos foot = site.at(x + plazaDoor.getStepX() * 2, 1, z + plazaDoor.getStepZ() * 2);
        check(site.level.getBlockState(foot).isAir() && site.level.getBlockState(foot.above()).isAir(), "shaft foot is blocked");
        Direction exit = site.entrance.exit();
        BlockPos hutDoor = site.at(x + exit.getStepX() * 2, SURFACE_ABOVE_FLOOR + 1, z + exit.getStepZ() * 2);
        check(site.level.getBlockState(hutDoor).getBlock() instanceof DoorBlock, "hut has no door at " + hutDoor);
        for (int out = 1; out <= RefugeShaftPiece.APRON; out++) {
            BlockPos outside = hutDoor.relative(exit, out);
            check(site.level.getBlockState(outside).isAir() && site.level.getBlockState(outside.above()).isAir()
                    && !site.level.getBlockState(outside.below()).isAir(), "hut doorway is blocked at " + outside);
        }
    }

    private static void assertResidentsSpawnOnce(Site site) {
        int expected = site.layout.homes().size() * MondasianRefugeLayout.RESIDENTS_PER_HOME;
        List<MondasianEntity> residents = site.residents();
        check(residents.size() == expected, "expected " + expected + " residents, found " + residents.size());
        for (MondasianEntity resident : residents) {
            check(resident.isPersistenceRequired() && resident.hasHome(), "residents must be persistent and homed");
        }
        // As if the chunks were saved and generated again from the stored pieces.
        var serialization = StructurePieceSerializationContext.fromLevel(site.level);
        PiecesContainer reloaded = PiecesContainer.load((ListTag) site.pieces.save(serialization), serialization);
        for (int i = 0; i < reloaded.pieces().size(); i++) {
            check(site.pieces.pieces().get(i).createTag(serialization).equals(reloaded.pieces().get(i).createTag(serialization)),
                    "piece " + i + " changed in the save round trip");
        }
        site.place(reloaded);
        check(site.residents().size() == expected, "reloaded pieces spawned residents again");
    }

    private static void assertSpawnRules(Site site) {
        BlockPos inside = site.at(0, 1, MondasianRefugeLayout.BUILDING_BOUND + 3);
        BlockPos outside = site.at(RADIUS + 40, 1, 0);
        check(MondasianSpawnRules.isInsideRefuge(site.level, inside), "the cavern must count as inside");
        check(!MondasianSpawnRules.isInsideRefuge(site.level, outside), "far away must not count as inside");
        check(SpawnPlacements.checkSpawnRules(DWMEntityTypes.MONDASIAN, site.level, EntitySpawnReason.NATURAL, inside,
                site.level.getRandom()), "an ambient spawn should be allowed inside");
        for (BlockPos pos : List.of(inside, site.at(0, SURFACE_ABOVE_FLOOR + 1, 0))) {
            check(site.level.getChunkSource().getGenerator()
                    .getMobsAt(site.level.getBiome(pos), site.level.structureManager(), MobCategory.MONSTER, pos)
                    .isEmpty(), "monsters can spawn at " + pos);
        }
    }

    private static void assertResidentsStayed(Site site) {
        int expected = site.layout.homes().size() * MondasianRefugeLayout.RESIDENTS_PER_HOME;
        List<MondasianEntity> residents = site.residents();
        check(residents.size() == expected, residents.size() + " of " + expected + " residents are still in the refuge");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    /** Solid rock with a pocket of water against the cavern wall, topped by level permafrost. */
    private static final class Site {
        final ServerLevel level;
        final BlockPos centre;
        final Entrance entrance;
        final MondasianRefugeLayout.Layout layout;
        final PiecesContainer pieces;
        final BlockPos waterPocket;

        Site(GameTestHelper context) {
            this.level = context.getLevel();
            this.centre = context.absolutePos(BlockPos.ZERO).offset(OFFSET, FLOOR_OFFSET, OFFSET);
            this.entrance = new Entrance(Direction.NORTH, centre.getY() + SURFACE_ABOVE_FLOOR, Direction.EAST);
            this.layout = MondasianRefugeLayout.plan(SEED, entrance.side());
            StructurePiecesBuilder builder = new StructurePiecesBuilder();
            MondasianRefugeStructure.buildPieces(builder, centre.getX(), centre.getZ(), centre.getY(), SEED, entrance);
            this.pieces = builder.build();
            int wall = 0;
            while (MondasianRefugeLayout.cavernHeight(SEED, wall, 0) > 0) {
                wall++;
            }
            this.waterPocket = at(wall, 1, 0);
        }

        BlockPos at(int x, int y, int z) {
            return centre.offset(x, y, z);
        }

        void build() {
            force(true);
            for (int x = -RADIUS; x <= RADIUS; x++) {
                for (int z = -RADIUS; z <= RADIUS; z++) {
                    for (int y = -4; y <= MondasianRefugeLayout.CAVERN_HEIGHT + 3; y++) {
                        level.setBlock(at(x, y, z), Blocks.STONE.defaultBlockState(), 2);
                    }
                    level.setBlock(at(x, SURFACE_ABOVE_FLOOR, z), DWMBlocks.PERMAFROST.defaultBlockState(), 2);
                }
            }
            level.setBlock(waterPocket, Blocks.WATER.defaultBlockState(), 2);
            place(pieces);
        }

        void place(PiecesContainer container) {
            StructureGameTestSupport.placePieces(level, level.registryAccess().lookupOrThrow(Registries.STRUCTURE)
                    .getValueOrThrow(MondasianRefugeStructure.KEY), container, centre);
        }

        List<MondasianEntity> residents() {
            return level.getEntitiesOfClass(MondasianEntity.class, new AABB(centre).inflate(RADIUS));
        }

        void releaseOnFailure(Runnable checks) {
            try {
                checks.run();
            } catch (RuntimeException | AssertionError e) {
                release();
                throw e;
            }
        }

        void release() {
            residents().forEach(MondasianEntity::discard);
            force(false);
        }

        private void force(boolean forced) {
            for (int cx = (centre.getX() - RADIUS) >> 4; cx <= (centre.getX() + RADIUS) >> 4; cx++) {
                for (int cz = (centre.getZ() - RADIUS) >> 4; cz <= (centre.getZ() + RADIUS) >> 4; cz++) {
                    level.setChunkForced(cx, cz, forced);
                    if (forced) {
                        level.getChunk(cx, cz);
                    }
                }
            }
        }
    }
}
