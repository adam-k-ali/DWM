package com.adamkali.dwm.world.structure;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.IntBinaryOperator;

/**
 * A plain jigsaw structure that is only built on dry, fairly level ground inside its own biomes. Vanilla only checks
 * the biome of the start point, so small buildings would end up on frozen seas and across cliffs.
 *
 * <p>Same JSON shape as {@code minecraft:jigsaw}, plus {@code max_height_difference}. With {@code buried_rooms}, only
 * the start piece stands on the surface; every other piece must be fully underground, so no roof sticks out of a slope.
 * {@code search_radius} is how many chunks away from its own the structure may look for a site that fits.
 */
public class LevelSiteStructure extends Structure {
    /** Blocks of ground kept over the roof of a buried room. */
    static final int MIN_COVER = 2;
    /** World generation only looks for structures eight chunks away, and the search uses up part of that. */
    private static final int MAX_SEARCH_RADIUS = 2;

    public static final MapCodec<LevelSiteStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            JigsawStructure.CODEC.forGetter(structure -> structure.jigsaw),
            Codec.intRange(0, 32).fieldOf("max_height_difference").forGetter(structure -> structure.maxHeightDifference),
            Codec.BOOL.optionalFieldOf("buried_rooms", false).forGetter(structure -> structure.buriedRooms),
            Codec.intRange(0, MAX_SEARCH_RADIUS).optionalFieldOf("search_radius", 0).forGetter(structure -> structure.searchRadius)
    ).apply(i, LevelSiteStructure::new));

    private final JigsawStructure jigsaw;
    private final int maxHeightDifference;
    private final boolean buriedRooms;
    private final int searchRadius;

    public LevelSiteStructure(JigsawStructure jigsaw, int maxHeightDifference, boolean buriedRooms, int searchRadius) {
        super(new StructureSettings(jigsaw.biomes(), jigsaw.spawnOverrides(), jigsaw.step(), jigsaw.terrainAdaptation()));
        this.jigsaw = jigsaw;
        this.maxHeightDifference = maxHeightDifference;
        this.buriedRooms = buriedRooms;
        this.searchRadius = searchRadius;
    }

    @Override
    public StructureType<?> type() {
        return DWMStructureTypes.LEVEL_SITE_JIGSAW;
    }

    /** Tries the structure's own chunk first and then, ring by ring, the chunks round it. */
    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        for (ChunkPos chunk : searchOrder(context.chunkPos(), searchRadius)) {
            Optional<GenerationStub> stub = findGenerationPointIn(new GenerationContext(
                    context.registryAccess(), context.chunkGenerator(), context.biomeSource(), context.randomState(),
                    context.structureTemplateManager(), context.random(), context.seed(), chunk,
                    context.heightAccessor(), context.validBiome()));
            if (stub.isPresent()) {
                return stub;
            }
        }
        return Optional.empty();
    }

    static List<ChunkPos> searchOrder(ChunkPos centre, int radius) {
        return ChunkPos.rangeClosed(centre, radius)
                .sorted(Comparator.comparingInt((ChunkPos chunk) -> chunk.getChessboardDistance(centre))
                        .thenComparingInt(ChunkPos::x).thenComparingInt(ChunkPos::z))
                .toList();
    }

    private Optional<GenerationStub> findGenerationPointIn(GenerationContext context) {
        Optional<GenerationStub> stub = jigsaw.findGenerationPoint(context);
        // Vanilla makes this biome check afterwards; making it first saves assembling pieces all over the planet.
        if (stub.isEmpty() || !isValidBiome(context, stub.get().position())) {
            return Optional.empty();
        }
        // The assembly runs once, so what is checked here is what is built.
        StructurePiecesBuilder builder = stub.get().getPiecesBuilder();
        List<BoundingBox> boxes = builder.build().pieces().stream().map(StructurePiece::getBoundingBox).toList();
        IntBinaryOperator surface = (x, z) -> context.chunkGenerator().getBaseHeight(
                x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        List<BoundingBox> standing = buriedRooms ? boxes.subList(0, 1) : boxes;
        List<BoundingBox> buried = buriedRooms ? boxes.subList(1, boxes.size()) : List.of();
        boolean fits = isLevel(standing, surface, maxHeightDifference) && isBuried(buried, surface) && DalekTrenchStructure.isSiteValid(
                boxes,
                surface,
                (x, z) -> context.chunkGenerator().getBaseHeight(
                        x, z, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState()),
                (x, y, z) -> isValidBiome(context, new BlockPos(x, y, z)));
        return fits ? Optional.of(new GenerationStub(stub.get().position(), Either.right(builder))) : Optional.empty();
    }

    private static boolean isValidBiome(GenerationContext context, BlockPos pos) {
        return context.validBiome().test(context.biomeSource().getNoiseBiome(
                QuartPos.fromBlock(pos.getX()), QuartPos.fromBlock(pos.getY()), QuartPos.fromBlock(pos.getZ()),
                context.randomState().sampler()));
    }

    /** Whether the ground at the corners and centre of every piece is within {@code maxDifference} of the same height. */
    static boolean isLevel(List<BoundingBox> pieces, IntBinaryOperator surface, int maxDifference) {
        for (BoundingBox box : pieces) {
            int lowest = Integer.MAX_VALUE;
            int highest = Integer.MIN_VALUE;
            for (int[] column : columns(box)) {
                int height = surface.applyAsInt(column[0], column[1]);
                lowest = Math.min(lowest, height);
                highest = Math.max(highest, height);
            }
            if (highest - lowest > maxDifference) {
                return false;
            }
        }
        return true;
    }

    /** Whether the ground at the corners and centre of every piece covers its roof by {@link #MIN_COVER} blocks. */
    static boolean isBuried(List<BoundingBox> pieces, IntBinaryOperator surface) {
        for (BoundingBox box : pieces) {
            for (int[] column : columns(box)) {
                // The surface height is the first free block above the ground.
                if (surface.applyAsInt(column[0], column[1]) - 1 - box.maxY() < MIN_COVER) {
                    return false;
                }
            }
        }
        return true;
    }

    private static int[][] columns(BoundingBox box) {
        return new int[][] {
                {box.minX(), box.minZ()}, {box.maxX(), box.minZ()},
                {box.minX(), box.maxZ()}, {box.maxX(), box.maxZ()},
                {(box.minX() + box.maxX()) / 2, (box.minZ() + box.maxZ()) / 2}
        };
    }
}
