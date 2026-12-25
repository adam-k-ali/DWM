package com.adamkali.dwm.world.structure;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;

import java.util.List;
import java.util.Optional;
import java.util.function.IntBinaryOperator;

/**
 * A plain jigsaw structure that is only built on dry, fairly level ground inside its own biomes. Vanilla only checks
 * the biome of the start point, so small buildings would end up on frozen seas and across cliffs.
 *
 * <p>Same JSON shape as {@code minecraft:jigsaw}, plus {@code max_height_difference}.
 */
public class LevelSiteStructure extends Structure {
    public static final MapCodec<LevelSiteStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            JigsawStructure.CODEC.forGetter(structure -> structure.jigsaw),
            Codec.intRange(0, 32).fieldOf("max_height_difference").forGetter(structure -> structure.maxHeightDifference)
    ).apply(i, LevelSiteStructure::new));

    private final JigsawStructure jigsaw;
    private final int maxHeightDifference;

    public LevelSiteStructure(JigsawStructure jigsaw, int maxHeightDifference) {
        super(new StructureSettings(jigsaw.biomes(), jigsaw.spawnOverrides(), jigsaw.step(), jigsaw.terrainAdaptation()));
        this.jigsaw = jigsaw;
        this.maxHeightDifference = maxHeightDifference;
    }

    @Override
    public StructureType<?> type() {
        return DWMStructureTypes.LEVEL_SITE_JIGSAW;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        Optional<GenerationStub> stub = jigsaw.findGenerationPoint(context);
        if (stub.isEmpty()) {
            return stub;
        }
        // The assembly runs once, so what is checked here is what is built.
        StructurePiecesBuilder builder = stub.get().getPiecesBuilder();
        List<BoundingBox> boxes = builder.build().pieces().stream().map(StructurePiece::getBoundingBox).toList();
        IntBinaryOperator surface = (x, z) -> context.chunkGenerator().getBaseHeight(
                x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        boolean fits = isLevel(boxes, surface, maxHeightDifference) && DalekTrenchStructure.isSiteValid(
                boxes,
                surface,
                (x, z) -> context.chunkGenerator().getBaseHeight(
                        x, z, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState()),
                (x, y, z) -> context.validBiome().test(context.biomeSource().getNoiseBiome(
                        QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z), context.randomState().sampler())));
        return fits ? Optional.of(new GenerationStub(stub.get().position(), Either.right(builder))) : Optional.empty();
    }

    /** Whether the ground at the corners and centre of every piece is within {@code maxDifference} of the same height. */
    static boolean isLevel(List<BoundingBox> pieces, IntBinaryOperator surface, int maxDifference) {
        for (BoundingBox box : pieces) {
            int lowest = Integer.MAX_VALUE;
            int highest = Integer.MIN_VALUE;
            int[][] columns = {
                    {box.minX(), box.minZ()}, {box.maxX(), box.minZ()},
                    {box.minX(), box.maxZ()}, {box.maxX(), box.maxZ()},
                    {(box.minX() + box.maxX()) / 2, (box.minZ() + box.maxZ()) / 2}
            };
            for (int[] column : columns) {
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
}
