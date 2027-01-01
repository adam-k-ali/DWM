package com.adamkali.dwm.world.structure;

import com.adamkali.dwm.DWMReference;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.IntPredicate;

/**
 * The Mondasian refuge. Code-built (no NBT): {@link MondasianRefugeLayout} plans it, and this class finds a natural
 * cave floor in the Thermal Caverns with dry, fairly level ground above one side of it for the shaft.
 *
 * <p>Biome, rarity and spawn suppression are data ({@code worldgen/structure/mondasian_refuge.json} and
 * {@code worldgen/structure_set/mondasian_refuge.json}). It generates after every feature of its own chunk, so ores,
 * trees and ventcaps don't grow through the buildings.
 */
public class MondasianRefugeStructure extends Structure {
    public static final Identifier ID = Identifier.fromNamespaceAndPath(DWMReference.MOD_ID, "mondasian_refuge");
    public static final ResourceKey<Structure> KEY = ResourceKey.create(Registries.STRUCTURE, ID);
    public static final MapCodec<MondasianRefugeStructure> CODEC = simpleCodec(MondasianRefugeStructure::new);

    /** Open air a natural cave floor needs to attract a refuge. */
    static final int MIN_CAVE_HEADROOM = 4;
    /** Rock kept between the cavern's highest ceiling and the surface, and between its floor and the world's. */
    private static final int ROOF_ROCK = 8;
    private static final int BASE_ROCK = 12;
    private static final int[][] CAVE_PROBES = {{0, 0}, {8, 0}, {-8, 0}, {0, 8}, {0, -8}};
    /** The biome must be Thermal Caverns this far out on all four sides, not only in the middle. */
    private static final int BIOME_PROBE = 14;

    public MondasianRefugeStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public StructureType<?> type() {
        return DWMStructureTypes.MONDASIAN_REFUGE;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int x = context.chunkPos().getMiddleBlockX();
        int z = context.chunkPos().getMiddleBlockZ();
        OptionalInt cave = findCaveFloor(context, x, z);
        if (cave.isEmpty()) {
            return Optional.empty();
        }
        int floorY = cave.getAsInt();
        long seed = context.random().nextLong();
        for (Direction side : Direction.Plane.HORIZONTAL.shuffledCopy(context.random())) {
            Optional<Entrance> entrance = findEntrance(context, x, z, side);
            if (entrance.isPresent()) {
                return Optional.of(new GenerationStub(
                        new BlockPos(x, floorY + MIN_CAVE_HEADROOM, z),
                        builder -> buildPieces(builder, x, z, floorY, seed, entrance.get())));
            }
        }
        return Optional.empty();
    }

    /** Where the shaft comes up: the side of the plaza it stands on, its surface block and the way its door faces. */
    public record Entrance(Direction side, int surfaceY, Direction exit) {
    }

    private static OptionalInt findCaveFloor(GenerationContext context, int x, int z) {
        int highest = Integer.MIN_VALUE;
        for (int[] probe : CAVE_PROBES) {
            int px = x + probe[0];
            int pz = z + probe[1];
            int surface = surfaceY(context, px, pz, Heightmap.Types.OCEAN_FLOOR_WG);
            NoiseColumn column = context.chunkGenerator().getBaseColumn(px, pz, context.heightAccessor(), context.randomState());
            OptionalInt floor = highestCaveFloor(
                    y -> column.getBlock(y).isAir(),
                    y -> column.getBlock(y).isSolidRender(),
                    context.heightAccessor().getMinY() + BASE_ROCK,
                    surface - MondasianRefugeLayout.CAVERN_HEIGHT - ROOF_ROCK);
            if (floor.isPresent() && floor.getAsInt() > highest && isInCaverns(context, x, floor.getAsInt(), z)) {
                highest = floor.getAsInt();
            }
        }
        return highest == Integer.MIN_VALUE ? OptionalInt.empty() : OptionalInt.of(highest);
    }

