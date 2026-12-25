package com.adamkali.dwm.world.structure;

import com.adamkali.dwm.world.structure.ThalSettlementLayout.Cell;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

import java.util.Set;

/**
 * The cavern itself: a domed room with a level thermal moss floor, ventcaps, the plaza pool and the paths.
 * Natural caves that meet the room stay open. Water, lava and loose gravel next to it are turned to rock.
 */
public class RefugeCavernPiece extends StructurePiece {
    private static final int FLOOR_THICKNESS = 3;
    private static final int SHELL = 2;
    private static final int LAMP_CORNER = 3;
    /** One ventcap per this many floor blocks. */
    private static final int VENTCAP_SPACING = 14;

    private final int centreX;
    private final int centreZ;
    private final int floorY;
    private final long seed;
    private final Direction shaftSide;
    private final Set<Cell> paths;

    public RefugeCavernPiece(int centreX, int centreZ, int floorY, long seed, Direction shaftSide) {
        super(DWMStructurePieceTypes.REFUGE_CAVERN, 0, new BoundingBox(
                centreX - MondasianRefugeLayout.CAVERN_BOUND, floorY - FLOOR_THICKNESS,
                centreZ - MondasianRefugeLayout.CAVERN_BOUND,
                centreX + MondasianRefugeLayout.CAVERN_BOUND, floorY + MondasianRefugeLayout.CAVERN_HEIGHT + SHELL,
                centreZ + MondasianRefugeLayout.CAVERN_BOUND));
        this.centreX = centreX;
        this.centreZ = centreZ;
        this.floorY = floorY;
        this.seed = seed;
        this.shaftSide = shaftSide;
        this.paths = MondasianRefugeLayout.pathCells(MondasianRefugeLayout.plan(seed, shaftSide));
        setOrientation(null);
    }

    public RefugeCavernPiece(CompoundTag tag) {
        super(DWMStructurePieceTypes.REFUGE_CAVERN, tag);
        this.centreX = tag.getIntOr("CentreX", 0);
        this.centreZ = tag.getIntOr("CentreZ", 0);
        this.floorY = tag.getIntOr("FloorY", 0);
        this.seed = tag.getLongOr("Seed", 0L);
        this.shaftSide = Direction.from2DDataValue(tag.getIntOr("ShaftSide", 0));
        this.paths = MondasianRefugeLayout.pathCells(MondasianRefugeLayout.plan(seed, shaftSide));
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("CentreX", centreX);
        tag.putInt("CentreZ", centreZ);
        tag.putInt("FloorY", floorY);
        tag.putLong("Seed", seed);
        tag.putInt("ShaftSide", shaftSide.get2DDataValue());
    }

    @Override
    public void postProcess(
            WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
            RandomSource random, BoundingBox chunkBB, ChunkPos chunkPos, BlockPos referencePos
    ) {
        BoundingBox box = getBoundingBox();
        for (int x = Math.max(box.minX(), chunkBB.minX()); x <= Math.min(box.maxX(), chunkBB.maxX()); x++) {
            for (int z = Math.max(box.minZ(), chunkBB.minZ()); z <= Math.min(box.maxZ(), chunkBB.maxZ()); z++) {
                int dx = x - centreX;
                int dz = z - centreZ;
                if (Math.sqrt(dx * dx + dz * dz) > MondasianRefugeLayout.cavernRadius(seed, dx, dz) + SHELL) {
                    continue;
                }
                int height = MondasianRefugeLayout.cavernHeight(seed, dx, dz);
                carve(level, chunkBB, x, z, height);
                if (height > 0) {
                    furnish(level, chunkBB, x, z, dx, dz);
                }
            }
        }
    }

    /** Opens one column and makes everything around the opening safe; {@code height} 0 is a wall column. */
    private void carve(WorldGenLevel level, BoundingBox chunkBB, int x, int z, int height) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = floorY - FLOOR_THICKNESS; y <= getBoundingBox().maxY(); y++) {
            BlockState state = level.getBlockState(pos.set(x, y, z));
            boolean unsafe = !state.getFluidState().isEmpty() || state.getBlock() instanceof FallingBlock;
            if (height > 0 && y > floorY && y <= floorY + height) {
                placeBlock(level, MondasianRefugePalette.AIR, x, y, z, chunkBB);
            } else if (unsafe || (height > 0 && y <= floorY && !state.isSolidRender())) {
                placeBlock(level, MondasianRefugePalette.rock(y), x, y, z, chunkBB);
            }
        }
    }

    private void furnish(WorldGenLevel level, BoundingBox chunkBB, int x, int z, int dx, int dz) {
        int distance = Math.max(Math.abs(dx), Math.abs(dz));
        if (distance <= 1) {
            placeBlock(level, MondasianRefugePalette.WATER, x, floorY, z, chunkBB);
        } else if (distance == 2) {
            placeBlock(level, MondasianRefugePalette.BRICKS, x, floorY, z, chunkBB);
        } else if (paths.contains(new Cell(dx, dz))) {
            placeBlock(level, MondasianRefugePalette.GRAVEL, x, floorY, z, chunkBB);
        } else {
            placeBlock(level, MondasianRefugePalette.MOSS, x, floorY, z, chunkBB);
            if (Math.abs(dx) == LAMP_CORNER && Math.abs(dz) == LAMP_CORNER) {
                placeBlock(level, MondasianRefugePalette.FENCE, x, floorY + 1, z, chunkBB);
                placeBlock(level, MondasianRefugePalette.LANTERN, x, floorY + 2, z, chunkBB);
            } else if (RandomSource.create(BlockPos.asLong(x, floorY, z)).nextInt(VENTCAP_SPACING) == 0) {
                placeBlock(level, MondasianRefugePalette.VENTCAP, x, floorY + 1, z, chunkBB);
            }
        }
    }
}
