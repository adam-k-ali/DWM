package com.adamkali.dwm.world.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * A fenced Heatroot plot, the only place the crop generates. Rows of permafrost alternate with thermal moss, so
 * every plant is warm enough to grow, and a bare moss walkway leads in from the opening.
 */
public class RefugeFarmPiece extends FramedStructurePiece {
    public static final int SIZE = 7;
    private static final int TOP = 2;

    public RefugeFarmPiece(ThalFrame frame, int floorY) {
        super(DWMStructurePieceTypes.REFUGE_FARM, frame, floorY, new BoundingBox(
                frame.minX(), floorY, frame.minZ(), frame.maxX(), floorY + TOP, frame.maxZ()));
    }

    public RefugeFarmPiece(CompoundTag tag) {
        super(DWMStructurePieceTypes.REFUGE_FARM, tag);
    }

    @Override
    public void postProcess(
            WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
            RandomSource random, BoundingBox chunkBB, ChunkPos chunkPos, BlockPos referencePos
    ) {
        int last = SIZE - 1;
        clear(level, chunkBB, 0, 1, 0, last, TOP, last);
        fill(level, chunkBB, MondasianRefugePalette.MOSS, 0, 0, 0, last, 0, last);
        for (int u = 0; u <= last; u++) {
            for (int v = 0; v <= last; v++) {
                if (isPerimeter(u, v)) {
                    if (!isOpening(u, v)) {
                        int fenceU = u;
                        int fenceV = v;
                        put(level, chunkBB, MondasianRefugePalette.fence(side -> joins(fenceU, fenceV, side)), u, 1, v);
                    }
                } else if (u != frame.doorU()) {
                    if (v % 2 == 0) {
                        put(level, chunkBB, MondasianRefugePalette.SOIL, u, 0, v);
                    }
                    int age = RandomSource.create(BlockPos.asLong(frame.worldX(u, v), floorY, frame.worldZ(u, v)))
                            .nextInt(MondasianRefugePalette.CROP.getMaxAge() + 1);
                    put(level, chunkBB, MondasianRefugePalette.CROP.getStateForAge(age), u, 1, v);
                }
                if (isCorner(u, v)) {
                    put(level, chunkBB, MondasianRefugePalette.LANTERN, u, TOP, v);
                }
            }
        }
    }

    private boolean isOpening(int u, int v) {
        return u == frame.doorU() && v == 0;
    }

    private boolean joins(int u, int v, Direction side) {
        int du = side == frame.uDirection() ? 1 : side == frame.uDirection().getOpposite() ? -1 : 0;
        int dv = side == frame.inward() ? 1 : side == frame.facing() ? -1 : 0;
        int nextU = u + du;
        int nextV = v + dv;
        return nextU >= 0 && nextU < SIZE && nextV >= 0 && nextV < SIZE
                && isPerimeter(nextU, nextV) && !isOpening(nextU, nextV);
    }
}
