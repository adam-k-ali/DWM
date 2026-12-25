package com.adamkali.dwm.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

import java.util.List;
import java.util.function.BiConsumer;

/**
 * Bare Frostwood: a straight trunk with one limb per side, each a block higher than the last. Limbs run out,
 * then step up; the two lower ones are longer and end in a fork. Nothing is left for a foliage placer.
 */
public class FrostwoodTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<FrostwoodTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(
            instance -> trunkPlacerParts(instance).apply(instance, FrostwoodTrunkPlacer::new));
    /** The lowest limb leaves the trunk this far below its top log. */
    private static final int LIMB_DEPTH = 4;
    private static final int LONG_LIMBS = 2;

    public FrostwoodTrunkPlacer(int baseHeight, int heightRandA, int heightRandB) {
        super(baseHeight, heightRandA, heightRandB);
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return DWMTrunkPlacers.FROSTWOOD;
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(
            WorldGenLevel level,
            BiConsumer<BlockPos, BlockState> trunkSetter,
            RandomSource random,
            int treeHeight,
            BlockPos origin,
            TreeConfiguration config
    ) {
        placeBelowTrunkBlock(level, trunkSetter, random, origin.below(), config);
        for (int y = 0; y < treeHeight; y++) {
            this.placeLog(level, trunkSetter, random, origin.above(y), config);
        }
        int limb = 0;
        for (Direction side : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            BlockPos start = origin.above(treeHeight - 1 - LIMB_DEPTH + limb);
            this.placeLimb(level, trunkSetter, random, start, side, limb < LONG_LIMBS, config);
            limb++;
        }
        return List.of();
    }

    /** Stops at the first blocked log, so nothing hangs in the air beyond an obstacle. */
    private void placeLimb(
            WorldGenLevel level,
            BiConsumer<BlockPos, BlockState> trunkSetter,
            RandomSource random,
            BlockPos start,
            Direction side,
            boolean isLong,
            TreeConfiguration config
    ) {
        int reach = isLong ? 2 : 1;
        for (int out = 1; out <= reach; out++) {
            if (!this.placeLog(level, trunkSetter, random, start.relative(side, out), config,
                    log -> log.trySetValue(RotatedPillarBlock.AXIS, side.getAxis()))) {
                return;
            }
        }
        BlockPos elbow = start.relative(side, reach);
        BlockPos tip = elbow.relative(side).above(2);
        if (!this.placeLog(level, trunkSetter, random, elbow.above(), config)
                || !this.placeLog(level, trunkSetter, random, tip, config)
                || !isLong) {
            return;
        }
        if (this.placeLog(level, trunkSetter, random, tip.above(), config)) {
            Direction fork = random.nextBoolean() ? side.getClockWise() : side.getCounterClockWise();
            this.placeLog(level, trunkSetter, random, tip.above(2).relative(fork), config);
        }
    }
}