    /** The highest solid block from {@code maxY} down to {@code minY} with {@link #MIN_CAVE_HEADROOM} air above it. */
    static OptionalInt highestCaveFloor(IntPredicate air, IntPredicate solid, int minY, int maxY) {
        int headroom = 0;
        for (int y = maxY + MIN_CAVE_HEADROOM; y >= minY; y--) {
            if (air.test(y)) {
                headroom++;
                continue;
            }
            if (headroom >= MIN_CAVE_HEADROOM && y <= maxY && solid.test(y)) {
                return OptionalInt.of(y);
            }
            headroom = 0;
        }
        return OptionalInt.empty();
    }

    private static boolean isInCaverns(GenerationContext context, int x, int floorY, int z) {
        int y = floorY + MIN_CAVE_HEADROOM;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (!isAllowedBiome(context, x + side.getStepX() * BIOME_PROBE, y, z + side.getStepZ() * BIOME_PROBE)) {
                return false;
            }
        }
        return isAllowedBiome(context, x, y, z);
    }

    private static boolean isAllowedBiome(GenerationContext context, int x, int y, int z) {
        return context.validBiome().test(context.biomeSource().getNoiseBiome(
                QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z), context.randomState().sampler()));
    }

    /** Needs dry ground at the shaft, not down a pit or cave mouth, and, on at least one side of it, ground within a step of the same height. */
    private static Optional<Entrance> findEntrance(GenerationContext context, int x, int z, Direction side) {
        ThalFrame frame = MondasianRefugeLayout.shaftFrame(side);
        int shaftX = x + frame.minX() + RefugeShaftPiece.SIZE / 2;
        int shaftZ = z + frame.minZ() + RefugeShaftPiece.SIZE / 2;
        int surface = surfaceY(context, shaftX, shaftZ, Heightmap.Types.WORLD_SURFACE_WG);
        if (surface < context.chunkGenerator().getSeaLevel() - 1
                || surface != surfaceY(context, shaftX, shaftZ, Heightmap.Types.OCEAN_FLOOR_WG)) {
            return Optional.empty();
        }
        int reach = RefugeShaftPiece.SIZE / 2 + RefugeShaftPiece.APRON + 1;
        for (Direction exit : Direction.Plane.HORIZONTAL) {
            int outX = shaftX + exit.getStepX() * reach;
            int outZ = shaftZ + exit.getStepZ() * reach;
            int outside = surfaceY(context, outX, outZ, Heightmap.Types.WORLD_SURFACE_WG);
            if (Math.abs(outside - surface) <= 1
                    && outside == surfaceY(context, outX, outZ, Heightmap.Types.OCEAN_FLOOR_WG)) {
                return Optional.of(new Entrance(side, surface, exit));
            }
        }
        return Optional.empty();
    }

    /** The top block of the terrain, before caves carved later and features. */
    private static int surfaceY(GenerationContext context, int x, int z, Heightmap.Types type) {
        return context.chunkGenerator().getFirstOccupiedHeight(x, z, type, context.heightAccessor(), context.randomState());
    }

    /** Adds the cavern first, because every other piece stands on its floor. */
    public static void buildPieces(
            StructurePiecesBuilder builder, int centreX, int centreZ, int floorY, long seed, Entrance entrance
    ) {
        MondasianRefugeLayout.Layout layout = MondasianRefugeLayout.plan(seed, entrance.side());
        BlockPos plaza = new BlockPos(centreX, floorY + 1, centreZ);
        builder.addPiece(new RefugeCavernPiece(centreX, centreZ, floorY, seed, entrance.side()));
        for (ThalFrame farm : layout.farms()) {
            builder.addPiece(new RefugeFarmPiece(farm.translated(centreX, centreZ), floorY));
        }
        for (ThalFrame home : layout.homes()) {
            builder.addPiece(new RefugeHomePiece(home.translated(centreX, centreZ), floorY, plaza));
        }
        builder.addPiece(new RefugeShaftPiece(
                layout.shaft().translated(centreX, centreZ), floorY, entrance.surfaceY(), entrance.exit()));
    }
}
